package com.shy.db.entity;

import com.shy.common.dto.TenantShIdBody;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`xhy_tag_subject`")
public class XhyTagSubject implements Serializable, TenantShIdBody {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    /**
     * 商会id
     */
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 标签id
     */
    @Column(name = "`tag_id`")
    @NotNull(message = "tagId can\'t be null!")
    private Integer tagId;
    /**
     * 主体id，1会员 2单位 3个人
     */
    @Column(name = "`subject_id`")
    @NotNull(message = "subjectId can\'t be null!")
    private Long subjectId;
    /**
     * 主体类型 1 会员 2 单位 3 个人
     */
    @Column(name = "`subject_type`")
    @NotNull(message = "subjectType can\'t be null!")
    private Integer subjectType;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    /**
     * 1-删除，0-不删除
     */
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Transient
    private String tagName;
    private static final long serialVersionUID = 1L;

    public Long getTsId() {
        return id;
    }

    public XhyTagSubject() {
    }

    public Long getId() {
        return this.id;
    }

    /**
     * 商会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 标签id
     */
    public Integer getTagId() {
        return this.tagId;
    }

    /**
     * 主体id，1会员 2单位 3个人
     */
    public Long getSubjectId() {
        return this.subjectId;
    }

    /**
     * 主体类型 1 会员 2 单位 3 个人
     */
    public Integer getSubjectType() {
        return this.subjectType;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 1-删除，0-不删除
     */
    public Boolean getDeleted() {
        return this.deleted;
    }

    public String getTagName() {
        return this.tagName;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 商会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 标签id
     */
    public void setTagId(final Integer tagId) {
        this.tagId = tagId;
    }

    /**
     * 主体id，1会员 2单位 3个人
     */
    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    /**
     * 主体类型 1 会员 2 单位 3 个人
     */
    public void setSubjectType(final Integer subjectType) {
        this.subjectType = subjectType;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 1-删除，0-不删除
     */
    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setTagName(final String tagName) {
        this.tagName = tagName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyTagSubject)) return false;
        final XhyTagSubject other = (XhyTagSubject) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$tagId = this.getTagId();
        final Object other$tagId = other.getTagId();
        if (this$tagId == null ? other$tagId != null : !this$tagId.equals(other$tagId)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$subjectType = this.getSubjectType();
        final Object other$subjectType = other.getSubjectType();
        if (this$subjectType == null ? other$subjectType != null : !this$subjectType.equals(other$subjectType)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$tagName = this.getTagName();
        final Object other$tagName = other.getTagName();
        if (this$tagName == null ? other$tagName != null : !this$tagName.equals(other$tagName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyTagSubject;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $tagId = this.getTagId();
        result = result * PRIME + ($tagId == null ? 43 : $tagId.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $subjectType = this.getSubjectType();
        result = result * PRIME + ($subjectType == null ? 43 : $subjectType.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $tagName = this.getTagName();
        result = result * PRIME + ($tagName == null ? 43 : $tagName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyTagSubject(id=" + this.getId() + ", shId=" + this.getShId() + ", tagId=" + this.getTagId() + ", subjectId=" + this.getSubjectId() + ", subjectType=" + this.getSubjectType() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", tagName=" + this.getTagName() + ")";
    }
}
