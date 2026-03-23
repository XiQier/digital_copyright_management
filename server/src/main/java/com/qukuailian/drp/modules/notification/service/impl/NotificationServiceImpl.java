package com.qukuailian.drp.modules.notification.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qukuailian.drp.common.auth.UserContext;
import com.qukuailian.drp.common.exception.BusinessException;
import com.qukuailian.drp.common.exception.ErrorCode;
import com.qukuailian.drp.modules.notification.entity.SiteMessage;
import com.qukuailian.drp.modules.notification.mapper.SiteMessageMapper;
import com.qukuailian.drp.modules.notification.service.NotificationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 站内通知服务实现。
 * 负责发送消息、查询消息列表以及处理已读状态更新。
 */
@Service
public class NotificationServiceImpl extends ServiceImpl<SiteMessageMapper, SiteMessage> implements NotificationService {

    /**
     * 发送站内通知。
     * 其他模块在审核、处罚、申诉等节点会调用这里向用户推送结果。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendNotification(Long userId, String title, String content) {
        SiteMessage message = new SiteMessage();
        message.setUserId(userId);
        message.setTitle(title);
        message.setContent(content);
        message.setReadFlag(false);
        message.setCreatedAt(LocalDateTime.now());
        this.save(message);
    }

    /**
     * 查询当前用户的通知列表。
     * 用于消息中心页面展示个人站内信。
     */
    @Override
    public List<SiteMessage> listMyNotifications() {
        return this.list(new LambdaQueryWrapper<SiteMessage>()
                .eq(SiteMessage::getUserId, UserContext.getUserId())
                .orderByDesc(SiteMessage::getCreatedAt));
    }

    /**
     * 把单条通知标记为已读。
     * 避免用户重复关注已经处理过的消息。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAsRead(Long messageId) {
        Long userId = UserContext.getUserId();
        SiteMessage message = this.getById(messageId);
        if (message == null || !message.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR);
        }
        
        this.update(new LambdaUpdateWrapper<SiteMessage>()
                .eq(SiteMessage::getId, messageId)
                .set(SiteMessage::getReadFlag, true));
    }

    /**
     * 把当前用户全部通知标记为已读。
     * 适合消息中心的一键清理操作。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAllRead() {
        Long userId = UserContext.getUserId();
        this.update(new LambdaUpdateWrapper<SiteMessage>()
                .eq(SiteMessage::getUserId, userId)
                .set(SiteMessage::getReadFlag, true));
    }
}
