package com.qukuailian.drp.modules.work.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qukuailian.drp.common.auth.UserContext;
import com.qukuailian.drp.common.exception.BusinessException;
import com.qukuailian.drp.common.exception.ErrorCode;
import com.qukuailian.drp.common.result.Result;
import com.qukuailian.drp.modules.work.entity.Work;
import com.qukuailian.drp.modules.work.service.WorkService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;

/**
 * 管理员作品管理控制器。
 * 负责接收 HTTP 请求、做参数校验与参数转换，并调用对应 Service 返回统一结果。
 */
@Tag(name = "管理员作品管理")
@RestController
@RequestMapping("/api/admin/works")
public class AdminWorkController {

    @Resource
    private WorkService workService;

    /**
     * 获取作品列表（管理员）。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "获取作品列表（管理员）")
    @GetMapping
    public Result<Page<Work>> listWorks(
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "workType", required = false) String workType,
            @RequestParam(value = "page", defaultValue = "1") Long page,
            @RequestParam(value = "pageSize", defaultValue = "20") Long pageSize) {
        
        // 权限检查：只有管理员可以访问
        if (!"ADMIN".equals(UserContext.getRole())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }

        LambdaQueryWrapper<Work> query = new LambdaQueryWrapper<Work>()
                .eq(status != null, Work::getStatus, status)
                .eq(workType != null, Work::getWorkType, workType)
                .orderByDesc(Work::getCreatedAt);

        Page<Work> workPage = new Page<>(page, pageSize);
        return Result.ok(workService.page(workPage, query));
    }

    /**
     * 管理员审核作品。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "管理员审核作品")
    @PostMapping("/{id}/audit")
    public Result<Void> audit(
            @PathVariable("id") Long id,
            @RequestParam("action") String action,
            @RequestParam(value = "reason", required = false) String reason) {
        workService.audit(id, action, reason);
        return Result.ok(null);
    }
}
