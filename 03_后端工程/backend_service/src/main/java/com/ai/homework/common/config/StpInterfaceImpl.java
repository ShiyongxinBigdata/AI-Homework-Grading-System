package com.ai.homework.common.config;

import cn.dev33.satoken.stp.StpInterface;
import com.ai.homework.entity.User;
import com.ai.homework.service.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 自定义权限验证接口扩展
 */
@Component
public class StpInterfaceImpl implements StpInterface {

    @Autowired
    private IUserService userService;

    /**
     * 返回一个账号所拥有的权限码集合 
     */
    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        // 本项目MVP阶段暂无细粒度权限控制，只有角色控制
        return new ArrayList<>();
    }

    /**
     * 返回一个账号所拥有的角色标识集合 (权限与角色可分开校验)
     */
    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        List<String> list = new ArrayList<>();
        
        // 1. 获取用户
        long userId = Long.parseLong(loginId.toString());
        User user = userService.getById(userId);
        
        // 2. 添加角色 (转为String)
        if (user != null && user.getRole() != null) {
            list.add(String.valueOf(user.getRole()));
        }
        
        return list;
    }
}

