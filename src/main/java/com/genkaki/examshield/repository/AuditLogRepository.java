package com.genkaki.examshield.repository;

import com.genkaki.examshield.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 审计日志数据访问接口
 */
@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    
    /**
     * 根据操作人查找日志
     */
    List<AuditLog> findByOperatorId(String operatorId);
    
    /**
     * 根据操作类型查找日志
     */
    List<AuditLog> findByActionType(String actionType);
    
    /**
     * 根据资源类型和ID查找日志
     */
    List<AuditLog> findByResourceTypeAndResourceId(String resourceType, String resourceId);
    
    /**
     * 根据时间范围查找日志
     */
    List<AuditLog> findByCreateTimeBetween(LocalDateTime start, LocalDateTime end);
    
    /**
     * 根据操作结果查找日志
     */
    List<AuditLog> findByResult(String result);
}
