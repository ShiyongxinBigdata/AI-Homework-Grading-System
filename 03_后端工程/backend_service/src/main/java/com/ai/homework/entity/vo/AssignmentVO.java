package com.ai.homework.entity.vo;

import com.ai.homework.entity.Assignment;
import lombok.Data;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * 作业视图对象 - 包含计算字段
 */
@Data
public class AssignmentVO {
    
    private Long id;
    private Long teacherId;
    private String title;
    private String description;
    private String attachmentUrls;
    private String referenceAnswer;
    private String scoringStandard;
    private String aiPromptConfig;
    private LocalDateTime deadline;
    private Byte status;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    
    // ========== 计算字段 ==========
    
    /**
     * 作业状态文本：进行中/已截止/草稿
     */
    private String statusText;
    
    /**
     * 剩余时间描述：如 "剩余2天" / "剩余3小时" / "已截止"
     */
    private String remainingTime;
    
    /**
     * 剩余秒数（用于前端精确计算）
     */
    private Long remainingSeconds;
    
    /**
     * 是否已过期
     */
    private Boolean expired;
    
    /**
     * 从 Assignment 实体转换为 VO
     */
    public static AssignmentVO fromEntity(Assignment entity) {
        if (entity == null) return null;
        
        AssignmentVO vo = new AssignmentVO();
        vo.setId(entity.getId());
        vo.setTeacherId(entity.getTeacherId());
        vo.setTitle(entity.getTitle());
        vo.setDescription(entity.getDescription());
        vo.setAttachmentUrls(entity.getAttachmentUrls());
        vo.setReferenceAnswer(entity.getReferenceAnswer());
        vo.setScoringStandard(entity.getScoringStandard());
        vo.setAiPromptConfig(entity.getAiPromptConfig());
        vo.setDeadline(entity.getDeadline());
        vo.setStatus(entity.getStatus());
        vo.setCreatedTime(entity.getCreatedTime());
        vo.setUpdatedTime(entity.getUpdatedTime());
        
        // 计算截止时间相关字段
        vo.calculateDeadlineFields();
        
        return vo;
    }
    
    /**
     * 计算截止时间相关字段
     */
    private void calculateDeadlineFields() {
        // 草稿状态
        if (status != null && status == 0) {
            this.statusText = "草稿";
            this.remainingTime = "-";
            this.remainingSeconds = null;
            this.expired = false;
            return;
        }
        
        // 没有设置截止时间
        if (deadline == null) {
            this.statusText = "进行中";
            this.remainingTime = "无截止时间";
            this.remainingSeconds = null;
            this.expired = false;
            return;
        }
        
        LocalDateTime now = LocalDateTime.now();
        
        if (now.isAfter(deadline)) {
            // 已过期
            this.statusText = "已截止";
            this.remainingTime = "已截止";
            this.remainingSeconds = 0L;
            this.expired = true;
        } else {
            // 计算剩余时间
            this.statusText = "进行中";
            this.expired = false;
            
            long seconds = ChronoUnit.SECONDS.between(now, deadline);
            this.remainingSeconds = seconds;
            
            // 生成友好的剩余时间描述
            if (seconds < 60) {
                this.remainingTime = "即将截止";
            } else if (seconds < 3600) {
                this.remainingTime = "剩余" + (seconds / 60) + "分钟";
            } else if (seconds < 86400) {
                this.remainingTime = "剩余" + (seconds / 3600) + "小时";
            } else {
                this.remainingTime = "剩余" + (seconds / 86400) + "天";
            }
        }
    }
}

