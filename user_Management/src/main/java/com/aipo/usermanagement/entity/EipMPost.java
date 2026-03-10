package com.aipo.usermanagement.entity;

import jakarta.persistence.*;
import java.util.Date;
import java.util.List;

/**
 * EipMPost - Entity ánh xạ bảng eip_m_post (Phòng ban)
 *
 * Schema thực tế:
 *   post_id INT NOT NULL (PK, không auto_increment)
 *   company_id INT NOT NULL
 *   post_name VARCHAR(64)
 *   zipcode, address, in_telephone, out_telephone, fax_number
 *   group_name VARCHAR(99) UNIQUE  <- liên kết với turbine_group
 *   sort INT
 *   create_date DATE
 *   update_date TIMESTAMP
 */
@Entity
@Table(name = "eip_m_post")
public class EipMPost {

    /** PK - quản lý thủ công */
    @Id
    @Column(name = "post_id", nullable = false)
    private Integer postId;

    /** Tên phòng ban - max 64 ký tự */
    @Column(name = "post_name", nullable = false, length = 64)
    private String postName;

    /** Mã bưu chính của phòng ban */
    @Column(name = "zipcode", length = 8)
    private String zipcode;

    /** Địa chỉ phòng ban */
    @Column(name = "address", length = 64)
    private String address;

    /** Điện thoại nội bộ phòng ban */
    @Column(name = "in_telephone", length = 15)
    private String inTelephone;

    /** Điện thoại ngoài phòng ban */
    @Column(name = "out_telephone", length = 15)
    private String outTelephone;

    /** Số fax phòng ban */
    @Column(name = "fax_number", length = 15)
    private String faxNumber;

    /**
     * Tên nhóm liên kết (UNIQUE)
     * FK -> turbine_group.group_name (quan hệ 1:1)
     */
    @Column(name = "group_name", unique = true, length = 99)
    private String groupName;

    /** Thứ tự sắp xếp */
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

    // ===== Relations =====

    /**
     * Công ty sở hữu phòng ban (N:1)
     * insertable/updatable = false vì FK là company_id ở dưới
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private EipMCompany company;

    // ===== Lifecycle =====
    @PrePersist
    public void prePersist() {
        if (this.createDate == null) this.createDate = new Date();
        this.updateDate = new Date();
    }

    @PreUpdate
    public void preUpdate() { this.updateDate = new Date(); }

    // ===== Getter / Setter =====
    public Integer getPostId()             { return postId; }
    public void setPostId(Integer v)       { this.postId = v; }
    public String getPostName()            { return postName; }
    public void setPostName(String v)      { this.postName = v; }
    public String getZipcode()             { return zipcode; }
    public void setZipcode(String v)       { this.zipcode = v; }
    public String getAddress()             { return address; }
    public void setAddress(String v)       { this.address = v; }
    public String getInTelephone()         { return inTelephone; }
    public void setInTelephone(String v)   { this.inTelephone = v; }
    public String getOutTelephone()        { return outTelephone; }
    public void setOutTelephone(String v)  { this.outTelephone = v; }
    public String getFaxNumber()           { return faxNumber; }
    public void setFaxNumber(String v)     { this.faxNumber = v; }
    public String getGroupName()           { return groupName; }
    public void setGroupName(String v)     { this.groupName = v; }
    public Integer getSort()               { return sort; }
    public void setSort(Integer v)         { this.sort = v; }
    public Date getCreateDate()            { return createDate; }
    public void setCreateDate(Date v)      { this.createDate = v; }
    public Date getUpdateDate()            { return updateDate; }
    public void setUpdateDate(Date v)      { this.updateDate = v; }
    public EipMCompany getCompany()        { return company; }
    public void setCompany(EipMCompany v)  { this.company = v; }
}
