package com.genkaki.examshield.entity;

/**
 * 试卷状态枚举
 */
public enum PaperStatus {
    /**
     * 待审核
     */
    PENDING,
    
    /**
     * 已通过
     */
    APPROVED,
    
    /**
     * 已驳回
     */
    REJECTED
}
