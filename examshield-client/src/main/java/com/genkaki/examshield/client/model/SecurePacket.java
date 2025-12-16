package com.genkaki.examshield.client.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 安全数据包
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SecurePacket {
    private String title;
    private String encryptedData;
    private String encryptedKey;
    private String signature;
    private String senderPublicKey;
    private String receiverId;
    private String targetUserId;
    private String originalFilename;
    private String fileHash;
}
