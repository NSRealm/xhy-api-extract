package com.shy.db.vo;

import java.io.Serializable;
import java.util.Date;

/**
 * 专委会活动台账 VO（GET /admin/committeeActivity/list 与 detail 的 activity 出参，字段名与前端一致）：
 * 业务列 + 通用阶段流实例的"当前阶段/实例状态"（列表由 XML JOIN 取，详情由业务表 + 通用实例详情取）。
 */
public class CommitteeActivityVo implements Serializable {
    /**
     * 活动id（xhy_committee_activity.id）
     */
    private Long id;
    /**
     * 活动名称
     */
    private String title;
    /**
     * 所属申报主题id
     */
    private Long topicId;
    /**
     * 所属申报主题名称（列表由 XML JOIN 主题表取；「我的申请」跨主题时就是靠它区分）
     */
    private String topicName;
    /**
     * 已关联的活动名称（创建过活动时由详情接口回填；为空表示尚未创建活动）
     */
    private String activityTitle;
    /**
     * 已关联的活动id（xhy_activity.id；为空表示尚未创建活动）
     */
    private Long activityId;
    /**
     * 所属专委会/分支机构id（zp_chamber_branch.branch_id）
     */
    private Integer branchId;
    /**
     * 专委会名称：台账列表由业务 Service 批量回填（分支机构表属 member 域，不跨域 JOIN）；
     * 详情接口不回填，前端按 branchId 兜底展示。查不到（机构已删）时留空，由前端显示 "—"。
     */
    private String branchName;
    /**
     * 活动类型名称（申请表单 caActivityType 回填）
     */
    private String activityTypeName;
    /**
     * 负责人姓名
     */
    private String leaderName;
    /**
     * 活动开始时间
     */
    private Date startTime;
    /**
     * 活动结束时间
     */
    private Date endTime;
    /**
     * 活动地点
     */
    private String address;
    /**
     * 预计规模（人）
     */
    private Integer plannedScale;
    /**
     * 通用阶段流实例id（xhy_stage_instance.id）：详情页兜底取实例用
     */
    private Long stageInstanceId;
    /**
     * 当前阶段（实例阶段id，xhy_stage_instance_stage_snapshot.id）
     */
    private Long stageId;
    /**
     * 当前阶段名称快照
     */
    private String stageName;
    /**
     * 实例状态（StageInstanceStateEnum）：1进行中 2已完成（业务侧即已归档）
     */
    private Integer state;
    /**
     * 待处理份数（台账列表「待处理」角标，bug8102 意见一）：
     * 总会视角 = 待确认（提交记录 status=1，等总会处理）份数；
     * 分支机构视角 = 已退回（status=3，等专委会重提）份数。
     * 由业务 Service 对本页实例批量统计回填，0 表示无待处理（前端不显示角标）。
     */
    private Integer pendingCount;
    /**
     * 发起人用户id
     */
    private Long applyUserId;
    /**
     * 发起人姓名快照
     */
    private String applyUserName;
    /**
     * 发起时间
     */
    private Date applyTime;
    /**
     * 所属主题关联的活动模板摘要（仅详情接口回填；未关联或模板已失效为空）。
     * 创建活动页据此锁定活动类别、把「报名方式」等模板决定的项置灰。
     */
    private CommitteeActivityTopicTemplateVo topicSettingTemplate;
    /**
     * 所属主题关联了活动模板、但模板已取不到（被软删/跨租户）时为 true。
     * 与 topicSettingTemplate 为空的区别：空可能是"本来就没关联"，前端不能只凭空值判断失效；
     * 该标记为 true 时创建页要明确提示去主题里重选模板，并禁止保存（保存必然被后端拒绝）。
     */
    private Boolean topicSettingTemplateInvalid;
    private static final long serialVersionUID = 1L;

    public CommitteeActivityVo() {
    }

    /**
     * 活动id（xhy_committee_activity.id）
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 活动名称
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * 所属申报主题id
     */
    public Long getTopicId() {
        return this.topicId;
    }

    /**
     * 所属申报主题名称（列表由 XML JOIN 主题表取；「我的申请」跨主题时就是靠它区分）
     */
    public String getTopicName() {
        return this.topicName;
    }

