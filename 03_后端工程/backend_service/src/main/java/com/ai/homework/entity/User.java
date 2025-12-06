package com.ai.homework.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 系统用户表
 * </p>
 *
 * @author AI-Assistant
 * @since 2025-12-03
 */
@Getter
@Setter
@TableName("sys_user")
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 登录账号(学号/工号)
     */
    @TableField("username")
    private String username;

    /**
     * 登录密码(BCrypt加密)
     */
    @TableField("password")
    private String password;

    /**
     * 真实姓名
     */
    @TableField("real_name")
    private String realName;

    /**
     * 角色: 1-学生, 2-老师, 9-管理员
     */
    @TableField("role")
    private Byte role;

    /**
     * 头像URL
     */
    @TableField("avatar")
    private String avatar;

    /**
     * 班级名称(学生必填)
     */
    @TableField("class_name")
    private String className;

    /**
     * 创建时间
     */
    @TableField("created_time")
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @TableField("updated_time")
    private LocalDateTime updatedTime;

    /**
     * 逻辑删除: 0-正常, 1-删除
     */
    @TableField("is_deleted")
    @TableLogic
    private Byte isDeleted;
}
