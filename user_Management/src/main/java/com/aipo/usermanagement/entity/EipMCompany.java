package com.aipo.usermanagement.entity;

import jakarta.persistence.*;
import java.util.Date;
import java.util.List;

/**
 * EipMCompany - Entity ánh xạ bảng eip_m_company
 *
 * Schema thực tế:
 *   company_id INT NOT NULL (PK, KHÔNG auto_increment)
 *   company_name, company_name_kana, zipcode, address,
 *   telephone, fax_number, url, ipaddress, port,
 *   ipaddress_internal, port_internal, create_date DATE,
 *   update_date TIMESTAMP
 */
@Entity
@Table(name = "eip_m_company")
public class EipMCompany {

    /** PK - quản lý thủ công, không AUTO_INCREMENT */
    @Id
    @Column(name = "company_id", nullable = false)
    private Integer companyId;

    /** Tên công ty */
    @Column(name = "company_name", nullable = false, length = 64)
    private String companyName;

    /** Tên công ty phiên âm Kana */
    @Column(name = "company_name_kana", length = 64)
    private String companyNameKana;

    /** Mã bưu chính */
    @Column(name = "zipcode", length = 8)
    private String zipcode;

    /** Địa chỉ */
    @Column(name = "address", length = 64)
    private String address;

    /** Số điện thoại */
    @Column(name = "telephone", length = 15)
    private String telephone;

    /** Số fax */
    @Column(name = "fax_number", length = 15)
    private String faxNumber;

    /** Website URL */
    @Column(name = "url", length = 99)
    private String url;

    /** IP address công khai */
    @Column(name = "ipaddress", length = 99)
    private String ipaddress;

    /** Port công khai */
    @Column(name = "port")
    private Integer port;

    /** IP address nội bộ */
    @Column(name = "ipaddress_internal", length = 99)
    private String ipaddressInternal;

    /** Port nội bộ */
    @Column(name = "port_internal")
    private Integer portInternal;

    /** Ngày tạo (kiểu DATE) */
    @Column(name = "create_date")
    @Temporal(TemporalType.DATE)
    private Date createDate;

    /** Ngày cập nhật (kiểu TIMESTAMP) */
    @Column(name = "update_date")
    @Temporal(TemporalType.TIMESTAMP)
    private Date updateDate;

    // ===== Relations =====

    /** 1 công ty có nhiều phòng ban */
    @OneToMany(mappedBy = "company", fetch = FetchType.LAZY)
    private List<EipMPost> posts;

    // ===== Lifecycle =====
    @PrePersist
    public void prePersist() {
        if (this.createDate == null) this.createDate = new Date();
        this.updateDate = new Date();
    }

    @PreUpdate
    public void preUpdate() { this.updateDate = new Date(); }

    // ===== Getter / Setter =====
    public Integer getCompanyId()              { return companyId; }
    public void setCompanyId(Integer v)        { this.companyId = v; }
    public String getCompanyName()             { return companyName; }
    public void setCompanyName(String v)       { this.companyName = v; }
    public String getCompanyNameKana()         { return companyNameKana; }
    public void setCompanyNameKana(String v)   { this.companyNameKana = v; }
    public String getZipcode()                 { return zipcode; }
    public void setZipcode(String v)           { this.zipcode = v; }
    public String getAddress()                 { return address; }
    public void setAddress(String v)           { this.address = v; }
    public String getTelephone()               { return telephone; }
    public void setTelephone(String v)         { this.telephone = v; }
    public String getFaxNumber()               { return faxNumber; }
    public void setFaxNumber(String v)         { this.faxNumber = v; }
    public String getUrl()                     { return url; }
    public void setUrl(String v)               { this.url = v; }
    public String getIpaddress()               { return ipaddress; }
    public void setIpaddress(String v)         { this.ipaddress = v; }
    public Integer getPort()                   { return port; }
    public void setPort(Integer v)             { this.port = v; }
    public String getIpaddressInternal()       { return ipaddressInternal; }
    public void setIpaddressInternal(String v) { this.ipaddressInternal = v; }
    public Integer getPortInternal()           { return portInternal; }
    public void setPortInternal(Integer v)     { this.portInternal = v; }
    public Date getCreateDate()                { return createDate; }
    public void setCreateDate(Date v)          { this.createDate = v; }
    public Date getUpdateDate()                { return updateDate; }
    public void setUpdateDate(Date v)          { this.updateDate = v; }
    public List<EipMPost> getPosts()           { return posts; }
    public void setPosts(List<EipMPost> v)     { this.posts = v; }
}
