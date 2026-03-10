package com.aipo.usermanagement.repository;

import com.aipo.usermanagement.entity.EipMPosition;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * PositionRepository - Repository cho EipMPosition (Chức vụ)
 *
 * Lưu ý: position_id KHÔNG auto_increment
 */
@Repository
public interface PositionRepository extends JpaRepository<EipMPosition, Integer> {

    /** Lấy tất cả chức vụ, sort theo sort ASC rồi tên */
    List<EipMPosition> findAllByOrderBySortAscPositionNameAsc();

    /** Lấy max position_id để sinh ID tiếp theo */
    @Query("SELECT COALESCE(MAX(p.positionId), 0) FROM EipMPosition p")
    Integer findMaxPositionId();
}
