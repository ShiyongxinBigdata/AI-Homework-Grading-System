package com.ai.homework.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * AI评测结果表
 * </p>
 *
 * @author AI-Assistant
 * @since 2025-12-03
 */
@Getter
@Setter
@TableName("hw_evaluation")
public class Evaluation implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 关联提交ID
     */
    @TableField("submission_id")
    private Long submissionId;

    /**
     * AI预估得分
     */
    @TableField("ai_score")
    private Integer aiScore;

    /**
     * AI总评语(鼓励性话术)
     */
    @TableField("ai_comment")
    private String aiComment;

    /**
     * 完整诊断报告JSON(包含错因分类、知识点分析等)
     */
    @TableField("diagnosis_report")
    private String diagnosisReport;

    /**
     * 大模型返回的原始响应
     */
    @TableField("raw_ai_response")
    private String rawAiResponse;

    /**
     * 当时使用的Prompt快照
     */
    @TableField("prompt_snapshot")
    private String promptSnapshot;

    /**
     * 是否被采纳: 1-采纳, 0-被老师覆盖
     */
    @TableField("is_adopted")
    private Byte isAdopted;

    /**
     * 创建时间
     */
    @TableField("created_time")
    private LocalDateTime createdTime;
}
