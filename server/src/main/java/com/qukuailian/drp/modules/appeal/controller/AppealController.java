package com.qukuailian.drp.modules.appeal.controller;

import com.qukuailian.drp.common.annotation.SignatureRequired;
import com.qukuailian.drp.common.result.Result;
import com.qukuailian.drp.modules.appeal.entity.AppealCase;
import com.qukuailian.drp.modules.appeal.service.AppealService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 申诉模块控制器。
 * 负责接收 HTTP 请求、做参数校验与参数转换，并调用对应 Service 返回统一结果。
 */
@Tag(name = "申诉模块")
@RestController
@RequestMapping("/api/appeals")
public class AppealController {

    @Resource
    private AppealService appealService;

    /**
     * 提交申诉（关键操作，需要签名）。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "提交申诉（关键操作，需要签名）")
    @SignatureRequired
    @PostMapping
    public Result<AppealCase> submitAppeal(
            @RequestParam(value = "reportId", required = false) Long reportId,
            @RequestParam(value = "punishmentId", required = false) Long punishmentId,
            @RequestParam("reason") String reason) {
        return Result.ok(appealService.submitAppeal(reportId, punishmentId, reason));
    }

    /**
     * 获取我的申诉列表。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "获取我的申诉列表")
    @GetMapping("/my")
    public Result<List<AppealCase>> listMyAppeals() {
        return Result.ok(appealService.listMyAppeals());
    }

    /**
     * 管理员获取所有申诉列表。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "管理员获取所有申诉列表")
    @GetMapping("/admin/all")
    public Result<List<AppealCase>> listAllAppeals() {
        return Result.ok(appealService.listAllAppeals());
    }

    /**
     * 获取申诉详情。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "获取申诉详情")
    @GetMapping("/{id}")
    public Result<AppealCase> getAppeal(@PathVariable("id") Long id) {
        return Result.ok(appealService.getById(id));
    }

    /**
     * 管理员申诉裁决。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "管理员申诉裁决")
    @PostMapping("/admin/{id}/decide")
    public Result<Void> decide(
            @PathVariable("id") Long id,
            @RequestParam("decision") String decision,
            @RequestParam(value = "reason", required = false) String reason) {
        appealService.decide(id, decision, reason);
        return Result.ok(null);
    }
}
