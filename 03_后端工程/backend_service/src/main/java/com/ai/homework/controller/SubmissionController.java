package com.ai.homework.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.stp.StpUtil;
import com.ai.homework.common.result.Result;
import com.ai.homework.entity.Evaluation;
import com.ai.homework.entity.Submission;
import com.ai.homework.entity.SubmissionDetail;
import com.ai.homework.entity.User;
import com.ai.homework.entity.vo.SubmissionVO;
import com.ai.homework.service.IEvaluationService;
import com.ai.homework.service.ISubmissionDetailService;
import com.ai.homework.service.ISubmissionService;
import com.ai.homework.service.IUserService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/submission")
@Tag(name = "作业提交", description = "学生提交作业")
public class SubmissionController {

    @Autowired
    private ISubmissionService submissionService;
    @Autowired
    private ISubmissionDetailService submissionDetailService;
    @Autowired
    private IUserService userService;
    @Autowired
    private IEvaluationService evaluationService;

    @PostMapping("/submit")
    @SaCheckRole("1") // 仅学生
    @Transactional
    @Operation(summary = "提交作业")
    public Result<Long> submitHomework(@RequestBody SubmitDTO dto) {
        long studentId = StpUtil.getLoginIdAsLong();

        // 1. 保存主表
        Submission submission = new Submission();
        submission.setAssignmentId(dto.getAssignmentId());
        submission.setStudentId(studentId);
        submission.setStatus((byte) 0); // 0-已提交(待批改)
        submission.setContent(dto.getContent()); // 保存文本内容
        
        submissionService.save(submission);

        // 2. 保存图片详情 (支持多图)
        if (dto.getImageUrls() != null && !dto.getImageUrls().isEmpty()) {
            List<SubmissionDetail> details = dto.getImageUrls().stream().map(url -> {
                SubmissionDetail detail = new SubmissionDetail();
                detail.setSubmissionId(submission.getId());
                detail.setImageUrl(url);
                return detail;
            }).toList();
            
            submissionDetailService.saveBatch(details);
        }

        return Result.success(submission.getId());
    }

    @GetMapping("/my/{assignmentId}")
    @Operation(summary = "查询我的提交状态")
    public Result<Submission> getMySubmission(@PathVariable Long assignmentId) {
        long studentId = StpUtil.getLoginIdAsLong();
        Submission submission = submissionService.getOne(new LambdaQueryWrapper<Submission>()
                .eq(Submission::getAssignmentId, assignmentId)
                .eq(Submission::getStudentId, studentId)
                .orderByDesc(Submission::getCreatedTime)
                .last("LIMIT 1"));
        return Result.success(submission);
    }

    @GetMapping("/detail/{submissionId}")
    @Operation(summary = "获取提交详情（包含学生信息和图片）")
    public Result<SubmissionVO> getSubmissionDetail(@PathVariable Long submissionId) {
        // 1. 获取提交记录
        Submission submission = submissionService.getById(submissionId);
        if (submission == null) {
            return Result.error("提交记录不存在");
        }
        
        // 2. 权限检查：学生只能查看自己的提交
        long currentUserId = StpUtil.getLoginIdAsLong();
        User currentUser = userService.getById(currentUserId);
        if (currentUser != null && currentUser.getRole() == 1) {
            // 学生角色，只能查看自己的提交
            if (!submission.getStudentId().equals(currentUserId)) {
                return Result.error("无权查看此提交");
            }
        }
        
        // 3. 获取学生信息
        User student = userService.getById(submission.getStudentId());
        
        // 4. 获取批改结果
        Evaluation evaluation = evaluationService.getOne(new LambdaQueryWrapper<Evaluation>()
                .eq(Evaluation::getSubmissionId, submissionId)
                .orderByDesc(Evaluation::getCreatedTime)
                .last("LIMIT 1"));
        
        // 5. 获取图片列表
        List<SubmissionDetail> details = submissionDetailService.list(new LambdaQueryWrapper<SubmissionDetail>()
                .eq(SubmissionDetail::getSubmissionId, submissionId));
        List<String> imageUrls = details.stream()
                .map(SubmissionDetail::getImageUrl)
                .collect(Collectors.toList());
        
        // 6. 组装 VO
        SubmissionVO vo = new SubmissionVO();
        vo.setId(submission.getId());
        vo.setStudentId(submission.getStudentId());
        vo.setStudentName(student != null ? student.getRealName() : "未知学生");
        vo.setStatus(submission.getStatus());
        vo.setSubmitTime(submission.getCreatedTime());
        vo.setContent(submission.getContent());
        vo.setImages(cn.hutool.json.JSONUtil.toJsonStr(imageUrls));
        
        // 填充评测信息
        if (evaluation != null) {
            vo.setScore(evaluation.getAiScore());
            vo.setAiComment(evaluation.getAiComment());
            vo.setDiagnosisReport(evaluation.getDiagnosisReport());
        }
        
        return Result.success(vo);
    }

