package com.qukuailian.drp.modules.appeal.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qukuailian.drp.common.auth.UserContext;
import com.qukuailian.drp.common.exception.BusinessException;
import com.qukuailian.drp.common.exception.ErrorCode;
import com.qukuailian.drp.modules.appeal.entity.AppealCase;
import com.qukuailian.drp.modules.appeal.mapper.AppealCaseMapper;
import com.qukuailian.drp.modules.appeal.service.AppealService;
import com.qukuailian.drp.modules.evidence.service.EvidenceService;
import com.qukuailian.drp.modules.notification.service.NotificationService;
import com.qukuailian.drp.modules.punishment.service.PunishmentService;
import com.qukuailian.drp.modules.report.entity.ReportCase;
import com.qukuailian.drp.modules.report.mapper.ReportCaseMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
/**
 * 申诉服务实现。
 * 负责申诉提交、管理员裁决以及申诉相关通知与链上留痕。
 */
@Service
public class AppealServiceImpl extends ServiceImpl<AppealCaseMapper, AppealCase> implements AppealService {

    @Resource
    private ReportCaseMapper reportCaseMapper;

    @Resource
    private EvidenceService evidenceService;

    @Resource
    private NotificationService notificationService;

    @Resource
    private PunishmentService punishmentService;
    /**
     * 提交申诉单。
     * 这里会校验关联举报或处罚是否存在，并立即记录申诉事实，
     * 同时调用存证模块留下可追溯的链上证据。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppealCase submitAppeal(Long reportId, Long punishmentId, String reason) {
        if (reason == null || reason.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "申诉理由不能为空");
        }

        Long appellantId = UserContext.getUserId();

        // 验证举报是否存在
        if (reportId != null) {
            ReportCase report = reportCaseMapper.selectById(reportId);
            if (report == null) {
                throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "举报记录不存在");
            }
        }

        AppealCase appeal = new AppealCase();
        appeal.setAppealNo("APL" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        appeal.setReportId(reportId);
        appeal.setPunishmentId(punishmentId);
        appeal.setAppellantId(appellantId);
        appeal.setReason(reason);
        appeal.setStatus("PENDING");
        appeal.setCreatedAt(LocalDateTime.now());
        this.save(appeal);

        // 存证：申诉提交
        evidenceService.onChain("APPEAL", appeal.getId(), null);

        return appeal;
    }
    /**
     * 查询当前登录用户发起的申诉。
     * 用于个人中心查看申诉进度。
     */
    @Override
    public List<AppealCase> listMyAppeals() {
        return this.list(new LambdaQueryWrapper<AppealCase>()
                .eq(AppealCase::getAppellantId, UserContext.getUserId())
                .orderByDesc(AppealCase::getCreatedAt));
    }
    /**
     * 管理员查看全部申诉案件。
     * 便于统一处理治理纠纷。
     */
    @Override
    public List<AppealCase> listAllAppeals() {
        // 权限检查：只有管理员可以访问
        if (!"ADMIN".equals(UserContext.getRole())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        return this.list(new LambdaQueryWrapper<AppealCase>()
                .orderByDesc(AppealCase::getCreatedAt));
    }
    /**
     * 管理员对申诉作出结论。
     * 若申诉成立，通常还需要联动撤销原处罚或更新举报处理结果。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void decide(Long appealId, String decision, String decisionReason) {
        if (!"ADMIN".equals(UserContext.getRole())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "仅管理员可裁决申诉");
        }

        AppealCase appeal = this.getById(appealId);
        if (appeal == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR);
        }
        if (!"PENDING".equals(appeal.getStatus()) && !"UNDER_REVIEW".equals(appeal.getStatus())) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "当前状态不允许裁决");
        }
        if (!"APPROVED".equals(decision) && !"REJECTED".equals(decision)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "非法裁决结果: " + decision);
        }

        appeal.setDecisionReason(decisionReason);
        appeal.setDecidedAt(LocalDateTime.now());
        appeal.setAdminId(UserContext.getUserId());
        appeal.setStatus(decision); // APPROVED 或 REJECTED
        this.updateById(appeal);

        // 申诉成立：回滚处罚
        if ("APPROVED".equals(decision) && appeal.getPunishmentId() != null) {
            // 处罚回滚：调用统一的处罚撤销服务
            // PunishmentService 内部基于 punishment_action 记录更新其状态为已撤销，
            // 后续可在该服务中扩展具体的用户信用分/冻结状态/作品上下架等回滚逻辑。
            punishmentService.revoke(appeal.getPunishmentId());
            
            // 发送通知给申诉人
            notificationService.sendNotification(appeal.getAppellantId(), 
                "申诉处理结果", 
                "您的申诉（" + appeal.getAppealNo() + "）已处理，申诉成立，处罚已撤销");
        } else if ("REJECTED".equals(decision)) {
            // 发送通知给申诉人
            notificationService.sendNotification(appeal.getAppellantId(), 
                "申诉处理结果", 
                "您的申诉（" + appeal.getAppealNo() + "）已处理，申诉不成立");
        }

        // 存证：申诉裁决结果
        evidenceService.onChain("APPEAL", appeal.getId(), null);
    }
}
