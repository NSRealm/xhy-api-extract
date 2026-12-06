package com.shy.db.entity;

import com.shy.common.dto.TenantShIdBody;
import com.shy.common.itfc.HasSort;
import com.shy.common.util.Valid;
import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Table(name = "`xhy_member_apply_type`")
public class XhyMemberApplyType implements Serializable, HasSort<Integer>, TenantShIdBody {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @NotNull(groups = Valid.Update.class, message = "id can\'t be null!")
    private Integer id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 会员类型 1 个人 2 单位
     */
    @Column(name = "`member_type`")
    @NotNull(groups = Valid.Create.class, message = "memberType can\'t be null!")
    private Integer memberType;
    /**
     * 表单id
     */
    @Column(name = "`form_id`")
    private Long formId;
    /**
     * 类型名称
     */
    @Column(name = "`type_name`")
    @NotBlank(groups = Valid.Create.class, message = "typeName can\'t be null!")
    private String typeName;
    /**
     * 从业类型id
     */
    @Column(name = "`practitioner_type`")
    @NotNull(groups = Valid.Create.class, message = "practitionerType can\'t be null!")
    private Long practitionerType;
    /**
     * 是否启用
     */
    @Column(name = "`enable`")
    @NotNull(groups = Valid.Create.class, message = "enable can\'t be null!")
    private Boolean enable;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    /**
     * 排序号
     */
    @Column(name = "`sort_order`")
    private Integer sortOrder;
    @Transient
    private String docTemplate;
    private static final long serialVersionUID = 1L;

    public XhyMemberApplyType() {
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

    /**
     * 表单id
     */
    public Long getFormId() {
        return this.formId;
    }

    /**
     * 类型名称
     */
    public String getTypeName() {
        return this.typeName;
    }

    /**
     * 从业类型id
     */
    public Long getPractitionerType() {
        return this.practitionerType;
    }

    /**
     * 是否启用
     */
    public Boolean getEnable() {
        return this.enable;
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
     * 排序号
     */
    public Integer getSortOrder() {
        return this.sortOrder;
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

    /**
     * 表单id
     */
    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    /**
     * 类型名称
     */
    public void setTypeName(final String typeName) {
        this.typeName = typeName;
    }

    /**
     * 从业类型id
     */
    public void setPractitionerType(final Long practitionerType) {
        this.practitionerType = practitionerType;
    }

    /**
     * 是否启用
     */
    public void setEnable(final Boolean enable) {
        this.enable = enable;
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
     * 排序号
     */
    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setDocTemplate(final String docTemplate) {
        this.docTemplate = docTemplate;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyMemberApplyType)) return false;
        final XhyMemberApplyType other = (XhyMemberApplyType) o;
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
        final Object this$practitionerType = this.getPractitionerType();
        final Object other$practitionerType = other.getPractitionerType();
        if (this$practitionerType == null ? other$practitionerType != null : !this$practitionerType.equals(other$practitionerType)) return false;
        final Object this$enable = this.getEnable();
        final Object other$enable = other.getEnable();
        if (this$enable == null ? other$enable != null : !this$enable.equals(other$enable)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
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
        return other instanceof XhyMemberApplyType;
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
        final Object $practitionerType = this.getPractitionerType();
        result = result * PRIME + ($practitionerType == null ? 43 : $practitionerType.hashCode());
        final Object $enable = this.getEnable();
        result = result * PRIME + ($enable == null ? 43 : $enable.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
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
        return "XhyMemberApplyType(id=" + this.getId() + ", shId=" + this.getShId() + ", memberType=" + this.getMemberType() + ", formId=" + this.getFormId() + ", typeName=" + this.getTypeName() + ", practitionerType=" + this.getPractitionerType() + ", enable=" + this.getEnable() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", sortOrder=" + this.getSortOrder() + ", docTemplate=" + this.getDocTemplate() + ")";
    }
}
