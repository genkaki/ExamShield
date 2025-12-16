package com.genkaki.examshield.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 审批请求对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewRequest {
    
    /**
     * 操作类型: APPROVE / REJECT
     */
    @NotBlank(message = "操作类型不能为空")
    private String action;
    
    /**
     * 审批意见
     */
    private String comment;
    
    /**
     * 下一级接收人ID (审批通过时需要)
     */
    private String nextHandlerId;
}
