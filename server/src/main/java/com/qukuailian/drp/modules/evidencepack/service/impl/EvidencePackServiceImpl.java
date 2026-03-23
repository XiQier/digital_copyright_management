package com.qukuailian.drp.modules.evidencepack.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itextpdf.html2pdf.HtmlConverter;
import com.itextpdf.html2pdf.ConverterProperties;
import com.itextpdf.kernel.pdf.PdfReader;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.StampingProperties;
import com.itextpdf.signatures.*;
import com.itextpdf.layout.font.FontProvider;
import com.qukuailian.drp.common.auth.UserContext;
import com.qukuailian.drp.common.exception.BusinessException;
import com.qukuailian.drp.common.exception.ErrorCode;
import com.qukuailian.drp.modules.contract.entity.Contract;
import com.qukuailian.drp.modules.contract.mapper.ContractMapper;
import com.qukuailian.drp.modules.evidence.entity.EvidenceRecord;
import com.qukuailian.drp.modules.evidence.service.EvidenceService;
import com.qukuailian.drp.modules.evidencepack.entity.EvidencePackage;
import com.qukuailian.drp.modules.evidencepack.entity.EvidencePackageItem;
import com.qukuailian.drp.modules.evidencepack.mapper.EvidencePackageItemMapper;
import com.qukuailian.drp.modules.evidencepack.mapper.EvidencePackageMapper;
import com.qukuailian.drp.modules.evidencepack.service.EvidencePackService;
import com.qukuailian.drp.modules.pki.utils.CertUtil;
import com.qukuailian.drp.modules.appeal.entity.AppealCase;
import com.qukuailian.drp.modules.appeal.mapper.AppealCaseMapper;
import com.qukuailian.drp.modules.report.entity.ReportCase;
import com.qukuailian.drp.modules.report.entity.ReportEvidence;
import com.qukuailian.drp.modules.report.mapper.ReportCaseMapper;
import com.qukuailian.drp.modules.report.mapper.ReportEvidenceMapper;
import com.qukuailian.drp.modules.trade.entity.LicenseToken;
import com.qukuailian.drp.modules.trade.entity.TradeOrder;
import com.qukuailian.drp.modules.trade.entity.TradeOrderItem;
import com.qukuailian.drp.modules.trade.mapper.LicenseTokenMapper;
import com.qukuailian.drp.modules.trade.mapper.TradeOrderItemMapper;
import com.qukuailian.drp.modules.trade.mapper.TradeOrderMapper;
import com.qukuailian.drp.modules.work.entity.Work;
import com.qukuailian.drp.modules.work.mapper.WorkMapper;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.KeyPair;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.Security;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
/**
 * 证据包服务实现。
 * 它会把作品、订单、合同、举报、链上证据等多源数据聚合为 PDF 或 ZIP，
 * 供维权、审计和学习场景下载留档。
 */
@Service
public class EvidencePackServiceImpl extends ServiceImpl<EvidencePackageMapper, EvidencePackage> implements EvidencePackService {

    private static final Logger log = LoggerFactory.getLogger(EvidencePackServiceImpl.class);

    @Resource
    private EvidencePackageItemMapper itemMapper;

    @Resource
    private WorkMapper workMapper;

    @Resource
    private TradeOrderMapper orderMapper;

    @Resource
    private ContractMapper contractMapper;

    @Resource
    private ReportCaseMapper reportMapper;

    @Resource
    private TradeOrderItemMapper orderItemMapper;

    @Resource
    private LicenseTokenMapper licenseTokenMapper;

    @Resource
    private EvidenceService evidenceService;

    @Resource
    private com.qukuailian.drp.modules.evidence.mapper.EvidenceRecordMapper evidenceRecordMapper;

    @Resource
    private AppealCaseMapper appealCaseMapper;

    @Resource
    private ReportEvidenceMapper reportEvidenceMapper;

    @Value("${file.upload-path}")
    private String uploadPath;

