package com.example.uav.domain.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

/**
 * 商品信息实体，对应数据库表 t_product。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    /** 主键 */
    private Long id;

    /** 商品名称 */
    private String name;

    /** 商品描述 */
    private String description;

    /** 商品价格 */
    private Double price;

    /** 商品库存 */
    private Integer stock;

    /** 商品分类 */
    private String category;

    /** 商品状态：1-上架，0-下架 */
    private Integer status;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;

    /** 逻辑删除：0-正常，1-已删除 */
    private Integer deleted;
}
