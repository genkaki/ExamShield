package com.genkaki.examshield.service;

import com.genkaki.examshield.dto.UserDTO;
import com.genkaki.examshield.entity.Role;
import com.genkaki.examshield.entity.SysUser;
import com.genkaki.examshield.repository.SysUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 用户管理服务
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {
    
    private final SysUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    /**
     * 创建用户
     */
    @Transactional
    public SysUser createUser(UserDTO userDTO) {
        // 检查用户名是否已存在
        if (userRepository.existsByUsername(userDTO.getUsername())) {
            throw new IllegalArgumentException("用户名已存在: " + userDTO.getUsername());
        }
        
        SysUser user = SysUser.builder()
                .userId(UUID.randomUUID().toString().replace("-", ""))
                .username(userDTO.getUsername())
                .password(passwordEncoder.encode(userDTO.getPassword()))
                .role(userDTO.getRole())
                .publicKey(userDTO.getPublicKey())
                .deptId(userDTO.getDeptId())
                .deptName(userDTO.getDeptName())
                .realName(userDTO.getRealName())
                .email(userDTO.getEmail())
                .enabled(true)
                .build();
        
        log.info("创建用户: {} ({})", user.getUsername(), user.getRole());
        return userRepository.save(user);
    }
    
    /**
     * 根据ID查找用户
     */
    public Optional<SysUser> findById(String userId) {
        return userRepository.findById(userId);
    }
    
    /**
     * 根据用户名查找用户
     */
    public Optional<SysUser> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }
    
    /**
     * 获取所有用户
     */
    public List<SysUser> findAll() {
        return userRepository.findAll();
    }
    
    /**
     * 根据角色查找用户
     */
    public List<SysUser> findByRole(Role role) {
        return userRepository.findByRole(role);
    }
    
    /**
     * 根据系部查找用户
     */
    public List<SysUser> findByDeptId(String deptId) {
        return userRepository.findByDeptId(deptId);
    }
    
    /**
     * 获取用户公钥
     */
    public String getPublicKey(String userId) {
        return userRepository.findById(userId)
                .map(SysUser::getPublicKey)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在: " + userId));
    }
    
    /**
     * 更新用户公钥
     */
    @Transactional
    public SysUser updatePublicKey(String userId, String publicKey) {
        SysUser user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在: " + userId));
        
        user.setPublicKey(publicKey);
        log.info("更新用户公钥: {}", user.getUsername());
        return userRepository.save(user);
    }
    
    /**
     * 更新用户信息
     */
    @Transactional
    public SysUser updateUser(String userId, UserDTO userDTO) {
        SysUser user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在: " + userId));
        
        if (userDTO.getRealName() != null) {
            user.setRealName(userDTO.getRealName());
        }
        if (userDTO.getEmail() != null) {
            user.setEmail(userDTO.getEmail());
        }
        if (userDTO.getDeptId() != null) {
            user.setDeptId(userDTO.getDeptId());
        }
        if (userDTO.getDeptName() != null) {
            user.setDeptName(userDTO.getDeptName());
        }
        if (userDTO.getEnabled() != null) {
            user.setEnabled(userDTO.getEnabled());
        }
        
        log.info("更新用户信息: {}", user.getUsername());
        return userRepository.save(user);
    }
    
    /**
     * 删除用户
     */
    @Transactional
    public void deleteUser(String userId) {
        if (!userRepository.existsById(userId)) {
            throw new IllegalArgumentException("用户不存在: " + userId);
        }
        log.info("删除用户: {}", userId);
        userRepository.deleteById(userId);
    }
    
    /**
     * 转换为 DTO (不含密码)
     */
    public UserDTO toDTO(SysUser user) {
        return UserDTO.builder()
                .userId(user.getUserId())
                .username(user.getUsername())
                .role(user.getRole())
                .publicKey(user.getPublicKey())
                .deptId(user.getDeptId())
                .deptName(user.getDeptName())
                .realName(user.getRealName())
                .email(user.getEmail())
                .enabled(user.getEnabled())
                .build();
    }
    
    /**
     * 批量转换为 DTO
     */
    public List<UserDTO> toDTOList(List<SysUser> users) {
        return users.stream().map(this::toDTO).collect(Collectors.toList());
    }
}
