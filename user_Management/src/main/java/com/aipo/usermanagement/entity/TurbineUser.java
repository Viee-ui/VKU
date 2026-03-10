package com.aipo.usermanagement.entity;

import jakarta.persistence.*;
import java.util.Date;

/**
 * TurbineUser - Entity ánh xạ CHÍNH XÁC bảng turbine_user
 *
 * Các điểm khác biệt so với phiên bản cũ (đã sửa theo schema thật):
 *
 *  1. PRIMARY KEY: INT, KHÔNG AUTO_INCREMENT -> gán thủ công từ app (dùng UserIdGenerator)
 *  2. photo: BLOB (byte[]) thay vì String path -> lưu ảnh thẳng vào DB
 *  3. has_photo: CHAR(1) cờ báo có ảnh hay không
 *  4. KHÔNG có cột: is_admin, post_id, create_date, update_date
 *  5. Thêm các cột: confirm_value, modified, created, last_login,
 *     objectdata, password_changed, cellular_uid,
 *     photo_modified, photo_smartphone, has_photo_smartphone,
 *     photo_modified_smartphone, tutorial_forbid,
 *     migrate_version, created_user_id, updated_user_id
 *  6. post: @Transient (join thủ công vì không có FK trong schema)
 */
@Entity
@Table(name = "turbine_user")
public class TurbineUser {

    /**
     * user_id: PRIMARY KEY, KHÔNG AUTO_INCREMENT
     * -> UserServiceImpl tự sinh ID (lấy MAX + 1 hoặc dùng sequence)
     */
    @Id
    @Column(name = "user_id", nullable = false)
    private Integer userId;

    /** Tên đăng nhập - UNIQUE, max 32 ký tự */
    @Column(name = "login_name", nullable = false, unique = true, length = 32)
    private String loginName;

    /** Mật khẩu - lưu dạng BCrypt hash, max 200 ký tự */
    @Column(name = "password_value", nullable = false, length = 200)
    private String passwordValue;

    /** Tên */
    @Column(name = "first_name", nullable = false, length = 99)
    private String firstName;

    /** Họ */
    @Column(name = "last_name", nullable = false, length = 99)
    private String lastName;

    /** Email chính */
    @Column(name = "email", length = 99)
    private String email;

    /** Token xác nhận tài khoản */
    @Column(name = "confirm_value", length = 99)
    private String confirmValue;

    /** Thời gian chỉnh sửa gần nhất (tương đương update_date) */
    @Column(name = "modified")
    @Temporal(TemporalType.TIMESTAMP)
    private Date modified;

    /** Thời gian tạo tài khoản (tương đương create_date) */
    @Column(name = "created")
    @Temporal(TemporalType.TIMESTAMP)
    private Date created;

    /** Thời gian đăng nhập lần cuối */
    @Column(name = "last_login")
    @Temporal(TemporalType.TIMESTAMP)
    private Date lastLogin;

    /**
     * Trạng thái tài khoản
     * 'F' hoặc null = đang active | 'T' = bị vô hiệu hoá
     */
    @Column(name = "disabled", length = 1)
    private String disabled;

    /**
     * objectdata: BLOB - Turbine framework dùng để serialize
     * các thuộc tính mở rộng. Thường để null.
     */
    @Lob
    @Basic(fetch = FetchType.LAZY) // LAZY để không load BLOB khi không cần
    @Column(name = "objectdata")
    private byte[] objectdata;

    /** Thời gian đổi mật khẩu gần nhất */
    @Column(name = "password_changed")
    @Temporal(TemporalType.TIMESTAMP)
    private Date passwordChanged;

    /** FK -> eip_m_company.company_id */
    @Column(name = "company_id")
    private Integer companyId;

    /** FK -> eip_m_position.position_id */
    @Column(name = "position_id")
    private Integer positionId;

    /** Điện thoại nội bộ */
    @Column(name = "in_telephone", length = 15)
    private String inTelephone;

    /** Điện thoại ngoài */
    @Column(name = "out_telephone", length = 15)
    private String outTelephone;

    /** Điện thoại di động */
    @Column(name = "cellular_phone", length = 15)
    private String cellularPhone;

    /** Email di động */
    @Column(name = "cellular_mail", length = 99)
    private String cellularMail;

    /** UID thiết bị di động */
    @Column(name = "cellular_uid", length = 99)
    private String cellularUid;

