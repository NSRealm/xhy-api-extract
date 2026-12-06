package com.shy.common.dto;

import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.vo.MemberListItem;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description 会员表单信息
 * @createTime 2024年06月21日 14:07:00
 */
public class MemberFormInfo extends OfferFormInfo {
    private Long companyId;
    private Integer showType;
    private Integer memberType;
    private BigDecimal fee;
    private String customFeePriceConfig;
    private Date joinTime;
    private Date payedTo;
    Map<Long, Integer> contactTagMap;
    private List<PractitionerInfo> practitionerList;
    private List<UserIdentityDto> indentityList;
    private List<MemberListItem> offerInfos;

    public Map<String, List<FormAnswerItem>> allAnsMap() {
        return getFormPages().stream().flatMap(e -> e.getPageFieldAnswers().stream()).flatMap(e -> e.getFields().stream()).collect(Collectors.toMap(FormFieldBo::getAnswerMapKey, FormFieldBo::getAnswerItems, (a, b) -> a));
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberFormInfo)) return false;
        final MemberFormInfo other = (MemberFormInfo) o;
        if (!other.canEqual((Object) this)) return false;
        if (!super.equals(o)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$showType = this.getShowType();
        final Object other$showType = other.getShowType();
        if (this$showType == null ? other$showType != null : !this$showType.equals(other$showType)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$fee = this.getFee();
        final Object other$fee = other.getFee();
        if (this$fee == null ? other$fee != null : !this$fee.equals(other$fee)) return false;
        final Object this$customFeePriceConfig = this.getCustomFeePriceConfig();
        final Object other$customFeePriceConfig = other.getCustomFeePriceConfig();
        if (this$customFeePriceConfig == null ? other$customFeePriceConfig != null : !this$customFeePriceConfig.equals(other$customFeePriceConfig)) return false;
        final Object this$joinTime = this.getJoinTime();
        final Object other$joinTime = other.getJoinTime();
        if (this$joinTime == null ? other$joinTime != null : !this$joinTime.equals(other$joinTime)) return false;
        final Object this$payedTo = this.getPayedTo();
        final Object other$payedTo = other.getPayedTo();
        if (this$payedTo == null ? other$payedTo != null : !this$payedTo.equals(other$payedTo)) return false;
        final Object this$contactTagMap = this.getContactTagMap();
        final Object other$contactTagMap = other.getContactTagMap();
        if (this$contactTagMap == null ? other$contactTagMap != null : !this$contactTagMap.equals(other$contactTagMap)) return false;
        final Object this$practitionerList = this.getPractitionerList();
        final Object other$practitionerList = other.getPractitionerList();
        if (this$practitionerList == null ? other$practitionerList != null : !this$practitionerList.equals(other$practitionerList)) return false;
        final Object this$indentityList = this.getIndentityList();
        final Object other$indentityList = other.getIndentityList();
        if (this$indentityList == null ? other$indentityList != null : !this$indentityList.equals(other$indentityList)) return false;
        final Object this$offerInfos = this.getOfferInfos();
        final Object other$offerInfos = other.getOfferInfos();
        if (this$offerInfos == null ? other$offerInfos != null : !this$offerInfos.equals(other$offerInfos)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberFormInfo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = super.hashCode();
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $showType = this.getShowType();
        result = result * PRIME + ($showType == null ? 43 : $showType.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $fee = this.getFee();
        result = result * PRIME + ($fee == null ? 43 : $fee.hashCode());
        final Object $customFeePriceConfig = this.getCustomFeePriceConfig();
        result = result * PRIME + ($customFeePriceConfig == null ? 43 : $customFeePriceConfig.hashCode());
        final Object $joinTime = this.getJoinTime();
        result = result * PRIME + ($joinTime == null ? 43 : $joinTime.hashCode());
        final Object $payedTo = this.getPayedTo();
        result = result * PRIME + ($payedTo == null ? 43 : $payedTo.hashCode());
        final Object $contactTagMap = this.getContactTagMap();
        result = result * PRIME + ($contactTagMap == null ? 43 : $contactTagMap.hashCode());
        final Object $practitionerList = this.getPractitionerList();
        result = result * PRIME + ($practitionerList == null ? 43 : $practitionerList.hashCode());
        final Object $indentityList = this.getIndentityList();
        result = result * PRIME + ($indentityList == null ? 43 : $indentityList.hashCode());
        final Object $offerInfos = this.getOfferInfos();
        result = result * PRIME + ($offerInfos == null ? 43 : $offerInfos.hashCode());
        return result;
    }

    public MemberFormInfo() {
    }

    public Long getCompanyId() {
        return this.companyId;
    }

    public Integer getShowType() {
        return this.showType;
    }

    public Integer getMemberType() {
        return this.memberType;
    }

    public BigDecimal getFee() {
        return this.fee;
    }

    public String getCustomFeePriceConfig() {
        return this.customFeePriceConfig;
    }

    public Date getJoinTime() {
        return this.joinTime;
    }

    public Date getPayedTo() {
        return this.payedTo;
    }

    public Map<Long, Integer> getContactTagMap() {
        return this.contactTagMap;
    }

    public List<PractitionerInfo> getPractitionerList() {
        return this.practitionerList;
    }

    public List<UserIdentityDto> getIndentityList() {
        return this.indentityList;
    }

    public List<MemberListItem> getOfferInfos() {
        return this.offerInfos;
    }

    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    public void setShowType(final Integer showType) {
        this.showType = showType;
    }

    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    public void setFee(final BigDecimal fee) {
        this.fee = fee;
    }

    public void setCustomFeePriceConfig(final String customFeePriceConfig) {
        this.customFeePriceConfig = customFeePriceConfig;
    }

    public void setJoinTime(final Date joinTime) {
        this.joinTime = joinTime;
    }

    public void setPayedTo(final Date payedTo) {
        this.payedTo = payedTo;
    }

    public void setContactTagMap(final Map<Long, Integer> contactTagMap) {
        this.contactTagMap = contactTagMap;
    }

    public void setPractitionerList(final List<PractitionerInfo> practitionerList) {
        this.practitionerList = practitionerList;
    }

    public void setIndentityList(final List<UserIdentityDto> indentityList) {
        this.indentityList = indentityList;
    }

    public void setOfferInfos(final List<MemberListItem> offerInfos) {
        this.offerInfos = offerInfos;
    }

    @Override
    public String toString() {
        return "MemberFormInfo(companyId=" + this.getCompanyId() + ", showType=" + this.getShowType() + ", memberType=" + this.getMemberType() + ", fee=" + this.getFee() + ", customFeePriceConfig=" + this.getCustomFeePriceConfig() + ", joinTime=" + this.getJoinTime() + ", payedTo=" + this.getPayedTo() + ", contactTagMap=" + this.getContactTagMap() + ", practitionerList=" + this.getPractitionerList() + ", indentityList=" + this.getIndentityList() + ", offerInfos=" + this.getOfferInfos() + ")";
    }
}
