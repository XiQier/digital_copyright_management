package com.qukuailian.drp.modules.trade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.qukuailian.drp.common.auth.UserContext;
import com.qukuailian.drp.common.exception.BusinessException;
import com.qukuailian.drp.common.exception.ErrorCode;
import com.qukuailian.drp.modules.contract.entity.Contract;
import com.qukuailian.drp.modules.contract.service.ContractService;
import com.qukuailian.drp.modules.trade.entity.CartItem;
import com.qukuailian.drp.modules.trade.entity.LicenseTermSign;
import com.qukuailian.drp.modules.trade.entity.LicenseToken;
import com.qukuailian.drp.modules.trade.entity.TradeOrder;
import com.qukuailian.drp.modules.trade.entity.TradeOrderItem;
import com.qukuailian.drp.modules.trade.mapper.CartItemMapper;
import com.qukuailian.drp.modules.trade.mapper.LicenseTermSignMapper;
import com.qukuailian.drp.modules.trade.mapper.LicenseTokenMapper;
import com.qukuailian.drp.modules.trade.mapper.TradeOrderItemMapper;
import com.qukuailian.drp.modules.trade.mapper.TradeOrderMapper;
import com.qukuailian.drp.modules.auth.entity.SysUserCert;
import com.qukuailian.drp.modules.pki.service.CertService;
import com.qukuailian.drp.modules.trade.service.TradeService;
import com.qukuailian.drp.modules.trade.dto.OrderItemVO;
import com.qukuailian.drp.modules.trade.dto.OrderVO;
import com.qukuailian.drp.modules.work.entity.Work;
import com.qukuailian.drp.modules.work.mapper.WorkMapper;
import com.qukuailian.drp.modules.auth.entity.SysUser;
import com.qukuailian.drp.modules.auth.mapper.SysUserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.UUID;
import java.util.stream.Collectors;
/**
 * 交易服务实现。
 * 覆盖购物车、下单、模拟支付、授权条款签署和授权令牌生成等完整购买链路。
 */
@Service
public class TradeServiceImpl extends ServiceImpl<TradeOrderMapper, TradeOrder> implements TradeService {

    @Resource
    private CartItemMapper cartItemMapper;

    @Resource
    private TradeOrderItemMapper orderItemMapper;

    @Resource
    private LicenseTokenMapper licenseTokenMapper;

    @Resource
    private WorkMapper workMapper;

    @Resource
    private SysUserMapper userMapper;

    @Resource
    private ContractService contractService;

    @Resource
    private LicenseTermSignMapper licenseTermSignMapper;

    @Resource
    private CertService certService;
    /**
     * 把作品加入购物车。
     * 如果购物车里已经存在同一作品，则直接累加数量，
     * 从而避免同一用户出现重复购物车行。
     */
    @Override
    public void addToCart(Long workId, Integer quantity) {
        Long userId = UserContext.getUserId();
        Work work = workMapper.selectById(workId);
        if (work == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "作品不存在");
        }

