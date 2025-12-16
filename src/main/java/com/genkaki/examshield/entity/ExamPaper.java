package com.genkaki.examshield.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 试卷流转实体
 * 对应数据库表: exam_papers
 */
@Entity
@Table(name = "exam_papers")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExamPaper {
    
    /**
     * 试卷ID (自增主键)
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "paper_id")
    private Long paperId;
    
    /**
     * 试卷标题
     */
    @Column(name = "title", length = 100, nullable = false)
    private String title;
    
    /**
     * AES加密后的文件实体 (密文)
     */
    @Lob
    @Column(name = "encrypted_blob", columnDefinition = "LONGBLOB")
    private byte[] encryptedBlob;
    
    /**
     * RSA加密后的AES密钥 (数字信封)
     * 只有目标处理人能用私钥解开
     */
    @Column(name = "encrypted_key", length = 512)
    private byte[] encryptedKey;
    
    /**
     * 发送者的数字签名
     * 用于验证文件来源和完整性
     */
    @Column(name = "digital_signature", length = 512)
    private byte[] digitalSignature;
    
    /**
     * 原始文件名
     */
    @Column(name = "original_filename", length = 200)
    private String originalFilename;
    
    /**
     * 原始文件Hash (用于验签)
     */
    @Column(name = "file_hash", length = 100)
    private String fileHash;
    
    /**
     * 当前提交人ID
     */
    @Column(name = "uploader_id", length = 32, nullable = false)
    private String uploaderId;
    
    /**
     * 当前处理人ID (拥有解密权的人)
     */
    @Column(name = "target_handler_id", length = 32, nullable = false)
    private String targetHandlerId;
    
    /**
     * 试卷状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false)
    private PaperStatus status;
    
    /**
     * 审批意见
     */
    @Lob
    @Column(name = "review_comment", columnDefinition = "TEXT")
    private String reviewComment;
    
    /**
     * 流转阶段 (1: 教师->系主任, 2: 系主任->院长)
     */
    @Column(name = "flow_stage")
    @Builder.Default
    private Integer flowStage = 1;
    
    /**
     * 创建时间
     */
    @Column(name = "create_time")
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    @Column(name = "update_time")
    private LocalDateTime updateTime;
    
    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
        updateTime = LocalDateTime.now();
        if (status == null) {
            status = PaperStatus.PENDING;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }
}
