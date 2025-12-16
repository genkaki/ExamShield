package com.genkaki.examshield.repository;

import com.genkaki.examshield.entity.ExamPaper;
import com.genkaki.examshield.entity.PaperStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 试卷数据访问接口
 */
@Repository
public interface ExamPaperRepository extends JpaRepository<ExamPaper, Long> {
    
    /**
     * 根据目标处理人查找待处理试卷
     */
    List<ExamPaper> findByTargetHandlerIdAndStatus(String targetHandlerId, PaperStatus status);
    
    /**
     * 根据目标处理人查找所有试卷
     */
    List<ExamPaper> findByTargetHandlerId(String targetHandlerId);
    
    /**
     * 根据上传人查找所有试卷
     */
    List<ExamPaper> findByUploaderId(String uploaderId);
    
    /**
     * 根据上传人和状态查找试卷
     */
    List<ExamPaper> findByUploaderIdAndStatus(String uploaderId, PaperStatus status);
    
    /**
     * 根据流转阶段查找试卷
     */
    List<ExamPaper> findByFlowStage(Integer flowStage);
    
    /**
     * 根据状态查找试卷
     */
    List<ExamPaper> findByStatus(PaperStatus status);
}
