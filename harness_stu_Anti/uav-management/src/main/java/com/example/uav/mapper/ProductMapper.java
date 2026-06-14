package com.example.uav.mapper;

import com.example.uav.domain.entity.Product;
import com.example.uav.domain.query.ProductQuery;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 商品数据访问层。
 */
public interface ProductMapper {

    /**
     * 新增商品。
     */
    int insert(Product product);

    /**
     * 根据 ID 查询商品。
     */
    Product selectById(@Param("id") Long id);

    /**
     * 分页查询商品列表。
     */
    List<Product> selectList(ProductQuery query);

    /**
     * 更新商品。
     */
    int update(Product product);

    /**
     * 逻辑删除商品。
     */
    int deleteById(@Param("id") Long id);
}
