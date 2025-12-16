package com.genkaki.examshield.client.api;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.genkaki.examshield.client.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

/**
 * API 客户端
 * 与 ExamShield 服务器通信
 */
public class ApiClient {
    
    private static final Logger log = LoggerFactory.getLogger(ApiClient.class);
    
    private final String baseUrl;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private String currentUserId;
    
    public ApiClient(String baseUrl) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.objectMapper = new ObjectMapper();
        this.objectMapper.findAndRegisterModules(); // 支持 Java 8 日期时间
    }
    
    public void setCurrentUserId(String userId) {
        this.currentUserId = userId;
    }
    
    // ==================== 用户 API ====================
    
    /**
     * 创建用户
     */
    public ApiResponse<UserDTO> createUser(UserDTO user) throws Exception {
        String json = objectMapper.writeValueAsString(user);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/users"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        
        return sendRequest(request, new TypeReference<ApiResponse<UserDTO>>() {});
    }
    
    /**
     * 获取用户信息
     */
    public ApiResponse<UserDTO> getUser(String userId) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/users/" + userId))
                .GET()
                .build();
        
        return sendRequest(request, new TypeReference<ApiResponse<UserDTO>>() {});
    }
    
    /**
     * 根据用户名获取用户
     */
    public ApiResponse<UserDTO> getUserByUsername(String username) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/users/by-username/" + username))
                .GET()
                .build();
        
        return sendRequest(request, new TypeReference<ApiResponse<UserDTO>>() {});
    }
    
    /**
     * 获取用户公钥
     */
    public ApiResponse<String> getPublicKey(String userId) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/users/" + userId + "/public-key"))
                .GET()
                .build();
        
        return sendRequest(request, new TypeReference<ApiResponse<String>>() {});
    }
    
    /**
     * 更新用户公钥
     */
    public ApiResponse<UserDTO> updatePublicKey(String userId, String publicKey) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/users/" + userId + "/public-key"))
                .header("Content-Type", "text/plain")
                .PUT(HttpRequest.BodyPublishers.ofString(publicKey))
                .build();
        
        return sendRequest(request, new TypeReference<ApiResponse<UserDTO>>() {});
    }
    
    /**
     * 获取所有用户列表
     */
    public ApiResponse<List<UserDTO>> getAllUsers() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/users"))
                .GET()
                .build();
        
        return sendRequest(request, new TypeReference<ApiResponse<List<UserDTO>>>() {});
    }
    
    /**
     * 获取可接收试卷的用户 (系主任、院长)
     */
    public List<UserDTO> getReceiverCandidates() throws Exception {
        ApiResponse<List<UserDTO>> response = getAllUsers();
        if (response.isSuccess() && response.getData() != null) {
            return response.getData().stream()
                .filter(u -> "HEAD".equals(u.getRole()) || "DEAN".equals(u.getRole()))
                .toList();
        }
        return List.of();
    }
    
    // ==================== 试卷 API ====================
    
    /**
     * 提交试卷
     */
    public ApiResponse<PaperDTO> submitPaper(SecurePacket packet) throws Exception {
        String json = objectMapper.writeValueAsString(packet);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/papers"))
                .header("Content-Type", "application/json")
                .header("X-User-Id", currentUserId)
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        
        return sendRequest(request, new TypeReference<ApiResponse<PaperDTO>>() {});
    }
    
    /**
     * 获取待处理试卷列表
     */
    public ApiResponse<List<PaperDTO>> getPendingPapers() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/papers/pending"))
                .header("X-User-Id", currentUserId)
                .GET()
                .build();
        
        return sendRequest(request, new TypeReference<ApiResponse<List<PaperDTO>>>() {});
    }
    
    /**
     * 获取已提交试卷列表
     */
    public ApiResponse<List<PaperDTO>> getSubmittedPapers() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/papers/submitted"))
                .header("X-User-Id", currentUserId)
                .GET()
                .build();
        
        return sendRequest(request, new TypeReference<ApiResponse<List<PaperDTO>>>() {});
    }
    
    /**
     * 下载试卷密文包
     */
    public ApiResponse<SecurePacket> downloadPaper(Long paperId) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/papers/" + paperId + "/download"))
                .header("X-User-Id", currentUserId)
                .GET()
                .build();
        
        return sendRequest(request, new TypeReference<ApiResponse<SecurePacket>>() {});
    }
    
    /**
     * 审批通过并转交
     */
    public ApiResponse<PaperDTO> approvePaper(Long paperId, String nextHandlerId, 
                                               SecurePacket reEncryptedPacket) throws Exception {
        String json = objectMapper.writeValueAsString(reEncryptedPacket);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/papers/" + paperId + "/approve?nextHandlerId=" + nextHandlerId))
                .header("Content-Type", "application/json")
                .header("X-User-Id", currentUserId)
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        
        return sendRequest(request, new TypeReference<ApiResponse<PaperDTO>>() {});
    }
    
    /**
     * 终审通过
     */
    public ApiResponse<PaperDTO> finalApprovePaper(Long paperId) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/papers/" + paperId + "/final-approve"))
                .header("X-User-Id", currentUserId)
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();
        
        return sendRequest(request, new TypeReference<ApiResponse<PaperDTO>>() {});
    }
    
    /**
     * 驳回试卷
     */
    public ApiResponse<PaperDTO> rejectPaper(Long paperId, String comment) throws Exception {
        ReviewRequest reviewRequest = new ReviewRequest("REJECT", comment, null);
        String json = objectMapper.writeValueAsString(reviewRequest);
        
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/papers/" + paperId + "/reject"))
                .header("Content-Type", "application/json")
                .header("X-User-Id", currentUserId)
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        
        return sendRequest(request, new TypeReference<ApiResponse<PaperDTO>>() {});
    }
    
    // ==================== 私有方法 ====================
    
    private <T> T sendRequest(HttpRequest request, TypeReference<T> typeRef) throws Exception {
        log.debug("发送请求: {} {}", request.method(), request.uri());
        
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        
        log.debug("响应状态: {}", response.statusCode());
        
        if (response.statusCode() >= 200 && response.statusCode() < 300) {
            return objectMapper.readValue(response.body(), typeRef);
        } else {
            // 尝试解析错误响应
            try {
                ApiResponse<?> errorResponse = objectMapper.readValue(response.body(), 
                        new TypeReference<ApiResponse<?>>() {});
                throw new RuntimeException("API 错误: " + errorResponse.getMessage());
            } catch (Exception e) {
                throw new RuntimeException("HTTP 错误: " + response.statusCode() + " - " + response.body());
            }
        }
    }
}
