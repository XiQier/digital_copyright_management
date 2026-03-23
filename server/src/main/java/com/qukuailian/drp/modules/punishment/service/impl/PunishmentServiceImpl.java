package com.qukuailian.drp.modules.punishment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.qukuailian.drp.common.auth.UserContext;
import com.qukuailian.drp.common.exception.BusinessException;
import com.qukuailian.drp.common.exception.ErrorCode;
import com.qukuailian.drp.modules.auth.entity.SysUser;
import com.qukuailian.drp.modules.auth.mapper.SysUserMapper;
import com.qukuailian.drp.modules.punishment.entity.PunishmentAction;
import com.qukuailian.drp.modules.punishment.mapper.PunishmentActionMapper;
import com.qukuailian.drp.modules.punishment.service.PunishmentService;
import com.qukuailian.drp.modules.work.entity.Work;
import com.qukuailian.drp.modules.work.service.WorkService;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
/**
 * 处罚服务实现。
 * 负责处罚记录查询、处罚撤销以及撤销时的业务副作用回滚。
 */
@Service
public class PunishmentServiceImpl implements PunishmentService {

    @Resource
    private PunishmentActionMapper punishmentActionMapper;

    @Resource
    private SysUserMapper userMapper;

    @Resource
    private WorkService workService;

    private final ObjectMapper objectMapper = new ObjectMapper();
    /**
     * 按条件分页查询处罚记录。
     * 主要供后台管理端查看处罚历史与当前状态。
     */
    @Override
    public Page<PunishmentAction> page(String status, Long page, Long pageSize) {
        Page<PunishmentAction> p = new Page<>(page, pageSize);
        LambdaQueryWrapper<PunishmentAction> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(status != null && !status.isEmpty(), PunishmentAction::getStatus, status)
                .orderByDesc(PunishmentAction::getCreatedAt);
        Page<PunishmentAction> result = punishmentActionMapper.selectPage(p, wrapper);
        result.getRecords().forEach(this::decorateAction);
        return result;
    }
    /**
     * 撤销指定处罚。
     * 撤销不仅是修改一条记录的状态，还会联动恢复信用分、解冻账号或恢复作品状态。
     */
    @Override
    public void revoke(Long id) {
        PunishmentAction action = punishmentActionMapper.selectById(id);
        if (action == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "处罚记录不存在");
        }
        if ("REVOKED".equals(action.getStatus()) || "REVOKED_P".equals(action.getStatus())) {
            // 已撤销的记录直接返回
            return;
        }

        // 仅对已执行完成的处罚做回滚，PENDING 视为未真正生效，直接标记撤销
        if ("DONE".equals(action.getStatus())) {
            rollbackSideEffects(action);
        }

