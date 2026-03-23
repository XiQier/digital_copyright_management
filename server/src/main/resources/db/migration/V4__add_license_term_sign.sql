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
