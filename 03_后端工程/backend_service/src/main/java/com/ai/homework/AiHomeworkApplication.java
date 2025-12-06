package com.ai.homework;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.mybatis.spring.annotation.MapperScan;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@SpringBootApplication
@MapperScan("com.ai.homework.mapper") // 扫描 Mapper 接口
public class AiHomeworkApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiHomeworkApplication.class, args);
        log.info("\n----------------------------------------------------------\n\t" +
                "AI智能作业批改系统 (Backend) 启动成功! \n\t" +
                "API 文档地址: http://localhost:8900/doc.html\n" +
                "----------------------------------------------------------");
    }
}