    /** Tên phiên âm Kana */
    @Column(name = "first_name_kana", length = 99)
    private String firstNameKana;

    /** Họ phiên âm Kana */
    @Column(name = "last_name_kana", length = 99)
    private String lastNameKana;

    /**
     * Ảnh đại diện (PC) - lưu thẳng vào DB dưới dạng BLOB
     * Khi hiển thị: encode Base64 hoặc stream qua endpoint /users/{id}/photo
     */
    @Lob
    @Basic(fetch = FetchType.LAZY)
    @Column(name = "photo")
    private byte[] photo;

    /** Cờ có ảnh đại diện (PC): 'T' = có, 'F' = không */
    @Column(name = "has_photo", length = 1, columnDefinition = "CHAR(1) DEFAULT 'F'")
    private String hasPhoto = "F";

    /** Thời gian ảnh đại diện được cập nhật */
    @Column(name = "photo_modified")
    @Temporal(TemporalType.TIMESTAMP)
    private Date photoModified;

    /** Ảnh đại diện dành cho smartphone (BLOB) */
    @Lob
    @Basic(fetch = FetchType.LAZY)
    @Column(name = "photo_smartphone")
    private byte[] photoSmartphone;

    /** Cờ có ảnh smartphone */
    @Column(name = "has_photo_smartphone", length = 1, columnDefinition = "CHAR(1) DEFAULT 'F'")
    private String hasPhotoSmartphone = "F";

    /** Thời gian ảnh smartphone được cập nhật */
    @Column(name = "photo_modified_smartphone")
    @Temporal(TemporalType.TIMESTAMP)
    private Date photoModifiedSmartphone;

    /** Cấm hiện tutorial: 'T' = cấm, 'F' = cho phép */
    @Column(name = "tutorial_forbid", length = 1, columnDefinition = "CHAR(1) DEFAULT 'F'")
    private String tutorialForbid = "F";

    /** Phiên bản migrate schema */
    @Column(name = "migrate_version", nullable = false, columnDefinition = "INT DEFAULT 0")
    private Integer migrateVersion = 0;

    /** ID user đã tạo record này */
    @Column(name = "created_user_id")
    private Integer createdUserId;

    /** ID user đã cập nhật record này lần cuối */
    @Column(name = "updated_user_id")
    private Integer updatedUserId;

    // =========================================================
    // Quan hệ Many-to-One
    // insertable=false, updatable=false vì đã dùng scalar FK ở trên
    // =========================================================

