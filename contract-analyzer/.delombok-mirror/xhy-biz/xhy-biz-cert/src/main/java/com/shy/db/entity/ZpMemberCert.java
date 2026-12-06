package com.shy.db.entity;

import com.shy.common.annotation.Desensitization;
import com.shy.common.annotation.Ignore;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.enums.DesensitizationTypeEnum;
import com.shy.common.itfc.ListColumnItem;
import com.shy.common.process.ProcessUserBo;
import com.shy.common.util.Valid;
import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Table(name = "`zp_member_cert`")
public class ZpMemberCert implements Serializable, ListColumnItem {
    @Id
    @Column(name = "`id`")
    @NotNull(groups = Valid.Update.class, message = "id can\'t be null!")
    private Long id;
    @Column(name = "`sh_id`")
    @NotNull(groups = Valid.Create.class, message = "shId can\'t be null!")
    private Integer shId;
    @Column(name = "`company_id`")
    private Long companyId;
    @Column(name = "user_id")
    private Long userId;
    @Column(name = "upload_user")
    private Long uploadUser;
    @Column(name = "`cert_id`")
    @NotNull(groups = Valid.Create.class, message = "certId can\'t be null!")
    private Integer certId;
    @Column(name = "`mult_page_ids`")
    private Integer multPageIds;
    /**
     * 变更审核状态 -3新增待审核 -2删除待审核 -1拒绝 0变更待审核 1审核通过
     */
    @Column(name = "`audit_status`")
    private Integer auditStatus;
    /**
     * 证书颁发状态  0待颁发 1已颁发 已颁发证书无法编辑
     */
    @Column(name = "`award_status`")
    private Integer awardStatus;
    /**
     * 证书等级，为大于0的正数，数值越小等级越高
     */
    @Column(name = "`cert_level`")
    @Ignore
    private Integer certLevel;
    /**
     * 证书编号
     */
    @Column(name = "`cert_no`")
    @NotNull(groups = Valid.Create.class, message = "certNo can\'t be null!")
    private String certNo;
    /**
     * 身份证号
     */
    @Column(name = "`id_card`")
    @NotNull(groups = Valid.Create.class, message = "idCard can\'t be null!")
    @Desensitization(DesensitizationTypeEnum.ID_CARD)
    private String idCard;
    /**
     * 公司名称
     */
    @Column(name = "`company_name`")
    private String companyName;
    /**
     * 单位地址
     */
    @Column(name = "`work_place`")
    private String workPlace;
    @Column(name = "`username`")
    private String username;
    @Column(name = "`proceed`")
    private Boolean proceed;
    @Column(name = "`online`")
    private Boolean online;
    /**
     * 是否无效证书，作废后为1
     */
    @Column(name = "`invalid`")
    private Boolean invalid;
    /**
     * 颁发时间
     */
    @Column(name = "`award_time`")
    @NotNull(groups = Valid.Create.class, message = "awardTime can\'t be null!")
    private Date awardTime;
    /**
     * 颁发部门
     */
    @Column(name = "`award_source`")
    private String awardSource;
    /**
     * 证书图片
     */
    @Column(name = "`cert_img`")
    private String certImg;
    /**
     * 证书图片pdf版
     */
    @Column(name = "`cert_pdf`")
    private String certPdf;
    /**
     * 颁发部门
     */
    @Column(name = "`qr_code`")
    private String qrCode;
    /**
     * 过期时间
     */
    @Column(name = "`expire_time`")
    @NotNull(groups = Valid.Create.class, message = "expireTime can\'t be null!")
    private Date expireTime;
    /**
     * 续费时间
     */
    @Column(name = "`renew_time`")
    private Date renewTime;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Transient
    private Map<Long, List<FormAnswerItem>> fieldAnswers;
    @Transient
    private String certName;
    @Transient
    @Desensitization(DesensitizationTypeEnum.MOBILE_PHONE)
    private String mobile;
    @Transient
    private String address;
    @Transient
    private Integer certType;
    @Transient
    private String certIds;
    @Transient
    private String multiPageName;
    @Transient
    private List<String> certNames;
    /**
     * 证书所属
     */
    @Transient
    private String certOwn;
    @Transient
    private String status;
    /**
     * 未颁发原因（缺失的必填字段名，顿号分隔），仅列表展示用
     */
    @Transient
    private String unawardReason;
    @Transient
    private Long memberId;
    @Transient
    private String idPhoto;
    @Transient
    private String gender;
    @Transient
    private String jobId;
    @Transient
    private String positionalTitles;
    @Transient
    private Date memberExpireTime;
    @Transient
    private ProcessUserBo processUserBo;
    private static final long serialVersionUID = 1L;

