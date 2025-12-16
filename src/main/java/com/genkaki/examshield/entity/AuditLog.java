package com.genkaki.examshield.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 审计日志实体
 * 记录所有敏感操作，用于安全审计和责任追溯
 */
@Entity
@Table(name = "audit_logs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLog {
    
    /**
     * 日志ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "log_id")
    private Long logId;
    
    /**
     * 操作人ID
     */
    @Column(name = "operator_id", length = 32, nullable = false)
    private String operatorId;
    
    /**
     * 操作人姓名
     */
    @Column(name = "operator_name", length = 50)
    private String operatorName;
    
    /**
     * 操作类型
     */
    @Column(name = "action_type", length = 50, nullable = false)
    private String actionType;
    
    /**
     * 目标资源类型 (PAPER, USER等)
     */
    @Column(name = "resource_type", length = 30)
    private String resourceType;
    
    /**
     * 目标资源ID
     */
    @Column(name = "resource_id", length = 50)
    private String resourceId;
    
    /**
     * 操作详情描述
     */
    @Lob
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    /**
     * 客户端IP地址
     */
    @Column(name = "ip_address", length = 50)
    private String ipAddress;
    
    /**
     * 用户代理 (客户端信息)
     */
    @Column(name = "user_agent", length = 500)
    private String userAgent;
    
    /**
     * 操作结果 (SUCCESS/FAILURE)
     */
    @Column(name = "result", length = 20)
    private String result;
    
    /**
     * 错误信息 (如果失败)
     */
    @Lob
    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;
    
    /**
     * 创建时间
     */
    @Column(name = "create_time")
    private LocalDateTime createTime;
    
    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
    }
}
