-- ============================================
-- 数字版权平台完整数据库结构
-- 生成时间：2026-02-21
-- 说明：此文件包含所有数据库表结构的完整定义
-- ============================================
-- ============================================
-- 1. 用户与证书表
-- ============================================
CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY COMMENT '用户ID',
    username VARCHAR(64) NOT NULL UNIQUE COMMENT '登录名',
    password_hash VARCHAR(255) NOT NULL COMMENT '密码哈希',
    role VARCHAR(16) NOT NULL COMMENT '角色: ADMIN/CREATOR/BUYER',
    status VARCHAR(16) NOT NULL DEFAULT 'PENDING' COMMENT '状态: PENDING/ACTIVE/DISABLED/REJECTED',
    real_name VARCHAR(64) DEFAULT NULL COMMENT '实名姓名',
    id_no_hash CHAR(64) DEFAULT NULL COMMENT '证件号哈希',
    credit_score INT NOT NULL DEFAULT 100 COMMENT '信用分',
    frozen_until DATETIME(3) DEFAULT NULL COMMENT '冻结到期时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
    INDEX idx_user_role_status (role, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE sys_user_cert (
    id BIGINT PRIMARY KEY COMMENT '证书记录ID',
    user_id BIGINT NOT NULL COMMENT '所属用户',
    serial_no VARCHAR(64) NOT NULL COMMENT '证书序列号',
    cert_pem MEDIUMTEXT NOT NULL COMMENT 'X.509 PEM',
    fingerprint_sha256 CHAR(64) NOT NULL UNIQUE COMMENT '证书指纹',
    status VARCHAR(16) NOT NULL COMMENT '状态: ISSUED/REVOKED/EXPIRED',
    issued_at DATETIME(3) NOT NULL COMMENT '签发时间',
    expires_at DATETIME(3) NOT NULL COMMENT '过期时间',
    revoked_at DATETIME(3) DEFAULT NULL COMMENT '吊销时间',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    INDEX idx_cert_user_status (user_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户证书表';

-- ============================================
-- 2. 作品与审核表
-- ============================================
CREATE TABLE work (
    id BIGINT PRIMARY KEY COMMENT '作品ID',
    creator_id BIGINT NOT NULL COMMENT '创作者ID',
    title VARCHAR(200) NOT NULL COMMENT '标题',
    work_type VARCHAR(16) NOT NULL COMMENT '类型: IMAGE/TEXT/AUDIO',
    description TEXT DEFAULT NULL COMMENT '描述',
    file_url VARCHAR(500) NOT NULL COMMENT '文件地址',
    file_hash_sha256 CHAR(64) NOT NULL COMMENT '文件哈希',
    price_amount DECIMAL(10,2) NOT NULL COMMENT '单价',
    currency VARCHAR(8) NOT NULL DEFAULT 'CNY' COMMENT '币种',
    status VARCHAR(24) NOT NULL DEFAULT 'DRAFT' COMMENT '状态: DRAFT/PENDING_AUDIT/ONLINE/OFFLINE/REJECTED',
    audit_reason TEXT DEFAULT NULL COMMENT '审核原因',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
    INDEX idx_work_creator_status (creator_id, status),
    INDEX idx_work_type_status (work_type, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作品表';

CREATE TABLE work_audit_log (
    id BIGINT PRIMARY KEY COMMENT '日志ID',
    work_id BIGINT NOT NULL COMMENT '作品ID',
    auditor_id BIGINT NOT NULL COMMENT '管理员ID',
    action VARCHAR(24) NOT NULL COMMENT '动作: SUBMIT/APPROVE/REJECT/TAKEDOWN',
    reason TEXT DEFAULT NULL COMMENT '原因',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作品审核日志表';

-- ============================================
-- 3. 敏感词与违规规则配置
-- ============================================
CREATE TABLE sensitive_word (
    id BIGINT PRIMARY KEY COMMENT 'ID',
    word VARCHAR(64) NOT NULL COMMENT '词条',
    category VARCHAR(32) NOT NULL COMMENT '分类',
    level VARCHAR(16) NOT NULL COMMENT '级别: INFO/WARN/BLOCK',
    enabled TINYINT NOT NULL DEFAULT 1 COMMENT '是否启用',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    INDEX idx_sensitive_enabled_category (enabled, category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='敏感词库';

CREATE TABLE violation_rule (
    id BIGINT PRIMARY KEY COMMENT 'ID',
    rule_code VARCHAR(64) NOT NULL UNIQUE COMMENT '规则编码',
    name VARCHAR(128) NOT NULL COMMENT '规则名',
    description TEXT DEFAULT NULL COMMENT '说明',
    enabled TINYINT NOT NULL DEFAULT 1 COMMENT '是否启用',
    punishment_json JSON NOT NULL COMMENT '处罚配置',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='违规处罚规则';

-- ============================================
-- 4. 存证与链上记录
-- ============================================
CREATE TABLE evidence_record (
    id BIGINT PRIMARY KEY COMMENT '存证记录ID',
    biz_type VARCHAR(32) NOT NULL COMMENT '业务类型: WORK/CONTRACT/EVIDENCE_PACKAGE/REPORT/APPEAL',
    biz_id BIGINT NOT NULL COMMENT '业务ID',
    file_hash_sha256 CHAR(64) DEFAULT NULL COMMENT '文件哈希',
    evidence_hash_sha256 CHAR(64) NOT NULL COMMENT '存证哈希',
    signer_user_id BIGINT NOT NULL COMMENT '发起人',
    signer_cert_fingerprint CHAR(64) NOT NULL COMMENT '证书指纹',
    ts DATETIME(3) NOT NULL COMMENT '业务时间戳',
    chain_id VARCHAR(32) NOT NULL COMMENT '链ID',
    tx_hash VARCHAR(66) DEFAULT NULL COMMENT '交易哈希',
    block_number BIGINT DEFAULT NULL COMMENT '区块号',
    explorer_url VARCHAR(500) DEFAULT NULL COMMENT '浏览器链接',
    status VARCHAR(16) NOT NULL DEFAULT 'PENDING' COMMENT '状态: PENDING/SUCCESS/FAILED',
    fail_reason TEXT DEFAULT NULL COMMENT '失败原因',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),
    UNIQUE KEY uniq_biz (biz_type, biz_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='存证记录表';

-- ============================================
-- 5. 交易、订单、授权、合同
-- ============================================
CREATE TABLE cart_item (
    id BIGINT PRIMARY KEY COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '买家ID',
    work_id BIGINT NOT NULL COMMENT '作品ID',
    quantity INT NOT NULL DEFAULT 1 COMMENT '数量',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    UNIQUE KEY uniq_user_work (user_id, work_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车表';

CREATE TABLE trade_order (
    id BIGINT PRIMARY KEY COMMENT '订单ID',
    order_no VARCHAR(64) NOT NULL UNIQUE COMMENT '订单号',
    buyer_id BIGINT NOT NULL COMMENT '购买者ID',
    total_amount DECIMAL(10,2) NOT NULL COMMENT '总金额',
    status VARCHAR(16) NOT NULL DEFAULT 'CREATED' COMMENT '状态: CREATED/PAID/CANCELLED',
    payment_provider VARCHAR(16) NOT NULL DEFAULT 'MOCK' COMMENT '支付商',
    payment_no VARCHAR(64) DEFAULT NULL COMMENT '支付流水号',
    paid_at DATETIME(3) DEFAULT NULL COMMENT '支付时间',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

CREATE TABLE trade_order_item (
    id BIGINT PRIMARY KEY COMMENT '项ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    work_id BIGINT NOT NULL COMMENT '作品ID',
    price DECIMAL(10,2) NOT NULL COMMENT '成交价',
    license_scope VARCHAR(16) NOT NULL DEFAULT 'SELF' COMMENT '授权范围',
    license_expire_at DATETIME(3) DEFAULT NULL COMMENT '过期时间',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单项表';

CREATE TABLE license_token (
    id BIGINT PRIMARY KEY COMMENT 'ID',
    order_id BIGINT NOT NULL UNIQUE COMMENT '订单ID',
    token_jwt MEDIUMTEXT NOT NULL COMMENT '令牌JWT',
    token_hash_sha256 CHAR(64) NOT NULL COMMENT '令牌哈希',
    issued_at DATETIME(3) NOT NULL COMMENT '签发时间',
    expires_at DATETIME(3) DEFAULT NULL COMMENT '过期时间',
    status VARCHAR(16) NOT NULL DEFAULT 'ACTIVE' COMMENT '状态: ACTIVE/REVOKED'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='授权令牌表';

-- 授权条款签署记录表
CREATE TABLE license_term_sign (
    id BIGINT PRIMARY KEY COMMENT 'ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    user_id BIGINT NOT NULL COMMENT '签署人ID（买家）',
    terms_version VARCHAR(32) NOT NULL DEFAULT 'v1.0' COMMENT '条款版本',
    license_scope VARCHAR(16) NOT NULL DEFAULT 'SELF' COMMENT '授权范围',
    cert_fingerprint CHAR(64) NOT NULL COMMENT '证书指纹',
    sign_payload_hash CHAR(64) NOT NULL COMMENT '摘要哈希',
    signature_base64 TEXT NOT NULL COMMENT '签名值',
    signed_at DATETIME(3) NOT NULL COMMENT '签署时间',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    UNIQUE KEY uniq_order_user (order_id, user_id),
    INDEX idx_order_id (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='授权条款签署记录表';

CREATE TABLE contract (
    id BIGINT PRIMARY KEY COMMENT 'ID',
    order_id BIGINT NOT NULL UNIQUE COMMENT '订单ID',
    contract_no VARCHAR(64) NOT NULL UNIQUE COMMENT '合同编号',
    pdf_url VARCHAR(500) NOT NULL COMMENT '合同PDF地址',
    file_hash_sha256 CHAR(64) NOT NULL COMMENT '合同哈希',
    status VARCHAR(16) NOT NULL DEFAULT 'DRAFT' COMMENT '状态: DRAFT/SIGNED/VOID',
    buyer_signed TINYINT NOT NULL DEFAULT 0 COMMENT '买家是否已签署',
    creator_signed TINYINT NOT NULL DEFAULT 0 COMMENT '创作者是否已签署',
    buyer_signed_at DATETIME(3) DEFAULT NULL COMMENT '买家签署时间',
    creator_signed_at DATETIME(3) DEFAULT NULL COMMENT '创作者签署时间',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='合同表';

CREATE TABLE contract_signature (
    id BIGINT PRIMARY KEY COMMENT 'ID',
    contract_id BIGINT NOT NULL COMMENT '合同ID',
    user_id BIGINT NOT NULL COMMENT '签署人ID',
    cert_fingerprint CHAR(64) NOT NULL COMMENT '证书指纹',
    sign_payload_hash CHAR(64) NOT NULL COMMENT '摘要哈希',
    signature_base64 TEXT NOT NULL COMMENT '签名值',
    signed_at DATETIME(3) NOT NULL COMMENT '签署时间',
    UNIQUE KEY uniq_contract_user (contract_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='合同签名记录表';

-- ============================================
-- 6. 举报、处罚、申诉
-- ============================================
CREATE TABLE report_case (
    id BIGINT PRIMARY KEY COMMENT 'ID',
    report_no VARCHAR(64) NOT NULL UNIQUE COMMENT '工单号',
    reporter_id BIGINT NOT NULL COMMENT '举报人ID',
    target_work_id BIGINT DEFAULT NULL COMMENT '目标作品ID',
    infringing_url VARCHAR(1000) NOT NULL COMMENT '侵权链接',
    description TEXT DEFAULT NULL COMMENT '描述',
    status VARCHAR(16) NOT NULL DEFAULT 'SUBMITTED' COMMENT '状态: SUBMITTED/REVIEWING/DECIDED/EXECUTED',
    decision VARCHAR(16) DEFAULT NULL COMMENT '裁决: ACCEPTED/REJECTED',
    decision_reason TEXT DEFAULT NULL COMMENT '原因',
    admin_id BIGINT DEFAULT NULL COMMENT '处理人',
    decided_at DATETIME(3) DEFAULT NULL COMMENT '裁决时间',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='举报工单表';

CREATE TABLE report_evidence (
    id BIGINT PRIMARY KEY COMMENT 'ID',
    report_id BIGINT NOT NULL COMMENT '举报ID',
    evidence_type VARCHAR(16) NOT NULL COMMENT '类型: SCREENSHOT/FILE',
    file_url VARCHAR(500) NOT NULL COMMENT '地址',
    file_hash_sha256 CHAR(64) NOT NULL COMMENT '哈希',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='举报证据材料表';

CREATE TABLE punishment_action (
    id BIGINT PRIMARY KEY COMMENT 'ID',
    biz_type VARCHAR(16) NOT NULL COMMENT '业务类型: REPORT/WORK',
    biz_id BIGINT NOT NULL COMMENT '业务ID',
    target_user_id BIGINT NOT NULL COMMENT '被处罚人ID',
    action_type VARCHAR(24) NOT NULL COMMENT '动作: TAKEDOWN/DEDUCT_SCORE/FREEZE',
    action_detail_json JSON NOT NULL COMMENT '细节',
    status VARCHAR(16) NOT NULL DEFAULT 'PENDING' COMMENT '状态: PENDING/DONE/REVOKED',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='处罚动作记录表';

CREATE TABLE appeal_case (
    id BIGINT PRIMARY KEY COMMENT 'ID',
    appeal_no VARCHAR(64) NOT NULL UNIQUE COMMENT '申诉号',
    report_id BIGINT DEFAULT NULL COMMENT '关联举报ID',
    punishment_id BIGINT DEFAULT NULL COMMENT '关联处罚ID',
    appellant_id BIGINT NOT NULL COMMENT '申诉人ID',
    reason TEXT NOT NULL COMMENT '申诉理由',
    status VARCHAR(16) NOT NULL DEFAULT 'PENDING' COMMENT '状态: PENDING/UNDER_REVIEW/APPROVED/REJECTED',
    admin_id BIGINT DEFAULT NULL COMMENT '复核人ID',
    decision_reason TEXT DEFAULT NULL COMMENT '复核原因',
    decided_at DATETIME(3) DEFAULT NULL COMMENT '复核时间',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    INDEX idx_appeal_report (report_id),
    INDEX idx_appeal_appellant (appellant_id),
    INDEX idx_appeal_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='申诉工单表';

-- ============================================
-- 7. 站内信与证据包
-- ============================================
CREATE TABLE site_message (
    id BIGINT PRIMARY KEY COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '接收人',
    title VARCHAR(200) NOT NULL COMMENT '标题',
    content TEXT NOT NULL COMMENT '内容',
    read_flag TINYINT NOT NULL DEFAULT 0 COMMENT '0未读1已读',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='站内信表';

CREATE TABLE evidence_package (
    id BIGINT PRIMARY KEY COMMENT 'ID',
    package_no VARCHAR(64) NOT NULL UNIQUE COMMENT '编号',
    request_user_id BIGINT NOT NULL COMMENT '请求人ID',
    related_type VARCHAR(16) NOT NULL COMMENT '业务类型: WORK/ORDER/REPORT',
    related_id BIGINT NOT NULL COMMENT '业务ID',
    pdf_url VARCHAR(500) DEFAULT NULL COMMENT 'PDF地址',
    pdf_hash_sha256 CHAR(64) DEFAULT NULL COMMENT 'PDF哈希',
    ca_sign_status VARCHAR(16) NOT NULL DEFAULT 'PENDING' COMMENT '状态: PENDING/DONE/FAILED',
    tsa_status VARCHAR(16) NOT NULL DEFAULT 'PENDING' COMMENT '状态: PENDING/DONE/FAILED',
    tsa_token_base64 LONGTEXT DEFAULT NULL COMMENT 'TSA令牌',
    tsa_time DATETIME(3) DEFAULT NULL COMMENT 'TSA时间',
    status VARCHAR(16) NOT NULL DEFAULT 'GENERATING' COMMENT '状态: GENERATING/READY/FAILED',
    fail_reason TEXT DEFAULT NULL COMMENT '失败原因',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='证据包表';

CREATE TABLE evidence_package_item (
    id BIGINT PRIMARY KEY COMMENT 'ID',
    package_id BIGINT NOT NULL COMMENT '包ID',
    item_type VARCHAR(32) NOT NULL COMMENT '类型: WORK_EVIDENCE/CONTRACT/REPORT/DECISION/APPEAL',
    ref_id BIGINT DEFAULT NULL COMMENT '业务引用ID',
    file_hash_sha256 CHAR(64) DEFAULT NULL COMMENT '哈希',
    tx_hash VARCHAR(66) DEFAULT NULL COMMENT '链上哈希',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='证据包项表';

-- ============================================
-- 8. 初始化数据
-- ============================================
-- 插入默认管理员用户
-- 用户名: admin
-- 密码: 12345678
-- BCrypt哈希: $2b$10$acq1AOW5EmZMFARynT.L0u8qPpqZBc7WcU8uXB26nWb4fZa5iq93S
INSERT INTO sys_user (id, username, password_hash, role, status, real_name, credit_score, created_at, updated_at)
VALUES (1, 'admin', '$2b$10$acq1AOW5EmZMFARynT.L0u8qPpqZBc7WcU8uXB26nWb4fZa5iq93S', 'ADMIN', 'ACTIVE', '系统管理员', 100, CURRENT_TIMESTAMP(3), CURRENT_TIMESTAMP(3))
ON DUPLICATE KEY UPDATE 
    username = VALUES(username),
    password_hash = VALUES(password_hash),
    role = VALUES(role),
    status = VALUES(status);

-- ============================================
-- 数据库结构创建完成
-- ============================================
