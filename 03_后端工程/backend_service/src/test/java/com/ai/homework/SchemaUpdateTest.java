package com.ai.homework;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest
class SchemaUpdateTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void addContentColumn() {
        try {
            jdbcTemplate.execute("ALTER TABLE hw_submission ADD COLUMN content TEXT COMMENT '提交的文本内容' AFTER student_id");
            System.out.println("字段 content 添加成功");
        } catch (Exception e) {
            System.out.println("字段可能已存在: " + e.getMessage());
        }
    }
}

