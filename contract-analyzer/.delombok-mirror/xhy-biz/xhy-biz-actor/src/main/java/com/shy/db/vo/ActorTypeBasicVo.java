package com.shy.db.vo;

import java.io.Serializable;
import java.util.Date;

/**
 * 「类型自身」的列表行 —— ，主体域 {@code xhy-biz-actor}。
 * <p>
 * 只含 {@code xhy_actor_type} 自己的列：**不含任何从业配置**（有没有开登记、证书、管理机构、
 * 各表单 id 都不在这里）。要看那些，走从业侧的类型列表（{@code admin/practitionerType/typeList}）
 * 它是「基础类型 + 从业配置」的组装视图，只有从业域能拼出来。
 */
public class ActorTypeBasicVo implements Serializable {
    private Long id;
    private Integer shId;
    private String typeName;
    /**
     * 主体类型：1 人员 2 单位
     */
    private Integer subjectType;
    /**
     * 该类型自身的属人 / 属单位表单 id（配"类型字段"要用）
     */
    private Long formId;
    private Date createTime;
    private Date updateTime;
    private static final long serialVersionUID = 1L;

    public ActorTypeBasicVo() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public String getTypeName() {
        return this.typeName;
    }

    /**
     * 主体类型：1 人员 2 单位
     */
    public Integer getSubjectType() {
        return this.subjectType;
    }

    /**
     * 该类型自身的属人 / 属单位表单 id（配"类型字段"要用）
     */
    public Long getFormId() {
        return this.formId;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setTypeName(final String typeName) {
        this.typeName = typeName;
    }

    /**
     * 主体类型：1 人员 2 单位
     */
    public void setSubjectType(final Integer subjectType) {
        this.subjectType = subjectType;
    }

    /**
     * 该类型自身的属人 / 属单位表单 id（配"类型字段"要用）
     */
    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActorTypeBasicVo)) return false;
        final ActorTypeBasicVo other = (ActorTypeBasicVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$subjectType = this.getSubjectType();
        final Object other$subjectType = other.getSubjectType();
        if (this$subjectType == null ? other$subjectType != null : !this$subjectType.equals(other$subjectType)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$typeName = this.getTypeName();
        final Object other$typeName = other.getTypeName();
        if (this$typeName == null ? other$typeName != null : !this$typeName.equals(other$typeName)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActorTypeBasicVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $subjectType = this.getSubjectType();
        result = result * PRIME + ($subjectType == null ? 43 : $subjectType.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $typeName = this.getTypeName();
        result = result * PRIME + ($typeName == null ? 43 : $typeName.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActorTypeBasicVo(id=" + this.getId() + ", shId=" + this.getShId() + ", typeName=" + this.getTypeName() + ", subjectType=" + this.getSubjectType() + ", formId=" + this.getFormId() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
