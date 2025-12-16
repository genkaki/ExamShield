package com.genkaki.examshield.crypto;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 加密工具单元测试
 * 验证 AES/RSA 互通性和签名功能
 */
class CryptoEngineTest {
    
    private CryptoEngine cryptoEngine;
    
    @BeforeEach
    void setUp() {
        cryptoEngine = new CryptoEngine();
    }
    
    @Test
    @DisplayName("AES-256-GCM 加解密往返测试")
    void testAESEncryptDecrypt() throws Exception {
        // 准备测试数据
        String originalText = "这是一份绝密试卷内容，包含重要考题。";
        byte[] originalData = originalText.getBytes(StandardCharsets.UTF_8);
        
        // 生成 AES 密钥
        SecretKey aesKey = cryptoEngine.generateAESKey();
        assertNotNull(aesKey);
        assertEquals("AES", aesKey.getAlgorithm());
        assertEquals(32, aesKey.getEncoded().length); // 256 bits = 32 bytes
        
        // 加密
        byte[] encryptedData = cryptoEngine.aesEncrypt(originalData, aesKey);
        assertNotNull(encryptedData);
        assertTrue(encryptedData.length > originalData.length); // 密文包含 IV
        assertFalse(Arrays.equals(originalData, encryptedData));
        
        // 解密
        byte[] decryptedData = cryptoEngine.aesDecrypt(encryptedData, aesKey);
        assertArrayEquals(originalData, decryptedData);
        assertEquals(originalText, new String(decryptedData, StandardCharsets.UTF_8));
    }
    
    @Test
    @DisplayName("RSA-2048-OAEP 密钥封装测试")
    void testRSAKeyEncryption() throws Exception {
        // 生成 RSA 密钥对
        KeyPair keyPair = cryptoEngine.generateRSAKeyPair();
        assertNotNull(keyPair);
        assertNotNull(keyPair.getPublic());
        assertNotNull(keyPair.getPrivate());
        
        // 生成 AES 密钥
        SecretKey originalAESKey = cryptoEngine.generateAESKey();
        
        // 用公钥加密 AES 密钥
        byte[] encryptedKey = cryptoEngine.rsaEncryptKey(originalAESKey, keyPair.getPublic());
        assertNotNull(encryptedKey);
        assertTrue(encryptedKey.length > 0);
        
        // 用私钥解密 AES 密钥
        SecretKey decryptedAESKey = cryptoEngine.rsaDecryptKey(encryptedKey, keyPair.getPrivate());
        assertNotNull(decryptedAESKey);
        assertArrayEquals(originalAESKey.getEncoded(), decryptedAESKey.getEncoded());
    }
    
    @Test
    @DisplayName("SHA256withRSA 数字签名测试")
    void testDigitalSignature() throws Exception {
        // 生成签名者密钥对
        KeyPair keyPair = cryptoEngine.generateRSAKeyPair();
        
        // 待签名数据
        String originalText = "这是需要签名的试卷内容";
        byte[] data = originalText.getBytes(StandardCharsets.UTF_8);
        
        // 签名
        byte[] signature = cryptoEngine.signData(data, keyPair.getPrivate());
        assertNotNull(signature);
        assertTrue(signature.length > 0);
        
        // 验签成功
        boolean isValid = cryptoEngine.verifySignature(data, signature, keyPair.getPublic());
        assertTrue(isValid);
        
        // 验签失败 - 数据被篡改
        byte[] tamperedData = "这是被篡改的试卷内容".getBytes(StandardCharsets.UTF_8);
        boolean isTamperedValid = cryptoEngine.verifySignature(tamperedData, signature, keyPair.getPublic());
        assertFalse(isTamperedValid);
    }
    
