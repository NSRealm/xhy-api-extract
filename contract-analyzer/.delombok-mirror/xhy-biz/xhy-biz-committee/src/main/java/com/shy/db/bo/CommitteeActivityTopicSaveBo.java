package com.shy.db.bo;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.Date;

/**
 * 主题新增/编辑入参（POST /admin/committeeActivityTopic/save，JSON body）。
 * <p>
 * id 为空 = 新增（默认下线状态，配好阶段与字段后再上线）；非空 = 编辑（只允许改名称与截止时间，
 * 状态走独立的上下线接口，避免"保存时顺手改状态"导致发布动作没有前置校验）。
 */
public class CommitteeActivityTopicSaveBo implements Serializable {
    /**
     * 主题id（空 = 新增）
     */
    private Long id;
    /**
     * 主题名称（必填，同租户未删除范围内不可重复）
     */
    @NotBlank(message = "主题名称不能为空！")
    @Size(max = 100, message = "主题名称不能超过100个字符！")
    private String topicName;
    /**
     * 申报截止时间（选填，可清空；只限制新发起，不影响在途申请）
     */
    private Date deadlineTime;
    /**
     * 关联的活动模板配置id（选填，可清空 = 平台默认；只能选总会所属模板，且类别不能是考级活动）。
     * 本主题发起活动时按它套用设置与报名表单，模板类别同时锁定活动类别。
     */
    private Integer settingTemplateId;
    private static final long serialVersionUID = 1L;

    public CommitteeActivityTopicSaveBo() {
    }

    /**
     * 主题id（空 = 新增）
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 主题名称（必填，同租户未删除范围内不可重复）
     */
    public String getTopicName() {
        return this.topicName;
    }

    /**
     * 申报截止时间（选填，可清空；只限制新发起，不影响在途申请）
     */
    public Date getDeadlineTime() {
        return this.deadlineTime;
    }

    /**
     * 关联的活动模板配置id（选填，可清空 = 平台默认；只能选总会所属模板，且类别不能是考级活动）。
     * 本主题发起活动时按它套用设置与报名表单，模板类别同时锁定活动类别。
     */
    public Integer getSettingTemplateId() {
        return this.settingTemplateId;
    }

    /**
     * 主题id（空 = 新增）
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 主题名称（必填，同租户未删除范围内不可重复）
     */
    public void setTopicName(final String topicName) {
        this.topicName = topicName;
    }

    /**
     * 申报截止时间（选填，可清空；只限制新发起，不影响在途申请）
     */
    public void setDeadlineTime(final Date deadlineTime) {
        this.deadlineTime = deadlineTime;
    }

    /**
     * 关联的活动模板配置id（选填，可清空 = 平台默认；只能选总会所属模板，且类别不能是考级活动）。
     * 本主题发起活动时按它套用设置与报名表单，模板类别同时锁定活动类别。
     */
    public void setSettingTemplateId(final Integer settingTemplateId) {
        this.settingTemplateId = settingTemplateId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CommitteeActivityTopicSaveBo)) return false;
        final CommitteeActivityTopicSaveBo other = (CommitteeActivityTopicSaveBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$settingTemplateId = this.getSettingTemplateId();
        final Object other$settingTemplateId = other.getSettingTemplateId();
        if (this$settingTemplateId == null ? other$settingTemplateId != null : !this$settingTemplateId.equals(other$settingTemplateId)) return false;
        final Object this$topicName = this.getTopicName();
        final Object other$topicName = other.getTopicName();
        if (this$topicName == null ? other$topicName != null : !this$topicName.equals(other$topicName)) return false;
        final Object this$deadlineTime = this.getDeadlineTime();
        final Object other$deadlineTime = other.getDeadlineTime();
        if (this$deadlineTime == null ? other$deadlineTime != null : !this$deadlineTime.equals(other$deadlineTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CommitteeActivityTopicSaveBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $settingTemplateId = this.getSettingTemplateId();
        result = result * PRIME + ($settingTemplateId == null ? 43 : $settingTemplateId.hashCode());
        final Object $topicName = this.getTopicName();
        result = result * PRIME + ($topicName == null ? 43 : $topicName.hashCode());
        final Object $deadlineTime = this.getDeadlineTime();
        result = result * PRIME + ($deadlineTime == null ? 43 : $deadlineTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CommitteeActivityTopicSaveBo(id=" + this.getId() + ", topicName=" + this.getTopicName() + ", deadlineTime=" + this.getDeadlineTime() + ", settingTemplateId=" + this.getSettingTemplateId() + ")";
    }
}
