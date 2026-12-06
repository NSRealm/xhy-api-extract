package com.shy.db.entity;

import com.shy.common.dto.TenantShIdBody;
import com.shy.common.util.Valid;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Table(name = "`xhy_member_follow_type`")
public class XhyMemberFollowType implements Serializable, TenantShIdBody {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @NotNull(groups = Valid.Update.class, message = "id can\'t be null!")
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 类型名称
     */
    @Column(name = "`type_name`")
    @NotNull(groups = Valid.Create.class, message = "typeName can\'t be null!")
    private String typeName;
    /**
     * 类型code
     */
    @Column(name = "`type_code`")
    private String typeCode;
    /**
     * 表单ID
     */
    @Column(name = "`form_id`")
    private Long formId;
    /**
     * 是否启动
     */
    @Column(name = "`is_open`")
    private Boolean isOpen;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    /**
     * 关联的表单字段
     */
    @Transient
    private List<XhyFormField> formFields;
    private static final long serialVersionUID = 1L;

    public XhyMemberFollowType() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 类型名称
     */
    public String getTypeName() {
        return this.typeName;
    }

    /**
     * 类型code
     */
    public String getTypeCode() {
        return this.typeCode;
    }

    /**
     * 表单ID
     */
    public Long getFormId() {
        return this.formId;
    }

    /**
     * 是否启动
     */
    public Boolean getIsOpen() {
        return this.isOpen;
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

    /**
     * 关联的表单字段
     */
    public List<XhyFormField> getFormFields() {
        return this.formFields;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 类型名称
     */
    public void setTypeName(final String typeName) {
        this.typeName = typeName;
    }

    /**
     * 类型code
     */
    public void setTypeCode(final String typeCode) {
        this.typeCode = typeCode;
    }

    /**
     * 表单ID
     */
    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    /**
     * 是否启动
     */
    public void setIsOpen(final Boolean isOpen) {
        this.isOpen = isOpen;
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

    /**
     * 关联的表单字段
     */
    public void setFormFields(final List<XhyFormField> formFields) {
        this.formFields = formFields;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyMemberFollowType)) return false;
        final XhyMemberFollowType other = (XhyMemberFollowType) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$isOpen = this.getIsOpen();
        final Object other$isOpen = other.getIsOpen();
        if (this$isOpen == null ? other$isOpen != null : !this$isOpen.equals(other$isOpen)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$typeName = this.getTypeName();
        final Object other$typeName = other.getTypeName();
        if (this$typeName == null ? other$typeName != null : !this$typeName.equals(other$typeName)) return false;
        final Object this$typeCode = this.getTypeCode();
        final Object other$typeCode = other.getTypeCode();
        if (this$typeCode == null ? other$typeCode != null : !this$typeCode.equals(other$typeCode)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$formFields = this.getFormFields();
        final Object other$formFields = other.getFormFields();
        if (this$formFields == null ? other$formFields != null : !this$formFields.equals(other$formFields)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyMemberFollowType;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $isOpen = this.getIsOpen();
        result = result * PRIME + ($isOpen == null ? 43 : $isOpen.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $typeName = this.getTypeName();
        result = result * PRIME + ($typeName == null ? 43 : $typeName.hashCode());
        final Object $typeCode = this.getTypeCode();
        result = result * PRIME + ($typeCode == null ? 43 : $typeCode.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $formFields = this.getFormFields();
        result = result * PRIME + ($formFields == null ? 43 : $formFields.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyMemberFollowType(id=" + this.getId() + ", shId=" + this.getShId() + ", typeName=" + this.getTypeName() + ", typeCode=" + this.getTypeCode() + ", formId=" + this.getFormId() + ", isOpen=" + this.getIsOpen() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", formFields=" + this.getFormFields() + ")";
    }
}
