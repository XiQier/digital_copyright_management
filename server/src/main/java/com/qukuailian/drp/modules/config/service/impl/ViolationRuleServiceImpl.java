package com.qukuailian.drp.modules.config.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.qukuailian.drp.common.exception.BusinessException;
import com.qukuailian.drp.common.exception.ErrorCode;
import com.qukuailian.drp.modules.auth.entity.SysUser;
import com.qukuailian.drp.modules.auth.mapper.SysUserMapper;
import com.qukuailian.drp.modules.config.entity.ViolationRule;
import com.qukuailian.drp.modules.config.mapper.ViolationRuleMapper;
import com.qukuailian.drp.modules.config.service.ViolationRuleService;
import com.qukuailian.drp.modules.punishment.entity.PunishmentAction;
import com.qukuailian.drp.modules.punishment.mapper.PunishmentActionMapper;
import com.qukuailian.drp.modules.work.entity.Work;
import com.qukuailian.drp.modules.work.mapper.WorkMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;

/**
 * 违规规则服务实现。
 * 负责解析处罚规则配置，并把规则转化为扣分、冻结、下架等实际业务动作。
 */
@Service
public class ViolationRuleServiceImpl extends ServiceImpl<ViolationRuleMapper, ViolationRule> implements ViolationRuleService {

    private static final Logger log = LoggerFactory.getLogger(ViolationRuleServiceImpl.class);

    @Resource
    private SysUserMapper sysUserMapper;

    @Resource
    private WorkMapper workMapper;