    public ZpMemberCert() {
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

    /**
     * 变更审核状态 -3新增待审核 -2删除待审核 -1拒绝 0变更待审核 1审核通过
     */
    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    /**
     * 证书颁发状态  0待颁发 1已颁发 已颁发证书无法编辑
     */
    public Integer getAwardStatus() {
        return this.awardStatus;
    }

    /**
     * 证书等级，为大于0的正数，数值越小等级越高
     */
    public Integer getCertLevel() {
        return this.certLevel;
    }

    /**
     * 证书编号
     */
    public String getCertNo() {
        return this.certNo;
    }

    /**
     * 身份证号
     */
    public String getIdCard() {
        return this.idCard;
    }

    /**
     * 公司名称
     */
    public String getCompanyName() {
        return this.companyName;
    }

    /**
     * 单位地址
     */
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

    /**
     * 是否无效证书，作废后为1
     */
    public Boolean getInvalid() {
        return this.invalid;
    }

    /**
     * 颁发时间
     */
    public Date getAwardTime() {
        return this.awardTime;
    }

    /**
     * 颁发部门
     */
    public String getAwardSource() {
        return this.awardSource;
    }

    /**
     * 证书图片
     */
    public String getCertImg() {
        return this.certImg;
    }

    /**
     * 证书图片pdf版
     */
    public String getCertPdf() {
        return this.certPdf;
    }

    /**
     * 颁发部门
     */
    public String getQrCode() {
        return this.qrCode;
    }

    /**
     * 过期时间
     */
    public Date getExpireTime() {
        return this.expireTime;
    }

    /**
     * 续费时间
     */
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

    public Map<Long, List<FormAnswerItem>> getFieldAnswers() {
        return this.fieldAnswers;
    }

    public String getCertName() {
        return this.certName;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getAddress() {
        return this.address;
    }

    public Integer getCertType() {
        return this.certType;
    }

    public String getCertIds() {
        return this.certIds;
    }

    public String getMultiPageName() {
        return this.multiPageName;
    }

    public List<String> getCertNames() {
        return this.certNames;
    }

    /**
     * 证书所属
     */
    public String getCertOwn() {
        return this.certOwn;
    }

    public String getStatus() {
        return this.status;
    }

    /**
     * 未颁发原因（缺失的必填字段名，顿号分隔），仅列表展示用
     */
    public String getUnawardReason() {
        return this.unawardReason;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public String getIdPhoto() {
        return this.idPhoto;
    }

    public String getGender() {
        return this.gender;
    }

    public String getJobId() {
        return this.jobId;
    }

    public String getPositionalTitles() {
        return this.positionalTitles;
    }

    public Date getMemberExpireTime() {
        return this.memberExpireTime;
    }

    public ProcessUserBo getProcessUserBo() {
        return this.processUserBo;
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

    /**
     * 变更审核状态 -3新增待审核 -2删除待审核 -1拒绝 0变更待审核 1审核通过
     */
    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    /**
     * 证书颁发状态  0待颁发 1已颁发 已颁发证书无法编辑
     */
    public void setAwardStatus(final Integer awardStatus) {
        this.awardStatus = awardStatus;
    }

    /**
     * 证书等级，为大于0的正数，数值越小等级越高
     */
    public void setCertLevel(final Integer certLevel) {
        this.certLevel = certLevel;
    }

    /**
     * 证书编号
     */
    public void setCertNo(final String certNo) {
        this.certNo = certNo;
    }

    /**
     * 身份证号
     */
    public void setIdCard(final String idCard) {
        this.idCard = idCard;
    }

    /**
     * 公司名称
     */
    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    /**
     * 单位地址
     */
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

    /**
     * 是否无效证书，作废后为1
     */
    public void setInvalid(final Boolean invalid) {
        this.invalid = invalid;
    }

    /**
     * 颁发时间
     */
    public void setAwardTime(final Date awardTime) {
        this.awardTime = awardTime;
    }

    /**
     * 颁发部门
     */
    public void setAwardSource(final String awardSource) {
        this.awardSource = awardSource;
    }

    /**
     * 证书图片
     */
    public void setCertImg(final String certImg) {
        this.certImg = certImg;
    }

    /**
     * 证书图片pdf版
     */
    public void setCertPdf(final String certPdf) {
        this.certPdf = certPdf;
    }

    /**
     * 颁发部门
     */
    public void setQrCode(final String qrCode) {
        this.qrCode = qrCode;
    }

    /**
     * 过期时间
     */
    public void setExpireTime(final Date expireTime) {
        this.expireTime = expireTime;
    }

    /**
     * 续费时间
     */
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

    public void setFieldAnswers(final Map<Long, List<FormAnswerItem>> fieldAnswers) {
        this.fieldAnswers = fieldAnswers;
    }

    public void setCertName(final String certName) {
        this.certName = certName;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setAddress(final String address) {
        this.address = address;
    }

    public void setCertType(final Integer certType) {
        this.certType = certType;
    }

    public void setCertIds(final String certIds) {
        this.certIds = certIds;
    }

    public void setMultiPageName(final String multiPageName) {
        this.multiPageName = multiPageName;
    }

    public void setCertNames(final List<String> certNames) {
        this.certNames = certNames;
    }

    /**
     * 证书所属
     */
    public void setCertOwn(final String certOwn) {
        this.certOwn = certOwn;
    }

    public void setStatus(final String status) {
        this.status = status;
    }

    /**
     * 未颁发原因（缺失的必填字段名，顿号分隔），仅列表展示用
     */
    public void setUnawardReason(final String unawardReason) {
        this.unawardReason = unawardReason;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setIdPhoto(final String idPhoto) {
        this.idPhoto = idPhoto;
    }

    public void setGender(final String gender) {
        this.gender = gender;
    }

    public void setJobId(final String jobId) {
        this.jobId = jobId;
    }

    public void setPositionalTitles(final String positionalTitles) {
        this.positionalTitles = positionalTitles;
    }

    public void setMemberExpireTime(final Date memberExpireTime) {
        this.memberExpireTime = memberExpireTime;
    }

    public void setProcessUserBo(final ProcessUserBo processUserBo) {
        this.processUserBo = processUserBo;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpMemberCert)) return false;
        final ZpMemberCert other = (ZpMemberCert) o;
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
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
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
        final Object this$fieldAnswers = this.getFieldAnswers();
        final Object other$fieldAnswers = other.getFieldAnswers();
        if (this$fieldAnswers == null ? other$fieldAnswers != null : !this$fieldAnswers.equals(other$fieldAnswers)) return false;
        final Object this$certName = this.getCertName();
        final Object other$certName = other.getCertName();
        if (this$certName == null ? other$certName != null : !this$certName.equals(other$certName)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$address = this.getAddress();
        final Object other$address = other.getAddress();
        if (this$address == null ? other$address != null : !this$address.equals(other$address)) return false;
        final Object this$certIds = this.getCertIds();
        final Object other$certIds = other.getCertIds();
        if (this$certIds == null ? other$certIds != null : !this$certIds.equals(other$certIds)) return false;
        final Object this$multiPageName = this.getMultiPageName();
        final Object other$multiPageName = other.getMultiPageName();
        if (this$multiPageName == null ? other$multiPageName != null : !this$multiPageName.equals(other$multiPageName)) return false;
        final Object this$certNames = this.getCertNames();
        final Object other$certNames = other.getCertNames();
        if (this$certNames == null ? other$certNames != null : !this$certNames.equals(other$certNames)) return false;
        final Object this$certOwn = this.getCertOwn();
        final Object other$certOwn = other.getCertOwn();
        if (this$certOwn == null ? other$certOwn != null : !this$certOwn.equals(other$certOwn)) return false;
        final Object this$status = this.getStatus();
        final Object other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
        final Object this$unawardReason = this.getUnawardReason();
        final Object other$unawardReason = other.getUnawardReason();
        if (this$unawardReason == null ? other$unawardReason != null : !this$unawardReason.equals(other$unawardReason)) return false;
        final Object this$idPhoto = this.getIdPhoto();
        final Object other$idPhoto = other.getIdPhoto();
        if (this$idPhoto == null ? other$idPhoto != null : !this$idPhoto.equals(other$idPhoto)) return false;
        final Object this$gender = this.getGender();
        final Object other$gender = other.getGender();
        if (this$gender == null ? other$gender != null : !this$gender.equals(other$gender)) return false;
        final Object this$jobId = this.getJobId();
        final Object other$jobId = other.getJobId();
        if (this$jobId == null ? other$jobId != null : !this$jobId.equals(other$jobId)) return false;
        final Object this$positionalTitles = this.getPositionalTitles();
        final Object other$positionalTitles = other.getPositionalTitles();
        if (this$positionalTitles == null ? other$positionalTitles != null : !this$positionalTitles.equals(other$positionalTitles)) return false;
        final Object this$memberExpireTime = this.getMemberExpireTime();
        final Object other$memberExpireTime = other.getMemberExpireTime();
        if (this$memberExpireTime == null ? other$memberExpireTime != null : !this$memberExpireTime.equals(other$memberExpireTime)) return false;
        final Object this$processUserBo = this.getProcessUserBo();
        final Object other$processUserBo = other.getProcessUserBo();
        if (this$processUserBo == null ? other$processUserBo != null : !this$processUserBo.equals(other$processUserBo)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpMemberCert;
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
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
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
        final Object $fieldAnswers = this.getFieldAnswers();
        result = result * PRIME + ($fieldAnswers == null ? 43 : $fieldAnswers.hashCode());
        final Object $certName = this.getCertName();
        result = result * PRIME + ($certName == null ? 43 : $certName.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $address = this.getAddress();
        result = result * PRIME + ($address == null ? 43 : $address.hashCode());
        final Object $certIds = this.getCertIds();
        result = result * PRIME + ($certIds == null ? 43 : $certIds.hashCode());
        final Object $multiPageName = this.getMultiPageName();
        result = result * PRIME + ($multiPageName == null ? 43 : $multiPageName.hashCode());
        final Object $certNames = this.getCertNames();
        result = result * PRIME + ($certNames == null ? 43 : $certNames.hashCode());
        final Object $certOwn = this.getCertOwn();
        result = result * PRIME + ($certOwn == null ? 43 : $certOwn.hashCode());
        final Object $status = this.getStatus();
        result = result * PRIME + ($status == null ? 43 : $status.hashCode());
        final Object $unawardReason = this.getUnawardReason();
        result = result * PRIME + ($unawardReason == null ? 43 : $unawardReason.hashCode());
        final Object $idPhoto = this.getIdPhoto();
        result = result * PRIME + ($idPhoto == null ? 43 : $idPhoto.hashCode());
        final Object $gender = this.getGender();
        result = result * PRIME + ($gender == null ? 43 : $gender.hashCode());
        final Object $jobId = this.getJobId();
        result = result * PRIME + ($jobId == null ? 43 : $jobId.hashCode());
        final Object $positionalTitles = this.getPositionalTitles();
        result = result * PRIME + ($positionalTitles == null ? 43 : $positionalTitles.hashCode());
        final Object $memberExpireTime = this.getMemberExpireTime();
        result = result * PRIME + ($memberExpireTime == null ? 43 : $memberExpireTime.hashCode());
        final Object $processUserBo = this.getProcessUserBo();
        result = result * PRIME + ($processUserBo == null ? 43 : $processUserBo.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpMemberCert(id=" + this.getId() + ", shId=" + this.getShId() + ", companyId=" + this.getCompanyId() + ", userId=" + this.getUserId() + ", uploadUser=" + this.getUploadUser() + ", certId=" + this.getCertId() + ", multPageIds=" + this.getMultPageIds() + ", auditStatus=" + this.getAuditStatus() + ", awardStatus=" + this.getAwardStatus() + ", certLevel=" + this.getCertLevel() + ", certNo=" + this.getCertNo() + ", idCard=" + this.getIdCard() + ", companyName=" + this.getCompanyName() + ", workPlace=" + this.getWorkPlace() + ", username=" + this.getUsername() + ", proceed=" + this.getProceed() + ", online=" + this.getOnline() + ", invalid=" + this.getInvalid() + ", awardTime=" + this.getAwardTime() + ", awardSource=" + this.getAwardSource() + ", certImg=" + this.getCertImg() + ", certPdf=" + this.getCertPdf() + ", qrCode=" + this.getQrCode() + ", expireTime=" + this.getExpireTime() + ", renewTime=" + this.getRenewTime() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", fieldAnswers=" + this.getFieldAnswers() + ", certName=" + this.getCertName() + ", mobile=" + this.getMobile() + ", address=" + this.getAddress() + ", certType=" + this.getCertType() + ", certIds=" + this.getCertIds() + ", multiPageName=" + this.getMultiPageName() + ", certNames=" + this.getCertNames() + ", certOwn=" + this.getCertOwn() + ", status=" + this.getStatus() + ", unawardReason=" + this.getUnawardReason() + ", memberId=" + this.getMemberId() + ", idPhoto=" + this.getIdPhoto() + ", gender=" + this.getGender() + ", jobId=" + this.getJobId() + ", positionalTitles=" + this.getPositionalTitles() + ", memberExpireTime=" + this.getMemberExpireTime() + ", processUserBo=" + this.getProcessUserBo() + ")";
    }
}
