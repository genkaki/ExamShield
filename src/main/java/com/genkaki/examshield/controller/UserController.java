package com.genkaki.examshield.controller;

import com.genkaki.examshield.dto.ApiResponse;
import com.genkaki.examshield.dto.UserDTO;
import com.genkaki.examshield.entity.Role;
import com.genkaki.examshield.entity.SysUser;
import com.genkaki.examshield.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户管理接口
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "用户管理", description = "用户注册、查询、公钥管理")
public class UserController {
    
    private final UserService userService;
    
    @PostMapping
    @Operation(summary = "创建用户", description = "创建新用户并设置角色、公钥等信息")
    public ResponseEntity<ApiResponse<UserDTO>> createUser(@Valid @RequestBody UserDTO userDTO) {
        SysUser user = userService.createUser(userDTO);
        return ResponseEntity.ok(ApiResponse.success("用户创建成功", userService.toDTO(user)));
    }
    
    @GetMapping
    @Operation(summary = "获取所有用户", description = "获取系统中所有用户列表")
    public ResponseEntity<ApiResponse<List<UserDTO>>> getAllUsers() {
        List<UserDTO> users = userService.toDTOList(userService.findAll());
        return ResponseEntity.ok(ApiResponse.success(users));
    }
    
    @GetMapping("/{userId}")
    @Operation(summary = "获取用户信息", description = "根据用户ID获取用户详细信息")
    public ResponseEntity<ApiResponse<UserDTO>> getUser(
            @Parameter(description = "用户ID") @PathVariable String userId) {
        return userService.findById(userId)
                .map(user -> ResponseEntity.ok(ApiResponse.success(userService.toDTO(user))))
                .orElse(ResponseEntity.ok(ApiResponse.notFound("用户不存在")));
    }
    
    @GetMapping("/by-username/{username}")
    @Operation(summary = "根据用户名查找", description = "根据用户名获取用户信息")
    public ResponseEntity<ApiResponse<UserDTO>> getUserByUsername(
            @Parameter(description = "用户名") @PathVariable String username) {
        return userService.findByUsername(username)
                .map(user -> ResponseEntity.ok(ApiResponse.success(userService.toDTO(user))))
                .orElse(ResponseEntity.ok(ApiResponse.notFound("用户不存在")));
    }
    
    @GetMapping("/by-role/{role}")
    @Operation(summary = "根据角色查找", description = "获取指定角色的所有用户")
    public ResponseEntity<ApiResponse<List<UserDTO>>> getUsersByRole(
            @Parameter(description = "角色类型") @PathVariable Role role) {
        List<UserDTO> users = userService.toDTOList(userService.findByRole(role));
        return ResponseEntity.ok(ApiResponse.success(users));
    }
    
    @GetMapping("/by-dept/{deptId}")
    @Operation(summary = "根据系部查找", description = "获取指定系部的所有用户")
    public ResponseEntity<ApiResponse<List<UserDTO>>> getUsersByDept(
            @Parameter(description = "系部ID") @PathVariable String deptId) {
        List<UserDTO> users = userService.toDTOList(userService.findByDeptId(deptId));
        return ResponseEntity.ok(ApiResponse.success(users));
    }
    
    @GetMapping("/{userId}/public-key")
    @Operation(summary = "获取用户公钥", description = "获取指定用户的RSA公钥(Base64编码)")
    public ResponseEntity<ApiResponse<String>> getPublicKey(
            @Parameter(description = "用户ID") @PathVariable String userId) {
        try {
            String publicKey = userService.getPublicKey(userId);
            return ResponseEntity.ok(ApiResponse.success(publicKey));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.ok(ApiResponse.notFound(e.getMessage()));
        }
    }
    
    @PutMapping("/{userId}/public-key")
    @Operation(summary = "更新用户公钥", description = "更新用户的RSA公钥")
    public ResponseEntity<ApiResponse<UserDTO>> updatePublicKey(
            @Parameter(description = "用户ID") @PathVariable String userId,
            @RequestBody String publicKey) {
        try {
            SysUser user = userService.updatePublicKey(userId, publicKey);
            return ResponseEntity.ok(ApiResponse.success("公钥更新成功", userService.toDTO(user)));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.ok(ApiResponse.notFound(e.getMessage()));
        }
    }
    
    @PutMapping("/{userId}")
    @Operation(summary = "更新用户信息", description = "更新用户基本信息")
    public ResponseEntity<ApiResponse<UserDTO>> updateUser(
            @Parameter(description = "用户ID") @PathVariable String userId,
            @RequestBody UserDTO userDTO) {
        try {
            SysUser user = userService.updateUser(userId, userDTO);
            return ResponseEntity.ok(ApiResponse.success("用户信息更新成功", userService.toDTO(user)));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.ok(ApiResponse.notFound(e.getMessage()));
        }
    }
    
    @DeleteMapping("/{userId}")
    @Operation(summary = "删除用户", description = "删除指定用户")
    public ResponseEntity<ApiResponse<Void>> deleteUser(
            @Parameter(description = "用户ID") @PathVariable String userId) {
        try {
            userService.deleteUser(userId);
            return ResponseEntity.ok(ApiResponse.success("用户删除成功"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.ok(ApiResponse.notFound(e.getMessage()));
        }
    }
}
