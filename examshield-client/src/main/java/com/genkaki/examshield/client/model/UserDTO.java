package com.genkaki.examshield.client.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户信息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {
    private String userId;
    private String username;
    private String password;
    private String role; // TEACHER, HEAD, DEAN, ADMIN
    private String publicKey;
    private String deptId;
    private String deptName;
    private String realName;
    private String email;
    private Boolean enabled;
}
