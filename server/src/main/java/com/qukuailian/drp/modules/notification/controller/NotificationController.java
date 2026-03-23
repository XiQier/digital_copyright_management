package com.qukuailian.drp.modules.notification.controller;

import com.qukuailian.drp.common.result.Result;
import com.qukuailian.drp.modules.notification.entity.SiteMessage;
import com.qukuailian.drp.modules.notification.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 站内信通知模块控制器。
 * 负责接收 HTTP 请求、做参数校验与参数转换，并调用对应 Service 返回统一结果。
 */
@Tag(name = "站内信通知模块")
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    @Resource
    private NotificationService notificationService;

    /**
     * 查询我的通知列表。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "查询我的通知列表")
    @GetMapping
    public Result<List<SiteMessage>> listMyNotifications() {
        return Result.ok(notificationService.listMyNotifications());
    }

    /**
     * 标记全部通知为已读。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "标记全部通知为已读")
    @PutMapping("/read-all")
    public Result<Void> markAllRead() {
        notificationService.markAllRead();
        return Result.ok(null);
    }

    /**
     * 标记通知为已读。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "标记通知为已读")
    @PutMapping("/{id}/read")
    public Result<Void> markAsRead(@PathVariable("id") Long id) {
        notificationService.markAsRead(id);
        return Result.ok(null);
    }
}
