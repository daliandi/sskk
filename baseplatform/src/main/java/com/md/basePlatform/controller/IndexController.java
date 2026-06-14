package com.md.basePlatform.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 首页重定向到无人机列表。
 */
@Controller
public class IndexController {

    /**
     * 根路径跳转到新的前后端分离前端页面。
     *
     * @return 重定向路径
     */
    @GetMapping("/")
    public String index() {
        return "redirect:/index.html";
    }
}
