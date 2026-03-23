package com.qukuailian.drp.modules.punishment.controller;

import com.qukuailian.drp.common.result.Result;
import com.qukuailian.drp.modules.punishment.entity.PunishmentAction;
import com.qukuailian.drp.modules.punishment.service.PunishmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 处罚管理（用户端）控制器。
 * 负责接收 HTTP 请求、做参数校验与参数转换，并调用对应 Service 返回统一结果。
 */
@Tag(name = "处罚管理（用户端）")
@RestController
@RequestMapping("/api/punishments")
public class PunishmentController {

    @Resource
    private PunishmentService punishmentService;

    /**
     * 获取我的处罚列表。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "获取我的处罚列表")
    @GetMapping("/my")
    public Result<List<PunishmentAction>> getMyPunishments() {
        List<PunishmentAction> punishments = punishmentService.getMyPunishments();
        return Result.ok(punishments);
    }
}
