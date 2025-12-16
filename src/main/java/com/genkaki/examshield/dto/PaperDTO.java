package com.genkaki.examshield.dto;

import com.genkaki.examshield.entity.PaperStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 试卷信息传输对象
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
    
    private PaperStatus status;
    
    private String reviewComment;
    
    private Integer flowStage;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
    
    // 用于下载时携带加密数据
    private String encryptedData;
    private String encryptedKey;
    private String signature;
    private String fileHash;
}
