package com.qukuailian.drp.modules.work.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qukuailian.drp.common.annotation.SignatureRequired;
import com.qukuailian.drp.common.auth.UserContext;
import com.qukuailian.drp.common.exception.BusinessException;
import com.qukuailian.drp.common.exception.ErrorCode;
import com.qukuailian.drp.common.result.Result;
import com.qukuailian.drp.modules.evidence.entity.EvidenceRecord;
import com.qukuailian.drp.modules.evidence.service.EvidenceService;
import com.qukuailian.drp.modules.trade.entity.TradeOrder;
import com.qukuailian.drp.modules.trade.entity.TradeOrderItem;
import com.qukuailian.drp.modules.trade.mapper.TradeOrderItemMapper;
import com.qukuailian.drp.modules.trade.mapper.TradeOrderMapper;
import com.qukuailian.drp.modules.work.entity.Work;
import com.qukuailian.drp.modules.work.service.WorkService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 作品模块控制器。
 * 负责接收 HTTP 请求、做参数校验与参数转换，并调用对应 Service 返回统一结果。
 */
@Tag(name = "作品模块")
@RestController
@RequestMapping("/api/works")
public class WorkController {

    @Resource
    private WorkService workService;

    @Resource
    private EvidenceService evidenceService;

    @Resource
    private TradeOrderItemMapper orderItemMapper;

    @Resource
    private TradeOrderMapper orderMapper;

    /**
     * 创建作品。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "创建作品")
    @PostMapping
    public Result<Work> createWork(@RequestBody Work work) {
        if (work.getTitle() == null || work.getTitle().isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "标题不能为空");
        }
        if (work.getWorkType() == null || work.getWorkType().isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "作品类型不能为空");
        }
        if (!"IMAGE".equals(work.getWorkType()) && !"AUDIO".equals(work.getWorkType()) && !"TEXT".equals(work.getWorkType())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "作品类型必须是 IMAGE、AUDIO 或 TEXT");
        }
        if (work.getFileUrl() == null || work.getFileUrl().isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "文件URL不能为空");
        }
        if (work.getFileHashSha256() == null || work.getFileHashSha256().isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "文件哈希不能为空");
        }
        if (work.getPriceAmount() == null) {
            work.setPriceAmount(java.math.BigDecimal.ZERO);
        }
        if (work.getCurrency() == null || work.getCurrency().isEmpty()) {
            work.setCurrency("CNY");
        }

        Long creatorId = UserContext.getUserId();
        if (creatorId == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "请先登录后再上传作品");
        }
        work.setCreatorId(creatorId);
        work.setStatus("DRAFT");
        work.setCreatedAt(LocalDateTime.now());
        work.setUpdatedAt(LocalDateTime.now());
        workService.save(work);
        return Result.ok(work);
    }

    /**
     * 更新作品。
     * 仅作品创建者可修改，且仅 DRAFT/REJECTED 状态允许修改。
     */
    @Operation(summary = "更新作品")
    @PutMapping("/{id}")
    public Result<Boolean> updateWork(@PathVariable("id") Long id, @RequestBody Work req) {
        if (id == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "作品ID不能为空");
        }

