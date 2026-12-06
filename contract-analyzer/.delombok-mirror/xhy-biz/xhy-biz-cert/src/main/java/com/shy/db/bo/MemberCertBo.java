package com.shy.db.bo;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.annotation.Desensitization;
import com.shy.common.enums.DesensitizationTypeEnum;
import com.shy.db.entity.ZpMemberCert;
import org.springframework.beans.BeanUtils;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class MemberCertBo implements Serializable {
    private Long id;
    private Integer shId;
    private Long companyId;
    private Long userId;
    private Long uploadUser;
    private Integer certId;
    private Integer multPageIds;
    private Integer auditStatus;
    private Integer awardStatus;
    private Integer certLevel;
    private String certNo;
    @Desensitization(DesensitizationTypeEnum.ID_CARD)
    private String idCard;
    private String companyName;
    private String workPlace;
    private String username;
    private Boolean proceed;
    private Boolean online;
    private Boolean invalid;
    private Date awardTime;
    private String awardSource;
    private String certImg;
    private String certPdf;
    private String qrCode;
    private Date expireTime;
    private Date renewTime;
    private Date createTime;
    private Date updateTime;
    private Boolean deleted;
    private String certName;
    private Integer certType;
    private static final long serialVersionUID = 1L;

    public static MemberCertBo from(ZpMemberCert src) {
        if (src == null) {
            return null;
        }
        MemberCertBo bo = new MemberCertBo();
        BeanUtils.copyProperties(src, bo);
        return bo;
    }

    public static List<MemberCertBo> fromList(List<ZpMemberCert> list) {
        if (CollUtil.isEmpty(list)) {
            return new ArrayList<>();
        }
        return list.stream().map(MemberCertBo::from).collect(Collectors.toList());
    }

    public ZpMemberCert toEntity() {
        ZpMemberCert entity = new ZpMemberCert();
        BeanUtils.copyProperties(this, entity);
        return entity;
    }

    public static List<ZpMemberCert> toEntityList(List<MemberCertBo> list) {
        if (CollUtil.isEmpty(list)) {
            return new ArrayList<>();
        }
        return list.stream().map(MemberCertBo::toEntity).collect(Collectors.toList());
    }

    public MemberCertBo() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getCompanyId() {
        return this.companyId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Long getUploadUser() {
        return this.uploadUser;
    }

    public Integer getCertId() {
        return this.certId;
    }

    public Integer getMultPageIds() {
        return this.multPageIds;
    }

    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    public Integer getAwardStatus() {
        return this.awardStatus;
    }

    public Integer getCertLevel() {
        return this.certLevel;
    }

    public String getCertNo() {
        return this.certNo;
    }

    public String getIdCard() {
        return this.idCard;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getWorkPlace() {
        return this.workPlace;
    }

    public String getUsername() {
        return this.username;
    }

    public Boolean getProceed() {
        return this.proceed;
    }

    public Boolean getOnline() {
        return this.online;
    }

    public Boolean getInvalid() {
        return this.invalid;
    }

    public Date getAwardTime() {
        return this.awardTime;
    }

    public String getAwardSource() {
        return this.awardSource;
    }

    public String getCertImg() {
        return this.certImg;
    }

    public String getCertPdf() {
        return this.certPdf;
    }

    public String getQrCode() {
        return this.qrCode;
    }

    public Date getExpireTime() {
        return this.expireTime;
    }

    public Date getRenewTime() {
        return this.renewTime;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public String getCertName() {
        return this.certName;
    }

    public Integer getCertType() {
        return this.certType;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setUploadUser(final Long uploadUser) {
        this.uploadUser = uploadUser;
    }

    public void setCertId(final Integer certId) {
        this.certId = certId;
    }

    public void setMultPageIds(final Integer multPageIds) {
        this.multPageIds = multPageIds;
    }

    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    public void setAwardStatus(final Integer awardStatus) {
        this.awardStatus = awardStatus;
    }

    public void setCertLevel(final Integer certLevel) {
        this.certLevel = certLevel;
    }

    public void setCertNo(final String certNo) {
        this.certNo = certNo;
    }

    public void setIdCard(final String idCard) {
        this.idCard = idCard;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setWorkPlace(final String workPlace) {
        this.workPlace = workPlace;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setProceed(final Boolean proceed) {
        this.proceed = proceed;
    }

    public void setOnline(final Boolean online) {
        this.online = online;
    }

    public void setInvalid(final Boolean invalid) {
        this.invalid = invalid;
    }

    public void setAwardTime(final Date awardTime) {
        this.awardTime = awardTime;
    }

    public void setAwardSource(final String awardSource) {
        this.awardSource = awardSource;
    }

    public void setCertImg(final String certImg) {
        this.certImg = certImg;
    }

    public void setCertPdf(final String certPdf) {
        this.certPdf = certPdf;
    }

    public void setQrCode(final String qrCode) {
        this.qrCode = qrCode;
    }

    public void setExpireTime(final Date expireTime) {
        this.expireTime = expireTime;
    }

    public void setRenewTime(final Date renewTime) {
        this.renewTime = renewTime;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setCertName(final String certName) {
        this.certName = certName;
    }

    public void setCertType(final Integer certType) {
        this.certType = certType;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberCertBo)) return false;
        final MemberCertBo other = (MemberCertBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$uploadUser = this.getUploadUser();
        final Object other$uploadUser = other.getUploadUser();
        if (this$uploadUser == null ? other$uploadUser != null : !this$uploadUser.equals(other$uploadUser)) return false;
        final Object this$certId = this.getCertId();
        final Object other$certId = other.getCertId();
        if (this$certId == null ? other$certId != null : !this$certId.equals(other$certId)) return false;
        final Object this$multPageIds = this.getMultPageIds();
        final Object other$multPageIds = other.getMultPageIds();
        if (this$multPageIds == null ? other$multPageIds != null : !this$multPageIds.equals(other$multPageIds)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$awardStatus = this.getAwardStatus();
        final Object other$awardStatus = other.getAwardStatus();
        if (this$awardStatus == null ? other$awardStatus != null : !this$awardStatus.equals(other$awardStatus)) return false;
        final Object this$certLevel = this.getCertLevel();
        final Object other$certLevel = other.getCertLevel();
        if (this$certLevel == null ? other$certLevel != null : !this$certLevel.equals(other$certLevel)) return false;
        final Object this$proceed = this.getProceed();
        final Object other$proceed = other.getProceed();
        if (this$proceed == null ? other$proceed != null : !this$proceed.equals(other$proceed)) return false;
        final Object this$online = this.getOnline();
        final Object other$online = other.getOnline();
        if (this$online == null ? other$online != null : !this$online.equals(other$online)) return false;
        final Object this$invalid = this.getInvalid();
        final Object other$invalid = other.getInvalid();
        if (this$invalid == null ? other$invalid != null : !this$invalid.equals(other$invalid)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$certType = this.getCertType();
        final Object other$certType = other.getCertType();
        if (this$certType == null ? other$certType != null : !this$certType.equals(other$certType)) return false;
        final Object this$certNo = this.getCertNo();
        final Object other$certNo = other.getCertNo();
        if (this$certNo == null ? other$certNo != null : !this$certNo.equals(other$certNo)) return false;
        final Object this$idCard = this.getIdCard();
        final Object other$idCard = other.getIdCard();
        if (this$idCard == null ? other$idCard != null : !this$idCard.equals(other$idCard)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$workPlace = this.getWorkPlace();
        final Object other$workPlace = other.getWorkPlace();
        if (this$workPlace == null ? other$workPlace != null : !this$workPlace.equals(other$workPlace)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$awardTime = this.getAwardTime();
        final Object other$awardTime = other.getAwardTime();
        if (this$awardTime == null ? other$awardTime != null : !this$awardTime.equals(other$awardTime)) return false;
        final Object this$awardSource = this.getAwardSource();
        final Object other$awardSource = other.getAwardSource();
        if (this$awardSource == null ? other$awardSource != null : !this$awardSource.equals(other$awardSource)) return false;
        final Object this$certImg = this.getCertImg();
        final Object other$certImg = other.getCertImg();
        if (this$certImg == null ? other$certImg != null : !this$certImg.equals(other$certImg)) return false;
        final Object this$certPdf = this.getCertPdf();
        final Object other$certPdf = other.getCertPdf();
        if (this$certPdf == null ? other$certPdf != null : !this$certPdf.equals(other$certPdf)) return false;
        final Object this$qrCode = this.getQrCode();
        final Object other$qrCode = other.getQrCode();
        if (this$qrCode == null ? other$qrCode != null : !this$qrCode.equals(other$qrCode)) return false;
        final Object this$expireTime = this.getExpireTime();
        final Object other$expireTime = other.getExpireTime();
        if (this$expireTime == null ? other$expireTime != null : !this$expireTime.equals(other$expireTime)) return false;
        final Object this$renewTime = this.getRenewTime();
        final Object other$renewTime = other.getRenewTime();
        if (this$renewTime == null ? other$renewTime != null : !this$renewTime.equals(other$renewTime)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$certName = this.getCertName();
        final Object other$certName = other.getCertName();
        if (this$certName == null ? other$certName != null : !this$certName.equals(other$certName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberCertBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $uploadUser = this.getUploadUser();
        result = result * PRIME + ($uploadUser == null ? 43 : $uploadUser.hashCode());
        final Object $certId = this.getCertId();
        result = result * PRIME + ($certId == null ? 43 : $certId.hashCode());
        final Object $multPageIds = this.getMultPageIds();
        result = result * PRIME + ($multPageIds == null ? 43 : $multPageIds.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $awardStatus = this.getAwardStatus();
        result = result * PRIME + ($awardStatus == null ? 43 : $awardStatus.hashCode());
        final Object $certLevel = this.getCertLevel();
        result = result * PRIME + ($certLevel == null ? 43 : $certLevel.hashCode());
        final Object $proceed = this.getProceed();
        result = result * PRIME + ($proceed == null ? 43 : $proceed.hashCode());
        final Object $online = this.getOnline();
        result = result * PRIME + ($online == null ? 43 : $online.hashCode());
        final Object $invalid = this.getInvalid();
        result = result * PRIME + ($invalid == null ? 43 : $invalid.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $certType = this.getCertType();
        result = result * PRIME + ($certType == null ? 43 : $certType.hashCode());
        final Object $certNo = this.getCertNo();
        result = result * PRIME + ($certNo == null ? 43 : $certNo.hashCode());
        final Object $idCard = this.getIdCard();
        result = result * PRIME + ($idCard == null ? 43 : $idCard.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $workPlace = this.getWorkPlace();
        result = result * PRIME + ($workPlace == null ? 43 : $workPlace.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $awardTime = this.getAwardTime();
        result = result * PRIME + ($awardTime == null ? 43 : $awardTime.hashCode());
        final Object $awardSource = this.getAwardSource();
        result = result * PRIME + ($awardSource == null ? 43 : $awardSource.hashCode());
        final Object $certImg = this.getCertImg();
        result = result * PRIME + ($certImg == null ? 43 : $certImg.hashCode());
        final Object $certPdf = this.getCertPdf();
        result = result * PRIME + ($certPdf == null ? 43 : $certPdf.hashCode());
        final Object $qrCode = this.getQrCode();
        result = result * PRIME + ($qrCode == null ? 43 : $qrCode.hashCode());
        final Object $expireTime = this.getExpireTime();
        result = result * PRIME + ($expireTime == null ? 43 : $expireTime.hashCode());
        final Object $renewTime = this.getRenewTime();
        result = result * PRIME + ($renewTime == null ? 43 : $renewTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $certName = this.getCertName();
        result = result * PRIME + ($certName == null ? 43 : $certName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberCertBo(id=" + this.getId() + ", shId=" + this.getShId() + ", companyId=" + this.getCompanyId() + ", userId=" + this.getUserId() + ", uploadUser=" + this.getUploadUser() + ", certId=" + this.getCertId() + ", multPageIds=" + this.getMultPageIds() + ", auditStatus=" + this.getAuditStatus() + ", awardStatus=" + this.getAwardStatus() + ", certLevel=" + this.getCertLevel() + ", certNo=" + this.getCertNo() + ", idCard=" + this.getIdCard() + ", companyName=" + this.getCompanyName() + ", workPlace=" + this.getWorkPlace() + ", username=" + this.getUsername() + ", proceed=" + this.getProceed() + ", online=" + this.getOnline() + ", invalid=" + this.getInvalid() + ", awardTime=" + this.getAwardTime() + ", awardSource=" + this.getAwardSource() + ", certImg=" + this.getCertImg() + ", certPdf=" + this.getCertPdf() + ", qrCode=" + this.getQrCode() + ", expireTime=" + this.getExpireTime() + ", renewTime=" + this.getRenewTime() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", certName=" + this.getCertName() + ", certType=" + this.getCertType() + ")";
    }
}
