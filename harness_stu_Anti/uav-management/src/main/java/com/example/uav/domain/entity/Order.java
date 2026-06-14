package com.example.uav.domain.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

/**
 * 订单实体，对应数据库表 t_order。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {

    /** 主键 */
    private Long id;

    /** 订单编号 */
    private String orderNo;

    /** 用户名 */
    private String username;

    /** 总价 */
    private Double totalPrice;

    /** 订单状态：0-待支付，1-已支付，2-已发货，3-已完成，4-已取消 */
    private Integer status;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 逻辑删除：0-正常，1-已删除 */
    private Integer deleted;
}
