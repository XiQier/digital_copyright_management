-- 为合同表添加签署相关字段
ALTER TABLE contract 
ADD COLUMN buyer_signed TINYINT NOT NULL DEFAULT 0 COMMENT '买家是否已签署',
ADD COLUMN creator_signed TINYINT NOT NULL DEFAULT 0 COMMENT '创作者是否已签署',
ADD COLUMN buyer_signed_at DATETIME(3) DEFAULT NULL COMMENT '买家签署时间',
ADD COLUMN creator_signed_at DATETIME(3) DEFAULT NULL COMMENT '创作者签署时间';
