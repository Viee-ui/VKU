package com.aipo.usermanagement.service.impl;

import com.aipo.usermanagement.dto.UserFormDto;
import com.aipo.usermanagement.dto.UserSearchResult;
import com.aipo.usermanagement.entity.*;
import com.aipo.usermanagement.repository.*;
import com.aipo.usermanagement.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * UserServiceImpl - Triển khai nghiệp vụ quản lý User
 *
 * Các điểm quan trọng phải xử lý theo schema thực tế:
 *
 *  1. user_id KHÔNG auto_increment:
 *     -> nextUserId() = MAX(user_id) + 1
 *
 *  2. photo là BLOB (byte[]):
 *     -> Đọc byte từ MultipartFile, lưu thẳng vào DB
 *     -> Khi hiển thị, stream qua /users/{id}/photo endpoint
 *
 *  3. Không có post_id trong turbine_user:
 *     -> Lưu company_id theo post được chọn
 *     -> Dùng native query JOIN để lấy post_name khi hiển thị
 *
 *  4. Không có is_admin:
 *     -> Quyền admin quản lý qua turbine_group_member (ngoài scope)
 *     -> Với assignment: ghi vào confirm_value = "ADMIN" làm workaround đơn giản
 */
@Service
@Transactional
public class UserServiceImpl implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserRepository     userRepository;
    private final PostRepository     postRepository;
    private final PositionRepository positionRepository;
    private final PasswordEncoder    passwordEncoder;

    @Autowired
    public UserServiceImpl(UserRepository userRepository,
                           PostRepository postRepository,
                           PositionRepository positionRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository     = userRepository;
        this.postRepository     = postRepository;
        this.positionRepository = positionRepository;
        this.passwordEncoder    = passwordEncoder;
    }

    // ================================================================
    // READ
    // ================================================================

    @Override
    @Transactional(readOnly = true)
    public List<UserSearchResult> findAllUsers() {
        log.debug("Fetching all users with post info");
        List<Object[]> rows = userRepository.findAllWithPostInfo();
        return rows.stream()
                   .map(UserSearchResult::new)
                   .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public TurbineUser findById(Integer userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));
    }

    @Override
    @Transactional(readOnly = true)
    public TurbineUser findByLoginName(String loginName) {
        return userRepository.findByLoginName(loginName).orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserSearchResult> searchUsers(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return findAllUsers();
        }
        // Tìm bằng keyword, rồi map sang UserSearchResult
        // (đơn giản: lấy all rồi filter; production dùng native query)
        List<TurbineUser> users = userRepository.searchByKeyword(keyword.trim());
        return toSearchResults(users);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserSearchResult> findUsersByPost(Integer postId) {
        // Tìm post để lấy company_id, rồi lọc user theo company_id
        EipMPost post = postRepository.findById(postId).orElse(null);
        if (post == null) return Collections.emptyList();

        List<TurbineUser> users = userRepository.findByCompanyId(
                post.getCompany().getCompanyId());
        // Gắn post vào mỗi user
        users.forEach(u -> u.setPost(post));
        return toSearchResults(users);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isLoginNameExists(String loginName) {
        return userRepository.existsByLoginName(loginName);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EipMPost> findAllPosts() {
        return postRepository.findAllByOrderByPostNameAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EipMPosition> findAllPositions() {
        return positionRepository.findAllByOrderBySortAscPositionNameAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] getUserPhoto(Integer userId) {
        TurbineUser user = findById(userId);
        return user.getPhoto(); // Trả BLOB bytes để Controller stream ra response
    }

    // ================================================================
    // WRITE
    // ================================================================

    @Override
    public TurbineUser createUser(UserFormDto dto) {
        log.info("Creating user: {}", dto.getLoginName());

        if (userRepository.existsByLoginName(dto.getLoginName())) {
            throw new RuntimeException("Login name '" + dto.getLoginName() + "' already exists");
        }

        TurbineUser user = new TurbineUser();

        // ---- Sinh user_id thủ công (schema không có AUTO_INCREMENT) ----
        Integer nextId = userRepository.findMaxUserId() + 1;
        user.setUserId(nextId);
        log.debug("Generated user_id: {}", nextId);

        // ---- Map DTO -> Entity ----
        mapDtoToEntity(dto, user);

        // ---- Mã hóa mật khẩu BCrypt ----
        user.setPasswordValue(passwordEncoder.encode(dto.getPassword()));
        user.setPasswordChanged(new Date());

        // ---- Xử lý ảnh BLOB ----
        if (dto.getPhoto() != null && !dto.getPhoto().isEmpty()) {
            byte[] photoBytes = readPhotoBytes(dto.getPhoto());
            user.setPhoto(photoBytes);
            user.setHasPhoto("T");
            user.setPhotoModified(new Date());
        }

        TurbineUser saved = userRepository.save(user);
        log.info("User created: id={}, loginName={}", saved.getUserId(), saved.getLoginName());
        return saved;
    }

    @Override
    public TurbineUser updateUser(UserFormDto dto) {
        log.info("Updating user id: {}", dto.getUserId());

        TurbineUser user = findById(dto.getUserId());
        mapDtoToEntity(dto, user);

        // Chỉ đổi mật khẩu nếu user nhập mới
        if (dto.getPassword() != null && !dto.getPassword().trim().isEmpty()) {
            user.setPasswordValue(passwordEncoder.encode(dto.getPassword()));
            user.setPasswordChanged(new Date());
        }

        // Cập nhật ảnh nếu có chọn file mới
        if (dto.getPhoto() != null && !dto.getPhoto().isEmpty()) {
            byte[] photoBytes = readPhotoBytes(dto.getPhoto());
            user.setPhoto(photoBytes);
            user.setHasPhoto("T");
            user.setPhotoModified(new Date());
        }

        return userRepository.save(user);
    }

    @Override
    public void deleteUsers(List<Integer> userIds) {
        if (userIds == null || userIds.isEmpty()) return;
        log.info("Deleting {} users", userIds.size());
        userRepository.deleteByUserIds(userIds);
    }

    @Override
    public void enableUsers(List<Integer> userIds) {
        if (userIds == null || userIds.isEmpty()) return;
        log.info("Enabling {} users", userIds.size());
        userRepository.updateDisabledStatus(userIds, "F");
    }

    @Override
    public void disableUsers(List<Integer> userIds) {
        if (userIds == null || userIds.isEmpty()) return;
        log.info("Disabling {} users", userIds.size());
        userRepository.updateDisabledStatus(userIds, "T");
    }

    // ================================================================
    // Private Helpers
    // ================================================================

    /**
     * Map UserFormDto sang TurbineUser entity
     * Tách riêng để dùng lại cho cả create và update
     */
    private void mapDtoToEntity(UserFormDto dto, TurbineUser user) {
        user.setLoginName(dto.getLoginName());
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setFirstNameKana(dto.getFirstNameKana());
        user.setLastNameKana(dto.getLastNameKana());
        user.setEmail(dto.getEmail());
        user.setOutTelephone(dto.getOutTelephone());
        user.setInTelephone(dto.getInTelephone());
        user.setCellularPhone(dto.getCellularPhone());
        user.setCellularMail(dto.getCellularMail());

        // Set position_id
        user.setPositionId(dto.getPositionId());

        // Set company_id lấy từ post được chọn
        // (turbine_user không có post_id, chỉ có company_id)
        if (dto.getPostId() != null) {
            postRepository.findById(dto.getPostId()).ifPresent(post -> {
                if (post.getCompany() != null) {
                    user.setCompanyId(post.getCompany().getCompanyId());
                }
            });
        }

        // is_admin workaround: dùng confirm_value = "ADMIN" | null
        // (schema không có cột is_admin)
        user.setConfirmValue(dto.isAdmin() ? "ADMIN" : null);
    }

    /**
     * Đọc bytes từ MultipartFile để lưu BLOB
     */
    private byte[] readPhotoBytes(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException e) {
            log.error("Cannot read photo bytes: {}", e.getMessage());
            throw new RuntimeException("Cannot read uploaded photo", e);
        }
    }

    /**
     * Chuyển List<TurbineUser> sang List<UserSearchResult>
     * Dùng khi đã có @Transient post được set sẵn
     */
    private List<UserSearchResult> toSearchResults(List<TurbineUser> users) {
        return users.stream().map(u -> {
            // Tạo Object[] giả theo đúng thứ tự native query
            Object[] row = new Object[13];
            row[0]  = u.getUserId();
            row[1]  = u.getLoginName();
            row[2]  = u.getFirstName();
            row[3]  = u.getLastName();
            row[4]  = u.getEmail();
            row[5]  = u.getDisabled();
            row[6]  = u.getPositionId();
            row[7]  = u.getCompanyId();
            row[8]  = u.getHasPhoto();
            row[9]  = u.getCreated();
            row[10] = u.getModified();
            row[11] = u.getPost() != null ? u.getPost().getPostId()   : null;
            row[12] = u.getPost() != null ? u.getPost().getPostName() : null;
            return new UserSearchResult(row);
        }).collect(Collectors.toList());
    }
}
