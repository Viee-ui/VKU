package com.aipo.usermanagement.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * HomeController - Điều hướng trang chủ và các trang hệ thống
 */
@Controller
public class HomeController {

    /** Trang Index (/) -> chuyển về /users */
    @GetMapping("/")
    public String index() {
        return "redirect:/users";
    }

    /** Trang Index trực tiếp */
    @GetMapping("/index")
    public String indexPage() {
        return "index"; // -> /WEB-INF/views/index.jsp
    }

    /** Trang Login */
    @GetMapping("/login")
    public String login() {
        return "login"; // -> /WEB-INF/views/login.jsp
    }
}
