package com.genkaki.examshield.client.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 试卷信息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaperDTO {
    private Long paperId;
    private String title;
    private String originalFilename;
    private String uploaderId;
    private String uploaderName;
    private String targetHandlerId;
    private String targetHandlerName;
    private String status; // PENDING, APPROVED, REJECTED
    private String reviewComment;
    private Integer flowStage;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private String encryptedData;
    private String encryptedKey;
    private String signature;
    private String fileHash;
}
