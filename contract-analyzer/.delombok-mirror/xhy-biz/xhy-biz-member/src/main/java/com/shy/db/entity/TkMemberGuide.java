package com.shy.db.entity;

import cn.hutool.http.HttpUtil;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.Valid;
import org.apache.commons.lang3.StringUtils;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_member_guide`")
public class TkMemberGuide implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    /**
     * 协会id
     */
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 用户id
     */
    @Column(name = "`member_id`")
    @NotNull(groups = Valid.Create.class, message = "memberId can\'t be null!")
    private Long memberId;
    /**
     * 排序号
     */
    @Column(name = "`sort_order`")
    private Integer sortOrder;
    /**
     * 排序号
     */
    @Column(name = "`branch_id`")
    private Integer branchId;
    /**
     * 标题配图
     */
    @Column(name = "`thumb_img`")
    private String thumbImg;
    /**
     * 头像截图
     */
    @Column(name = "`snapshot`")
    private String snapshot;
    /**
     * 前言简介
     */
    @Column(name = "`foreword`")
    private String foreword;
    /**
     * 发布时间，或上线时间
     */
    @Column(name = "`publish_time`")
    private Date publishTime;
    /**
     * 发布的状态
     */
    @Column(name = "`publish_status`")
    private Integer publishStatus;
    @Column(name = "share_title")
    private String shareTitle;
    /**
     * 是否软删除1表示删除
     */
    @Column(name = "`deleted`")
    private Integer deleted;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    /**
     * 正文内容
     */
    @Column(name = "`article`")
    private String article;
    @Column(name = "content_style")
    private Integer contentStyle;
    @Transient
    private String wxacode;
    @Transient
    private Integer jobId;
    @Transient
    private String userName;
    @Transient
    private String companyName;
    @Transient
    private String companyJob;
    @Transient
    private String jobName;
    @Transient
    private String socialDuty;
    @Transient
    private Integer memberType;
    @Transient
    private Integer showType;
    @Transient
    private Integer categorySn;
    @Transient
    private Integer jobSort;
    @Transient
    private String memberIntroduction;
    @Transient
    private String companyProduct;
    @Transient
    private String companyBrief;
    /**
     * 兼容老版本小程序---2.6.2之前
     */
    @Transient
    private Long userId;
    private static final long serialVersionUID = 1L;

    public String getMemberIntroduction() {
        //兼容代码，小程序3.0.4后可删
        return StringUtils.isNotBlank(memberIntroduction) ? COSClientUtils.getContentByUrl(memberIntroduction) : memberIntroduction;
    }

    public String getCompanyProduct() {
        //兼容代码，小程序3.0.4后可删
        return StringUtils.isNotBlank(companyProduct) ? COSClientUtils.getContentByUrl(companyProduct) : companyProduct;
    }

    public String getCompanyBrief() {
        //兼容代码，小程序3.0.4后可删
        return StringUtils.isNotBlank(companyBrief) ? COSClientUtils.getContentByUrl(companyBrief) : companyBrief;
    }

    public TkMemberGuide() {
    }

    public Integer getId() {
        return this.id;
    }

    /**
     * 协会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 用户id
     */
    public Long getMemberId() {
        return this.memberId;
    }

    /**
     * 排序号
     */
    public Integer getSortOrder() {
        return this.sortOrder;
    }

    /**
     * 排序号
     */
    public Integer getBranchId() {
        return this.branchId;
    }

    /**
     * 标题配图
     */
    public String getThumbImg() {
        return this.thumbImg;
    }

    /**
     * 头像截图
     */
    public String getSnapshot() {
        return this.snapshot;
    }

    /**
     * 前言简介
     */
    public String getForeword() {
        return this.foreword;
    }

    /**
     * 发布时间，或上线时间
     */
    public Date getPublishTime() {
        return this.publishTime;
    }

    /**
     * 发布的状态
     */
    public Integer getPublishStatus() {
        return this.publishStatus;
    }

    public String getShareTitle() {
        return this.shareTitle;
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

    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 正文内容
     */
    public String getArticle() {
        return this.article;
    }

    public Integer getContentStyle() {
        return this.contentStyle;
    }

    public String getWxacode() {
        return this.wxacode;
    }

    public Integer getJobId() {
        return this.jobId;
    }

    public String getUserName() {
        return this.userName;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getCompanyJob() {
        return this.companyJob;
    }

    public String getJobName() {
        return this.jobName;
    }

    public String getSocialDuty() {
        return this.socialDuty;
    }

    public Integer getMemberType() {
        return this.memberType;
    }

    public Integer getShowType() {
        return this.showType;
    }

    public Integer getCategorySn() {
        return this.categorySn;
    }

    public Integer getJobSort() {
        return this.jobSort;
    }

    /**
     * 兼容老版本小程序---2.6.2之前
     */
    public Long getUserId() {
        return this.userId;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    /**
     * 协会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 用户id
     */
    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    /**
     * 排序号
     */
    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * 排序号
     */
    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    /**
     * 标题配图
     */
    public void setThumbImg(final String thumbImg) {
        this.thumbImg = thumbImg;
    }

    /**
     * 头像截图
     */
    public void setSnapshot(final String snapshot) {
        this.snapshot = snapshot;
    }

    /**
     * 前言简介
     */
    public void setForeword(final String foreword) {
        this.foreword = foreword;
    }

    /**
     * 发布时间，或上线时间
     */
    public void setPublishTime(final Date publishTime) {
        this.publishTime = publishTime;
    }

    /**
     * 发布的状态
     */
    public void setPublishStatus(final Integer publishStatus) {
        this.publishStatus = publishStatus;
    }

    public void setShareTitle(final String shareTitle) {
        this.shareTitle = shareTitle;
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

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 正文内容
     */
    public void setArticle(final String article) {
        this.article = article;
    }

    public void setContentStyle(final Integer contentStyle) {
        this.contentStyle = contentStyle;
    }

    public void setWxacode(final String wxacode) {
        this.wxacode = wxacode;
    }

    public void setJobId(final Integer jobId) {
        this.jobId = jobId;
    }

    public void setUserName(final String userName) {
        this.userName = userName;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setSocialDuty(final String socialDuty) {
        this.socialDuty = socialDuty;
    }

    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    public void setShowType(final Integer showType) {
        this.showType = showType;
    }

    public void setCategorySn(final Integer categorySn) {
        this.categorySn = categorySn;
    }

    public void setJobSort(final Integer jobSort) {
        this.jobSort = jobSort;
    }

    public void setMemberIntroduction(final String memberIntroduction) {
        this.memberIntroduction = memberIntroduction;
    }

    public void setCompanyProduct(final String companyProduct) {
        this.companyProduct = companyProduct;
    }

    public void setCompanyBrief(final String companyBrief) {
        this.companyBrief = companyBrief;
    }

    /**
     * 兼容老版本小程序---2.6.2之前
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof TkMemberGuide)) return false;
        final TkMemberGuide other = (TkMemberGuide) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$publishStatus = this.getPublishStatus();
        final Object other$publishStatus = other.getPublishStatus();
        if (this$publishStatus == null ? other$publishStatus != null : !this$publishStatus.equals(other$publishStatus)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$contentStyle = this.getContentStyle();
        final Object other$contentStyle = other.getContentStyle();
        if (this$contentStyle == null ? other$contentStyle != null : !this$contentStyle.equals(other$contentStyle)) return false;
        final Object this$jobId = this.getJobId();
        final Object other$jobId = other.getJobId();
        if (this$jobId == null ? other$jobId != null : !this$jobId.equals(other$jobId)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$showType = this.getShowType();
        final Object other$showType = other.getShowType();
        if (this$showType == null ? other$showType != null : !this$showType.equals(other$showType)) return false;
        final Object this$categorySn = this.getCategorySn();
        final Object other$categorySn = other.getCategorySn();
        if (this$categorySn == null ? other$categorySn != null : !this$categorySn.equals(other$categorySn)) return false;
        final Object this$jobSort = this.getJobSort();
        final Object other$jobSort = other.getJobSort();
        if (this$jobSort == null ? other$jobSort != null : !this$jobSort.equals(other$jobSort)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$thumbImg = this.getThumbImg();
        final Object other$thumbImg = other.getThumbImg();
        if (this$thumbImg == null ? other$thumbImg != null : !this$thumbImg.equals(other$thumbImg)) return false;
        final Object this$snapshot = this.getSnapshot();
        final Object other$snapshot = other.getSnapshot();
        if (this$snapshot == null ? other$snapshot != null : !this$snapshot.equals(other$snapshot)) return false;
        final Object this$foreword = this.getForeword();
        final Object other$foreword = other.getForeword();
        if (this$foreword == null ? other$foreword != null : !this$foreword.equals(other$foreword)) return false;
        final Object this$publishTime = this.getPublishTime();
        final Object other$publishTime = other.getPublishTime();
        if (this$publishTime == null ? other$publishTime != null : !this$publishTime.equals(other$publishTime)) return false;
        final Object this$shareTitle = this.getShareTitle();
        final Object other$shareTitle = other.getShareTitle();
        if (this$shareTitle == null ? other$shareTitle != null : !this$shareTitle.equals(other$shareTitle)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$article = this.getArticle();
        final Object other$article = other.getArticle();
        if (this$article == null ? other$article != null : !this$article.equals(other$article)) return false;
        final Object this$wxacode = this.getWxacode();
        final Object other$wxacode = other.getWxacode();
        if (this$wxacode == null ? other$wxacode != null : !this$wxacode.equals(other$wxacode)) return false;
        final Object this$userName = this.getUserName();
        final Object other$userName = other.getUserName();
        if (this$userName == null ? other$userName != null : !this$userName.equals(other$userName)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$socialDuty = this.getSocialDuty();
        final Object other$socialDuty = other.getSocialDuty();
        if (this$socialDuty == null ? other$socialDuty != null : !this$socialDuty.equals(other$socialDuty)) return false;
        final Object this$memberIntroduction = this.getMemberIntroduction();
        final Object other$memberIntroduction = other.getMemberIntroduction();
        if (this$memberIntroduction == null ? other$memberIntroduction != null : !this$memberIntroduction.equals(other$memberIntroduction)) return false;
        final Object this$companyProduct = this.getCompanyProduct();
        final Object other$companyProduct = other.getCompanyProduct();
        if (this$companyProduct == null ? other$companyProduct != null : !this$companyProduct.equals(other$companyProduct)) return false;
        final Object this$companyBrief = this.getCompanyBrief();
        final Object other$companyBrief = other.getCompanyBrief();
        if (this$companyBrief == null ? other$companyBrief != null : !this$companyBrief.equals(other$companyBrief)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof TkMemberGuide;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $publishStatus = this.getPublishStatus();
        result = result * PRIME + ($publishStatus == null ? 43 : $publishStatus.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $contentStyle = this.getContentStyle();
        result = result * PRIME + ($contentStyle == null ? 43 : $contentStyle.hashCode());
        final Object $jobId = this.getJobId();
        result = result * PRIME + ($jobId == null ? 43 : $jobId.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $showType = this.getShowType();
        result = result * PRIME + ($showType == null ? 43 : $showType.hashCode());
        final Object $categorySn = this.getCategorySn();
        result = result * PRIME + ($categorySn == null ? 43 : $categorySn.hashCode());
        final Object $jobSort = this.getJobSort();
        result = result * PRIME + ($jobSort == null ? 43 : $jobSort.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $thumbImg = this.getThumbImg();
        result = result * PRIME + ($thumbImg == null ? 43 : $thumbImg.hashCode());
        final Object $snapshot = this.getSnapshot();
        result = result * PRIME + ($snapshot == null ? 43 : $snapshot.hashCode());
        final Object $foreword = this.getForeword();
        result = result * PRIME + ($foreword == null ? 43 : $foreword.hashCode());
        final Object $publishTime = this.getPublishTime();
        result = result * PRIME + ($publishTime == null ? 43 : $publishTime.hashCode());
        final Object $shareTitle = this.getShareTitle();
        result = result * PRIME + ($shareTitle == null ? 43 : $shareTitle.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $article = this.getArticle();
        result = result * PRIME + ($article == null ? 43 : $article.hashCode());
        final Object $wxacode = this.getWxacode();
        result = result * PRIME + ($wxacode == null ? 43 : $wxacode.hashCode());
        final Object $userName = this.getUserName();
        result = result * PRIME + ($userName == null ? 43 : $userName.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $socialDuty = this.getSocialDuty();
        result = result * PRIME + ($socialDuty == null ? 43 : $socialDuty.hashCode());
        final Object $memberIntroduction = this.getMemberIntroduction();
        result = result * PRIME + ($memberIntroduction == null ? 43 : $memberIntroduction.hashCode());
        final Object $companyProduct = this.getCompanyProduct();
        result = result * PRIME + ($companyProduct == null ? 43 : $companyProduct.hashCode());
        final Object $companyBrief = this.getCompanyBrief();
        result = result * PRIME + ($companyBrief == null ? 43 : $companyBrief.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "TkMemberGuide(id=" + this.getId() + ", shId=" + this.getShId() + ", memberId=" + this.getMemberId() + ", sortOrder=" + this.getSortOrder() + ", branchId=" + this.getBranchId() + ", thumbImg=" + this.getThumbImg() + ", snapshot=" + this.getSnapshot() + ", foreword=" + this.getForeword() + ", publishTime=" + this.getPublishTime() + ", publishStatus=" + this.getPublishStatus() + ", shareTitle=" + this.getShareTitle() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", article=" + this.getArticle() + ", contentStyle=" + this.getContentStyle() + ", wxacode=" + this.getWxacode() + ", jobId=" + this.getJobId() + ", userName=" + this.getUserName() + ", companyName=" + this.getCompanyName() + ", companyJob=" + this.getCompanyJob() + ", jobName=" + this.getJobName() + ", socialDuty=" + this.getSocialDuty() + ", memberType=" + this.getMemberType() + ", showType=" + this.getShowType() + ", categorySn=" + this.getCategorySn() + ", jobSort=" + this.getJobSort() + ", memberIntroduction=" + this.getMemberIntroduction() + ", companyProduct=" + this.getCompanyProduct() + ", companyBrief=" + this.getCompanyBrief() + ", userId=" + this.getUserId() + ")";
    }
}
