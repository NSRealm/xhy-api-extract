package com.shy.db.entity;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

/**
 * 活动设置模板：固化报名/支付开票/签到习惯项与独立报名表单。
 */
@Table(name = "`xhy_activity_setting_template`")
public class XhyActivitySettingTemplate implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`name`")
    private String name;
    /**
     * 所属：1总会 2分支机构（全部分支共用）
     */
    @Column(name = "`belong_type`")
    private Integer belongType;
    @Column(name = "`activity_type`")
    private Integer activityType;
    @Column(name = "`form_id`")
    private Long formId;
    /**
     * 设置快照 JSON 字符串，查询条件不走内部字段
     */
    @Column(name = "`settings`")
    private String settings;
    @Column(name = "`source_activity_id`")
    private Integer sourceActivityId;
    @Column(name = "`create_user_id`")
    private Long createUserId;
    @Column(name = "`update_user_id`")
    private Long updateUserId;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    public XhyActivitySettingTemplate() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public String getName() {
        return this.name;
    }

    /**
     * 所属：1总会 2分支机构（全部分支共用）
     */
    public Integer getBelongType() {
        return this.belongType;
    }

    public Integer getActivityType() {
        return this.activityType;
    }

    public Long getFormId() {
        return this.formId;
    }

    /**
     * 设置快照 JSON 字符串，查询条件不走内部字段
     */
    public String getSettings() {
        return this.settings;
    }

    public Integer getSourceActivityId() {
        return this.sourceActivityId;
    }

    public Long getCreateUserId() {
        return this.createUserId;
    }

    public Long getUpdateUserId() {
        return this.updateUserId;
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

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setName(final String name) {
        this.name = name;
    }

    /**
     * 所属：1总会 2分支机构（全部分支共用）
     */
    public void setBelongType(final Integer belongType) {
        this.belongType = belongType;
    }

    public void setActivityType(final Integer activityType) {
        this.activityType = activityType;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    /**
     * 设置快照 JSON 字符串，查询条件不走内部字段
     */
    public void setSettings(final String settings) {
        this.settings = settings;
    }

    public void setSourceActivityId(final Integer sourceActivityId) {
        this.sourceActivityId = sourceActivityId;
    }

    public void setCreateUserId(final Long createUserId) {
        this.createUserId = createUserId;
    }

    public void setUpdateUserId(final Long updateUserId) {
        this.updateUserId = updateUserId;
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
        if (!(o instanceof XhyActivitySettingTemplate)) return false;
        final XhyActivitySettingTemplate other = (XhyActivitySettingTemplate) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$belongType = this.getBelongType();
        final Object other$belongType = other.getBelongType();
        if (this$belongType == null ? other$belongType != null : !this$belongType.equals(other$belongType)) return false;
        final Object this$activityType = this.getActivityType();
        final Object other$activityType = other.getActivityType();
        if (this$activityType == null ? other$activityType != null : !this$activityType.equals(other$activityType)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$sourceActivityId = this.getSourceActivityId();
        final Object other$sourceActivityId = other.getSourceActivityId();
        if (this$sourceActivityId == null ? other$sourceActivityId != null : !this$sourceActivityId.equals(other$sourceActivityId)) return false;
        final Object this$createUserId = this.getCreateUserId();
        final Object other$createUserId = other.getCreateUserId();
        if (this$createUserId == null ? other$createUserId != null : !this$createUserId.equals(other$createUserId)) return false;
        final Object this$updateUserId = this.getUpdateUserId();
        final Object other$updateUserId = other.getUpdateUserId();
        if (this$updateUserId == null ? other$updateUserId != null : !this$updateUserId.equals(other$updateUserId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$name = this.getName();
        final Object other$name = other.getName();
        if (this$name == null ? other$name != null : !this$name.equals(other$name)) return false;
        final Object this$settings = this.getSettings();
        final Object other$settings = other.getSettings();
        if (this$settings == null ? other$settings != null : !this$settings.equals(other$settings)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyActivitySettingTemplate;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $belongType = this.getBelongType();
        result = result * PRIME + ($belongType == null ? 43 : $belongType.hashCode());
        final Object $activityType = this.getActivityType();
        result = result * PRIME + ($activityType == null ? 43 : $activityType.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $sourceActivityId = this.getSourceActivityId();
        result = result * PRIME + ($sourceActivityId == null ? 43 : $sourceActivityId.hashCode());
        final Object $createUserId = this.getCreateUserId();
        result = result * PRIME + ($createUserId == null ? 43 : $createUserId.hashCode());
        final Object $updateUserId = this.getUpdateUserId();
        result = result * PRIME + ($updateUserId == null ? 43 : $updateUserId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $name = this.getName();
        result = result * PRIME + ($name == null ? 43 : $name.hashCode());
        final Object $settings = this.getSettings();
        result = result * PRIME + ($settings == null ? 43 : $settings.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyActivitySettingTemplate(id=" + this.getId() + ", shId=" + this.getShId() + ", name=" + this.getName() + ", belongType=" + this.getBelongType() + ", activityType=" + this.getActivityType() + ", formId=" + this.getFormId() + ", settings=" + this.getSettings() + ", sourceActivityId=" + this.getSourceActivityId() + ", createUserId=" + this.getCreateUserId() + ", updateUserId=" + this.getUpdateUserId() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
