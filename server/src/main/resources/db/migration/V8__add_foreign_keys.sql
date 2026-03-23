-- ============================================
-- 添加外键约束，使 MySQL Workbench E-R 图能正确显示表关系
-- 注意：添加外键前请确保表中无违反引用完整性的脏数据
-- ============================================

-- sys_user_cert -> sys_user
ALTER TABLE sys_user_cert
    ADD CONSTRAINT fk_cert_user FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE;

-- work -> sys_user (creator)
ALTER TABLE work
    ADD CONSTRAINT fk_work_creator FOREIGN KEY (creator_id) REFERENCES sys_user(id) ON DELETE RESTRICT;

-- work_audit_log -> work
ALTER TABLE work_audit_log
    ADD CONSTRAINT fk_audit_work FOREIGN KEY (work_id) REFERENCES work(id) ON DELETE CASCADE;

-- work_audit_log -> sys_user (auditor)
ALTER TABLE work_audit_log
    ADD CONSTRAINT fk_audit_auditor FOREIGN KEY (auditor_id) REFERENCES sys_user(id) ON DELETE RESTRICT;

-- cart_item -> sys_user
ALTER TABLE cart_item
    ADD CONSTRAINT fk_cart_user FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE;

-- cart_item -> work
ALTER TABLE cart_item
    ADD CONSTRAINT fk_cart_work FOREIGN KEY (work_id) REFERENCES work(id) ON DELETE CASCADE;

-- trade_order -> sys_user (buyer)
ALTER TABLE trade_order
    ADD CONSTRAINT fk_order_buyer FOREIGN KEY (buyer_id) REFERENCES sys_user(id) ON DELETE RESTRICT;

-- trade_order_item -> trade_order
ALTER TABLE trade_order_item
    ADD CONSTRAINT fk_order_item_order FOREIGN KEY (order_id) REFERENCES trade_order(id) ON DELETE CASCADE;

-- trade_order_item -> work
ALTER TABLE trade_order_item
    ADD CONSTRAINT fk_order_item_work FOREIGN KEY (work_id) REFERENCES work(id) ON DELETE RESTRICT;

-- license_token -> trade_order
ALTER TABLE license_token
    ADD CONSTRAINT fk_license_order FOREIGN KEY (order_id) REFERENCES trade_order(id) ON DELETE CASCADE;

-- license_term_sign -> trade_order
ALTER TABLE license_term_sign
    ADD CONSTRAINT fk_license_sign_order FOREIGN KEY (order_id) REFERENCES trade_order(id) ON DELETE CASCADE;

-- license_term_sign -> sys_user
ALTER TABLE license_term_sign
    ADD CONSTRAINT fk_license_sign_user FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE RESTRICT;

-- contract -> trade_order
ALTER TABLE contract
    ADD CONSTRAINT fk_contract_order FOREIGN KEY (order_id) REFERENCES trade_order(id) ON DELETE CASCADE;

-- contract_signature -> contract
ALTER TABLE contract_signature
    ADD CONSTRAINT fk_contract_sig_contract FOREIGN KEY (contract_id) REFERENCES contract(id) ON DELETE CASCADE;

-- contract_signature -> sys_user
ALTER TABLE contract_signature
    ADD CONSTRAINT fk_contract_sig_user FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE RESTRICT;

-- report_case -> sys_user (reporter)
ALTER TABLE report_case
    ADD CONSTRAINT fk_report_reporter FOREIGN KEY (reporter_id) REFERENCES sys_user(id) ON DELETE RESTRICT;

-- report_case -> work (target)
ALTER TABLE report_case
    ADD CONSTRAINT fk_report_work FOREIGN KEY (target_work_id) REFERENCES work(id) ON DELETE SET NULL;

-- report_case -> sys_user (admin)
ALTER TABLE report_case
    ADD CONSTRAINT fk_report_admin FOREIGN KEY (admin_id) REFERENCES sys_user(id) ON DELETE SET NULL;

-- report_evidence -> report_case
ALTER TABLE report_evidence
    ADD CONSTRAINT fk_report_evidence_report FOREIGN KEY (report_id) REFERENCES report_case(id) ON DELETE CASCADE;

-- punishment_action -> sys_user (target)
ALTER TABLE punishment_action
    ADD CONSTRAINT fk_punishment_target FOREIGN KEY (target_user_id) REFERENCES sys_user(id) ON DELETE RESTRICT;

-- appeal_case -> report_case
ALTER TABLE appeal_case
    ADD CONSTRAINT fk_appeal_report FOREIGN KEY (report_id) REFERENCES report_case(id) ON DELETE SET NULL;

-- appeal_case -> punishment_action
ALTER TABLE appeal_case
    ADD CONSTRAINT fk_appeal_punishment FOREIGN KEY (punishment_id) REFERENCES punishment_action(id) ON DELETE SET NULL;

-- appeal_case -> sys_user (appellant)
ALTER TABLE appeal_case
    ADD CONSTRAINT fk_appeal_appellant FOREIGN KEY (appellant_id) REFERENCES sys_user(id) ON DELETE RESTRICT;

-- appeal_case -> sys_user (admin)
ALTER TABLE appeal_case
    ADD CONSTRAINT fk_appeal_admin FOREIGN KEY (admin_id) REFERENCES sys_user(id) ON DELETE SET NULL;

-- site_message -> sys_user
ALTER TABLE site_message
    ADD CONSTRAINT fk_message_user FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE;

-- evidence_package -> sys_user
ALTER TABLE evidence_package
    ADD CONSTRAINT fk_evidence_pkg_user FOREIGN KEY (request_user_id) REFERENCES sys_user(id) ON DELETE RESTRICT;

-- evidence_package_item -> evidence_package
ALTER TABLE evidence_package_item
    ADD CONSTRAINT fk_evidence_pkg_item_pkg FOREIGN KEY (package_id) REFERENCES evidence_package(id) ON DELETE CASCADE;
