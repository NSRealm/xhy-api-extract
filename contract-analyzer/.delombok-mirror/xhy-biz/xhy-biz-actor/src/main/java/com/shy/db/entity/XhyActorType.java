package com.shy.db.entity;

import com.shy.common.enums.SubjectEnum;
import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

/**
 * 基础类型（人员类型 / 单位类型）。
 * <p>
 * 它就是从 {@code xhy_practitioner_type} 里拆出来的「是什么人 / 什么单位」这一层：只装类型自身的定义
 * （名称、主体类型、属人/属单位表单）。从业相关的东西（登记/评价表单、证书、管理机构、积分）不在本表，
 * 而在 {@code xhy_practitioner_type_config}（从业配置）。
 * <p>
 * 拆开之后「类型」与「从业」彻底解耦：不开启从业也能建类型，并用于把人/单位归类
 * （会员列表按类型筛、专家按人员类型分类等）。主体与类型的归属关系在 {@code xhy_actor_type_ref}，不在本表。
 * <p>
 * 本实体在 {@code xhy-biz-actor}（主体域），不依赖 {@code xhy-biz-practitioner}：只做纯 CRUD。
 */
@Table(name = "`xhy_actor_type`")
public class XhyActorType implements Serializable {
    /**
     * 主键：应用层 {@code SequenceUtils.getLongSequence()} 生成（非自增）。
     * 迁移时**沿用原 {@code xhy_practitioner_type.id}**，这样各处已有的类型 id 引用
     * （从业记录、申请单、评价记录、会员申请类型）都不需要改值。
     */
    @Id
    @Column(name = "`id`")
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 类型名称。同一协会 + 同一主体类型内不重名（应用层校验，DB 无唯一约束）
     */
    @Column(name = "`type_name`")
    private String typeName;
    /**
     * 主体类型：1 人员 2 单位
     */
    @Column(name = "`subject_type`")
    private Integer subjectType;
    /**
     * 该类型的属人 / 属单位表单 id（{@code xhy_form.id}）。
     * 建类型时**复制该主体"基本类型"的表单**（人员→从业人员表单、单位→执业机构表单）生成，
     * 并 {@code setFieldRefId} 把与属人/属单位池同 key 的字段 ref 回池子；基本类型表单缺失时回退
     * {@code FormService.initForm} 按出厂模板生成。
     */
    @Column(name = "`form_id`")
    private Long formId;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    /**
     * 软删标记：bit(1)，0 未删 / 1 已删
     */
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    /**
     * 该类型自身表单对应的主体枚举，建类型时用于 {@code FormService.initForm}。
     * 1 人员 → 从业人员表单；2 单位 → 执业机构表单。
     */
    public SubjectEnum formSubject() {
        Integer subjectType = getSubjectType();
        // subject_type 在库里是 NOT NULL，这里仍做空值保护，避免拆表期间读到半迁移数据时抛 NPE
        return subjectType != null && subjectType == 1 ? SubjectEnum.PRACTITIONER_USER : SubjectEnum.PRACTITIONER_COMPANY;
    }

    /**
     * 建类型时把类型表单里与「属人池 / 属单位池」同 key 的字段 ref 回池子（{@code setFieldRefId} 的目标主体）。
     */
    public SubjectEnum refSubject() {
        Integer subjectType = getSubjectType();
        return subjectType != null && subjectType == 1 ? SubjectEnum.PERSON_FIELD_FORM : SubjectEnum.COMPANY_FIELD_FORM;
    }

    public XhyActorType() {
    }

    /**
     * 主键：应用层 {@code SequenceUtils.getLongSequence()} 生成（非自增）。
     * 迁移时**沿用原 {@code xhy_practitioner_type.id}**，这样各处已有的类型 id 引用
     * （从业记录、申请单、评价记录、会员申请类型）都不需要改值。
     */
    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 类型名称。同一协会 + 同一主体类型内不重名（应用层校验，DB 无唯一约束）
     */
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
     * 该类型的属人 / 属单位表单 id（{@code xhy_form.id}）。
     * 建类型时**复制该主体"基本类型"的表单**（人员→从业人员表单、单位→执业机构表单）生成，
     * 并 {@code setFieldRefId} 把与属人/属单位池同 key 的字段 ref 回池子；基本类型表单缺失时回退
     * {@code FormService.initForm} 按出厂模板生成。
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

    /**
     * 软删标记：bit(1)，0 未删 / 1 已删
     */
    public Boolean getDeleted() {
        return this.deleted;
    }

    /**
     * 主键：应用层 {@code SequenceUtils.getLongSequence()} 生成（非自增）。
     * 迁移时**沿用原 {@code xhy_practitioner_type.id}**，这样各处已有的类型 id 引用
     * （从业记录、申请单、评价记录、会员申请类型）都不需要改值。
     */
    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 类型名称。同一协会 + 同一主体类型内不重名（应用层校验，DB 无唯一约束）
     */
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
     * 该类型的属人 / 属单位表单 id（{@code xhy_form.id}）。
     * 建类型时**复制该主体"基本类型"的表单**（人员→从业人员表单、单位→执业机构表单）生成，
     * 并 {@code setFieldRefId} 把与属人/属单位池同 key 的字段 ref 回池子；基本类型表单缺失时回退
     * {@code FormService.initForm} 按出厂模板生成。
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

    /**
     * 软删标记：bit(1)，0 未删 / 1 已删
     */
    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyActorType)) return false;
        final XhyActorType other = (XhyActorType) o;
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
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyActorType;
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
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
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
        return "XhyActorType(id=" + this.getId() + ", shId=" + this.getShId() + ", typeName=" + this.getTypeName() + ", subjectType=" + this.getSubjectType() + ", formId=" + this.getFormId() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
