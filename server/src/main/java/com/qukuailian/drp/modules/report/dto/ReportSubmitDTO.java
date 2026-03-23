package com.qukuailian.drp.modules.report.dto;

import java.util.List;

/**
 * 举报提交 DTO（支持证据材料）
 * 注意：targetWorkId 支持从字符串或数字反序列化为 Long（Jackson 默认支持）
 */
/**
 * ReportSubmitDTO 数据传输对象。
 * 用于在接口层和服务层之间传递结构化业务数据。
 */
public class ReportSubmitDTO {
    private Long targetWorkId;
    private String infringingUrl;
    private String description;
    private List<ReportSubmitEvidenceDTO> evidences;

    public Long getTargetWorkId() {
        return targetWorkId;
    }

    public void setTargetWorkId(Long targetWorkId) {
        this.targetWorkId = targetWorkId;
    }

    public String getInfringingUrl() {
        return infringingUrl;
    }

    public void setInfringingUrl(String infringingUrl) {
        this.infringingUrl = infringingUrl;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<ReportSubmitEvidenceDTO> getEvidences() {
        return evidences;
    }

    public void setEvidences(List<ReportSubmitEvidenceDTO> evidences) {
        this.evidences = evidences;
    }
}

