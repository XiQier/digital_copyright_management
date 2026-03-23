package com.qukuailian.drp.modules.pki.service;

import com.qukuailian.drp.modules.auth.entity.SysUserCert;
import java.security.cert.X509Certificate;
import java.util.List;
import java.util.Map;

/**
 * CertService 服务接口。
 * 定义该模块对外暴露的核心业务能力，便于控制器依赖抽象、实现类专注具体逻辑。
 */
public interface CertService {

    /**
     * 为用户签发 X.509 证书 (演示版：自动生成密钥对并由平台签发)
     */
    SysUserCert issueCertificate(Long userId);

    /**
     * 绑定浏览器生成的公钥，并为用户签发/更新证书
     * 前端使用 Web Crypto 生成密钥对，本方法使用该公钥生成证书，
     * 这样证书中的公钥就与本地私钥一一对应，可用于真实验签。
     */
    SysUserCert bindPublicKey(Long userId, String publicKeyPem);

    /**
     * 吊销证书
     */
    void revokeCertificate(Long certId);

    /**
     * 获取用户当前有效的证书
     */
    SysUserCert getActiveCertByUserId(Long userId);

    /**
     * 根据指纹获取证书
     */
    SysUserCert getCertByFingerprint(String fingerprint);

    /**
     * 获取用户的签名记录列表
     */
    List<Map<String, Object>> getUserSignatureLogs(Long userId);
}
