package com.md.basePlatform.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 首页控制器（前后端不分离版本）
 * 直接跳转到Thymeleaf模板渲染的无人机列表页面
 */
@Controller
public class IndexController {

    /**
     * 根路径直接跳转到无人机列表页面（Thymeleaf模板）
     *
     * @return 无人机列表页面视图名
     */
    @GetMapping("/")
    public String index() {
        return "drones/list";
    }
}
