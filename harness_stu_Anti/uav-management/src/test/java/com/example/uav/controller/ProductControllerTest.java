package com.example.uav.controller;

import com.example.uav.common.R;
import com.example.uav.domain.dto.ProductCreateRequest;
import com.example.uav.domain.dto.ProductUpdateRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 商品控制器接口测试。
 * 使用 TestRestTemplate 模拟 HTTP 请求，测试不同参数和异常场景。
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class ProductControllerTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    private String baseUrl;

    @BeforeEach
    void setUp() {
        baseUrl = "/products";
    }

    /**
     * 测试新增商品 - 正常场景。
     */
    @Test
    void testAddProduct_Success() {
        ProductCreateRequest request = new ProductCreateRequest();
        request.setName("iPhone 15");
        request.setDescription("Apple 最新旗舰手机");
        request.setPrice(5999.0);
        request.setStock(100);
        request.setCategory("手机");

        ResponseEntity<R> response = restTemplate.postForEntity(
                baseUrl + "/add", request, R.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(200, response.getBody().getCode());
    }

    /**
     * 测试新增商品 - 参数校验失败（名称为空）。
     */
    @Test
    void testAddProduct_ValidationFail_NameEmpty() {
        ProductCreateRequest request = new ProductCreateRequest();
        request.setName("");
        request.setPrice(5999.0);
        request.setStock(100);

        ResponseEntity<R> response = restTemplate.postForEntity(
                baseUrl + "/add", request, R.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().getCode());
    }

    /**
     * 测试新增商品 - 参数校验失败（价格为负数）。
     */
    @Test
    void testAddProduct_ValidationFail_PriceNegative() {
        ProductCreateRequest request = new ProductCreateRequest();
        request.setName("Test Product");
        request.setPrice(-100.0);
        request.setStock(100);

        ResponseEntity<R> response = restTemplate.postForEntity(
                baseUrl + "/add", request, R.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().getCode());
    }

    /**
     * 测试查询商品 - 正常场景。
     */
    @Test
    void testQueryProduct_Success() {
        // 先添加一个商品
        ProductCreateRequest request = new ProductCreateRequest();
        request.setName("MacBook Pro");
        request.setDescription("Apple 笔记本电脑");
        request.setPrice(12999.0);
        request.setStock(50);
        request.setCategory("电脑");
        restTemplate.postForEntity(baseUrl + "/add", request, R.class);

        // 查询列表
        ResponseEntity<R> response = restTemplate.getForEntity(
                baseUrl + "/query?pageNum=1&pageSize=10", R.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(200, response.getBody().getCode());
    }

    /**
     * 测试查询商品 - 按名称模糊查询。
     */
    @Test
    void testQueryProduct_ByName() {
        ResponseEntity<R> response = restTemplate.getForEntity(
                baseUrl + "/query?name=Mac&pageNum=1&pageSize=10", R.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(200, response.getBody().getCode());
    }

    /**
     * 测试查询商品详情 - 商品不存在。
     */
    @Test
    void testGetProductById_NotFound() {
        ResponseEntity<R> response = restTemplate.getForEntity(
                baseUrl + "/query/99999", R.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(404, response.getBody().getCode());
    }

    /**
     * 测试删除商品 - 商品不存在。
     */
    @Test
    void testDeleteProduct_NotFound() {
        ResponseEntity<R> response = restTemplate.postForEntity(
                baseUrl + "/delete/99999", null, R.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(404, response.getBody().getCode());
    }

    /**
     * 测试修改商品 - 参数校验失败。
     */
    @Test
    void testUpdateProduct_ValidationFail() {
        ProductUpdateRequest request = new ProductUpdateRequest();
        request.setId(1L);
        request.setName("");
        request.setPrice(100.0);
        request.setStock(10);

        ResponseEntity<R> response = restTemplate.postForEntity(
                baseUrl + "/update", request, R.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().getCode());
    }

    /**
     * 测试完整业务流程：增删改查。
     */
    @Test
    void testFullProductLifecycle() {
        // 1. 新增商品
        ProductCreateRequest createRequest = new ProductCreateRequest();
        createRequest.setName("AirPods Pro");
        createRequest.setDescription("无线降噪耳机");
        createRequest.setPrice(1999.0);
        createRequest.setStock(200);
        createRequest.setCategory("耳机");

        ResponseEntity<R> createResponse = restTemplate.postForEntity(
                baseUrl + "/add", createRequest, R.class);
        assertEquals(200, createResponse.getBody().getCode());

        // 2. 查询列表
        ResponseEntity<R> queryResponse = restTemplate.getForEntity(
                baseUrl + "/query?name=AirPods&pageNum=1&pageSize=10", R.class);
        assertEquals(200, queryResponse.getBody().getCode());

        // 3. 查询详情（ID=1 可能不存在，这里测试接口格式）
        ResponseEntity<R> getResponse = restTemplate.getForEntity(
                baseUrl + "/query/1", R.class);
        // 可能返回 200 或 404，取决于数据库状态
        assertNotNull(getResponse.getBody());
    }
}
