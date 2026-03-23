package com.qukuailian.drp.modules.evidence.controller;

import com.qukuailian.drp.common.annotation.SignatureRequired;
import com.qukuailian.drp.common.result.Result;
import com.qukuailian.drp.modules.evidence.entity.EvidenceRecord;
import com.qukuailian.drp.modules.evidence.service.EvidenceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;

/**
 * 存证模块控制器。
 * 负责接收 HTTP 请求、做参数校验与参数转换，并调用对应 Service 返回统一结果。
 */
@Tag(name = "存证模块")
@RestController
@RequestMapping("/api/evidences")
public class EvidenceController {

    @Resource
    private EvidenceService evidenceService;

    /**
     * 关键操作存证上链（需要签名）。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "关键操作存证上链（需要签名）")
    @SignatureRequired
    @PostMapping("/on-chain")
    public Result<EvidenceRecord> onChain(@RequestParam("bizType") String bizType, 
                                         @RequestParam("bizId") Long bizId, 
                                         @RequestParam("fileHash") String fileHash) {
        return Result.ok(evidenceService.onChain(bizType, bizId, fileHash));
    }

    /**
     * 获取存证详情。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "获取存证详情")
    @GetMapping("/{id}")
    public Result<EvidenceRecord> getEvidence(@PathVariable("id") Long id) {
        return Result.ok(evidenceService.getById(id));
    }

    /**
     * 按交易哈希查询存证（区块链浏览器用，公开）。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "按交易哈希查询存证（区块链浏览器用，公开）")
    @GetMapping("/by-tx/{txHash}")
    public Result<EvidenceRecord> getEvidenceByTxHash(@PathVariable("txHash") String txHash) {
        return Result.ok(evidenceService.getByTxHash(txHash));
    }

    /**
     * 获取最近存证列表（区块链浏览器用，公开）。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "获取最近存证列表（区块链浏览器用，公开）")
    @GetMapping("/recent")
    public Result<java.util.List<EvidenceRecord>> getRecentEvidences(
            @RequestParam(value = "limit", defaultValue = "20") Integer limit) {
        return Result.ok(evidenceService.listRecent(limit));
    }
}
