package com.whut.lostfound.controller;

import com.whut.lostfound.vo.Result;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/upload")
public class UploadController {

    private static final String UPLOAD_DIR = System.getProperty("user.dir") + File.separator + "uploads";

    /** 允许的图片扩展名 */
    private static final List<String> ALLOWED_EXTENSIONS =
            Arrays.asList("jpg", "jpeg", "png", "gif", "webp");

    /** 允许的最大文件大小：5MB */
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024L;

    @PostMapping("/image")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("请选择要上传的文件");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            return Result.error("文件大小不能超过 5MB");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.contains(".")) {
            return Result.error("非法的文件名");
        }

        String extension = originalFilename
                .substring(originalFilename.lastIndexOf(".") + 1)
                .toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            return Result.error("仅支持 jpg、jpeg、png、gif、webp 格式的图片");
        }

        // 确保上传目录存在
        File uploadDir = new File(UPLOAD_DIR);
        if (!uploadDir.exists() && !uploadDir.mkdirs()) {
            return Result.error("上传目录创建失败");
        }

        // 生成唯一文件名，避免路径穿越与覆盖
        String filename = UUID.randomUUID().toString() + "." + extension;

        File dest = new File(uploadDir, filename);
        try {
            file.transferTo(dest);
            String imageUrl = "/uploads/" + filename;
            return Result.success("图片上传成功", imageUrl);
        } catch (IOException e) {
            return Result.error("图片上传失败，请稍后重试");
        }
    }
}
