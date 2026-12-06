package com.shy.db.entity;

import com.shy.common.dto.TenantShIdBody;
import com.shy.common.util.Valid;
import io.swagger.v3.oas.annotations.media.Schema;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * 论坛板块分类实体类
 * 用于存储论坛的板块分类信息
 *
 * @author shy
 * @since 2024-04-29
 */
@Schema(description = "论坛板块分类信息")
@Table(name = "xhy_forum_category")
public class XhyForumCategory implements TenantShIdBody {
    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "主键ID")
    @NotNull(groups = Valid.Update.class, message = "id不能为空")
    private Long id;
    /**
     * 协会ID
     */
    @Column(name = "sh_id")
    @Schema(description = "协会ID")
    private Integer shId;
    /**
     * 分类名称
     */
    @Column(name = "name")
    @Schema(description = "分类名称")
    @NotNull(groups = Valid.Create.class, message = "分类名称不能为空")
    private String name;
    /**
     * 分类描述
     */
    @Column(name = "description")
    @Schema(description = "分类描述")
    private String description;
    /**
     * 排序顺序
     */
    @Column(name = "sort_order")
    @Schema(description = "排序顺序")
    private Integer sortOrder;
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
     * 是否删除：false-未删除，true-已删除
     */
    @Column(name = "deleted")
    @Schema(description = "是否删除：false-未删除，true-已删除")
    private Boolean deleted;

    public XhyForumCategory() {
    }

    /**
     * 主键ID
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 协会ID
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 分类名称
     */
    public String getName() {
        return this.name;
    }

    /**
     * 分类描述
     */
    public String getDescription() {
        return this.description;
    }

    /**
     * 排序顺序
     */
    public Integer getSortOrder() {
        return this.sortOrder;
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
     * 是否删除：false-未删除，true-已删除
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
     * 协会ID
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 分类名称
     */
    public void setName(final String name) {
        this.name = name;
    }

    /**
     * 分类描述
     */
    public void setDescription(final String description) {
        this.description = description;
    }

    /**
     * 排序顺序
     */
    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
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
     * 是否删除：false-未删除，true-已删除
     */
    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyForumCategory)) return false;
        final XhyForumCategory other = (XhyForumCategory) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$name = this.getName();
        final Object other$name = other.getName();
        if (this$name == null ? other$name != null : !this$name.equals(other$name)) return false;
        final Object this$description = this.getDescription();
        final Object other$description = other.getDescription();
        if (this$description == null ? other$description != null : !this$description.equals(other$description)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyForumCategory;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $name = this.getName();
        result = result * PRIME + ($name == null ? 43 : $name.hashCode());
        final Object $description = this.getDescription();
        result = result * PRIME + ($description == null ? 43 : $description.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyForumCategory(id=" + this.getId() + ", shId=" + this.getShId() + ", name=" + this.getName() + ", description=" + this.getDescription() + ", sortOrder=" + this.getSortOrder() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
