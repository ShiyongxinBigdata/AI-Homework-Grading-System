package com.ai.homework.entity.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class SubmissionVO {
    private Long id;          // 提交ID
    private Long studentId;   // 学生ID
    private String studentName; // 学生姓名
    private Byte status;      // 状态: 0-待批改, 1-已批改
    private Integer score;    // 分数 (如果已批改)
    private LocalDateTime submitTime; // 提交时间
    private String images;    // 图片URL列表 (JSON数组字符串)
    private String content;   // 文字答案
    
    // AI批改结果
    private String aiComment;       // AI总评语
    private String diagnosisReport; // 完整诊断报告JSON
}