    /**
     * 已关联的活动名称（创建过活动时由详情接口回填；为空表示尚未创建活动）
     */
    public String getActivityTitle() {
        return this.activityTitle;
    }

    /**
     * 已关联的活动id（xhy_activity.id；为空表示尚未创建活动）
     */
    public Long getActivityId() {
        return this.activityId;
    }

    /**
     * 所属专委会/分支机构id（zp_chamber_branch.branch_id）
     */
    public Integer getBranchId() {
        return this.branchId;
    }

    /**
     * 专委会名称：台账列表由业务 Service 批量回填（分支机构表属 member 域，不跨域 JOIN）；
     * 详情接口不回填，前端按 branchId 兜底展示。查不到（机构已删）时留空，由前端显示 "—"。
     */
    public String getBranchName() {
        return this.branchName;
    }

    /**
     * 活动类型名称（申请表单 caActivityType 回填）
     */
    public String getActivityTypeName() {
        return this.activityTypeName;
    }

    /**
     * 负责人姓名
     */
    public String getLeaderName() {
        return this.leaderName;
    }

    /**
     * 活动开始时间
     */
    public Date getStartTime() {
        return this.startTime;
    }

    /**
     * 活动结束时间
     */
    public Date getEndTime() {
        return this.endTime;
    }

    /**
     * 活动地点
     */
    public String getAddress() {
        return this.address;
    }

    /**
     * 预计规模（人）
     */
    public Integer getPlannedScale() {
        return this.plannedScale;
    }

    /**
     * 通用阶段流实例id（xhy_stage_instance.id）：详情页兜底取实例用
     */
    public Long getStageInstanceId() {
        return this.stageInstanceId;
    }

    /**
     * 当前阶段（实例阶段id，xhy_stage_instance_stage_snapshot.id）
     */
    public Long getStageId() {
        return this.stageId;
    }

    /**
     * 当前阶段名称快照
     */
    public String getStageName() {
        return this.stageName;
    }

    /**
     * 实例状态（StageInstanceStateEnum）：1进行中 2已完成（业务侧即已归档）
     */
    public Integer getState() {
        return this.state;
    }

    /**
     * 待处理份数（台账列表「待处理」角标，bug8102 意见一）：
     * 总会视角 = 待确认（提交记录 status=1，等总会处理）份数；
     * 分支机构视角 = 已退回（status=3，等专委会重提）份数。
     * 由业务 Service 对本页实例批量统计回填，0 表示无待处理（前端不显示角标）。
     */
    public Integer getPendingCount() {
        return this.pendingCount;
    }

    /**
     * 发起人用户id
     */
    public Long getApplyUserId() {
        return this.applyUserId;
    }

    /**
     * 发起人姓名快照
     */
    public String getApplyUserName() {
        return this.applyUserName;
    }

    /**
     * 发起时间
     */
    public Date getApplyTime() {
        return this.applyTime;
    }

    /**
     * 所属主题关联的活动模板摘要（仅详情接口回填；未关联或模板已失效为空）。
     * 创建活动页据此锁定活动类别、把「报名方式」等模板决定的项置灰。
     */
    public CommitteeActivityTopicTemplateVo getTopicSettingTemplate() {
        return this.topicSettingTemplate;
    }

    /**
     * 所属主题关联了活动模板、但模板已取不到（被软删/跨租户）时为 true。
     * 与 topicSettingTemplate 为空的区别：空可能是"本来就没关联"，前端不能只凭空值判断失效；
     * 该标记为 true 时创建页要明确提示去主题里重选模板，并禁止保存（保存必然被后端拒绝）。
     */
    public Boolean getTopicSettingTemplateInvalid() {
        return this.topicSettingTemplateInvalid;
    }

    /**
     * 活动id（xhy_committee_activity.id）
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 活动名称
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 所属申报主题id
     */
    public void setTopicId(final Long topicId) {
        this.topicId = topicId;
    }

    /**
     * 所属申报主题名称（列表由 XML JOIN 主题表取；「我的申请」跨主题时就是靠它区分）
     */
    public void setTopicName(final String topicName) {
        this.topicName = topicName;
    }

