package com.example.uav.service;

import com.example.uav.common.R;
import com.example.uav.domain.entity.Order;

import java.util.List;
import java.util.Map;

/**
 * 订单服务接口，提供订单创建和查询功能。
 */
public interface OrderService {

    /**
     * 创建订单。
     *
     * @param username 用户名
     * @param items    购物车商品列表（包含 productId, quantity, price）
     * @return 操作结果
     */
    R<Void> createOrder(String username, List<Map<String, Object>> items);

    /**
     * 根据用户名查询订单列表。
     *
     * @param username 用户名
     * @return 订单列表
     */
    R<List<Order>> getOrdersByUsername(String username);
}
