package com.md.basePlatform.config;

import org.apache.shiro.mgt.SecurityManager;
import org.apache.shiro.realm.Realm;
import org.apache.shiro.realm.SimpleAccountRealm;
import org.apache.shiro.spring.web.ShiroFilterFactoryBean;
import org.apache.shiro.web.filter.InvalidRequestFilter;
import org.apache.shiro.web.filter.mgt.DefaultFilter;
import org.apache.shiro.web.mgt.DefaultWebSecurityManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.servlet.Filter;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Apache Shiro 最小可用配置：演示环境全匿名；后续可接入 Realm/JWT 等。
 */
@Configuration
public class ShiroConfig {

    /**
     * 占位 Realm（匿名链路不触发认证，但 SecurityManager 需要 Realm 实例）。
     *
     * @return Realm
     */
    @Bean
    public Realm realm() {
        return new SimpleAccountRealm();
    }

    /**
     * Web SecurityManager。
     *
     * @param realm Realm
     * @return SecurityManager
     */
    @Bean
    public SecurityManager securityManager(Realm realm) {
        DefaultWebSecurityManager manager = new DefaultWebSecurityManager();
        manager.setRealm(realm);
        return manager;
    }

    /**
     * Shiro 过滤器链：默认全部匿名放行。
     *
     * @param securityManager 安全管理器
     * @return ShiroFilterFactoryBean
     */
    @Bean
    public ShiroFilterFactoryBean shiroFilterFactoryBean(SecurityManager securityManager) {
        ShiroFilterFactoryBean factoryBean = new ShiroFilterFactoryBean();
        factoryBean.setSecurityManager(securityManager);

        // Shiro 1.6+ 默认注册 InvalidRequestFilter，易对合法请求返回 400 Invalid request（分号、非 ASCII 路径等）
        InvalidRequestFilter invalidRequestFilter = new InvalidRequestFilter();
        invalidRequestFilter.setBlockSemicolon(false);
        invalidRequestFilter.setBlockBackslash(false);
        invalidRequestFilter.setBlockNonAscii(false);
        Map<String, Filter> filters = new LinkedHashMap<>();
        filters.put(DefaultFilter.invalidRequest.name(), invalidRequestFilter);
        factoryBean.setFilters(filters);

        Map<String, String> chain = new LinkedHashMap<>();
        chain.put("/**", "anon");
        factoryBean.setFilterChainDefinitionMap(chain);
        return factoryBean;
    }
}
