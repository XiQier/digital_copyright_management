package com.qukuailian.drp.modules.work.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qukuailian.drp.common.auth.UserContext;
import com.qukuailian.drp.common.exception.BusinessException;
import com.qukuailian.drp.common.exception.ErrorCode;
import com.qukuailian.drp.modules.config.service.SensitiveWordService;
import com.qukuailian.drp.modules.notification.service.NotificationService;
import com.qukuailian.drp.modules.work.entity.Work;
import com.qukuailian.drp.modules.work.entity.WorkAuditLog;
import com.qukuailian.drp.modules.work.mapper.WorkAuditLogMapper;
import com.qukuailian.drp.modules.work.mapper.WorkMapper;
import com.qukuailian.drp.modules.work.service.WorkService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
/**
 * 作品服务实现。
 * 负责作品送审、管理员审核、审核日志记录以及审核结果通知，
 * 是作品生命周期管理的核心服务。
 */
@Service
public class WorkServiceImpl extends ServiceImpl<WorkMapper, Work> implements WorkService {

    @Resource
    private WorkAuditLogMapper auditLogMapper;

    @Resource
    private NotificationService notificationService;

    @Resource
    private SensitiveWordService sensitiveWordService;
    /**
     * 创作者提交作品审核。
     * 这里会校验作品是否存在、是否属于当前用户以及当前状态是否允许送审，
     * 以防止越权提交或重复提交。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitAudit(Long workId) {
        if (workId == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "作品ID不能为空");
        }
        Work work = getById(workId);
        if (work == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "作品不存在，ID: " + workId);
        }
        Long currentUserId = UserContext.getUserId();
        if (currentUserId == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "请先登录");
        }
        if (!work.getCreatorId().equals(currentUserId)) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "无权操作此作品");
        }
        
        // 状态机校验：仅 DRAFT 和 REJECTED 状态允许提交审核
        if (!"DRAFT".equals(work.getStatus()) && !"REJECTED".equals(work.getStatus())) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "当前状态不允许提交审核");
        }

        // 提交审核前进行敏感词检测（标题 + 描述）
        String title = work.getTitle() == null ? "" : work.getTitle();
        String description = work.getDescription() == null ? "" : work.getDescription();
        String contentToCheck = title + "\n" + description;
        if (sensitiveWordService.containsSensitiveWord(contentToCheck)) {
            List<String> matchedWords = sensitiveWordService.getMatchedSensitiveWords(contentToCheck);
            String maskedWords = matchedWords.stream()
                    .map(this::maskWord)
                    .collect(Collectors.joining("、"));
            String message = "作品标题或描述包含敏感词，共命中 " + matchedWords.size() + " 个";
            if (!maskedWords.isEmpty()) {
                message += "（" + maskedWords + "）";
            }
            message += "，请修改后再提交审核";
            throw new BusinessException(ErrorCode.PARAMS_ERROR, message);
        }
        
        work.setStatus("PENDING_AUDIT");
        work.setUpdatedAt(LocalDateTime.now());
        updateById(work);

        WorkAuditLog log = new WorkAuditLog();
        log.setWorkId(workId);
        // 提交审核时，使用当前用户ID（提交者）作为auditor_id，满足外键约束
        // 虽然语义上提交者不是审核员，但这是为了满足数据库约束
        // 实际审核操作时，auditor_id会被设置为真正的管理员ID
        log.setAuditorId(currentUserId);
        log.setAction("SUBMIT");
        log.setReason("用户提交审核");
        log.setCreatedAt(LocalDateTime.now());
        auditLogMapper.insert(log);
    }
    /**
     * 管理员审核作品。
     * 根据传入动作更新作品状态、记录审核日志，
     * 并通过通知模块把审核结果推送给作品作者。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(Long workId, String action, String reason) {
        if (workId == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "作品ID不能为空");
        }
        
        // 权限校验：仅管理员可审核
        if (!"ADMIN".equals(UserContext.getRole())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "仅管理员可执行审核操作");
        }

        Work work = getById(workId);
        if (work == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "作品不存在，ID: " + workId);
        }

        // 状态校验：仅 PENDING_AUDIT 状态可审核
        if (!"PENDING_AUDIT".equals(work.getStatus())) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "作品非待审核状态");
        }
        
        if ("APPROVE".equals(action)) {
            work.setStatus("ONLINE");
        } else if ("REJECT".equals(action)) {
            work.setStatus("REJECTED");
            work.setAuditReason(reason);
        } else {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "非法审核动作: " + action);
        }
        
        work.setUpdatedAt(LocalDateTime.now());
        updateById(work);

        WorkAuditLog log = new WorkAuditLog();
        log.setWorkId(workId);
        log.setAuditorId(UserContext.getUserId());
        log.setAction(action);
        log.setReason(reason);
        log.setCreatedAt(LocalDateTime.now());
        auditLogMapper.insert(log);

        // 发送站内信通知创作者
        if (work.getCreatorId() != null) {
            if ("APPROVE".equals(action)) {
                notificationService.sendNotification(work.getCreatorId(),
                    "作品审核通过",
                    "您的作品《" + work.getTitle() + "》已通过审核，已上架销售。");
            } else if ("REJECT".equals(action)) {
                String reasonText = reason != null && !reason.isEmpty() ? reason : "未说明";
                notificationService.sendNotification(work.getCreatorId(),
                    "作品审核驳回",
                    "您的作品《" + work.getTitle() + "》未通过审核。驳回原因：" + reasonText);
            }
        }
    }

    private String maskWord(String word) {
        if (word == null || word.isEmpty()) {
            return "";
        }
        if (word.length() <= 1) {
            return "*";
        }
        if (word.length() == 2) {
            return word.charAt(0) + "*";
        }
        return word.charAt(0) + "***" + word.charAt(word.length() - 1);
    }
}
