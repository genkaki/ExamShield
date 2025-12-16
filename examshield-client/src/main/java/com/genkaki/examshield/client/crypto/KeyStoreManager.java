package com.genkaki.examshield.client.crypto;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.security.*;
import java.security.cert.CertificateException;

/**
 * 密钥库管理器
 * 管理用户的 RSA 密钥对，存储在加密的 KeyStore 文件中
 */
public class KeyStoreManager {
    
    private static final Logger log = LoggerFactory.getLogger(KeyStoreManager.class);
    private static final String KEYSTORE_TYPE = "PKCS12";
    private static final String KEY_ALIAS = "examshield-key";
    
    private KeyStore keyStore;
    private String keystorePath;
    private char[] password;
    
    /**
     * 创建或加载密钥库
     * 
     * @param path 密钥库文件路径
     * @param password 密钥库密码
     */
    public KeyStoreManager(String path, String password) throws Exception {
        this.keystorePath = path;
        this.password = password.toCharArray();
        this.keyStore = KeyStore.getInstance(KEYSTORE_TYPE);
        
        File file = new File(path);
        if (file.exists()) {
            // 加载现有密钥库
            try (FileInputStream fis = new FileInputStream(file)) {
                keyStore.load(fis, this.password);
                log.info("已加载密钥库: {}", path);
            }
        } else {
            // 创建新密钥库
            keyStore.load(null, this.password);
            log.info("创建新密钥库: {}", path);
        }
    }
    
    /**
     * 检查是否已有密钥对
     */
    public boolean hasKeyPair() {
        try {
            return keyStore.containsAlias(KEY_ALIAS);
        } catch (KeyStoreException e) {
            return false;
        }
    }
    
    /**
     * 生成并存储新密钥对
     */
    public KeyPair generateAndStoreKeyPair() throws Exception {
        // 生成 RSA 密钥对
        KeyPair keyPair = CryptoEngine.getInstance().generateRSAKeyPair();
        
        // 创建自签名证书 (KeyStore 需要证书来存储密钥对)
        java.security.cert.X509Certificate cert = generateSelfSignedCertificate(keyPair);
        
        // 存储到 KeyStore
        keyStore.setKeyEntry(KEY_ALIAS, keyPair.getPrivate(), password,
                new java.security.cert.Certificate[]{cert});
        
        // 保存到文件
        save();
        
        log.info("已生成并存储新密钥对");
        return keyPair;
    }
    
    /**
     * 获取私钥
     */
    public PrivateKey getPrivateKey() throws Exception {
        if (!hasKeyPair()) {
            throw new IllegalStateException("密钥库中没有密钥对");
        }
        return (PrivateKey) keyStore.getKey(KEY_ALIAS, password);
    }
    
    /**
     * 获取公钥
     */
    public PublicKey getPublicKey() throws Exception {
        if (!hasKeyPair()) {
            throw new IllegalStateException("密钥库中没有密钥对");
        }
        return keyStore.getCertificate(KEY_ALIAS).getPublicKey();
    }
    
    /**
     * 获取密钥对
     */
    public KeyPair getKeyPair() throws Exception {
        return new KeyPair(getPublicKey(), getPrivateKey());
    }
    
    /**
     * 保存密钥库到文件
     */
    public void save() throws Exception {
        File file = new File(keystorePath);
        file.getParentFile().mkdirs();
        try (FileOutputStream fos = new FileOutputStream(file)) {
            keyStore.store(fos, password);
        }
    }
    
    /**
     * 清除内存中的密码
     */
    public void clearPassword() {
        if (password != null) {
            java.util.Arrays.fill(password, '\0');
        }
    }
    
    /**
     * 生成自签名证书 (用于 KeyStore)
     */
    private java.security.cert.X509Certificate generateSelfSignedCertificate(KeyPair keyPair) 
            throws Exception {
        // 使用 Bouncy Castle 生成自签名证书
        org.bouncycastle.asn1.x500.X500Name issuer = new org.bouncycastle.asn1.x500.X500Name(
                "CN=ExamShield User, O=ExamShield, C=CN");
        
        java.math.BigInteger serial = java.math.BigInteger.valueOf(System.currentTimeMillis());
        java.util.Date notBefore = new java.util.Date();
        java.util.Date notAfter = new java.util.Date(System.currentTimeMillis() + 365L * 24 * 60 * 60 * 1000); // 1年
        
        org.bouncycastle.cert.X509v3CertificateBuilder certBuilder = 
                new org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder(
                        issuer, serial, notBefore, notAfter, issuer, keyPair.getPublic());
        
        org.bouncycastle.operator.ContentSigner signer = 
                new org.bouncycastle.operator.jcajce.JcaContentSignerBuilder("SHA256withRSA")
                        .build(keyPair.getPrivate());
        
        org.bouncycastle.cert.X509CertificateHolder certHolder = certBuilder.build(signer);
        
        return new org.bouncycastle.cert.jcajce.JcaX509CertificateConverter()
                .getCertificate(certHolder);
    }
}
