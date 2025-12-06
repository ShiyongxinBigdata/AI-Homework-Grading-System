package com.ai.homework.controller;

import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.util.SaResult;
import cn.hutool.crypto.digest.BCrypt;
import com.ai.homework.common.result.Result;
import com.ai.homework.entity.User;
import com.ai.homework.service.IUserService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@Tag(name = "认证模块", description = "登录与注销")
public class AuthController {

    @Autowired
    private IUserService userService;

    @PostMapping("/login")
    @Operation(summary = "用户登录")
    public Result<LoginVO> login(@RequestBody LoginDTO loginDTO) {
        // 1. 查询用户
        User user = userService.getOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, loginDTO.getUsername()));

        // 2. 校验用户是否存在
        if (user == null) {
            return Result.error(400, "用户不存在");
        }

        // 3. 校验密码 (支持明文和BCrypt两种方式)
        boolean passwordMatch = false;
        String storedPassword = user.getPassword();
        
        // 如果是BCrypt哈希 (以$2a$开头)
        if (storedPassword.startsWith("$2a$")) {
            passwordMatch = BCrypt.checkpw(loginDTO.getPassword(), storedPassword);
        } else {
            // 明文比对 (仅用于测试)
            passwordMatch = storedPassword.equals(loginDTO.getPassword());
        }
        
        if (!passwordMatch) {
            return Result.error(400, "密码错误");
        }

        // 4. Sa-Token 登录
        StpUtil.login(user.getId());

        // 5. 返回 Token 和用户信息
        LoginVO vo = new LoginVO();
        vo.setToken(StpUtil.getTokenValue());
        vo.setUserId(user.getId());
        vo.setRealName(user.getRealName());
        vo.setRole(user.getRole().intValue());
        
        return Result.success(vo);
    }

    @PostMapping("/logout")
    @Operation(summary = "注销登录")
    public Result<String> logout() {
        StpUtil.logout();
        return Result.success("注销成功");
    }

    @PostMapping("/change-password")
    @Operation(summary = "修改密码")
    public Result<String> changePassword(@RequestBody ChangePasswordDTO dto) {
        // 1. 获取当前用户
        long userId = StpUtil.getLoginIdAsLong();
        User user = userService.getById(userId);
        
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        // 2. 验证旧密码
        String storedPassword = user.getPassword();
        boolean passwordMatch = false;
        
        if (storedPassword.startsWith("$2a$")) {
            passwordMatch = BCrypt.checkpw(dto.getOldPassword(), storedPassword);
        } else {
            passwordMatch = storedPassword.equals(dto.getOldPassword());
        }
        
        if (!passwordMatch) {
            return Result.error("原密码错误");
        }
        
        // 3. 验证新密码
        if (dto.getNewPassword() == null || dto.getNewPassword().length() < 6) {
            return Result.error("新密码长度不能少于6位");
        }
        
        if (!dto.getNewPassword().equals(dto.getConfirmPassword())) {
            return Result.error("两次输入的密码不一致");
        }
        
        // 4. 更新密码 (使用BCrypt加密)
        String newHashedPassword = BCrypt.hashpw(dto.getNewPassword());
        user.setPassword(newHashedPassword);
        userService.updateById(user);
        
        return Result.success("密码修改成功");
    }

    @Data
    public static class ChangePasswordDTO {
        private String oldPassword;
        private String newPassword;
        private String confirmPassword;
    }

    @Data
    public static class LoginDTO {
        private String username;
        private String password;
    }

    @Data
    public static class LoginVO {
        private String token;
        private Long userId;
        private String realName;
        private Integer role; 
    }
}
