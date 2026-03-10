package com.aipo.usermanagement.controller;

import com.aipo.usermanagement.dto.UserFormDto;
import com.aipo.usermanagement.dto.UserSearchResult;
import com.aipo.usermanagement.entity.*;
import com.aipo.usermanagement.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.validation.Valid;
import java.util.*;

/**
 * UserController - Xử lý các request quản lý người dùng
 *
 * URL Mapping:
 *   GET  /users               -> Search User page
 *   GET  /users/add-form      -> Form Add User
 *   POST /users/add           -> Lưu user mới
 *   POST /users/remove        -> Xóa user đã chọn
 *   POST /users/enable        -> Enable user đã chọn
 *   POST /users/disable       -> Disable user đã chọn
 *   GET  /users/{id}/photo    -> Stream ảnh BLOB ra trình duyệt
 *   GET  /users/ajax/search   -> Tìm kiếm (JSON)
 *   GET  /users/ajax/check-login -> Kiểm tra login name (JSON)
 */
@Controller
@RequestMapping("/users")
public class UserController {

    private static final Logger log = LoggerFactory.getLogger(UserController.class);

    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    // ====================================================================
    // SEARCH USER PAGE
    // ====================================================================

    /**
     * Hiển thị Search User page
     * Hỗ trợ lọc: keyword (tìm kiếm tự do), postId (theo phòng ban)
     */
    @GetMapping
    public String searchUsers(@RequestParam(required = false) String keyword,
                              @RequestParam(required = false) Integer postId,
                              Model model) {

        List<UserSearchResult> users;

        if (postId != null) {
            users = userService.findUsersByPost(postId);
        } else if (keyword != null && !keyword.trim().isEmpty()) {
            users = userService.searchUsers(keyword);
        } else {
            users = userService.findAllUsers();
        }

        model.addAttribute("users",     users);
        model.addAttribute("posts",     userService.findAllPosts());
        model.addAttribute("positions", userService.findAllPositions());
        model.addAttribute("keyword",   keyword);
        model.addAttribute("postId",    postId);
        model.addAttribute("userForm",  new UserFormDto()); // Form cho popup Add User

        return "user/search";
    }

    // ====================================================================
    // ADD USER
    // ====================================================================

    /**
     * Xử lý submit form Add User (POST)
     */
    @PostMapping("/add")
    public String addUser(@Valid @ModelAttribute("userForm") UserFormDto dto,
                          BindingResult bindingResult,
                          RedirectAttributes redirectAttrs,
                          Model model) {

        // Validate: password và confirm phải khớp
        if (dto.getPassword() != null && !dto.getPassword().equals(dto.getPasswordConfirm())) {
            bindingResult.rejectValue("passwordConfirm", "error.passwordMismatch",
                    "Password confirmation does not match");
        }

        // Validate: login name không được trùng
        if (!bindingResult.hasFieldErrors("loginName")
                && dto.getLoginName() != null
                && userService.isLoginNameExists(dto.getLoginName())) {
            bindingResult.rejectValue("loginName", "error.loginNameExists",
                    "Login name already exists");
        }

        // Có lỗi -> hiển thị lại với popup mở
        if (bindingResult.hasErrors()) {
            model.addAttribute("posts",     userService.findAllPosts());
            model.addAttribute("positions", userService.findAllPositions());
            model.addAttribute("users",     userService.findAllUsers());
            model.addAttribute("showModal", true);
            return "user/search";
        }

        try {
            userService.createUser(dto);
            redirectAttrs.addFlashAttribute("successMessage",
                    "User '" + dto.getLoginName() + "' created successfully!");
        } catch (Exception e) {
            log.error("Error creating user: {}", e.getMessage());
            redirectAttrs.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        }

        return "redirect:/users"; // PRG Pattern
    }

    // ====================================================================
    // BULK ACTIONS
    // ====================================================================

