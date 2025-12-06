package com.ai.homework.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.hutool.json.JSONUtil;
import com.ai.homework.common.result.Result;
import com.ai.homework.entity.Assignment;
import com.ai.homework.entity.Evaluation;
import com.ai.homework.entity.Submission;
import com.ai.homework.entity.SubmissionDetail;
import com.ai.homework.service.*;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/evaluation")
@Tag(name = "AI评测", description = "AI自动批改")
public class EvaluationController {

    @Autowired
    private ISubmissionService submissionService;
    @Autowired
    private ISubmissionDetailService submissionDetailService; // 新增
    @Autowired
    private IAssignmentService assignmentService;
    @Autowired
    private IEvaluationService evaluationService;
    @Autowired
    private AiService aiService;
    @Autowired
    private OcrService ocrService; // 新增

    @Value("${app.upload.path}")
    private String uploadPath;

    @PostMapping("/auto/{submissionId}")
    // @SaCheckRole("2") 
    @Operation(summary = "触发AI批改")
    public Result<Evaluation> autoEvaluate(
            @PathVariable Long submissionId,
            @RequestParam(defaultValue = "encouraging") String commentStyle) {
        // 1. 获取提交信息
        Submission submission = submissionService.getById(submissionId);
        if (submission == null) {
            return Result.error("提交不存在");
        }

        // 2. 获取作业信息
        Assignment assignment = assignmentService.getById(submission.getAssignmentId());

        // 3. 准备学生答案内容
        StringBuilder studentAnswerBuilder = new StringBuilder();
        
        // 3.1 获取文本内容
        if (submission.getContent() != null) {
            studentAnswerBuilder.append("【文本回答】：\n").append(submission.getContent()).append("\n\n");
        }

        // 3.2 获取图片并进行 OCR
        List<SubmissionDetail> details = submissionDetailService.list(new LambdaQueryWrapper<SubmissionDetail>()
                .eq(SubmissionDetail::getSubmissionId, submissionId));
        
        if (!details.isEmpty()) {
            List<String> imagePaths = details.stream()
                    .map(d -> ocrService.getAbsolutePath(d.getImageUrl(), uploadPath))
                    .collect(Collectors.toList());
            
            String ocrText = ocrService.ocr(imagePaths);
            studentAnswerBuilder.append("【图片识别内容】：\n").append(ocrText);
        }

        String finalStudentAnswer = studentAnswerBuilder.toString();
        if (finalStudentAnswer.trim().isEmpty()) {
            return Result.error("未找到学生提交的任何内容(文本或图片)");
        }

        // 4. 调用 AI（传入评语风格）
        String aiResultJson = aiService.evaluate(
                assignment.getDescription(), 
                assignment.getReferenceAnswer(), 
                finalStudentAnswer,
                commentStyle
        );

        // 5. 保存结果 (支持重新批改：先删除旧记录)
        evaluationService.remove(new LambdaQueryWrapper<Evaluation>()
                .eq(Evaluation::getSubmissionId, submissionId));
        
        Evaluation evaluation = new Evaluation();
        evaluation.setSubmissionId(submissionId);
        evaluation.setDiagnosisReport(aiResultJson); 
        evaluation.setRawAiResponse(aiResultJson);
        
        try {
            cn.hutool.json.JSONObject json = JSONUtil.parseObj(aiResultJson);
            evaluation.setAiScore(json.getInt("score", 0));
            evaluation.setAiComment(json.getStr("comment", "")); // 保存AI评语
        } catch (Exception e) {
            evaluation.setAiScore(0);
        }
        
        evaluationService.save(evaluation);
        
        // 更新提交状态和分数
        submission.setStatus((byte) 1);
        submission.setTotalScore(evaluation.getAiScore()); // 同步更新总分
        submissionService.updateById(submission);

        return Result.success(evaluation);
    }

    @GetMapping("/result/{submissionId}")
    @Operation(summary = "获取AI评测详情")
    public Result<Evaluation> getEvaluationResult(@PathVariable Long submissionId) {
        Evaluation evaluation = evaluationService.getOne(new LambdaQueryWrapper<Evaluation>()
                .eq(Evaluation::getSubmissionId, submissionId)
                .orderByDesc(Evaluation::getCreatedTime)
                .last("LIMIT 1"));
        return Result.success(evaluation);
    }
    
    /**
     * 教师人工修正评分和评语
     */
    @PutMapping("/correct/{submissionId}")
    @SaCheckRole("2")
    @Operation(summary = "人工修正评分")
    public Result<Boolean> correctEvaluation(
            @PathVariable Long submissionId,
            @RequestBody CorrectionDTO dto) {
        
        // 1. 查找评测记录
        Evaluation evaluation = evaluationService.getOne(new LambdaQueryWrapper<Evaluation>()
                .eq(Evaluation::getSubmissionId, submissionId));
        
        if (evaluation == null) {
            return Result.error("未找到批改记录，请先进行批改");
        }
        
        // 2. 更新评分和评语
        if (dto.getScore() != null) {
            evaluation.setAiScore(dto.getScore());
        }
        if (dto.getComment() != null) {
            evaluation.setAiComment(dto.getComment());
        }
        
        // 标记为已人工修正
        evaluation.setIsAdopted((byte) 0);
        
        // 更新诊断报告中的comment
        if (dto.getComment() != null && evaluation.getDiagnosisReport() != null) {
            try {
                cn.hutool.json.JSONObject report = JSONUtil.parseObj(evaluation.getDiagnosisReport());
                report.set("comment", dto.getComment());
                evaluation.setDiagnosisReport(report.toString());
            } catch (Exception ignored) {}
        }
        
        evaluationService.updateById(evaluation);
        
        // 3. 同步更新提交表的总分
        Submission submission = submissionService.getById(submissionId);
        if (submission != null && dto.getScore() != null) {
            submission.setTotalScore(dto.getScore());
            submissionService.updateById(submission);
        }
        
        return Result.success(true);
    }
    
    /**
     * 修正DTO
     */
    @lombok.Data
    public static class CorrectionDTO {
        private Integer score;
        private String comment;
    }
}
