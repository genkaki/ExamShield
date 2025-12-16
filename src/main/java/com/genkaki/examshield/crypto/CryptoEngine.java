package com.genkaki.examshield.crypto;

import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.springframework.stereotype.Component;

import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.*;
import java.util.Base64;

/**
 * 核心加密工具类
 * 实现混合加密方案：AES-256-GCM + RSA-2048-OAEP + SHA256withRSA
 * 
 * @see <a href="需求文档 4.2.2">加密工具类设计</a>
 */
@Component
public class CryptoEngine {
    
    // AES 配置
    private static final String AES_ALGORITHM = "AES";
    private static final String AES_CIPHER = "AES/GCM/NoPadding";
    private static final int AES_KEY_SIZE = 256;
    private static final int GCM_IV_LENGTH = 12;  // GCM 推荐 12 字节 IV
    private static final int GCM_TAG_LENGTH = 128; // 128 bit authentication tag
    
    // RSA 配置
    private static final String RSA_ALGORITHM = "RSA";
    private static final String RSA_CIPHER = "RSA/ECB/OAEPWithSHA-256AndMGF1Padding";
    private static final int RSA_KEY_SIZE = 2048;
    
    // 签名配置
    private static final String SIGNATURE_ALGORITHM = "SHA256withRSA";
    
    // Hash 配置
    private static final String HASH_ALGORITHM = "SHA-256";
    
    static {
        // 注册 Bouncy Castle 提供者
        if (Security.getProvider(BouncyCastleProvider.PROVIDER_NAME) == null) {
            Security.addProvider(new BouncyCastleProvider());
        }
    }
    
    // ==================== AES 对称加密 ====================
    
    /**
     * 生成 AES-256 密钥
     * @return AES 密钥
     */
    public SecretKey generateAESKey() throws NoSuchAlgorithmException {
        KeyGenerator keyGen = KeyGenerator.getInstance(AES_ALGORITHM);
        keyGen.init(AES_KEY_SIZE, new SecureRandom());
        return keyGen.generateKey();
    }
    
    /**
     * AES-GCM 加密
     * 输出格式: IV(12字节) + 密文
     * 
     * @param data 明文数据
     * @param key AES 密钥
     * @return 密文 (包含IV)
     */
    public byte[] aesEncrypt(byte[] data, SecretKey key) throws Exception {
        Cipher cipher = Cipher.getInstance(AES_CIPHER);
        
        // 生成随机 IV
        byte[] iv = new byte[GCM_IV_LENGTH];
        new SecureRandom().nextBytes(iv);
        
        GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
        cipher.init(Cipher.ENCRYPT_MODE, key, spec);
        
        byte[] cipherText = cipher.doFinal(data);
        
        // 将 IV 拼接到密文头部
        byte[] output = new byte[iv.length + cipherText.length];
        System.arraycopy(iv, 0, output, 0, iv.length);
        System.arraycopy(cipherText, 0, output, iv.length, cipherText.length);
        
        return output;
    }
    
    /**
     * AES-GCM 解密
     * 输入格式: IV(12字节) + 密文
     * 
     * @param encryptedData 密文 (包含IV)
     * @param key AES 密钥
     * @return 明文数据
     */
    public byte[] aesDecrypt(byte[] encryptedData, SecretKey key) throws Exception {
        Cipher cipher = Cipher.getInstance(AES_CIPHER);
        
        // 提取 IV
        byte[] iv = new byte[GCM_IV_LENGTH];
        System.arraycopy(encryptedData, 0, iv, 0, iv.length);
        
        // 提取密文
        byte[] cipherText = new byte[encryptedData.length - GCM_IV_LENGTH];
        System.arraycopy(encryptedData, GCM_IV_LENGTH, cipherText, 0, cipherText.length);
        
        GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
        cipher.init(Cipher.DECRYPT_MODE, key, spec);
        
        return cipher.doFinal(cipherText);
    }
    
    // ==================== RSA 非对称加密 ====================
    
    /**
     * 生成 RSA 密钥对
     * @return RSA 密钥对 (公钥/私钥)
     */
    public KeyPair generateRSAKeyPair() throws NoSuchAlgorithmException {
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance(RSA_ALGORITHM);
        keyGen.initialize(RSA_KEY_SIZE, new SecureRandom());
        return keyGen.generateKeyPair();
    }
    
