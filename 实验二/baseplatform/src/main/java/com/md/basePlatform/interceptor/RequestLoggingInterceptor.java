package com.md.basePlatform.interceptor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 请求日志拦截器：输出方法与 URI（含 QueryString）。
 */
@Component
public class RequestLoggingInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(RequestLoggingInterceptor.class);

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request,
                             @NonNull HttpServletResponse response,
                             @NonNull Object handler) {
        String qs = request.getQueryString();
        String uri = request.getRequestURI();
        if (qs != null && !qs.isEmpty()) {
            uri = uri + "?" + qs;
        }
        log.info("[HTTP] {} {} | remote={} | contentType={} | userAgent={}",
                request.getMethod(), uri, request.getRemoteAddr(),
                request.getContentType(), request.getHeader("User-Agent"));
        return true;
    }
}