    /**
     * 已关联的活动名称（创建过活动时由详情接口回填；为空表示尚未创建活动）
     */
    public void setActivityTitle(final String activityTitle) {
        this.activityTitle = activityTitle;
    }

    /**
     * 已关联的活动id（xhy_activity.id；为空表示尚未创建活动）
     */
    public void setActivityId(final Long activityId) {
        this.activityId = activityId;
    }

    /**
     * 所属专委会/分支机构id（zp_chamber_branch.branch_id）
     */
    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    /**
     * 专委会名称：台账列表由业务 Service 批量回填（分支机构表属 member 域，不跨域 JOIN）；
     * 详情接口不回填，前端按 branchId 兜底展示。查不到（机构已删）时留空，由前端显示 "—"。
     */
    public void setBranchName(final String branchName) {
        this.branchName = branchName;
    }

    /**
     * 活动类型名称（申请表单 caActivityType 回填）
     */
    public void setActivityTypeName(final String activityTypeName) {
        this.activityTypeName = activityTypeName;
    }

    /**
     * 负责人姓名
     */
    public void setLeaderName(final String leaderName) {
        this.leaderName = leaderName;
    }

    /**
     * 活动开始时间
     */
    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    /**
     * 活动结束时间
     */
    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    /**
     * 活动地点
     */
    public void setAddress(final String address) {
        this.address = address;
    }

    /**
     * 预计规模（人）
     */
    public void setPlannedScale(final Integer plannedScale) {
        this.plannedScale = plannedScale;
    }

    /**
     * 通用阶段流实例id（xhy_stage_instance.id）：详情页兜底取实例用
     */
    public void setStageInstanceId(final Long stageInstanceId) {
        this.stageInstanceId = stageInstanceId;
    }

    /**
     * 当前阶段（实例阶段id，xhy_stage_instance_stage_snapshot.id）
     */
    public void setStageId(final Long stageId) {
        this.stageId = stageId;
    }

    /**
     * 当前阶段名称快照
     */
    public void setStageName(final String stageName) {
        this.stageName = stageName;
    }

    /**
     * 实例状态（StageInstanceStateEnum）：1进行中 2已完成（业务侧即已归档）
     */
    public void setState(final Integer state) {
        this.state = state;
    }

    /**
     * 待处理份数（台账列表「待处理」角标，bug8102 意见一）：
     * 总会视角 = 待确认（提交记录 status=1，等总会处理）份数；
     * 分支机构视角 = 已退回（status=3，等专委会重提）份数。
     * 由业务 Service 对本页实例批量统计回填，0 表示无待处理（前端不显示角标）。
     */
    public void setPendingCount(final Integer pendingCount) {
        this.pendingCount = pendingCount;
    }

    /**
     * 发起人用户id
     */
    public void setApplyUserId(final Long applyUserId) {
        this.applyUserId = applyUserId;
    }

    /**
     * 发起人姓名快照
     */
    public void setApplyUserName(final String applyUserName) {
        this.applyUserName = applyUserName;
    }

    /**
     * 发起时间
     */
    public void setApplyTime(final Date applyTime) {
        this.applyTime = applyTime;
    }

    /**
     * 所属主题关联的活动模板摘要（仅详情接口回填；未关联或模板已失效为空）。
     * 创建活动页据此锁定活动类别、把「报名方式」等模板决定的项置灰。
     */
    public void setTopicSettingTemplate(final CommitteeActivityTopicTemplateVo topicSettingTemplate) {
        this.topicSettingTemplate = topicSettingTemplate;
    }

