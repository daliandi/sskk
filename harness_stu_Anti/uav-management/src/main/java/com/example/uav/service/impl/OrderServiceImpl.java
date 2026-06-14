package com.example.uav.service.impl;

import com.example.uav.common.R;
import com.example.uav.domain.entity.Order;
import com.example.uav.exception.BusinessException;
import com.example.uav.mapper.OrderMapper;
import com.example.uav.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 订单服务实现。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;

    /**
     * 创建订单。
     *
     * @param username 用户名
     * @param items    购物车商品列表
     * @return 操作结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public R<Void> createOrder(String username, List<Map<String, Object>> items) {
        if (items == null || items.isEmpty()) {
            throw new BusinessException(400, "购物车不能为空");
        }

        // 计算总价
        double totalPrice = 0.0;
        for (Map<String, Object> item : items) {
            Object priceObj = item.get("price");
            Object quantityObj = item.get("quantity");
            if (priceObj == null || quantityObj == null) {
                throw new BusinessException(400, "商品信息不完整");
            }
            double price = Double.parseDouble(priceObj.toString());
            int quantity = Integer.parseInt(quantityObj.toString());
            totalPrice += price * quantity;
        }

        // 生成订单编号
        String orderNo = generateOrderNo();

        Order order = Order.builder()
                .orderNo(orderNo)
                .username(username)
                .totalPrice(totalPrice)
                .status(0) // 待支付
                .createdAt(LocalDateTime.now())
                .build();

        orderMapper.insert(order);
        log.info("创建订单成功，orderNo={}, username={}, totalPrice={}", orderNo, username, totalPrice);
        return R.ok("下单成功", null);
    }

    /**
     * 根据用户名查询订单列表。
     *
     * @param username 用户名
     * @return 订单列表
     */
    @Override
    public R<List<Order>> getOrdersByUsername(String username) {
        List<Order> orders = orderMapper.selectByUsername(username);
        return R.ok(orders);
    }

    /**
     * 生成唯一订单编号。
     *
     * @return 订单编号（格式：yyyyMMddHHmmss + 8位UUID）
     */
    private String generateOrderNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        return timestamp + uuid;
    }
}
