package com.shy.db.vo;

import java.util.Date;

/**
 * @Description 活动审核记录vo
 */
public class ActivityAuditVo {
    /**
     * 审核记录id
     */
    private Long auditId;
    /**
     * 所属名称
     */
    private String branchName;
    /**
     * 活动类型 1-现场活动  2-考级活动 3-抽签活动 4-赛事活动
     */
    private Integer activityType;
    /**
     * 活动配图
     */
    private String thumbImg;
    /**
     * 活动地址
     */
    private String activityAddress;
    /**
     * 活动开始时间
     */
    private Date activityStartTime;
    /**
     * 主办单位介绍
     */
    private String organizersIntroduction;
    /**
     * 活动介绍
     */
    private String article;
    /**
     * 发布栏目名称
     */
    private String categoryName;
    /**
     * 主体标题
     */
    private String title;
    /**
     * 提交人 username
     */
    private String submitUserName;
    /**
     * 最后一次提交时间
     */
    private Date submitTime;
    /**
     * 审核人 username
     */
    private String auditUserName;
    /**
     * 审核时间
     */
    private Date auditTime;
    /**
     * 审核状态 -1:已拒绝 0:待审核 1:已通过
     */
    private Integer auditStatus;
    private Integer activityId;
    private Integer categorySn;
    private Integer branchId;
    private Integer operateType;
    private Long commitUser;
    private Long auditUser;
    private Date updateTime;
    private Date createTime;

    public ActivityAuditVo() {
    }

    /**
     * 审核记录id
     */
    public Long getAuditId() {
        return this.auditId;
    }

    /**
     * 所属名称
     */
    public String getBranchName() {
        return this.branchName;
    }

    /**
     * 活动类型 1-现场活动  2-考级活动 3-抽签活动 4-赛事活动
     */
    public Integer getActivityType() {
        return this.activityType;
    }

    /**
     * 活动配图
     */
    public String getThumbImg() {
        return this.thumbImg;
    }

    /**
     * 活动地址
     */
    public String getActivityAddress() {
        return this.activityAddress;
    }

    /**
     * 活动开始时间
     */
    public Date getActivityStartTime() {
        return this.activityStartTime;
    }

    /**
     * 主办单位介绍
     */
    public String getOrganizersIntroduction() {
        return this.organizersIntroduction;
    }

    /**
     * 活动介绍
     */
    public String getArticle() {
        return this.article;
    }

    /**
     * 发布栏目名称
     */
    public String getCategoryName() {
        return this.categoryName;
    }

    /**
     * 主体标题
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * 提交人 username
     */
    public String getSubmitUserName() {
        return this.submitUserName;
    }

    /**
     * 最后一次提交时间
     */
    public Date getSubmitTime() {
        return this.submitTime;
    }

    /**
     * 审核人 username
     */
    public String getAuditUserName() {
        return this.auditUserName;
    }

    /**
     * 审核时间
     */
    public Date getAuditTime() {
        return this.auditTime;
    }

    /**
     * 审核状态 -1:已拒绝 0:待审核 1:已通过
     */
    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    public Integer getActivityId() {
        return this.activityId;
    }

    public Integer getCategorySn() {
        return this.categorySn;
    }

    public Integer getBranchId() {
        return this.branchId;
    }

    public Integer getOperateType() {
        return this.operateType;
    }

    public Long getCommitUser() {
        return this.commitUser;
    }

