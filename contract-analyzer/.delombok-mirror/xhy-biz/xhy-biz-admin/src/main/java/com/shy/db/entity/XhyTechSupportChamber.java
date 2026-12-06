package com.shy.db.entity;

import com.shy.common.util.Valid;
import io.swagger.v3.oas.annotations.media.Schema;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * 技术支持与协会关联实体类
 * 用于存储技术支持人员与协会的多对多关联关系
 *
 * @author shy
 * @since 2024-12-20
 */
@Schema(description = "技术支持与协会关联信息")
@Table(name = "xhy_tech_support_chamber")
public class XhyTechSupportChamber {
    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "主键ID")
    @NotNull(groups = Valid.Update.class, message = "id不能为空")
    private Long id;
    /**
     * 技术支持用户ID，关联xhy_user表
     */
    @Column(name = "user_id")
    @Schema(description = "技术支持用户ID")
    @NotNull(groups = Valid.Create.class, message = "技术支持用户ID不能为空")
    private Long userId;
    /**
     * 技术支持用户名称
     */
    @Column(name = "user_name")
    @Schema(description = "技术支持用户名称")
    @NotNull(groups = Valid.Create.class, message = "技术支持用户名称不能为空")
    private String userName;
    /**
     * 协会ID，关联zp_chamber表
     */
    @Column(name = "sh_id")
    @Schema(description = "协会ID")
    @NotNull(groups = Valid.Create.class, message = "协会ID不能为空")
    private Integer shId;
    /**
     * 是否为主要技术支持：false-否，true-是（每个协会只能有一个主要技术支持）
     */
    @Column(name = "is_primary")
    @Schema(description = "是否为主要技术支持：false-否，true-是")
    private Boolean isPrimary;
    /**
     * 创建时间
     */
    @Column(name = "create_time")
    @Schema(description = "创建时间")
    private Date createTime;
    /**
     * 更新时间
     */
    @Column(name = "update_time")
    @Schema(description = "更新时间")
    private Date updateTime;
    /**
     * 软删除：false-否，true-是
     */
    @Column(name = "deleted")
    @Schema(description = "软删除：false-否，true-是")
    private Boolean deleted;

    public XhyTechSupportChamber() {
    }

    /**
     * 主键ID
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 技术支持用户ID，关联xhy_user表
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 技术支持用户名称
     */
    public String getUserName() {
        return this.userName;
    }

    /**
     * 协会ID，关联zp_chamber表
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 是否为主要技术支持：false-否，true-是（每个协会只能有一个主要技术支持）
     */
    public Boolean getIsPrimary() {
        return this.isPrimary;
    }

    /**
     * 创建时间
     */
    public Date getCreateTime() {
        return this.createTime;
    }

    /**
     * 更新时间
     */
    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 软删除：false-否，true-是
     */
    public Boolean getDeleted() {
        return this.deleted;
    }

    /**
     * 主键ID
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 技术支持用户ID，关联xhy_user表
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 技术支持用户名称
     */
    public void setUserName(final String userName) {
        this.userName = userName;
    }

    /**
     * 协会ID，关联zp_chamber表
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 是否为主要技术支持：false-否，true-是（每个协会只能有一个主要技术支持）
     */
    public void setIsPrimary(final Boolean isPrimary) {
        this.isPrimary = isPrimary;
    }

    /**
     * 创建时间
     */
    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    /**
     * 更新时间
     */
    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 软删除：false-否，true-是
     */
    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyTechSupportChamber)) return false;
        final XhyTechSupportChamber other = (XhyTechSupportChamber) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$isPrimary = this.getIsPrimary();
        final Object other$isPrimary = other.getIsPrimary();
        if (this$isPrimary == null ? other$isPrimary != null : !this$isPrimary.equals(other$isPrimary)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$userName = this.getUserName();
        final Object other$userName = other.getUserName();
        if (this$userName == null ? other$userName != null : !this$userName.equals(other$userName)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyTechSupportChamber;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $isPrimary = this.getIsPrimary();
        result = result * PRIME + ($isPrimary == null ? 43 : $isPrimary.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $userName = this.getUserName();
        result = result * PRIME + ($userName == null ? 43 : $userName.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyTechSupportChamber(id=" + this.getId() + ", userId=" + this.getUserId() + ", userName=" + this.getUserName() + ", shId=" + this.getShId() + ", isPrimary=" + this.getIsPrimary() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
