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
 * 作业提交表
 */
@Getter
@Setter
@TableName("hw_submission")
public class Submission implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("assignment_id")
    private Long assignmentId;

    @TableField("student_id")
    private Long studentId;
    
    /**
     * 学生姓名冗余(方便查询)
     */
    @TableField("student_name")
    private String studentName;

    /**
     * 提交内容（文本/代码），用于AI直接批改
     */
    @TableField("content")
    private String content;

    /**
     * 状态: 0-已提交(待批改), 1-已批改
     */
    @TableField("status")
    private Byte status;
    
    /**
     * 最终得分(AI预估或老师修正)
     */
    @TableField("total_score")
    private Integer totalScore;
    
    /**
     * 提交时间
     */
    @TableField("submit_time")
    private LocalDateTime submitTime;

    @TableField("created_time")
    private LocalDateTime createdTime;
    
    @TableField("updated_time")
    private LocalDateTime updatedTime;
    
    @TableField("is_deleted")
    @TableLogic
    private Byte isDeleted;
}
