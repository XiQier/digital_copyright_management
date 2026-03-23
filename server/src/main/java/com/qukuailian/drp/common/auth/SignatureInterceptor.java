package com.qukuailian.drp.common.auth;

import com.qukuailian.drp.common.annotation.SignatureRequired;
import com.qukuailian.drp.common.exception.BusinessException;
import com.qukuailian.drp.common.exception.ErrorCode;
import com.qukuailian.drp.common.filter.RepeatableRequestWrapper;
import com.qukuailian.drp.modules.auth.entity.SysUserCert;
import com.qukuailian.drp.modules.pki.service.CertService;
import com.qukuailian.drp.modules.work.entity.Work;
import com.qukuailian.drp.modules.work.service.WorkService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.PublicKey;
import java.security.Signature;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
/**
 * 关键业务数字签名拦截器。
 * 它只处理标记了 SignatureRequired 的接口，用于校验前端传来的签名值
 * 是否与当前请求内容、当前用户证书、公钥信息一一对应。
 */
@Component
public class SignatureInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(SignatureInterceptor.class);

    @Resource
    private CertService certService;

    @Resource
    private WorkService workService;

    private final ObjectMapper objectMapper = new ObjectMapper() {{
        // 配置 ObjectMapper 以匹配前端 JSON.stringify 的行为
        // 不包含 null 值（与前端 undefined 的行为类似）
        setSerializationInclusion(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL);
    }};
    /**
     * 在请求进入 Controller 之前执行验签。
     * 只有当目标方法显式标记了 SignatureRequired 时才会触发，
     * 从而把高成本的签名校验限制在确实需要防抵赖的关键操作上。
     */
    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod hm = (HandlerMethod) handler;
        SignatureRequired annotation = hm.getMethodAnnotation(SignatureRequired.class);
        if (annotation == null) {
            return true;
        }

        // 1. 读取签名相关 Header
        String certFp = request.getHeader("X-Cert-Fp");
        String payloadHashHex = request.getHeader("X-Sign-Payload-Hash");
        String signatureBase64 = request.getHeader("X-Signature");

        if (certFp == null || payloadHashHex == null || signatureBase64 == null) {
            throw new BusinessException(ErrorCode.SIGNATURE_ERROR, "缺少签名相关Header");
        }

        // 2. 根据指纹获取用户证书
        SysUserCert userCert = certService.getCertByFingerprint(certFp);
        if (userCert == null || !"ISSUED".equals(userCert.getStatus())) {
            throw new BusinessException(ErrorCode.CERT_INVALID, "证书不存在或状态无效");
        }
        // 证书过期校验：expiresAt 早于当前时间则视为无效
        if (userCert.getExpiresAt() != null && userCert.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new BusinessException(ErrorCode.CERT_INVALID, "证书已过期，请重新申请数字证书");
        }

        // 3. 校验 payload 哈希与 payloadHashHex 一致，防止载荷被篡改/重放
        String actualPayloadHash = null;
        if (request instanceof RepeatableRequestWrapper) {
            byte[] body = ((RepeatableRequestWrapper) request).getBody();
            if (body != null && body.length > 0) {
                // 有请求体，计算请求体的哈希
                actualPayloadHash = calculateSha256Hex(body);
            }
        }
        
        // 如果没有请求体或请求体为空，尝试从 URL 参数和路径参数构建 payload
        if (actualPayloadHash == null) {
            actualPayloadHash = buildPayloadHashFromRequest(request, hm);
        }

        if (actualPayloadHash == null) {
            throw new BusinessException(ErrorCode.SIGNATURE_ERROR, "无法重建签名载荷，请检查请求参数");
        }
        
        // 验证 payload 哈希是否匹配
        if (!actualPayloadHash.equalsIgnoreCase(payloadHashHex)) {
            log.warn("Payload hash mismatch. Expected: {}, Actual: {}", payloadHashHex, actualPayloadHash);
            throw new BusinessException(ErrorCode.SIGNATURE_ERROR, "载荷哈希不匹配，可能被篡改");
        }

        try {
            // 4. 从证书 PEM 解析出 X.509 证书，得到公钥
            String certPem = userCert.getCertPem();
            if (certPem == null || certPem.isEmpty()) {
                throw new BusinessException(ErrorCode.CERT_INVALID, "证书内容缺失");
            }

            String normalized = certPem
                    .replace("-----BEGIN CERTIFICATE-----", "")
                    .replace("-----END CERTIFICATE-----", "")
                    .replaceAll("\\s+", "");

            byte[] certBytes = Base64.getDecoder().decode(normalized);
            CertificateFactory cf = CertificateFactory.getInstance("X.509");
            X509Certificate certificate =
                    (X509Certificate) cf.generateCertificate(new ByteArrayInputStream(certBytes));
            PublicKey publicKey = certificate.getPublicKey();

            // 5. 使用证书公钥，对 payloadHashHex 字符串做 SHA256withRSA 验签
            byte[] data = payloadHashHex.getBytes(StandardCharsets.UTF_8);
            byte[] sigBytes = Base64.getDecoder().decode(signatureBase64);

            Signature verifier = Signature.getInstance("SHA256withRSA");
            verifier.initVerify(publicKey);
            verifier.update(data);

            boolean ok = verifier.verify(sigBytes);
            if (!ok) {
                throw new BusinessException(ErrorCode.SIGNATURE_ERROR, "签名验证失败");
            }

            log.info("Signature verified for user: {}, fp: {}", userCert.getUserId(), certFp);
            return true;
        } catch (BusinessException be) {
            throw be;
        } catch (Exception e) {
            log.error("Signature verification exception", e);
            throw new BusinessException(ErrorCode.SIGNATURE_ERROR, "验签处理异常");
        }
    }
    /**
     * 把原始字节做 SHA-256 并转成十六进制字符串。
     * 项目里会用它统一生成请求载荷摘要，保证前后端摘要算法一致。
     */
    private String calculateSha256Hex(byte[] data) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(data);
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            log.error("Failed to calculate SHA-256 hash", e);
            return null;
        }
    }
    /**
     * 根据请求体、路径参数、查询参数拼出待签名内容。
     * 这个方法的目标不是简单拼字符串，而是构造一个“稳定且可重复”的摘要输入，
     * 避免因为字段顺序、空值处理差异导致验签失败。
     */
    private String buildPayloadHashFromRequest(HttpServletRequest request, HandlerMethod handlerMethod) {
        try {
            String method = request.getMethod();
            String path = request.getRequestURI();
            
            // 合同签署接口：POST /api/contracts/{contractId}/sign
            // payload: { contractId, signAs }
            if ("POST".equals(method) && path.matches("/api/contracts/[^/]+/sign")) {
                Map<String, Object> payload = new LinkedHashMap<>();

                String contractId = extractPathSegment(path, 3);
                if (contractId != null) {
                    payload.put("contractId", contractId);
                }
                
                // 从请求参数获取 signAs
                String signAs = request.getParameter("signAs");
                if (signAs != null) {
                    payload.put("signAs", signAs);
                }
                
                return calculatePayloadHash(payload);
            }

            // 授权条款签署接口：POST /api/trade/orders/{orderId}/license-terms/sign
            // payload: { orderId, termsVersion, licenseScope }
            if ("POST".equals(method) && path.matches("/api/trade/orders/[^/]+/license-terms/sign")) {
                Map<String, Object> payload = new LinkedHashMap<>();

                String orderId = extractPathSegment(path, 4);
                if (orderId != null) {
                    payload.put("orderId", orderId);
                }

                payload.put("termsVersion", getRequestParamOrDefault(request, "termsVersion", "v1.0"));
                payload.put("licenseScope", getRequestParamOrDefault(request, "licenseScope", "SELF"));
                return calculatePayloadHash(payload);
            }
            
            // 申诉提交接口：POST /api/appeals
            // payload: { reportId?, punishmentId?, reason }
            // 注意：字段顺序必须与前端保持一致，只包含非 null 的字段
            if ("POST".equals(method) && "/api/appeals".equals(path)) {
                Map<String, Object> payload = new LinkedHashMap<>();
                
                // 按照固定顺序构建 payload，与前端保持一致
                // 注意：为避免大整数精度问题，这里直接使用字符串，不再解析为 Long
                String reportIdStr = request.getParameter("reportId");
                if (reportIdStr != null && !reportIdStr.isEmpty()) {
                    payload.put("reportId", reportIdStr);
                }
                
                String punishmentIdStr = request.getParameter("punishmentId");
                if (punishmentIdStr != null && !punishmentIdStr.isEmpty()) {
                    payload.put("punishmentId", punishmentIdStr);
                }
                
                // reason 是必填字段，必须包含
                String reason = request.getParameter("reason");
                if (reason != null && !reason.isEmpty()) {
                    payload.put("reason", reason);
                } else {
                    // reason 为空时，仍然添加到 payload 中（与前端保持一致）
                    payload.put("reason", "");
                }
                
                log.info("=== 申诉签名验证调试 ===");
                log.info("Request params - reportId: {}, punishmentId: {}, reason: {}", 
                    reportIdStr, punishmentIdStr, reason);
                log.info("Built appeal payload from request params: {}", payload);
                String hash = calculatePayloadHash(payload);
                log.info("Calculated payload hash: {}", hash);
                log.info("Received payload hash from header: {}", request.getHeader("X-Sign-Payload-Hash"));
                log.info("=========================");
                return hash;
            }

            // 证据包导出接口：POST /api/evidence-packs/export
            // payload: { relatedType, relatedId }
            if ("POST".equals(method) && "/api/evidence-packs/export".equals(path)) {
                Map<String, Object> payload = new LinkedHashMap<>();
                String relatedType = request.getParameter("relatedType");
                String relatedId = request.getParameter("relatedId");
                if (relatedType != null && !relatedType.isEmpty()) {
                    payload.put("relatedType", relatedType);
                }
                if (relatedId != null && !relatedId.isEmpty()) {
                    payload.put("relatedId", relatedId);
                }
                return calculatePayloadHash(payload);
            }

            // 通用存证接口：POST /api/evidences/on-chain
            // payload: { bizType, bizId, fileHash }
            if ("POST".equals(method) && "/api/evidences/on-chain".equals(path)) {
                Map<String, Object> payload = new LinkedHashMap<>();
                String bizType = request.getParameter("bizType");
                String bizId = request.getParameter("bizId");
                String fileHash = request.getParameter("fileHash");
                if (bizType != null && !bizType.isEmpty()) {
                    payload.put("bizType", bizType);
                }
                if (bizId != null && !bizId.isEmpty()) {
                    payload.put("bizId", bizId);
                }
                if (fileHash != null && !fileHash.isEmpty()) {
                    payload.put("fileHash", fileHash);
                }
                return calculatePayloadHash(payload);
            }

            // 作品确权上链接口：POST /api/works/{workId}/evidence/onchain
            // payload: { bizType: "WORK", bizId, fileHash }
            if ("POST".equals(method) && path.matches("/api/works/[^/]+/evidence/onchain")) {
                Map<String, Object> payload = new LinkedHashMap<>();
                String workId = extractPathSegment(path, 3);
                if (workId != null) {
                    payload.put("bizType", "WORK");
                    payload.put("bizId", workId);

                    try {
                        Work work = workService.getById(Long.parseLong(workId));
                        if (work != null && work.getFileHashSha256() != null && !work.getFileHashSha256().isEmpty()) {
                            payload.put("fileHash", work.getFileHashSha256());
                        }
                    } catch (NumberFormatException ignored) {
                        // 路径参数非法时交由后续哈希校验失败处理
                    }
                }
                return calculatePayloadHash(payload);
            }
            
            return null;
        } catch (Exception e) {
            log.error("Failed to build payload hash from request", e);
            return null;
        }
    }
    /**
     * 把结构化载荷序列化为稳定 JSON 后再计算摘要。
     * 这样做比直接拼接字符串更稳妥，也更适合后续扩展字段。
     */
    private String calculatePayloadHash(Map<String, Object> payload) {
        try {
            // 将 payload 转换为 JSON 字符串（与前端 JSON.stringify 保持一致）
            String jsonPayload = objectMapper.writeValueAsString(payload);
            log.info("JSON payload string: {}", jsonPayload);
            log.info("JSON payload bytes (UTF-8): {}", new String(jsonPayload.getBytes(StandardCharsets.UTF_8), StandardCharsets.UTF_8));
            
            // 计算哈希
            String hash = calculateSha256Hex(jsonPayload.getBytes(StandardCharsets.UTF_8));
            log.info("Calculated SHA256 hash: {}", hash);
            return hash;
        } catch (Exception e) {
            log.error("Failed to calculate payload hash", e);
            return null;
        }
    }
    /**
     * 从 RESTful 路径中提取指定位置的片段。
     * 常用于从 /api/xxx/{id}/yyy 这类路径中提取业务主键。
     */
    private String extractPathSegment(String path, int index) {
        String[] pathParts = path.split("/");
        if (pathParts.length <= index) {
            return null;
        }
        String segment = pathParts[index];
        return segment == null || segment.isEmpty() ? null : segment;
    }
    /**
     * 读取请求参数，并在缺失时返回默认值。
     * 这样可以把验签时的参数归一化逻辑收敛到一个地方。
     */
    private String getRequestParamOrDefault(HttpServletRequest request, String paramName, String defaultValue) {
        String value = request.getParameter(paramName);
        if (value == null || value.isEmpty()) {
            return defaultValue;
        }
        return value;
    }
}