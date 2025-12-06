package com.ai.homework.service.impl;

import com.ai.homework.entity.User;
import com.ai.homework.mapper.UserMapper;
import com.ai.homework.service.IUserService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 系统用户表 服务实现类
 * </p>
 *
 * @author AI-Assistant
 * @since 2025-12-03
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

}