    @Test
    @DisplayName("完整加密流程模拟 (教师 -> 系主任)")
    void testCompleteEncryptionFlow() throws Exception {
        // 模拟场景：教师向系主任提交加密签名的试卷
        
        // 1. 生成教师和系主任的密钥对
        KeyPair teacherKeyPair = cryptoEngine.generateRSAKeyPair();
        KeyPair headKeyPair = cryptoEngine.generateRSAKeyPair();
        
        PublicKey teacherPubKey = teacherKeyPair.getPublic();
        PrivateKey teacherPrivKey = teacherKeyPair.getPrivate();
        PublicKey headPubKey = headKeyPair.getPublic();
        PrivateKey headPrivKey = headKeyPair.getPrivate();
        
        // 2. 教师准备试卷
        String paperContent = "2024年度期末考试数学试卷\n第一题：计算1+1=?\n第二题：...";
        byte[] paperData = paperContent.getBytes(StandardCharsets.UTF_8);
        
        // 3. 教师签名 (用自己的私钥)
        byte[] signature = cryptoEngine.signData(paperData, teacherPrivKey);
        
        // 4. 教师加密 (生成随机AES密钥，用系主任公钥封装)
        SecretKey aesKey = cryptoEngine.generateAESKey();
        byte[] encryptedPaper = cryptoEngine.aesEncrypt(paperData, aesKey);
        byte[] encryptedAESKey = cryptoEngine.rsaEncryptKey(aesKey, headPubKey);
        
        // === 传输到服务器 ===
        // 服务器只存储: encryptedPaper, encryptedAESKey, signature
        
        // === 系主任端 ===
        
        // 5. 系主任解密 AES 密钥 (用自己的私钥)
        SecretKey decryptedAESKey = cryptoEngine.rsaDecryptKey(encryptedAESKey, headPrivKey);
        
        // 6. 系主任解密试卷
        byte[] decryptedPaper = cryptoEngine.aesDecrypt(encryptedPaper, decryptedAESKey);
        
        // 7. 系主任验签 (用教师的公钥)
        boolean isSignatureValid = cryptoEngine.verifySignature(decryptedPaper, signature, teacherPubKey);
        
        // 验证结果
        assertTrue(isSignatureValid, "签名验证应该成功");
        assertArrayEquals(paperData, decryptedPaper, "解密后的数据应与原文相同");
        assertEquals(paperContent, new String(decryptedPaper, StandardCharsets.UTF_8));
        
        System.out.println("✓ 完整加密流程测试通过");
        System.out.println("  - 原始试卷大小: " + paperData.length + " bytes");
        System.out.println("  - 加密后大小: " + encryptedPaper.length + " bytes");
        System.out.println("  - 加密AES密钥大小: " + encryptedAESKey.length + " bytes");
        System.out.println("  - 签名大小: " + signature.length + " bytes");
    }
    
    @Test
    @DisplayName("Base64 编码/解码测试")
    void testBase64Encoding() throws Exception {
        // 生成密钥对
        KeyPair keyPair = cryptoEngine.generateRSAKeyPair();
        
        // 公钥编码解码
        String publicKeyBase64 = cryptoEngine.publicKeyToBase64(keyPair.getPublic());
        assertNotNull(publicKeyBase64);
        assertTrue(publicKeyBase64.length() > 0);
        
        PublicKey restoredPublicKey = cryptoEngine.base64ToPublicKey(publicKeyBase64);
        assertArrayEquals(keyPair.getPublic().getEncoded(), restoredPublicKey.getEncoded());
        
        // 私钥编码解码
        String privateKeyBase64 = cryptoEngine.privateKeyToBase64(keyPair.getPrivate());
        assertNotNull(privateKeyBase64);
        
        PrivateKey restoredPrivateKey = cryptoEngine.base64ToPrivateKey(privateKeyBase64);
        assertArrayEquals(keyPair.getPrivate().getEncoded(), restoredPrivateKey.getEncoded());
    }
    
    @Test
    @DisplayName("SHA-256 Hash 计算测试")
    void testHashComputation() throws Exception {
        String text1 = "Hello World";
        String text2 = "Hello World"; // 相同内容
        String text3 = "Hello World!"; // 不同内容
        
        String hash1 = cryptoEngine.computeHash(text1.getBytes(StandardCharsets.UTF_8));
        String hash2 = cryptoEngine.computeHash(text2.getBytes(StandardCharsets.UTF_8));
        String hash3 = cryptoEngine.computeHash(text3.getBytes(StandardCharsets.UTF_8));
        
        assertEquals(64, hash1.length()); // SHA-256 = 256 bits = 64 hex chars
        assertEquals(hash1, hash2); // 相同内容相同hash
        assertNotEquals(hash1, hash3); // 不同内容不同hash
    }
}
