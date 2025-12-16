package com.genkaki.examshield.dto;

import com.genkaki.examshield.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户信息传输对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {
    
    private String userId;
    
    @NotBlank(message = "用户名不能为空")
    private String username;
    
    private String password;
    
    @NotNull(message = "角色不能为空")
    private Role role;
    
    private String publicKey;
    
    private String deptId;
    
    private String deptName;
    
    private String realName;
    
    @Email(message = "邮箱格式不正确")
    private String email;
    
    private Boolean enabled;
}
