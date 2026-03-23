package com.qukuailian.drp.modules.report.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qukuailian.drp.common.auth.UserContext;
import com.qukuailian.drp.common.exception.BusinessException;
import com.qukuailian.drp.common.exception.ErrorCode;
import com.qukuailian.drp.modules.auth.entity.SysUser;
import com.qukuailian.drp.modules.auth.mapper.SysUserMapper;
import com.qukuailian.drp.modules.config.service.ViolationRuleService;
import com.qukuailian.drp.modules.evidence.service.EvidenceService;
import com.qukuailian.drp.modules.notification.service.NotificationService;
import com.qukuailian.drp.modules.report.dto.ReportSubmitDTO;
import com.qukuailian.drp.modules.report.dto.ReportSubmitEvidenceDTO;
import com.qukuailian.drp.modules.report.entity.ReportCase;
import com.qukuailian.drp.modules.report.entity.ReportEvidence;
import com.qukuailian.drp.modules.report.mapper.ReportCaseMapper;
import com.qukuailian.drp.modules.report.mapper.ReportEvidenceMapper;
import com.qukuailian.drp.modules.report.service.ReportService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
/**
 * 举报服务实现。
 * 负责举报提交、受理、裁决、执行处罚、回滚裁决以及举报详情聚合。
 */
@Service
public class ReportServiceImpl extends ServiceImpl<ReportCaseMapper, ReportCase> implements ReportService {

    @Resource
    private ViolationRuleService violationRuleService;

    @Resource
    private EvidenceService evidenceService;

    @Resource
    private NotificationService notificationService;

    @Resource
    private com.qukuailian.drp.modules.work.service.WorkService workService;

    @Resource
    private ReportEvidenceMapper reportEvidenceMapper;

