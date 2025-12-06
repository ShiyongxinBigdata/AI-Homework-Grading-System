package com.ai.homework.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.stp.StpUtil;
import com.ai.homework.common.result.Result;
import com.ai.homework.entity.Assignment;
import com.ai.homework.entity.Submission;
import com.ai.homework.entity.vo.AssignmentVO;
import com.ai.homework.service.IAssignmentService;
import com.ai.homework.service.ISubmissionService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 作业管理控制器
 */
@RestController
@RequestMapping("/assignment")
@Tag(name = "作业模块", description = "作业发布与查询")
public class AssignmentController {

    @Autowired
    private IAssignmentService assignmentService;
    
    @Autowired
    private ISubmissionService submissionService;

    @PostMapping("/create")
    @SaCheckRole("2") // 仅老师
    @Operation(summary = "发布新作业")
    public Result<Long> createAssignment(@RequestBody Assignment assignment) {
        // 自动填入当前老师ID
        assignment.setTeacherId(StpUtil.getLoginIdAsLong());
        // 设置状态为已发布
        assignment.setStatus((byte) 1);
        
        boolean success = assignmentService.save(assignment);
        if (success) {
            return Result.success(assignment.getId());
        } else {
            return Result.error("发布失败");
        }
    }

    @PutMapping("/update")
    @SaCheckRole("2") // 仅老师
    @Operation(summary = "修改作业")
    public Result<Boolean> updateAssignment(@RequestBody Assignment assignment) {
        if (assignment.getId() == null) {
            return Result.error("作业ID不能为空");
        }
        // 只有发布者才能修改 (可选校验)
        // Assignment old = assignmentService.getById(assignment.getId());
        // if (!old.getTeacherId().equals(StpUtil.getLoginIdAsLong())) ...
        
        boolean success = assignmentService.updateById(assignment);
        return Result.success(success);
    }

    @DeleteMapping("/{id}")
    @SaCheckRole("2") // 仅老师
    @Operation(summary = "删除作业")
    public Result<Boolean> deleteAssignment(@PathVariable Long id) {
        // MyBatis-Plus 默认开启了逻辑删除 (配置在 application.yml logic-delete-value: 1)
        // 所以 removeById 会自动更新 is_deleted = 1
        boolean success = assignmentService.removeById(id);
        return Result.success(success);
    }

    @GetMapping("/list")
    @Operation(summary = "分页查询作业列表（教师端）")
    public Result<Page<AssignmentVO>> listAssignments(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String statusFilter) {
        
        Page<Assignment> page = new Page<>(current, size);
        LambdaQueryWrapper<Assignment> wrapper = new LambdaQueryWrapper<>();
        
        // 状态筛选：ongoing-进行中, ended-已结束, draft-草稿
        if ("ongoing".equals(statusFilter)) {
            wrapper.eq(Assignment::getStatus, 1)
                   .and(w -> w.isNull(Assignment::getDeadline)
                           .or().gt(Assignment::getDeadline, LocalDateTime.now()));
        } else if ("ended".equals(statusFilter)) {
            wrapper.eq(Assignment::getStatus, 1)
                   .lt(Assignment::getDeadline, LocalDateTime.now());
        } else if ("draft".equals(statusFilter)) {
            wrapper.eq(Assignment::getStatus, 0);
        }
        
        wrapper.orderByDesc(Assignment::getCreatedTime);
        
        Page<Assignment> entityPage = assignmentService.page(page, wrapper);
        
        // 转换为 VO
        Page<AssignmentVO> voPage = new Page<>(entityPage.getCurrent(), entityPage.getSize(), entityPage.getTotal());
        List<AssignmentVO> voList = entityPage.getRecords().stream()
                .map(AssignmentVO::fromEntity)
                .collect(Collectors.toList());
        voPage.setRecords(voList);
        
        return Result.success(voPage);
    }
    
    /**
     * 学生端作业列表 - 带提交状态
     * @param tab: pending-待完成, submitted-已提交, graded-已批改
     */
    @GetMapping("/student/list")
    @Operation(summary = "学生端作业列表（带提交状态）")
    public Result<List<Map<String, Object>>> listStudentAssignments(
            @RequestParam(defaultValue = "pending") String tab) {
        
        Long studentId = StpUtil.getLoginIdAsLong();
        
        // 获取所有已发布的作业
        LambdaQueryWrapper<Assignment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Assignment::getStatus, 1) // 已发布
               .orderByDesc(Assignment::getCreatedTime);
        List<Assignment> assignments = assignmentService.list(wrapper);
        
