package com.example.uav.controller;

import com.example.uav.common.PageResult;
import com.example.uav.common.R;
import com.example.uav.domain.dto.ProductCreateRequest;
import com.example.uav.domain.dto.ProductDTO;
import com.example.uav.domain.dto.ProductUpdateRequest;
import com.example.uav.domain.query.ProductQuery;
import com.example.uav.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 商品管理 RESTful 控制器。
 * 基于 RESTful 规范开发商品增删改查接口。
 */
@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    /**
     * 新增商品。
     * POST /products/add
     */
    @PostMapping("/add")
    public R<Void> add(@Valid @RequestBody ProductCreateRequest request) {
        return productService.addProduct(request);
    }

    /**
     * 删除商品。
     * POST /products/delete/{id}
     */
    @PostMapping("/delete/{id}")
    public R<Void> delete(@PathVariable Long id) {
        return productService.deleteProduct(id);
    }

    /**
     * 修改商品。
     * POST /products/update
     */
    @PostMapping("/update")
    public R<Void> update(@Valid @RequestBody ProductUpdateRequest request) {
        return productService.updateProduct(request);
    }

    /**
     * 根据 ID 查询商品详情。
     * GET /products/query/{id}
     */
    @GetMapping("/query/{id}")
    public R<ProductDTO> getById(@PathVariable Long id) {
        return productService.getProductById(id);
    }

    /**
     * 分页查询商品列表。
     * GET /products/query
     */
    @GetMapping("/query")
    public R<PageResult<ProductDTO>> query(ProductQuery query) {
        return productService.queryProducts(query);
    }
}
