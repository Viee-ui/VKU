package com.aipo.usermanagement.repository;

import com.aipo.usermanagement.entity.TurbineUser;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * UserRepository - Spring Data JPA Repository cho TurbineUser
 *
 * Lưu ý quan trọng về schema thực tế:
 *  1. user_id KHÔNG auto_increment -> dùng nextUserId() để sinh ID
 *  2. Không có cột post_id trong turbine_user
 *     -> join user <-> post phải qua turbine_group_member (nếu có)
 *     -> Với assignment này: dùng native query JOIN qua company_id
 *        để lấy post_name, hoặc để Service xử lý sau khi query
 */
@Repository
public interface UserRepository extends JpaRepository<TurbineUser, Integer> {

    /** Tìm user theo login_name */
    Optional<TurbineUser> findByLoginName(String loginName);

    /** Kiểm tra login_name đã tồn tại chưa */
    boolean existsByLoginName(String loginName);

    /** Lấy tất cả user, sắp xếp theo login_name */
    List<TurbineUser> findAllByOrderByLoginNameAsc();

    /**
     * Lấy user_id lớn nhất hiện tại để sinh ID tiếp theo
     * Dùng thay cho AUTO_INCREMENT vì schema không có auto_increment
     */
    @Query("SELECT COALESCE(MAX(u.userId), 0) FROM TurbineUser u")
    Integer findMaxUserId();

    /**
     * Tìm kiếm user theo keyword (login_name hoặc họ tên)
     */
    @Query("SELECT u FROM TurbineUser u WHERE " +
           "LOWER(u.loginName) LIKE LOWER(CONCAT('%', :kw, '%')) OR " +
           "LOWER(u.firstName) LIKE LOWER(CONCAT('%', :kw, '%')) OR " +
           "LOWER(u.lastName)  LIKE LOWER(CONCAT('%', :kw, '%'))")
    List<TurbineUser> searchByKeyword(@Param("kw") String keyword);

    /**
     * Tìm user theo company_id (dùng khi lọc theo công ty/phòng ban)
     */
    @Query("SELECT u FROM TurbineUser u WHERE u.companyId = :companyId " +
           "ORDER BY u.loginName ASC")
    List<TurbineUser> findByCompanyId(@Param("companyId") Integer companyId);

    /**
     * Tìm user theo position_id
     */
    List<TurbineUser> findByPositionId(Integer positionId);

    /**
     * Cập nhật trạng thái disabled của nhiều user cùng lúc
     * Dùng cho nút Enable / Disable trong Search page
     */
    @Modifying
    @Query("UPDATE TurbineUser u SET u.disabled = :status WHERE u.userId IN :ids")
    int updateDisabledStatus(@Param("ids") List<Integer> ids,
                             @Param("status") String status);

    /**
     * Xóa nhiều user theo danh sách ID
     * Dùng cho nút Remove trong Search page
     */
    @Modifying
    @Query("DELETE FROM TurbineUser u WHERE u.userId IN :ids")
    int deleteByUserIds(@Param("ids") List<Integer> ids);

    /**
     * Native query: Lấy danh sách user kèm tên phòng ban
     * Vì turbine_user không có post_id, join qua:
     *   turbine_user.company_id -> eip_m_post.company_id
     * (lấy phòng ban đầu tiên của công ty - đơn giản hoá cho assignment)
     *
     * Trong hệ thống thực tế sẽ join qua turbine_group_member.
     */
    @Query(value =
        "SELECT u.user_id, u.login_name, u.first_name, u.last_name, " +
        "       u.email, u.disabled, u.position_id, u.company_id, " +
        "       u.has_photo, u.created, u.modified, " +
        "       p.post_id, p.post_name " +
        "FROM turbine_user u " +
        "LEFT JOIN eip_m_post p ON u.company_id = p.company_id " +
        "ORDER BY u.login_name ASC",
        nativeQuery = true)
    List<Object[]> findAllWithPostInfo();
}
