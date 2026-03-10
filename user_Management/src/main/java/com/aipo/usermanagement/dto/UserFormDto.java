package com.aipo.usermanagement.dto;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.*;

/**
 * UserFormDto - DTO (Data Transfer Object) cho form Add/Edit User
 *
 * Tách biệt dữ liệu form với Entity để:
 * - Thêm validation annotation (@NotBlank, @Size, @Email...)
 * - Không expose trực tiếp Entity ra ngoài View
 * - Dễ xử lý PasswordConfirm (không có trong entity)
 */
public class UserFormDto {

    private Integer userId; // null khi thêm mới, có giá trị khi edit

    // ---- Thông tin đăng nhập ----

    @NotBlank(message = "Login name is required")
    @Size(min = 3, max = 32, message = "Login name must be 3-32 characters")
    @Pattern(regexp = "^[a-zA-Z0-9._-]+$",
             message = "Login name only allows letters, numbers, dots, dashes, underscores")
    private String loginName;

    @NotBlank(message = "Password is required", groups = CreateGroup.class)
    @Size(min = 6, max = 20, message = "Password must be 6-20 characters")
    private String password;

    @NotBlank(message = "Password confirmation is required", groups = CreateGroup.class)
    private String passwordConfirm;

    // ---- Thông tin cá nhân ----

    @NotBlank(message = "First name is required")
    @Size(max = 99, message = "First name max 99 characters")
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(max = 99, message = "Last name max 99 characters")
    private String lastName;

    @Size(max = 99, message = "First name Kana max 99 characters")
    private String firstNameKana;

    @Size(max = 99, message = "Last name Kana max 99 characters")
    private String lastNameKana;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Size(max = 99, message = "Email max 99 characters")
    private String email;

    @Pattern(regexp = "^[0-9\\-+() ]*$", message = "Invalid phone number format")
    @Size(max = 15, message = "Phone max 15 characters")
    private String outTelephone;

    @Pattern(regexp = "^[0-9\\-+() ]*$", message = "Invalid phone number format")
    @Size(max = 15, message = "Phone max 15 characters")
    private String inTelephone;

    @Pattern(regexp = "^[0-9\\-+() ]*$", message = "Invalid phone number format")
    @Size(max = 15, message = "Phone max 15 characters")
    private String cellularPhone;

    @Email(message = "Invalid cellular mail format")
    @Size(max = 99, message = "Cellular mail max 99 characters")
    private String cellularMail;

    /** File ảnh đại diện (MultipartFile - xử lý upload) */
    private MultipartFile photo;
    private String existingPhoto; // Lưu path ảnh cũ khi edit

    // ---- Phân loại ----

    @NotNull(message = "Department is required")
    private Integer postId;

    @NotNull(message = "Position is required")
    private Integer positionId;

    private boolean isAdmin;

    // ---- Validation Groups ----
    // CreateGroup: chỉ validate khi tạo mới (password bắt buộc)
    public interface CreateGroup {}

    // ---- Getter / Setter ----

    public Integer getUserId()               { return userId; }
    public void setUserId(Integer v)         { this.userId = v; }
    public String getLoginName()             { return loginName; }
    public void setLoginName(String v)       { this.loginName = v; }
    public String getPassword()              { return password; }
    public void setPassword(String v)        { this.password = v; }
    public String getPasswordConfirm()       { return passwordConfirm; }
    public void setPasswordConfirm(String v) { this.passwordConfirm = v; }
    public String getFirstName()             { return firstName; }
    public void setFirstName(String v)       { this.firstName = v; }
    public String getLastName()              { return lastName; }
    public void setLastName(String v)        { this.lastName = v; }
    public String getFirstNameKana()         { return firstNameKana; }
    public void setFirstNameKana(String v)   { this.firstNameKana = v; }
    public String getLastNameKana()          { return lastNameKana; }
    public void setLastNameKana(String v)    { this.lastNameKana = v; }
    public String getEmail()                 { return email; }
    public void setEmail(String v)           { this.email = v; }
    public String getOutTelephone()          { return outTelephone; }
    public void setOutTelephone(String v)    { this.outTelephone = v; }
    public String getInTelephone()           { return inTelephone; }
    public void setInTelephone(String v)     { this.inTelephone = v; }
    public String getCellularPhone()         { return cellularPhone; }
    public void setCellularPhone(String v)   { this.cellularPhone = v; }
    public String getCellularMail()          { return cellularMail; }
    public void setCellularMail(String v)    { this.cellularMail = v; }
    public MultipartFile getPhoto()          { return photo; }
    public void setPhoto(MultipartFile v)    { this.photo = v; }
    public String getExistingPhoto()         { return existingPhoto; }
    public void setExistingPhoto(String v)   { this.existingPhoto = v; }
    public Integer getPostId()               { return postId; }
    public void setPostId(Integer v)         { this.postId = v; }
    public Integer getPositionId()           { return positionId; }
    public void setPositionId(Integer v)     { this.positionId = v; }
    public boolean isAdmin()                 { return isAdmin; }
    public void setAdmin(boolean v)          { this.isAdmin = v; }
}
