package com.shy.db.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.shy.common.enums.ArticleTypeEnum;
import com.shy.common.util.ArticleContentUtil;
import com.shy.common.vo.HomeModuleItem;
import org.apache.commons.lang3.StringUtils;
import java.util.Date;

/**
 * @author lxl
 * @date 2022/2/25
 * @desc
 */
public class ExpertGuideInfo {
    private Integer id;
    private Integer shId;
    private Long expertId;
    private Long userId;
    private String username;
    private String companyName;
    private String companyJob;
    private String education;
    private String positionalTitles;
    private Integer level;
    private Boolean publishStatus;
    private String thumbImg;
    private Long contentId;
    private String content;
    private Integer sortOrder;
    private Integer contentStyle;
    private String tagName;
    private Date createTime;
    private Date updateTime;
    private Boolean deleted;
    private Integer categorySn;
    private String workExperience;
    private String performanceResults;
    private String awardRecord;
    private String treatise;
    @JsonInclude(JsonInclude.Include.ALWAYS)
    private String contentUrl;
    private String specialWork;
    private String expertNo;
    private String briefIntroduction;

    public String fullContent() {
        if (StringUtils.isNotBlank(contentUrl)) {
            return contentUrl;
        }
        return ArticleContentUtil.getContentById(getShId(), getContentId(), ArticleTypeEnum.EXPERT_GUIDE, getUpdateTime());
    }

    public HomeModuleItem toHomeModuleItem() {
        HomeModuleItem item = new HomeModuleItem();
        item.setId(getId().longValue());
        item.setCategorySn(getCategorySn());
        item.setParentSn(27);
        item.setForeword(getTagName());
        item.setTitle(getUsername());
        item.setSubTitle(getCompanyName());
        item.setPublishTime(getCreateTime());
        item.setThumbImg(getThumbImg());
        return item;
    }

