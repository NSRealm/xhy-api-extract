package com.shy.db.entity;

import com.shy.common.bo.ChamberBranchBo;
import com.shy.common.itfc.HasSort;
import org.springframework.beans.BeanUtils;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_chamber_branch`")
public class TkChamberBranch implements Serializable, HasSort<Integer> {
    /**
     * 主键
     */
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    /**
     * 租户 id（登录租户，由服务端覆盖）
     */
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 分会名字
     */
    @Column(name = "`branch_name`")
    @NotBlank(message = "分会名必传！")
    private String branchName;
    /**
     * 分会名字
     */
    @Column(name = "`branch_logo`")
    private String branchLogo;
    /**
     * 预留，上下移动
     */
    @Column(name = "`sort_order`")
    private Integer sortOrder;
    /**
     * 分支机构类型 1 分会 2 专委会 3 入驻商会 4 服务中心
     */
    @Column(name = "`branch_type`")
    @NotNull(message = "类型必传！")
    private Integer branchType;
    @Column(name = "`branch_address`")
    private String branchAddress;
    /**
     * 分会简介
     */
    @Column(name = "`introduction`")
    private String introduction;
    @Column(name = "`branch_cert`")
    private String branchCert;
    /**
     * 服务中心服务区域的行政代码（仅服务中心模式生效，单选）
     */
    @Column(name = "service_region_code")
    private Integer serviceRegionCode;
    /**
     * 预留字段，1-上线0-下线
     */
    @Column(name = "`upline`")
    private Integer upline;
    /**
     * 可申请任职机构的会员类型 0均不可 1仅个人 2仅单位 3个人单位均可
     */
    @Column(name = "`offer_apply_member_type`")
    private Integer offerApplyMemberType;
    /**
     * 可作为入会申请所属的会员类型 0均不可 1仅个人 2仅单位 3个人单位均可
     */
    @Column(name = "`member_apply_member_type`")
    private Integer memberApplyMemberType;
    /**
     * 换届状态 0正常 1换届中
     */
    @Column(name = "`changeover_status`")
    private Integer changeoverStatus;
    /**
     * 当前届 id，关联 xhy_org_session.id
     */
    @Column(name = "`current_session_id`")
    private Long currentSessionId;
    @Column(name = "tag_id")
    private Integer tagId;
    /**
     * 是否软删除1表示删除
     */
    @Column(name = "`deleted`")
    private Integer deleted;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`app_path`")
    private String appPath;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`app_id`")
    private String appId;
    @Column(name = "`tags`")
    private String tags;
    @Column(name = "`branch_class`")
    private String branchClass;
    @Transient
    private Integer type;
    @Transient
    private String president;
    @Transient
    private String presidentUnit;
    /**
     * 商会标签（目前只有入驻商会有）
     */
    @Transient
    private String classificationTags;
    /**
     * 商会标签id（目前只有入驻商会有）
     */
    @Transient
    private String classificationIds;
    @Transient
    private String parentId;
    @Transient
    private String sonId;
    @Transient
    private String tagName;
    @Transient
    private XhyOrgSession session;
    /**
     * 待候选人数
     */
    @Transient
    private Integer candidateCount;

    public Integer getBranchId() {
        return id;
    }

    public ChamberBranchBo toBo() {
        ChamberBranchBo chamberBranchBo = new ChamberBranchBo();
        BeanUtils.copyProperties(this, chamberBranchBo);
        return chamberBranchBo;
    }

    public TkChamberBranch() {
    }

    /**
     * 主键
     */
    public Integer getId() {
        return this.id;
    }

    /**
     * 租户 id（登录租户，由服务端覆盖）
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 分会名字
     */
    public String getBranchName() {
        return this.branchName;
    }

    /**
     * 分会名字
     */
    public String getBranchLogo() {
        return this.branchLogo;
    }

    /**
     * 预留，上下移动
     */
    public Integer getSortOrder() {
        return this.sortOrder;
    }

    /**
     * 分支机构类型 1 分会 2 专委会 3 入驻商会 4 服务中心
     */
    public Integer getBranchType() {
        return this.branchType;
    }

    public String getBranchAddress() {
        return this.branchAddress;
    }

    /**
     * 分会简介
     */
    public String getIntroduction() {
        return this.introduction;
    }

    public String getBranchCert() {
        return this.branchCert;
    }

    /**
     * 服务中心服务区域的行政代码（仅服务中心模式生效，单选）
     */
    public Integer getServiceRegionCode() {
        return this.serviceRegionCode;
    }

    /**
     * 预留字段，1-上线0-下线
     */
    public Integer getUpline() {
        return this.upline;
    }

    /**
     * 可申请任职机构的会员类型 0均不可 1仅个人 2仅单位 3个人单位均可
     */
    public Integer getOfferApplyMemberType() {
        return this.offerApplyMemberType;
    }

    /**
     * 可作为入会申请所属的会员类型 0均不可 1仅个人 2仅单位 3个人单位均可
     */
    public Integer getMemberApplyMemberType() {
        return this.memberApplyMemberType;
    }

    /**
     * 换届状态 0正常 1换届中
     */
    public Integer getChangeoverStatus() {
        return this.changeoverStatus;
    }

    /**
     * 当前届 id，关联 xhy_org_session.id
     */
    public Long getCurrentSessionId() {
        return this.currentSessionId;
    }

    public Integer getTagId() {
        return this.tagId;
    }

    /**
     * 是否软删除1表示删除
     */
    public Integer getDeleted() {
        return this.deleted;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public String getAppPath() {
        return this.appPath;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public String getAppId() {
        return this.appId;
    }

    public String getTags() {
        return this.tags;
    }

    public String getBranchClass() {
        return this.branchClass;
    }

    public Integer getType() {
        return this.type;
    }

    public String getPresident() {
        return this.president;
    }

    public String getPresidentUnit() {
        return this.presidentUnit;
    }

    /**
     * 商会标签（目前只有入驻商会有）
     */
    public String getClassificationTags() {
        return this.classificationTags;
    }

    /**
     * 商会标签id（目前只有入驻商会有）
     */
    public String getClassificationIds() {
        return this.classificationIds;
    }

    public String getParentId() {
        return this.parentId;
    }

    public String getSonId() {
        return this.sonId;
    }

    public String getTagName() {
        return this.tagName;
    }

    public XhyOrgSession getSession() {
        return this.session;
    }

    /**
     * 待候选人数
     */
    public Integer getCandidateCount() {
        return this.candidateCount;
    }

    /**
     * 主键
     */
    public void setId(final Integer id) {
        this.id = id;
    }

    /**
     * 租户 id（登录租户，由服务端覆盖）
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 分会名字
     */
    public void setBranchName(final String branchName) {
        this.branchName = branchName;
    }

    /**
     * 分会名字
     */
    public void setBranchLogo(final String branchLogo) {
        this.branchLogo = branchLogo;
    }

    /**
     * 预留，上下移动
     */
    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * 分支机构类型 1 分会 2 专委会 3 入驻商会 4 服务中心
     */
    public void setBranchType(final Integer branchType) {
        this.branchType = branchType;
    }

    public void setBranchAddress(final String branchAddress) {
        this.branchAddress = branchAddress;
    }

    /**
     * 分会简介
     */
    public void setIntroduction(final String introduction) {
        this.introduction = introduction;
    }

    public void setBranchCert(final String branchCert) {
        this.branchCert = branchCert;
    }

    /**
     * 服务中心服务区域的行政代码（仅服务中心模式生效，单选）
     */
    public void setServiceRegionCode(final Integer serviceRegionCode) {
        this.serviceRegionCode = serviceRegionCode;
    }

    /**
     * 预留字段，1-上线0-下线
     */
    public void setUpline(final Integer upline) {
        this.upline = upline;
    }

    /**
     * 可申请任职机构的会员类型 0均不可 1仅个人 2仅单位 3个人单位均可
     */
    public void setOfferApplyMemberType(final Integer offerApplyMemberType) {
        this.offerApplyMemberType = offerApplyMemberType;
    }

    /**
     * 可作为入会申请所属的会员类型 0均不可 1仅个人 2仅单位 3个人单位均可
     */
    public void setMemberApplyMemberType(final Integer memberApplyMemberType) {
        this.memberApplyMemberType = memberApplyMemberType;
    }

    /**
     * 换届状态 0正常 1换届中
     */
    public void setChangeoverStatus(final Integer changeoverStatus) {
        this.changeoverStatus = changeoverStatus;
    }

    /**
     * 当前届 id，关联 xhy_org_session.id
     */
    public void setCurrentSessionId(final Long currentSessionId) {
        this.currentSessionId = currentSessionId;
    }

    public void setTagId(final Integer tagId) {
        this.tagId = tagId;
    }

    /**
     * 是否软删除1表示删除
     */
    public void setDeleted(final Integer deleted) {
        this.deleted = deleted;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setAppPath(final String appPath) {
        this.appPath = appPath;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setAppId(final String appId) {
        this.appId = appId;
    }

    public void setTags(final String tags) {
        this.tags = tags;
    }

    public void setBranchClass(final String branchClass) {
        this.branchClass = branchClass;
    }

    public void setType(final Integer type) {
        this.type = type;
    }

    public void setPresident(final String president) {
        this.president = president;
    }

    public void setPresidentUnit(final String presidentUnit) {
        this.presidentUnit = presidentUnit;
    }

    /**
     * 商会标签（目前只有入驻商会有）
     */
    public void setClassificationTags(final String classificationTags) {
        this.classificationTags = classificationTags;
    }

    /**
     * 商会标签id（目前只有入驻商会有）
     */
    public void setClassificationIds(final String classificationIds) {
        this.classificationIds = classificationIds;
    }

    public void setParentId(final String parentId) {
        this.parentId = parentId;
    }

    public void setSonId(final String sonId) {
        this.sonId = sonId;
    }

    public void setTagName(final String tagName) {
        this.tagName = tagName;
    }

    public void setSession(final XhyOrgSession session) {
        this.session = session;
    }

    /**
     * 待候选人数
     */
    public void setCandidateCount(final Integer candidateCount) {
        this.candidateCount = candidateCount;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof TkChamberBranch)) return false;
        final TkChamberBranch other = (TkChamberBranch) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$branchType = this.getBranchType();
        final Object other$branchType = other.getBranchType();
        if (this$branchType == null ? other$branchType != null : !this$branchType.equals(other$branchType)) return false;
        final Object this$serviceRegionCode = this.getServiceRegionCode();
        final Object other$serviceRegionCode = other.getServiceRegionCode();
        if (this$serviceRegionCode == null ? other$serviceRegionCode != null : !this$serviceRegionCode.equals(other$serviceRegionCode)) return false;
        final Object this$upline = this.getUpline();
        final Object other$upline = other.getUpline();
        if (this$upline == null ? other$upline != null : !this$upline.equals(other$upline)) return false;
        final Object this$offerApplyMemberType = this.getOfferApplyMemberType();
        final Object other$offerApplyMemberType = other.getOfferApplyMemberType();
        if (this$offerApplyMemberType == null ? other$offerApplyMemberType != null : !this$offerApplyMemberType.equals(other$offerApplyMemberType)) return false;
        final Object this$memberApplyMemberType = this.getMemberApplyMemberType();
        final Object other$memberApplyMemberType = other.getMemberApplyMemberType();
        if (this$memberApplyMemberType == null ? other$memberApplyMemberType != null : !this$memberApplyMemberType.equals(other$memberApplyMemberType)) return false;
        final Object this$changeoverStatus = this.getChangeoverStatus();
        final Object other$changeoverStatus = other.getChangeoverStatus();
        if (this$changeoverStatus == null ? other$changeoverStatus != null : !this$changeoverStatus.equals(other$changeoverStatus)) return false;
        final Object this$currentSessionId = this.getCurrentSessionId();
        final Object other$currentSessionId = other.getCurrentSessionId();
        if (this$currentSessionId == null ? other$currentSessionId != null : !this$currentSessionId.equals(other$currentSessionId)) return false;
        final Object this$tagId = this.getTagId();
        final Object other$tagId = other.getTagId();
        if (this$tagId == null ? other$tagId != null : !this$tagId.equals(other$tagId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$candidateCount = this.getCandidateCount();
        final Object other$candidateCount = other.getCandidateCount();
        if (this$candidateCount == null ? other$candidateCount != null : !this$candidateCount.equals(other$candidateCount)) return false;
        final Object this$branchName = this.getBranchName();
        final Object other$branchName = other.getBranchName();
        if (this$branchName == null ? other$branchName != null : !this$branchName.equals(other$branchName)) return false;
        final Object this$branchLogo = this.getBranchLogo();
        final Object other$branchLogo = other.getBranchLogo();
        if (this$branchLogo == null ? other$branchLogo != null : !this$branchLogo.equals(other$branchLogo)) return false;
        final Object this$branchAddress = this.getBranchAddress();
        final Object other$branchAddress = other.getBranchAddress();
        if (this$branchAddress == null ? other$branchAddress != null : !this$branchAddress.equals(other$branchAddress)) return false;
        final Object this$introduction = this.getIntroduction();
        final Object other$introduction = other.getIntroduction();
        if (this$introduction == null ? other$introduction != null : !this$introduction.equals(other$introduction)) return false;
        final Object this$branchCert = this.getBranchCert();
        final Object other$branchCert = other.getBranchCert();
        if (this$branchCert == null ? other$branchCert != null : !this$branchCert.equals(other$branchCert)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$appPath = this.getAppPath();
        final Object other$appPath = other.getAppPath();
        if (this$appPath == null ? other$appPath != null : !this$appPath.equals(other$appPath)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$appId = this.getAppId();
        final Object other$appId = other.getAppId();
        if (this$appId == null ? other$appId != null : !this$appId.equals(other$appId)) return false;
        final Object this$tags = this.getTags();
        final Object other$tags = other.getTags();
        if (this$tags == null ? other$tags != null : !this$tags.equals(other$tags)) return false;
        final Object this$branchClass = this.getBranchClass();
        final Object other$branchClass = other.getBranchClass();
        if (this$branchClass == null ? other$branchClass != null : !this$branchClass.equals(other$branchClass)) return false;
        final Object this$president = this.getPresident();
        final Object other$president = other.getPresident();
        if (this$president == null ? other$president != null : !this$president.equals(other$president)) return false;
        final Object this$presidentUnit = this.getPresidentUnit();
        final Object other$presidentUnit = other.getPresidentUnit();
        if (this$presidentUnit == null ? other$presidentUnit != null : !this$presidentUnit.equals(other$presidentUnit)) return false;
        final Object this$classificationTags = this.getClassificationTags();
        final Object other$classificationTags = other.getClassificationTags();
        if (this$classificationTags == null ? other$classificationTags != null : !this$classificationTags.equals(other$classificationTags)) return false;
        final Object this$classificationIds = this.getClassificationIds();
        final Object other$classificationIds = other.getClassificationIds();
        if (this$classificationIds == null ? other$classificationIds != null : !this$classificationIds.equals(other$classificationIds)) return false;
        final Object this$parentId = this.getParentId();
        final Object other$parentId = other.getParentId();
        if (this$parentId == null ? other$parentId != null : !this$parentId.equals(other$parentId)) return false;
        final Object this$sonId = this.getSonId();
        final Object other$sonId = other.getSonId();
        if (this$sonId == null ? other$sonId != null : !this$sonId.equals(other$sonId)) return false;
        final Object this$tagName = this.getTagName();
        final Object other$tagName = other.getTagName();
        if (this$tagName == null ? other$tagName != null : !this$tagName.equals(other$tagName)) return false;
        final Object this$session = this.getSession();
        final Object other$session = other.getSession();
        if (this$session == null ? other$session != null : !this$session.equals(other$session)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof TkChamberBranch;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $branchType = this.getBranchType();
        result = result * PRIME + ($branchType == null ? 43 : $branchType.hashCode());
        final Object $serviceRegionCode = this.getServiceRegionCode();
        result = result * PRIME + ($serviceRegionCode == null ? 43 : $serviceRegionCode.hashCode());
        final Object $upline = this.getUpline();
        result = result * PRIME + ($upline == null ? 43 : $upline.hashCode());
        final Object $offerApplyMemberType = this.getOfferApplyMemberType();
        result = result * PRIME + ($offerApplyMemberType == null ? 43 : $offerApplyMemberType.hashCode());
        final Object $memberApplyMemberType = this.getMemberApplyMemberType();
        result = result * PRIME + ($memberApplyMemberType == null ? 43 : $memberApplyMemberType.hashCode());
        final Object $changeoverStatus = this.getChangeoverStatus();
        result = result * PRIME + ($changeoverStatus == null ? 43 : $changeoverStatus.hashCode());
        final Object $currentSessionId = this.getCurrentSessionId();
        result = result * PRIME + ($currentSessionId == null ? 43 : $currentSessionId.hashCode());
        final Object $tagId = this.getTagId();
        result = result * PRIME + ($tagId == null ? 43 : $tagId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $candidateCount = this.getCandidateCount();
        result = result * PRIME + ($candidateCount == null ? 43 : $candidateCount.hashCode());
        final Object $branchName = this.getBranchName();
        result = result * PRIME + ($branchName == null ? 43 : $branchName.hashCode());
        final Object $branchLogo = this.getBranchLogo();
        result = result * PRIME + ($branchLogo == null ? 43 : $branchLogo.hashCode());
        final Object $branchAddress = this.getBranchAddress();
        result = result * PRIME + ($branchAddress == null ? 43 : $branchAddress.hashCode());
        final Object $introduction = this.getIntroduction();
        result = result * PRIME + ($introduction == null ? 43 : $introduction.hashCode());
        final Object $branchCert = this.getBranchCert();
        result = result * PRIME + ($branchCert == null ? 43 : $branchCert.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $appPath = this.getAppPath();
        result = result * PRIME + ($appPath == null ? 43 : $appPath.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $appId = this.getAppId();
        result = result * PRIME + ($appId == null ? 43 : $appId.hashCode());
        final Object $tags = this.getTags();
        result = result * PRIME + ($tags == null ? 43 : $tags.hashCode());
        final Object $branchClass = this.getBranchClass();
        result = result * PRIME + ($branchClass == null ? 43 : $branchClass.hashCode());
        final Object $president = this.getPresident();
        result = result * PRIME + ($president == null ? 43 : $president.hashCode());
        final Object $presidentUnit = this.getPresidentUnit();
        result = result * PRIME + ($presidentUnit == null ? 43 : $presidentUnit.hashCode());
        final Object $classificationTags = this.getClassificationTags();
        result = result * PRIME + ($classificationTags == null ? 43 : $classificationTags.hashCode());
        final Object $classificationIds = this.getClassificationIds();
        result = result * PRIME + ($classificationIds == null ? 43 : $classificationIds.hashCode());
        final Object $parentId = this.getParentId();
        result = result * PRIME + ($parentId == null ? 43 : $parentId.hashCode());
        final Object $sonId = this.getSonId();
        result = result * PRIME + ($sonId == null ? 43 : $sonId.hashCode());
        final Object $tagName = this.getTagName();
        result = result * PRIME + ($tagName == null ? 43 : $tagName.hashCode());
        final Object $session = this.getSession();
        result = result * PRIME + ($session == null ? 43 : $session.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "TkChamberBranch(id=" + this.getId() + ", shId=" + this.getShId() + ", branchName=" + this.getBranchName() + ", branchLogo=" + this.getBranchLogo() + ", sortOrder=" + this.getSortOrder() + ", branchType=" + this.getBranchType() + ", branchAddress=" + this.getBranchAddress() + ", introduction=" + this.getIntroduction() + ", branchCert=" + this.getBranchCert() + ", serviceRegionCode=" + this.getServiceRegionCode() + ", upline=" + this.getUpline() + ", offerApplyMemberType=" + this.getOfferApplyMemberType() + ", memberApplyMemberType=" + this.getMemberApplyMemberType() + ", changeoverStatus=" + this.getChangeoverStatus() + ", currentSessionId=" + this.getCurrentSessionId() + ", tagId=" + this.getTagId() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", appPath=" + this.getAppPath() + ", updateTime=" + this.getUpdateTime() + ", appId=" + this.getAppId() + ", tags=" + this.getTags() + ", branchClass=" + this.getBranchClass() + ", type=" + this.getType() + ", president=" + this.getPresident() + ", presidentUnit=" + this.getPresidentUnit() + ", classificationTags=" + this.getClassificationTags() + ", classificationIds=" + this.getClassificationIds() + ", parentId=" + this.getParentId() + ", sonId=" + this.getSonId() + ", tagName=" + this.getTagName() + ", session=" + this.getSession() + ", candidateCount=" + this.getCandidateCount() + ")";
    }
}
