package com.aipo.usermanagement.config;

import org.springframework.context.annotation.*;
import org.springframework.web.multipart.support.StandardServletMultipartResolver;
import org.springframework.web.servlet.config.annotation.*;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

/**
 * WebMvcConfig - Cấu hình Spring MVC
 *
 * Thiết lập View Resolver, Static Resources, Multipart (upload ảnh),
 * Interceptors và các cấu hình MVC khác.
 */
@Configuration
@EnableWebMvc
@ComponentScan(basePackages = "com.aipo.usermanagement.controller")
public class WebMvcConfig implements WebMvcConfigurer {

    /**
     * View Resolver - Map tên view sang file JSP
     * Ví dụ: "user/search" -> /WEB-INF/views/user/search.jsp
     */
    @Bean
    public InternalResourceViewResolver viewResolver() {
        InternalResourceViewResolver resolver = new InternalResourceViewResolver();
        resolver.setPrefix("/WEB-INF/views/");
        resolver.setSuffix(".jsp");
        resolver.setOrder(1);
        return resolver;
    }

    /**
     * Phục vụ tài nguyên tĩnh: CSS, JS, Images
     * URL: /resources/** -> /webapp/resources/
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/resources/**")
                .addResourceLocations("/resources/");
        // Phục vụ ảnh upload từ thư mục bên ngoài webapp
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:/uploads/aipo/");
    }

    /**
     * Multipart Resolver - Xử lý upload file ảnh
     * Giới hạn: 5MB mỗi file, 10MB tổng request
     */
    @Bean
    public StandardServletMultipartResolver multipartResolver() {
        return new StandardServletMultipartResolver();
    }

    /**
     * Thêm Interceptor kiểm tra đăng nhập (đơn giản)
     * Spring Security sẽ xử lý phần lớn việc này, interceptor chỉ bổ sung thêm
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new LoggingInterceptor())
                .addPathPatterns("/**")
                .excludePathPatterns("/resources/**", "/uploads/**");
    }

    /**
     * Bật tính năng xử lý @Valid annotation trong controller
     */
    @Override
    public void configureDefaultServletHandling(DefaultServletHandlerConfigurer configurer) {
        configurer.enable();
    }
}
