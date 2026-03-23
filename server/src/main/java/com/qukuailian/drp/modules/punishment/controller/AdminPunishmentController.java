package com.qukuailian.drp.modules.punishment.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qukuailian.drp.common.auth.UserContext;
import com.qukuailian.drp.common.exception.BusinessException;
import com.qukuailian.drp.common.exception.ErrorCode;
import com.qukuailian.drp.common.result.Result;
import com.qukuailian.drp.modules.punishment.entity.PunishmentAction;
import com.qukuailian.drp.modules.punishment.service.PunishmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;

/**
 * 处罚管理（管理员）控制器。
 * 负责接收 HTTP 请求、做参数校验与参数转换，并调用对应 Service 返回统一结果。
 */
@Tag(name = "处罚管理（管理员）")
@RestController
@RequestMapping("/api/admin/punishments")
public class AdminPunishmentController {

    @Resource
    private PunishmentService punishmentService;

    /**
     * 分页查询处罚记录。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "分页查询处罚记录")
    @GetMapping
    public Result<Page<PunishmentAction>> listPunishments(
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "page", defaultValue = "1") Long page,
            @RequestParam(value = "pageSize", defaultValue = "20") Long pageSize) {

        // 只有管理员可以访问
        if (!"ADMIN".equals(UserContext.getRole())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }

        return Result.ok(punishmentService.page(status, page, pageSize));
    }

    /**
     * 撤销处罚。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "撤销处罚")
    @PostMapping("/{id}/revoke")
    public Result<Void> revoke(@PathVariable("id") Long id) {
        // 只有管理员可以访问
        if (!"ADMIN".equals(UserContext.getRole())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }

        punishmentService.revoke(id);
        return Result.ok(null);
    }
}

