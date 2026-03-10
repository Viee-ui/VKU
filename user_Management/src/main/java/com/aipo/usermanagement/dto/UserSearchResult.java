package com.aipo.usermanagement.dto;

/**
 * UserSearchResult - DTO chứa kết quả tìm kiếm user kèm tên phòng ban
 *
 * Dùng để map kết quả native query (Object[]) sang object có tên field rõ ràng.
 * Native query trả về: user_id, login_name, first_name, last_name,
 *                      email, disabled, position_id, company_id,
 *                      has_photo, created, modified, post_id, post_name
 */
public class UserSearchResult {

    private Integer userId;
    private String  loginName;
    private String  firstName;
    private String  lastName;
    private String  email;
    private String  disabled;
    private Integer positionId;
    private Integer companyId;
    private String  hasPhoto;
    private Integer postId;
    private String  postName;

    /** Constructor từ Object[] kết quả native query */
    public UserSearchResult(Object[] row) {
        // Thứ tự column khớp với SELECT trong UserRepository.findAllWithPostInfo()
        this.userId     = row[0]  != null ? ((Number) row[0]).intValue()  : null;
        this.loginName  = row[1]  != null ? row[1].toString()  : "";
        this.firstName  = row[2]  != null ? row[2].toString()  : "";
        this.lastName   = row[3]  != null ? row[3].toString()  : "";
        this.email      = row[4]  != null ? row[4].toString()  : "";
        this.disabled   = row[5]  != null ? row[5].toString()  : "F";
        this.positionId = row[6]  != null ? ((Number) row[6]).intValue()  : null;
        this.companyId  = row[7]  != null ? ((Number) row[7]).intValue()  : null;
        this.hasPhoto   = row[8]  != null ? row[8].toString()  : "F";
        this.postId     = row[11] != null ? ((Number) row[11]).intValue() : null;
        this.postName   = row[12] != null ? row[12].toString() : "";
    }

    /** Họ tên đầy đủ */
    public String getFullName() {
        return (lastName  != null ? lastName  : "") + " "
             + (firstName != null ? firstName : "");
    }

    /** True nếu đang active */
    public boolean isActive() {
        return !"T".equals(this.disabled);
    }

    // ===== Getter / Setter =====
    public Integer getUserId()           { return userId; }
    public void setUserId(Integer v)     { this.userId = v; }
    public String getLoginName()         { return loginName; }
    public void setLoginName(String v)   { this.loginName = v; }
    public String getFirstName()         { return firstName; }
    public void setFirstName(String v)   { this.firstName = v; }
    public String getLastName()          { return lastName; }
    public void setLastName(String v)    { this.lastName = v; }
    public String getEmail()             { return email; }
    public void setEmail(String v)       { this.email = v; }
    public String getDisabled()          { return disabled; }
    public void setDisabled(String v)    { this.disabled = v; }
    public Integer getPositionId()       { return positionId; }
    public void setPositionId(Integer v) { this.positionId = v; }
    public Integer getCompanyId()        { return companyId; }
    public void setCompanyId(Integer v)  { this.companyId = v; }
    public String getHasPhoto()          { return hasPhoto; }
    public void setHasPhoto(String v)    { this.hasPhoto = v; }
    public Integer getPostId()           { return postId; }
    public void setPostId(Integer v)     { this.postId = v; }
    public String getPostName()          { return postName; }
    public void setPostName(String v)    { this.postName = v; }
}