    static {
        if (Security.getProvider(BouncyCastleProvider.PROVIDER_NAME) == null) {
            Security.addProvider(new BouncyCastleProvider());
        }
    }
    /**
     * 创建证据包的总入口。
     * 方法会根据关联业务类型收集原始材料、生成摘要文档、必要时打包多个文件，
     * 最后把证据包主记录和子项明细同时写入数据库。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public EvidencePackage createPackage(String relatedType, Long relatedId) {
        Long userId = UserContext.getUserId();
        
        // 1. 创建基础记录
        EvidencePackage pack = new EvidencePackage();
        pack.setPackageNo("EP" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        pack.setRequestUserId(userId);
        pack.setRelatedType(relatedType);
        pack.setRelatedId(relatedId);
        pack.setStatus("GENERATING");
        pack.setCreatedAt(LocalDateTime.now());
        pack.setUpdatedAt(LocalDateTime.now());
        this.save(pack);

        try {
            // 根据关联类型构建证据包文件
            if ("REPORT".equalsIgnoreCase(relatedType)) {
                // 举报工单场景：生成多个 PDF，并打包为 ZIP
                ReportCase rc = reportMapper.selectById(relatedId);
                if (rc == null) {
                    throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "举报记录不存在");
                }

                // 2. 生成「举报记录」PDF（仅举报信息 + 相关说明）
                byte[] reportPdf = generateReportRecordPdf(rc);

                // 3. 使用原有聚合逻辑生成「综合证据汇总」PDF（包含作品、合同、存证信息）
                String summaryHtml = aggregateDataToHtml("REPORT", relatedId, pack);
                ByteArrayOutputStream summaryBaos = new ByteArrayOutputStream();
                convertHtmlToPdfWithFonts(summaryHtml, summaryBaos);
                byte[] summaryUnsignedPdf = summaryBaos.toByteArray();

                KeyPair kp = CertUtil.generateKeyPair();
                X509Certificate cert = CertUtil.generateCert("DRP_PLATFORM", kp.getPublic(), kp.getPrivate());
                byte[] summarySignedPdf = signPdf(summaryUnsignedPdf, kp.getPrivate(), new Certificate[]{cert});

                // 4. 查找被侵权作品和侵权作品所有相关合同（可能多份）
                List<Contract> victimContracts = findContractsByWorkId(rc.getTargetWorkId());
                List<Contract> infringerContracts = new ArrayList<>();
                try {
                    String infrWorkIdStr = rc.getInfringingUrl();
                    if (infrWorkIdStr != null && !infrWorkIdStr.isEmpty()) {
                        Long infrWorkId = Long.parseLong(infrWorkIdStr);
                        infringerContracts = findContractsByWorkId(infrWorkId);
                    }
                } catch (Exception ignore) {
                    // 解析失败不影响主流程
                }

                // 5. 将上述 PDF 文件打成 ZIP 压缩包
                String relativePath = "/evidence_packs/" + pack.getPackageNo() + ".zip";
                String fullPath = uploadPath + relativePath;
                File zipFile = new File(fullPath);
                if (!zipFile.getParentFile().exists()) {
                    zipFile.getParentFile().mkdirs();
                }

                try (ByteArrayOutputStream zipBaos = new ByteArrayOutputStream();
                     ZipOutputStream zos = new ZipOutputStream(zipBaos)) {

                    // 5.1 举报记录 PDF
                    ZipEntry reportEntry = new ZipEntry("1_举报记录.pdf");
                    zos.putNextEntry(reportEntry);
                    zos.write(reportPdf);
                    zos.closeEntry();

                    // 5.2 综合证据汇总 PDF
                    ZipEntry summaryEntry = new ZipEntry("2_综合证据汇总.pdf");
                    zos.putNextEntry(summaryEntry);
                    zos.write(summarySignedPdf);
                    zos.closeEntry();

                    // 5.3 被侵权作品所有合同 PDF（如果存在，多份依次加入）
                    int contractIndex = 3;
                    if (victimContracts != null) {
                        for (Contract c : victimContracts) {
                            byte[] pdfBytes = loadContractPdfBytes(c);
                            if (pdfBytes == null || pdfBytes.length == 0) {
                                continue;
                            }
                            String name = contractIndex + "_被侵权作品合同_订单" +
                                    (c.getOrderId() != null ? c.getOrderId() : "") +
                                    "_" + (c.getContractNo() != null ? c.getContractNo() : "unknown") + ".pdf";
                            ZipEntry victimEntry = new ZipEntry(name);
                            zos.putNextEntry(victimEntry);
                            zos.write(pdfBytes);
                            zos.closeEntry();
                            contractIndex++;
                        }
                    }

                    // 5.4 侵权作品所有合同 PDF（如果存在，多份依次加入）
                    if (infringerContracts != null) {
                        for (Contract c : infringerContracts) {
                            byte[] pdfBytes = loadContractPdfBytes(c);
                            if (pdfBytes == null || pdfBytes.length == 0) {
                                continue;
                            }
                            String name = contractIndex + "_侵权作品合同_订单" +
                                    (c.getOrderId() != null ? c.getOrderId() : "") +
                                    "_" + (c.getContractNo() != null ? c.getContractNo() : "unknown") + ".pdf";
                            ZipEntry infrEntry = new ZipEntry(name);
                            zos.putNextEntry(infrEntry);
                            zos.write(pdfBytes);
                            zos.closeEntry();
                            contractIndex++;
                        }
                    }

                    // 5.5 合同清单 PDF（汇总所有相关合同及链上存证信息）
                    List<Contract> allContracts = new ArrayList<>();
                    if (victimContracts != null) {
                        allContracts.addAll(victimContracts);
                    }
                    if (infringerContracts != null) {
                        allContracts.addAll(infringerContracts);
                    }
                    if (!allContracts.isEmpty()) {
                        byte[] contractListPdf = generateContractListPdf(allContracts);
                        ZipEntry listEntry = new ZipEntry("合同清单.pdf");
                        zos.putNextEntry(listEntry);
                        zos.write(contractListPdf);
                        zos.closeEntry();
                    }

                    zos.finish();
                    byte[] zipBytes = zipBaos.toByteArray();
                    Files.write(Paths.get(fullPath), zipBytes);
                }

                // 6. 以「综合证据汇总 PDF」为主文件计算哈希并存证
                String pdfHash = calculateSHA256(summarySignedPdf);
                pack.setPdfUrl(relativePath);
                pack.setPdfHashSha256(pdfHash);
                pack.setCaSignStatus("DONE");
                // Mock TSA 时间戳（实际应调用TSA服务）
                pack.setTsaStatus("DONE");
                pack.setTsaTokenBase64("MOCK_TSA_TOKEN_" + System.currentTimeMillis());
                pack.setTsaTime(LocalDateTime.now());
                pack.setStatus("READY");
                pack.setUpdatedAt(LocalDateTime.now());
                this.updateById(pack);

                // 7. 存证：证据包生成（同步写入存证）
                evidenceService.onChain("EVIDENCE_PACKAGE", pack.getId(), pdfHash);
            } else if ("APPEAL".equalsIgnoreCase(relatedType)) {
                // 申诉场景：围绕申诉 & 对应举报生成证据包
                AppealCase appeal = appealCaseMapper.selectById(relatedId);
                if (appeal == null) {
                    throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "申诉记录不存在");
                }
                if (appeal.getReportId() == null) {
                    throw new BusinessException(ErrorCode.OPERATION_ERROR, "申诉未关联举报记录，无法生成证据包");
                }
                ReportCase rc = reportMapper.selectById(appeal.getReportId());
                if (rc == null) {
                    throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "关联的举报记录不存在");
                }

                // 1. 生成「举报记录详情」PDF：包含举报说明、侵权/被侵权作品信息、截图证据
                byte[] reportDetailPdf = generateAppealReportDetailPdf(rc);

                // 2. 生成「侵权与被侵权作品 + 区块链存证信息」汇总 PDF
                String summaryHtml = aggregateDataToHtml("REPORT", rc.getId(), pack);
                ByteArrayOutputStream summaryBaos = new ByteArrayOutputStream();
                convertHtmlToPdfWithFonts(summaryHtml, summaryBaos);
                byte[] summaryUnsignedPdf = summaryBaos.toByteArray();

                KeyPair kp2 = CertUtil.generateKeyPair();
                X509Certificate cert2 = CertUtil.generateCert("DRP_PLATFORM", kp2.getPublic(), kp2.getPrivate());
                byte[] summarySignedPdf2 = signPdf(summaryUnsignedPdf, kp2.getPrivate(), new Certificate[]{cert2});

                // 3. 获取被侵权作品和侵权作品所有合同（如果存在，多份）
                List<Contract> victimContracts = findContractsByWorkId(rc.getTargetWorkId());
                List<Contract> infringerContracts = new ArrayList<>();
                try {
                    String infrWorkIdStr = rc.getInfringingUrl();
                    if (infrWorkIdStr != null && !infrWorkIdStr.isEmpty()) {
                        Long infrWorkId = Long.parseLong(infrWorkIdStr);
                        infringerContracts = findContractsByWorkId(infrWorkId);
                    }
                } catch (Exception ignore) {
                    // 解析失败不影响主流程
                }

                // 4. 打 ZIP 包
                String relativePath = "/evidence_packs/" + pack.getPackageNo() + ".zip";
                String fullPath = uploadPath + relativePath;
                File zipFile = new File(fullPath);
                if (!zipFile.getParentFile().exists()) {
                    zipFile.getParentFile().mkdirs();
                }

                try (ByteArrayOutputStream zipBaos = new ByteArrayOutputStream();
                     ZipOutputStream zos = new ZipOutputStream(zipBaos)) {

                    // 5.1 举报详情 PDF
                    ZipEntry reportEntry = new ZipEntry("1_举报记录详情.pdf");
                    zos.putNextEntry(reportEntry);
                    zos.write(reportDetailPdf);
                    zos.closeEntry();

                    // 5.2 作品与存证信息汇总 PDF
                    ZipEntry summaryEntry = new ZipEntry("2_作品与存证信息.pdf");
                    zos.putNextEntry(summaryEntry);
                    zos.write(summarySignedPdf2);
                    zos.closeEntry();

                    int contractIndex = 3;
                    // 5.3 被侵权作品所有合同 PDF
                    if (victimContracts != null) {
                        for (Contract c : victimContracts) {
                            byte[] pdfBytes = loadContractPdfBytes(c);
                            if (pdfBytes == null || pdfBytes.length == 0) {
                                continue;
                            }
                            String name = contractIndex + "_被侵权作品合同_订单" +
                                    (c.getOrderId() != null ? c.getOrderId() : "") +
                                    "_" + (c.getContractNo() != null ? c.getContractNo() : "unknown") + ".pdf";
                            ZipEntry victimContractEntry = new ZipEntry(name);
                            zos.putNextEntry(victimContractEntry);
                            zos.write(pdfBytes);
                            zos.closeEntry();
                            contractIndex++;
                        }
                    }

                    // 5.4 侵权作品所有合同 PDF
                    if (infringerContracts != null) {
                        for (Contract c : infringerContracts) {
                            byte[] pdfBytes = loadContractPdfBytes(c);
                            if (pdfBytes == null || pdfBytes.length == 0) {
                                continue;
                            }
                            String name = contractIndex + "_侵权作品合同_订单" +
                                    (c.getOrderId() != null ? c.getOrderId() : "") +
                                    "_" + (c.getContractNo() != null ? c.getContractNo() : "unknown") + ".pdf";
                            ZipEntry infringerContractEntry = new ZipEntry(name);
                            zos.putNextEntry(infringerContractEntry);
                            zos.write(pdfBytes);
                            zos.closeEntry();
                            contractIndex++;
                        }
                    }

                    // 5.5 合同清单 PDF（汇总所有相关合同及链上存证信息）
                    List<Contract> allContracts = new ArrayList<>();
                    if (victimContracts != null) {
                        allContracts.addAll(victimContracts);
                    }
                    if (infringerContracts != null) {
                        allContracts.addAll(infringerContracts);
                    }
                    if (!allContracts.isEmpty()) {
                        byte[] contractListPdf = generateContractListPdf(allContracts);
                        ZipEntry listEntry = new ZipEntry("合同清单.pdf");
                        zos.putNextEntry(listEntry);
                        zos.write(contractListPdf);
                        zos.closeEntry();
                    }

                    zos.finish();
                    byte[] zipBytes = zipBaos.toByteArray();
                    Files.write(Paths.get(fullPath), zipBytes);
                }

                // 6. 以「作品与存证信息汇总 PDF」为主文件计算哈希并存证
                String pdfHash2 = calculateSHA256(summarySignedPdf2);
                pack.setPdfUrl(relativePath);
                pack.setPdfHashSha256(pdfHash2);
                pack.setCaSignStatus("DONE");
                pack.setTsaStatus("DONE");
                pack.setTsaTokenBase64("MOCK_TSA_TOKEN_" + System.currentTimeMillis());
                pack.setTsaTime(LocalDateTime.now());
                pack.setStatus("READY");
                pack.setUpdatedAt(LocalDateTime.now());
                this.updateById(pack);

                evidenceService.onChain("EVIDENCE_PACKAGE", pack.getId(), pdfHash2);
            } else if ("WORK".equalsIgnoreCase(relatedType)) {
                // 针对作品的证据包：生成作品汇总 PDF，并追加所有与该作品相关的合同 PDF（可能有多份）
                String summaryHtml = aggregateDataToHtml("WORK", relatedId, pack);

                ByteArrayOutputStream summaryBaos = new ByteArrayOutputStream();
                convertHtmlToPdfWithFonts(summaryHtml, summaryBaos);
                byte[] summaryUnsignedPdf = summaryBaos.toByteArray();

                KeyPair kp = CertUtil.generateKeyPair();
                X509Certificate cert = CertUtil.generateCert("DRP_PLATFORM", kp.getPublic(), kp.getPrivate());
                byte[] summarySignedPdf = signPdf(summaryUnsignedPdf, kp.getPrivate(), new Certificate[]{cert});

                // 查找与该作品相关的所有合同 PDF（按你的规则：作品ID -> 订单项 -> 订单 -> 合同）
                List<Contract> contracts = findContractsByWorkId(relatedId);

                // 如果没有任何合同，则退化为单 PDF 文件；有合同则打 ZIP 包
                if (contracts == null || contracts.isEmpty()) {
                    String relativePath = "/evidence_packs/" + pack.getPackageNo() + ".pdf";
                    String fullPath = uploadPath + relativePath;
                    File pdfFile = new File(fullPath);
                    if (!pdfFile.getParentFile().exists()) pdfFile.getParentFile().mkdirs();

                    Files.write(Paths.get(fullPath), summarySignedPdf);

                    String pdfHash = calculateSHA256(summarySignedPdf);
                    pack.setPdfUrl(relativePath);
                    pack.setPdfHashSha256(pdfHash);
                    pack.setCaSignStatus("DONE");
                    pack.setTsaStatus("DONE");
                    pack.setTsaTokenBase64("MOCK_TSA_TOKEN_" + System.currentTimeMillis());
                    pack.setTsaTime(LocalDateTime.now());
                    pack.setStatus("READY");
                    pack.setUpdatedAt(LocalDateTime.now());
                    this.updateById(pack);

                    evidenceService.onChain("EVIDENCE_PACKAGE", pack.getId(), pdfHash);
                } else {
                    // 生成 ZIP：包含「作品与交易汇总 PDF」+ 多份合同 PDF
                    String relativePath = "/evidence_packs/" + pack.getPackageNo() + ".zip";
                    String fullPath = uploadPath + relativePath;
                    File zipFile = new File(fullPath);
                    if (!zipFile.getParentFile().exists()) {
                        zipFile.getParentFile().mkdirs();
                    }

                    try (ByteArrayOutputStream zipBaos = new ByteArrayOutputStream();
                         ZipOutputStream zos = new ZipOutputStream(zipBaos)) {

                        // 1. 作品与交易、存证信息汇总 PDF
                        ZipEntry summaryEntry = new ZipEntry("1_作品与交易存证汇总.pdf");
                        zos.putNextEntry(summaryEntry);
                        zos.write(summarySignedPdf);
                        zos.closeEntry();

                        // 2. 相关合同 PDF（可能多份）
                        int idx = 2;
                        for (Contract c : contracts) {
                            byte[] pdfBytes = loadContractPdfBytes(c);
                            if (pdfBytes == null || pdfBytes.length == 0) {
                                continue;
                            }
                            String name = idx + "_合同_订单" + (c.getOrderId() != null ? c.getOrderId() : "") +
                                    "_" + (c.getContractNo() != null ? c.getContractNo() : "unknown") + ".pdf";
                            ZipEntry contractEntry = new ZipEntry(name);
                            zos.putNextEntry(contractEntry);
                            zos.write(pdfBytes);
                            zos.closeEntry();
                            idx++;
                        }

                        zos.finish();
                        byte[] zipBytes = zipBaos.toByteArray();
                        Files.write(Paths.get(fullPath), zipBytes);
                    }

                    // 以汇总 PDF 的哈希作为证据包主文件哈希，保持与其它类型一致
                    String pdfHash = calculateSHA256(summarySignedPdf);
                    pack.setPdfUrl(relativePath);
                    pack.setPdfHashSha256(pdfHash);
                    pack.setCaSignStatus("DONE");
                    pack.setTsaStatus("DONE");
                    pack.setTsaTokenBase64("MOCK_TSA_TOKEN_" + System.currentTimeMillis());
                    pack.setTsaTime(LocalDateTime.now());
                    pack.setStatus("READY");
                    pack.setUpdatedAt(LocalDateTime.now());
                    this.updateById(pack);

                    evidenceService.onChain("EVIDENCE_PACKAGE", pack.getId(), pdfHash);
                }
            } else {
                // 其他类型（目前主要是 ORDER），保持原有单 PDF 生成逻辑
                String htmlContent = aggregateDataToHtml(relatedType, relatedId, pack);

                String relativePath = "/evidence_packs/" + pack.getPackageNo() + ".pdf";
                String fullPath = uploadPath + relativePath;
                File pdfFile = new File(fullPath);
                if (!pdfFile.getParentFile().exists()) pdfFile.getParentFile().mkdirs();

                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                convertHtmlToPdfWithFonts(htmlContent, baos);
                byte[] unsignedPdf = baos.toByteArray();

                KeyPair kp = CertUtil.generateKeyPair();
                X509Certificate cert = CertUtil.generateCert("DRP_PLATFORM", kp.getPublic(), kp.getPrivate());
                byte[] signedPdf = signPdf(unsignedPdf, kp.getPrivate(), new Certificate[]{cert});

                Files.write(Paths.get(fullPath), signedPdf);

                String pdfHash = calculateSHA256(signedPdf);
                pack.setPdfUrl(relativePath);
                pack.setPdfHashSha256(pdfHash);
                pack.setCaSignStatus("DONE");
                pack.setTsaStatus("DONE");
                pack.setTsaTokenBase64("MOCK_TSA_TOKEN_" + System.currentTimeMillis());
                pack.setTsaTime(LocalDateTime.now());
                pack.setStatus("READY");
                pack.setUpdatedAt(LocalDateTime.now());
                this.updateById(pack);

                evidenceService.onChain("EVIDENCE_PACKAGE", pack.getId(), pdfHash);
            }

            return pack;
        } catch (Exception e) {
            log.error("Failed to generate evidence package", e);
            pack.setStatus("FAILED");
            pack.setFailReason(e.getMessage());
            this.updateById(pack);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "证据包生成失败: " + e.getMessage());
        }
    }
    /**
     * 查询当前用户自己导出的证据包列表。
     * 可用于“我的证据包”页面展示历史导出记录。
     */
    @Override
    public List<EvidencePackage> listMyPackages() {
        return this.list(new LambdaQueryWrapper<EvidencePackage>()
                .eq(EvidencePackage::getRequestUserId, UserContext.getUserId())
                .orderByDesc(EvidencePackage::getCreatedAt));
    }

