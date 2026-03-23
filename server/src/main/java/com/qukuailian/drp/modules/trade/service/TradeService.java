package com.qukuailian.drp.modules.trade.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qukuailian.drp.modules.trade.entity.CartItem;
import com.qukuailian.drp.modules.trade.entity.LicenseToken;
import com.qukuailian.drp.modules.trade.entity.TradeOrder;
import java.util.List;

/**
 * TradeService 服务接口。
 * 定义该模块对外暴露的核心业务能力，便于控制器依赖抽象、实现类专注具体逻辑。
 */
public interface TradeService extends IService<TradeOrder> {
    
    // 购物车
    void addToCart(Long workId, Integer quantity);
    List<com.qukuailian.drp.modules.trade.dto.CartItemVO> listMyCart();
    void removeFromCart(Long cartItemId);
    
    // 订单
    TradeOrder createOrder(List<Long> cartItemIds);
    com.qukuailian.drp.modules.trade.dto.OrderVO getOrderById(Long orderId);
    List<com.qukuailian.drp.modules.trade.dto.OrderVO> listMyOrders();
    void mockPay(Long orderId);
    
    // 授权条款签署
    void signLicenseTerms(Long orderId, String termsVersion, String licenseScope);
    boolean hasSignedLicenseTerms(Long orderId);
    
    // 授权令牌查询
    List<LicenseToken> listMyLicenses();
}
