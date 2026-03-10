package com.aipo.usermanagement.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * LoggingInterceptor - Ghi log cho mỗi HTTP request
 *
 * Implements Spring HandlerInterceptor để:
 * - preHandle:  Log trước khi xử lý request
 * - postHandle: Log sau khi controller trả về
 * - afterCompletion: Log sau khi response được gửi
 */
public class LoggingInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(LoggingInterceptor.class);

    /** Chạy TRƯỚC khi controller xử lý request */
    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) {
        log.info("[REQUEST] {} {} | IP: {}",
                request.getMethod(),
                request.getRequestURI(),
                request.getRemoteAddr());
        return true; // true = tiếp tục xử lý, false = dừng lại
    }

    /** Chạy SAU khi controller xử lý, TRƯỚC khi render view */
    @Override
    public void postHandle(HttpServletRequest request,
                           HttpServletResponse response,
                           Object handler,
                           ModelAndView mav) {
        if (mav != null) {
            log.debug("[RESPONSE] View: {} | Status: {}", mav.getViewName(), response.getStatus());
        }
    }

    /** Chạy SAU khi response hoàn tất (kể cả khi có exception) */
    @Override
    public void afterCompletion(HttpServletRequest request,
                                HttpServletResponse response,
                                Object handler,
                                Exception ex) {
        if (ex != null) {
            log.error("[ERROR] URI: {} | Exception: {}", request.getRequestURI(), ex.getMessage());
        }
    }
}