    /**
     * 所属主题关联了活动模板、但模板已取不到（被软删/跨租户）时为 true。
     * 与 topicSettingTemplate 为空的区别：空可能是"本来就没关联"，前端不能只凭空值判断失效；
     * 该标记为 true 时创建页要明确提示去主题里重选模板，并禁止保存（保存必然被后端拒绝）。
     */
    public void setTopicSettingTemplateInvalid(final Boolean topicSettingTemplateInvalid) {
        this.topicSettingTemplateInvalid = topicSettingTemplateInvalid;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CommitteeActivityVo)) return false;
        final CommitteeActivityVo other = (CommitteeActivityVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$topicId = this.getTopicId();
        final Object other$topicId = other.getTopicId();
        if (this$topicId == null ? other$topicId != null : !this$topicId.equals(other$topicId)) return false;
        final Object this$activityId = this.getActivityId();
        final Object other$activityId = other.getActivityId();
        if (this$activityId == null ? other$activityId != null : !this$activityId.equals(other$activityId)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$plannedScale = this.getPlannedScale();
        final Object other$plannedScale = other.getPlannedScale();
        if (this$plannedScale == null ? other$plannedScale != null : !this$plannedScale.equals(other$plannedScale)) return false;
        final Object this$stageInstanceId = this.getStageInstanceId();
        final Object other$stageInstanceId = other.getStageInstanceId();
        if (this$stageInstanceId == null ? other$stageInstanceId != null : !this$stageInstanceId.equals(other$stageInstanceId)) return false;
        final Object this$stageId = this.getStageId();
        final Object other$stageId = other.getStageId();
        if (this$stageId == null ? other$stageId != null : !this$stageId.equals(other$stageId)) return false;
        final Object this$state = this.getState();
        final Object other$state = other.getState();
        if (this$state == null ? other$state != null : !this$state.equals(other$state)) return false;
        final Object this$pendingCount = this.getPendingCount();
        final Object other$pendingCount = other.getPendingCount();
        if (this$pendingCount == null ? other$pendingCount != null : !this$pendingCount.equals(other$pendingCount)) return false;
        final Object this$applyUserId = this.getApplyUserId();
        final Object other$applyUserId = other.getApplyUserId();
        if (this$applyUserId == null ? other$applyUserId != null : !this$applyUserId.equals(other$applyUserId)) return false;
        final Object this$topicSettingTemplateInvalid = this.getTopicSettingTemplateInvalid();
        final Object other$topicSettingTemplateInvalid = other.getTopicSettingTemplateInvalid();
        if (this$topicSettingTemplateInvalid == null ? other$topicSettingTemplateInvalid != null : !this$topicSettingTemplateInvalid.equals(other$topicSettingTemplateInvalid)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$topicName = this.getTopicName();
        final Object other$topicName = other.getTopicName();
        if (this$topicName == null ? other$topicName != null : !this$topicName.equals(other$topicName)) return false;
        final Object this$activityTitle = this.getActivityTitle();
        final Object other$activityTitle = other.getActivityTitle();
        if (this$activityTitle == null ? other$activityTitle != null : !this$activityTitle.equals(other$activityTitle)) return false;
        final Object this$branchName = this.getBranchName();
        final Object other$branchName = other.getBranchName();
        if (this$branchName == null ? other$branchName != null : !this$branchName.equals(other$branchName)) return false;
        final Object this$activityTypeName = this.getActivityTypeName();
        final Object other$activityTypeName = other.getActivityTypeName();
        if (this$activityTypeName == null ? other$activityTypeName != null : !this$activityTypeName.equals(other$activityTypeName)) return false;
        final Object this$leaderName = this.getLeaderName();
        final Object other$leaderName = other.getLeaderName();
        if (this$leaderName == null ? other$leaderName != null : !this$leaderName.equals(other$leaderName)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        final Object this$address = this.getAddress();
        final Object other$address = other.getAddress();
        if (this$address == null ? other$address != null : !this$address.equals(other$address)) return false;
        final Object this$stageName = this.getStageName();
        final Object other$stageName = other.getStageName();
        if (this$stageName == null ? other$stageName != null : !this$stageName.equals(other$stageName)) return false;
        final Object this$applyUserName = this.getApplyUserName();
        final Object other$applyUserName = other.getApplyUserName();
        if (this$applyUserName == null ? other$applyUserName != null : !this$applyUserName.equals(other$applyUserName)) return false;
        final Object this$applyTime = this.getApplyTime();
        final Object other$applyTime = other.getApplyTime();
        if (this$applyTime == null ? other$applyTime != null : !this$applyTime.equals(other$applyTime)) return false;
        final Object this$topicSettingTemplate = this.getTopicSettingTemplate();
        final Object other$topicSettingTemplate = other.getTopicSettingTemplate();
        if (this$topicSettingTemplate == null ? other$topicSettingTemplate != null : !this$topicSettingTemplate.equals(other$topicSettingTemplate)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CommitteeActivityVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $topicId = this.getTopicId();
        result = result * PRIME + ($topicId == null ? 43 : $topicId.hashCode());
        final Object $activityId = this.getActivityId();
        result = result * PRIME + ($activityId == null ? 43 : $activityId.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $plannedScale = this.getPlannedScale();
        result = result * PRIME + ($plannedScale == null ? 43 : $plannedScale.hashCode());
        final Object $stageInstanceId = this.getStageInstanceId();
        result = result * PRIME + ($stageInstanceId == null ? 43 : $stageInstanceId.hashCode());
        final Object $stageId = this.getStageId();
        result = result * PRIME + ($stageId == null ? 43 : $stageId.hashCode());
        final Object $state = this.getState();
        result = result * PRIME + ($state == null ? 43 : $state.hashCode());
        final Object $pendingCount = this.getPendingCount();
        result = result * PRIME + ($pendingCount == null ? 43 : $pendingCount.hashCode());
        final Object $applyUserId = this.getApplyUserId();
        result = result * PRIME + ($applyUserId == null ? 43 : $applyUserId.hashCode());
        final Object $topicSettingTemplateInvalid = this.getTopicSettingTemplateInvalid();
        result = result * PRIME + ($topicSettingTemplateInvalid == null ? 43 : $topicSettingTemplateInvalid.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $topicName = this.getTopicName();
        result = result * PRIME + ($topicName == null ? 43 : $topicName.hashCode());
        final Object $activityTitle = this.getActivityTitle();
        result = result * PRIME + ($activityTitle == null ? 43 : $activityTitle.hashCode());
        final Object $branchName = this.getBranchName();
        result = result * PRIME + ($branchName == null ? 43 : $branchName.hashCode());
        final Object $activityTypeName = this.getActivityTypeName();
        result = result * PRIME + ($activityTypeName == null ? 43 : $activityTypeName.hashCode());
        final Object $leaderName = this.getLeaderName();
        result = result * PRIME + ($leaderName == null ? 43 : $leaderName.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        final Object $address = this.getAddress();
        result = result * PRIME + ($address == null ? 43 : $address.hashCode());
        final Object $stageName = this.getStageName();
        result = result * PRIME + ($stageName == null ? 43 : $stageName.hashCode());
        final Object $applyUserName = this.getApplyUserName();
        result = result * PRIME + ($applyUserName == null ? 43 : $applyUserName.hashCode());
        final Object $applyTime = this.getApplyTime();
        result = result * PRIME + ($applyTime == null ? 43 : $applyTime.hashCode());
        final Object $topicSettingTemplate = this.getTopicSettingTemplate();
        result = result * PRIME + ($topicSettingTemplate == null ? 43 : $topicSettingTemplate.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CommitteeActivityVo(id=" + this.getId() + ", title=" + this.getTitle() + ", topicId=" + this.getTopicId() + ", topicName=" + this.getTopicName() + ", activityTitle=" + this.getActivityTitle() + ", activityId=" + this.getActivityId() + ", branchId=" + this.getBranchId() + ", branchName=" + this.getBranchName() + ", activityTypeName=" + this.getActivityTypeName() + ", leaderName=" + this.getLeaderName() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", address=" + this.getAddress() + ", plannedScale=" + this.getPlannedScale() + ", stageInstanceId=" + this.getStageInstanceId() + ", stageId=" + this.getStageId() + ", stageName=" + this.getStageName() + ", state=" + this.getState() + ", pendingCount=" + this.getPendingCount() + ", applyUserId=" + this.getApplyUserId() + ", applyUserName=" + this.getApplyUserName() + ", applyTime=" + this.getApplyTime() + ", topicSettingTemplate=" + this.getTopicSettingTemplate() + ", topicSettingTemplateInvalid=" + this.getTopicSettingTemplateInvalid() + ")";
    }
}
