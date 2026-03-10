package com.aipo.usermanagement.service;

import com.aipo.usermanagement.dto.UserFormDto;
import com.aipo.usermanagement.dto.UserSearchResult;
import com.aipo.usermanagement.entity.*;

import java.util.List;

/**
 * UserService - Interface nghiệp vụ quản lý User
 */
public interface UserService {

    /** Lấy tất cả user kèm tên phòng ban (dùng UserSearchResult DTO) */
    List<UserSearchResult> findAllUsers();

    /** Tìm user entity theo ID */
    TurbineUser findById(Integer userId);

    /** Tìm user theo login_name */
    TurbineUser findByLoginName(String loginName);

    /** Tìm kiếm user theo keyword (login_name hoặc tên) */
    List<UserSearchResult> searchUsers(String keyword);

    /** Tìm user theo phòng ban (post_id) */
    List<UserSearchResult> findUsersByPost(Integer postId);

    /** Tạo user mới từ form DTO */
    TurbineUser createUser(UserFormDto dto);

    /** Cập nhật thông tin user */
    TurbineUser updateUser(UserFormDto dto);

    /** Xóa nhiều user (nút Remove) */
    void deleteUsers(List<Integer> userIds);

    /** Enable nhiều user (disabled = 'F') */
    void enableUsers(List<Integer> userIds);

    /** Disable nhiều user (disabled = 'T') */
    void disableUsers(List<Integer> userIds);

    /** Kiểm tra login_name đã tồn tại chưa */
    boolean isLoginNameExists(String loginName);

    /** Lấy danh sách phòng ban (cho dropdown Department) */
    List<EipMPost> findAllPosts();

    /** Lấy danh sách chức vụ (cho combobox Position) */
    List<EipMPosition> findAllPositions();

    /**
     * Lấy ảnh đại diện của user dưới dạng byte[]
     * Dùng cho endpoint /users/{id}/photo (stream ảnh từ BLOB)
     */
    byte[] getUserPhoto(Integer userId);
}
