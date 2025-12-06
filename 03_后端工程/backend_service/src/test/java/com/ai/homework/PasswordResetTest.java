package com.ai.homework;

import com.ai.homework.entity.User;
import com.ai.homework.service.IUserService;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class PasswordResetTest {

    @Autowired
    private IUserService userService;

    @Test
    void resetPasswordsToPlaintext() {
        // 将 teacher01 和 student01 的密码重置为明文 123456
        boolean success = userService.update(new LambdaUpdateWrapper<User>()
                .set(User::getPassword, "123456")
                .in(User::getUsername, "teacher01", "student01"));
        
        System.out.println("密码重置结果: " + (success ? "成功" : "失败 (用户可能不存在)"));
    }
}

