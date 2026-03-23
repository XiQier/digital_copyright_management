package com.qukuailian.drp.modules.evidencepack.controller;

import com.qukuailian.drp.common.annotation.SignatureRequired;
import com.qukuailian.drp.common.auth.UserContext;
import com.qukuailian.drp.common.exception.BusinessException;
import com.qukuailian.drp.common.exception.ErrorCode;
import com.qukuailian.drp.common.result.Result;
import com.qukuailian.drp.modules.evidencepack.entity.EvidencePackage;
import com.qukuailian.drp.modules.evidencepack.service.EvidencePackService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.io.File;
import java.nio.file.Paths;
import java.util.List;
import com.qukuailian.drp.modules.evidence.service.EvidenceService;
import com.qukuailian.drp.modules.evidence.entity.EvidenceRecord;

/**
 * 证据包模块控制器。
 * 负责接收 HTTP 请求、做参数校验与参数转换，并调用对应 Service 返回统一结果。
 */
@Tag(name = "证据包模块")
@RestController
@RequestMapping("/api/evidence-packs")
public class EvidencePackController {

    @Resource
    private EvidencePackService evidencePackService;

    @Resource
    private EvidenceService evidenceService;

    @Value("${file.upload-path}")
    private String uploadPath;

    /**
     * 一键生成PDF司法证据包（关键操作，需要签名）。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "一键生成PDF司法证据包（关键操作，需要签名）")
    @SignatureRequired
    @PostMapping("/export")
    public Result<EvidencePackage> export(@RequestParam("relatedType") String relatedType, @RequestParam("relatedId") Long relatedId) {
        return Result.ok(evidencePackService.createPackage(relatedType, relatedId));
    }

    /**
     * 获取我的证据包列表。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "获取我的证据包列表")
    @GetMapping("/my")
    public Result<List<EvidencePackage>> listMy() {
        return Result.ok(evidencePackService.listMyPackages());
    }

    /**
     * 获取证据包详情。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "获取证据包详情")
    @GetMapping("/{id}")
    public Result<EvidencePackage> get(@PathVariable("id") Long id) {
        EvidencePackage pack = evidencePackService.getById(id);
        if (pack == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR);
        }
        if (!pack.getRequestUserId().equals(UserContext.getUserId()) && !"ADMIN".equals(UserContext.getRole())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        // 查询是否已有链上存证记录，如有则挂到扩展字段上，便于前端展示
        EvidenceRecord record = evidenceService.getByBiz("EVIDENCE_PACKAGE", pack.getId());
        if (record != null) {
            pack.setEvidenceTxHash(record.getTxHash());
            pack.setEvidenceHashSha256(record.getEvidenceHashSha256());
            pack.setEvidenceExplorerUrl(record.getExplorerUrl());
            pack.setEvidenceBlockNumber(record.getBlockNumber());
        }
        return Result.ok(pack);
    }

    /**
     * 下载证据包PDF。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "下载证据包PDF")
    @GetMapping("/{id}/download")
    public ResponseEntity<org.springframework.core.io.Resource> download(@PathVariable("id") Long id) {
        EvidencePackage pack = evidencePackService.getById(id);
        if (pack == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR);
        }
        if (!pack.getRequestUserId().equals(UserContext.getUserId()) && !"ADMIN".equals(UserContext.getRole())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        if (pack.getPdfUrl() == null || pack.getPdfUrl().isEmpty()) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "证据包尚未生成PDF");
        }

        String pdfUrl = pack.getPdfUrl().replace("\\", "/");
        while (pdfUrl.startsWith("/")) {
            pdfUrl = pdfUrl.substring(1);
        }
        File file = Paths.get(uploadPath, pdfUrl).normalize().toFile();
        if (!file.exists()) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "PDF文件不存在");
        }

        org.springframework.core.io.Resource resource = new FileSystemResource(file);
        // 根据后缀判断返回类型（兼容 ZIP 打包后的证据包）
        MediaType mediaType;
        String filename = file.getName();
        String lowerName = filename.toLowerCase();
        if (lowerName.endsWith(".zip")) {
            mediaType = MediaType.APPLICATION_OCTET_STREAM;
        } else {
            mediaType = MediaType.APPLICATION_PDF;
        }
        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(resource);
    }

    /**
     * 证据包 hash 上链存证（可选）。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "证据包 hash 上链存证（可选）")
    @PostMapping("/{packageId}/evidence/onchain")
    public Result<EvidenceRecord> onChainEvidence(@PathVariable("packageId") Long packageId) {
        EvidencePackage pack = evidencePackService.getById(packageId);
        if (pack == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR);
        }
        if (!pack.getRequestUserId().equals(UserContext.getUserId()) && !"ADMIN".equals(UserContext.getRole())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        if (pack.getPdfHashSha256() == null || pack.getPdfHashSha256().isEmpty()) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "证据包PDF哈希为空，无法上链");
        }
        
        return Result.ok(evidenceService.onChain("EVIDENCE_PACKAGE", packageId, pack.getPdfHashSha256()));
    }
}