        Work existing = workService.getById(id);
        if (existing == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "作品不存在，ID: " + id);
        }

        Long currentUserId = UserContext.getUserId();
        if (currentUserId == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "请先登录");
        }
        if (!currentUserId.equals(existing.getCreatorId())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR, "无权修改此作品");
        }

        if (!"DRAFT".equals(existing.getStatus()) && !"REJECTED".equals(existing.getStatus())) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "当前状态不允许修改作品");
        }

        if (req.getTitle() == null || req.getTitle().isBlank()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "标题不能为空");
        }
        if (req.getWorkType() == null || req.getWorkType().isBlank()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "作品类型不能为空");
        }
        if (!"IMAGE".equals(req.getWorkType()) && !"AUDIO".equals(req.getWorkType()) && !"TEXT".equals(req.getWorkType())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "作品类型必须是 IMAGE、AUDIO 或 TEXT");
        }
        if (req.getPriceAmount() == null) {
            req.setPriceAmount(BigDecimal.ZERO);
        }

        existing.setTitle(req.getTitle().trim());
        existing.setWorkType(req.getWorkType());
        existing.setDescription(req.getDescription() == null ? "" : req.getDescription().trim());
        existing.setPriceAmount(req.getPriceAmount());

        if (req.getCurrency() != null && !req.getCurrency().isBlank()) {
            existing.setCurrency(req.getCurrency());
        }
        if (req.getFileUrl() != null && !req.getFileUrl().isBlank()) {
            existing.setFileUrl(req.getFileUrl());
        }
        if (req.getFileHashSha256() != null && !req.getFileHashSha256().isBlank()) {
            existing.setFileHashSha256(req.getFileHashSha256());
        }

        existing.setUpdatedAt(LocalDateTime.now());
        return Result.ok(workService.updateById(existing));
    }

    /**
     * 分页查询作品。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "分页查询作品")
    @GetMapping
    public Result<Page<Work>> listWorks(@RequestParam(value = "workType", required = false) String workType,
                                       @RequestParam(value = "status", required = false) String status,
                                       @RequestParam(value = "page", defaultValue = "1") Long page,
                                       @RequestParam(value = "pageSize", defaultValue = "10") Long pageSize) {
        LambdaQueryWrapper<Work> query = new LambdaQueryWrapper<Work>()
                .eq(workType != null, Work::getWorkType, workType)
                .eq(status != null, Work::getStatus, status)
                .orderByDesc(Work::getCreatedAt);
        
        // 作品市场（status=ONLINE）：所有人看到所有已上架作品，不按创作者过滤
        // 我的作品（无 status 或 status 非 ONLINE）：
        //   - 显示我创作的作品
        //   - 同时包含我已购买的作品（作为“我拥有的作品”统一视图）
        Long userId = UserContext.getUserId();
        boolean isMarketView = "ONLINE".equals(status);
        if (!isMarketView && userId != null) {
            // 查询当前用户已购买包含的作品ID（已支付订单）
            Set<Long> ownedWorkIds = findOwnedWorkIds(userId);
            // 构造条件：我创作的作品 OR 我购买的作品
            query.and(q -> q.eq(Work::getCreatorId, userId)
                    .or(ownedWorkIds != null && !ownedWorkIds.isEmpty(),
                        x -> x.in(Work::getId, ownedWorkIds)));
        }
        
        Page<Work> result = workService.page(new Page<>(page, pageSize), query);
        // 填充每件作品的上链状态（evidenceId）以及销售统计数据
        for (Work w : result.getRecords()) {
            fillEvidenceId(w);
            fillSalesAndIncome(w);
        }
        return Result.ok(result);
    }

    /**
     * 我的作品列表（我创作的 + 我购买的），用于“我的作品”页面
     */
    /**
     * 我的作品列表（我创作的 + 我购买的）。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "我的作品列表（我创作的 + 我购买的）")
    @GetMapping("/me")
    public Result<Page<Work>> listMyWorks(
            @RequestParam(value = "page", defaultValue = "1") Long page,
            @RequestParam(value = "pageSize", defaultValue = "10") Long pageSize) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "请先登录后再查看我的作品");
        }

        // 当前用户已购买的作品ID集合
        Set<Long> ownedWorkIds = findOwnedWorkIds(userId);

        LambdaQueryWrapper<Work> query = new LambdaQueryWrapper<Work>()
                .and(q -> q.eq(Work::getCreatorId, userId)
                        .or(ownedWorkIds != null && !ownedWorkIds.isEmpty(),
                                x -> x.in(Work::getId, ownedWorkIds)))
                .orderByDesc(Work::getCreatedAt);

        Page<Work> result = workService.page(new Page<>(page, pageSize), query);
        for (Work w : result.getRecords()) {
            // 保留“上链”与销售统计等扩展信息
            fillEvidenceId(w);
            fillSalesAndIncome(w);
        }
        return Result.ok(result);
    }

    /**
     * 获取作品详情。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "获取作品详情")
    @GetMapping("/{id}")
    public Result<Work> getWork(@PathVariable("id") Long id) {
        Work work = workService.getById(id);
        if (work == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "作品不存在，ID: " + id);
        }
        fillEvidenceId(work);
        return Result.ok(work);
    }

    /** 根据存证记录表填充作品的 evidenceId 及存证详情 */
    /**
     * 为作品补充存证记录 ID。
     * 用于在返回作品详情前，把链上存证主键填充到响应对象中。
     */
    private void fillEvidenceId(Work work) {
        if (work == null || work.getId() == null) return;
        EvidenceRecord ev = evidenceService.getOne(new LambdaQueryWrapper<EvidenceRecord>()
                .eq(EvidenceRecord::getBizType, "WORK")
                .eq(EvidenceRecord::getBizId, work.getId())
                .last("LIMIT 1"));
        if (ev != null) {
            work.setEvidenceId(ev.getId());
            work.setEvidenceHashSha256(ev.getEvidenceHashSha256());
            work.setTxHash(ev.getTxHash());
            work.setBlockNumber(ev.getBlockNumber());
            work.setExplorerUrl(ev.getExplorerUrl());
        }
    }

    /**
     * 根据已支付订单统计作品的销售量和收入
     */
    /**
     * 为作品补充销量与收入统计信息。
     * 这样前端在查看作品详情时可以直接展示交易表现。
     */
    private void fillSalesAndIncome(Work work) {
        if (work == null || work.getId() == null) {
            return;
        }

        // 查询包含该作品的所有订单项
        java.util.List<TradeOrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<TradeOrderItem>()
                        .eq(TradeOrderItem::getWorkId, work.getId())
        );
        if (items == null || items.isEmpty()) {
            work.setSales(0);
            work.setIncome(BigDecimal.ZERO);
            return;
        }

        // 找出相关订单ID，并仅统计已支付订单
        Set<Long> orderIds = new HashSet<>();
        for (TradeOrderItem item : items) {
            if (item.getOrderId() != null) {
                orderIds.add(item.getOrderId());
            }
        }
        if (orderIds.isEmpty()) {
            work.setSales(0);
            work.setIncome(BigDecimal.ZERO);
            return;
        }

        java.util.List<TradeOrder> orders = orderMapper.selectBatchIds(orderIds);
        Set<Long> paidOrderIds = new HashSet<>();
        if (orders != null) {
            for (TradeOrder order : orders) {
                if (order != null && "PAID".equals(order.getStatus())) {
                    paidOrderIds.add(order.getId());
                }
            }
        }
        if (paidOrderIds.isEmpty()) {
            work.setSales(0);
            work.setIncome(BigDecimal.ZERO);
            return;
        }

        int sales = 0;
        BigDecimal income = BigDecimal.ZERO;
        for (TradeOrderItem item : items) {
            if (!paidOrderIds.contains(item.getOrderId())) {
                continue;
            }
            sales++;
            if (item.getPrice() != null) {
                income = income.add(item.getPrice());
            }
        }

        work.setSales(sales);
        work.setIncome(income);
    }

    /**
     * 查询某个用户已购买（已支付订单）包含的作品ID集合
     */
    /**
     * 查询当前用户已拥有授权的作品 ID 集合。
     * 用于辅助判断用户是否已购买或已获得某作品的使用权。
     */
    private Set<Long> findOwnedWorkIds(Long userId) {
        Set<Long> ownedWorkIds = new HashSet<>();
        if (userId == null) {
            return ownedWorkIds;
        }

        // 查询所有订单项（这里数据量有限，简单处理；如需优化可按用户订单过滤）
        List<TradeOrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<TradeOrderItem>());
        if (items == null || items.isEmpty()) {
            return ownedWorkIds;
        }

        // 收集订单ID
        Set<Long> orderIds = new HashSet<>();
        for (TradeOrderItem item : items) {
            if (item.getOrderId() != null) {
                orderIds.add(item.getOrderId());
            }
        }
        if (orderIds.isEmpty()) {
            return ownedWorkIds;
        }

        // 仅保留当前用户的已支付订单
        List<TradeOrder> orders = orderMapper.selectBatchIds(orderIds);
        if (orders == null || orders.isEmpty()) {
            return ownedWorkIds;
        }
        Set<Long> paidOrderIds = new HashSet<>();
        for (TradeOrder order : orders) {
            if (order != null
                    && "PAID".equals(order.getStatus())
                    && userId.equals(order.getBuyerId())) {
                paidOrderIds.add(order.getId());
            }
        }
        if (paidOrderIds.isEmpty()) {
            return ownedWorkIds;
        }

        // 找到这些已支付订单中包含的作品ID
        for (TradeOrderItem item : items) {
            if (paidOrderIds.contains(item.getOrderId()) && item.getWorkId() != null) {
                ownedWorkIds.add(item.getWorkId());
            }
        }
        return ownedWorkIds;
    }

    /**
     * 提交审核（关键操作，需要签名）。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "提交审核（关键操作，需要签名）")
    @SignatureRequired
    @PostMapping("/{id}/submit-audit")
    public Result<Void> submitAudit(@PathVariable("id") Long id) {
        if (id == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "作品ID不能为空");
        }
        workService.submitAudit(id);
        return Result.ok(null);
    }

    /**
     * 作品确权上链存证（关键操作，需要签名）。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "作品确权上链存证（关键操作，需要签名）")
    @SignatureRequired
    @PostMapping("/{workId}/evidence/onchain")
    public Result<EvidenceRecord> onChainEvidence(@PathVariable("workId") Long workId) {
        Work work = workService.getById(workId);
        if (work == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "作品不存在");
        }
        if (work.getFileHashSha256() == null || work.getFileHashSha256().isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "作品文件哈希为空，无法上链");
        }
        
        return Result.ok(evidenceService.onChain("WORK", workId, work.getFileHashSha256()));
    }
}
