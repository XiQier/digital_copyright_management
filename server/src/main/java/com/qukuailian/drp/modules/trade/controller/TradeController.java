package com.qukuailian.drp.modules.trade.controller;

import com.qukuailian.drp.common.annotation.SignatureRequired;
import com.qukuailian.drp.common.exception.BusinessException;
import com.qukuailian.drp.common.exception.ErrorCode;
import com.qukuailian.drp.common.result.Result;
import com.qukuailian.drp.modules.trade.entity.CartItem;
import com.qukuailian.drp.modules.trade.entity.LicenseToken;
import com.qukuailian.drp.modules.trade.entity.TradeOrder;
import com.qukuailian.drp.modules.trade.service.TradeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 交易模块控制器。
 * 负责接收 HTTP 请求、做参数校验与参数转换，并调用对应 Service 返回统一结果。
 */
@Tag(name = "交易模块")
@RestController
@RequestMapping("/api/trade")
public class TradeController {

    @Resource
    private TradeService tradeService;

    /**
     * 添加到购物车。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "添加到购物车")
    @PostMapping("/cart/add")
    public Result<Void> addToCart(@RequestParam("workId") String workIdStr, @RequestParam(value = "quantity", defaultValue = "1") Integer quantity) {
        // 使用String接收避免前端大整数精度损失，然后转换为Long
        Long workId;
        try {
            workId = Long.parseLong(workIdStr);
        } catch (NumberFormatException e) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "作品ID格式错误");
        }
        tradeService.addToCart(workId, quantity);
        return Result.ok(null);
    }

    /**
     * 获取我的购物车。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "获取我的购物车")
    @GetMapping("/cart/list")
    public Result<List<com.qukuailian.drp.modules.trade.dto.CartItemVO>> listMyCart() {
        return Result.ok(tradeService.listMyCart());
    }

    /**
     * 从购物车移除。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "从购物车移除")
    @DeleteMapping("/cart/{cartItemId}")
    public Result<Void> removeFromCart(@PathVariable("cartItemId") String cartItemIdStr) {
        // 使用String接收避免前端大整数精度损失，然后转换为Long
        Long cartItemId;
        try {
            cartItemId = Long.parseLong(cartItemIdStr);
        } catch (NumberFormatException e) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "购物车项ID格式错误");
        }
        tradeService.removeFromCart(cartItemId);
        return Result.ok(null);
    }

    /**
     * 下单。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "下单")
    @PostMapping("/order/create")
    public Result<TradeOrder> createOrder(@RequestBody List<String> cartItemIdStrs) {
        // 使用String接收避免前端大整数精度损失，然后转换为Long列表
        List<Long> cartItemIds = new java.util.ArrayList<>();
        for (String idStr : cartItemIdStrs) {
            try {
                cartItemIds.add(Long.parseLong(idStr));
            } catch (NumberFormatException e) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "购物车项ID格式错误: " + idStr);
            }
        }
        return Result.ok(tradeService.createOrder(cartItemIds));
    }

    /**
     * 签署授权条款（关键操作，需要签名）。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "签署授权条款（关键操作，需要签名）")
    @SignatureRequired
    @PostMapping("/orders/{orderId}/license-terms/sign")
    public Result<Map<String, Object>> signLicenseTerms(
            @PathVariable("orderId") String orderIdStr,
            @RequestParam(value = "termsVersion", required = false, defaultValue = "v1.0") String termsVersion,
            @RequestParam(value = "licenseScope", required = false, defaultValue = "SELF") String licenseScope) {
        // 使用String接收避免前端大整数精度损失，然后转换为Long
        Long orderId;
        try {
            orderId = Long.parseLong(orderIdStr);
        } catch (NumberFormatException e) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "订单ID格式错误");
        }
        tradeService.signLicenseTerms(orderId, termsVersion, licenseScope);
        Map<String, Object> result = new HashMap<>();
        result.put("orderId", orderId);
        result.put("termsSigned", true);
        return Result.ok(result);
    }

    /**
     * 获取订单列表。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "获取订单列表")
    @GetMapping("/orders")
    public Result<List<com.qukuailian.drp.modules.trade.dto.OrderVO>> listMyOrders() {
        return Result.ok(tradeService.listMyOrders());
    }

    /**
     * 获取订单详情。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "获取订单详情")
    @GetMapping("/orders/{orderId}")
    public Result<com.qukuailian.drp.modules.trade.dto.OrderVO> getOrderById(@PathVariable("orderId") String orderIdStr) {
        // 使用String接收避免前端大整数精度损失，然后转换为Long
        Long orderId;
        try {
            orderId = Long.parseLong(orderIdStr);
        } catch (NumberFormatException e) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "订单ID格式错误");
        }
        return Result.ok(tradeService.getOrderById(orderId));
    }

    /**
     * 模拟支付。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "模拟支付")
    @PostMapping("/order/pay/{orderId}")
    public Result<Void> mockPay(@PathVariable("orderId") String orderIdStr) {
        // 使用String接收避免前端大整数精度损失，然后转换为Long
        Long orderId;
        try {
            orderId = Long.parseLong(orderIdStr);
        } catch (NumberFormatException e) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "订单ID格式错误");
        }
        tradeService.mockPay(orderId);
        return Result.ok(null);
    }

    /**
     * 查询我的授权令牌。
     * 这是控制器入口方法，负责解析请求参数并委托 Service 处理业务。
     */
    @Operation(summary = "查询我的授权令牌")
    @GetMapping("/licenses/me")
    public Result<Map<String, Object>> listMyLicenses(
            @RequestParam(value = "page", defaultValue = "1") Long page,
            @RequestParam(value = "pageSize", defaultValue = "20") Long pageSize) {
        // TODO: 实现分页查询
        List<LicenseToken> tokens = tradeService.listMyLicenses();
        Map<String, Object> result = new HashMap<>();
        result.put("list", tokens);
        result.put("total", tokens.size());
        return Result.ok(result);
    }
}
