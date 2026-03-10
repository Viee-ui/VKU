package com.aipo.usermanagement.config;

import org.springframework.security.web.context.AbstractSecurityWebApplicationInitializer;
import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

import jakarta.servlet.*;

/**
 * WebAppInitializer - Khởi tạo ứng dụng Web (thay thế web.xml)
 *
 * Spring tự động phát hiện class này (ServletContainerInitializer).
 * Đăng ký:
 *  - DispatcherServlet (Spring MVC)
 *  - Spring Security Filter
 *  - Character Encoding Filter (UTF-8)
 */
public class WebAppInitializer extends AbstractAnnotationConfigDispatcherServletInitializer {

    /**
     * Root Application Context - chứa các bean dùng chung (Service, Repository, JPA)
     */
    @Override
    protected Class<?>[] getRootConfigClasses() {
        return new Class<?>[]{ AppConfig.class, SecurityConfig.class };
    }

    /**
     * Servlet Application Context - chứa các bean của Spring MVC (Controller, View)
     */
    @Override
    protected Class<?>[] getServletConfigClasses() {
        return new Class<?>[]{ WebMvcConfig.class };
    }

    /**
     * Mapping DispatcherServlet xử lý tất cả request
     */
    @Override
    protected String[] getServletMappings() {
        return new String[]{ "/" };
    }

    /**
     * Thêm Filter xử lý encoding UTF-8 cho toàn bộ request
     * Giải quyết vấn đề ký tự tiếng Việt, tiếng Nhật bị lỗi
     */
    @Override
    protected Filter[] getServletFilters() {
        org.springframework.web.filter.CharacterEncodingFilter encodingFilter
                = new org.springframework.web.filter.CharacterEncodingFilter();
        encodingFilter.setEncoding("UTF-8");
        encodingFilter.setForceEncoding(true);
        return new Filter[]{ encodingFilter };
    }
}

/**
 * SecurityWebAppInitializer - Kích hoạt Spring Security Filter Chain
 * Class con của AbstractSecurityWebApplicationInitializer tự động
 * đăng ký springSecurityFilterChain vào Servlet Container.
 */
class SecurityWebAppInitializer extends AbstractSecurityWebApplicationInitializer {
    // Không cần thêm gì, Spring Security tự cấu hình
}
