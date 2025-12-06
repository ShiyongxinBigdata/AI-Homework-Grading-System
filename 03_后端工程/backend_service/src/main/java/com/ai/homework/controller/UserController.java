package com.ai.homework.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.stp.StpUtil;
import com.ai.homework.common.result.Result;
import com.ai.homework.entity.User;
import com.ai.homework.service.IUserService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import cn.hutool.crypto.digest.BCrypt;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户管理控制器
 */
@RestController
@RequestMapping("/user")
@Tag(name = "用户模块", description = "用户查询与管理")
public class UserController {

    @Autowired
    private IUserService userService;

    @GetMapping("/info")
    @Operation(summary = "获取当前用户信息")
    public Result<User> getUserInfo() {
        // 从 Token 获取 userId
        long userId = StpUtil.getLoginIdAsLong();
        User user = userService.getById(userId);
        user.setPassword(null); // 脱敏
        return Result.success(user);
    }

    @GetMapping("/student/list")
    @SaCheckRole("2") // 仅老师可访问 (Role=2)
    @Operation(summary = "获取所有学生列表")
    public Result<List<User>> getStudentList() {
        // 查询所有 role=1 (学生) 的用户
        List<User> students = userService.list(new LambdaQueryWrapper<User>()
                .eq(User::getRole, 1)
                .orderByDesc(User::getCreatedTime));
        
        // 脱敏
        students.forEach(s -> s.setPassword(null));
        return Result.success(students);
    }
    
