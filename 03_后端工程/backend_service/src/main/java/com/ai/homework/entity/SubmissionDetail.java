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
 * 作业提交详情表
 * </p>
 *
 * @author AI-Assistant
 * @since 2025-12-03
 */
@Getter
@Setter
@TableName("hw_submission_detail")
public class SubmissionDetail implements Serializable {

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
     * 作业图片URL
     */
    @TableField("image_url")
    private String imageUrl;

    /**
     * 图片排序(第几张)
     */
    @TableField("sort_order")
    private Integer sortOrder;

    /**
     * OCR识别出的原始文本
     */
    @TableField("ocr_text")
    private String ocrText;

    /**
     * OCR原始JSON数据(包含坐标位置，用于后续画圈)
     */
    @TableField("ocr_raw_json")
    private String ocrRawJson;

    /**
     * 创建时间
     */
    @TableField("created_time")
    private LocalDateTime createdTime;
}
