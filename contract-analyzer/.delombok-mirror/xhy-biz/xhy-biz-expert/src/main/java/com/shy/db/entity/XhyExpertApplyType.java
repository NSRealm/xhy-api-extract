package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * 专家申请类型：一个专家类型对应一个人员类型与一份申请表模板。
 * 类型本身不持有字段集合——该类型的资料字段来自它关联的人员类型表单（xhy_actor_type.form_id），
 * 专家属性字段仍是全局专家表单上那一份通用配置。
 */
@Table(name = "`xhy_expert_apply_type`")
public class XhyExpertApplyType implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 关联的人员类型id（xhy_actor_type.id）；0=默认专家类型，沿用全局专家表单与模板
     */
    @Column(name = "`actor_type_id`")
    private Long actorTypeId;
    /**
     * 专家类型名称：专家库 tab 名、申请页选项名
     */
    @Column(name = "`type_name`")
    private String typeName;
    /**
     * 该类型的申请表模板；为空表示沿用全局专家表单上的模板
     */
    @Column(name = "`doc_template`")
    private String docTemplate;
    /**
     * 是否启用：停用后不出现在专家库 tab 与申请页选项
     */
    @Column(name = "`enable`")
    private Boolean enable;
    /**
     * 排序号：同租户内独立序列，默认类型恒为最小
     */
    @Column(name = "`sort_order`")
    private Integer sortOrder;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    private static final long serialVersionUID = 1L;

    public XhyExpertApplyType() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 关联的人员类型id（xhy_actor_type.id）；0=默认专家类型，沿用全局专家表单与模板
     */
    public Long getActorTypeId() {
        return this.actorTypeId;
    }

    /**
     * 专家类型名称：专家库 tab 名、申请页选项名
     */
    public String getTypeName() {
        return this.typeName;
    }

    /**
     * 该类型的申请表模板；为空表示沿用全局专家表单上的模板
     */
    public String getDocTemplate() {
        return this.docTemplate;
    }

    /**
     * 是否启用：停用后不出现在专家库 tab 与申请页选项
     */
    public Boolean getEnable() {
        return this.enable;
    }

    /**
     * 排序号：同租户内独立序列，默认类型恒为最小
     */
    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public Boolean getDeleted() {
        return this.deleted;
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

    /**
     * 关联的人员类型id（xhy_actor_type.id）；0=默认专家类型，沿用全局专家表单与模板
     */
    public void setActorTypeId(final Long actorTypeId) {
        this.actorTypeId = actorTypeId;
    }

    /**
     * 专家类型名称：专家库 tab 名、申请页选项名
     */
    public void setTypeName(final String typeName) {
        this.typeName = typeName;
    }

    /**
     * 该类型的申请表模板；为空表示沿用全局专家表单上的模板
     */
    public void setDocTemplate(final String docTemplate) {
        this.docTemplate = docTemplate;
    }

    /**
     * 是否启用：停用后不出现在专家库 tab 与申请页选项
     */
    public void setEnable(final Boolean enable) {
        this.enable = enable;
    }

    /**
     * 排序号：同租户内独立序列，默认类型恒为最小
     */
    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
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
        if (!(o instanceof XhyExpertApplyType)) return false;
        final XhyExpertApplyType other = (XhyExpertApplyType) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$actorTypeId = this.getActorTypeId();
        final Object other$actorTypeId = other.getActorTypeId();
        if (this$actorTypeId == null ? other$actorTypeId != null : !this$actorTypeId.equals(other$actorTypeId)) return false;
        final Object this$enable = this.getEnable();
        final Object other$enable = other.getEnable();
        if (this$enable == null ? other$enable != null : !this$enable.equals(other$enable)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$typeName = this.getTypeName();
        final Object other$typeName = other.getTypeName();
        if (this$typeName == null ? other$typeName != null : !this$typeName.equals(other$typeName)) return false;
        final Object this$docTemplate = this.getDocTemplate();
        final Object other$docTemplate = other.getDocTemplate();
        if (this$docTemplate == null ? other$docTemplate != null : !this$docTemplate.equals(other$docTemplate)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyExpertApplyType;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $actorTypeId = this.getActorTypeId();
        result = result * PRIME + ($actorTypeId == null ? 43 : $actorTypeId.hashCode());
        final Object $enable = this.getEnable();
        result = result * PRIME + ($enable == null ? 43 : $enable.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $typeName = this.getTypeName();
        result = result * PRIME + ($typeName == null ? 43 : $typeName.hashCode());
        final Object $docTemplate = this.getDocTemplate();
        result = result * PRIME + ($docTemplate == null ? 43 : $docTemplate.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyExpertApplyType(id=" + this.getId() + ", shId=" + this.getShId() + ", actorTypeId=" + this.getActorTypeId() + ", typeName=" + this.getTypeName() + ", docTemplate=" + this.getDocTemplate() + ", enable=" + this.getEnable() + ", sortOrder=" + this.getSortOrder() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
