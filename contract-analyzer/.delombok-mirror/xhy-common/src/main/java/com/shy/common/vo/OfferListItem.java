package com.shy.common.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.shy.common.annotation.Desensitization;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.enums.DesensitizationTypeEnum;
import com.shy.common.itfc.ListColumnItem;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/12/6
 */
public class OfferListItem extends MemberListItem {
    private Integer offerStatus;
    private String departReason;
    private String departAttachment;
    @JsonIgnore
    private Long mcId;
    @JsonIgnore
    private String ownAvatar;
    @JsonIgnore
    private String offerJobName;
    @JsonIgnore
    private String memberJobName;
    @JsonIgnore
    private String headerCompanyName;
    @JsonIgnore
    private Integer headerMemberType;

    @Override
    public Long getId() {
        return getOfferId();
    }

    public OfferListItem() {
    }

    public Integer getOfferStatus() {
        return this.offerStatus;
    }

    public String getDepartReason() {
        return this.departReason;
    }

    public String getDepartAttachment() {
        return this.departAttachment;
    }

    public Long getMcId() {
        return this.mcId;
    }

    public String getOwnAvatar() {
        return this.ownAvatar;
    }

    public String getOfferJobName() {
        return this.offerJobName;
    }

    public String getMemberJobName() {
        return this.memberJobName;
    }

    public String getHeaderCompanyName() {
        return this.headerCompanyName;
    }

    public Integer getHeaderMemberType() {
        return this.headerMemberType;
    }

    public void setOfferStatus(final Integer offerStatus) {
        this.offerStatus = offerStatus;
    }

    public void setDepartReason(final String departReason) {
        this.departReason = departReason;
    }

    public void setDepartAttachment(final String departAttachment) {
        this.departAttachment = departAttachment;
    }

    @JsonIgnore
    public void setMcId(final Long mcId) {
        this.mcId = mcId;
    }

    @JsonIgnore
    public void setOwnAvatar(final String ownAvatar) {
        this.ownAvatar = ownAvatar;
    }

    @JsonIgnore
    public void setOfferJobName(final String offerJobName) {
        this.offerJobName = offerJobName;
    }

    @JsonIgnore
    public void setMemberJobName(final String memberJobName) {
        this.memberJobName = memberJobName;
    }

    @JsonIgnore
    public void setHeaderCompanyName(final String headerCompanyName) {
        this.headerCompanyName = headerCompanyName;
    }

    @JsonIgnore
    public void setHeaderMemberType(final Integer headerMemberType) {
        this.headerMemberType = headerMemberType;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof OfferListItem)) return false;
        final OfferListItem other = (OfferListItem) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$offerStatus = this.getOfferStatus();
        final Object other$offerStatus = other.getOfferStatus();
        if (this$offerStatus == null ? other$offerStatus != null : !this$offerStatus.equals(other$offerStatus)) return false;
        final Object this$mcId = this.getMcId();
        final Object other$mcId = other.getMcId();
        if (this$mcId == null ? other$mcId != null : !this$mcId.equals(other$mcId)) return false;
        final Object this$headerMemberType = this.getHeaderMemberType();
        final Object other$headerMemberType = other.getHeaderMemberType();
        if (this$headerMemberType == null ? other$headerMemberType != null : !this$headerMemberType.equals(other$headerMemberType)) return false;
        final Object this$departReason = this.getDepartReason();
        final Object other$departReason = other.getDepartReason();
        if (this$departReason == null ? other$departReason != null : !this$departReason.equals(other$departReason)) return false;
        final Object this$departAttachment = this.getDepartAttachment();
        final Object other$departAttachment = other.getDepartAttachment();
        if (this$departAttachment == null ? other$departAttachment != null : !this$departAttachment.equals(other$departAttachment)) return false;
        final Object this$ownAvatar = this.getOwnAvatar();
        final Object other$ownAvatar = other.getOwnAvatar();
        if (this$ownAvatar == null ? other$ownAvatar != null : !this$ownAvatar.equals(other$ownAvatar)) return false;
        final Object this$offerJobName = this.getOfferJobName();
        final Object other$offerJobName = other.getOfferJobName();
        if (this$offerJobName == null ? other$offerJobName != null : !this$offerJobName.equals(other$offerJobName)) return false;
        final Object this$memberJobName = this.getMemberJobName();
        final Object other$memberJobName = other.getMemberJobName();
        if (this$memberJobName == null ? other$memberJobName != null : !this$memberJobName.equals(other$memberJobName)) return false;
        final Object this$headerCompanyName = this.getHeaderCompanyName();
        final Object other$headerCompanyName = other.getHeaderCompanyName();
        if (this$headerCompanyName == null ? other$headerCompanyName != null : !this$headerCompanyName.equals(other$headerCompanyName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof OfferListItem;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $offerStatus = this.getOfferStatus();
        result = result * PRIME + ($offerStatus == null ? 43 : $offerStatus.hashCode());
        final Object $mcId = this.getMcId();
        result = result * PRIME + ($mcId == null ? 43 : $mcId.hashCode());
        final Object $headerMemberType = this.getHeaderMemberType();
        result = result * PRIME + ($headerMemberType == null ? 43 : $headerMemberType.hashCode());
        final Object $departReason = this.getDepartReason();
        result = result * PRIME + ($departReason == null ? 43 : $departReason.hashCode());
        final Object $departAttachment = this.getDepartAttachment();
        result = result * PRIME + ($departAttachment == null ? 43 : $departAttachment.hashCode());
        final Object $ownAvatar = this.getOwnAvatar();
        result = result * PRIME + ($ownAvatar == null ? 43 : $ownAvatar.hashCode());
        final Object $offerJobName = this.getOfferJobName();
        result = result * PRIME + ($offerJobName == null ? 43 : $offerJobName.hashCode());
        final Object $memberJobName = this.getMemberJobName();
        result = result * PRIME + ($memberJobName == null ? 43 : $memberJobName.hashCode());
        final Object $headerCompanyName = this.getHeaderCompanyName();
        result = result * PRIME + ($headerCompanyName == null ? 43 : $headerCompanyName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "OfferListItem(offerStatus=" + this.getOfferStatus() + ", departReason=" + this.getDepartReason() + ", departAttachment=" + this.getDepartAttachment() + ", mcId=" + this.getMcId() + ", ownAvatar=" + this.getOwnAvatar() + ", offerJobName=" + this.getOfferJobName() + ", memberJobName=" + this.getMemberJobName() + ", headerCompanyName=" + this.getHeaderCompanyName() + ", headerMemberType=" + this.getHeaderMemberType() + ")";
    }
}
