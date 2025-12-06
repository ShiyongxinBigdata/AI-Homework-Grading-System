package com.ai.homework.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 作业发布表
 * </p>
 *
 * @author AI-Assistant
 * @since 2025-12-03
 */
@Getter
@Setter
@TableName("hw_assignment")
public class Assignment implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 发布教师ID
     */
    @TableField("teacher_id")
    private Long teacherId;

    /**
     * 作业标题
     */
    @TableField("title")
    private String title;

    /**
     * 作业描述/题目文本
     */
    @TableField("description")
    private String description;

    /**
     * 题目附件图片URL(JSON数组)
     */
    @TableField("attachment_urls")
    private String attachmentUrls;

    /**
     * 参考答案(文本或OCR源)
     */
    @TableField("reference_answer")
    private String referenceAnswer;

    /**
     * 评分标准/Rubric(JSON结构: {"维度1": 40, "维度2": 60})
     */
    @TableField("scoring_standard")
    private String scoringStandard;

    /**
     * AI诊断偏好配置(JSON: {"focus": "concept", "strictness": "medium"})
     */
    @TableField("ai_prompt_config")
    private String aiPromptConfig;

    /**
     * 截止时间
     */
    @TableField("deadline")
    private LocalDateTime deadline;

    /**
     * 状态: 0-草稿, 1-已发布, 2-已结束
     */
    @TableField("status")
    private Byte status;

    /**
     * 创建时间
     */
    @TableField("created_time")
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @TableField("updated_time")
    private LocalDateTime updatedTime;

    /**
     * 逻辑删除
     */
    @TableField("is_deleted")
    @TableLogic
    private Byte isDeleted;
}
