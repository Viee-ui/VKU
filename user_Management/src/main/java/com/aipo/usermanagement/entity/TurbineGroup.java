package com.aipo.usermanagement.entity;

import jakarta.persistence.*;

/**
 * TurbineGroup - Entity ánh xạ bảng turbine_group
 *
 * Schema thực tế:
 *   group_id INT NOT NULL (PK, không auto_increment)
 *   group_name VARCHAR(99) NOT NULL UNIQUE
 *   objectdata BLOB
 *   owner_id INT
 *   group_alias_name VARCHAR(99)  <- UNIQUE cùng với owner_id
 *   public_flag CHAR(1)
 *
 * Liên kết với eip_m_post qua: eip_m_post.group_name = turbine_group.group_name
 */
@Entity
@Table(name = "turbine_group",
       uniqueConstraints = {
           @UniqueConstraint(columnNames = {"owner_id", "group_alias_name"})
       })
public class TurbineGroup {

    /** PK - quản lý thủ công */
    @Id
    @Column(name = "group_id", nullable = false)
    private Integer groupId;

    /** Tên nhóm - UNIQUE, max 99 ký tự */
    @Column(name = "group_name", nullable = false, unique = true, length = 99)
    private String groupName;

    /**
     * objectdata: BLOB - dữ liệu tuỳ chỉnh của Turbine framework
     */
    @Lob
    @Basic(fetch = FetchType.LAZY)
    @Column(name = "objectdata")
    private byte[] objectdata;

    /** ID chủ sở hữu nhóm */
    @Column(name = "owner_id")
    private Integer ownerId;

    /** Tên bí danh nhóm (unique cùng owner_id) */
    @Column(name = "group_alias_name", length = 99)
    private String groupAliasName;

    /**
     * Cờ công khai: 'T' = public, 'F' = private
     */
    @Column(name = "public_flag", length = 1)
    private String publicFlag;

    // ===== Getter / Setter =====
    public Integer getGroupId()            { return groupId; }
    public void setGroupId(Integer v)      { this.groupId = v; }
    public String getGroupName()           { return groupName; }
    public void setGroupName(String v)     { this.groupName = v; }
    public byte[] getObjectdata()          { return objectdata; }
    public void setObjectdata(byte[] v)    { this.objectdata = v; }
    public Integer getOwnerId()            { return ownerId; }
    public void setOwnerId(Integer v)      { this.ownerId = v; }
    public String getGroupAliasName()      { return groupAliasName; }
    public void setGroupAliasName(String v){ this.groupAliasName = v; }
    public String getPublicFlag()          { return publicFlag; }
    public void setPublicFlag(String v)    { this.publicFlag = v; }
}
