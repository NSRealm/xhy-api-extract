package com.shy.db.entity;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

/**
 * 主体 ↔ 类型 的归属关系。
 * <p>
 * 一行表示「这个主体（人 / 单位）属于这个类型」。它替代了原来寄生在 {@code xhy_practitioner} 上的
 * {@code subject_id + type} 两个列 —— 那两列要求「不用从业也要有类型」的人凭空造一条从业记录。
 * <p>
 * 两条关键约定：
 * <ol>
 *   <li><b>不放 status 字段</b>：关联是否有效只看 {@code deleted}。</li>
 *   <li><b>不随审核状态失效</b>：撤审 / 离库 / 退会都**不软删关联** —— 关联是「主体域的事实」（这人就属于医生类型），
 *       审核状态是「从业域的判断」，各管各的。因此「查从业人员」这类场景必须自己带上
 *       {@code xhy_practitioner.audit_status = 1} 条件。</li>
 * </ol>
 * 另外：本表与 {@code xhy_practitioner} **共享 id（1:1）**，两边 id 都是 {@code SequenceUtils.getLongSequence()} 生成的
 * 应用 id，因此从业记录与关联行能一一对应、且不需要额外列关联。
 */
@Table(name = "`xhy_actor_type_ref`")
public class XhyActorTypeRef implements Serializable {
    /**
     * 主键：与 {@code xhy_practitioner.id} 相同（1:1）。
     * 迁移时取从业记录的 id；新建时与从业记录用同一个 {@code SequenceUtils.getLongSequence()} 值。
     */
    @Id
    @Column(name = "`id`")
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 主体类型：1 人员（此时 {@code subject_id} 是 userId）2 单位（此时 {@code subject_id} 是 companyId）
     */
    @Column(name = "`subject_type`")
    private Integer subjectType;
    /**
     * 主体 id：subjectType = 1 时为 {@code xhy_user.id}；= 2 时为 {@code xhy_company.id}
     */
    @Column(name = "`subject_id`")
    private Long subjectId;
    /**
     * 基础类型 id（{@code xhy_actor_type.id}）
     */
    @Column(name = "`type_id`")
    private Long typeId;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    /**
     * 软删标记：1 = 关联已解除（行保留，列值不清空）。
     * 注意：审核状态变化（撤审 / 离库 / 退会）**不会**把它置 1。
     */
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    public XhyActorTypeRef() {
    }

    /**
     * 主键：与 {@code xhy_practitioner.id} 相同（1:1）。
     * 迁移时取从业记录的 id；新建时与从业记录用同一个 {@code SequenceUtils.getLongSequence()} 值。
     */
    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 主体类型：1 人员（此时 {@code subject_id} 是 userId）2 单位（此时 {@code subject_id} 是 companyId）
     */
    public Integer getSubjectType() {
        return this.subjectType;
    }

    /**
     * 主体 id：subjectType = 1 时为 {@code xhy_user.id}；= 2 时为 {@code xhy_company.id}
     */
    public Long getSubjectId() {
        return this.subjectId;
    }

    /**
     * 基础类型 id（{@code xhy_actor_type.id}）
     */
    public Long getTypeId() {
        return this.typeId;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 软删标记：1 = 关联已解除（行保留，列值不清空）。
     * 注意：审核状态变化（撤审 / 离库 / 退会）**不会**把它置 1。
     */
    public Boolean getDeleted() {
        return this.deleted;
    }

    /**
     * 主键：与 {@code xhy_practitioner.id} 相同（1:1）。
     * 迁移时取从业记录的 id；新建时与从业记录用同一个 {@code SequenceUtils.getLongSequence()} 值。
     */
    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 主体类型：1 人员（此时 {@code subject_id} 是 userId）2 单位（此时 {@code subject_id} 是 companyId）
     */
    public void setSubjectType(final Integer subjectType) {
        this.subjectType = subjectType;
    }

    /**
     * 主体 id：subjectType = 1 时为 {@code xhy_user.id}；= 2 时为 {@code xhy_company.id}
     */
    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    /**
     * 基础类型 id（{@code xhy_actor_type.id}）
     */
    public void setTypeId(final Long typeId) {
        this.typeId = typeId;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 软删标记：1 = 关联已解除（行保留，列值不清空）。
     * 注意：审核状态变化（撤审 / 离库 / 退会）**不会**把它置 1。
     */
    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyActorTypeRef)) return false;
        final XhyActorTypeRef other = (XhyActorTypeRef) o;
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
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$typeId = this.getTypeId();
        final Object other$typeId = other.getTypeId();
        if (this$typeId == null ? other$typeId != null : !this$typeId.equals(other$typeId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyActorTypeRef;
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
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $typeId = this.getTypeId();
        result = result * PRIME + ($typeId == null ? 43 : $typeId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyActorTypeRef(id=" + this.getId() + ", shId=" + this.getShId() + ", subjectType=" + this.getSubjectType() + ", subjectId=" + this.getSubjectId() + ", typeId=" + this.getTypeId() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