    @Resource
    private PunishmentActionMapper punishmentActionMapper;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 按规则代码执行处罚。
     * 这是举报成立后落地处罚动作的总入口。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void applyPunishment(Long userId, String ruleCode, String sourceBizType, Long sourceBizId, Long targetWorkId) {
        ViolationRule rule = this.lambdaQuery()
                .eq(ViolationRule::getRuleCode, ruleCode)
                .eq(ViolationRule::getEnabled, 1)
                .one();
        if (rule == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "处罚规则不存在或未启用: " + ruleCode);
        }

        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "处罚目标用户不存在: " + userId);
        }

        JsonNode root = parseRuleConfig(rule);
        boolean executedAny = false;

        int deductScore = readPositiveInt(root, "deductScore");
        if (deductScore > 0) {
            executeDeductScore(user, ruleCode, sourceBizType, sourceBizId, deductScore);
            executedAny = true;
        }

        int freezeDays = readPositiveInt(root, "freezeDays");
        if (freezeDays > 0) {
            executeFreeze(user, ruleCode, sourceBizType, sourceBizId, freezeDays);
            executedAny = true;
        }

        if (root.path("takeDown").asBoolean(false)) {
            executeTakeDown(userId, ruleCode, targetWorkId);
            executedAny = true;
        }

        if (!executedAny) {
            log.warn("Rule {} has no executable actions, punishmentJson={}", ruleCode, rule.getPunishmentJson());
        }
    }

    /**
     * 解析处罚规则 JSON 配置。
     * 把数据库里存储的规则详情转成程序可直接使用的结构。
     */
    private JsonNode parseRuleConfig(ViolationRule rule) {
        try {
            String json = rule.getPunishmentJson();
            if (json == null || json.isBlank()) {
                return objectMapper.createObjectNode();
            }
            return objectMapper.readTree(json);
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "处罚规则配置格式错误: " + rule.getRuleCode());
        }
    }

    /**
     * 读取并校验正整数配置项。
     * 用于安全提取扣分值、冻结天数等数值型规则参数。
     */
    private int readPositiveInt(JsonNode root, String fieldName) {
        JsonNode node = root.get(fieldName);
        if (node == null || node.isNull()) {
            return 0;
        }
        return Math.max(node.asInt(0), 0);
    }

    /**
     * 执行扣减信用分处罚。
     * 会同时记录处罚动作，保证处罚事实与用户状态变化一致。
     */
    private void executeDeductScore(SysUser user, String ruleCode, String sourceBizType, Long sourceBizId, int deductScore) {
        int beforeScore = user.getCreditScore() != null ? user.getCreditScore() : 100;
        int afterScore = Math.max(beforeScore - deductScore, 0);
        user.setCreditScore(afterScore);
        user.setUpdatedAt(LocalDateTime.now());
        sysUserMapper.updateById(user);

        ObjectNode detail = objectMapper.createObjectNode();
        detail.put("ruleCode", ruleCode);
        detail.put("summary", "扣减信用分 " + deductScore + " 分");
        detail.put("deductScore", deductScore);
        detail.put("beforeScore", beforeScore);
        detail.put("afterScore", afterScore);
        insertPunishmentAction(sourceBizType, sourceBizId, user.getId(), "DEDUCT_SCORE", detail);
    }

    /**
     * 执行账号冻结处罚。
     * 通过更新用户冻结到期时间来限制其一段时间内的账户能力。
     */
    private void executeFreeze(SysUser user, String ruleCode, String sourceBizType, Long sourceBizId, int freezeDays) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime baseTime = user.getFrozenUntil() != null && user.getFrozenUntil().isAfter(now)
                ? user.getFrozenUntil()
                : now;
        LocalDateTime newFrozenUntil = baseTime.plusDays(freezeDays);
        String previousStatus = user.getStatus();
        String previousFrozenUntil = user.getFrozenUntil() != null ? user.getFrozenUntil().toString() : null;

        user.setStatus("FROZEN");
        user.setFrozenUntil(newFrozenUntil);
        user.setUpdatedAt(now);
        sysUserMapper.updateById(user);

        ObjectNode detail = objectMapper.createObjectNode();
        detail.put("ruleCode", ruleCode);
        detail.put("summary", "冻结账号 " + freezeDays + " 天");
        detail.put("freezeDays", freezeDays);
        detail.put("previousStatus", previousStatus != null ? previousStatus : "ACTIVE");
        if (previousFrozenUntil != null) {
            detail.put("previousFrozenUntil", previousFrozenUntil);
        }
        detail.put("newFrozenUntil", newFrozenUntil.toString());
        insertPunishmentAction(sourceBizType, sourceBizId, user.getId(), "FREEZE", detail);
    }

    /**
     * 执行作品下架处罚。
     * 常见于侵权举报成立后，对目标作品做立即下线处理。
     */
    private void executeTakeDown(Long userId, String ruleCode, Long targetWorkId) {
        if (targetWorkId == null) {
            log.warn("Rule {} requested takedown but targetWorkId is null", ruleCode);
            return;
        }

        Work work = workMapper.selectById(targetWorkId);
        if (work == null) {
            log.warn("Rule {} requested takedown but work {} not found", ruleCode, targetWorkId);
            return;
        }

        String previousStatus = work.getStatus();
        if (!"OFFLINE".equals(work.getStatus())) {
            work.setStatus("OFFLINE");
            work.setUpdatedAt(LocalDateTime.now());
            workMapper.updateById(work);
        }

        ObjectNode detail = objectMapper.createObjectNode();
        detail.put("ruleCode", ruleCode);
        detail.put("summary", "下架作品 " + (work.getTitle() != null ? work.getTitle() : work.getId()));
        detail.put("previousStatus", previousStatus != null ? previousStatus : "");
        detail.put("newStatus", "OFFLINE");
        if (work.getTitle() != null) {
            detail.put("workTitle", work.getTitle());
        }
        insertPunishmentAction("WORK", work.getId(), userId, "TAKEDOWN", detail);
    }

    /**
     * 记录处罚动作明细。
     * 这样后续可以追溯每一项处罚来源，并支持撤销回滚。
     */
    private void insertPunishmentAction(String bizType, Long bizId, Long targetUserId, String actionType, JsonNode detailNode) {
        PunishmentAction action = new PunishmentAction();
        action.setBizType(bizType != null && !bizType.isBlank() ? bizType : "REPORT");
        action.setBizId(bizId != null ? bizId : 0L);
        action.setTargetUserId(targetUserId);
        action.setActionType(actionType);
        action.setActionDetailJson(detailNode.toString());
        action.setStatus("DONE");
        action.setCreatedAt(LocalDateTime.now());
        action.setUpdatedAt(LocalDateTime.now());
        punishmentActionMapper.insert(action);
    }
}
