package com.qukuailian.drp.modules.file.controller;

import com.qukuailian.drp.common.exception.BusinessException;
import com.qukuailian.drp.common.exception.ErrorCode;
import com.qukuailian.drp.common.result.Result;
import com.qukuailian.drp.modules.file.dto.FileUploadResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;

/**
 * 文件模块控制器。
 * 负责接收 HTTP 请求、做参数校验与参数转换，并调用对应 Service 返回统一结果。
 */
@Tag(name = "文件模块")
@RestController
@RequestMapping("/api/files")
public class FileController {

    private static final Logger log = LoggerFactory.getLogger(FileController.class);

    @Value("${file.upload-path}")
    private String uploadPath;

    /**
     * 上传文件。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "上传文件")
    @PostMapping("/upload")
    public Result<FileUploadResponse> upload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "文件不能为空");
        }

        try {
            // 确保目录存在
            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            // 计算 SHA-256 哈希
            byte[] bytes = file.getBytes();
            String hash = calculateSHA256(bytes);

            // 保存文件
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String newFilename = UUID.randomUUID().toString() + extension;
            File dest = new File(uploadDir.getAbsolutePath() + File.separator + newFilename);
            file.transferTo(dest);

            // 返回信息
            FileUploadResponse response = FileUploadResponse.builder()
                    .fileUrl("/uploads/" + newFilename)
                    .fileHash(hash)
                    .fileName(originalFilename)
                    .size(file.getSize())
                    .build();

            return Result.ok(response);
        } catch (IOException | NoSuchAlgorithmException e) {
            log.error("File upload failed", e);
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "文件上传失败");
        }
    }

    /**
     * 计算内容的 SHA-256 摘要。
     * 常用于文件上传或材料落盘时生成防篡改指纹。
     */
    private String calculateSHA256(byte[] data) throws NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(data);
        StringBuilder hexString = new StringBuilder();
        for (byte b : hash) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) hexString.append('0');
            hexString.append(hex);
        }
        return hexString.toString();
    }
}
