package com.aipo.usermanagement.entity;

import jakarta.persistence.*;
import java.util.Date;

/**
 * EipMPosition - Entity ánh xạ bảng eip_m_position (Chức vụ)
 *
 * Schema thực tế:
 *   position_id INT NOT NULL (PK, không auto_increment)
 *   position_name VARCHAR(64) NOT NULL
 *   sort INT
 *   create_date DATE
 *   update_date TIMESTAMP
 */
@Entity
@Table(name = "eip_m_position")
public class EipMPosition {

    /** PK - quản lý thủ công */
    @Id
    @Column(name = "position_id", nullable = false)
    private Integer positionId;

    /** Tên chức vụ - max 64 ký tự */
    @Column(name = "position_name", nullable = false, length = 64)
    private String positionName;

    /** Thứ tự sắp xếp (dùng để sort combobox) */
    @Column(name = "sort")
    private Integer sort;

    /** Ngày tạo (DATE) */
    @Column(name = "create_date")
    @Temporal(TemporalType.DATE)
    private Date createDate;

    /** Ngày cập nhật (TIMESTAMP) */
    @Column(name = "update_date")
    @Temporal(TemporalType.TIMESTAMP)
    private Date updateDate;

    // ===== Lifecycle =====
    @PrePersist
    public void prePersist() {
        if (this.createDate == null) this.createDate = new Date();
        this.updateDate = new Date();
    }

    @PreUpdate
    public void preUpdate() { this.updateDate = new Date(); }

    // ===== Getter / Setter =====
    public Integer getPositionId()         { return positionId; }
    public void setPositionId(Integer v)   { this.positionId = v; }
    public String getPositionName()        { return positionName; }
    public void setPositionName(String v)  { this.positionName = v; }
    public Integer getSort()               { return sort; }
    public void setSort(Integer v)         { this.sort = v; }
    public Date getCreateDate()            { return createDate; }
    public void setCreateDate(Date v)      { this.createDate = v; }
    public Date getUpdateDate()            { return updateDate; }
    public void setUpdateDate(Date v)      { this.updateDate = v; }
}