        CartItem existing = cartItemMapper.selectOne(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId)
                .eq(CartItem::getWorkId, workId));

        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + quantity);
            cartItemMapper.updateById(existing);
        } else {
            CartItem newItem = new CartItem();
            newItem.setUserId(userId);
            newItem.setWorkId(workId);
            newItem.setQuantity(quantity);
            newItem.setCreatedAt(LocalDateTime.now());
            cartItemMapper.insert(newItem);
        }
    }
    /**
     * 查询当前用户的购物车列表。
     * 除了返回购物车原始数据，还会额外拼接作品标题、价格、作者名等展示字段。
     */
    @Override
    public List<com.qukuailian.drp.modules.trade.dto.CartItemVO> listMyCart() {
        List<CartItem> cartItems = cartItemMapper.selectList(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, UserContext.getUserId())
                .orderByDesc(CartItem::getCreatedAt));
        
        // 转换为 VO 并填充作品信息
        return cartItems.stream().map(cartItem -> {
            com.qukuailian.drp.modules.trade.dto.CartItemVO vo = new com.qukuailian.drp.modules.trade.dto.CartItemVO();
            vo.setId(cartItem.getId());
            vo.setUserId(cartItem.getUserId());
            vo.setWorkId(cartItem.getWorkId());
            vo.setQuantity(cartItem.getQuantity());
            vo.setCreatedAt(cartItem.getCreatedAt());
            
            // 查询作品信息
            Work work = workMapper.selectById(cartItem.getWorkId());
            if (work != null) {
                vo.setTitle(work.getTitle());
                vo.setDescription(work.getDescription());
                vo.setWorkType(work.getWorkType());
                vo.setPriceAmount(work.getPriceAmount());
                vo.setFileUrl(work.getFileUrl());
                vo.setThumbnail(work.getFileUrl()); // Work 实体没有 thumbnail 字段，使用 fileUrl
                // 查询创作者名称
                if (work.getCreatorId() != null) {
                    SysUser creator = userMapper.selectById(work.getCreatorId());
                    if (creator != null) {
                        vo.setCreatorName(creator.getRealName() != null && !creator.getRealName().isEmpty() 
                            ? creator.getRealName() : creator.getUsername());
                    } else {
                        vo.setCreatorName("未知");
                    }
                } else {
                    vo.setCreatorName("未知");
                }
            }
            
            return vo;
        }).collect(Collectors.toList());
    }
    /**
     * 删除购物车项。
     * 这里只允许删除当前用户自己的购物车数据，防止越权操作。
     */
    @Override
    public void removeFromCart(Long cartItemId) {
        CartItem item = cartItemMapper.selectById(cartItemId);
        if (item != null && item.getUserId().equals(UserContext.getUserId())) {
            cartItemMapper.deleteById(cartItemId);
        }
    }
    /**
     * 根据购物车项创建订单。
     * 方法内部会校验作品是否可售、计算订单总价、写入订单头和订单项，
     * 最后删除已经成功下单的购物车数据。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public TradeOrder createOrder(List<Long> cartItemIds) {
        if (cartItemIds == null || cartItemIds.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请选择要购买的商品");
        }
        
        Long userId = UserContext.getUserId();
        List<CartItem> cartItems = cartItemMapper.selectBatchIds(cartItemIds);
        if (cartItems == null || cartItems.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请选择要购买的商品");
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        List<TradeOrderItem> orderItems = new ArrayList<>();

        for (CartItem cartItem : cartItems) {
            if (!cartItem.getUserId().equals(userId)) {
                throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
            }
            Work work = workMapper.selectById(cartItem.getWorkId());
            if (work == null || !"ONLINE".equals(work.getStatus())) {
                throw new BusinessException(ErrorCode.OPERATION_ERROR, "作品 " + (work != null ? work.getTitle() : "") + " 已下架");
            }

            BigDecimal itemPrice = work.getPriceAmount().multiply(new BigDecimal(cartItem.getQuantity()));
            totalAmount = totalAmount.add(itemPrice);

            TradeOrderItem orderItem = new TradeOrderItem();
            orderItem.setWorkId(work.getId());
            orderItem.setPrice(work.getPriceAmount());
            orderItem.setLicenseScope("PERSONAL_USE"); // 默认授权范围
            orderItem.setCreatedAt(LocalDateTime.now());
            orderItems.add(orderItem);
        }

        TradeOrder order = new TradeOrder();
        order.setOrderNo("ORD" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        order.setBuyerId(userId);
        order.setTotalAmount(totalAmount);
        order.setStatus("CREATED");
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        baseMapper.insert(order);

        for (TradeOrderItem item : orderItems) {
            item.setOrderId(order.getId());
            orderItemMapper.insert(item);
        }

        // 清理购物车
        cartItemMapper.deleteBatchIds(cartItemIds);

        return order;
    }
    /**
     * 查询单个订单详情。
     * 返回前会把订单头、订单项、作品信息和卖家信息聚合成前端友好的视图对象。
     */
    @Override
    public OrderVO getOrderById(Long orderId) {
        TradeOrder order = baseMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "订单不存在");
        }
        // 权限检查：只能查看自己的订单
        if (!order.getBuyerId().equals(UserContext.getUserId()) && !"ADMIN".equals(UserContext.getRole())) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        return convertToOrderVO(order);
    }
    /**
     * 查询当前用户全部订单。
     * 这是“我的订单”页面的主要数据来源。
     */
    @Override
    public List<OrderVO> listMyOrders() {
        Long userId = UserContext.getUserId();
        List<TradeOrder> orders = baseMapper.selectList(new LambdaQueryWrapper<TradeOrder>()
                .eq(TradeOrder::getBuyerId, userId)
                .orderByDesc(TradeOrder::getCreatedAt));
        return orders.stream().map(this::convertToOrderVO).collect(Collectors.toList());
    }
    /**
     * 把订单主表转换成包含明细和展示字段的 OrderVO。
     * 该方法把原始数据库模型整理成更适合前端直接消费的结构。
     */
    private OrderVO convertToOrderVO(TradeOrder order) {
        OrderVO vo = new OrderVO();
        vo.setId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setBuyerId(order.getBuyerId());
        vo.setTotalAmount(order.getTotalAmount());
        vo.setStatus(order.getStatus());
        vo.setPaymentProvider(order.getPaymentProvider());
        vo.setPaymentNo(order.getPaymentNo());
        vo.setPaidAt(order.getPaidAt());
        vo.setCreatedAt(order.getCreatedAt());
        vo.setUpdatedAt(order.getUpdatedAt());

        // 查询订单项
        List<TradeOrderItem> items = orderItemMapper.selectList(new LambdaQueryWrapper<TradeOrderItem>()
                .eq(TradeOrderItem::getOrderId, order.getId()));
        vo.setItemCount(items.size());

        // 构造订单项明细，并填充作品信息
        List<OrderItemVO> itemVOList = new ArrayList<>();
        if (!items.isEmpty()) {
            for (TradeOrderItem item : items) {
                OrderItemVO itemVO = new OrderItemVO();
                itemVO.setId(item.getId());
                itemVO.setOrderId(item.getOrderId());
                itemVO.setWorkId(item.getWorkId());
                itemVO.setPrice(item.getPrice());

                Work work = workMapper.selectById(item.getWorkId());
                if (work != null) {
                    itemVO.setWorkTitle(work.getTitle());
                    itemVO.setWorkType(work.getWorkType());
                    // Work 当前只有 fileUrl，没有 thumbnail，前端统一用 thumbnail / fileUrl 渲染图片
                    itemVO.setFileUrl(work.getFileUrl());
                    itemVO.setThumbnail(work.getFileUrl());
                } else {
                    itemVO.setWorkTitle("作品已删除");
                    itemVO.setWorkType(null);
                    itemVO.setFileUrl(null);
                    itemVO.setThumbnail(null);
                }
                itemVOList.add(itemVO);
            }

            // 填充汇总的作品标题（取第一个订单项）
            OrderItemVO firstItem = itemVOList.get(0);
            vo.setWorkTitle(firstItem.getWorkTitle());
        } else {
            vo.setWorkTitle("无作品信息");
        }
        vo.setItems(itemVOList);

        // 检查是否已签署授权条款
        Long userId = UserContext.getUserId();
        LicenseTermSign sign = licenseTermSignMapper.selectOne(new LambdaQueryWrapper<LicenseTermSign>()
                .eq(LicenseTermSign::getOrderId, order.getId())
                .eq(LicenseTermSign::getUserId, userId));
        vo.setTermsSigned(sign != null);

        return vo;
    }
    /**
     * 模拟订单支付成功。
     * 核心副作用包括更新订单状态、生成授权令牌，
     * 并为后续合同生成提供“订单已支付”这一前置条件。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void mockPay(Long orderId) {
        TradeOrder order = baseMapper.selectById(orderId);
        if (order == null || !order.getBuyerId().equals(UserContext.getUserId())) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR);
        }
        if (!"CREATED".equals(order.getStatus())) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "订单状态不支持支付");
        }

        // 检查是否已签署授权条款
        if (!hasSignedLicenseTerms(orderId)) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "请先签署授权条款");
        }

        order.setStatus("PAID");
        order.setPaymentProvider("MOCK");
        order.setPaymentNo("PAY" + System.currentTimeMillis());
        order.setPaidAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        baseMapper.updateById(order);

        // 触发合同生成
        contractService.generateByPaidOrder(orderId);

        // 发放授权 LicenseToken（一个订单只创建一个令牌）
        // 检查是否已存在令牌，避免重复创建
        LicenseToken existingToken = licenseTokenMapper.selectOne(new LambdaQueryWrapper<LicenseToken>()
                .eq(LicenseToken::getOrderId, orderId));
        
        if (existingToken == null) {
            // 如果不存在，创建新的授权令牌
            LicenseToken token = new LicenseToken();
            token.setOrderId(orderId);
            token.setTokenJwt(UUID.randomUUID().toString()); // Mock JWT
            token.setTokenHashSha256("HASH" + UUID.randomUUID().toString().substring(0, 16)); // Mock Hash
            token.setIssuedAt(LocalDateTime.now());
            token.setExpiresAt(LocalDateTime.now().plusYears(1)); // 默认一年授权
            token.setStatus("ACTIVE");
            licenseTokenMapper.insert(token);
        }
        // 如果已存在令牌，则跳过创建（可能是重复支付或已处理过的订单）
    }
    /**
     * 记录用户对授权条款的签署结果。
     * 它为后续授权争议、合同生成与审计追踪提供“用户已同意条款”的事实依据。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void signLicenseTerms(Long orderId, String termsVersion, String licenseScope) {
        Long userId = UserContext.getUserId();
        
        TradeOrder order = baseMapper.selectById(orderId);
        if (order == null || !order.getBuyerId().equals(userId)) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR, "订单不存在或无权限");
        }
        if (!"CREATED".equals(order.getStatus())) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "订单状态不允许签署");
        }

        // 检查是否已签署
        LicenseTermSign existing = licenseTermSignMapper.selectOne(new LambdaQueryWrapper<LicenseTermSign>()
                .eq(LicenseTermSign::getOrderId, orderId)
                .eq(LicenseTermSign::getUserId, userId));
        if (existing != null) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "已签署授权条款");
        }

        // 获取用户证书（验签拦截器已验证，这里获取用于记录）
        SysUserCert cert = certService.getActiveCertByUserId(userId);
        if (cert == null) {
            throw new BusinessException(ErrorCode.CERT_INVALID, "用户未持有有效证书");
        }

        // 从请求头获取签名信息（验签拦截器已验证）
        // 这里只记录签署信息
        HttpServletRequest request = null;
        ServletRequestAttributes requestAttributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (requestAttributes != null) {
            request = requestAttributes.getRequest();
        }

        LicenseTermSign sign = new LicenseTermSign();
        sign.setOrderId(orderId);
        sign.setUserId(userId);
        sign.setTermsVersion(termsVersion != null ? termsVersion : "v1.0");
        sign.setLicenseScope(licenseScope != null ? licenseScope : "SELF");
        sign.setCertFingerprint(cert.getFingerprintSha256());
        sign.setSignPayloadHash(request != null ? request.getHeader("X-Sign-Payload-Hash") : null);
        sign.setSignatureBase64(request != null ? request.getHeader("X-Signature") : null);
        sign.setSignedAt(LocalDateTime.now());
        sign.setCreatedAt(LocalDateTime.now());
        licenseTermSignMapper.insert(sign);
    }
    /**
     * 判断指定订单是否已经完成授权条款签署。
     * 前端可据此控制“继续签约”或“重新签署”的按钮状态。
     */
    @Override
    public boolean hasSignedLicenseTerms(Long orderId) {
        Long userId = UserContext.getUserId();
        LicenseTermSign sign = licenseTermSignMapper.selectOne(new LambdaQueryWrapper<LicenseTermSign>()
                .eq(LicenseTermSign::getOrderId, orderId)
                .eq(LicenseTermSign::getUserId, userId));
        return sign != null;
    }
    /**
     * 查询当前用户持有的授权令牌列表。
     * 这些令牌是订单支付完成后最终发放给买家的授权结果。
     */
    @Override
    public List<LicenseToken> listMyLicenses() {
        Long userId = UserContext.getUserId();
        // 查询当前用户作为买家的订单，然后查询这些订单的授权令牌
        List<TradeOrder> orders = baseMapper.selectList(new LambdaQueryWrapper<TradeOrder>()
                .eq(TradeOrder::getBuyerId, userId)
                .eq(TradeOrder::getStatus, "PAID"));
        
        List<Long> orderIds = orders.stream().map(TradeOrder::getId).collect(Collectors.toList());
        if (orderIds.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 查询这些订单对应的授权令牌
        List<LicenseToken> tokens = licenseTokenMapper.selectList(new LambdaQueryWrapper<LicenseToken>()
                .in(LicenseToken::getOrderId, orderIds)
                .eq(LicenseToken::getStatus, "ACTIVE")
                .orderByDesc(LicenseToken::getIssuedAt));

        if (tokens.isEmpty()) {
            return tokens;
        }

        // 查询这些订单对应的合同，并按 orderId 建立映射
        List<Contract> contracts = contractService.list(new LambdaQueryWrapper<Contract>()
                .in(Contract::getOrderId, orderIds));
        Map<Long, Long> orderIdToContractId = contracts.stream()
                .filter(Objects::nonNull)
                .filter(c -> c.getOrderId() != null && c.getId() != null)
                .collect(Collectors.toMap(Contract::getOrderId, Contract::getId, (a, b) -> a));

        // 将 contractId 回填到 LicenseToken 扩展字段中
        for (LicenseToken token : tokens) {
            Long contractId = orderIdToContractId.get(token.getOrderId());
            token.setContractId(contractId);
        }

        return tokens;
    }
}
