package com.genkaki.examshield.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 用户与密钥实体
 * 对应数据库表: sys_users
 */
@Entity
@Table(name = "sys_users")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SysUser {
    
    /**
     * 用户ID (UUID)
     */
    @Id
    @Column(name = "user_id", length = 32)
    private String userId;
    
    /**
     * 用户名
     */
    @Column(name = "username", length = 50, unique = true, nullable = false)
    private String username;
    
    /**
     * 密码 (BCrypt加密)
     */
    @Column(name = "password", length = 100, nullable = false)
    private String password;
    
    /**
     * 用户角色
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "role", length = 20, nullable = false)
    private Role role;
    
    /**
     * RSA公钥 (Base64编码)
     * 所有人可见，用于向该用户发送加密数据
     */
    @Lob
    @Column(name = "public_key", columnDefinition = "TEXT")
    private String publicKey;
    
    /**
     * 所属系部ID
     */
    @Column(name = "dept_id", length = 32)
    private String deptId;
    
    /**
     * 系部名称
     */
    @Column(name = "dept_name", length = 100)
    private String deptName;
    
    /**
     * 真实姓名
     */
    @Column(name = "real_name", length = 50)
    private String realName;
    
    /**
     * 邮箱
     */
    @Column(name = "email", length = 100)
    private String email;
    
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
    
    /**
     * 是否启用
     */
    @Column(name = "enabled")
    @Builder.Default
    private Boolean enabled = true;
    
    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
        updateTime = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }
}