    public Long getAuditUser() {
        return this.auditUser;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    /**
     * 审核记录id
     */
    public void setAuditId(final Long auditId) {
        this.auditId = auditId;
    }

    /**
     * 所属名称
     */
    public void setBranchName(final String branchName) {
        this.branchName = branchName;
    }

    /**
     * 活动类型 1-现场活动  2-考级活动 3-抽签活动 4-赛事活动
     */
    public void setActivityType(final Integer activityType) {
        this.activityType = activityType;
    }

    /**
     * 活动配图
     */
    public void setThumbImg(final String thumbImg) {
        this.thumbImg = thumbImg;
    }

    /**
     * 活动地址
     */
    public void setActivityAddress(final String activityAddress) {
        this.activityAddress = activityAddress;
    }

    /**
     * 活动开始时间
     */
    public void setActivityStartTime(final Date activityStartTime) {
        this.activityStartTime = activityStartTime;
    }

    /**
     * 主办单位介绍
     */
    public void setOrganizersIntroduction(final String organizersIntroduction) {
        this.organizersIntroduction = organizersIntroduction;
    }

    /**
     * 活动介绍
     */
    public void setArticle(final String article) {
        this.article = article;
    }

    /**
     * 发布栏目名称
     */
    public void setCategoryName(final String categoryName) {
        this.categoryName = categoryName;
    }

    /**
     * 主体标题
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 提交人 username
     */
    public void setSubmitUserName(final String submitUserName) {
        this.submitUserName = submitUserName;
    }

    /**
     * 最后一次提交时间
     */
    public void setSubmitTime(final Date submitTime) {
        this.submitTime = submitTime;
    }

    /**
     * 审核人 username
     */
    public void setAuditUserName(final String auditUserName) {
        this.auditUserName = auditUserName;
    }

    /**
     * 审核时间
     */
    public void setAuditTime(final Date auditTime) {
        this.auditTime = auditTime;
    }

    /**
     * 审核状态 -1:已拒绝 0:待审核 1:已通过
     */
    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    public void setActivityId(final Integer activityId) {
        this.activityId = activityId;
    }

    public void setCategorySn(final Integer categorySn) {
        this.categorySn = categorySn;
    }

    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    public void setOperateType(final Integer operateType) {
        this.operateType = operateType;
    }

    public void setCommitUser(final Long commitUser) {
        this.commitUser = commitUser;
    }

    public void setAuditUser(final Long auditUser) {
        this.auditUser = auditUser;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivityAuditVo)) return false;
        final ActivityAuditVo other = (ActivityAuditVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$auditId = this.getAuditId();
        final Object other$auditId = other.getAuditId();
        if (this$auditId == null ? other$auditId != null : !this$auditId.equals(other$auditId)) return false;
        final Object this$activityType = this.getActivityType();
        final Object other$activityType = other.getActivityType();
        if (this$activityType == null ? other$activityType != null : !this$activityType.equals(other$activityType)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$activityId = this.getActivityId();
        final Object other$activityId = other.getActivityId();
        if (this$activityId == null ? other$activityId != null : !this$activityId.equals(other$activityId)) return false;
        final Object this$categorySn = this.getCategorySn();
        final Object other$categorySn = other.getCategorySn();
        if (this$categorySn == null ? other$categorySn != null : !this$categorySn.equals(other$categorySn)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$operateType = this.getOperateType();
        final Object other$operateType = other.getOperateType();
        if (this$operateType == null ? other$operateType != null : !this$operateType.equals(other$operateType)) return false;
        final Object this$commitUser = this.getCommitUser();
        final Object other$commitUser = other.getCommitUser();
        if (this$commitUser == null ? other$commitUser != null : !this$commitUser.equals(other$commitUser)) return false;
        final Object this$auditUser = this.getAuditUser();
        final Object other$auditUser = other.getAuditUser();
        if (this$auditUser == null ? other$auditUser != null : !this$auditUser.equals(other$auditUser)) return false;
        final Object this$branchName = this.getBranchName();
        final Object other$branchName = other.getBranchName();
        if (this$branchName == null ? other$branchName != null : !this$branchName.equals(other$branchName)) return false;
        final Object this$thumbImg = this.getThumbImg();
        final Object other$thumbImg = other.getThumbImg();
        if (this$thumbImg == null ? other$thumbImg != null : !this$thumbImg.equals(other$thumbImg)) return false;
        final Object this$activityAddress = this.getActivityAddress();
        final Object other$activityAddress = other.getActivityAddress();
        if (this$activityAddress == null ? other$activityAddress != null : !this$activityAddress.equals(other$activityAddress)) return false;
        final Object this$activityStartTime = this.getActivityStartTime();
        final Object other$activityStartTime = other.getActivityStartTime();
        if (this$activityStartTime == null ? other$activityStartTime != null : !this$activityStartTime.equals(other$activityStartTime)) return false;
        final Object this$organizersIntroduction = this.getOrganizersIntroduction();
        final Object other$organizersIntroduction = other.getOrganizersIntroduction();
        if (this$organizersIntroduction == null ? other$organizersIntroduction != null : !this$organizersIntroduction.equals(other$organizersIntroduction)) return false;
        final Object this$article = this.getArticle();
        final Object other$article = other.getArticle();
        if (this$article == null ? other$article != null : !this$article.equals(other$article)) return false;
        final Object this$categoryName = this.getCategoryName();
        final Object other$categoryName = other.getCategoryName();
        if (this$categoryName == null ? other$categoryName != null : !this$categoryName.equals(other$categoryName)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$submitUserName = this.getSubmitUserName();
        final Object other$submitUserName = other.getSubmitUserName();
        if (this$submitUserName == null ? other$submitUserName != null : !this$submitUserName.equals(other$submitUserName)) return false;
        final Object this$submitTime = this.getSubmitTime();
        final Object other$submitTime = other.getSubmitTime();
        if (this$submitTime == null ? other$submitTime != null : !this$submitTime.equals(other$submitTime)) return false;
        final Object this$auditUserName = this.getAuditUserName();
        final Object other$auditUserName = other.getAuditUserName();
        if (this$auditUserName == null ? other$auditUserName != null : !this$auditUserName.equals(other$auditUserName)) return false;
        final Object this$auditTime = this.getAuditTime();
        final Object other$auditTime = other.getAuditTime();
        if (this$auditTime == null ? other$auditTime != null : !this$auditTime.equals(other$auditTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivityAuditVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $auditId = this.getAuditId();
        result = result * PRIME + ($auditId == null ? 43 : $auditId.hashCode());
        final Object $activityType = this.getActivityType();
        result = result * PRIME + ($activityType == null ? 43 : $activityType.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $activityId = this.getActivityId();
        result = result * PRIME + ($activityId == null ? 43 : $activityId.hashCode());
        final Object $categorySn = this.getCategorySn();
        result = result * PRIME + ($categorySn == null ? 43 : $categorySn.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $operateType = this.getOperateType();
        result = result * PRIME + ($operateType == null ? 43 : $operateType.hashCode());
        final Object $commitUser = this.getCommitUser();
        result = result * PRIME + ($commitUser == null ? 43 : $commitUser.hashCode());
        final Object $auditUser = this.getAuditUser();
        result = result * PRIME + ($auditUser == null ? 43 : $auditUser.hashCode());
        final Object $branchName = this.getBranchName();
        result = result * PRIME + ($branchName == null ? 43 : $branchName.hashCode());
        final Object $thumbImg = this.getThumbImg();
        result = result * PRIME + ($thumbImg == null ? 43 : $thumbImg.hashCode());
        final Object $activityAddress = this.getActivityAddress();
        result = result * PRIME + ($activityAddress == null ? 43 : $activityAddress.hashCode());
        final Object $activityStartTime = this.getActivityStartTime();
        result = result * PRIME + ($activityStartTime == null ? 43 : $activityStartTime.hashCode());
        final Object $organizersIntroduction = this.getOrganizersIntroduction();
        result = result * PRIME + ($organizersIntroduction == null ? 43 : $organizersIntroduction.hashCode());
        final Object $article = this.getArticle();
        result = result * PRIME + ($article == null ? 43 : $article.hashCode());
        final Object $categoryName = this.getCategoryName();
        result = result * PRIME + ($categoryName == null ? 43 : $categoryName.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $submitUserName = this.getSubmitUserName();
        result = result * PRIME + ($submitUserName == null ? 43 : $submitUserName.hashCode());
        final Object $submitTime = this.getSubmitTime();
        result = result * PRIME + ($submitTime == null ? 43 : $submitTime.hashCode());
        final Object $auditUserName = this.getAuditUserName();
        result = result * PRIME + ($auditUserName == null ? 43 : $auditUserName.hashCode());
        final Object $auditTime = this.getAuditTime();
        result = result * PRIME + ($auditTime == null ? 43 : $auditTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActivityAuditVo(auditId=" + this.getAuditId() + ", branchName=" + this.getBranchName() + ", activityType=" + this.getActivityType() + ", thumbImg=" + this.getThumbImg() + ", activityAddress=" + this.getActivityAddress() + ", activityStartTime=" + this.getActivityStartTime() + ", organizersIntroduction=" + this.getOrganizersIntroduction() + ", article=" + this.getArticle() + ", categoryName=" + this.getCategoryName() + ", title=" + this.getTitle() + ", submitUserName=" + this.getSubmitUserName() + ", submitTime=" + this.getSubmitTime() + ", auditUserName=" + this.getAuditUserName() + ", auditTime=" + this.getAuditTime() + ", auditStatus=" + this.getAuditStatus() + ", activityId=" + this.getActivityId() + ", categorySn=" + this.getCategorySn() + ", branchId=" + this.getBranchId() + ", operateType=" + this.getOperateType() + ", commitUser=" + this.getCommitUser() + ", auditUser=" + this.getAuditUser() + ", updateTime=" + this.getUpdateTime() + ", createTime=" + this.getCreateTime() + ")";
    }
}
