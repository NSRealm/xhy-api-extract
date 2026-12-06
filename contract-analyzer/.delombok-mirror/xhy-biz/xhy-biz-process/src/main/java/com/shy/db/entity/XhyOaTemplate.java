package com.shy.db.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import javax.validation.constraints.NotNull;

@Table(name = "`xhy_oa_template`")
public class XhyOaTemplate implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 流程模板ID
     */
    @Column(name = "`process_template_id`")
    private Integer processTemplateId;
    /**
     * 流程模板ID
     */
    @Column(name = "`form_id`")
    private Long formId;
    /**
     * 表单名称
     */
    @Column(name = "`title`")
    @NotNull(message = "表单名称不能为空！")
    private String title;
    /**
     * 是否上线
     */
    @Column(name = "`online`")
    private Boolean online;
    /**
     * 权限：0 用户 1 会员 2 管理员
     */
    @Column(name = "`apply_role`")
    private Integer applyRole;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    public XhyOaTemplate() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 流程模板ID
     */
    public Integer getProcessTemplateId() {
        return this.processTemplateId;
    }

    /**
     * 流程模板ID
     */
    public Long getFormId() {
        return this.formId;
    }

    /**
     * 表单名称
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * 是否上线
     */
    public Boolean getOnline() {
        return this.online;
    }

    /**
     * 权限：0 用户 1 会员 2 管理员
     */
    public Integer getApplyRole() {
        return this.applyRole;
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

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 流程模板ID
     */
    public void setProcessTemplateId(final Integer processTemplateId) {
        this.processTemplateId = processTemplateId;
    }

    /**
     * 流程模板ID
     */
    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    /**
     * 表单名称
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 是否上线
     */
    public void setOnline(final Boolean online) {
        this.online = online;
    }

    /**
     * 权限：0 用户 1 会员 2 管理员
     */
    public void setApplyRole(final Integer applyRole) {
        this.applyRole = applyRole;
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

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyOaTemplate)) return false;
        final XhyOaTemplate other = (XhyOaTemplate) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$processTemplateId = this.getProcessTemplateId();
        final Object other$processTemplateId = other.getProcessTemplateId();
        if (this$processTemplateId == null ? other$processTemplateId != null : !this$processTemplateId.equals(other$processTemplateId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$online = this.getOnline();
        final Object other$online = other.getOnline();
        if (this$online == null ? other$online != null : !this$online.equals(other$online)) return false;
        final Object this$applyRole = this.getApplyRole();
        final Object other$applyRole = other.getApplyRole();
        if (this$applyRole == null ? other$applyRole != null : !this$applyRole.equals(other$applyRole)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyOaTemplate;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $processTemplateId = this.getProcessTemplateId();
        result = result * PRIME + ($processTemplateId == null ? 43 : $processTemplateId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $online = this.getOnline();
        result = result * PRIME + ($online == null ? 43 : $online.hashCode());
        final Object $applyRole = this.getApplyRole();
        result = result * PRIME + ($applyRole == null ? 43 : $applyRole.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyOaTemplate(id=" + this.getId() + ", shId=" + this.getShId() + ", processTemplateId=" + this.getProcessTemplateId() + ", formId=" + this.getFormId() + ", title=" + this.getTitle() + ", online=" + this.getOnline() + ", applyRole=" + this.getApplyRole() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
