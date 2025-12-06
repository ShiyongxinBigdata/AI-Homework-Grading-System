package com.ai.homework.controller;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import com.ai.homework.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

@RestController
@RequestMapping("/file")
@Tag(name = "文件模块", description = "图片上传")
public class FileController {

    @Value("${app.upload.path}")
    private String uploadPath;

    @PostMapping("/upload")
    @Operation(summary = "上传图片")
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("文件为空");
        }

        // 1. 生成文件名
        String originalFilename = file.getOriginalFilename();
        String ext = FileUtil.extName(originalFilename);
        String newFileName = IdUtil.fastSimpleUUID() + "." + ext;

        // 2. 确保目录存在
        if (!FileUtil.exist(uploadPath)) {
            FileUtil.mkdir(uploadPath);
        }

        // 3. 保存文件
        File dest = new File(uploadPath + newFileName);
        try {
            file.transferTo(dest);
        } catch (IOException e) {
            return Result.error("文件保存失败: " + e.getMessage());
        }

        // 4. 返回访问URL (MVP阶段直接返回文件名或本地路径，实际项目应返回HTTP URL)
        // 为了方便前端回显，这里假设配置了静态资源映射
        String url = "/uploads/" + newFileName;
        return Result.success(url);
    }
}

