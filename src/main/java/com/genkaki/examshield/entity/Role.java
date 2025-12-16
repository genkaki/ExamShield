package com.genkaki.examshield.entity;

/**
 * 用户角色枚举
 */
public enum Role {
    /**
     * 教师 - 试卷命题、签名提交
     */
    TEACHER,
    
    /**
     * 系主任 - 试卷审核、转交
     */
    HEAD,
    
    /**
     * 院长 - 终审、归档
     */
    DEAN,
    
    /**
     * 管理员 - 用户与密钥管理
     */
    ADMIN
}
