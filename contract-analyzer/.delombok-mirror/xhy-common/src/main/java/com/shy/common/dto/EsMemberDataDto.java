package com.shy.common.dto;

import com.shy.common.bo.FormAnswerItem;
import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @Description
 * @createTime 2025年09月12日 17:39:00
 */
public class EsMemberDataDto {
    private Long memberId;
    private String memberName;
    private Map<String, List<FormAnswerItem>> memberAnsMap;
    private Map<String, List<FormAnswerItem>> userAnsMap;
    private Map<String, List<FormAnswerItem>> companyAnsMap;
    private Boolean deleted;

    public EsMemberDataDto() {
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public String getMemberName() {
        return this.memberName;
    }

    public Map<String, List<FormAnswerItem>> getMemberAnsMap() {
        return this.memberAnsMap;
    }

    public Map<String, List<FormAnswerItem>> getUserAnsMap() {
        return this.userAnsMap;
    }

    public Map<String, List<FormAnswerItem>> getCompanyAnsMap() {
        return this.companyAnsMap;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setMemberName(final String memberName) {
        this.memberName = memberName;
    }

    public void setMemberAnsMap(final Map<String, List<FormAnswerItem>> memberAnsMap) {
        this.memberAnsMap = memberAnsMap;
    }

    public void setUserAnsMap(final Map<String, List<FormAnswerItem>> userAnsMap) {
        this.userAnsMap = userAnsMap;
    }

    public void setCompanyAnsMap(final Map<String, List<FormAnswerItem>> companyAnsMap) {
        this.companyAnsMap = companyAnsMap;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof EsMemberDataDto)) return false;
        final EsMemberDataDto other = (EsMemberDataDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$memberName = this.getMemberName();
        final Object other$memberName = other.getMemberName();
        if (this$memberName == null ? other$memberName != null : !this$memberName.equals(other$memberName)) return false;
        final Object this$memberAnsMap = this.getMemberAnsMap();
        final Object other$memberAnsMap = other.getMemberAnsMap();
        if (this$memberAnsMap == null ? other$memberAnsMap != null : !this$memberAnsMap.equals(other$memberAnsMap)) return false;
        final Object this$userAnsMap = this.getUserAnsMap();
        final Object other$userAnsMap = other.getUserAnsMap();
        if (this$userAnsMap == null ? other$userAnsMap != null : !this$userAnsMap.equals(other$userAnsMap)) return false;
        final Object this$companyAnsMap = this.getCompanyAnsMap();
        final Object other$companyAnsMap = other.getCompanyAnsMap();
        if (this$companyAnsMap == null ? other$companyAnsMap != null : !this$companyAnsMap.equals(other$companyAnsMap)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof EsMemberDataDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $memberName = this.getMemberName();
        result = result * PRIME + ($memberName == null ? 43 : $memberName.hashCode());
        final Object $memberAnsMap = this.getMemberAnsMap();
        result = result * PRIME + ($memberAnsMap == null ? 43 : $memberAnsMap.hashCode());
        final Object $userAnsMap = this.getUserAnsMap();
        result = result * PRIME + ($userAnsMap == null ? 43 : $userAnsMap.hashCode());
        final Object $companyAnsMap = this.getCompanyAnsMap();
        result = result * PRIME + ($companyAnsMap == null ? 43 : $companyAnsMap.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "EsMemberDataDto(memberId=" + this.getMemberId() + ", memberName=" + this.getMemberName() + ", memberAnsMap=" + this.getMemberAnsMap() + ", userAnsMap=" + this.getUserAnsMap() + ", companyAnsMap=" + this.getCompanyAnsMap() + ", deleted=" + this.getDeleted() + ")";
    }
}
