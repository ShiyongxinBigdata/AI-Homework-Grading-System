/*
 * AI智能作业批改系统 - 数据库初始化脚本
 * Version: 1.0 (MVP)
 * Database: ai_homework_db
 * Date: 2025-12-03
 */

CREATE DATABASE IF NOT EXISTS `ai_homework_db` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE `ai_homework_db`;

-- =================================================================
-- 1. 系统用户表 (sys_user)
-- 简单角色管理，支撑老师和学生登录
-- =================================================================
CREATE TABLE `sys_user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` varchar(50) NOT NULL COMMENT '登录账号(学号/工号)',
  `password` varchar(100) NOT NULL COMMENT '登录密码(BCrypt加密)',
  `real_name` varchar(50) NOT NULL COMMENT '真实姓名',
  `role` tinyint NOT NULL DEFAULT 1 COMMENT '角色: 1-学生, 2-老师, 9-管理员',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像URL',
  `class_name` varchar(50) DEFAULT NULL COMMENT '班级名称(学生必填)',
  `created_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` tinyint DEFAULT 0 COMMENT '逻辑删除: 0-正常, 1-删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- =================================================================
-- 2. 作业发布表 (hw_assignment)
-- 存储老师发布的作业要求、参考答案和评分标准
-- =================================================================
CREATE TABLE `hw_assignment` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `teacher_id` bigint NOT NULL COMMENT '发布教师ID',
  `title` varchar(100) NOT NULL COMMENT '作业标题',
  `description` text COMMENT '作业描述/题目文本',
  `attachment_urls` text COMMENT '题目附件图片URL(JSON数组)',
  
  -- AI 批改核心依据
  `reference_answer` text NOT NULL COMMENT '参考答案(文本或OCR源)',
  `scoring_standard` text COMMENT '评分标准/Rubric(JSON结构: {"维度1": 40, "维度2": 60})',
  `ai_prompt_config` text COMMENT 'AI诊断偏好配置(JSON: {"focus": "concept", "strictness": "medium"})',
  
  `deadline` datetime DEFAULT NULL COMMENT '截止时间',
  `status` tinyint DEFAULT 1 COMMENT '状态: 0-草稿, 1-已发布, 2-已结束',
  
  `created_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` tinyint DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  KEY `idx_teacher_id` (`teacher_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作业发布表';

-- =================================================================
-- 3. 作业提交主表 (hw_submission)
-- 记录学生的一次作业提交行为
-- =================================================================
CREATE TABLE `hw_submission` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `assignment_id` bigint NOT NULL COMMENT '关联作业ID',
  `student_id` bigint NOT NULL COMMENT '提交学生ID',
  `student_name` varchar(50) COMMENT '学生姓名冗余(方便查询)',
  
  `status` tinyint DEFAULT 0 COMMENT '状态: 0-已提交(待批改), 1-批改中, 2-已批改',
  `total_score` int DEFAULT NULL COMMENT '最终得分(AI预估或老师修正)',
  `submit_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
  `duration_seconds` int DEFAULT NULL COMMENT '做题耗时(秒)',
  
  `created_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` tinyint DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  KEY `idx_assignment_student` (`assignment_id`, `student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作业提交主表';

-- =================================================================
-- 4. 作业提交详情表 (hw_submission_detail)
-- 支撑多图上传，存储每张图片的OCR结果
-- =================================================================
CREATE TABLE `hw_submission_detail` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `submission_id` bigint NOT NULL COMMENT '关联提交ID',
  `image_url` varchar(500) NOT NULL COMMENT '作业图片URL',
  `sort_order` int DEFAULT 0 COMMENT '图片排序(第几张)',
  
  `ocr_text` text COMMENT 'OCR识别出的原始文本',
  `ocr_raw_json` mediumtext COMMENT 'OCR原始JSON数据(包含坐标位置，用于后续画圈)',
  
  `created_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_submission_id` (`submission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作业提交详情表';

-- =================================================================
-- 5. AI评测结果表 (hw_evaluation)
-- 存储DeepSeek返回的深度诊断数据
-- =================================================================
CREATE TABLE `hw_evaluation` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `submission_id` bigint NOT NULL COMMENT '关联提交ID',
  
  -- 结构化结果
  `ai_score` int COMMENT 'AI预估得分',
  `ai_comment` varchar(1000) COMMENT 'AI总评语(鼓励性话术)',
  `diagnosis_report` json COMMENT '完整诊断报告JSON(包含错因分类、知识点分析等)',
  
  -- 原始数据留存(用于调试优化)
  `raw_ai_response` mediumtext COMMENT '大模型返回的原始响应',
  `prompt_snapshot` mediumtext COMMENT '当时使用的Prompt快照',
  
  `is_adopted` tinyint DEFAULT 1 COMMENT '是否被采纳: 1-采纳, 0-被老师覆盖',
  `created_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_submission_id` (`submission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI评测结果表';

-- =================================================================
-- 6. 初始化测试数据
-- =================================================================
INSERT INTO `sys_user` (`username`, `password`, `real_name`, `role`, `class_name`) VALUES 
('teacher01', '$2a$10$X/hX...', '张老师', 2, NULL),
('student01', '$2a$10$X/hX...', '李同学', 1, '机械2301');