    @GetMapping("/student/page")
    @SaCheckRole("2")
    @Operation(summary = "分页查询学生列表")
    public Result<Page<User>> getStudentPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String className) {
        
        LambdaQueryWrapper<User> query = new LambdaQueryWrapper<User>()
                .eq(User::getRole, 1);
        
        // 关键词搜索（学号或姓名）
        if (StringUtils.hasText(keyword)) {
            query.and(q -> q
                    .like(User::getUsername, keyword)
                    .or()
                    .like(User::getRealName, keyword));
        }
        
        // 按班级筛选
        if (StringUtils.hasText(className)) {
            query.eq(User::getClassName, className);
        }
        
        query.orderByDesc(User::getCreatedTime);
        
        Page<User> pageResult = userService.page(new Page<>(page, size), query);
        
        // 脱敏
        pageResult.getRecords().forEach(s -> s.setPassword(null));
        return Result.success(pageResult);
    }
    
    @GetMapping("/student/classes")
    @SaCheckRole("2")
    @Operation(summary = "获取所有班级列表")
    public Result<List<String>> getClassList() {
        // 查询所有学生的班级（去重）
        List<User> students = userService.list(new LambdaQueryWrapper<User>()
                .eq(User::getRole, 1)
                .select(User::getClassName)
                .isNotNull(User::getClassName)
                .groupBy(User::getClassName));
        
        List<String> classes = students.stream()
                .map(User::getClassName)
                .filter(StringUtils::hasText)
                .distinct()
                .sorted()
                .toList();
        
        return Result.success(classes);
    }
    
    @GetMapping("/student/{id}")
    @SaCheckRole("2")
    @Operation(summary = "获取学生详情")
    public Result<User> getStudent(@PathVariable Long id) {
        User student = userService.getById(id);
        if (student == null || student.getRole() != 1) {
            return Result.error("学生不存在");
        }
        student.setPassword(null);
        return Result.success(student);
    }
    
    @PostMapping("/student")
    @SaCheckRole("2")
    @Operation(summary = "添加学生")
    public Result<String> addStudent(@RequestBody StudentDTO dto) {
        // 校验必填字段
        if (!StringUtils.hasText(dto.getUsername())) {
            return Result.error("学号不能为空");
        }
        if (!StringUtils.hasText(dto.getRealName())) {
            return Result.error("姓名不能为空");
        }
        
        // 检查学号是否已存在
        User existing = userService.getOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername()));
        if (existing != null) {
            return Result.error("学号已存在");
        }
        
        // 创建学生
        User student = new User();
        student.setUsername(dto.getUsername());
        student.setRealName(dto.getRealName());
        student.setClassName(dto.getClassName());
        student.setRole((byte) 1); // 学生角色
        
        // 默认密码：123456
        String password = StringUtils.hasText(dto.getPassword()) ? dto.getPassword() : "123456";
        student.setPassword(BCrypt.hashpw(password));
        
        student.setCreatedTime(LocalDateTime.now());
        student.setUpdatedTime(LocalDateTime.now());
        student.setIsDeleted((byte) 0);
        
        userService.save(student);
        return Result.success("添加成功");
    }
    
    @PutMapping("/student/{id}")
    @SaCheckRole("2")
    @Operation(summary = "更新学生信息")
    public Result<String> updateStudent(@PathVariable Long id, @RequestBody StudentDTO dto) {
        User student = userService.getById(id);
        if (student == null || student.getRole() != 1) {
            return Result.error("学生不存在");
        }
        
        // 如果修改了学号，检查是否重复
        if (StringUtils.hasText(dto.getUsername()) && !dto.getUsername().equals(student.getUsername())) {
            User existing = userService.getOne(new LambdaQueryWrapper<User>()
                    .eq(User::getUsername, dto.getUsername()));
            if (existing != null) {
                return Result.error("学号已存在");
            }
            student.setUsername(dto.getUsername());
        }
        
        if (StringUtils.hasText(dto.getRealName())) {
            student.setRealName(dto.getRealName());
        }
        if (dto.getClassName() != null) {
            student.setClassName(dto.getClassName());
        }
        
        student.setUpdatedTime(LocalDateTime.now());
        userService.updateById(student);
        return Result.success("更新成功");
    }
    
    @DeleteMapping("/student/{id}")
    @SaCheckRole("2")
    @Operation(summary = "删除学生")
    public Result<String> deleteStudent(@PathVariable Long id) {
        User student = userService.getById(id);
        if (student == null || student.getRole() != 1) {
            return Result.error("学生不存在");
        }
        
        userService.removeById(id);
        return Result.success("删除成功");
    }
    
    @PostMapping("/student/{id}/reset-password")
    @SaCheckRole("2")
    @Operation(summary = "重置学生密码")
    public Result<String> resetStudentPassword(@PathVariable Long id) {
        User student = userService.getById(id);
        if (student == null || student.getRole() != 1) {
            return Result.error("学生不存在");
        }
        
        // 重置为默认密码 123456
        student.setPassword(BCrypt.hashpw("123456"));
        student.setUpdatedTime(LocalDateTime.now());
        userService.updateById(student);
        
        return Result.success("密码已重置为 123456");
    }
    
    @PostMapping("/student/batch")
    @SaCheckRole("2")
    @Operation(summary = "批量添加学生")
    public Result<String> batchAddStudents(@RequestBody BatchStudentDTO dto) {
        if (dto.getStudents() == null || dto.getStudents().isEmpty()) {
            return Result.error("学生列表不能为空");
        }
        
        int successCount = 0;
        int failCount = 0;
        StringBuilder failMsg = new StringBuilder();
        
        for (StudentDTO s : dto.getStudents()) {
            // 检查学号是否已存在
            User existing = userService.getOne(new LambdaQueryWrapper<User>()
                    .eq(User::getUsername, s.getUsername()));
            if (existing != null) {
                failCount++;
                failMsg.append(s.getUsername()).append("(已存在) ");
                continue;
            }
            
            User student = new User();
            student.setUsername(s.getUsername());
            student.setRealName(s.getRealName());
            student.setClassName(StringUtils.hasText(s.getClassName()) ? s.getClassName() : dto.getDefaultClassName());
            student.setRole((byte) 1);
            student.setPassword(BCrypt.hashpw("123456"));
            student.setCreatedTime(LocalDateTime.now());
            student.setUpdatedTime(LocalDateTime.now());
            student.setIsDeleted((byte) 0);
            
            userService.save(student);
            successCount++;
        }
        
        String msg = String.format("成功添加 %d 人", successCount);
        if (failCount > 0) {
            msg += String.format("，失败 %d 人：%s", failCount, failMsg.toString().trim());
        }
        return Result.success(msg);
    }
    
    /**
     * 学生信息 DTO
     */
    @Data
    public static class StudentDTO {
        private String username;    // 学号
        private String realName;    // 姓名
        private String className;   // 班级
        private String password;    // 密码（可选，默认123456）
    }
    
    /**
     * 批量添加学生 DTO
     */
    @Data
    public static class BatchStudentDTO {
        private List<StudentDTO> students;
        private String defaultClassName; // 默认班级
    }
}
