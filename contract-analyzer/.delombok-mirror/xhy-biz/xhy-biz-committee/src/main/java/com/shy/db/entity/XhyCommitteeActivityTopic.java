package com.shy.db.entity;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

/**
 * 专委会活动-申报主题（xhy_committee_activity_topic）：一次申报活动的"主题"。
 * <p>
 * 与台账记录的关系：主题 1 : N {@link XhyCommitteeActivity}（台账记录持 topic_id 单向引用）；
 * 与通用阶段引擎的关系：主题 id 作为 {@code xhy_stage.config_owner_id}（配置归属）—— 每个主题一套
 * 阶段配置与申请表单，通用引擎不认识本表。
 * <p>
 * 状态只有两态：0 已下线 / 1 已上线（新建默认 0）。下线后分支机构完全看不到该主题，但已发起的
 * 台账记录仍走「我的申请」继续流程（主题状态不参与台账详情/提交校验，只在「发起」时校验）。
 */
@Table(name = "`xhy_committee_activity_topic`")
public class XhyCommitteeActivityTopic implements Serializable {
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
     * 主题名称（同租户未删除范围内不可重复）
     */
    @Column(name = "`topic_name`")
    private String topicName;
    /**
     * 上下线：0已下线 1已上线（新建默认下线，配好阶段与表单后再上线）
     */
    @Column(name = "`publish_status`")
    private Integer publishStatus;
    /**
     * 发布时间（点上线时由后端自动打点，重复上线刷新为最近一次上线时间）
     */
    @Column(name = "`publish_time`")
    private Date publishTime;
    /**
     * 申报截止时间（选填：空 = 不限制；过期后仅禁止新发起，不改 publish_status）
     */
    @Column(name = "`deadline_time`")
    private Date deadlineTime;
    /**
     * 关联的活动模板配置id（xhy_activity_setting_template.id）：选填，空 = 用平台默认设置。
     * 模板的活动类别会锁定本主题发起活动的类别；创建活动时由后端按此取模板，套用设置快照与报名表单。
     */
    @Column(name = "`setting_template_id`")
    private Integer settingTemplateId;
    /**
     * 创建人用户id
     */
    @Column(name = "`create_user_id`")
    private Long createUserId;
    /**
     * 最后修改人用户id
     */
    @Column(name = "`update_user_id`")
    private Long updateUserId;
    /**
     * 逻辑删除
     */
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    private static final long serialVersionUID = 1L;

