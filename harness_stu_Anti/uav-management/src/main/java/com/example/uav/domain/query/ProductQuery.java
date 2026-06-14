package com.example.uav.domain.query;

import lombok.Data;

/**
 * 商品查询条件。
 */
@Data
public class ProductQuery {

    /** 商品名称（模糊查询） */
    private String name;

    /** 商品分类 */
    private String category;

    /** 最低价格 */
    private Double minPrice;

    /** 最高价格 */
    private Double maxPrice;

    /** 页码 */
    private Integer pageNum = 1;

    /** 每页条数 */
    private Integer pageSize = 10;
}
