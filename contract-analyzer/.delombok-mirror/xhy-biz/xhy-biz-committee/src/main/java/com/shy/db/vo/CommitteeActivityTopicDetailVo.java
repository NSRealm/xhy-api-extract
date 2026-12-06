package com.shy.db.vo;

import java.io.Serializable;
import java.util.Date;

/**
 * 主题详情出参（GET /admin/committeeActivityTopic/detail）：主题基础信息 + 申请表单定位 + 申请数量 + 配置状态。
 * <p>
 * 申请表单不落主题表（避免与阶段配置两份事实来源），而是由"第一个阶段的第一张任务"派生，
 * 故这里直接给出 applyFormTaskId / applyFormId 供前端「表单字段设置」tab 使用；未初始化阶段配置时两者为空，
 * stageInitialized=false，前端据此提示"请先完成阶段任务配置"。
 */
public class CommitteeActivityTopicDetailVo implements Serializable {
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
     * 发布时间
     */
    private Date publishTime;
    /**
     * 申报截止时间
     */
    private Date deadlineTime;
    /**
     * 关联的活动模板配置id（空 = 未关联，用平台默认设置）
     */
    private Integer settingTemplateId;
    /**
     * 申请数量（总会 = 全量，分支 = 本会）
     */
    private Integer applyCount;
    /**
     * 是否已初始化阶段配置
     */
    private Boolean stageInitialized;
    /**
     * 申请表单所在的任务定义id（xhy_stage_task.id，未初始化时为空）
     */
    private Long applyFormTaskId;
    /**
     * 申请表单id（xhy_form.id，未初始化时为空）
     */
    private Long applyFormId;
    /**
     * 当前是否可发起（已上线且未过截止时间）
     */
    private Boolean canApply;
    private static final long serialVersionUID = 1L;

    public CommitteeActivityTopicDetailVo() {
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
     * 发布时间
     */
    public Date getPublishTime() {
        return this.publishTime;
    }

    /**
     * 申报截止时间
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
     * 申请数量（总会 = 全量，分支 = 本会）
     */
    public Integer getApplyCount() {
        return this.applyCount;
    }

    /**
     * 是否已初始化阶段配置
     */
    public Boolean getStageInitialized() {
        return this.stageInitialized;
    }

    /**
     * 申请表单所在的任务定义id（xhy_stage_task.id，未初始化时为空）
     */
    public Long getApplyFormTaskId() {
        return this.applyFormTaskId;
    }

    /**
     * 申请表单id（xhy_form.id，未初始化时为空）
     */
    public Long getApplyFormId() {
        return this.applyFormId;
    }

    /**
     * 当前是否可发起（已上线且未过截止时间）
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
     * 发布时间
     */
    public void setPublishTime(final Date publishTime) {
        this.publishTime = publishTime;
    }

    /**
     * 申报截止时间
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
     * 申请数量（总会 = 全量，分支 = 本会）
     */
    public void setApplyCount(final Integer applyCount) {
        this.applyCount = applyCount;
    }

    /**
     * 是否已初始化阶段配置
     */
    public void setStageInitialized(final Boolean stageInitialized) {
        this.stageInitialized = stageInitialized;
    }

    /**
     * 申请表单所在的任务定义id（xhy_stage_task.id，未初始化时为空）
     */
    public void setApplyFormTaskId(final Long applyFormTaskId) {
        this.applyFormTaskId = applyFormTaskId;
    }

    /**
     * 申请表单id（xhy_form.id，未初始化时为空）
     */
    public void setApplyFormId(final Long applyFormId) {
        this.applyFormId = applyFormId;
    }

    /**
     * 当前是否可发起（已上线且未过截止时间）
     */
    public void setCanApply(final Boolean canApply) {
        this.canApply = canApply;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CommitteeActivityTopicDetailVo)) return false;
        final CommitteeActivityTopicDetailVo other = (CommitteeActivityTopicDetailVo) o;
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
        final Object this$stageInitialized = this.getStageInitialized();
        final Object other$stageInitialized = other.getStageInitialized();
        if (this$stageInitialized == null ? other$stageInitialized != null : !this$stageInitialized.equals(other$stageInitialized)) return false;
        final Object this$applyFormTaskId = this.getApplyFormTaskId();
        final Object other$applyFormTaskId = other.getApplyFormTaskId();
        if (this$applyFormTaskId == null ? other$applyFormTaskId != null : !this$applyFormTaskId.equals(other$applyFormTaskId)) return false;
        final Object this$applyFormId = this.getApplyFormId();
        final Object other$applyFormId = other.getApplyFormId();
        if (this$applyFormId == null ? other$applyFormId != null : !this$applyFormId.equals(other$applyFormId)) return false;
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
        return other instanceof CommitteeActivityTopicDetailVo;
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
        final Object $stageInitialized = this.getStageInitialized();
        result = result * PRIME + ($stageInitialized == null ? 43 : $stageInitialized.hashCode());
        final Object $applyFormTaskId = this.getApplyFormTaskId();
        result = result * PRIME + ($applyFormTaskId == null ? 43 : $applyFormTaskId.hashCode());
        final Object $applyFormId = this.getApplyFormId();
        result = result * PRIME + ($applyFormId == null ? 43 : $applyFormId.hashCode());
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
        return "CommitteeActivityTopicDetailVo(id=" + this.getId() + ", topicName=" + this.getTopicName() + ", publishStatus=" + this.getPublishStatus() + ", publishTime=" + this.getPublishTime() + ", deadlineTime=" + this.getDeadlineTime() + ", settingTemplateId=" + this.getSettingTemplateId() + ", applyCount=" + this.getApplyCount() + ", stageInitialized=" + this.getStageInitialized() + ", applyFormTaskId=" + this.getApplyFormTaskId() + ", applyFormId=" + this.getApplyFormId() + ", canApply=" + this.getCanApply() + ")";
    }
}
