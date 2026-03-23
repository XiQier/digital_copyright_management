package com.qukuailian.drp.modules.contract.controller;

import com.qukuailian.drp.common.annotation.SignatureRequired;
import com.qukuailian.drp.common.result.Result;
import com.qukuailian.drp.modules.contract.entity.Contract;
import com.qukuailian.drp.modules.contract.service.ContractService;
import com.qukuailian.drp.modules.evidence.entity.EvidenceRecord;
import com.qukuailian.drp.modules.evidence.service.EvidenceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 电子合同模块控制器。
 * 负责接收 HTTP 请求、做参数校验与参数转换，并调用对应 Service 返回统一结果。
 */
@Tag(name = "电子合同模块")
@RestController
@RequestMapping("/api/contracts")
public class ContractController {

    @Resource
    private ContractService contractService;

    @Resource
    private EvidenceService evidenceService;

    /**
     * 获取我的合同列表。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "获取我的合同列表")
    @GetMapping("/my")
    public Result<List<Contract>> listMyContracts() {
        return Result.ok(contractService.listMyContracts());
    }

    /**
     * 获取合同 PDF 文件（供预览/下载，经 API 返回以支持 CORS）。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "获取合同 PDF 文件（供预览/下载，经 API 返回以支持 CORS）")
    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> getContractPdf(@PathVariable("id") String idStr) {
        Long id = parseContractId(idStr);
        byte[] bytes = contractService.getContractPdfBytes(id);
        Contract contract = contractService.getById(id);
        String filename = (contract != null && contract.getContractNo() != null)
                ? contract.getContractNo() + ".pdf" : "contract.pdf";
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                .body(bytes);
    }

    /**
     * 把字符串形式的合同 ID 安全转换为 Long。
     * 这样可以兼顾前端大整数传输和后端主键查询的稳定性。
     */
    private Long parseContractId(String idStr) {
        try {
            return Long.parseLong(idStr);
        } catch (NumberFormatException e) {
            throw new com.qukuailian.drp.common.exception.BusinessException(
                com.qukuailian.drp.common.exception.ErrorCode.PARAMS_ERROR, "合同ID格式错误");
        }
    }

    /**
     * 获取合同详情。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "获取合同详情")
    @GetMapping("/{id}")
    public Result<Contract> getContract(@PathVariable("id") String idStr) {
        Long id = parseContractId(idStr);
        Contract contract = contractService.getContractDetail(id);
        if (contract != null) {
            // 查询该合同是否已有链上存证记录，并将结果挂到扩展字段中
            EvidenceRecord record = evidenceService.getByBiz("CONTRACT", contract.getId());
            if (record != null) {
                contract.setEvidenceTxHash(record.getTxHash());
                contract.setEvidenceHashSha256(record.getEvidenceHashSha256());
                contract.setEvidenceExplorerUrl(record.getExplorerUrl());
            }
        }
        return Result.ok(contract);
    }

    /**
     * 签署合同（关键操作，需要签名）。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "签署合同（关键操作，需要签名）")
    @SignatureRequired
    @PostMapping("/{contractId}/sign")
    public Result<Contract> signContract(
            @PathVariable("contractId") String contractIdStr,
            @RequestParam("signAs") String signAs) {
        Long contractId = parseContractId(contractIdStr);
        return Result.ok(contractService.signContract(contractId, signAs));
    }

    /**
     * 合同 hash 上链存证。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "合同 hash 上链存证")
    @PostMapping("/{contractId}/evidence/onchain")
    public Result<EvidenceRecord> onChainContract(@PathVariable("contractId") String contractIdStr) {
        Long contractId = parseContractId(contractIdStr);
        EvidenceRecord record = contractService.onChainContract(contractId);
        return Result.ok(record);
    }
}
