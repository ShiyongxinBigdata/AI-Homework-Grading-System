package com.ai.homework.service;

import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class OcrService {

    private static final String OCR_API_URL = "http://localhost:8000/ocr/batch";

    /**
     * 调用 Python 服务进行 OCR 识别
     * @param imagePaths 本地图片绝对路径列表
     * @return 识别出的文本
     */
    public String ocr(List<String> imagePaths) {
        if (imagePaths == null || imagePaths.isEmpty()) {
            return "";
        }

        // 构造请求体
        Map<String, Object> body = new HashMap<>();
        body.put("image_paths", imagePaths);

        try {
            log.info("Calling OCR Service: {}", imagePaths);
            String response = HttpRequest.post(OCR_API_URL)
                    .body(JSONUtil.toJsonStr(body))
                    .timeout(60000) // OCR可能较慢，设置60秒超时
                    .execute()
                    .body();

            JSONObject json = JSONUtil.parseObj(response);
            if (json.getInt("code") == 200) {
                String rawText = json.getStr("data");
                // 对代码进行后处理修复常见 OCR 错误
                return fixCommonOcrErrors(rawText);
            } else {
                log.error("OCR Service Error: {}", response);
                return "[OCR Service Failed]";
            }
        } catch (Exception e) {
            log.error("OCR Connection Failed. Is Python service running?", e);
            return "[OCR Service Unavailable - 请确保Python服务已启动]";
        }
    }
    
    /**
     * 修复常见的代码 OCR 识别错误
     */
    private String fixCommonOcrErrors(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        
        String result = text;
        
        // 1. 修复 Java 关键字常见误识别
        result = result.replaceAll("(?i)imp\\s*le\\s*ments", "implements");
        result = result.replaceAll("(?i)ex\\s*tends", "extends");
        result = result.replaceAll("(?i)pub\\s*lic", "public");
        result = result.replaceAll("(?i)pri\\s*vate", "private");
        result = result.replaceAll("(?i)pro\\s*tected", "protected");
        result = result.replaceAll("(?i)inter\\s*face", "interface");
        result = result.replaceAll("(?i)ab\\s*stract", "abstract");
        result = result.replaceAll("(?i)re\\s*turn", "return");
        result = result.replaceAll("(?i)Sys\\s*tem", "System");
        result = result.replaceAll("(?i)String\\s*\\[\\s*\\]", "String[]");
        
        // 2. 修复括号误识别 (runO -> run(), printlnO -> println())
        result = result.replaceAll("(\\w+)O\\s*(?=[;\\s\\n\\r]|$)", "$1()");
        result = result.replaceAll("(\\w+)\\s+O\\s*(?=[;\\s\\n\\r]|$)", "$1()");
        
        // 3. 修复中英文标点混用
        result = result.replace("；", ";");
        result = result.replace("：", ":");
        result = result.replace("（", "(");
        result = result.replace("）", ")");
        result = result.replace("｛", "{");
        result = result.replace("｝", "}");
        result = result.replace("【", "[");
        result = result.replace("】", "]");
        result = result.replace("“", "\"");
        result = result.replace("”", "\"");
        result = result.replace("'", "'");
        result = result.replace("'", "'");
        result = result.replace("，", ",");
        
        // 4. 修复常见的数字/字母混淆
        // 在代码上下文中，类名首字母大写，所以 0bject -> Object
        result = result.replaceAll("0bject", "Object");
        result = result.replaceAll("0verride", "Override");
        
        // 5. 修复 void main 等常见签名
        result = result.replaceAll("(?i)vo\\s*id", "void");
        result = result.replaceAll("(?i)ma\\s*in", "main");
        result = result.replaceAll("(?i)stat\\s*ic", "static");
        
        log.info("OCR text after fix: {}", result.substring(0, Math.min(200, result.length())) + "...");
        return result;
    }
    
    /**
     * 将相对路径 (/uploads/xxx.jpg) 转为绝对路径 (D:/.../uploads/xxx.jpg)
     */
    public String getAbsolutePath(String relativePath, String uploadBasePath) {
        if (relativePath == null) return null;
        // 移除 url 前缀 /uploads/
        String fileName = relativePath.replace("/uploads/", "");
        return uploadBasePath + fileName; // uploadBasePath 必须以 / 结尾
    }
}

