package com.md.basePlatform.config;

import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * 为 Thymeleaf 页面注入公共模型属性（如当前激活的数据库 Profile）。
 */
@ControllerAdvice(basePackages = "com.md.basePlatform.controller")
public class ViewModelAdvice {

    private final Environment environment;

    public ViewModelAdvice(Environment environment) {
        this.environment = environment;
    }

    /**
     * 当前 Spring Profile 名称，供页面展示数据库类型（sqlite / mysql）。
     *
     * @return 激活的 profile，若无则返回 default
     */
    @ModelAttribute("activeDbProfile")
    public String activeDbProfile() {
        String[] profiles = environment.getActiveProfiles();
        if (profiles.length > 0) {
            return profiles[0];
        }
        return "default";
    }
}
