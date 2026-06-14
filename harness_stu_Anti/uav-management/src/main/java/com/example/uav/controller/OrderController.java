package com.example.uav.controller;

import com.example.uav.common.R;
import com.example.uav.domain.entity.Order;
import com.example.uav.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * 订单控制器，提供订单创建和查询接口。
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /**
     * 创建订单。
     *
     * @param params  请求体，包含 items 列表
     * @param request HTTP 请求（用于获取当前用户名）
     * @return 操作结果
     */
    @PostMapping("/create")
    public R<Void> createOrder(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        String username = (String) request.getAttribute("currentUsername");
        if (username == null) {
            return R.fail(401, "请先登录");
        }
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> items = (List<Map<String, Object>>) params.get("items");
        return orderService.createOrder(username, items);
    }

    /**
     * 查询当前用户的订单列表。
     *
     * @param request HTTP 请求（用于获取当前用户名）
     * @return 订单列表
     */
    @GetMapping("/list")
    public R<List<Order>> listOrders(HttpServletRequest request) {
        String username = (String) request.getAttribute("currentUsername");
        if (username == null) {
            return R.fail(401, "请先登录");
        }
        return orderService.getOrdersByUsername(username);
    }
}
