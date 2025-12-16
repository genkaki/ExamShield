package com.genkaki.examshield.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 安全数据包 - 用于 Client 和 Server 传输加密数据
 * 对应需求文档 4.2.1
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SecurePacket {
    
    /**
     * 试卷标题
     */
    private String title;
    
    /**
     * Base64 编码的 AES 加密文件
     */
    private String encryptedData;
    
    /**
     * Base64 编码的 RSA 加密 AES Key (数字信封)
     */
    private String encryptedKey;
    
    /**
     * Base64 编码的数字签名
     */
    private String signature;
    
    /**
     * 接收人ID (如系主任ID)
     */
    private String targetUserId;
    
    /**
     * 原始文件名
     */
    private String originalFilename;
    
    /**
     * 原始文件Hash (用于验签)
     */
    private String fileHash;
}