    public XhyCommitteeActivityTopic() {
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
     * 主题名称（同租户未删除范围内不可重复）
     */
    public String getTopicName() {
        return this.topicName;
    }

    /**
     * 上下线：0已下线 1已上线（新建默认下线，配好阶段与表单后再上线）
     */
    public Integer getPublishStatus() {
        return this.publishStatus;
    }

    /**
     * 发布时间（点上线时由后端自动打点，重复上线刷新为最近一次上线时间）
     */
    public Date getPublishTime() {
        return this.publishTime;
    }

    /**
     * 申报截止时间（选填：空 = 不限制；过期后仅禁止新发起，不改 publish_status）
     */
    public Date getDeadlineTime() {
        return this.deadlineTime;
    }

    /**
     * 关联的活动模板配置id（xhy_activity_setting_template.id）：选填，空 = 用平台默认设置。
     * 模板的活动类别会锁定本主题发起活动的类别；创建活动时由后端按此取模板，套用设置快照与报名表单。
     */
    public Integer getSettingTemplateId() {
        return this.settingTemplateId;
    }

    /**
     * 创建人用户id
     */
    public Long getCreateUserId() {
        return this.createUserId;
    }

    /**
     * 最后修改人用户id
     */
    public Long getUpdateUserId() {
        return this.updateUserId;
    }

    /**
     * 逻辑删除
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
     * 主题名称（同租户未删除范围内不可重复）
     */
    public void setTopicName(final String topicName) {
        this.topicName = topicName;
    }

    /**
     * 上下线：0已下线 1已上线（新建默认下线，配好阶段与表单后再上线）
     */
    public void setPublishStatus(final Integer publishStatus) {
        this.publishStatus = publishStatus;
    }

    /**
     * 发布时间（点上线时由后端自动打点，重复上线刷新为最近一次上线时间）
     */
    public void setPublishTime(final Date publishTime) {
        this.publishTime = publishTime;
    }

    /**
     * 申报截止时间（选填：空 = 不限制；过期后仅禁止新发起，不改 publish_status）
     */
    public void setDeadlineTime(final Date deadlineTime) {
        this.deadlineTime = deadlineTime;
    }

    /**
     * 关联的活动模板配置id（xhy_activity_setting_template.id）：选填，空 = 用平台默认设置。
     * 模板的活动类别会锁定本主题发起活动的类别；创建活动时由后端按此取模板，套用设置快照与报名表单。
     */
    public void setSettingTemplateId(final Integer settingTemplateId) {
        this.settingTemplateId = settingTemplateId;
    }

    /**
     * 创建人用户id
     */
    public void setCreateUserId(final Long createUserId) {
        this.createUserId = createUserId;
    }

    /**
     * 最后修改人用户id
     */
    public void setUpdateUserId(final Long updateUserId) {
        this.updateUserId = updateUserId;
    }

    /**
     * 逻辑删除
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
        if (!(o instanceof XhyCommitteeActivityTopic)) return false;
        final XhyCommitteeActivityTopic other = (XhyCommitteeActivityTopic) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$publishStatus = this.getPublishStatus();
        final Object other$publishStatus = other.getPublishStatus();
        if (this$publishStatus == null ? other$publishStatus != null : !this$publishStatus.equals(other$publishStatus)) return false;
        final Object this$settingTemplateId = this.getSettingTemplateId();
        final Object other$settingTemplateId = other.getSettingTemplateId();
        if (this$settingTemplateId == null ? other$settingTemplateId != null : !this$settingTemplateId.equals(other$settingTemplateId)) return false;
        final Object this$createUserId = this.getCreateUserId();
        final Object other$createUserId = other.getCreateUserId();
        if (this$createUserId == null ? other$createUserId != null : !this$createUserId.equals(other$createUserId)) return false;
        final Object this$updateUserId = this.getUpdateUserId();
        final Object other$updateUserId = other.getUpdateUserId();
        if (this$updateUserId == null ? other$updateUserId != null : !this$updateUserId.equals(other$updateUserId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$topicName = this.getTopicName();
        final Object other$topicName = other.getTopicName();
        if (this$topicName == null ? other$topicName != null : !this$topicName.equals(other$topicName)) return false;
        final Object this$publishTime = this.getPublishTime();
        final Object other$publishTime = other.getPublishTime();
        if (this$publishTime == null ? other$publishTime != null : !this$publishTime.equals(other$publishTime)) return false;
        final Object this$deadlineTime = this.getDeadlineTime();
        final Object other$deadlineTime = other.getDeadlineTime();
        if (this$deadlineTime == null ? other$deadlineTime != null : !this$deadlineTime.equals(other$deadlineTime)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyCommitteeActivityTopic;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $publishStatus = this.getPublishStatus();
        result = result * PRIME + ($publishStatus == null ? 43 : $publishStatus.hashCode());
        final Object $settingTemplateId = this.getSettingTemplateId();
        result = result * PRIME + ($settingTemplateId == null ? 43 : $settingTemplateId.hashCode());
        final Object $createUserId = this.getCreateUserId();
        result = result * PRIME + ($createUserId == null ? 43 : $createUserId.hashCode());
        final Object $updateUserId = this.getUpdateUserId();
        result = result * PRIME + ($updateUserId == null ? 43 : $updateUserId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $topicName = this.getTopicName();
        result = result * PRIME + ($topicName == null ? 43 : $topicName.hashCode());
        final Object $publishTime = this.getPublishTime();
        result = result * PRIME + ($publishTime == null ? 43 : $publishTime.hashCode());
        final Object $deadlineTime = this.getDeadlineTime();
        result = result * PRIME + ($deadlineTime == null ? 43 : $deadlineTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyCommitteeActivityTopic(id=" + this.getId() + ", shId=" + this.getShId() + ", topicName=" + this.getTopicName() + ", publishStatus=" + this.getPublishStatus() + ", publishTime=" + this.getPublishTime() + ", deadlineTime=" + this.getDeadlineTime() + ", settingTemplateId=" + this.getSettingTemplateId() + ", createUserId=" + this.getCreateUserId() + ", updateUserId=" + this.getUpdateUserId() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
