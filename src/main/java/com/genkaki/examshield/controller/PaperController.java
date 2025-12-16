package com.genkaki.examshield.controller;

import com.genkaki.examshield.dto.ApiResponse;
import com.genkaki.examshield.dto.PaperDTO;
import com.genkaki.examshield.dto.ReviewRequest;
import com.genkaki.examshield.dto.SecurePacket;
import com.genkaki.examshield.entity.ExamPaper;
import com.genkaki.examshield.service.PaperService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 试卷流转接口
 */
@RestController
@RequestMapping("/api/papers")
@RequiredArgsConstructor
@Tag(name = "试卷管理", description = "试卷提交、审批、流转")
public class PaperController {
    
    private final PaperService paperService;
    
    @PostMapping
    @Operation(summary = "提交试卷", description = "教师提交加密签名的试卷")
    public ResponseEntity<ApiResponse<PaperDTO>> submitPaper(
            @Parameter(description = "上传者ID") @RequestHeader("X-User-Id") String uploaderId,
            @Valid @RequestBody SecurePacket packet) {
        try {
            ExamPaper paper = paperService.submitPaper(uploaderId, packet);
            return ResponseEntity.ok(ApiResponse.success("试卷提交成功", paperService.toDTO(paper)));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.ok(ApiResponse.badRequest(e.getMessage()));
        }
    }
    
    @GetMapping("/pending")
    @Operation(summary = "获取待处理试卷", description = "获取当前用户待审核的试卷列表")
    public ResponseEntity<ApiResponse<List<PaperDTO>>> getPendingPapers(
            @Parameter(description = "处理人ID") @RequestHeader("X-User-Id") String handlerId) {
        List<PaperDTO> papers = paperService.toDTOList(paperService.getPendingPapers(handlerId));
        return ResponseEntity.ok(ApiResponse.success(papers));
    }
    
    @GetMapping("/submitted")
    @Operation(summary = "获取已提交试卷", description = "获取当前用户提交的试卷列表")
    public ResponseEntity<ApiResponse<List<PaperDTO>>> getSubmittedPapers(
            @Parameter(description = "上传者ID") @RequestHeader("X-User-Id") String uploaderId) {
        List<PaperDTO> papers = paperService.toDTOList(paperService.getSubmittedPapers(uploaderId));
        return ResponseEntity.ok(ApiResponse.success(papers));
    }
    
    @GetMapping("/{paperId}")
    @Operation(summary = "获取试卷信息", description = "获取试卷元数据(不含密文)")
    public ResponseEntity<ApiResponse<PaperDTO>> getPaper(
            @Parameter(description = "试卷ID") @PathVariable Long paperId) {
        try {
            ExamPaper paper = paperService.findById(paperId);
            return ResponseEntity.ok(ApiResponse.success(paperService.toDTO(paper)));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.ok(ApiResponse.notFound(e.getMessage()));
        }
    }
    
    @GetMapping("/{paperId}/download")
    @Operation(summary = "下载试卷密文包", description = "下载加密的试卷数据，只有目标处理人可下载")
    public ResponseEntity<ApiResponse<SecurePacket>> downloadPaper(
            @Parameter(description = "试卷ID") @PathVariable Long paperId,
            @Parameter(description = "处理人ID") @RequestHeader("X-User-Id") String handlerId) {
        try {
            SecurePacket packet = paperService.downloadPaper(paperId, handlerId);
            return ResponseEntity.ok(ApiResponse.success(packet));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.ok(ApiResponse.notFound(e.getMessage()));
        } catch (SecurityException e) {
            return ResponseEntity.ok(ApiResponse.forbidden(e.getMessage()));
        }
    }
    
    @PostMapping("/{paperId}/approve")
    @Operation(summary = "审批通过", description = "系主任审批通过后转交给院长，需要重新加密")
    public ResponseEntity<ApiResponse<PaperDTO>> approvePaper(
            @Parameter(description = "试卷ID") @PathVariable Long paperId,
            @Parameter(description = "处理人ID") @RequestHeader("X-User-Id") String handlerId,
            @Parameter(description = "下一级接收人ID") @RequestParam String nextHandlerId,
            @RequestBody SecurePacket reEncryptedPacket) {
        try {
            ExamPaper paper = paperService.approvePaper(paperId, handlerId, nextHandlerId, reEncryptedPacket);
            return ResponseEntity.ok(ApiResponse.success("审批通过，已转交", paperService.toDTO(paper)));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.ok(ApiResponse.badRequest(e.getMessage()));
        } catch (SecurityException e) {
            return ResponseEntity.ok(ApiResponse.forbidden(e.getMessage()));
        }
    }
    
    @PostMapping("/{paperId}/final-approve")
    @Operation(summary = "终审通过", description = "院长终审通过，归档试卷")
    public ResponseEntity<ApiResponse<PaperDTO>> finalApprovePaper(
            @Parameter(description = "试卷ID") @PathVariable Long paperId,
            @Parameter(description = "处理人ID") @RequestHeader("X-User-Id") String handlerId) {
        try {
            ExamPaper paper = paperService.finalApprove(paperId, handlerId);
            return ResponseEntity.ok(ApiResponse.success("终审通过", paperService.toDTO(paper)));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.ok(ApiResponse.badRequest(e.getMessage()));
        } catch (SecurityException e) {
            return ResponseEntity.ok(ApiResponse.forbidden(e.getMessage()));
        }
    }
    
    @PostMapping("/{paperId}/reject")
    @Operation(summary = "驳回试卷", description = "驳回试卷并填写意见")
    public ResponseEntity<ApiResponse<PaperDTO>> rejectPaper(
            @Parameter(description = "试卷ID") @PathVariable Long paperId,
            @Parameter(description = "处理人ID") @RequestHeader("X-User-Id") String handlerId,
            @Valid @RequestBody ReviewRequest request) {
        try {
            ExamPaper paper = paperService.rejectPaper(paperId, handlerId, request.getComment());
            return ResponseEntity.ok(ApiResponse.success("已驳回", paperService.toDTO(paper)));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.ok(ApiResponse.badRequest(e.getMessage()));
        } catch (SecurityException e) {
            return ResponseEntity.ok(ApiResponse.forbidden(e.getMessage()));
        }
    }
}
