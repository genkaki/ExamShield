package com.genkaki.examshield.service;

import com.genkaki.examshield.crypto.CryptoEngine;
import com.genkaki.examshield.dto.PaperDTO;
import com.genkaki.examshield.dto.SecurePacket;
import com.genkaki.examshield.entity.ExamPaper;
import com.genkaki.examshield.entity.PaperStatus;
import com.genkaki.examshield.entity.SysUser;
import com.genkaki.examshield.repository.ExamPaperRepository;
import com.genkaki.examshield.repository.SysUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 试卷流转核心服务
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PaperService {
    
    private final ExamPaperRepository paperRepository;
    private final SysUserRepository userRepository;
    private final CryptoEngine cryptoEngine;
    private final AuditService auditService;
    
    /**
     * 提交试卷 (教师 -> 系主任)
     * 客户端已完成加密和签名，服务端直接存储密文
     */
    @Transactional
    public ExamPaper submitPaper(String uploaderId, SecurePacket packet) {
        // 验证上传者存在
        SysUser uploader = userRepository.findById(uploaderId)
                .orElseThrow(() -> new IllegalArgumentException("上传者不存在: " + uploaderId));
        
        // 验证目标接收人存在
        SysUser target = userRepository.findById(packet.getTargetUserId())
                .orElseThrow(() -> new IllegalArgumentException("目标接收人不存在: " + packet.getTargetUserId()));
        
        // 创建试卷记录
        ExamPaper paper = ExamPaper.builder()
                .title(packet.getTitle())
                .encryptedBlob(Base64.getDecoder().decode(packet.getEncryptedData()))
                .encryptedKey(Base64.getDecoder().decode(packet.getEncryptedKey()))
                .digitalSignature(Base64.getDecoder().decode(packet.getSignature()))
                .originalFilename(packet.getOriginalFilename())
                .fileHash(packet.getFileHash())
                .uploaderId(uploaderId)
                .targetHandlerId(packet.getTargetUserId())
                .status(PaperStatus.PENDING)
                .flowStage(1) // 第一阶段: 教师 -> 系主任
                .build();
        
        ExamPaper saved = paperRepository.save(paper);
        
        // 记录审计日志
        auditService.logSuccess(uploaderId, uploader.getRealName(), "SUBMIT_PAPER",
                "PAPER", saved.getPaperId().toString(),
                String.format("提交试卷 [%s] 至 [%s]", packet.getTitle(), target.getRealName()));
        
        log.info("试卷提交成功: {} -> {}", uploader.getUsername(), target.getUsername());
        return saved;
    }
    
    /**
     * 获取用户待处理的试卷列表
     */
    public List<ExamPaper> getPendingPapers(String handlerId) {
        return paperRepository.findByTargetHandlerIdAndStatus(handlerId, PaperStatus.PENDING);
    }
    
    /**
     * 获取用户提交的试卷列表
     */
    public List<ExamPaper> getSubmittedPapers(String uploaderId) {
        return paperRepository.findByUploaderId(uploaderId);
    }
    
    /**
     * 下载试卷密文包
     */
    public SecurePacket downloadPaper(Long paperId, String handlerId) {
        ExamPaper paper = paperRepository.findById(paperId)
                .orElseThrow(() -> new IllegalArgumentException("试卷不存在: " + paperId));
        
        // 验证权限：只有目标处理人可以下载
        if (!paper.getTargetHandlerId().equals(handlerId)) {
            throw new SecurityException("无权下载此试卷");
        }
        
        // 记录审计日志
        SysUser handler = userRepository.findById(handlerId).orElse(null);
        auditService.logSuccess(handlerId, handler != null ? handler.getRealName() : handlerId,
                "DOWNLOAD_PAPER", "PAPER", paperId.toString(),
                String.format("下载试卷 [%s]", paper.getTitle()));
        
        return SecurePacket.builder()
                .title(paper.getTitle())
                .encryptedData(Base64.getEncoder().encodeToString(paper.getEncryptedBlob()))
                .encryptedKey(Base64.getEncoder().encodeToString(paper.getEncryptedKey()))
                .signature(Base64.getEncoder().encodeToString(paper.getDigitalSignature()))
                .originalFilename(paper.getOriginalFilename())
                .fileHash(paper.getFileHash())
                .targetUserId(paper.getUploaderId()) // 返回上传者ID，用于获取公钥验签
                .build();
    }
    
    /**
     * 审批通过
     * 系主任通过后，需要重新加密转交给院长
     */
    @Transactional
    public ExamPaper approvePaper(Long paperId, String handlerId, String nextHandlerId,
                                   SecurePacket reEncryptedPacket) {
        ExamPaper paper = paperRepository.findById(paperId)
                .orElseThrow(() -> new IllegalArgumentException("试卷不存在: " + paperId));
        
        // 验证权限
        if (!paper.getTargetHandlerId().equals(handlerId)) {
            throw new SecurityException("无权审批此试卷");
        }
        
        if (paper.getStatus() != PaperStatus.PENDING) {
            throw new IllegalStateException("试卷状态不是待审核: " + paper.getStatus());
        }
        
        // 验证下一级接收人存在
        SysUser nextHandler = userRepository.findById(nextHandlerId)
                .orElseThrow(() -> new IllegalArgumentException("下一级接收人不存在: " + nextHandlerId));
        
        // 更新试卷信息 - 使用重新加密的数据
        paper.setEncryptedBlob(Base64.getDecoder().decode(reEncryptedPacket.getEncryptedData()));
        paper.setEncryptedKey(Base64.getDecoder().decode(reEncryptedPacket.getEncryptedKey()));
        paper.setDigitalSignature(Base64.getDecoder().decode(reEncryptedPacket.getSignature()));
        paper.setTargetHandlerId(nextHandlerId);
        paper.setStatus(PaperStatus.PENDING); // 转交后仍为待审状态
        paper.setFlowStage(paper.getFlowStage() + 1);
        
        ExamPaper saved = paperRepository.save(paper);
        
        // 记录审计日志
        SysUser handler = userRepository.findById(handlerId).orElse(null);
        auditService.logSuccess(handlerId, handler != null ? handler.getRealName() : handlerId,
                "APPROVE_PAPER", "PAPER", paperId.toString(),
                String.format("审批通过试卷 [%s]，转交至 [%s]", paper.getTitle(), nextHandler.getRealName()));
        
        log.info("试卷审批通过并转交: {} -> {}", handlerId, nextHandlerId);
        return saved;
    }
    
    /**
     * 驳回试卷
     */
    @Transactional
    public ExamPaper rejectPaper(Long paperId, String handlerId, String comment) {
        ExamPaper paper = paperRepository.findById(paperId)
                .orElseThrow(() -> new IllegalArgumentException("试卷不存在: " + paperId));
        
        // 验证权限
        if (!paper.getTargetHandlerId().equals(handlerId)) {
            throw new SecurityException("无权驳回此试卷");
        }
        
        if (paper.getStatus() != PaperStatus.PENDING) {
            throw new IllegalStateException("试卷状态不是待审核: " + paper.getStatus());
        }
        
        paper.setStatus(PaperStatus.REJECTED);
        paper.setReviewComment(comment);
        
        ExamPaper saved = paperRepository.save(paper);
        
        // 记录审计日志
        SysUser handler = userRepository.findById(handlerId).orElse(null);
        auditService.logSuccess(handlerId, handler != null ? handler.getRealName() : handlerId,
                "REJECT_PAPER", "PAPER", paperId.toString(),
                String.format("驳回试卷 [%s]，原因: %s", paper.getTitle(), comment));
        
        log.info("试卷被驳回: paperId={}, reason={}", paperId, comment);
        return saved;
    }
    
    /**
     * 院长终审通过 (归档)
     */
    @Transactional
    public ExamPaper finalApprove(Long paperId, String handlerId) {
        ExamPaper paper = paperRepository.findById(paperId)
                .orElseThrow(() -> new IllegalArgumentException("试卷不存在: " + paperId));
        
        // 验证权限
        if (!paper.getTargetHandlerId().equals(handlerId)) {
            throw new SecurityException("无权终审此试卷");
        }
        
        paper.setStatus(PaperStatus.APPROVED);
        
        ExamPaper saved = paperRepository.save(paper);
        
        // 记录审计日志
        SysUser handler = userRepository.findById(handlerId).orElse(null);
        auditService.logSuccess(handlerId, handler != null ? handler.getRealName() : handlerId,
                "FINAL_APPROVE_PAPER", "PAPER", paperId.toString(),
                String.format("终审通过试卷 [%s]", paper.getTitle()));
        
        log.info("试卷终审通过: paperId={}", paperId);
        return saved;
    }
    
    /**
     * 根据ID获取试卷
     */
    public ExamPaper findById(Long paperId) {
        return paperRepository.findById(paperId)
                .orElseThrow(() -> new IllegalArgumentException("试卷不存在: " + paperId));
    }
    
    /**
     * 转换为 DTO
     */
    public PaperDTO toDTO(ExamPaper paper) {
        SysUser uploader = userRepository.findById(paper.getUploaderId()).orElse(null);
        SysUser handler = userRepository.findById(paper.getTargetHandlerId()).orElse(null);
        
        return PaperDTO.builder()
                .paperId(paper.getPaperId())
                .title(paper.getTitle())
                .originalFilename(paper.getOriginalFilename())
                .uploaderId(paper.getUploaderId())
                .uploaderName(uploader != null ? uploader.getRealName() : null)
                .targetHandlerId(paper.getTargetHandlerId())
                .targetHandlerName(handler != null ? handler.getRealName() : null)
                .status(paper.getStatus())
                .reviewComment(paper.getReviewComment())
                .flowStage(paper.getFlowStage())
                .createTime(paper.getCreateTime())
                .updateTime(paper.getUpdateTime())
                .build();
    }
    
    /**
     * 批量转换为 DTO
     */
    public List<PaperDTO> toDTOList(List<ExamPaper> papers) {
        return papers.stream().map(this::toDTO).collect(Collectors.toList());
    }
}
