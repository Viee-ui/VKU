package com.aipo.usermanagement.repository;

import com.aipo.usermanagement.entity.EipMPost;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * PostRepository - Repository cho EipMPost (Phòng ban)
 *
 * Lưu ý: post_id KHÔNG auto_increment
 *  -> Dùng findMaxPostId() để sinh ID tiếp theo
 */
@Repository
public interface PostRepository extends JpaRepository<EipMPost, Integer> {

    /** Lấy tất cả phòng ban, sort theo tên */
    List<EipMPost> findAllByOrderByPostNameAsc();

    /** Lấy phòng ban theo công ty */
    List<EipMPost> findByCompanyCompanyIdOrderBySortAscPostNameAsc(Integer companyId);

    /** Lấy max post_id để sinh ID tiếp theo */
    @Query("SELECT COALESCE(MAX(p.postId), 0) FROM EipMPost p")
    Integer findMaxPostId();

    /** Tìm phòng ban theo group_name (để liên kết với turbine_group) */
    EipMPost findByGroupName(String groupName);
}
