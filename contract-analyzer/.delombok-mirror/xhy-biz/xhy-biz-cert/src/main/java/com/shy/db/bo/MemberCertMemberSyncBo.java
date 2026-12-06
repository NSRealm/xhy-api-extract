package com.shy.db.bo;

import com.shy.common.bo.FormAnswerItem;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 会员信息变更后，同步未颁发默认会员证所需的证书侧数据（由 member 域组装）。
 */
public class MemberCertMemberSyncBo {
    private Long mcId;
    private Map<String, List<FormAnswerItem>> memberCertValueMap;
    private String companyName;
    private String certNo;
    private String username;
    private String workPlace;
    private String idCard;
    private Date expireTime;

    public MemberCertMemberSyncBo() {
    }

    public Long getMcId() {
        return this.mcId;
    }

    public Map<String, List<FormAnswerItem>> getMemberCertValueMap() {
        return this.memberCertValueMap;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getCertNo() {
        return this.certNo;
    }

    public String getUsername() {
        return this.username;
    }

    public String getWorkPlace() {
        return this.workPlace;
    }

    public String getIdCard() {
        return this.idCard;
    }

    public Date getExpireTime() {
        return this.expireTime;
    }

    public void setMcId(final Long mcId) {
        this.mcId = mcId;
    }

    public void setMemberCertValueMap(final Map<String, List<FormAnswerItem>> memberCertValueMap) {
        this.memberCertValueMap = memberCertValueMap;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCertNo(final String certNo) {
        this.certNo = certNo;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setWorkPlace(final String workPlace) {
        this.workPlace = workPlace;
    }

    public void setIdCard(final String idCard) {
        this.idCard = idCard;
    }

    public void setExpireTime(final Date expireTime) {
        this.expireTime = expireTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberCertMemberSyncBo)) return false;
        final MemberCertMemberSyncBo other = (MemberCertMemberSyncBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$mcId = this.getMcId();
        final Object other$mcId = other.getMcId();
        if (this$mcId == null ? other$mcId != null : !this$mcId.equals(other$mcId)) return false;
        final Object this$memberCertValueMap = this.getMemberCertValueMap();
        final Object other$memberCertValueMap = other.getMemberCertValueMap();
        if (this$memberCertValueMap == null ? other$memberCertValueMap != null : !this$memberCertValueMap.equals(other$memberCertValueMap)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$certNo = this.getCertNo();
        final Object other$certNo = other.getCertNo();
        if (this$certNo == null ? other$certNo != null : !this$certNo.equals(other$certNo)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$workPlace = this.getWorkPlace();
        final Object other$workPlace = other.getWorkPlace();
        if (this$workPlace == null ? other$workPlace != null : !this$workPlace.equals(other$workPlace)) return false;
        final Object this$idCard = this.getIdCard();
        final Object other$idCard = other.getIdCard();
        if (this$idCard == null ? other$idCard != null : !this$idCard.equals(other$idCard)) return false;
        final Object this$expireTime = this.getExpireTime();
        final Object other$expireTime = other.getExpireTime();
        if (this$expireTime == null ? other$expireTime != null : !this$expireTime.equals(other$expireTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberCertMemberSyncBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $mcId = this.getMcId();
        result = result * PRIME + ($mcId == null ? 43 : $mcId.hashCode());
        final Object $memberCertValueMap = this.getMemberCertValueMap();
        result = result * PRIME + ($memberCertValueMap == null ? 43 : $memberCertValueMap.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $certNo = this.getCertNo();
        result = result * PRIME + ($certNo == null ? 43 : $certNo.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $workPlace = this.getWorkPlace();
        result = result * PRIME + ($workPlace == null ? 43 : $workPlace.hashCode());
        final Object $idCard = this.getIdCard();
        result = result * PRIME + ($idCard == null ? 43 : $idCard.hashCode());
        final Object $expireTime = this.getExpireTime();
        result = result * PRIME + ($expireTime == null ? 43 : $expireTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberCertMemberSyncBo(mcId=" + this.getMcId() + ", memberCertValueMap=" + this.getMemberCertValueMap() + ", companyName=" + this.getCompanyName() + ", certNo=" + this.getCertNo() + ", username=" + this.getUsername() + ", workPlace=" + this.getWorkPlace() + ", idCard=" + this.getIdCard() + ", expireTime=" + this.getExpireTime() + ")";
    }
}
