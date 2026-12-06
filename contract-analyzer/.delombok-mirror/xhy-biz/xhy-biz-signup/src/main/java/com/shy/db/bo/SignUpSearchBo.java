package com.shy.db.bo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.shy.db.dto.SignUpSearchDto;
import java.util.Arrays;
import java.util.List;

/**
 * @Description 报名列表搜索
 */
public class SignUpSearchBo extends SignUpSearchDto {
    private List<Long> userIds;
    private List<Long> actUserIds;
    private Long suId;
    private Long formId;
    /**
     * 非活动列表排序场景：1课程，2考试。
     */
    private Integer nonActivitySortType;
    /**
     * 精确报名状态；仅用于不能套用活动状态分组语义的非活动列表。
     */
    private Integer exactRegistrationStatus;

    /**
     * 可排序字段：与报名列表列配置里可点的列保持一致（签到标签 / 签到时间 / 报名时间 / 单位 / 职务），
     * 另含非活动列表（课程、考试）的报名时间与准考证号。
     * 顺序与 XhySignUpUserMapper 的排序片段逐条对应，白名单外的列没有对应 ORDER BY 分支。
     */
    @Override
    @JsonIgnore
    public List<String> getSortableFields() {
        return Arrays.asList("tagName", "checkTime", "registrationTime", "companyName", "jobName", "createTime", "drawNo");
    }

    public SignUpSearchBo() {
    }

    public List<Long> getUserIds() {
        return this.userIds;
    }

    public List<Long> getActUserIds() {
        return this.actUserIds;
    }

    public Long getSuId() {
        return this.suId;
    }

    public Long getFormId() {
        return this.formId;
    }

    /**
     * 非活动列表排序场景：1课程，2考试。
     */
    public Integer getNonActivitySortType() {
        return this.nonActivitySortType;
    }

    /**
     * 精确报名状态；仅用于不能套用活动状态分组语义的非活动列表。
     */
    public Integer getExactRegistrationStatus() {
        return this.exactRegistrationStatus;
    }

    public void setUserIds(final List<Long> userIds) {
        this.userIds = userIds;
    }

    public void setActUserIds(final List<Long> actUserIds) {
        this.actUserIds = actUserIds;
    }

    public void setSuId(final Long suId) {
        this.suId = suId;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    /**
     * 非活动列表排序场景：1课程，2考试。
     */
    public void setNonActivitySortType(final Integer nonActivitySortType) {
        this.nonActivitySortType = nonActivitySortType;
    }

    /**
     * 精确报名状态；仅用于不能套用活动状态分组语义的非活动列表。
     */
    public void setExactRegistrationStatus(final Integer exactRegistrationStatus) {
        this.exactRegistrationStatus = exactRegistrationStatus;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SignUpSearchBo)) return false;
        final SignUpSearchBo other = (SignUpSearchBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$suId = this.getSuId();
        final Object other$suId = other.getSuId();
        if (this$suId == null ? other$suId != null : !this$suId.equals(other$suId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$nonActivitySortType = this.getNonActivitySortType();
        final Object other$nonActivitySortType = other.getNonActivitySortType();
        if (this$nonActivitySortType == null ? other$nonActivitySortType != null : !this$nonActivitySortType.equals(other$nonActivitySortType)) return false;
        final Object this$exactRegistrationStatus = this.getExactRegistrationStatus();
        final Object other$exactRegistrationStatus = other.getExactRegistrationStatus();
        if (this$exactRegistrationStatus == null ? other$exactRegistrationStatus != null : !this$exactRegistrationStatus.equals(other$exactRegistrationStatus)) return false;
        final Object this$userIds = this.getUserIds();
        final Object other$userIds = other.getUserIds();
        if (this$userIds == null ? other$userIds != null : !this$userIds.equals(other$userIds)) return false;
        final Object this$actUserIds = this.getActUserIds();
        final Object other$actUserIds = other.getActUserIds();
        if (this$actUserIds == null ? other$actUserIds != null : !this$actUserIds.equals(other$actUserIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SignUpSearchBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $suId = this.getSuId();
        result = result * PRIME + ($suId == null ? 43 : $suId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $nonActivitySortType = this.getNonActivitySortType();
        result = result * PRIME + ($nonActivitySortType == null ? 43 : $nonActivitySortType.hashCode());
        final Object $exactRegistrationStatus = this.getExactRegistrationStatus();
        result = result * PRIME + ($exactRegistrationStatus == null ? 43 : $exactRegistrationStatus.hashCode());
        final Object $userIds = this.getUserIds();
        result = result * PRIME + ($userIds == null ? 43 : $userIds.hashCode());
        final Object $actUserIds = this.getActUserIds();
        result = result * PRIME + ($actUserIds == null ? 43 : $actUserIds.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SignUpSearchBo(userIds=" + this.getUserIds() + ", actUserIds=" + this.getActUserIds() + ", suId=" + this.getSuId() + ", formId=" + this.getFormId() + ", nonActivitySortType=" + this.getNonActivitySortType() + ", exactRegistrationStatus=" + this.getExactRegistrationStatus() + ")";
    }
}