    /**
     * 生成「举报记录详情」PDF：用于申诉场景，包含举报说明、侵权/被侵权作品信息和举报截图证据。
     */
    private byte[] generateAppealReportDetailPdf(ReportCase rc) throws Exception {
        StringBuilder sb = new StringBuilder();
        sb.append("<html><head><meta charset='UTF-8'><style>");
        sb.append("body{font-family:'SimSun','宋体',Arial,sans-serif;font-size:12px;line-height:1.6;margin:20px;color:#333;}");
        sb.append(".header{text-align:center;font-size:20px;font-weight:bold;margin-bottom:30px;border-bottom:2px solid #000;padding-bottom:10px;}");
        sb.append(".section{margin-top:25px;border-top:1px solid #ccc;padding-top:15px;}");
        sb.append(".item{margin-bottom:8px;}");
        sb.append(".item-label{font-weight:bold;display:inline-block;width:120px;}");
        sb.append(".evidence{margin:4px 0;padding:6px 8px;border-left:3px solid #0066cc;background:#f5f5f5;font-size:11px;}");
        sb.append("</style></head><body>");

        sb.append("<div class='header'>维权举报记录详情（用于申诉证据）</div>");

        // 基本信息
        sb.append("<div class='section'><h3>一、举报基本信息</h3>");
        sb.append("<div class='item'><span class='item-label'>举报ID:</span>").append(rc.getId()).append("</div>");
        sb.append("<div class='item'><span class='item-label'>工单号:</span>").append(rc.getReportNo()).append("</div>");
        sb.append("<div class='item'><span class='item-label'>举报人ID:</span>").append(rc.getReporterId()).append("</div>");
        sb.append("<div class='item'><span class='item-label'>涉嫌侵权作品ID:</span>").append(escapeHtml(rc.getInfringingUrl())).append("</div>");
        sb.append("<div class='item'><span class='item-label'>被侵权作品ID:</span>").append(rc.getTargetWorkId() != null ? rc.getTargetWorkId() : "未指定").append("</div>");
        sb.append("<div class='item'><span class='item-label'>举报说明:</span>").append(escapeHtml(rc.getDescription())).append("</div>");
        sb.append("<div class='item'><span class='item-label'>状态:</span>").append(rc.getStatus()).append("</div>");
        sb.append("<div class='item'><span class='item-label'>裁决结果:</span>").append(rc.getDecision() != null ? rc.getDecision() : "待裁决").append("</div>");
        if (rc.getDecisionReason() != null) {
            sb.append("<div class='item'><span class='item-label'>裁决理由:</span>").append(escapeHtml(rc.getDecisionReason())).append("</div>");
        }
        sb.append("<div class='item'><span class='item-label'>裁决时间:</span>").append(rc.getDecidedAt() != null ? rc.getDecidedAt() : "未裁决").append("</div>");
        sb.append("<div class='item'><span class='item-label'>创建时间:</span>").append(rc.getCreatedAt()).append("</div>");
        sb.append("</div>");

        // 作品信息（侵权作品 + 被侵权作品）
        sb.append("<div class='section'><h3>二、作品信息</h3>");
        // 被侵权作品
        if (rc.getTargetWorkId() != null) {
            Work victim = workMapper.selectById(rc.getTargetWorkId());
            if (victim != null) {
                sb.append("<div class='item'><span class='item-label'>被侵权作品ID:</span>").append(victim.getId()).append("</div>");
                sb.append("<div class='item'><span class='item-label'>被侵权作品标题:</span>").append(escapeHtml(victim.getTitle())).append("</div>");
                sb.append("<div class='item'><span class='item-label'>被侵权作品文件哈希:</span>").append(victim.getFileHashSha256()).append("</div>");
            }
        }
        // 侵权作品（从 infringingUrl 中解析 ID）
        try {
            String infrWorkIdStr = rc.getInfringingUrl();
            if (infrWorkIdStr != null && !infrWorkIdStr.isEmpty()) {
                Long infrWorkId = Long.parseLong(infrWorkIdStr);
                Work infrWork = workMapper.selectById(infrWorkId);
                if (infrWork != null) {
                    sb.append("<div class='item'><span class='item-label'>侵权作品ID:</span>").append(infrWork.getId()).append("</div>");
                    sb.append("<div class='item'><span class='item-label'>侵权作品标题:</span>").append(escapeHtml(infrWork.getTitle())).append("</div>");
                    sb.append("<div class='item'><span class='item-label'>侵权作品文件哈希:</span>").append(infrWork.getFileHashSha256()).append("</div>");
                }
            }
        } catch (Exception ignore) {
            // 解析失败不影响主流程
        }
        sb.append("</div>");

        // 举报截图证据
        List<ReportEvidence> evidences = reportEvidenceMapper.selectList(
                new LambdaQueryWrapper<ReportEvidence>()
                        .eq(ReportEvidence::getReportId, rc.getId())
                        .orderByAsc(ReportEvidence::getCreatedAt));
        if (evidences != null && !evidences.isEmpty()) {
            sb.append("<div class='section'><h3>三、举报截图证据</h3>");
            for (ReportEvidence e : evidences) {
                sb.append("<div class='evidence'>");
                sb.append("<div><span class='item-label'>类型:</span>").append(e.getEvidenceType()).append("</div>");
                sb.append("<div><span class='item-label'>文件URL:</span>").append(escapeHtml(e.getFileUrl())).append("</div>");
                sb.append("<div><span class='item-label'>文件哈希(SHA-256):</span>").append(e.getFileHashSha256()).append("</div>");
                sb.append("</div>");
            }
            sb.append("</div>");
        }

        sb.append("</body></html>");

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        convertHtmlToPdfWithFonts(sb.toString(), baos);
        byte[] unsignedPdf = baos.toByteArray();

        KeyPair kp = CertUtil.generateKeyPair();
        X509Certificate cert = CertUtil.generateCert("DRP_PLATFORM", kp.getPublic(), kp.getPrivate());
        return signPdf(unsignedPdf, kp.getPrivate(), new Certificate[]{cert});
    }
    /**
     * 围绕侵权作品收集合同行为的 PDF 证据。
     * 这样证据包不只展示侵权事实，还能补充交易与授权背景。
     */
    private byte[] loadContractPdfForInfringingWork(ReportCase rc) {
        try {
            String infrWorkIdStr = rc.getInfringingUrl();
            if (infrWorkIdStr == null || infrWorkIdStr.isEmpty()) {
                log.info("[EvidencePack] loadContractPdfForInfringingWork: infringingUrl 为空, reportId={}", rc.getId());
                return null;
            }
            Long infrWorkId = Long.parseLong(infrWorkIdStr);
            log.info("[EvidencePack] loadContractPdfForInfringingWork: 准备按侵权作品ID查订单, reportId={}, infrWorkId={}", rc.getId(), infrWorkId);
            // 查找包含该侵权作品的订单项
            List<TradeOrderItem> items = orderItemMapper.selectList(
                    new LambdaQueryWrapper<TradeOrderItem>()
                            .eq(TradeOrderItem::getWorkId, infrWorkId));
            if (items == null || items.isEmpty()) {
                log.info("[EvidencePack] loadContractPdfForInfringingWork: 未找到任何订单项, reportId={}, infrWorkId={}", rc.getId(), infrWorkId);
                return null;
            }

            List<Long> orderIds = new ArrayList<>();
            for (TradeOrderItem item : items) {
                if (item.getOrderId() != null && !orderIds.contains(item.getOrderId())) {
                    orderIds.add(item.getOrderId());
                }
            }
            if (orderIds.isEmpty()) {
                log.info("[EvidencePack] loadContractPdfForInfringingWork: 订单项中无有效订单ID, reportId={}", rc.getId());
                return null;
            }

        // 直接按订单ID集合在合同表中查找最新的一份合同（避免选中未生成合同的 CREATED 订单）
        List<Contract> contracts = contractMapper.selectList(
                new LambdaQueryWrapper<Contract>()
                        .in(Contract::getOrderId, orderIds)
                        .orderByDesc(Contract::getCreatedAt));
        if (contracts == null || contracts.isEmpty()) {
            log.info("[EvidencePack] loadContractPdfForInfringingWork: 未找到任何合同记录, reportId={}, orderIds={}", rc.getId(), orderIds);
            return null;
        }
        Contract contract = contracts.get(0);
            String fullPath = resolveContractPdfPath(contract);
            if (fullPath == null) {
                log.warn("[EvidencePack] loadContractPdfForInfringingWork: 未能解析合同PDF路径, reportId={}, contractId={}", rc.getId(), contract.getId());
                return null;
            }
            log.info("[EvidencePack] loadContractPdfForInfringingWork: 准备读取合同PDF, reportId={}, contractId={}, fullPath={}",
                    rc.getId(), contract.getId(), fullPath);
            File file = new File(fullPath);
            if (!file.exists() || !file.isFile()) {
                log.warn("[EvidencePack] loadContractPdfForInfringingWork: 合同PDF文件不存在, fullPath={}", fullPath);
                return null;
            }
            return Files.readAllBytes(file.toPath());
        } catch (Exception e) {
            log.warn("Failed to load infringing work contract PDF for report {}: {}", rc.getId(), e.getMessage());
            return null;
        }
    }

