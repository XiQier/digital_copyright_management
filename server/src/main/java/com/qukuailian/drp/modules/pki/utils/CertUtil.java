package com.qukuailian.drp.modules.pki.utils;

import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.cert.X509CertificateHolder;
import org.bouncycastle.cert.X509v3CertificateBuilder;
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter;
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder;
import org.bouncycastle.operator.ContentSigner;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;
import org.bouncycastle.util.encoders.Hex;

import java.math.BigInteger;
import java.security.*;
import java.security.cert.X509Certificate;
import java.util.Date;

/**
 * 证书与密钥工具类。
 * 集中封装密钥对生成、证书签发和证书指纹计算等底层 PKI 能力。
 */
public class CertUtil {

    static {
        Security.addProvider(new org.bouncycastle.jce.provider.BouncyCastleProvider());
    }

    /**
     * 生成模拟的 X.509 证书 (演示版：自签发或平台代签)
     */
    public static X509Certificate generateCert(String username, PublicKey publicKey, PrivateKey issuerPrivateKey) throws Exception {
        long now = System.currentTimeMillis();
        Date startDate = new Date(now);
        Date endDate = new Date(now + 365L * 24 * 60 * 60 * 1000); // 1年有效期

        X500Name dnName = new X500Name("CN=" + username + ", O=DigitalRightsPlatform, C=CN");
        BigInteger certSerialNumber = new BigInteger(Long.toString(now));

        X509v3CertificateBuilder certBuilder = new JcaX509v3CertificateBuilder(
                dnName, certSerialNumber, startDate, endDate, dnName, publicKey);

        ContentSigner contentSigner = new JcaContentSignerBuilder("SHA256WithRSA").setProvider("BC").build(issuerPrivateKey);
        X509CertificateHolder certHolder = certBuilder.build(contentSigner);

        return new JcaX509CertificateConverter().setProvider("BC").getCertificate(certHolder);
    }

    /**
     * 计算证书指纹 (SHA-256)
     */
    public static String getFingerprint(byte[] certBytes) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] der = md.digest(certBytes);
        return Hex.toHexString(der).toLowerCase();
    }

    /**
     * 生成密钥对
     */
    public static KeyPair generateKeyPair() throws Exception {
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA", "BC");
        keyPairGenerator.initialize(2048);
        return keyPairGenerator.generateKeyPair();
    }
}
