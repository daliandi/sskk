package com.example.uav.domain.dto;

import lombok.Data;
import lombok.Builder;

import java.time.LocalDateTime;

/**
 * 商品信息 DTO。
 */
@Data
@Builder
public class ProductDTO {

    private Long id;
    private String name;
    private String description;
    private Double price;
    private Integer stock;
    private String category;
    private Integer status;
    private LocalDateTime createdAt;
}
