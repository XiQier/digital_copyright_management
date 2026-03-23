package com.qukuailian.drp.modules.notification.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qukuailian.drp.modules.notification.entity.SiteMessage;

import java.util.List;

/**
 * NotificationService 服务接口。
 * 定义该模块对外暴露的核心业务能力，便于控制器依赖抽象、实现类专注具体逻辑。
 */
public interface NotificationService extends IService<SiteMessage> {

    /**
     * 发送通知
     */
    void sendNotification(Long userId, String title, String content);

    /**
     * 查询我的通知列表
     */
    List<SiteMessage> listMyNotifications();

    /**
     * 标记通知为已读
     */
    void markAsRead(Long messageId);

    /**
     * 标记全部通知为已读
     */
    void markAllRead();
}