    public ExpertGuideInfo() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getExpertId() {
        return this.expertId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public String getUsername() {
        return this.username;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getCompanyJob() {
        return this.companyJob;
    }

    public String getEducation() {
        return this.education;
    }

    public String getPositionalTitles() {
        return this.positionalTitles;
    }

    public Integer getLevel() {
        return this.level;
    }

    public Boolean getPublishStatus() {
        return this.publishStatus;
    }

    public String getThumbImg() {
        return this.thumbImg;
    }

    public Long getContentId() {
        return this.contentId;
    }

    public String getContent() {
        return this.content;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public Integer getContentStyle() {
        return this.contentStyle;
    }

    public String getTagName() {
        return this.tagName;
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

    public Integer getCategorySn() {
        return this.categorySn;
    }

    public String getWorkExperience() {
        return this.workExperience;
    }

    public String getPerformanceResults() {
        return this.performanceResults;
    }

    public String getAwardRecord() {
        return this.awardRecord;
    }

    public String getTreatise() {
        return this.treatise;
    }

    public String getContentUrl() {
        return this.contentUrl;
    }

    public String getSpecialWork() {
        return this.specialWork;
    }

    public String getExpertNo() {
        return this.expertNo;
    }

    public String getBriefIntroduction() {
        return this.briefIntroduction;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setExpertId(final Long expertId) {
        this.expertId = expertId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setEducation(final String education) {
        this.education = education;
    }

    public void setPositionalTitles(final String positionalTitles) {
        this.positionalTitles = positionalTitles;
    }

    public void setLevel(final Integer level) {
        this.level = level;
    }

    public void setPublishStatus(final Boolean publishStatus) {
        this.publishStatus = publishStatus;
    }

    public void setThumbImg(final String thumbImg) {
        this.thumbImg = thumbImg;
    }

    public void setContentId(final Long contentId) {
        this.contentId = contentId;
    }

    public void setContent(final String content) {
        this.content = content;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setContentStyle(final Integer contentStyle) {
        this.contentStyle = contentStyle;
    }

    public void setTagName(final String tagName) {
        this.tagName = tagName;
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

    public void setCategorySn(final Integer categorySn) {
        this.categorySn = categorySn;
    }

    public void setWorkExperience(final String workExperience) {
        this.workExperience = workExperience;
    }

    public void setPerformanceResults(final String performanceResults) {
        this.performanceResults = performanceResults;
    }

    public void setAwardRecord(final String awardRecord) {
        this.awardRecord = awardRecord;
    }

    public void setTreatise(final String treatise) {
        this.treatise = treatise;
    }

    public void setContentUrl(final String contentUrl) {
        this.contentUrl = contentUrl;
    }

    public void setSpecialWork(final String specialWork) {
        this.specialWork = specialWork;
    }

    public void setExpertNo(final String expertNo) {
        this.expertNo = expertNo;
    }

    public void setBriefIntroduction(final String briefIntroduction) {
        this.briefIntroduction = briefIntroduction;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ExpertGuideInfo)) return false;
        final ExpertGuideInfo other = (ExpertGuideInfo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$expertId = this.getExpertId();
        final Object other$expertId = other.getExpertId();
        if (this$expertId == null ? other$expertId != null : !this$expertId.equals(other$expertId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$level = this.getLevel();
        final Object other$level = other.getLevel();
        if (this$level == null ? other$level != null : !this$level.equals(other$level)) return false;
        final Object this$publishStatus = this.getPublishStatus();
        final Object other$publishStatus = other.getPublishStatus();
        if (this$publishStatus == null ? other$publishStatus != null : !this$publishStatus.equals(other$publishStatus)) return false;
        final Object this$contentId = this.getContentId();
        final Object other$contentId = other.getContentId();
        if (this$contentId == null ? other$contentId != null : !this$contentId.equals(other$contentId)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$contentStyle = this.getContentStyle();
        final Object other$contentStyle = other.getContentStyle();
        if (this$contentStyle == null ? other$contentStyle != null : !this$contentStyle.equals(other$contentStyle)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$categorySn = this.getCategorySn();
        final Object other$categorySn = other.getCategorySn();
        if (this$categorySn == null ? other$categorySn != null : !this$categorySn.equals(other$categorySn)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$education = this.getEducation();
        final Object other$education = other.getEducation();
        if (this$education == null ? other$education != null : !this$education.equals(other$education)) return false;
        final Object this$positionalTitles = this.getPositionalTitles();
        final Object other$positionalTitles = other.getPositionalTitles();
        if (this$positionalTitles == null ? other$positionalTitles != null : !this$positionalTitles.equals(other$positionalTitles)) return false;
        final Object this$thumbImg = this.getThumbImg();
        final Object other$thumbImg = other.getThumbImg();
        if (this$thumbImg == null ? other$thumbImg != null : !this$thumbImg.equals(other$thumbImg)) return false;
        final Object this$content = this.getContent();
        final Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        final Object this$tagName = this.getTagName();
        final Object other$tagName = other.getTagName();
        if (this$tagName == null ? other$tagName != null : !this$tagName.equals(other$tagName)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$workExperience = this.getWorkExperience();
        final Object other$workExperience = other.getWorkExperience();
        if (this$workExperience == null ? other$workExperience != null : !this$workExperience.equals(other$workExperience)) return false;
        final Object this$performanceResults = this.getPerformanceResults();
        final Object other$performanceResults = other.getPerformanceResults();
        if (this$performanceResults == null ? other$performanceResults != null : !this$performanceResults.equals(other$performanceResults)) return false;
        final Object this$awardRecord = this.getAwardRecord();
        final Object other$awardRecord = other.getAwardRecord();
        if (this$awardRecord == null ? other$awardRecord != null : !this$awardRecord.equals(other$awardRecord)) return false;
        final Object this$treatise = this.getTreatise();
        final Object other$treatise = other.getTreatise();
        if (this$treatise == null ? other$treatise != null : !this$treatise.equals(other$treatise)) return false;
        final Object this$contentUrl = this.getContentUrl();
        final Object other$contentUrl = other.getContentUrl();
        if (this$contentUrl == null ? other$contentUrl != null : !this$contentUrl.equals(other$contentUrl)) return false;
        final Object this$specialWork = this.getSpecialWork();
        final Object other$specialWork = other.getSpecialWork();
        if (this$specialWork == null ? other$specialWork != null : !this$specialWork.equals(other$specialWork)) return false;
        final Object this$expertNo = this.getExpertNo();
        final Object other$expertNo = other.getExpertNo();
        if (this$expertNo == null ? other$expertNo != null : !this$expertNo.equals(other$expertNo)) return false;
        final Object this$briefIntroduction = this.getBriefIntroduction();
        final Object other$briefIntroduction = other.getBriefIntroduction();
        if (this$briefIntroduction == null ? other$briefIntroduction != null : !this$briefIntroduction.equals(other$briefIntroduction)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ExpertGuideInfo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $expertId = this.getExpertId();
        result = result * PRIME + ($expertId == null ? 43 : $expertId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $level = this.getLevel();
        result = result * PRIME + ($level == null ? 43 : $level.hashCode());
        final Object $publishStatus = this.getPublishStatus();
        result = result * PRIME + ($publishStatus == null ? 43 : $publishStatus.hashCode());
        final Object $contentId = this.getContentId();
        result = result * PRIME + ($contentId == null ? 43 : $contentId.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $contentStyle = this.getContentStyle();
        result = result * PRIME + ($contentStyle == null ? 43 : $contentStyle.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $categorySn = this.getCategorySn();
        result = result * PRIME + ($categorySn == null ? 43 : $categorySn.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $education = this.getEducation();
        result = result * PRIME + ($education == null ? 43 : $education.hashCode());
        final Object $positionalTitles = this.getPositionalTitles();
        result = result * PRIME + ($positionalTitles == null ? 43 : $positionalTitles.hashCode());
        final Object $thumbImg = this.getThumbImg();
        result = result * PRIME + ($thumbImg == null ? 43 : $thumbImg.hashCode());
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        final Object $tagName = this.getTagName();
        result = result * PRIME + ($tagName == null ? 43 : $tagName.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $workExperience = this.getWorkExperience();
        result = result * PRIME + ($workExperience == null ? 43 : $workExperience.hashCode());
        final Object $performanceResults = this.getPerformanceResults();
        result = result * PRIME + ($performanceResults == null ? 43 : $performanceResults.hashCode());
        final Object $awardRecord = this.getAwardRecord();
        result = result * PRIME + ($awardRecord == null ? 43 : $awardRecord.hashCode());
        final Object $treatise = this.getTreatise();
        result = result * PRIME + ($treatise == null ? 43 : $treatise.hashCode());
        final Object $contentUrl = this.getContentUrl();
        result = result * PRIME + ($contentUrl == null ? 43 : $contentUrl.hashCode());
        final Object $specialWork = this.getSpecialWork();
        result = result * PRIME + ($specialWork == null ? 43 : $specialWork.hashCode());
        final Object $expertNo = this.getExpertNo();
        result = result * PRIME + ($expertNo == null ? 43 : $expertNo.hashCode());
        final Object $briefIntroduction = this.getBriefIntroduction();
        result = result * PRIME + ($briefIntroduction == null ? 43 : $briefIntroduction.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ExpertGuideInfo(id=" + this.getId() + ", shId=" + this.getShId() + ", expertId=" + this.getExpertId() + ", userId=" + this.getUserId() + ", username=" + this.getUsername() + ", companyName=" + this.getCompanyName() + ", companyJob=" + this.getCompanyJob() + ", education=" + this.getEducation() + ", positionalTitles=" + this.getPositionalTitles() + ", level=" + this.getLevel() + ", publishStatus=" + this.getPublishStatus() + ", thumbImg=" + this.getThumbImg() + ", contentId=" + this.getContentId() + ", content=" + this.getContent() + ", sortOrder=" + this.getSortOrder() + ", contentStyle=" + this.getContentStyle() + ", tagName=" + this.getTagName() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", categorySn=" + this.getCategorySn() + ", workExperience=" + this.getWorkExperience() + ", performanceResults=" + this.getPerformanceResults() + ", awardRecord=" + this.getAwardRecord() + ", treatise=" + this.getTreatise() + ", contentUrl=" + this.getContentUrl() + ", specialWork=" + this.getSpecialWork() + ", expertNo=" + this.getExpertNo() + ", briefIntroduction=" + this.getBriefIntroduction() + ")";
    }
}