    /**
     * 生成「举报记录」PDF，仅包含举报工单关键信息。
     */
    private byte[] generateReportRecordPdf(ReportCase rc) throws Exception {
        StringBuilder sb = new StringBuilder();
        sb.append("<html><head><meta charset='UTF-8'><style>");
        sb.append("body{font-family:'SimSun','宋体',Arial,sans-serif;font-size:12px;line-height:1.6;margin:20px;color:#333;}");
        sb.append(".header{text-align:center;font-size:20px;font-weight:bold;margin-bottom:30px;border-bottom:2px solid #000;padding-bottom:10px;}");
        sb.append(".section{margin-top:25px;border-top:1px solid #ccc;padding-top:15px;}");
        sb.append(".item{margin-bottom:8px;}");
        sb.append(".item-label{font-weight:bold;display:inline-block;width:120px;}");
        sb.append(".evidence{margin:4px 0;padding:6px 8px;border-left:3px solid #0066cc;background:#f5f5f5;font-size:11px;}");
        sb.append("</style></head><body>");

        sb.append("<div class='header'>维权举报记录（Report Record）</div>");
        sb.append("<div class='section'><h3>一、基本信息</h3>");
        sb.append("<div class='item'><span class='item-label'>举报ID:</span>").append(rc.getId()).append("</div>");
        sb.append("<div class='item'><span class='item-label'>工单号:</span>").append(rc.getReportNo()).append("</div>");
        sb.append("<div class='item'><span class='item-label'>举报人ID:</span>").append(rc.getReporterId()).append("</div>");
        sb.append("<div class='item'><span class='item-label'>被举报作品ID:</span>").append(rc.getTargetWorkId()).append("</div>");
        sb.append("<div class='item'><span class='item-label'>侵权链接:</span>").append(escapeHtml(rc.getInfringingUrl())).append("</div>");
        sb.append("<div class='item'><span class='item-label'>描述:</span>").append(escapeHtml(rc.getDescription())).append("</div>");
        sb.append("<div class='item'><span class='item-label'>状态:</span>").append(rc.getStatus()).append("</div>");
        sb.append("<div class='item'><span class='item-label'>裁决结果:</span>").append(rc.getDecision() != null ? rc.getDecision() : "待裁决").append("</div>");
        if (rc.getDecisionReason() != null) {
            sb.append("<div class='item'><span class='item-label'>裁决理由:</span>").append(escapeHtml(rc.getDecisionReason())).append("</div>");
        }
        sb.append("<div class='item'><span class='item-label'>裁决时间:</span>").append(rc.getDecidedAt() != null ? rc.getDecidedAt() : "未裁决").append("</div>");
        sb.append("<div class='item'><span class='item-label'>创建时间:</span>").append(rc.getCreatedAt()).append("</div>");
        sb.append("</div>");

        // 二、作品信息（与申诉详情 PDF 保持一致的结构）
        sb.append("<div class='section'><h3>二、作品信息</h3>");
        // 被侵权作品
        if (rc.getTargetWorkId() != null) {
            Work victim = workMapper.selectById(rc.getTargetWorkId());
            if (victim != null) {
                sb.append("<div class='item'><span class='item-label'>被侵权作品ID:</span>").append(victim.getId()).append("</div>");
                sb.append("<div class='item'><span class='item-label'>被侵权作品标题:</span>").append(escapeHtml(victim.getTitle())).append("</div>");
                sb.append("<div class='item'><span class='item-label'>被侵权作品类型:</span>").append(victim.getWorkType()).append("</div>");
                sb.append("<div class='item'><span class='item-label'>被侵权作品文件哈希:</span>").append(victim.getFileHashSha256()).append("</div>");
                sb.append("<div class='item'><span class='item-label'>被侵权作品状态:</span>").append(victim.getStatus()).append("</div>");
            }
        }
        // 侵权作品（从 infringingUrl 中解析 ID）
        try {
            String infrWorkIdStr = rc.getInfringingUrl();
            if (infrWorkIdStr != null && !infrWorkIdStr.isEmpty()) {
                Long infrWorkId = Long.parseLong(infrWorkIdStr);
                Work infrWork = workMapper.selectById(infrWorkId);
                if (infrWork != null) {
                    sb.append("<div class='item'><span class='item-label'>侵权作品ID:</span>").append(infrWork.getId()).append("</div>");
                    sb.append("<div class='item'><span class='item-label'>侵权作品标题:</span>").append(escapeHtml(infrWork.getTitle())).append("</div>");
                    sb.append("<div class='item'><span class='item-label'>侵权作品类型:</span>").append(infrWork.getWorkType()).append("</div>");
                    sb.append("<div class='item'><span class='item-label'>侵权作品文件哈希:</span>").append(infrWork.getFileHashSha256()).append("</div>");
                    sb.append("<div class='item'><span class='item-label'>侵权作品状态:</span>").append(infrWork.getStatus()).append("</div>");
                }
            }
        } catch (Exception ignore) {
            // 解析失败不影响主流程
        }
        sb.append("</div>");

        // 三、举报证据材料列表
        List<ReportEvidence> evidences = reportEvidenceMapper.selectList(
                new LambdaQueryWrapper<ReportEvidence>()
                        .eq(ReportEvidence::getReportId, rc.getId())
                        .orderByAsc(ReportEvidence::getCreatedAt));
        if (evidences != null && !evidences.isEmpty()) {
            sb.append("<div class='section'><h3>三、举报证据材料</h3>");
            for (ReportEvidence e : evidences) {
                sb.append("<div class='evidence'>");
                sb.append("<div><span class='item-label'>类型:</span>").append(e.getEvidenceType()).append("</div>");
                sb.append("<div><span class='item-label'>文件URL:</span>").append(escapeHtml(e.getFileUrl())).append("</div>");
                sb.append("<div><span class='item-label'>文件哈希(SHA-256):</span>").append(e.getFileHashSha256()).append("</div>");
                sb.append("</div>");
            }
            sb.append("</div>");
        }

        sb.append("</body></html>");

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        convertHtmlToPdfWithFonts(sb.toString(), baos);
        byte[] unsignedPdf = baos.toByteArray();

        KeyPair kp = CertUtil.generateKeyPair();
        X509Certificate cert = CertUtil.generateCert("DRP_PLATFORM", kp.getPublic(), kp.getPrivate());
        return signPdf(unsignedPdf, kp.getPrivate(), new Certificate[]{cert});
    }
    /**
     * 围绕举报案件收集合同 PDF。
     * 当案件涉及授权链路时，这部分材料有助于提高证据的完整性。
     */
    private byte[] loadContractPdfForReport(ReportCase rc) {
        try {
            if (rc.getTargetWorkId() == null) {
                log.info("[EvidencePack] loadContractPdfForReport: targetWorkId 为空, reportId={}", rc.getId());
                return null;
            }

            // 查找包含该作品的订单项
            List<TradeOrderItem> items = orderItemMapper.selectList(
                    new LambdaQueryWrapper<TradeOrderItem>()
                            .eq(TradeOrderItem::getWorkId, rc.getTargetWorkId()));
            if (items == null || items.isEmpty()) {
                log.info("[EvidencePack] loadContractPdfForReport: 未找到任何订单项, reportId={}, targetWorkId={}", rc.getId(), rc.getTargetWorkId());
                return null;
            }

            // 收集订单ID
            List<Long> orderIds = new ArrayList<>();
            for (TradeOrderItem item : items) {
                if (item.getOrderId() != null && !orderIds.contains(item.getOrderId())) {
                    orderIds.add(item.getOrderId());
                }
            }
            if (orderIds.isEmpty()) {
                log.info("[EvidencePack] loadContractPdfForReport: 订单项中无有效订单ID, reportId={}", rc.getId());
                return null;
            }

        // 直接按订单ID集合在合同表中查找最新的一份合同（避免选中未生成合同的 CREATED 订单）
        List<Contract> contracts = contractMapper.selectList(
                new LambdaQueryWrapper<Contract>()
                        .in(Contract::getOrderId, orderIds)
                        .orderByDesc(Contract::getCreatedAt));
        if (contracts == null || contracts.isEmpty()) {
            log.info("[EvidencePack] loadContractPdfForReport: 未找到任何合同记录, reportId={}, orderIds={}", rc.getId(), orderIds);
            return null;
        }

        Contract contract = contracts.get(0);
        String fullPath = resolveContractPdfPath(contract);
        if (fullPath == null) {
            log.warn("[EvidencePack] loadContractPdfForReport: 未能解析合同PDF路径, reportId={}, contractId={}", rc.getId(), contract.getId());
            return null;
        }
        log.info("[EvidencePack] loadContractPdfForReport: 准备读取合同PDF, reportId={}, contractId={}, fullPath={}",
                rc.getId(), contract.getId(), fullPath);
            File file = new File(fullPath);
            if (!file.exists() || !file.isFile()) {
                log.warn("[EvidencePack] loadContractPdfForReport: 合同PDF文件不存在, fullPath={}", fullPath);
                return null;
            }
            return Files.readAllBytes(file.toPath());
        } catch (Exception e) {
            log.warn("Failed to load contract PDF for report {}: {}", rc.getId(), e.getMessage());
            return null;
        }
    }
    /**
     * 通过作品 ID 反查相关合同。
     * 这是证据聚合中复用频率较高的基础查询。
     */
    private List<Contract> findContractsByWorkId(Long workId) {
        List<Contract> result = new ArrayList<>();
        if (workId == null) {
            log.info("[EvidencePack] findContractsByWorkId: workId 为空");
            return result;
        }

        // 1. 查找包含该作品的所有订单项
        List<TradeOrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<TradeOrderItem>()
                        .eq(TradeOrderItem::getWorkId, workId));
        if (items == null || items.isEmpty()) {
            log.info("[EvidencePack] findContractsByWorkId: 未找到任何订单项, workId={}", workId);
            return result;
        }

