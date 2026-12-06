package com.shy.db.entity;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

/**
 * 专委会活动-活动台账主体（xhy_committee_activity）：专委会（分支机构）办活动的业务台账。
 * <p>
 * 与通用阶段任务引擎的关系：本表通过 {@code stage_instance_id} **单向引用** xhy_stage_instance，
 * 通用侧不知道自己服务谁（通用侧零业务字段），阶段推进/任务提交都由通用引擎按实例维度处理。
 * <p>
 * 业务列来源：发起活动时由申请表单答案按字段 {@code fieldProperty}（附录 B 的 ca* 约定）回填，
 * 因此本表**没有** activity_type_id / leader_user_id（本期不接分类字典与用户id，只存名称）。
 */
@Table(name = "`xhy_committee_activity`")
public class XhyCommitteeActivity implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    /**
     * 协会id
     */
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 所属专委会/分支机构（zp_chamber_branch.branch_id，branch_type = 2），取值同发起人登录身份的 adminBranch
     */
    @Column(name = "`branch_id`")
    private Integer branchId;
    /**
     * 所属申报主题id（xhy_committee_activity_topic.id）：发起时必填，决定用哪套阶段配置与申请表单
     */
    @Column(name = "`topic_id`")
    private Long topicId;
    /**
     * 活动名称（发起活动时由申请表单的 caTitle 回填）
     */
    @Column(name = "`title`")
    private String title;
    /**
     * 活动类型名称（由申请表单的 caActivityType 回填；本期不入活动分类字典）
     */
    @Column(name = "`activity_type_name`")
    private String activityTypeName;
    /**
     * 负责人姓名（由 caLeaderName 回填，为空取发起人姓名）
     */
    @Column(name = "`leader_name`")
    private String leaderName;
    /**
     * 活动开始时间（由 caStartTime 回填）
     */
    @Column(name = "`start_time`")
    private Date startTime;
    /**
     * 活动结束时间（由 caEndTime 回填）
     */
    @Column(name = "`end_time`")
    private Date endTime;
    /**
     * 活动地点（由 caAddress 回填）
     */
    @Column(name = "`address`")
    private String address;
    /**
     * 预计规模（人）（由 caPlannedScale 回填）
     */
    @Column(name = "`planned_scale`")
    private Integer plannedScale;
    /**
     * 通用阶段流实例id（xhy_stage_instance.id）：业务 → 通用 单向引用，阶段与任务由通用引擎按实例维护
     */
    @Column(name = "`stage_instance_id`")
    private Long stageInstanceId;
    /**
     * 预留：关联的现有活动id（xhy_activity.id），本期不使用
     */
    @Column(name = "`activity_id`")
    private Long activityId;
    /**
     * 发起人用户id
     */
    @Column(name = "`apply_user_id`")
    private Long applyUserId;
    /**
     * 发起人姓名快照
     */
    @Column(name = "`apply_user_name`")
    private String applyUserName;
    /**
     * 发起时间
     */
    @Column(name = "`apply_time`")
    private Date applyTime;
    /**
     * 逻辑删除：删除活动时同事务软删其阶段流实例
     */
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    private static final long serialVersionUID = 1L;

    public XhyCommitteeActivity() {
    }

    public Long getId() {
        return this.id;
    }

    /**
     * 协会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 所属专委会/分支机构（zp_chamber_branch.branch_id，branch_type = 2），取值同发起人登录身份的 adminBranch
     */
    public Integer getBranchId() {
        return this.branchId;
    }

    /**
     * 所属申报主题id（xhy_committee_activity_topic.id）：发起时必填，决定用哪套阶段配置与申请表单
     */
    public Long getTopicId() {
        return this.topicId;
    }

    /**
     * 活动名称（发起活动时由申请表单的 caTitle 回填）
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * 活动类型名称（由申请表单的 caActivityType 回填；本期不入活动分类字典）
     */
    public String getActivityTypeName() {
        return this.activityTypeName;
    }

    /**
     * 负责人姓名（由 caLeaderName 回填，为空取发起人姓名）
     */
    public String getLeaderName() {
        return this.leaderName;
    }

    /**
     * 活动开始时间（由 caStartTime 回填）
     */
    public Date getStartTime() {
        return this.startTime;
    }

    /**
     * 活动结束时间（由 caEndTime 回填）
     */
    public Date getEndTime() {
        return this.endTime;
    }

    /**
     * 活动地点（由 caAddress 回填）
     */
    public String getAddress() {
        return this.address;
    }

    /**
     * 预计规模（人）（由 caPlannedScale 回填）
     */
    public Integer getPlannedScale() {
        return this.plannedScale;
    }

    /**
     * 通用阶段流实例id（xhy_stage_instance.id）：业务 → 通用 单向引用，阶段与任务由通用引擎按实例维护
     */
    public Long getStageInstanceId() {
        return this.stageInstanceId;
    }

    /**
     * 预留：关联的现有活动id（xhy_activity.id），本期不使用
     */
    public Long getActivityId() {
        return this.activityId;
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
     * 逻辑删除：删除活动时同事务软删其阶段流实例
     */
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

    /**
     * 协会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 所属专委会/分支机构（zp_chamber_branch.branch_id，branch_type = 2），取值同发起人登录身份的 adminBranch
     */
    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    /**
     * 所属申报主题id（xhy_committee_activity_topic.id）：发起时必填，决定用哪套阶段配置与申请表单
     */
    public void setTopicId(final Long topicId) {
        this.topicId = topicId;
    }

    /**
     * 活动名称（发起活动时由申请表单的 caTitle 回填）
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 活动类型名称（由申请表单的 caActivityType 回填；本期不入活动分类字典）
     */
    public void setActivityTypeName(final String activityTypeName) {
        this.activityTypeName = activityTypeName;
    }

    /**
     * 负责人姓名（由 caLeaderName 回填，为空取发起人姓名）
     */
    public void setLeaderName(final String leaderName) {
        this.leaderName = leaderName;
    }

    /**
     * 活动开始时间（由 caStartTime 回填）
     */
    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    /**
     * 活动结束时间（由 caEndTime 回填）
     */
    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    /**
     * 活动地点（由 caAddress 回填）
     */
    public void setAddress(final String address) {
        this.address = address;
    }

    /**
     * 预计规模（人）（由 caPlannedScale 回填）
     */
    public void setPlannedScale(final Integer plannedScale) {
        this.plannedScale = plannedScale;
    }

    /**
     * 通用阶段流实例id（xhy_stage_instance.id）：业务 → 通用 单向引用，阶段与任务由通用引擎按实例维护
     */
    public void setStageInstanceId(final Long stageInstanceId) {
        this.stageInstanceId = stageInstanceId;
    }

    /**
     * 预留：关联的现有活动id（xhy_activity.id），本期不使用
     */
    public void setActivityId(final Long activityId) {
        this.activityId = activityId;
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
     * 逻辑删除：删除活动时同事务软删其阶段流实例
     */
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
        if (!(o instanceof XhyCommitteeActivity)) return false;
        final XhyCommitteeActivity other = (XhyCommitteeActivity) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$topicId = this.getTopicId();
        final Object other$topicId = other.getTopicId();
        if (this$topicId == null ? other$topicId != null : !this$topicId.equals(other$topicId)) return false;
        final Object this$plannedScale = this.getPlannedScale();
        final Object other$plannedScale = other.getPlannedScale();
        if (this$plannedScale == null ? other$plannedScale != null : !this$plannedScale.equals(other$plannedScale)) return false;
        final Object this$stageInstanceId = this.getStageInstanceId();
        final Object other$stageInstanceId = other.getStageInstanceId();
        if (this$stageInstanceId == null ? other$stageInstanceId != null : !this$stageInstanceId.equals(other$stageInstanceId)) return false;
        final Object this$activityId = this.getActivityId();
        final Object other$activityId = other.getActivityId();
        if (this$activityId == null ? other$activityId != null : !this$activityId.equals(other$activityId)) return false;
        final Object this$applyUserId = this.getApplyUserId();
        final Object other$applyUserId = other.getApplyUserId();
        if (this$applyUserId == null ? other$applyUserId != null : !this$applyUserId.equals(other$applyUserId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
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
        final Object this$applyUserName = this.getApplyUserName();
        final Object other$applyUserName = other.getApplyUserName();
        if (this$applyUserName == null ? other$applyUserName != null : !this$applyUserName.equals(other$applyUserName)) return false;
        final Object this$applyTime = this.getApplyTime();
        final Object other$applyTime = other.getApplyTime();
        if (this$applyTime == null ? other$applyTime != null : !this$applyTime.equals(other$applyTime)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyCommitteeActivity;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $topicId = this.getTopicId();
        result = result * PRIME + ($topicId == null ? 43 : $topicId.hashCode());
        final Object $plannedScale = this.getPlannedScale();
        result = result * PRIME + ($plannedScale == null ? 43 : $plannedScale.hashCode());
        final Object $stageInstanceId = this.getStageInstanceId();
        result = result * PRIME + ($stageInstanceId == null ? 43 : $stageInstanceId.hashCode());
        final Object $activityId = this.getActivityId();
        result = result * PRIME + ($activityId == null ? 43 : $activityId.hashCode());
        final Object $applyUserId = this.getApplyUserId();
        result = result * PRIME + ($applyUserId == null ? 43 : $applyUserId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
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
        final Object $applyUserName = this.getApplyUserName();
        result = result * PRIME + ($applyUserName == null ? 43 : $applyUserName.hashCode());
        final Object $applyTime = this.getApplyTime();
        result = result * PRIME + ($applyTime == null ? 43 : $applyTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyCommitteeActivity(id=" + this.getId() + ", shId=" + this.getShId() + ", branchId=" + this.getBranchId() + ", topicId=" + this.getTopicId() + ", title=" + this.getTitle() + ", activityTypeName=" + this.getActivityTypeName() + ", leaderName=" + this.getLeaderName() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", address=" + this.getAddress() + ", plannedScale=" + this.getPlannedScale() + ", stageInstanceId=" + this.getStageInstanceId() + ", activityId=" + this.getActivityId() + ", applyUserId=" + this.getApplyUserId() + ", applyUserName=" + this.getApplyUserName() + ", applyTime=" + this.getApplyTime() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