    /** Xóa user đã chọn */
    @PostMapping("/remove")
    public String removeUsers(@RequestParam(required = false) List<Integer> userIds,
                              RedirectAttributes ra) {
        if (userIds == null || userIds.isEmpty()) {
            ra.addFlashAttribute("warningMessage", "Please select at least one user.");
            return "redirect:/users";
        }
        try {
            userService.deleteUsers(userIds);
            ra.addFlashAttribute("successMessage", userIds.size() + " user(s) removed.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        }
        return "redirect:/users";
    }

    /** Enable user đã chọn */
    @PostMapping("/enable")
    public String enableUsers(@RequestParam(required = false) List<Integer> userIds,
                              RedirectAttributes ra) {
        if (userIds == null || userIds.isEmpty()) {
            ra.addFlashAttribute("warningMessage", "Please select at least one user.");
            return "redirect:/users";
        }
        userService.enableUsers(userIds);
        ra.addFlashAttribute("successMessage", userIds.size() + " user(s) enabled.");
        return "redirect:/users";
    }

    /** Disable user đã chọn */
    @PostMapping("/disable")
    public String disableUsers(@RequestParam(required = false) List<Integer> userIds,
                               RedirectAttributes ra) {
        if (userIds == null || userIds.isEmpty()) {
            ra.addFlashAttribute("warningMessage", "Please select at least one user.");
            return "redirect:/users";
        }
        userService.disableUsers(userIds);
        ra.addFlashAttribute("successMessage", userIds.size() + " user(s) disabled.");
        return "redirect:/users";
    }

    // ====================================================================
    // PHOTO ENDPOINT - Stream ảnh BLOB ra trình duyệt
    // ====================================================================

    /**
     * Stream ảnh đại diện của user từ BLOB ra HTTP response
     * URL: GET /users/{userId}/photo
     *
     * Cách dùng trong JSP:
     *   <img src="/users/123/photo" alt="Avatar"/>
     *
     * Trả về ảnh mặc định nếu user chưa có ảnh.
     */
    @GetMapping("/{userId}/photo")
    public ResponseEntity<byte[]> getUserPhoto(@PathVariable Integer userId) {
        try {
            byte[] photoBytes = userService.getUserPhoto(userId);
            if (photoBytes == null || photoBytes.length == 0) {
                // Trả 404 để browser dùng ảnh mặc định (onerror trong img tag)
                return ResponseEntity.notFound().build();
            }
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.IMAGE_JPEG); // Mặc định JPEG
            headers.setContentLength(photoBytes.length);
            // Cache 1 giờ để tránh reload mỗi request
            headers.setCacheControl(CacheControl.maxAge(3600, java.util.concurrent.TimeUnit.SECONDS));
            return new ResponseEntity<>(photoBytes, headers, HttpStatus.OK);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    // ====================================================================
    // AJAX ENDPOINTS
    // ====================================================================

    /**
     * Tìm kiếm user qua Ajax - trả JSON
     * URL: GET /users/ajax/search?keyword=...&postId=...
     */
    @GetMapping("/ajax/search")
    @ResponseBody
    public ResponseEntity<List<Map<String, Object>>> ajaxSearch(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer postId) {

        List<UserSearchResult> results;
        if (postId != null) {
            results = userService.findUsersByPost(postId);
        } else {
            results = userService.searchUsers(keyword);
        }

        // Map sang List<Map> để Jackson serialize thành JSON
        List<Map<String, Object>> json = new ArrayList<>();
        for (UserSearchResult r : results) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("userId",     r.getUserId());
            m.put("loginName",  r.getLoginName());
            m.put("fullName",   r.getFullName());
            m.put("department", r.getPostName());
            m.put("disabled",   r.getDisabled());
            m.put("hasPhoto",   r.getHasPhoto());
            json.add(m);
        }
        return ResponseEntity.ok(json);
    }

    /**
     * Kiểm tra login name tồn tại qua Ajax
     * URL: GET /users/ajax/check-login?loginName=...
     */
    @GetMapping("/ajax/check-login")
    @ResponseBody
    public ResponseEntity<Map<String, Boolean>> checkLoginName(@RequestParam String loginName) {
        Map<String, Boolean> result = new HashMap<>();
        result.put("exists", userService.isLoginNameExists(loginName));
        return ResponseEntity.ok(result);
    }
}