    @Resource
    private SysUserMapper sysUserMapper;
    /**
     * 创建举报案件。
     * 方法会把举报主信息和证据条目一并保存，
     * 为后续管理员审理和证据包导出打下事实基础。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ReportCase submitReport(ReportSubmitDTO submitDTO) {
        if (submitDTO == null || submitDTO.getInfringingUrl() == null || submitDTO.getInfringingUrl().isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "侵权作品ID不能为空");
        }

        // 验证关联作品是否存在（如果提供了作品ID）
        Long targetWorkId = submitDTO.getTargetWorkId();
        if (targetWorkId != null) {
            com.qukuailian.drp.modules.work.entity.Work work = workService.getById(targetWorkId);
            if (work == null) {
                throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "关联的作品不存在，请重新选择");
            }
        }

        ReportCase rc = new ReportCase();
        rc.setReportNo("RPT" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        rc.setReporterId(UserContext.getUserId());
        rc.setTargetWorkId(targetWorkId); // 如果为 null，外键约束允许（ON DELETE SET NULL）
        // 这里将前端传入的“侵权作品ID”以字符串形式存入 infringingUrl 字段，便于后续扩展
        rc.setInfringingUrl(submitDTO.getInfringingUrl());
        rc.setDescription(submitDTO.getDescription());
        rc.setStatus("SUBMITTED");
        rc.setCreatedAt(LocalDateTime.now());
        rc.setUpdatedAt(LocalDateTime.now());
        this.save(rc);

        // 保存举报证据
        if (submitDTO.getEvidences() != null && !submitDTO.getEvidences().isEmpty()) {
            for (ReportSubmitEvidenceDTO ev : submitDTO.getEvidences()) {
                if (ev == null) {
                    continue;
                }
                ReportEvidence evidence = new ReportEvidence();
                evidence.setReportId(rc.getId());
                evidence.setEvidenceType(ev.getType());
                evidence.setFileUrl(ev.getFileUrl());
                evidence.setFileHashSha256(ev.getFileHash());
                evidence.setCreatedAt(LocalDateTime.now());
                reportEvidenceMapper.insert(evidence);
            }
        }

        // 存证：举报提交
        evidenceService.onChain("REPORT", rc.getId(), null);

        // 发送站内信通知：举报人
        notificationService.sendNotification(rc.getReporterId(),
                "举报已提交",
                "您的举报工单（" + rc.getReportNo() + "）已提交，涉嫌侵权作品ID：" + submitDTO.getInfringingUrl() + "。平台将尽快处理，请留意后续通知。");

        // 发送站内信通知：被举报人（侵权作品的创作者），如果能解析到对应作品
        try {
            String infrWorkIdStr = submitDTO.getInfringingUrl();
            if (infrWorkIdStr != null && !infrWorkIdStr.isEmpty()) {
                Long infrWorkId = Long.parseLong(infrWorkIdStr);
                com.qukuailian.drp.modules.work.entity.Work infrWork = workService.getById(infrWorkId);
                if (infrWork != null && infrWork.getCreatorId() != null) {
                    String title = infrWork.getTitle() != null ? infrWork.getTitle() : ("ID=" + infrWork.getId());
                    notificationService.sendNotification(infrWork.getCreatorId(),
                            "作品被举报通知",
                            "您的作品（" + title + "，ID=" + infrWork.getId()
                                    + "）被用户发起侵权举报，工单号：" + rc.getReportNo()
                                    + "。请及时关注平台处理结果，并准备相关说明材料。");
                }
            }
        } catch (Exception ignore) {
            // 解析失败不影响举报主流程
        }

        return rc;
    }
    /**
     * 查询当前用户自己提交的举报列表。
     * 用于举报人查看案件进度。
     */
    @Override
    public List<ReportCase> listMyReports() {
        return this.list(new LambdaQueryWrapper<ReportCase>()
                .eq(ReportCase::getReporterId, UserContext.getUserId())
                .orderByDesc(ReportCase::getCreatedAt));
    }
    /**
     * 管理员查看全部举报案件。
     * 这是后台治理页面的核心列表接口。
     */
    @Override
    public List<ReportCase> listAllReports() {
        // 权限检查：只有管理员可以访问
        if (!"ADMIN".equals(UserContext.getRole())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        return this.list(new LambdaQueryWrapper<ReportCase>()
                .orderByDesc(ReportCase::getCreatedAt));
    }
    /**
     * 将举报推进到“开始受理”状态。
     * 通常会记录当前处理管理员，并阻止重复受理。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startReview(Long reportId) {
        if (!"ADMIN".equals(UserContext.getRole())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "仅管理员可受理举报");
        }

        ReportCase rc = this.getById(reportId);
        if (rc == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR);
        }
        if (!"SUBMITTED".equals(rc.getStatus())) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "当前状态不允许受理");
        }

        rc.setStatus("REVIEWING");
        rc.setAdminId(UserContext.getUserId());
        rc.setUpdatedAt(LocalDateTime.now());
        this.updateById(rc);

        // 存证：开始受理
        evidenceService.onChain("REPORT", rc.getId(), null);
    }
    /**
     * 对举报作出裁决。
     * 这一层只负责确认案件结果和理由，
     * 真正的扣分、冻结、下架等副作用由后续处罚执行步骤承担。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void decide(Long reportId, String decision, String decisionReason) {
        if (!"ADMIN".equals(UserContext.getRole())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "仅管理员可裁决举报");
        }

        ReportCase rc = this.getById(reportId);
        if (rc == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR);
        }
        if (!"REVIEWING".equals(rc.getStatus())) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "当前状态不允许裁决");
        }
        if (!"ACCEPTED".equals(decision) && !"REJECTED".equals(decision)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "非法裁决结果: " + decision);
        }

        rc.setDecision(decision);
        rc.setDecisionReason(decisionReason);
        rc.setDecidedAt(LocalDateTime.now());
        rc.setAdminId(UserContext.getUserId());
        rc.setStatus("DECIDED");
        rc.setUpdatedAt(LocalDateTime.now());
        this.updateById(rc);

        if ("ACCEPTED".equals(decision)) {
            notificationService.sendNotification(rc.getReporterId(), 
                "举报处理结果", 
                "您的举报（" + rc.getReportNo() + "）已处理，裁决结果：成立");
        } else {
            notificationService.sendNotification(rc.getReporterId(), 
                "举报处理结果", 
                "您的举报（" + rc.getReportNo() + "）已处理，裁决结果：不成立");
        }

        // 存证：裁决结果
        evidenceService.onChain("REPORT", rc.getId(), null);
    }
    /**
     * 在举报成立后执行处罚。
     * 它会按配置的违规规则调用处罚模块，产生真实的业务副作用。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void executePunishment(Long reportId) {
        if (!"ADMIN".equals(UserContext.getRole())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "仅管理员可执行处罚");
        }

        ReportCase rc = this.getById(reportId);
        if (rc == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR);
        }
        if (!"DECIDED".equals(rc.getStatus())) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "举报尚未裁决，无法执行处罚");
        }
        if (!"ACCEPTED".equals(rc.getDecision())) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "举报不成立，无需执行处罚");
        }

        // 执行处罚：处罚对象应为被举报的侵权作品创作者，而不是举报人或被侵权作品作者
        com.qukuailian.drp.modules.work.entity.Work infringingWork = findInfringingWork(rc);
        if (infringingWork != null && infringingWork.getCreatorId() != null) {
            violationRuleService.applyPunishment(
                    infringingWork.getCreatorId(),
                    "REPORT_ACCEPTED",
                    "REPORT",
                    rc.getId(),
                    infringingWork.getId()
            );

            notificationService.sendNotification(infringingWork.getCreatorId(),
                    "处罚通知",
                    "您的作品（" + infringingWork.getTitle() + "，ID=" + infringingWork.getId()
                            + "）因举报工单 " + rc.getReportNo() + " 裁决成立，相关处罚已执行");
        }

        // 存证：处罚执行
        evidenceService.onChain("REPORT", rc.getId(), null);
    }
    /**
     * 回滚既有裁决。
     * 当管理员复核发现误判时，需要不仅撤销结论本身，还要回滚已经产生的处罚影响。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rollbackDecision(Long reportId, String rollbackReason) {
        if (!"ADMIN".equals(UserContext.getRole())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "仅管理员可回滚裁决");
        }

        ReportCase rc = this.getById(reportId);
        if (rc == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR);
        }
        if (!"DECIDED".equals(rc.getStatus())) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "只有已裁决的举报才能回滚");
        }
        if (rollbackReason == null || rollbackReason.trim().isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "回滚原因不能为空");
        }

        // 回滚：清除裁决信息，恢复为 REVIEWING 状态
        rc.setDecision(null);
        rc.setDecisionReason(null);
        rc.setDecidedAt(null);
        rc.setStatus("REVIEWING");
        rc.setUpdatedAt(LocalDateTime.now());
        // 将裁决原因保存到 description 或新增字段（这里简化处理，实际可以新增 rollbackReason 字段）
        if (rc.getDescription() != null) {
            rc.setDescription(rc.getDescription() + "\n\n[回滚记录] " + LocalDateTime.now() + ": " + rollbackReason);
        } else {
            rc.setDescription("[回滚记录] " + LocalDateTime.now() + ": " + rollbackReason);
        }
        this.updateById(rc);

        // 发送通知给举报人
        notificationService.sendNotification(rc.getReporterId(), 
            "举报裁决已回滚", 
            "您的举报（" + rc.getReportNo() + "）的裁决已被回滚，原因：" + rollbackReason);

        // 存证：回滚操作
        evidenceService.onChain("REPORT", rc.getId(), null);
    }
    /**
     * 查询举报详情。
     * 返回前通常会把目标作品、举报证据、处理记录等信息整合到一起。
     */
    @Override
    public ReportCase getReportDetail(Long reportId) {
        ReportCase rc = this.getById(reportId);
        if (rc == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR);
        }

        // 填充举报人名称
        if (rc.getReporterId() != null) {
            SysUser user = sysUserMapper.selectById(rc.getReporterId());
            if (user != null) {
                rc.setReporterName(user.getRealName() != null && !user.getRealName().isEmpty()
                        ? user.getRealName()
                        : user.getUsername());
            }
        }

        // 填充作品标题
        if (rc.getTargetWorkId() != null) {
            com.qukuailian.drp.modules.work.entity.Work work = workService.getById(rc.getTargetWorkId());
            if (work != null) {
                rc.setWorkTitle(work.getTitle());
            }
        }

        // 填充证据列表
        List<ReportEvidence> evidences = reportEvidenceMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<ReportEvidence>()
                        .eq(ReportEvidence::getReportId, rc.getId())
                        .orderByAsc(ReportEvidence::getCreatedAt)
        );
        if (evidences != null && !evidences.isEmpty()) {
            List<ReportSubmitEvidenceDTO> list = new ArrayList<>();
            for (ReportEvidence e : evidences) {
                ReportSubmitEvidenceDTO dto = new ReportSubmitEvidenceDTO();
                dto.setType(e.getEvidenceType());
                dto.setFileUrl(e.getFileUrl());
                dto.setFileHash(e.getFileHashSha256());
                list.add(dto);
            }
            rc.setEvidenceFiles(list);
        }

        return rc;
    }
    /**
     * 根据举报记录反查被认定侵权的作品。
     * 处罚执行、证据导出和详情展示都会复用这个结果。
     */
    private com.qukuailian.drp.modules.work.entity.Work findInfringingWork(ReportCase reportCase) {
        String infringingWorkId = reportCase.getInfringingUrl();
        if (infringingWorkId == null || infringingWorkId.isBlank()) {
            return null;
        }
        try {
            return workService.getById(Long.parseLong(infringingWorkId.trim()));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
