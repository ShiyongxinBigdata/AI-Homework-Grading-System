package com.ai.homework.generator;

import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.config.OutputFile;
import com.baomidou.mybatisplus.generator.engine.VelocityTemplateEngine;
import org.junit.jupiter.api.Test;

import java.util.Collections;

/**
 * 代码生成器 - 一键生成 Entity, Mapper, Service, Controller
 */
public class CodeGenerator {

    @Test
    public void generate() {
        // 1. 数据库配置
        String url = "jdbc:mysql://localhost:3306/ai_homework_db?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true";
        String username = "root";
        String password = "123456"; // 您的数据库密码

        String projectPath = System.getProperty("user.dir");
        System.out.println("Current Dir: " + projectPath);
        
        FastAutoGenerator.create(url, username, password)
                .globalConfig(builder -> {
                    builder.author("AI-Assistant")
                            // .enableSwagger() // 禁用 Swagger
                            .outputDir(projectPath + "/src/main/java");
                })
                .packageConfig(builder -> {
                    builder.parent("com.ai.homework")
                            .entity("entity")
                            .service("service")
                            .serviceImpl("service.impl")
                            .mapper("mapper")
                            .xml("mapper.xml")
                            .controller("controller")
                            .pathInfo(Collections.singletonMap(OutputFile.xml, projectPath + "/src/main/resources/mapper"));
                })
                .strategyConfig(builder -> {
                    builder.addInclude("sys_user", "hw_assignment", "hw_submission", "hw_submission_detail", "hw_evaluation")
                            .addTablePrefix("sys_", "hw_")
                            
                            // 开启强制覆盖模式
                            .entityBuilder().enableFileOverride().enableLombok().enableTableFieldAnnotation().logicDeleteColumnName("is_deleted")
                            .mapperBuilder().enableFileOverride()
                            .serviceBuilder().enableFileOverride()
                            .controllerBuilder().enableFileOverride().enableRestStyle();
                })
                .templateEngine(new VelocityTemplateEngine())
                .execute();
    }
}
