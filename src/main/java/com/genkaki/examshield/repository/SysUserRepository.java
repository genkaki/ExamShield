package com.genkaki.examshield.repository;

import com.genkaki.examshield.entity.Role;
import com.genkaki.examshield.entity.SysUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 用户数据访问接口
 */
@Repository
public interface SysUserRepository extends JpaRepository<SysUser, String> {
    
    /**
     * 根据用户名查找用户
     */
    Optional<SysUser> findByUsername(String username);
    
    /**
     * 检查用户名是否存在
     */
    boolean existsByUsername(String username);
    
    /**
     * 根据角色查找用户列表
     */
    List<SysUser> findByRole(Role role);
    
    /**
     * 根据系部ID查找用户列表
     */
    List<SysUser> findByDeptId(String deptId);
    
    /**
     * 根据系部ID和角色查找用户
     */
    List<SysUser> findByDeptIdAndRole(String deptId, Role role);
    
    /**
     * 查找所有启用的用户
     */
    List<SysUser> findByEnabledTrue();
}
