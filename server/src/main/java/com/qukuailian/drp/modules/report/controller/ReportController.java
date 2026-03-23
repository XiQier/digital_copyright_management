package com.qukuailian.drp.modules.report.controller;

import com.qukuailian.drp.common.annotation.SignatureRequired;
import com.qukuailian.drp.common.result.Result;
import com.qukuailian.drp.modules.report.dto.ReportSubmitDTO;
import com.qukuailian.drp.modules.report.entity.ReportCase;
import com.qukuailian.drp.modules.report.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 维权举报模块控制器。
 * 负责接收 HTTP 请求、做参数校验与参数转换，并调用对应 Service 返回统一结果。
 */
@Tag(name = "维权举报模块")
@RestController
@RequestMapping("/api/reports")
public class ReportController {

    @Resource
    private ReportService reportService;

    /**
     * 提交举报（关键操作，需要签名）。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "提交举报（关键操作，需要签名）")
    @SignatureRequired
    @PostMapping("/submit")
    public Result<ReportCase> submitReport(@RequestBody ReportSubmitDTO submitDTO) {
        return Result.ok(reportService.submitReport(submitDTO));
    }

    /**
     * 获取我的举报列表。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "获取我的举报列表")
    @GetMapping("/my")
    public Result<List<ReportCase>> listMyReports() {
        return Result.ok(reportService.listMyReports());
    }

    /**
     * 管理员获取所有举报列表。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "管理员获取所有举报列表")
    @GetMapping("/admin/all")
    public Result<List<ReportCase>> listAllReports() {
        return Result.ok(reportService.listAllReports());
    }

    /**
     * 获取举报详情。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "获取举报详情")
    @GetMapping("/{id}")
    public Result<ReportCase> getReport(@PathVariable("id") Long id) {
        return Result.ok(reportService.getReportDetail(id));
    }

    /**
     * 管理员受理举报。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "管理员受理举报")
    @PostMapping("/admin/{id}/start-review")
    public Result<Void> startReview(@PathVariable("id") Long id) {
        reportService.startReview(id);
        return Result.ok(null);
    }

    /**
     * 管理员裁决举报。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "管理员裁决举报")
    @PostMapping("/admin/{id}/decide")
    public Result<Void> decide(@PathVariable("id") Long id, 
                              @RequestParam("decision") String decision, 
                              @RequestParam(value = "reason", required = false) String reason) {
        reportService.decide(id, decision, reason);
        return Result.ok(null);
    }

    /**
     * 执行处罚。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "执行处罚")
    @PostMapping("/admin/{reportId}/execute")
    public Result<Void> executePunishment(@PathVariable("reportId") Long reportId) {
        reportService.executePunishment(reportId);
        return Result.ok(null);
    }

    /**
     * 回滚裁决。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "回滚裁决")
    @PostMapping("/admin/{id}/rollback")
    public Result<Void> rollbackDecision(@PathVariable("id") Long id, 
                                       @RequestParam("reason") String reason) {
        reportService.rollbackDecision(id, reason);
        return Result.ok(null);
    }
}
