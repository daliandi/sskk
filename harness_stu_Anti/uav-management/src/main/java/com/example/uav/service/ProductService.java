package com.example.uav.service;

import com.example.uav.common.PageResult;
import com.example.uav.common.R;
import com.example.uav.domain.dto.ProductCreateRequest;
import com.example.uav.domain.dto.ProductDTO;
import com.example.uav.domain.dto.ProductUpdateRequest;
import com.example.uav.domain.query.ProductQuery;

/**
 * 商品服务接口。
 */
public interface ProductService {

    /**
     * 新增商品。
     */
    R<Void> addProduct(ProductCreateRequest request);

    /**
     * 删除商品。
     */
    R<Void> deleteProduct(Long id);

    /**
     * 修改商品。
     */
    R<Void> updateProduct(ProductUpdateRequest request);

    /**
     * 根据 ID 查询商品。
     */
    R<ProductDTO> getProductById(Long id);

    /**
     * 分页查询商品列表。
     */
    R<PageResult<ProductDTO>> queryProducts(ProductQuery query);
}
