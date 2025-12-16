package com.genkaki.examshield.service;

import com.genkaki.examshield.entity.AuditLog;
import com.genkaki.examshield.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 审计日志服务
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuditService {
    
    private final AuditLogRepository auditLogRepository;
    
    /**
     * 记录审计日志
     */
    @Transactional
    public AuditLog log(String operatorId, String operatorName, String actionType,
                        String resourceType, String resourceId, String description,
                        String ipAddress, String userAgent, String result, String errorMessage) {
        AuditLog auditLog = AuditLog.builder()
                .operatorId(operatorId)
                .operatorName(operatorName)
                .actionType(actionType)
                .resourceType(resourceType)
                .resourceId(resourceId)
                .description(description)
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .result(result)
                .errorMessage(errorMessage)
                .build();
        
        return auditLogRepository.save(auditLog);
    }
    
    /**
     * 记录成功操作
     */
    @Transactional
    public AuditLog logSuccess(String operatorId, String operatorName, String actionType,
                               String resourceType, String resourceId, String description) {
        return log(operatorId, operatorName, actionType, resourceType, resourceId,
                description, null, null, "SUCCESS", null);
    }
    
    /**
     * 记录失败操作
     */
    @Transactional
    public AuditLog logFailure(String operatorId, String operatorName, String actionType,
                               String resourceType, String resourceId, String description,
                               String errorMessage) {
        return log(operatorId, operatorName, actionType, resourceType, resourceId,
                description, null, null, "FAILURE", errorMessage);
    }
    
    /**
     * 查询操作人的所有日志
     */
    public List<AuditLog> findByOperator(String operatorId) {
        return auditLogRepository.findByOperatorId(operatorId);
    }
    
    /**
     * 查询资源的所有操作日志
     */
    public List<AuditLog> findByResource(String resourceType, String resourceId) {
        return auditLogRepository.findByResourceTypeAndResourceId(resourceType, resourceId);
    }
    
    /**
     * 查询时间范围内的日志
     */
    public List<AuditLog> findByTimeRange(LocalDateTime start, LocalDateTime end) {
        return auditLogRepository.findByCreateTimeBetween(start, end);
    }
    
    /**
     * 查询所有日志
     */
    public List<AuditLog> findAll() {
        return auditLogRepository.findAll();
    }
}
