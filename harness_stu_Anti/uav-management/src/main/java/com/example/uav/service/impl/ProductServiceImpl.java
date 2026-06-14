package com.example.uav.service.impl;

import com.example.uav.common.PageResult;
import com.example.uav.common.R;
import com.example.uav.domain.dto.ProductCreateRequest;
import com.example.uav.domain.dto.ProductDTO;
import com.example.uav.domain.dto.ProductUpdateRequest;
import com.example.uav.domain.entity.Product;
import com.example.uav.domain.query.ProductQuery;
import com.example.uav.exception.BusinessException;
import com.example.uav.mapper.ProductMapper;
import com.example.uav.service.ProductService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 商品服务实现类。
 */
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductMapper productMapper;

    @Override
    public R<Void> addProduct(ProductCreateRequest request) {
        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .stock(request.getStock())
                .category(request.getCategory())
                .build();
        productMapper.insert(product);
        return R.ok("商品添加成功", null);
    }

    @Override
    public R<Void> deleteProduct(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException(404, "商品不存在");
        }
        productMapper.deleteById(id);
        return R.ok("商品删除成功", null);
    }

    @Override
    public R<Void> updateProduct(ProductUpdateRequest request) {
        Product existing = productMapper.selectById(request.getId());
        if (existing == null) {
            throw new BusinessException(404, "商品不存在");
        }
        Product product = Product.builder()
                .id(request.getId())
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .stock(request.getStock())
                .category(request.getCategory())
                .status(request.getStatus())
                .build();
        productMapper.update(product);
        return R.ok("商品修改成功", null);
    }

    @Override
    public R<ProductDTO> getProductById(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException(404, "商品不存在");
        }
        return R.ok(convertToDTO(product));
    }

    @Override
    public R<PageResult<ProductDTO>> queryProducts(ProductQuery query) {
        PageHelper.startPage(query.getPageNum(), query.getPageSize());
        List<Product> list = productMapper.selectList(query);
        PageInfo<Product> pageInfo = new PageInfo<>(list);
        List<ProductDTO> dtoList = list.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        PageResult<ProductDTO> pageResult = PageResult.of(new PageInfo<>(dtoList));
        // 修正分页信息
        pageResult = new PageResult<ProductDTO>(
                pageInfo.getTotal(),
                dtoList,
                pageInfo.getPages(),
                pageInfo.getPageNum(),
                pageInfo.getPageSize()
        ) {
        };
        return R.ok(pageResult);
    }

    private ProductDTO convertToDTO(Product product) {
        return ProductDTO.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .stock(product.getStock())
                .category(product.getCategory())
                .status(product.getStatus())
                .createdAt(product.getCreatedAt())
                .build();
    }
}
