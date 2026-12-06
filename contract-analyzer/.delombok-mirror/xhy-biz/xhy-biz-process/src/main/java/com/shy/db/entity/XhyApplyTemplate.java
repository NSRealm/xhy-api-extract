package com.shy.db.entity;

import com.shy.common.dto.TenantShIdBody;
import com.shy.common.itfc.HasSort;
import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

/**
 * 申请中心模板（办事项配置）
 */
@Table(name = "`xhy_apply_template`")
public class XhyApplyTemplate implements Serializable, HasSort<Long>, TenantShIdBody {
    @Id
    @Column(name = "`id`")
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`title`")
    @NotNull(message = "模板名称不能为空！")
    private String title;
    @Column(name = "`icon_img`")
    private String iconImg;
    /**
     * ProcessTypeEnum.type
     */
    @Column(name = "`process_type`")
    @NotNull(message = "流程类型不能为空！")
    private Integer processType;
    /**
     * 业务关联 id，含义随 process_type（如 OA 为 xhy_oa_template.id）
     */
    @Column(name = "`biz_ref_id`")
    private Long bizRefId;
    /**
     * 绑定的流程模板ID（当前退会申请使用）
     */
    @Column(name = "`process_template_id`")
    private Integer processTemplateId;
    /**
     * 0 用户 1 会员 2 管理员
     */
    @Column(name = "`apply_role`")
    private Integer applyRole;
    /**
     * 0 总会 -1 不限制 -2 所有分支机构 其他为 branchId
     */
    @Column(name = "`apply_branch`")
    private Integer applyBranch;
    @Column(name = "`online`")
    private Boolean online;
    @Column(name = "`sort_order`")
    private Integer sortOrder;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    /**
     * 关联业务展示名（列表回填，非库字段）
     */
    @Transient
    private String bizRefName;
    private static final long serialVersionUID = 1L;

    public XhyApplyTemplate() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public String getTitle() {
        return this.title;
    }

    public String getIconImg() {
        return this.iconImg;
    }

    /**
     * ProcessTypeEnum.type
     */
    public Integer getProcessType() {
        return this.processType;
    }

    /**
     * 业务关联 id，含义随 process_type（如 OA 为 xhy_oa_template.id）
     */
    public Long getBizRefId() {
        return this.bizRefId;
    }

    /**
     * 绑定的流程模板ID（当前退会申请使用）
     */
    public Integer getProcessTemplateId() {
        return this.processTemplateId;
    }

    /**
     * 0 用户 1 会员 2 管理员
     */
    public Integer getApplyRole() {
        return this.applyRole;
    }

    /**
     * 0 总会 -1 不限制 -2 所有分支机构 其他为 branchId
     */
    public Integer getApplyBranch() {
        return this.applyBranch;
    }

    public Boolean getOnline() {
        return this.online;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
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
     * 关联业务展示名（列表回填，非库字段）
     */
    public String getBizRefName() {
        return this.bizRefName;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setIconImg(final String iconImg) {
        this.iconImg = iconImg;
    }

    /**
     * ProcessTypeEnum.type
     */
    public void setProcessType(final Integer processType) {
        this.processType = processType;
    }

    /**
     * 业务关联 id，含义随 process_type（如 OA 为 xhy_oa_template.id）
     */
    public void setBizRefId(final Long bizRefId) {
        this.bizRefId = bizRefId;
    }

    /**
     * 绑定的流程模板ID（当前退会申请使用）
     */
    public void setProcessTemplateId(final Integer processTemplateId) {
        this.processTemplateId = processTemplateId;
    }

    /**
     * 0 用户 1 会员 2 管理员
     */
    public void setApplyRole(final Integer applyRole) {
        this.applyRole = applyRole;
    }

    /**
     * 0 总会 -1 不限制 -2 所有分支机构 其他为 branchId
     */
    public void setApplyBranch(final Integer applyBranch) {
        this.applyBranch = applyBranch;
    }

    public void setOnline(final Boolean online) {
        this.online = online;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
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
     * 关联业务展示名（列表回填，非库字段）
     */
    public void setBizRefName(final String bizRefName) {
        this.bizRefName = bizRefName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyApplyTemplate)) return false;
        final XhyApplyTemplate other = (XhyApplyTemplate) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$processType = this.getProcessType();
        final Object other$processType = other.getProcessType();
        if (this$processType == null ? other$processType != null : !this$processType.equals(other$processType)) return false;
        final Object this$bizRefId = this.getBizRefId();
        final Object other$bizRefId = other.getBizRefId();
        if (this$bizRefId == null ? other$bizRefId != null : !this$bizRefId.equals(other$bizRefId)) return false;
        final Object this$processTemplateId = this.getProcessTemplateId();
        final Object other$processTemplateId = other.getProcessTemplateId();
        if (this$processTemplateId == null ? other$processTemplateId != null : !this$processTemplateId.equals(other$processTemplateId)) return false;
        final Object this$applyRole = this.getApplyRole();
        final Object other$applyRole = other.getApplyRole();
        if (this$applyRole == null ? other$applyRole != null : !this$applyRole.equals(other$applyRole)) return false;
        final Object this$applyBranch = this.getApplyBranch();
        final Object other$applyBranch = other.getApplyBranch();
        if (this$applyBranch == null ? other$applyBranch != null : !this$applyBranch.equals(other$applyBranch)) return false;
        final Object this$online = this.getOnline();
        final Object other$online = other.getOnline();
        if (this$online == null ? other$online != null : !this$online.equals(other$online)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$iconImg = this.getIconImg();
        final Object other$iconImg = other.getIconImg();
        if (this$iconImg == null ? other$iconImg != null : !this$iconImg.equals(other$iconImg)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$bizRefName = this.getBizRefName();
        final Object other$bizRefName = other.getBizRefName();
        if (this$bizRefName == null ? other$bizRefName != null : !this$bizRefName.equals(other$bizRefName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyApplyTemplate;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $processType = this.getProcessType();
        result = result * PRIME + ($processType == null ? 43 : $processType.hashCode());
        final Object $bizRefId = this.getBizRefId();
        result = result * PRIME + ($bizRefId == null ? 43 : $bizRefId.hashCode());
        final Object $processTemplateId = this.getProcessTemplateId();
        result = result * PRIME + ($processTemplateId == null ? 43 : $processTemplateId.hashCode());
        final Object $applyRole = this.getApplyRole();
        result = result * PRIME + ($applyRole == null ? 43 : $applyRole.hashCode());
        final Object $applyBranch = this.getApplyBranch();
        result = result * PRIME + ($applyBranch == null ? 43 : $applyBranch.hashCode());
        final Object $online = this.getOnline();
        result = result * PRIME + ($online == null ? 43 : $online.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $iconImg = this.getIconImg();
        result = result * PRIME + ($iconImg == null ? 43 : $iconImg.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $bizRefName = this.getBizRefName();
        result = result * PRIME + ($bizRefName == null ? 43 : $bizRefName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyApplyTemplate(id=" + this.getId() + ", shId=" + this.getShId() + ", title=" + this.getTitle() + ", iconImg=" + this.getIconImg() + ", processType=" + this.getProcessType() + ", bizRefId=" + this.getBizRefId() + ", processTemplateId=" + this.getProcessTemplateId() + ", applyRole=" + this.getApplyRole() + ", applyBranch=" + this.getApplyBranch() + ", online=" + this.getOnline() + ", sortOrder=" + this.getSortOrder() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", bizRefName=" + this.getBizRefName() + ")";
    }
}
