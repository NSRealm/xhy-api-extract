package com.shy.db.entity;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;
import java.io.Serializable;
import java.util.Date;

/**
 * 退会申请类型：个人/单位会员与退会申请表单的关联。
 */
@Table(name = "`xhy_member_depart_apply_type`")
public class XhyMemberDepartApplyType implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 会员类型 1 个人 2 单位
     */
    @Column(name = "`member_type`")
    private Integer memberType;
    @Column(name = "`form_id`")
    private Long formId;
    @Column(name = "`type_name`")
    private String typeName;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Transient
    private String docTemplate;
    private static final long serialVersionUID = 1L;

    public XhyMemberDepartApplyType() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 会员类型 1 个人 2 单位
     */
    public Integer getMemberType() {
        return this.memberType;
    }

    public Long getFormId() {
        return this.formId;
    }

    public String getTypeName() {
        return this.typeName;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public String getDocTemplate() {
        return this.docTemplate;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 会员类型 1 个人 2 单位
     */
    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    public void setTypeName(final String typeName) {
        this.typeName = typeName;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setDocTemplate(final String docTemplate) {
        this.docTemplate = docTemplate;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyMemberDepartApplyType)) return false;
        final XhyMemberDepartApplyType other = (XhyMemberDepartApplyType) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$typeName = this.getTypeName();
        final Object other$typeName = other.getTypeName();
        if (this$typeName == null ? other$typeName != null : !this$typeName.equals(other$typeName)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$docTemplate = this.getDocTemplate();
        final Object other$docTemplate = other.getDocTemplate();
        if (this$docTemplate == null ? other$docTemplate != null : !this$docTemplate.equals(other$docTemplate)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyMemberDepartApplyType;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $typeName = this.getTypeName();
        result = result * PRIME + ($typeName == null ? 43 : $typeName.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $docTemplate = this.getDocTemplate();
        result = result * PRIME + ($docTemplate == null ? 43 : $docTemplate.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyMemberDepartApplyType(id=" + this.getId() + ", shId=" + this.getShId() + ", memberType=" + this.getMemberType() + ", formId=" + this.getFormId() + ", typeName=" + this.getTypeName() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", docTemplate=" + this.getDocTemplate() + ")";
    }
}