    /** Chức vụ (lazy load) */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "position_id", insertable = false, updatable = false)
    private EipMPosition position;

    /** Công ty (lazy load) */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", insertable = false, updatable = false)
    private EipMCompany company;

    /**
     * Phòng ban - KHÔNG có FK trực tiếp trong schema (không có cột post_id).
     * Quan hệ user <-> post gián tiếp qua:
     *   turbine_group_member -> turbine_group -> eip_m_post (qua group_name)
     * Để đơn giản cho assignment, field này được set thủ công trong Service
     * sau khi JOIN query, không map xuống DB.
     */
    @Transient
    private EipMPost post;

    // =========================================================
    // Lifecycle Callbacks
    // =========================================================

    @PrePersist
    public void prePersist() {
        Date now = new Date();
        if (this.created  == null) this.created  = now;
        if (this.modified == null) this.modified = now;
        if (this.migrateVersion == null) this.migrateVersion = 0;
        if (this.hasPhoto == null)           this.hasPhoto           = "F";
        if (this.hasPhotoSmartphone == null) this.hasPhotoSmartphone = "F";
        if (this.tutorialForbid == null)     this.tutorialForbid     = "F";
    }

    @PreUpdate
    public void preUpdate() {
        this.modified = new Date();
    }

    // =========================================================
    // Getter / Setter
    // =========================================================

    public Integer getUserId()                     { return userId; }
    public void setUserId(Integer v)               { this.userId = v; }

    public String getLoginName()                   { return loginName; }
    public void setLoginName(String v)             { this.loginName = v; }

    public String getPasswordValue()               { return passwordValue; }
    public void setPasswordValue(String v)         { this.passwordValue = v; }

    public String getFirstName()                   { return firstName; }
    public void setFirstName(String v)             { this.firstName = v; }

    public String getLastName()                    { return lastName; }
    public void setLastName(String v)              { this.lastName = v; }

    public String getEmail()                       { return email; }
    public void setEmail(String v)                 { this.email = v; }

    public String getConfirmValue()                { return confirmValue; }
    public void setConfirmValue(String v)          { this.confirmValue = v; }

    public Date getModified()                      { return modified; }
    public void setModified(Date v)                { this.modified = v; }

    public Date getCreated()                       { return created; }
    public void setCreated(Date v)                 { this.created = v; }

    public Date getLastLogin()                     { return lastLogin; }
    public void setLastLogin(Date v)               { this.lastLogin = v; }

    public String getDisabled()                    { return disabled; }
    public void setDisabled(String v)              { this.disabled = v; }

    public byte[] getObjectdata()                  { return objectdata; }
    public void setObjectdata(byte[] v)            { this.objectdata = v; }

    public Date getPasswordChanged()               { return passwordChanged; }
    public void setPasswordChanged(Date v)         { this.passwordChanged = v; }

    public Integer getCompanyId()                  { return companyId; }
    public void setCompanyId(Integer v)            { this.companyId = v; }

    public Integer getPositionId()                 { return positionId; }
    public void setPositionId(Integer v)           { this.positionId = v; }

    public String getInTelephone()                 { return inTelephone; }
    public void setInTelephone(String v)           { this.inTelephone = v; }

    public String getOutTelephone()                { return outTelephone; }
    public void setOutTelephone(String v)          { this.outTelephone = v; }

    public String getCellularPhone()               { return cellularPhone; }
    public void setCellularPhone(String v)         { this.cellularPhone = v; }

    public String getCellularMail()                { return cellularMail; }
    public void setCellularMail(String v)          { this.cellularMail = v; }

    public String getCellularUid()                 { return cellularUid; }
    public void setCellularUid(String v)           { this.cellularUid = v; }

    public String getFirstNameKana()               { return firstNameKana; }
    public void setFirstNameKana(String v)         { this.firstNameKana = v; }

    public String getLastNameKana()                { return lastNameKana; }
    public void setLastNameKana(String v)          { this.lastNameKana = v; }

    public byte[] getPhoto()                       { return photo; }
    public void setPhoto(byte[] v)                 { this.photo = v; }

    public String getHasPhoto()                    { return hasPhoto; }
    public void setHasPhoto(String v)              { this.hasPhoto = v; }

    public Date getPhotoModified()                 { return photoModified; }
    public void setPhotoModified(Date v)           { this.photoModified = v; }

    public byte[] getPhotoSmartphone()             { return photoSmartphone; }
    public void setPhotoSmartphone(byte[] v)       { this.photoSmartphone = v; }

    public String getHasPhotoSmartphone()          { return hasPhotoSmartphone; }
    public void setHasPhotoSmartphone(String v)    { this.hasPhotoSmartphone = v; }

    public Date getPhotoModifiedSmartphone()       { return photoModifiedSmartphone; }
    public void setPhotoModifiedSmartphone(Date v) { this.photoModifiedSmartphone = v; }

    public String getTutorialForbid()              { return tutorialForbid; }
    public void setTutorialForbid(String v)        { this.tutorialForbid = v; }

    public Integer getMigrateVersion()             { return migrateVersion; }
    public void setMigrateVersion(Integer v)       { this.migrateVersion = v; }

    public Integer getCreatedUserId()              { return createdUserId; }
    public void setCreatedUserId(Integer v)        { this.createdUserId = v; }

    public Integer getUpdatedUserId()              { return updatedUserId; }
    public void setUpdatedUserId(Integer v)        { this.updatedUserId = v; }

    public EipMPosition getPosition()              { return position; }
    public void setPosition(EipMPosition v)        { this.position = v; }

    public EipMCompany getCompany()                { return company; }
    public void setCompany(EipMCompany v)          { this.company = v; }

    public EipMPost getPost()                      { return post; }
    public void setPost(EipMPost v)                { this.post = v; }

    // =========================================================
    // Helper Methods
    // =========================================================

    /** Họ tên đầy đủ dạng "Họ Tên" */
    public String getFullName() {
        return (lastName  != null ? lastName  : "")
             + " "
             + (firstName != null ? firstName : "");
    }

    /** True nếu tài khoản đang active */
    public boolean isActive() {
        return !"T".equals(this.disabled);
    }
}
