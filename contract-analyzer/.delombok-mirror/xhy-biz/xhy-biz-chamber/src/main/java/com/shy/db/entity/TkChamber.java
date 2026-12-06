package com.shy.db.entity;

import com.shy.common.enums.ChamberTypeEnum;
import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Table(name = "`zp_chamber`")
public class TkChamber implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    /**
     * 商会名字
     */
    @Column(name = "`name`")
    private String name;
    /**
     * 商会图片
     */
    @Column(name = "`logo`")
    private String logo;
    @Column(name = "`purpose`")
    private String purpose;
    /**
     * appid
     */
    @Column(name = "`appid`")
    private String appid;
    @Column(name = "`secret`")
    private String secret;
    /**
     * 产品等级 0标准版 1高级版 2旗舰版
     */
    @Column(name = "`product_id`")
    private Integer productId;
    /**
     * 产品实际到期时间
     */
    @Column(name = "`expire_time`")
    private Date expireTime;
    /**
     * 合同到期时间
     */
    @Column(name = "`contract_expire_time`")
    private Date contractExpireTime;
    /**
     * 首次合同开始时间
     */
    @Column(name = "`first_contract_start_time`")
    private Date firstContractStartTime;
    /**
     * 软删除
     */
    @Column(name = "`deleted`")
    private Integer deleted;
    @Column(name = "establish_time")
    private Date establishTime;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    /**
     * 二维码
     */
    @Column(name = "`wxacode`")
    private String wxacode;
    /**
     * 二维码
     */
    @Column(name = "`apply_code`")
    private String applyCode;
    @Column(name = "`cooperate_status`")
    private Boolean cooperateStatus;
    @Column(name = "`mina_status`")
    private Boolean minaStatus;
    /**
     * 网站搬运状态
     */
    @Column(name = "`site_transport`")
    private Boolean siteTransport;
    /**
     * 备案状态
     */
    @Column(name = "`filings`")
    private Boolean filings;
    /**
     * 搭建状态
     */
    @Column(name = "`build_status`")
    private Boolean buildStatus;
    /**
     * 商会地址
     */
    @Column(name = "`address`")
    private String address;
    /**
     * 短信剩余数量
     */
    @Column(name = "`sms_number`")
    private Integer smsNumber;
    @Column(name = "`close_sms`")
    private String closeSms;
    @Column(name = "`short_name`")
    private String shortName;
    @Column(name = "`notice_order`")
    private String noticeOrder;
    /**
     * 是否有分支机构
     */
    @Column(name = "`has_Branch`")
    private Integer haveBranch;
    @Column(name = "`sale_id`")
    private Long saleId;
    /**
     * @see ChamberTypeEnum
     */
    @Column(name = "`chamber_type`")
    private Integer chamberType;
    /**
     * 当前届 id，关联 xhy_org_session.id（理事会/总会 branch_id=0）
     */
    @Column(name = "`current_session_id`")
    private Long currentSessionId;
    /**
     * 换届状态 0正常 1换届中。总会没有分支表记录，与分支机构 changeover_status 口径一致。
     */
    @Column(name = "`changeover_status`")
    private Integer changeoverStatus;
    @Column(name = "`note`")
    private String note;
    @Column(name = "`sms_sign`")
    private String smsSign;
    @Column(name = "`package_ids`")
    private String packageIds;
    /**
     * 合同附件（当前存放链接用,分隔）
     */
    @Column(name = "`contract_attachment`")
    private String contractAttachment;
    /**
     * 最新跟进时间
     */
    @Column(name = "`last_follow_time`")
    private Date lastFollowTime;
    @Transient
    private Integer allowPay;
    @Transient
    private String saleName;
    @Transient
    private String minaVersion;
    @Transient
    private String bdStatCode;
    @Transient
    private String minaCopyright;
    @Transient
    private Integer showType;
    /**
     * 官网信息
     */
    @Transient
    private List<String> webSites;
    private static final long serialVersionUID = 1L;

    public TkChamber() {
    }

    public Integer getId() {
        return this.id;
    }

    /**
     * 商会名字
     */
    public String getName() {
        return this.name;
    }

    /**
     * 商会图片
     */
    public String getLogo() {
        return this.logo;
    }

    public String getPurpose() {
        return this.purpose;
    }

    /**
     * appid
     */
    public String getAppid() {
        return this.appid;
    }

    public String getSecret() {
        return this.secret;
    }

    /**
     * 产品等级 0标准版 1高级版 2旗舰版
     */
    public Integer getProductId() {
        return this.productId;
    }

    /**
     * 产品实际到期时间
     */
    public Date getExpireTime() {
        return this.expireTime;
    }

    /**
     * 合同到期时间
     */
    public Date getContractExpireTime() {
        return this.contractExpireTime;
    }

    /**
     * 首次合同开始时间
     */
    public Date getFirstContractStartTime() {
        return this.firstContractStartTime;
    }

    /**
     * 软删除
     */
    public Integer getDeleted() {
        return this.deleted;
    }

    public Date getEstablishTime() {
        return this.establishTime;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 二维码
     */
    public String getWxacode() {
        return this.wxacode;
    }

    /**
     * 二维码
     */
    public String getApplyCode() {
        return this.applyCode;
    }

    public Boolean getCooperateStatus() {
        return this.cooperateStatus;
    }

    public Boolean getMinaStatus() {
        return this.minaStatus;
    }

    /**
     * 网站搬运状态
     */
    public Boolean getSiteTransport() {
        return this.siteTransport;
    }

    /**
     * 备案状态
     */
    public Boolean getFilings() {
        return this.filings;
    }

    /**
     * 搭建状态
     */
    public Boolean getBuildStatus() {
        return this.buildStatus;
    }

    /**
     * 商会地址
     */
    public String getAddress() {
        return this.address;
    }

    /**
     * 短信剩余数量
     */
    public Integer getSmsNumber() {
        return this.smsNumber;
    }

    public String getCloseSms() {
        return this.closeSms;
    }

    public String getShortName() {
        return this.shortName;
    }

    public String getNoticeOrder() {
        return this.noticeOrder;
    }

    /**
     * 是否有分支机构
     */
    public Integer getHaveBranch() {
        return this.haveBranch;
    }

    public Long getSaleId() {
        return this.saleId;
    }

    /**
     * @see ChamberTypeEnum
     */
    public Integer getChamberType() {
        return this.chamberType;
    }

    /**
     * 当前届 id，关联 xhy_org_session.id（理事会/总会 branch_id=0）
     */
    public Long getCurrentSessionId() {
        return this.currentSessionId;
    }

    /**
     * 换届状态 0正常 1换届中。总会没有分支表记录，与分支机构 changeover_status 口径一致。
     */
    public Integer getChangeoverStatus() {
        return this.changeoverStatus;
    }

    public String getNote() {
        return this.note;
    }

    public String getSmsSign() {
        return this.smsSign;
    }

    public String getPackageIds() {
        return this.packageIds;
    }

    /**
     * 合同附件（当前存放链接用,分隔）
     */
    public String getContractAttachment() {
        return this.contractAttachment;
    }

    /**
     * 最新跟进时间
     */
    public Date getLastFollowTime() {
        return this.lastFollowTime;
    }

    public Integer getAllowPay() {
        return this.allowPay;
    }

    public String getSaleName() {
        return this.saleName;
    }

    public String getMinaVersion() {
        return this.minaVersion;
    }

    public String getBdStatCode() {
        return this.bdStatCode;
    }

    public String getMinaCopyright() {
        return this.minaCopyright;
    }

    public Integer getShowType() {
        return this.showType;
    }

    /**
     * 官网信息
     */
    public List<String> getWebSites() {
        return this.webSites;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    /**
     * 商会名字
     */
    public void setName(final String name) {
        this.name = name;
    }

    /**
     * 商会图片
     */
    public void setLogo(final String logo) {
        this.logo = logo;
    }

    public void setPurpose(final String purpose) {
        this.purpose = purpose;
    }

    /**
     * appid
     */
    public void setAppid(final String appid) {
        this.appid = appid;
    }

    public void setSecret(final String secret) {
        this.secret = secret;
    }

    /**
     * 产品等级 0标准版 1高级版 2旗舰版
     */
    public void setProductId(final Integer productId) {
        this.productId = productId;
    }

    /**
     * 产品实际到期时间
     */
    public void setExpireTime(final Date expireTime) {
        this.expireTime = expireTime;
    }

    /**
     * 合同到期时间
     */
    public void setContractExpireTime(final Date contractExpireTime) {
        this.contractExpireTime = contractExpireTime;
    }

    /**
     * 首次合同开始时间
     */
    public void setFirstContractStartTime(final Date firstContractStartTime) {
        this.firstContractStartTime = firstContractStartTime;
    }

    /**
     * 软删除
     */
    public void setDeleted(final Integer deleted) {
        this.deleted = deleted;
    }

    public void setEstablishTime(final Date establishTime) {
        this.establishTime = establishTime;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 二维码
     */
    public void setWxacode(final String wxacode) {
        this.wxacode = wxacode;
    }

    /**
     * 二维码
     */
    public void setApplyCode(final String applyCode) {
        this.applyCode = applyCode;
    }

    public void setCooperateStatus(final Boolean cooperateStatus) {
        this.cooperateStatus = cooperateStatus;
    }

    public void setMinaStatus(final Boolean minaStatus) {
        this.minaStatus = minaStatus;
    }

    /**
     * 网站搬运状态
     */
    public void setSiteTransport(final Boolean siteTransport) {
        this.siteTransport = siteTransport;
    }

    /**
     * 备案状态
     */
    public void setFilings(final Boolean filings) {
        this.filings = filings;
    }

    /**
     * 搭建状态
     */
    public void setBuildStatus(final Boolean buildStatus) {
        this.buildStatus = buildStatus;
    }

    /**
     * 商会地址
     */
    public void setAddress(final String address) {
        this.address = address;
    }

    /**
     * 短信剩余数量
     */
    public void setSmsNumber(final Integer smsNumber) {
        this.smsNumber = smsNumber;
    }

    public void setCloseSms(final String closeSms) {
        this.closeSms = closeSms;
    }

    public void setShortName(final String shortName) {
        this.shortName = shortName;
    }

    public void setNoticeOrder(final String noticeOrder) {
        this.noticeOrder = noticeOrder;
    }

    /**
     * 是否有分支机构
     */
    public void setHaveBranch(final Integer haveBranch) {
        this.haveBranch = haveBranch;
    }

    public void setSaleId(final Long saleId) {
        this.saleId = saleId;
    }

    /**
     * @see ChamberTypeEnum
     */
    public void setChamberType(final Integer chamberType) {
        this.chamberType = chamberType;
    }

    /**
     * 当前届 id，关联 xhy_org_session.id（理事会/总会 branch_id=0）
     */
    public void setCurrentSessionId(final Long currentSessionId) {
        this.currentSessionId = currentSessionId;
    }

    /**
     * 换届状态 0正常 1换届中。总会没有分支表记录，与分支机构 changeover_status 口径一致。
     */
    public void setChangeoverStatus(final Integer changeoverStatus) {
        this.changeoverStatus = changeoverStatus;
    }

    public void setNote(final String note) {
        this.note = note;
    }

    public void setSmsSign(final String smsSign) {
        this.smsSign = smsSign;
    }

    public void setPackageIds(final String packageIds) {
        this.packageIds = packageIds;
    }

    /**
     * 合同附件（当前存放链接用,分隔）
     */
    public void setContractAttachment(final String contractAttachment) {
        this.contractAttachment = contractAttachment;
    }

    /**
     * 最新跟进时间
     */
    public void setLastFollowTime(final Date lastFollowTime) {
        this.lastFollowTime = lastFollowTime;
    }

    public void setAllowPay(final Integer allowPay) {
        this.allowPay = allowPay;
    }

    public void setSaleName(final String saleName) {
        this.saleName = saleName;
    }

    public void setMinaVersion(final String minaVersion) {
        this.minaVersion = minaVersion;
    }

    public void setBdStatCode(final String bdStatCode) {
        this.bdStatCode = bdStatCode;
    }

    public void setMinaCopyright(final String minaCopyright) {
        this.minaCopyright = minaCopyright;
    }

    public void setShowType(final Integer showType) {
        this.showType = showType;
    }

    /**
     * 官网信息
     */
    public void setWebSites(final List<String> webSites) {
        this.webSites = webSites;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof TkChamber)) return false;
        final TkChamber other = (TkChamber) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$productId = this.getProductId();
        final Object other$productId = other.getProductId();
        if (this$productId == null ? other$productId != null : !this$productId.equals(other$productId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$cooperateStatus = this.getCooperateStatus();
        final Object other$cooperateStatus = other.getCooperateStatus();
        if (this$cooperateStatus == null ? other$cooperateStatus != null : !this$cooperateStatus.equals(other$cooperateStatus)) return false;
        final Object this$minaStatus = this.getMinaStatus();
        final Object other$minaStatus = other.getMinaStatus();
        if (this$minaStatus == null ? other$minaStatus != null : !this$minaStatus.equals(other$minaStatus)) return false;
        final Object this$siteTransport = this.getSiteTransport();
        final Object other$siteTransport = other.getSiteTransport();
        if (this$siteTransport == null ? other$siteTransport != null : !this$siteTransport.equals(other$siteTransport)) return false;
        final Object this$filings = this.getFilings();
        final Object other$filings = other.getFilings();
        if (this$filings == null ? other$filings != null : !this$filings.equals(other$filings)) return false;
        final Object this$buildStatus = this.getBuildStatus();
        final Object other$buildStatus = other.getBuildStatus();
        if (this$buildStatus == null ? other$buildStatus != null : !this$buildStatus.equals(other$buildStatus)) return false;
        final Object this$smsNumber = this.getSmsNumber();
        final Object other$smsNumber = other.getSmsNumber();
        if (this$smsNumber == null ? other$smsNumber != null : !this$smsNumber.equals(other$smsNumber)) return false;
        final Object this$haveBranch = this.getHaveBranch();
        final Object other$haveBranch = other.getHaveBranch();
        if (this$haveBranch == null ? other$haveBranch != null : !this$haveBranch.equals(other$haveBranch)) return false;
        final Object this$saleId = this.getSaleId();
        final Object other$saleId = other.getSaleId();
        if (this$saleId == null ? other$saleId != null : !this$saleId.equals(other$saleId)) return false;
        final Object this$chamberType = this.getChamberType();
        final Object other$chamberType = other.getChamberType();
        if (this$chamberType == null ? other$chamberType != null : !this$chamberType.equals(other$chamberType)) return false;
        final Object this$currentSessionId = this.getCurrentSessionId();
        final Object other$currentSessionId = other.getCurrentSessionId();
        if (this$currentSessionId == null ? other$currentSessionId != null : !this$currentSessionId.equals(other$currentSessionId)) return false;
        final Object this$changeoverStatus = this.getChangeoverStatus();
        final Object other$changeoverStatus = other.getChangeoverStatus();
        if (this$changeoverStatus == null ? other$changeoverStatus != null : !this$changeoverStatus.equals(other$changeoverStatus)) return false;
        final Object this$allowPay = this.getAllowPay();
        final Object other$allowPay = other.getAllowPay();
        if (this$allowPay == null ? other$allowPay != null : !this$allowPay.equals(other$allowPay)) return false;
        final Object this$showType = this.getShowType();
        final Object other$showType = other.getShowType();
        if (this$showType == null ? other$showType != null : !this$showType.equals(other$showType)) return false;
        final Object this$name = this.getName();
        final Object other$name = other.getName();
        if (this$name == null ? other$name != null : !this$name.equals(other$name)) return false;
        final Object this$logo = this.getLogo();
        final Object other$logo = other.getLogo();
        if (this$logo == null ? other$logo != null : !this$logo.equals(other$logo)) return false;
        final Object this$purpose = this.getPurpose();
        final Object other$purpose = other.getPurpose();
        if (this$purpose == null ? other$purpose != null : !this$purpose.equals(other$purpose)) return false;
        final Object this$appid = this.getAppid();
        final Object other$appid = other.getAppid();
        if (this$appid == null ? other$appid != null : !this$appid.equals(other$appid)) return false;
        final Object this$secret = this.getSecret();
        final Object other$secret = other.getSecret();
        if (this$secret == null ? other$secret != null : !this$secret.equals(other$secret)) return false;
        final Object this$expireTime = this.getExpireTime();
        final Object other$expireTime = other.getExpireTime();
        if (this$expireTime == null ? other$expireTime != null : !this$expireTime.equals(other$expireTime)) return false;
        final Object this$contractExpireTime = this.getContractExpireTime();
        final Object other$contractExpireTime = other.getContractExpireTime();
        if (this$contractExpireTime == null ? other$contractExpireTime != null : !this$contractExpireTime.equals(other$contractExpireTime)) return false;
        final Object this$firstContractStartTime = this.getFirstContractStartTime();
        final Object other$firstContractStartTime = other.getFirstContractStartTime();
        if (this$firstContractStartTime == null ? other$firstContractStartTime != null : !this$firstContractStartTime.equals(other$firstContractStartTime)) return false;
        final Object this$establishTime = this.getEstablishTime();
        final Object other$establishTime = other.getEstablishTime();
        if (this$establishTime == null ? other$establishTime != null : !this$establishTime.equals(other$establishTime)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$wxacode = this.getWxacode();
        final Object other$wxacode = other.getWxacode();
        if (this$wxacode == null ? other$wxacode != null : !this$wxacode.equals(other$wxacode)) return false;
        final Object this$applyCode = this.getApplyCode();
        final Object other$applyCode = other.getApplyCode();
        if (this$applyCode == null ? other$applyCode != null : !this$applyCode.equals(other$applyCode)) return false;
        final Object this$address = this.getAddress();
        final Object other$address = other.getAddress();
        if (this$address == null ? other$address != null : !this$address.equals(other$address)) return false;
        final Object this$closeSms = this.getCloseSms();
        final Object other$closeSms = other.getCloseSms();
        if (this$closeSms == null ? other$closeSms != null : !this$closeSms.equals(other$closeSms)) return false;
        final Object this$shortName = this.getShortName();
        final Object other$shortName = other.getShortName();
        if (this$shortName == null ? other$shortName != null : !this$shortName.equals(other$shortName)) return false;
        final Object this$noticeOrder = this.getNoticeOrder();
        final Object other$noticeOrder = other.getNoticeOrder();
        if (this$noticeOrder == null ? other$noticeOrder != null : !this$noticeOrder.equals(other$noticeOrder)) return false;
        final Object this$note = this.getNote();
        final Object other$note = other.getNote();
        if (this$note == null ? other$note != null : !this$note.equals(other$note)) return false;
        final Object this$smsSign = this.getSmsSign();
        final Object other$smsSign = other.getSmsSign();
        if (this$smsSign == null ? other$smsSign != null : !this$smsSign.equals(other$smsSign)) return false;
        final Object this$packageIds = this.getPackageIds();
        final Object other$packageIds = other.getPackageIds();
        if (this$packageIds == null ? other$packageIds != null : !this$packageIds.equals(other$packageIds)) return false;
        final Object this$contractAttachment = this.getContractAttachment();
        final Object other$contractAttachment = other.getContractAttachment();
        if (this$contractAttachment == null ? other$contractAttachment != null : !this$contractAttachment.equals(other$contractAttachment)) return false;
        final Object this$lastFollowTime = this.getLastFollowTime();
        final Object other$lastFollowTime = other.getLastFollowTime();
        if (this$lastFollowTime == null ? other$lastFollowTime != null : !this$lastFollowTime.equals(other$lastFollowTime)) return false;
        final Object this$saleName = this.getSaleName();
        final Object other$saleName = other.getSaleName();
        if (this$saleName == null ? other$saleName != null : !this$saleName.equals(other$saleName)) return false;
        final Object this$minaVersion = this.getMinaVersion();
        final Object other$minaVersion = other.getMinaVersion();
        if (this$minaVersion == null ? other$minaVersion != null : !this$minaVersion.equals(other$minaVersion)) return false;
        final Object this$bdStatCode = this.getBdStatCode();
        final Object other$bdStatCode = other.getBdStatCode();
        if (this$bdStatCode == null ? other$bdStatCode != null : !this$bdStatCode.equals(other$bdStatCode)) return false;
        final Object this$minaCopyright = this.getMinaCopyright();
        final Object other$minaCopyright = other.getMinaCopyright();
        if (this$minaCopyright == null ? other$minaCopyright != null : !this$minaCopyright.equals(other$minaCopyright)) return false;
        final Object this$webSites = this.getWebSites();
        final Object other$webSites = other.getWebSites();
        if (this$webSites == null ? other$webSites != null : !this$webSites.equals(other$webSites)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof TkChamber;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $productId = this.getProductId();
        result = result * PRIME + ($productId == null ? 43 : $productId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $cooperateStatus = this.getCooperateStatus();
        result = result * PRIME + ($cooperateStatus == null ? 43 : $cooperateStatus.hashCode());
        final Object $minaStatus = this.getMinaStatus();
        result = result * PRIME + ($minaStatus == null ? 43 : $minaStatus.hashCode());
        final Object $siteTransport = this.getSiteTransport();
        result = result * PRIME + ($siteTransport == null ? 43 : $siteTransport.hashCode());
        final Object $filings = this.getFilings();
        result = result * PRIME + ($filings == null ? 43 : $filings.hashCode());
        final Object $buildStatus = this.getBuildStatus();
        result = result * PRIME + ($buildStatus == null ? 43 : $buildStatus.hashCode());
        final Object $smsNumber = this.getSmsNumber();
        result = result * PRIME + ($smsNumber == null ? 43 : $smsNumber.hashCode());
        final Object $haveBranch = this.getHaveBranch();
        result = result * PRIME + ($haveBranch == null ? 43 : $haveBranch.hashCode());
        final Object $saleId = this.getSaleId();
        result = result * PRIME + ($saleId == null ? 43 : $saleId.hashCode());
        final Object $chamberType = this.getChamberType();
        result = result * PRIME + ($chamberType == null ? 43 : $chamberType.hashCode());
        final Object $currentSessionId = this.getCurrentSessionId();
        result = result * PRIME + ($currentSessionId == null ? 43 : $currentSessionId.hashCode());
        final Object $changeoverStatus = this.getChangeoverStatus();
        result = result * PRIME + ($changeoverStatus == null ? 43 : $changeoverStatus.hashCode());
        final Object $allowPay = this.getAllowPay();
        result = result * PRIME + ($allowPay == null ? 43 : $allowPay.hashCode());
        final Object $showType = this.getShowType();
        result = result * PRIME + ($showType == null ? 43 : $showType.hashCode());
        final Object $name = this.getName();
        result = result * PRIME + ($name == null ? 43 : $name.hashCode());
        final Object $logo = this.getLogo();
        result = result * PRIME + ($logo == null ? 43 : $logo.hashCode());
        final Object $purpose = this.getPurpose();
        result = result * PRIME + ($purpose == null ? 43 : $purpose.hashCode());
        final Object $appid = this.getAppid();
        result = result * PRIME + ($appid == null ? 43 : $appid.hashCode());
        final Object $secret = this.getSecret();
        result = result * PRIME + ($secret == null ? 43 : $secret.hashCode());
        final Object $expireTime = this.getExpireTime();
        result = result * PRIME + ($expireTime == null ? 43 : $expireTime.hashCode());
        final Object $contractExpireTime = this.getContractExpireTime();
        result = result * PRIME + ($contractExpireTime == null ? 43 : $contractExpireTime.hashCode());
        final Object $firstContractStartTime = this.getFirstContractStartTime();
        result = result * PRIME + ($firstContractStartTime == null ? 43 : $firstContractStartTime.hashCode());
        final Object $establishTime = this.getEstablishTime();
        result = result * PRIME + ($establishTime == null ? 43 : $establishTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $wxacode = this.getWxacode();
        result = result * PRIME + ($wxacode == null ? 43 : $wxacode.hashCode());
        final Object $applyCode = this.getApplyCode();
        result = result * PRIME + ($applyCode == null ? 43 : $applyCode.hashCode());
        final Object $address = this.getAddress();
        result = result * PRIME + ($address == null ? 43 : $address.hashCode());
        final Object $closeSms = this.getCloseSms();
        result = result * PRIME + ($closeSms == null ? 43 : $closeSms.hashCode());
        final Object $shortName = this.getShortName();
        result = result * PRIME + ($shortName == null ? 43 : $shortName.hashCode());
        final Object $noticeOrder = this.getNoticeOrder();
        result = result * PRIME + ($noticeOrder == null ? 43 : $noticeOrder.hashCode());
        final Object $note = this.getNote();
        result = result * PRIME + ($note == null ? 43 : $note.hashCode());
        final Object $smsSign = this.getSmsSign();
        result = result * PRIME + ($smsSign == null ? 43 : $smsSign.hashCode());
        final Object $packageIds = this.getPackageIds();
        result = result * PRIME + ($packageIds == null ? 43 : $packageIds.hashCode());
        final Object $contractAttachment = this.getContractAttachment();
        result = result * PRIME + ($contractAttachment == null ? 43 : $contractAttachment.hashCode());
        final Object $lastFollowTime = this.getLastFollowTime();
        result = result * PRIME + ($lastFollowTime == null ? 43 : $lastFollowTime.hashCode());
        final Object $saleName = this.getSaleName();
        result = result * PRIME + ($saleName == null ? 43 : $saleName.hashCode());
        final Object $minaVersion = this.getMinaVersion();
        result = result * PRIME + ($minaVersion == null ? 43 : $minaVersion.hashCode());
        final Object $bdStatCode = this.getBdStatCode();
        result = result * PRIME + ($bdStatCode == null ? 43 : $bdStatCode.hashCode());
        final Object $minaCopyright = this.getMinaCopyright();
        result = result * PRIME + ($minaCopyright == null ? 43 : $minaCopyright.hashCode());
        final Object $webSites = this.getWebSites();
        result = result * PRIME + ($webSites == null ? 43 : $webSites.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "TkChamber(id=" + this.getId() + ", name=" + this.getName() + ", logo=" + this.getLogo() + ", purpose=" + this.getPurpose() + ", appid=" + this.getAppid() + ", secret=" + this.getSecret() + ", productId=" + this.getProductId() + ", expireTime=" + this.getExpireTime() + ", contractExpireTime=" + this.getContractExpireTime() + ", firstContractStartTime=" + this.getFirstContractStartTime() + ", deleted=" + this.getDeleted() + ", establishTime=" + this.getEstablishTime() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", wxacode=" + this.getWxacode() + ", applyCode=" + this.getApplyCode() + ", cooperateStatus=" + this.getCooperateStatus() + ", minaStatus=" + this.getMinaStatus() + ", siteTransport=" + this.getSiteTransport() + ", filings=" + this.getFilings() + ", buildStatus=" + this.getBuildStatus() + ", address=" + this.getAddress() + ", smsNumber=" + this.getSmsNumber() + ", closeSms=" + this.getCloseSms() + ", shortName=" + this.getShortName() + ", noticeOrder=" + this.getNoticeOrder() + ", haveBranch=" + this.getHaveBranch() + ", saleId=" + this.getSaleId() + ", chamberType=" + this.getChamberType() + ", currentSessionId=" + this.getCurrentSessionId() + ", changeoverStatus=" + this.getChangeoverStatus() + ", note=" + this.getNote() + ", smsSign=" + this.getSmsSign() + ", packageIds=" + this.getPackageIds() + ", contractAttachment=" + this.getContractAttachment() + ", lastFollowTime=" + this.getLastFollowTime() + ", allowPay=" + this.getAllowPay() + ", saleName=" + this.getSaleName() + ", minaVersion=" + this.getMinaVersion() + ", bdStatCode=" + this.getBdStatCode() + ", minaCopyright=" + this.getMinaCopyright() + ", showType=" + this.getShowType() + ", webSites=" + this.getWebSites() + ")";
    }
}
