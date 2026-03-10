package com.aipo.usermanagement.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * SecurityConfig - Cấu hình Spring Security
 *
 * Thiết lập:
 * - BCrypt password encoder (mã hóa mật khẩu an toàn)
 * - Phân quyền truy cập URL
 * - Login/Logout form
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    /**
     * Password Encoder dùng BCrypt (strength=10)
     * Bean này được inject vào UserServiceImpl để mã hóa mật khẩu
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }

    @Autowired
    private UserDetailsService userDetailsService;

    /**
     * Cấu hình Authentication: dùng DB UserDetails + BCrypt
     */
    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(userDetailsService)
            .passwordEncoder(passwordEncoder());
    }

    /**
     * Cấu hình phân quyền HTTP
     */
    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            // ---- Phân quyền URL ----
            .authorizeRequests()
                // Tài nguyên tĩnh: ai cũng truy cập được
                .antMatchers("/resources/**", "/uploads/**").permitAll()
                // Trang login: ai cũng truy cập được
                .antMatchers("/login", "/login-error").permitAll()
                // Tất cả URL còn lại: phải đăng nhập
                .anyRequest().authenticated()
            .and()

            // ---- Cấu hình form Login ----
            .formLogin()
                .loginPage("/login")                  // URL trang login tùy chỉnh
                .loginProcessingUrl("/login-process") // URL xử lý submit form login
                .defaultSuccessUrl("/users", true)    // Sau login thành công -> trang search user
                .failureUrl("/login?error=true")      // Login thất bại
                .usernameParameter("loginName")       // Tên field username trong form
                .passwordParameter("password")        // Tên field password trong form
                .permitAll()
            .and()

            // ---- Cấu hình Logout ----
            .logout()
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            .and()

            // ---- CSRF: bật theo mặc định, có thể tắt nếu dùng Ajax thuần ----
            // Nếu gặp lỗi 403 với Ajax POST, uncomment dòng dưới:
            // .csrf().disable()
            .csrf().ignoringAntMatchers("/users/ajax/**"); // Cho phép Ajax request không cần CSRF
    }
}