    @GetMapping("/list/{assignmentId}")
    @SaCheckRole("2") // 仅老师
    @Operation(summary = "查询某作业的所有提交记录")
    public Result<List<SubmissionVO>> getSubmissionList(@PathVariable Long assignmentId) {
        // 1. 查询该作业的所有提交
        List<Submission> submissions = submissionService.list(new LambdaQueryWrapper<Submission>()
                .eq(Submission::getAssignmentId, assignmentId));

        if (submissions.isEmpty()) {
            return Result.success(new ArrayList<>());
        }

        // 2. 批量查询学生信息
        List<Long> studentIds = submissions.stream().map(Submission::getStudentId).collect(Collectors.toList());
        Map<Long, User> userMap = userService.listByIds(studentIds).stream()
                .collect(Collectors.toMap(User::getId, Function.identity()));

        // 3. 批量查询评测结果 (获取分数)
        List<Long> submissionIds = submissions.stream().map(Submission::getId).collect(Collectors.toList());
        Map<Long, Evaluation> evalMap = evaluationService.list(new LambdaQueryWrapper<Evaluation>()
                        .in(Evaluation::getSubmissionId, submissionIds))
                .stream()
                .collect(Collectors.toMap(Evaluation::getSubmissionId, Function.identity(), (k1, k2) -> k1));

        // 4. 批量查询提交详情 (图片)
        List<SubmissionDetail> allDetails = submissionDetailService.list(new LambdaQueryWrapper<SubmissionDetail>()
                .in(SubmissionDetail::getSubmissionId, submissionIds));
        Map<Long, List<String>> imagesMap = allDetails.stream()
                .collect(Collectors.groupingBy(
                        SubmissionDetail::getSubmissionId,
                        Collectors.mapping(SubmissionDetail::getImageUrl, Collectors.toList())
                ));

        // 5. 组装 VO
        List<SubmissionVO> voList = submissions.stream().map(sub -> {
            SubmissionVO vo = new SubmissionVO();
            vo.setId(sub.getId());
            vo.setStudentId(sub.getStudentId());
            vo.setStatus(sub.getStatus());
            vo.setSubmitTime(sub.getCreatedTime());
            vo.setContent(sub.getContent()); // 文字答案
            
            // 填学生名
            User user = userMap.get(sub.getStudentId());
            vo.setStudentName(user != null ? user.getRealName() : "未知学生");
            
            // 填分数和AI评语
            Evaluation eval = evalMap.get(sub.getId());
            if (eval != null) {
                vo.setScore(eval.getAiScore());
                vo.setAiComment(eval.getAiComment());
                vo.setDiagnosisReport(eval.getDiagnosisReport());
            }
            
            // 填图片列表 (转为JSON数组字符串)
            List<String> imageUrls = imagesMap.get(sub.getId());
            if (imageUrls != null && !imageUrls.isEmpty()) {
                vo.setImages(cn.hutool.json.JSONUtil.toJsonStr(imageUrls));
            }
            
            return vo;
        }).collect(Collectors.toList());

        return Result.success(voList);
    }

    @Data
    public static class SubmitDTO {
        private Long assignmentId;
        private String images;  // 前端传来的是 JSON 字符串格式的图片URL数组
        private String content;
        
        // 解析 images JSON 字符串为 List
        public List<String> getImageUrls() {
            if (images == null || images.isEmpty()) {
                return new ArrayList<>();
            }
            try {
                return cn.hutool.json.JSONUtil.toList(images, String.class);
            } catch (Exception e) {
                return new ArrayList<>();
            }
        }
    }
}
