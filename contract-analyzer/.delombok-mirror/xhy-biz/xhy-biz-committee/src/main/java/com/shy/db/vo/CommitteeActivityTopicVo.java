package com.shy.db.vo;

import java.io.Serializable;
import java.util.Date;

/**
 * 申报主题列表行（GET /admin/committeeActivityTopic/list，字段名与前端一致）。
 * <p>
 * canApply 由后端算好（已上线且未过截止时间）：前端只认这个字段决定是否渲染「发起」，
 * 避免把"能不能发起"的判断散落在前端多处（截止时间在列表里也可能被格式化丢失时区）。
 */
public class CommitteeActivityTopicVo implements Serializable {
    /**
     * 主题id
     */
    private Long id;
    /**
     * 主题名称
     */
    private String topicName;
    /**
     * 上下线：0已下线 1已上线
     */
    private Integer publishStatus;
    /**
     * 发布时间（上线自动打点）
     */
    private Date publishTime;
    /**
     * 申报截止时间（空 = 不限制）
     */
    private Date deadlineTime;
    /**
     * 关联的活动模板配置id（空 = 未关联，用平台默认设置）
     */
    private Integer settingTemplateId;
    /**
     * 申请数量：总会视角 = 该主题下全部专委会的申请数；分支机构视角 = 本会申请数。
     * 0 时前端显示「—」。
     */
    private Integer applyCount;
    /**
     * 当前是否可发起（已上线 且 未过截止时间）；分支机构端据此渲染「发起」
     */
    private Boolean canApply;
    private static final long serialVersionUID = 1L;

    public CommitteeActivityTopicVo() {
    }

    /**
     * 主题id
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 主题名称
     */
    public String getTopicName() {
        return this.topicName;
    }

    /**
     * 上下线：0已下线 1已上线
     */
    public Integer getPublishStatus() {
        return this.publishStatus;
    }

    /**
     * 发布时间（上线自动打点）
     */
    public Date getPublishTime() {
        return this.publishTime;
    }

    /**
     * 申报截止时间（空 = 不限制）
     */
    public Date getDeadlineTime() {
        return this.deadlineTime;
    }

    /**
     * 关联的活动模板配置id（空 = 未关联，用平台默认设置）
     */
    public Integer getSettingTemplateId() {
        return this.settingTemplateId;
    }

    /**
     * 申请数量：总会视角 = 该主题下全部专委会的申请数；分支机构视角 = 本会申请数。
     * 0 时前端显示「—」。
     */
    public Integer getApplyCount() {
        return this.applyCount;
    }

    /**
     * 当前是否可发起（已上线 且 未过截止时间）；分支机构端据此渲染「发起」
     */
    public Boolean getCanApply() {
        return this.canApply;
    }

    /**
     * 主题id
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 主题名称
     */
    public void setTopicName(final String topicName) {
        this.topicName = topicName;
    }

    /**
     * 上下线：0已下线 1已上线
     */
    public void setPublishStatus(final Integer publishStatus) {
        this.publishStatus = publishStatus;
    }

    /**
     * 发布时间（上线自动打点）
     */
    public void setPublishTime(final Date publishTime) {
        this.publishTime = publishTime;
    }

    /**
     * 申报截止时间（空 = 不限制）
     */
    public void setDeadlineTime(final Date deadlineTime) {
        this.deadlineTime = deadlineTime;
    }

    /**
     * 关联的活动模板配置id（空 = 未关联，用平台默认设置）
     */
    public void setSettingTemplateId(final Integer settingTemplateId) {
        this.settingTemplateId = settingTemplateId;
    }

    /**
     * 申请数量：总会视角 = 该主题下全部专委会的申请数；分支机构视角 = 本会申请数。
     * 0 时前端显示「—」。
     */
    public void setApplyCount(final Integer applyCount) {
        this.applyCount = applyCount;
    }

    /**
     * 当前是否可发起（已上线 且 未过截止时间）；分支机构端据此渲染「发起」
     */
    public void setCanApply(final Boolean canApply) {
        this.canApply = canApply;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CommitteeActivityTopicVo)) return false;
        final CommitteeActivityTopicVo other = (CommitteeActivityTopicVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$publishStatus = this.getPublishStatus();
        final Object other$publishStatus = other.getPublishStatus();
        if (this$publishStatus == null ? other$publishStatus != null : !this$publishStatus.equals(other$publishStatus)) return false;
        final Object this$settingTemplateId = this.getSettingTemplateId();
        final Object other$settingTemplateId = other.getSettingTemplateId();
        if (this$settingTemplateId == null ? other$settingTemplateId != null : !this$settingTemplateId.equals(other$settingTemplateId)) return false;
        final Object this$applyCount = this.getApplyCount();
        final Object other$applyCount = other.getApplyCount();
        if (this$applyCount == null ? other$applyCount != null : !this$applyCount.equals(other$applyCount)) return false;
        final Object this$canApply = this.getCanApply();
        final Object other$canApply = other.getCanApply();
        if (this$canApply == null ? other$canApply != null : !this$canApply.equals(other$canApply)) return false;
        final Object this$topicName = this.getTopicName();
        final Object other$topicName = other.getTopicName();
        if (this$topicName == null ? other$topicName != null : !this$topicName.equals(other$topicName)) return false;
        final Object this$publishTime = this.getPublishTime();
        final Object other$publishTime = other.getPublishTime();
        if (this$publishTime == null ? other$publishTime != null : !this$publishTime.equals(other$publishTime)) return false;
        final Object this$deadlineTime = this.getDeadlineTime();
        final Object other$deadlineTime = other.getDeadlineTime();
        if (this$deadlineTime == null ? other$deadlineTime != null : !this$deadlineTime.equals(other$deadlineTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CommitteeActivityTopicVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $publishStatus = this.getPublishStatus();
        result = result * PRIME + ($publishStatus == null ? 43 : $publishStatus.hashCode());
        final Object $settingTemplateId = this.getSettingTemplateId();
        result = result * PRIME + ($settingTemplateId == null ? 43 : $settingTemplateId.hashCode());
        final Object $applyCount = this.getApplyCount();
        result = result * PRIME + ($applyCount == null ? 43 : $applyCount.hashCode());
        final Object $canApply = this.getCanApply();
        result = result * PRIME + ($canApply == null ? 43 : $canApply.hashCode());
        final Object $topicName = this.getTopicName();
        result = result * PRIME + ($topicName == null ? 43 : $topicName.hashCode());
        final Object $publishTime = this.getPublishTime();
        result = result * PRIME + ($publishTime == null ? 43 : $publishTime.hashCode());
        final Object $deadlineTime = this.getDeadlineTime();
        result = result * PRIME + ($deadlineTime == null ? 43 : $deadlineTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CommitteeActivityTopicVo(id=" + this.getId() + ", topicName=" + this.getTopicName() + ", publishStatus=" + this.getPublishStatus() + ", publishTime=" + this.getPublishTime() + ", deadlineTime=" + this.getDeadlineTime() + ", settingTemplateId=" + this.getSettingTemplateId() + ", applyCount=" + this.getApplyCount() + ", canApply=" + this.getCanApply() + ")";
    }
}
