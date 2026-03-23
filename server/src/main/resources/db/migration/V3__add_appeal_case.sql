-- 申诉工单表
CREATE TABLE appeal_case (
    id BIGINT PRIMARY KEY COMMENT 'ID',
    appeal_no VARCHAR(64) NOT NULL UNIQUE COMMENT '申诉工单号',
    report_id BIGINT NOT NULL COMMENT '关联举报ID',
    punishment_id BIGINT DEFAULT NULL COMMENT '关联处罚动作ID',
    appellant_id BIGINT NOT NULL COMMENT '申诉人ID',
    reason TEXT NOT NULL COMMENT '申诉理由',
    status VARCHAR(16) NOT NULL DEFAULT 'SUBMITTED' COMMENT '状态: SUBMITTED/REVIEWING/DECIDED',
    decision VARCHAR(16) DEFAULT NULL COMMENT '裁决: APPROVED/REJECTED',
    decision_reason TEXT DEFAULT NULL COMMENT '裁决原因',
    admin_id BIGINT DEFAULT NULL COMMENT '处理人',
    decided_at DATETIME(3) DEFAULT NULL COMMENT '裁决时间',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    INDEX idx_appeal_report (report_id),
    INDEX idx_appeal_appellant (appellant_id),
    INDEX idx_appeal_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='申诉工单表';

-- 申诉证据材料表
CREATE TABLE appeal_evidence (
    id BIGINT PRIMARY KEY COMMENT 'ID',
    appeal_id BIGINT NOT NULL COMMENT '申诉ID',
    evidence_type VARCHAR(16) NOT NULL COMMENT '类型: SCREENSHOT/FILE',
    file_url VARCHAR(500) NOT NULL COMMENT '地址',
    file_hash_sha256 CHAR(64) NOT NULL COMMENT '哈希',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    INDEX idx_appeal_evidence_appeal (appeal_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='申诉证据材料表';