    /**
     * RSA 加密 AES 密钥 (数字信封)
     * 
     * @param aesKey AES 密钥
     * @param receiverPubKey 接收者的 RSA 公钥
     * @return 加密后的 AES 密钥
     */
    public byte[] rsaEncryptKey(SecretKey aesKey, PublicKey receiverPubKey) throws Exception {
        Cipher cipher = Cipher.getInstance(RSA_CIPHER);
        cipher.init(Cipher.ENCRYPT_MODE, receiverPubKey);
        return cipher.doFinal(aesKey.getEncoded());
    }
    
    /**
     * RSA 解密 AES 密钥
     * 
     * @param encryptedKey 加密的 AES 密钥
     * @param receiverPrivKey 接收者的 RSA 私钥
     * @return AES 密钥
     */
    public SecretKey rsaDecryptKey(byte[] encryptedKey, PrivateKey receiverPrivKey) throws Exception {
        Cipher cipher = Cipher.getInstance(RSA_CIPHER);
        cipher.init(Cipher.DECRYPT_MODE, receiverPrivKey);
        byte[] keyBytes = cipher.doFinal(encryptedKey);
        return new SecretKeySpec(keyBytes, AES_ALGORITHM);
    }
    
    // ==================== 数字签名 ====================
    
    /**
     * 数字签名
     * 
     * @param data 待签名数据
     * @param signerPrivKey 签名者的私钥
     * @return 签名值
     */
    public byte[] signData(byte[] data, PrivateKey signerPrivKey) throws Exception {
        Signature signature = Signature.getInstance(SIGNATURE_ALGORITHM);
        signature.initSign(signerPrivKey);
        signature.update(data);
        return signature.sign();
    }
    
    /**
     * 验证签名
     * 
     * @param data 原始数据
     * @param signatureBytes 签名值
     * @param signerPubKey 签名者的公钥
     * @return 签名是否有效
     */
    public boolean verifySignature(byte[] data, byte[] signatureBytes, PublicKey signerPubKey) throws Exception {
        Signature signature = Signature.getInstance(SIGNATURE_ALGORITHM);
        signature.initVerify(signerPubKey);
        signature.update(data);
        return signature.verify(signatureBytes);
    }
    
    // ==================== Hash 计算 ====================
    
    /**
     * 计算 SHA-256 Hash
     * 
     * @param data 数据
     * @return Hash 值 (十六进制字符串)
     */
    public String computeHash(byte[] data) throws NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance(HASH_ALGORITHM);
        byte[] hash = digest.digest(data);
        return bytesToHex(hash);
    }
    
    /**
     * 计算 SHA-256 Hash (返回字节数组)
     */
    public byte[] computeHashBytes(byte[] data) throws NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance(HASH_ALGORITHM);
        return digest.digest(data);
    }
    
    // ==================== 编码工具 ====================
    
    /**
     * 公钥转 Base64 字符串
     */
    public String publicKeyToBase64(PublicKey publicKey) {
        return Base64.getEncoder().encodeToString(publicKey.getEncoded());
    }
    
    /**
     * Base64 字符串转公钥
     */
    public PublicKey base64ToPublicKey(String base64Key) throws Exception {
        byte[] keyBytes = Base64.getDecoder().decode(base64Key);
        java.security.spec.X509EncodedKeySpec spec = new java.security.spec.X509EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance(RSA_ALGORITHM);
        return keyFactory.generatePublic(spec);
    }
    
    /**
     * 私钥转 Base64 字符串
     */
    public String privateKeyToBase64(PrivateKey privateKey) {
        return Base64.getEncoder().encodeToString(privateKey.getEncoded());
    }
    
    /**
     * Base64 字符串转私钥
     */
    public PrivateKey base64ToPrivateKey(String base64Key) throws Exception {
        byte[] keyBytes = Base64.getDecoder().decode(base64Key);
        java.security.spec.PKCS8EncodedKeySpec spec = new java.security.spec.PKCS8EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance(RSA_ALGORITHM);
        return keyFactory.generatePrivate(spec);
    }
    
    /**
     * 字节数组转 Base64
     */
    public String bytesToBase64(byte[] data) {
        return Base64.getEncoder().encodeToString(data);
    }
    
    /**
     * Base64 转字节数组
     */
    public byte[] base64ToBytes(String base64) {
        return Base64.getDecoder().decode(base64);
    }
    
    // ==================== 私有方法 ====================
    
    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