        // 更新处罚记录状态为已撤销
        action.setStatus("REVOKED");
        punishmentActionMapper.updateById(action);
    }
    /**
     * 根据处罚类型分派回滚逻辑。
     * 这是处罚撤销时的总入口，统一协调不同业务副作用的恢复。
     */
    private void rollbackSideEffects(PunishmentAction action) {
        String actionType = action.getActionType();
        if (actionType == null) {
            return;
        }

        // 解析处罚详情 JSON（容错处理：解析失败则仅撤销记录状态）
        JsonNode detailNode = null;
        String detailJson = action.getActionDetailJson();
        if (detailJson != null && !detailJson.isEmpty()) {
            try {
                detailNode = objectMapper.readTree(detailJson);
            } catch (IOException ignored) {
                // 保持最小闭环：如果 JSON 解析失败，不抛异常，继续只做状态撤销
            }
        }

        switch (actionType) {
            case "DEDUCT_SCORE":
                rollbackCreditScore(action, detailNode);
                break;
            case "FREEZE":
                rollbackFreeze(action, detailNode);
                break;
            case "TAKEDOWN":
                rollbackTakedown(action, detailNode);
                break;
            default:
                // 其他类型暂不处理，保留扩展点
                break;
        }
    }
    /**
     * 回滚信用分扣减。
     * 确保用户画像中的信用分与最终处罚结果保持一致。
     */
    private void rollbackCreditScore(PunishmentAction action, JsonNode detailNode) {
        if (action.getTargetUserId() == null) {
            return;
        }
        SysUser user = userMapper.selectById(action.getTargetUserId());
        if (user == null) {
            return;
        }

        int deductScore = 0;
        if (detailNode != null && detailNode.has("deductScore")) {
            deductScore = detailNode.get("deductScore").asInt(0);
        }
        if (deductScore <= 0) {
            return;
        }

        Integer current = user.getCreditScore();
        if (current == null) {
            current = 100;
        }
        user.setCreditScore(current + deductScore);
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
    }
    /**
     * 回滚账号冻结。
     * 当处罚被撤销后，需要把用户恢复到可正常登录和使用的状态。
     */
    private void rollbackFreeze(PunishmentAction action, JsonNode detailNode) {
        if (action.getTargetUserId() == null) {
            return;
        }
        SysUser user = userMapper.selectById(action.getTargetUserId());
        if (user == null) {
            return;
        }
        String previousStatus = "ACTIVE";
        if (detailNode != null && detailNode.has("previousStatus")) {
            previousStatus = detailNode.get("previousStatus").asText("ACTIVE");
        }
        user.setFrozenUntil(null);
        user.setStatus(previousStatus);
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
    }
    /**
     * 回滚作品下架处罚。
     * 会尽量把作品恢复到处罚前状态，减少误判对业务数据的长期影响。
     */
    private void rollbackTakedown(PunishmentAction action, JsonNode detailNode) {
        if (!"WORK".equals(action.getBizType()) || action.getBizId() == null) {
            return;
        }
        Work work = workService.getById(action.getBizId());
        if (work == null) {
            return;
        }

        String previousStatus = "ONLINE";
        if (detailNode != null && detailNode.has("previousStatus")) {
            previousStatus = detailNode.get("previousStatus").asText("ONLINE");
        }

        work.setStatus(previousStatus);
        work.setUpdatedAt(LocalDateTime.now());
        workService.updateById(work);
    }
    /**
     * 查询当前用户受到的处罚记录。
     * 前端可以据此展示账号风险与处罚历史。
     */
    @Override
    public List<PunishmentAction> getMyPunishments() {
        Long currentUserId = UserContext.getUserId();
        if (currentUserId == null) {
            return Collections.emptyList();
        }
        LambdaQueryWrapper<PunishmentAction> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PunishmentAction::getTargetUserId, currentUserId)
                .orderByDesc(PunishmentAction::getCreatedAt);
        List<PunishmentAction> actions = punishmentActionMapper.selectList(wrapper);
        actions.forEach(this::decorateAction);
        return actions;
    }
    /**
     * 为处罚记录补充展示层字段。
     * 把来源业务、目标对象等信息整理好，减少前端二次拼装成本。
     */
    private void decorateAction(PunishmentAction action) {
        if (action == null) {
            return;
        }
        if ("TAKEDOWN".equals(action.getActionType()) && "WORK".equals(action.getBizType()) && action.getBizId() != null) {
            Work work = workService.getById(action.getBizId());
            if (work != null) {
                action.setTargetType("WORK");
                action.setTargetName(work.getTitle());
            }
        } else if (action.getTargetUserId() != null) {
            SysUser user = userMapper.selectById(action.getTargetUserId());
            if (user != null) {
                action.setTargetType("USER");
                action.setTargetName(user.getRealName() != null && !user.getRealName().isEmpty()
                        ? user.getRealName()
                        : user.getUsername());
            }
        }

        String detailJson = action.getActionDetailJson();
        if (detailJson == null || detailJson.isEmpty()) {
            return;
        }
        try {
            JsonNode detailNode = objectMapper.readTree(detailJson);
            if (detailNode.has("summary")) {
                action.setDetail(detailNode.get("summary").asText());
            }
            if (detailNode.has("ruleCode")) {
                action.setRuleCode(detailNode.get("ruleCode").asText());
            }
        } catch (IOException ignored) {
            // 保持最小容错：详情解析失败不影响主流程
        }
    }
}

