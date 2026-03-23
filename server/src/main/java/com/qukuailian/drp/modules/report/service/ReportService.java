package com.qukuailian.drp.modules.report.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qukuailian.drp.modules.report.dto.ReportSubmitDTO;
import com.qukuailian.drp.modules.report.entity.ReportCase;

import java.util.List;

/**
 * ReportService 服务接口。
 * 定义该模块对外暴露的核心业务能力，便于控制器依赖抽象、实现类专注具体逻辑。
 */
public interface ReportService extends IService<ReportCase> {

    /**
     * 提交举报（支持附带证据材料）
     */
    ReportCase submitReport(ReportSubmitDTO submitDTO);

    List<ReportCase> listMyReports();

    /**
     * 管理员获取所有举报列表
     */
    List<ReportCase> listAllReports();

    /**
     * 管理员受理/处理（流转到 REVIEWING）
     */
    void startReview(Long reportId);

    /**
     * 管理员裁决：ACCEPTED/REJECTED
     */
    void decide(Long reportId, String decision, String decisionReason);

    /**
     * 执行处罚：根据裁决结果执行处罚规则
     */
    void executePunishment(Long reportId);

    /**
     * 回滚裁决：撤销已裁决的举报，恢复为待裁决状态
     */
    void rollbackDecision(Long reportId, String rollbackReason);

    /**
     * 获取带有展示信息的举报详情（包含举报人名称、作品标题、证据列表等）
     */
    ReportCase getReportDetail(Long reportId);
}