        // 2. 收集订单ID
        List<Long> orderIds = new ArrayList<>();
        for (TradeOrderItem item : items) {
            if (item.getOrderId() != null && !orderIds.contains(item.getOrderId())) {
                orderIds.add(item.getOrderId());
            }
        }
        if (orderIds.isEmpty()) {
            log.info("[EvidencePack] findContractsByWorkId: 订单项中无有效订单ID, workId={}", workId);
            return result;
        }

        // 3. 查询这些订单对应的合同（一个订单一份合同）
        List<Contract> contracts = contractMapper.selectList(
                new LambdaQueryWrapper<Contract>()
                        .in(Contract::getOrderId, orderIds)
                        .orderByDesc(Contract::getCreatedAt));
        if (contracts != null && !contracts.isEmpty()) {
            log.info("[EvidencePack] findContractsByWorkId: 找到 {} 份合同, workId={}, orderIds={}", contracts.size(), workId, orderIds);
            result.addAll(contracts);
        } else {
            log.info("[EvidencePack] findContractsByWorkId: 未找到任何合同记录, workId={}, orderIds={}", workId, orderIds);
        }
        return result;
    }
    /**
     * 统一读取单份合同 PDF 的二进制内容。
     * 把文件读取细节封装起来，便于上层直接专注于打包逻辑。
     */
    private byte[] loadContractPdfBytes(Contract contract) {
        if (contract == null) {
            log.info("[EvidencePack] loadContractPdfBytes: 合同为空");
            return null;
        }
        try {
            String fullPath = resolveContractPdfPath(contract);
            if (fullPath == null) {
                log.warn("[EvidencePack] loadContractPdfBytes: 未能解析合同PDF路径, contractId={}", contract.getId());
                return null;
            }
            log.info("[EvidencePack] loadContractPdfBytes: 准备读取合同PDF, contractId={}, fullPath={}",
                    contract.getId(), fullPath);
            File file = new File(fullPath);
            if (!file.exists() || !file.isFile()) {
                log.warn("[EvidencePack] loadContractPdfBytes: 合同PDF文件不存在, fullPath={}", fullPath);
                return null;
            }
            return Files.readAllBytes(file.toPath());
        } catch (Exception e) {
            log.warn("Failed to load contract PDF for contract {}: {}", contract.getId(), e.getMessage());
            return null;
        }
    }
    /**
     * 解析合同 PDF 的真实落盘路径。
     * 这里兼容相对路径、绝对路径和历史数据的不同存储方式。
     */
    private String resolveContractPdfPath(Contract contract) {
        if (contract == null) {
            return null;
        }

        // 路径1：与 ContractServiceImpl.generateContractPdf 写入路径保持一致
        if (contract.getContractNo() != null && !contract.getContractNo().isEmpty()) {
            String path1 = uploadPath + File.separator + "contracts" + File.separator + contract.getContractNo() + ".pdf";
            File f1 = new File(path1);
            if (f1.exists() && f1.isFile()) {
                log.debug("[EvidencePack] resolveContractPdfPath: 命中基于contractNo的路径, contractId={}, path={}", contract.getId(), path1);
                return path1;
            }
        }

        // 路径2：根据 pdfUrl（数据库中保存的相对URL）推导
        String pdfUrl = contract.getPdfUrl();
        if (pdfUrl != null && !pdfUrl.isEmpty()) {
            String normalized = pdfUrl.replace("\\", "/");
            String path2;
            if (normalized.startsWith("/")) {
                // e.g. "/uploads/contracts/CONxxx.pdf" → uploadPath + "/uploads/contracts/CONxxx.pdf"
                path2 = uploadPath + normalized;
            } else {
                path2 = uploadPath + File.separator + normalized;
            }
            File f2 = new File(path2);
            if (f2.exists() && f2.isFile()) {
                log.debug("[EvidencePack] resolveContractPdfPath: 命中基于pdfUrl的路径, contractId={}, pdfUrl={}, path={}",
                        contract.getId(), pdfUrl, path2);
                return path2;
            }
            log.warn("[EvidencePack] resolveContractPdfPath: 基于pdfUrl的路径不存在, contractId={}, pdfUrl={}, resolvedPath={}",
                    contract.getId(), pdfUrl, path2);
        }

        // 两种方式都没找到
        log.warn("[EvidencePack] resolveContractPdfPath: 未找到合同PDF文件, contractId={}, contractNo={}, pdfUrl={}",
                contract.getId(), contract.getContractNo(), contract.getPdfUrl());
        return null;
    }
    /**
     * 把不同业务来源的数据汇总成 HTML。
     * 后续的 PDF 生成本质上依赖这里产出的结构化说明文档。
     */
    private String aggregateDataToHtml(String type, Long id, EvidencePackage pack) {
        StringBuilder sb = new StringBuilder();
        sb.append("<html><head><meta charset='UTF-8'><style>");
        sb.append("body{font-family:'SimSun','宋体',Arial,sans-serif;font-size:12px;line-height:1.6;margin:20px;color:#333;}");
        sb.append(".header{text-align:center;font-size:20px;font-weight:bold;margin-bottom:30px;border-bottom:2px solid #000;padding-bottom:10px;}");
        sb.append(".section{margin-top:25px;border-top:1px solid #ccc;padding-top:15px;}");
        sb.append(".section h3{font-size:16px;margin-bottom:10px;color:#000;}");
        sb.append(".item{margin-bottom:8px;}");
        sb.append(".item-label{font-weight:bold;display:inline-block;width:120px;}");
        sb.append(".evidence-item{background:#f5f5f5;padding:10px;margin:5px 0;border-left:3px solid #0066cc;}");
        sb.append("table{border-collapse:collapse;width:100%;margin:10px 0;}");
        sb.append("table th,table td{border:1px solid #ddd;padding:8px;text-align:left;}");
        sb.append("table th{background-color:#f2f2f2;font-weight:bold;}");
        sb.append(".footer{margin-top:40px;padding-top:20px;border-top:1px solid #ccc;font-size:10px;color:#666;}");
        sb.append("</style></head><body>");
        
        // 标题
        sb.append("<div class='header'>数字作品确权与授权交易平台<br/>司法证据包 (Evidence Package)</div>");
        
        // 基本信息
        sb.append("<div class='section'><h3>一、证据包基本信息</h3>");
        sb.append("<div class='item'><span class='item-label'>证据包编号:</span>").append(pack.getPackageNo()).append("</div>");
        sb.append("<div class='item'><span class='item-label'>申请人ID:</span>").append(pack.getRequestUserId()).append("</div>");
        sb.append("<div class='item'><span class='item-label'>关联业务类型:</span>").append(type).append("</div>");
        sb.append("<div class='item'><span class='item-label'>关联业务ID:</span>").append(pack.getRelatedId()).append("</div>");
        sb.append("<div class='item'><span class='item-label'>生成时间:</span>").append(LocalDateTime.now()).append("</div>");
        sb.append("</div>");

        // 根据类型聚合数据
        if ("WORK".equals(type)) {
            aggregateWorkData(sb, id, pack);
        } else if ("ORDER".equals(type)) {
            aggregateOrderData(sb, id, pack);
        } else if ("REPORT".equals(type)) {
            aggregateReportData(sb, id, pack);
        }

        // 存证记录摘要
        aggregateEvidenceRecords(sb, type, id, pack);

        // 页脚
        sb.append("<div class='footer'>");
        sb.append("<p>本证据包由数字作品确权与授权交易平台自动生成，包含完整的存证记录、合同、订单及授权信息。</p>");
        sb.append("<p>PDF哈希值(SHA-256): ").append(pack.getPdfHashSha256() != null ? pack.getPdfHashSha256() : "生成中...").append("</p>");
        sb.append("<p>本证据包已进行数字签名，可用于司法诉讼。</p>");
        sb.append("</div>");

        sb.append("</body></html>");
        return sb.toString();
    }
    /**
     * 汇总作品相关证据。
     * 包括作品基本信息、作者信息、文件指纹以及链上存证情况。
     */
    private void aggregateWorkData(StringBuilder sb, Long workId, EvidencePackage pack) {
        Work work = workMapper.selectById(workId);
        if (work != null) {
            sb.append("<div class='section'><h3>二、作品信息</h3>");
            sb.append("<div class='item'><span class='item-label'>作品ID:</span>").append(work.getId()).append("</div>");
            sb.append("<div class='item'><span class='item-label'>标题:</span>").append(escapeHtml(work.getTitle())).append("</div>");
            sb.append("<div class='item'><span class='item-label'>作品类型:</span>").append(work.getWorkType()).append("</div>");
            sb.append("<div class='item'><span class='item-label'>文件哈希(SHA-256):</span>").append(work.getFileHashSha256()).append("</div>");
            sb.append("<div class='item'><span class='item-label'>价格:</span>").append(work.getPriceAmount()).append(" ").append(work.getCurrency()).append("</div>");
            sb.append("<div class='item'><span class='item-label'>状态:</span>").append(work.getStatus()).append("</div>");
            sb.append("<div class='item'><span class='item-label'>创建时间:</span>").append(work.getCreatedAt()).append("</div>");
            sb.append("</div>");
            addPackageItem(pack.getId(), "WORK", work.getId(), work.getFileHashSha256(), null);
        }
    }
    /**
     * 汇总订单相关证据。
     * 会把订单头、订单项、买卖双方和授权信息编排进证据正文。
     */
    private void aggregateOrderData(StringBuilder sb, Long orderId, EvidencePackage pack) {
        TradeOrder order = orderMapper.selectById(orderId);
        if (order != null) {
            sb.append("<div class='section'><h3>二、交易订单信息</h3>");
            sb.append("<div class='item'><span class='item-label'>订单ID:</span>").append(order.getId()).append("</div>");
            sb.append("<div class='item'><span class='item-label'>订单号:</span>").append(order.getOrderNo()).append("</div>");
            sb.append("<div class='item'><span class='item-label'>买家ID:</span>").append(order.getBuyerId()).append("</div>");
            sb.append("<div class='item'><span class='item-label'>总金额:</span>").append(order.getTotalAmount()).append(" CNY").append("</div>");
            sb.append("<div class='item'><span class='item-label'>状态:</span>").append(order.getStatus()).append("</div>");
            sb.append("<div class='item'><span class='item-label'>支付时间:</span>").append(order.getPaidAt() != null ? order.getPaidAt() : "未支付").append("</div>");
            sb.append("</div>");
            addPackageItem(pack.getId(), "ORDER", order.getId(), null, null);

            // 订单项（作品授权信息）
            List<TradeOrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<TradeOrderItem>().eq(TradeOrderItem::getOrderId, orderId));
            if (!items.isEmpty()) {
                sb.append("<div class='section'><h3>三、订单项（授权信息）</h3>");
                sb.append("<table>");
                sb.append("<tr><th>作品ID</th><th>价格</th><th>授权范围</th><th>授权到期时间</th></tr>");
                for (TradeOrderItem item : items) {
                    sb.append("<tr>");
                    sb.append("<td>").append(item.getWorkId()).append("</td>");
                    sb.append("<td>").append(item.getPrice()).append("</td>");
                    sb.append("<td>").append(item.getLicenseScope() != null ? item.getLicenseScope() : "未指定").append("</td>");
                    sb.append("<td>").append(item.getLicenseExpireAt() != null ? item.getLicenseExpireAt() : "永久").append("</td>");
                    sb.append("</tr>");
                    
                    // 查询授权令牌
                    LicenseToken token = licenseTokenMapper.selectOne(
                        new LambdaQueryWrapper<LicenseToken>().eq(LicenseToken::getOrderId, orderId));
                    if (token != null) {
                        addPackageItem(pack.getId(), "LICENSE_TOKEN", token.getId(), token.getTokenHashSha256(), null);
                    }
                }
                sb.append("</table></div>");
            }

            // 合同信息
            Contract contract = contractMapper.selectOne(
                new LambdaQueryWrapper<Contract>().eq(Contract::getOrderId, orderId));
            if (contract != null) {
                sb.append("<div class='section'><h3>四、电子合同信息</h3>");
                sb.append("<div class='item'><span class='item-label'>合同ID:</span>").append(contract.getId()).append("</div>");
                sb.append("<div class='item'><span class='item-label'>合同编号:</span>").append(contract.getContractNo()).append("</div>");
                sb.append("<div class='item'><span class='item-label'>文件哈希(SHA-256):</span>").append(contract.getFileHashSha256()).append("</div>");
                sb.append("<div class='item'><span class='item-label'>状态:</span>").append(contract.getStatus()).append("</div>");
                sb.append("<div class='item'><span class='item-label'>创建时间:</span>").append(contract.getCreatedAt()).append("</div>");
                sb.append("</div>");
                addPackageItem(pack.getId(), "CONTRACT", contract.getId(), contract.getFileHashSha256(), null);
            }
        }
    }
    /**
     * 汇总举报案件相关证据。
     * 会把举报事实、附件、裁决过程、处罚结果等治理链路统一组织起来。
     */
    private void aggregateReportData(StringBuilder sb, Long reportId, EvidencePackage pack) {
        ReportCase rc = reportMapper.selectById(reportId);
        if (rc != null) {
            sb.append("<div class='section'><h3>二、维权举报信息</h3>");
            sb.append("<div class='item'><span class='item-label'>举报ID:</span>").append(rc.getId()).append("</div>");
            sb.append("<div class='item'><span class='item-label'>工单号:</span>").append(rc.getReportNo()).append("</div>");
            sb.append("<div class='item'><span class='item-label'>举报人ID:</span>").append(rc.getReporterId()).append("</div>");
            sb.append("<div class='item'><span class='item-label'>被侵权作品ID:</span>").append(rc.getTargetWorkId() != null ? rc.getTargetWorkId() : "未指定").append("</div>");
            sb.append("<div class='item'><span class='item-label'>侵权作品ID:</span>").append(escapeHtml(rc.getInfringingUrl())).append("</div>");
            sb.append("<div class='item'><span class='item-label'>描述:</span>").append(escapeHtml(rc.getDescription())).append("</div>");
            sb.append("<div class='item'><span class='item-label'>状态:</span>").append(rc.getStatus()).append("</div>");
            sb.append("<div class='item'><span class='item-label'>裁决结果:</span>").append(rc.getDecision() != null ? rc.getDecision() : "待裁决").append("</div>");
            if (rc.getDecisionReason() != null) {
                sb.append("<div class='item'><span class='item-label'>裁决理由:</span>").append(escapeHtml(rc.getDecisionReason())).append("</div>");
            }
            sb.append("<div class='item'><span class='item-label'>裁决时间:</span>").append(rc.getDecidedAt() != null ? rc.getDecidedAt() : "未裁决").append("</div>");
            sb.append("</div>");
            addPackageItem(pack.getId(), "REPORT", rc.getId(), null, null);

            // 补充作品详情与确权存证信息
            sb.append("<div class='section'><h3>三、作品详情与确权信息</h3>");
            // 被侵权作品
            if (rc.getTargetWorkId() != null) {
                Work victim = workMapper.selectById(rc.getTargetWorkId());
                if (victim != null) {
                    appendWorkDetailWithEvidence(sb, "被侵权作品", victim);
                }
            }
            // 侵权作品（从 infringingUrl 中解析 ID）
            try {
                String infrWorkIdStr = rc.getInfringingUrl();
                if (infrWorkIdStr != null && !infrWorkIdStr.isEmpty()) {
                    Long infrWorkId = Long.parseLong(infrWorkIdStr);
                    Work infrWork = workMapper.selectById(infrWorkId);
                    if (infrWork != null) {
                        appendWorkDetailWithEvidence(sb, "侵权作品", infrWork);
                    }
                }
            } catch (Exception ignore) {
                // 解析失败不影响主流程
            }
            sb.append("</div>");
        }
    }
    /**
     * 把单个作品详情和其存证信息写入文档片段。
     * 这样可以避免多处重复拼接作品与证据的说明文本。
     */
    private void appendWorkDetailWithEvidence(StringBuilder sb, String labelPrefix, Work work) {
        sb.append("<div class='item'><span class='item-label'>").append(labelPrefix).append("ID:</span>")
                .append(work.getId()).append("</div>");
        sb.append("<div class='item'><span class='item-label'>").append(labelPrefix).append("标题:</span>")
                .append(escapeHtml(work.getTitle())).append("</div>");
        sb.append("<div class='item'><span class='item-label'>").append(labelPrefix).append("类型:</span>")
                .append(work.getWorkType()).append("</div>");
        sb.append("<div class='item'><span class='item-label'>").append(labelPrefix).append("文件哈希:</span>")
                .append(work.getFileHashSha256()).append("</div>");
        sb.append("<div class='item'><span class='item-label'>").append(labelPrefix).append("状态:</span>")
                .append(work.getStatus()).append("</div>");

        // 查询该作品的确权存证记录（bizType=WORK, bizId=workId）
        List<EvidenceRecord> records = evidenceRecordMapper.selectList(
                new LambdaQueryWrapper<EvidenceRecord>()
                        .eq(EvidenceRecord::getBizType, "WORK")
                        .eq(EvidenceRecord::getBizId, work.getId())
                        .orderByDesc(EvidenceRecord::getCreatedAt)
        );
        if (records != null && !records.isEmpty()) {
            EvidenceRecord er = records.get(0);
            sb.append("<div class='item'><span class='item-label'>").append(labelPrefix)
                    .append("确权存证哈希:</span>")
                    .append(er.getEvidenceHashSha256()).append("</div>");
            sb.append("<div class='item'><span class='item-label'>").append(labelPrefix)
                    .append("链上交易哈希:</span>")
                    .append(er.getTxHash() != null ? er.getTxHash() : "N/A").append("</div>");
            sb.append("<div class='item'><span class='item-label'>").append(labelPrefix)
                    .append("区块号:</span>")
                    .append(er.getBlockNumber() != null ? er.getBlockNumber() : "N/A").append("</div>");
            sb.append("<div class='item'><span class='item-label'>").append(labelPrefix)
                    .append("区块浏览器:</span>")
                    .append(er.getExplorerUrl() != null ? escapeHtml(er.getExplorerUrl()) : "N/A").append("</div>");
        } else {
            sb.append("<div class='item'><span class='item-label'>").append(labelPrefix)
                    .append("确权存证:</span>未上链</div>");
        }
    }

    /**
     * 生成「合同清单」PDF：列出所有相关合同及其链上存证信息。
     */
    private byte[] generateContractListPdf(List<Contract> contracts) throws Exception {
        StringBuilder sb = new StringBuilder();
        sb.append("<html><head><meta charset='UTF-8'><style>");
        sb.append("body{font-family:'SimSun','宋体',Arial,sans-serif;font-size:12px;line-height:1.6;margin:20px;color:#333;}");
        sb.append(".header{text-align:center;font-size:20px;font-weight:bold;margin-bottom:30px;border-bottom:2px solid #000;padding-bottom:10px;}");
        sb.append("table{border-collapse:collapse;width:100%;margin:10px 0;}");
        sb.append("table th,table td{border:1px solid #ddd;padding:6px 8px;text-align:left;font-size:11px;}");
        sb.append("table th{background-color:#f2f2f2;font-weight:bold;}");
        sb.append("</style></head><body>");

        sb.append("<div class='header'>合同清单（Contract Summary）</div>");

        sb.append("<table>");
        sb.append("<tr>")
                .append("<th>序号</th>")
                .append("<th>合同编号</th>")
                .append("<th>上链状态</th>")
                .append("<th>存证哈希</th>")
                .append("<th>交易哈希</th>")
                .append("<th>区块号</th>")
                .append("</tr>");

        int idx = 1;
        for (Contract c : contracts) {
            if (c == null) continue;

            // 查询合同存证记录（bizType=CONTRACT, bizId=contractId）
            List<EvidenceRecord> ers = evidenceRecordMapper.selectList(
                    new LambdaQueryWrapper<EvidenceRecord>()
                            .eq(EvidenceRecord::getBizType, "CONTRACT")
                            .eq(EvidenceRecord::getBizId, c.getId())
                            .orderByDesc(EvidenceRecord::getCreatedAt)
            );
            EvidenceRecord er = (ers != null && !ers.isEmpty()) ? ers.get(0) : null;

            String onChainStatus = "未上链";
            String evidenceHash = "";
            String txHash = "";
            String blockNumber = "";
            if (er != null) {
                onChainStatus = er.getStatus() != null ? er.getStatus() : "SUCCESS";
                evidenceHash = er.getEvidenceHashSha256() != null ? er.getEvidenceHashSha256() : "";
                txHash = er.getTxHash() != null ? er.getTxHash() : "";
                blockNumber = er.getBlockNumber() != null ? String.valueOf(er.getBlockNumber()) : "";
            }

            sb.append("<tr>");
            sb.append("<td>").append(idx++).append("</td>");
            sb.append("<td>").append(c.getContractNo() != null ? c.getContractNo() : "").append("</td>");
            sb.append("<td>").append(onChainStatus).append("</td>");
            sb.append("<td>").append(evidenceHash).append("</td>");
            sb.append("<td>").append(txHash).append("</td>");
            sb.append("<td>").append(blockNumber).append("</td>");
            sb.append("</tr>");
        }
        sb.append("</table>");
        sb.append("</body></html>");

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        convertHtmlToPdfWithFonts(sb.toString(), baos);
        byte[] unsignedPdf = baos.toByteArray();

        KeyPair kp = CertUtil.generateKeyPair();
        X509Certificate cert = CertUtil.generateCert("DRP_PLATFORM", kp.getPublic(), kp.getPrivate());
        return signPdf(unsignedPdf, kp.getPrivate(), new Certificate[]{cert});
    }
    /**
     * 汇总指定业务对象的链上证据记录。
     * 重点输出 txHash、区块高度和浏览器地址等可信字段。
     */
    private void aggregateEvidenceRecords(StringBuilder sb, String bizType, Long bizId, EvidencePackage pack) {
        // 查询相关的存证记录
        List<EvidenceRecord> evidenceRecords = evidenceRecordMapper.selectList(
            new LambdaQueryWrapper<EvidenceRecord>()
                .eq(EvidenceRecord::getBizType, bizType)
                .eq(EvidenceRecord::getBizId, bizId)
                .orderByDesc(EvidenceRecord::getCreatedAt));
        
        // 同时查询证据包本身的存证记录
        List<EvidenceRecord> packEvidenceRecords = evidenceRecordMapper.selectList(
            new LambdaQueryWrapper<EvidenceRecord>()
                .eq(EvidenceRecord::getBizType, "EVIDENCE_PACKAGE")
                .eq(EvidenceRecord::getBizId, pack.getId())
                .orderByDesc(EvidenceRecord::getCreatedAt));

        if (!evidenceRecords.isEmpty() || !packEvidenceRecords.isEmpty()) {
            sb.append("<div class='section'><h3>五、存证记录摘要</h3>");
            
            if (!evidenceRecords.isEmpty()) {
                sb.append("<h4>关联业务存证记录</h4>");
                sb.append("<table>");
                sb.append("<tr><th>存证ID</th><th>业务类型</th><th>存证哈希</th><th>链上交易哈希</th><th>区块号</th><th>状态</th><th>存证时间</th></tr>");
                for (EvidenceRecord er : evidenceRecords) {
                    sb.append("<tr>");
                    sb.append("<td>").append(er.getId()).append("</td>");
                    sb.append("<td>").append(er.getBizType()).append("</td>");
                    sb.append("<td>").append(er.getEvidenceHashSha256() != null ? er.getEvidenceHashSha256().substring(0, Math.min(16, er.getEvidenceHashSha256().length())) + "..." : "N/A").append("</td>");
                    sb.append("<td>").append(er.getTxHash() != null ? er.getTxHash().substring(0, Math.min(16, er.getTxHash().length())) + "..." : "N/A").append("</td>");
                    sb.append("<td>").append(er.getBlockNumber() != null ? er.getBlockNumber() : "N/A").append("</td>");
                    sb.append("<td>").append(er.getStatus()).append("</td>");
                    sb.append("<td>").append(er.getTs() != null ? er.getTs() : er.getCreatedAt()).append("</td>");
                    sb.append("</tr>");
                    addPackageItem(pack.getId(), "EVIDENCE_RECORD", er.getId(), er.getEvidenceHashSha256(), er.getTxHash());
                }
                sb.append("</table>");
            }

            if (!packEvidenceRecords.isEmpty()) {
                sb.append("<h4>证据包存证记录</h4>");
                sb.append("<table>");
                sb.append("<tr><th>存证ID</th><th>存证哈希</th><th>链上交易哈希</th><th>区块号</th><th>状态</th><th>存证时间</th></tr>");
                for (EvidenceRecord er : packEvidenceRecords) {
                    sb.append("<tr>");
                    sb.append("<td>").append(er.getId()).append("</td>");
                    sb.append("<td>").append(er.getEvidenceHashSha256() != null ? er.getEvidenceHashSha256().substring(0, Math.min(16, er.getEvidenceHashSha256().length())) + "..." : "N/A").append("</td>");
                    sb.append("<td>").append(er.getTxHash() != null ? er.getTxHash().substring(0, Math.min(16, er.getTxHash().length())) + "..." : "N/A").append("</td>");
                    sb.append("<td>").append(er.getBlockNumber() != null ? er.getBlockNumber() : "N/A").append("</td>");
                    sb.append("<td>").append(er.getStatus()).append("</td>");
                    sb.append("<td>").append(er.getTs() != null ? er.getTs() : er.getCreatedAt()).append("</td>");
                    sb.append("</tr>");
                }
                sb.append("</table>");
            }
            
            sb.append("</div>");
        }
    }
    /**
     * 对导出文本做 HTML 转义。
     * 这是防止特殊字符破坏 PDF 渲染结构的基础保护步骤。
     */
    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&#39;");
    }
    /**
     * 使用指定字体把 HTML 转换成 PDF。
     * 这样可以在证据导出时稳定支持中文字符。
     */
    private void convertHtmlToPdfWithFonts(String html, OutputStream os) {
        try {
            ConverterProperties props = new ConverterProperties();
            FontProvider fontProvider = new FontProvider();
            // 标准字体 + 系统字体，尽量复用系统中的中文字体（如宋体）
            fontProvider.addStandardPdfFonts();
            fontProvider.addSystemFonts();
            props.setFontProvider(fontProvider);
            props.setCharset("UTF-8");
            HtmlConverter.convertToPdf(html, os, props);
        } catch (Exception e) {
            log.error("Failed to convert HTML to PDF with fonts", e);
            throw new RuntimeException("HTML 转 PDF 失败", e);
        }
    }
    /**
     * 把单个证据子项写入证据包明细表。
     * 这样后续可以清楚追踪这个证据包究竟由哪些材料组成。
     */
    private void addPackageItem(Long packId, String type, Long refId, String hash, String txHash) {
        EvidencePackageItem item = new EvidencePackageItem();
        item.setPackageId(packId);
        item.setItemType(type);
        item.setRefId(refId);
        item.setFileHashSha256(hash);
        item.setTxHash(txHash);
        item.setCreatedAt(LocalDateTime.now());
        itemMapper.insert(item);
    }

    private byte[] signPdf(byte[] src, PrivateKey pk, Certificate[] chain) throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfReader reader = new PdfReader(new ByteArrayInputStream(src));
        PdfSigner signer = new PdfSigner(reader, baos, new StampingProperties());
        
        IExternalSignature signature = new PrivateKeySignature(pk, "SHA-256", "BC");
        IExternalDigest digest = new BouncyCastleDigest();
        
        signer.signDetached(digest, signature, chain, null, null, null, 0, PdfSigner.CryptoStandard.CMS);
        return baos.toByteArray();
    }

    private String calculateSHA256(byte[] data) throws NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(data);
        StringBuilder hexString = new StringBuilder();
        for (byte b : hash) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) hexString.append('0');
            hexString.append(hex);
        }
        return hexString.toString();
    }
}