        // 获取该学生的所有提交记录
        LambdaQueryWrapper<Submission> subWrapper = new LambdaQueryWrapper<>();
        subWrapper.eq(Submission::getStudentId, studentId);
        List<Submission> submissions = submissionService.list(subWrapper);
        
        // 构建 assignmentId -> Submission 映射
        Map<Long, Submission> submissionMap = submissions.stream()
                .collect(Collectors.toMap(Submission::getAssignmentId, s -> s, (a, b) -> b));
        
        // 组装结果并按tab筛选
        List<Map<String, Object>> result = assignments.stream()
                .map(a -> {
                    AssignmentVO vo = AssignmentVO.fromEntity(a);
                    Submission sub = submissionMap.get(a.getId());
                    
                    // 计算学生视角的状态
                    String studentStatus;
                    Integer score = null;
                    Long submissionId = null;
                    
                    if (sub == null) {
                        // 未提交
                        studentStatus = vo.getExpired() ? "expired" : "pending";
                    } else if (sub.getStatus() == null || sub.getStatus() == 0) {
                        // 已提交待批改
                        studentStatus = "submitted";
                        submissionId = sub.getId();
                    } else {
                        // 已批改
                        studentStatus = "graded";
                        score = sub.getTotalScore();
                        submissionId = sub.getId();
                    }
                    
                    // 计算 submissionStatus 数字状态 (前端使用)
                    // 0-未提交/待完成, 1-已提交待批改, 2-已批改
                    int submissionStatus = 0;
                    if ("submitted".equals(studentStatus)) {
                        submissionStatus = 1;
                    } else if ("graded".equals(studentStatus)) {
                        submissionStatus = 2;
                    }
                    
                    // 构建返回数据
                    Map<String, Object> item = new java.util.HashMap<>();
                    item.put("id", vo.getId());
                    item.put("title", vo.getTitle());
                    item.put("description", vo.getDescription());
                    item.put("subjectName", "作业"); // 暂用默认值，后续可关联学科表
                    item.put("deadline", vo.getDeadline());
                    item.put("remainingTime", vo.getRemainingTime());
                    item.put("statusText", getStatusText(studentStatus)); // 状态文本
                    item.put("expired", vo.getExpired());
                    item.put("status", vo.getStatus());
                    item.put("createdTime", vo.getCreatedTime());
                    item.put("studentStatus", studentStatus);
                    item.put("submissionStatus", submissionStatus); // 数字状态
                    item.put("totalScore", score);
                    item.put("score", score);
                    item.put("submissionId", submissionId);
                    
                    return item;
                })
                .filter(item -> {
                    // tab=all 时返回所有
                    if ("all".equals(tab)) {
                        return true;
                    }
                    String studentStatus = (String) item.get("studentStatus");
                    switch (tab) {
                        case "pending":
                            return "pending".equals(studentStatus) || "expired".equals(studentStatus);
                        case "submitted":
                            return "submitted".equals(studentStatus);
                        case "graded":
                            return "graded".equals(studentStatus);
                        default:
                            return true;
                    }
                })
                .collect(Collectors.toList());
        
        return Result.success(result);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "获取作业详情")
    public Result<AssignmentVO> getAssignment(@PathVariable Long id) {
        Assignment entity = assignmentService.getById(id);
        AssignmentVO vo = AssignmentVO.fromEntity(entity);
        
        // 如果是学生角色，隐藏参考答案
        try {
            int role = Integer.parseInt(StpUtil.getLoginIdAsString().split("_")[0]);
            // 实际使用 StpUtil.getSession 或自定义方式获取用户角色
        } catch (Exception ignored) {}
        
        // 简单方案：检查当前用户角色，学生则清空参考答案
        // 这里暂时返回完整信息，由前端控制显示
        return Result.success(vo);
    }
    
    /**
     * 获取学生视角的状态文本
     */
    private String getStatusText(String studentStatus) {
        switch (studentStatus) {
            case "pending":
                return "待完成";
            case "expired":
                return "已截止";
            case "submitted":
                return "待批改";
            case "graded":
                return "已批改";
            default:
                return "未知";
        }
    }
}
