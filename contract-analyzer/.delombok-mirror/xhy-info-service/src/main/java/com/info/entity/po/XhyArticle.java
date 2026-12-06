package com.info.entity.po;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonView;
import com.shy.common.itfc.ListView;
import lombok.Getter;
import lombok.Setter;
import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 *
 * </p>
 *
 * @author
 * @since 2025-04-23
 */
@TableName("xhy_article")
public class XhyArticle implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * zp_article_content的id 两者相互对应
     */
    @TableId(value = "id", type = IdType.AUTO)
    @JsonView(ListView.class)
    private Integer id;
    /**
     * 商会id
     */
    @JsonView(ListView.class)
    private Integer shId;
    /**
     * 文章类别序号
     */
    @JsonView(ListView.class)
    private Integer categorySn;
    /**
     * 标题
     */
    @JsonView(ListView.class)
    private String title;
    /**
     * 标题配图
     */
    @JsonView(ListView.class)
    private String thumbImg;
    /**
     * 视图轮播配图，空则官网轮播回退标题配图
     */
    @JsonView(ListView.class)
    private String carouselImg;
    /**
     * 前言简介
     */
    @JsonView(ListView.class)
    private String foreword;
    /**
     * 发布时间，或上线时间
     */
    @JsonView(ListView.class)
    private Date publishTime;
    /**
     * 发布的状态
     */
    @JsonView(ListView.class)
    private Integer publishStatus;
    /**
     * 是否置顶，0-不置顶，1-置顶，可以超过1，数值越大置顶越高
     */
    @JsonView(ListView.class)
    private Integer isTop;
    //cos文章链接
    @JsonInclude(JsonInclude.Include.ALWAYS)
    private String contentUrl;
    /**
     * 是否公开
     */
    private Integer publicStatus;
    /**
     * 分会id
     */
    @JsonView(ListView.class)
    private Integer branchId;
    /**
     * 绑定的信息收集的id
     */
    private Integer questionnaireId;
    /**
     * 新闻小程序码
     */
    private String wxCode;
    /**
     * 是否预览
     */
    private Integer hasPreview;
    /**
     * 是否同步到公众号
     */
    private Integer hasSync;
    /**
     * 1-经过控制台编辑过，0-只在小程序处理过
     */
    private Integer consoleFlag;
    /**
     * 网络资源地址(文章支持加载网络资源地址)
     */
    private String remoteUrl;
    /**
     * 资源类型,0:外部文章,1:pdf,2:doc/docx,3:其它,4:直达音频
     */
    private Integer resourceType;
    /**
     * 文章来源
     */
    @JsonView(ListView.class)
    private String source;
    /**
     * 页数
     */
    @TableField("`page`")
    private Integer page;
    /**
     * 旧网站网页id(用于判断是否已搬运过)
     */
    private String oldHtmlId;
    /**
     * 是否展示阅读人员列表
     */
    private Boolean showViews;
    /**
     * 是否可见,1官网可见、2小程序可见、3都可见
     */
    private Integer visible;
    /**
     * 文章在小程序以h5页面展示
     */
    private Boolean minaShowH5;
    /**
     * 浏览显示量
     */
    @JsonView(ListView.class)
    private Integer viewDisplay;
    /**
     * 新闻审核状态 -1审核未通过 0待审核 1审核通过
     */
    private Integer auditStatus;
    /**
     * 审核拒绝缘由
     */
    private String rejectReason;
    /**
     * 当前最新的审核流程ID
     */
    private Long processId;
    /**
     * 提交人id
     */
    private Long commitUser;
    /**
     * 提交人memberId
     */
    private Long commitMember;
    /**
     * 是否已经同步es
     */
    private Boolean syncEs;
    //@TableLogic
    /**
     * 是否软删除1表示删除
     */
    private Boolean deleted;
    private Date createTime;
    private Date updateTime;

    public XhyArticle() {
    }

    /**
     * zp_article_content的id 两者相互对应
     */
    public Integer getId() {
        return this.id;
    }

    /**
     * 商会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 文章类别序号
     */
    public Integer getCategorySn() {
        return this.categorySn;
    }

    /**
     * 标题
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * 标题配图
     */
    public String getThumbImg() {
        return this.thumbImg;
    }

    /**
     * 视图轮播配图，空则官网轮播回退标题配图
     */
    public String getCarouselImg() {
        return this.carouselImg;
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

    /**
     * 是否置顶，0-不置顶，1-置顶，可以超过1，数值越大置顶越高
     */
    public Integer getIsTop() {
        return this.isTop;
    }

    public String getContentUrl() {
        return this.contentUrl;
    }

    /**
     * 是否公开
     */
    public Integer getPublicStatus() {
        return this.publicStatus;
    }

    /**
     * 分会id
     */
    public Integer getBranchId() {
        return this.branchId;
    }

    /**
     * 绑定的信息收集的id
     */
    public Integer getQuestionnaireId() {
        return this.questionnaireId;
    }

    /**
     * 新闻小程序码
     */
    public String getWxCode() {
        return this.wxCode;
    }

    /**
     * 是否预览
     */
    public Integer getHasPreview() {
        return this.hasPreview;
    }

    /**
     * 是否同步到公众号
     */
    public Integer getHasSync() {
        return this.hasSync;
    }

    /**
     * 1-经过控制台编辑过，0-只在小程序处理过
     */
    public Integer getConsoleFlag() {
        return this.consoleFlag;
    }

    /**
     * 网络资源地址(文章支持加载网络资源地址)
     */
    public String getRemoteUrl() {
        return this.remoteUrl;
    }

    /**
     * 资源类型,0:外部文章,1:pdf,2:doc/docx,3:其它,4:直达音频
     */
    public Integer getResourceType() {
        return this.resourceType;
    }

    /**
     * 文章来源
     */
    public String getSource() {
        return this.source;
    }

    /**
     * 页数
     */
    public Integer getPage() {
        return this.page;
    }

    /**
     * 旧网站网页id(用于判断是否已搬运过)
     */
    public String getOldHtmlId() {
        return this.oldHtmlId;
    }

    /**
     * 是否展示阅读人员列表
     */
    public Boolean getShowViews() {
        return this.showViews;
    }

    /**
     * 是否可见,1官网可见、2小程序可见、3都可见
     */
    public Integer getVisible() {
        return this.visible;
    }

    /**
     * 文章在小程序以h5页面展示
     */
    public Boolean getMinaShowH5() {
        return this.minaShowH5;
    }

    /**
     * 浏览显示量
     */
    public Integer getViewDisplay() {
        return this.viewDisplay;
    }

    /**
     * 新闻审核状态 -1审核未通过 0待审核 1审核通过
     */
    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    /**
     * 审核拒绝缘由
     */
    public String getRejectReason() {
        return this.rejectReason;
    }

    /**
     * 当前最新的审核流程ID
     */
    public Long getProcessId() {
        return this.processId;
    }

    /**
     * 提交人id
     */
    public Long getCommitUser() {
        return this.commitUser;
    }

    /**
     * 提交人memberId
     */
    public Long getCommitMember() {
        return this.commitMember;
    }

    /**
     * 是否已经同步es
     */
    public Boolean getSyncEs() {
        return this.syncEs;
    }

    /**
     * 是否软删除1表示删除
     */
    public Boolean getDeleted() {
        return this.deleted;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * zp_article_content的id 两者相互对应
     */
    @JsonView(ListView.class)
    public void setId(final Integer id) {
        this.id = id;
    }

    /**
     * 商会id
     */
    @JsonView(ListView.class)
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 文章类别序号
     */
    @JsonView(ListView.class)
    public void setCategorySn(final Integer categorySn) {
        this.categorySn = categorySn;
    }

    /**
     * 标题
     */
    @JsonView(ListView.class)
    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 标题配图
     */
    @JsonView(ListView.class)
    public void setThumbImg(final String thumbImg) {
        this.thumbImg = thumbImg;
    }

    /**
     * 视图轮播配图，空则官网轮播回退标题配图
     */
    @JsonView(ListView.class)
    public void setCarouselImg(final String carouselImg) {
        this.carouselImg = carouselImg;
    }

    /**
     * 前言简介
     */
    @JsonView(ListView.class)
    public void setForeword(final String foreword) {
        this.foreword = foreword;
    }

    /**
     * 发布时间，或上线时间
     */
    @JsonView(ListView.class)
    public void setPublishTime(final Date publishTime) {
        this.publishTime = publishTime;
    }

    /**
     * 发布的状态
     */
    @JsonView(ListView.class)
    public void setPublishStatus(final Integer publishStatus) {
        this.publishStatus = publishStatus;
    }

    /**
     * 是否置顶，0-不置顶，1-置顶，可以超过1，数值越大置顶越高
     */
    @JsonView(ListView.class)
    public void setIsTop(final Integer isTop) {
        this.isTop = isTop;
    }

    public void setContentUrl(final String contentUrl) {
        this.contentUrl = contentUrl;
    }

    /**
     * 是否公开
     */
    public void setPublicStatus(final Integer publicStatus) {
        this.publicStatus = publicStatus;
    }

    /**
     * 分会id
     */
    @JsonView(ListView.class)
    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    /**
     * 绑定的信息收集的id
     */
    public void setQuestionnaireId(final Integer questionnaireId) {
        this.questionnaireId = questionnaireId;
    }

    /**
     * 新闻小程序码
     */
    public void setWxCode(final String wxCode) {
        this.wxCode = wxCode;
    }

    /**
     * 是否预览
     */
    public void setHasPreview(final Integer hasPreview) {
        this.hasPreview = hasPreview;
    }

    /**
     * 是否同步到公众号
     */
    public void setHasSync(final Integer hasSync) {
        this.hasSync = hasSync;
    }

    /**
     * 1-经过控制台编辑过，0-只在小程序处理过
     */
    public void setConsoleFlag(final Integer consoleFlag) {
        this.consoleFlag = consoleFlag;
    }

    /**
     * 网络资源地址(文章支持加载网络资源地址)
     */
    public void setRemoteUrl(final String remoteUrl) {
        this.remoteUrl = remoteUrl;
    }

    /**
     * 资源类型,0:外部文章,1:pdf,2:doc/docx,3:其它,4:直达音频
     */
    public void setResourceType(final Integer resourceType) {
        this.resourceType = resourceType;
    }

    /**
     * 文章来源
     */
    @JsonView(ListView.class)
    public void setSource(final String source) {
        this.source = source;
    }

    /**
     * 页数
     */
    public void setPage(final Integer page) {
        this.page = page;
    }

    /**
     * 旧网站网页id(用于判断是否已搬运过)
     */
    public void setOldHtmlId(final String oldHtmlId) {
        this.oldHtmlId = oldHtmlId;
    }

    /**
     * 是否展示阅读人员列表
     */
    public void setShowViews(final Boolean showViews) {
        this.showViews = showViews;
    }

    /**
     * 是否可见,1官网可见、2小程序可见、3都可见
     */
    public void setVisible(final Integer visible) {
        this.visible = visible;
    }

    /**
     * 文章在小程序以h5页面展示
     */
    public void setMinaShowH5(final Boolean minaShowH5) {
        this.minaShowH5 = minaShowH5;
    }

    /**
     * 浏览显示量
     */
    @JsonView(ListView.class)
    public void setViewDisplay(final Integer viewDisplay) {
        this.viewDisplay = viewDisplay;
    }

    /**
     * 新闻审核状态 -1审核未通过 0待审核 1审核通过
     */
    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    /**
     * 审核拒绝缘由
     */
    public void setRejectReason(final String rejectReason) {
        this.rejectReason = rejectReason;
    }

    /**
     * 当前最新的审核流程ID
     */
    public void setProcessId(final Long processId) {
        this.processId = processId;
    }

    /**
     * 提交人id
     */
    public void setCommitUser(final Long commitUser) {
        this.commitUser = commitUser;
    }

    /**
     * 提交人memberId
     */
    public void setCommitMember(final Long commitMember) {
        this.commitMember = commitMember;
    }

    /**
     * 是否已经同步es
     */
    public void setSyncEs(final Boolean syncEs) {
        this.syncEs = syncEs;
    }

    /**
     * 是否软删除1表示删除
     */
    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyArticle)) return false;
        final XhyArticle other = (XhyArticle) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$categorySn = this.getCategorySn();
        final Object other$categorySn = other.getCategorySn();
        if (this$categorySn == null ? other$categorySn != null : !this$categorySn.equals(other$categorySn)) return false;
        final Object this$publishStatus = this.getPublishStatus();
        final Object other$publishStatus = other.getPublishStatus();
        if (this$publishStatus == null ? other$publishStatus != null : !this$publishStatus.equals(other$publishStatus)) return false;
        final Object this$isTop = this.getIsTop();
        final Object other$isTop = other.getIsTop();
        if (this$isTop == null ? other$isTop != null : !this$isTop.equals(other$isTop)) return false;
        final Object this$publicStatus = this.getPublicStatus();
        final Object other$publicStatus = other.getPublicStatus();
        if (this$publicStatus == null ? other$publicStatus != null : !this$publicStatus.equals(other$publicStatus)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$questionnaireId = this.getQuestionnaireId();
        final Object other$questionnaireId = other.getQuestionnaireId();
        if (this$questionnaireId == null ? other$questionnaireId != null : !this$questionnaireId.equals(other$questionnaireId)) return false;
        final Object this$hasPreview = this.getHasPreview();
        final Object other$hasPreview = other.getHasPreview();
        if (this$hasPreview == null ? other$hasPreview != null : !this$hasPreview.equals(other$hasPreview)) return false;
        final Object this$hasSync = this.getHasSync();
        final Object other$hasSync = other.getHasSync();
        if (this$hasSync == null ? other$hasSync != null : !this$hasSync.equals(other$hasSync)) return false;
        final Object this$consoleFlag = this.getConsoleFlag();
        final Object other$consoleFlag = other.getConsoleFlag();
        if (this$consoleFlag == null ? other$consoleFlag != null : !this$consoleFlag.equals(other$consoleFlag)) return false;
        final Object this$resourceType = this.getResourceType();
        final Object other$resourceType = other.getResourceType();
        if (this$resourceType == null ? other$resourceType != null : !this$resourceType.equals(other$resourceType)) return false;
        final Object this$page = this.getPage();
        final Object other$page = other.getPage();
        if (this$page == null ? other$page != null : !this$page.equals(other$page)) return false;
        final Object this$showViews = this.getShowViews();
        final Object other$showViews = other.getShowViews();
        if (this$showViews == null ? other$showViews != null : !this$showViews.equals(other$showViews)) return false;
        final Object this$visible = this.getVisible();
        final Object other$visible = other.getVisible();
        if (this$visible == null ? other$visible != null : !this$visible.equals(other$visible)) return false;
        final Object this$minaShowH5 = this.getMinaShowH5();
        final Object other$minaShowH5 = other.getMinaShowH5();
        if (this$minaShowH5 == null ? other$minaShowH5 != null : !this$minaShowH5.equals(other$minaShowH5)) return false;
        final Object this$viewDisplay = this.getViewDisplay();
        final Object other$viewDisplay = other.getViewDisplay();
        if (this$viewDisplay == null ? other$viewDisplay != null : !this$viewDisplay.equals(other$viewDisplay)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$processId = this.getProcessId();
        final Object other$processId = other.getProcessId();
        if (this$processId == null ? other$processId != null : !this$processId.equals(other$processId)) return false;
        final Object this$commitUser = this.getCommitUser();
        final Object other$commitUser = other.getCommitUser();
        if (this$commitUser == null ? other$commitUser != null : !this$commitUser.equals(other$commitUser)) return false;
        final Object this$commitMember = this.getCommitMember();
        final Object other$commitMember = other.getCommitMember();
        if (this$commitMember == null ? other$commitMember != null : !this$commitMember.equals(other$commitMember)) return false;
        final Object this$syncEs = this.getSyncEs();
        final Object other$syncEs = other.getSyncEs();
        if (this$syncEs == null ? other$syncEs != null : !this$syncEs.equals(other$syncEs)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$thumbImg = this.getThumbImg();
        final Object other$thumbImg = other.getThumbImg();
        if (this$thumbImg == null ? other$thumbImg != null : !this$thumbImg.equals(other$thumbImg)) return false;
        final Object this$carouselImg = this.getCarouselImg();
        final Object other$carouselImg = other.getCarouselImg();
        if (this$carouselImg == null ? other$carouselImg != null : !this$carouselImg.equals(other$carouselImg)) return false;
        final Object this$foreword = this.getForeword();
        final Object other$foreword = other.getForeword();
        if (this$foreword == null ? other$foreword != null : !this$foreword.equals(other$foreword)) return false;
        final Object this$publishTime = this.getPublishTime();
        final Object other$publishTime = other.getPublishTime();
        if (this$publishTime == null ? other$publishTime != null : !this$publishTime.equals(other$publishTime)) return false;
        final Object this$contentUrl = this.getContentUrl();
        final Object other$contentUrl = other.getContentUrl();
        if (this$contentUrl == null ? other$contentUrl != null : !this$contentUrl.equals(other$contentUrl)) return false;
        final Object this$wxCode = this.getWxCode();
        final Object other$wxCode = other.getWxCode();
        if (this$wxCode == null ? other$wxCode != null : !this$wxCode.equals(other$wxCode)) return false;
        final Object this$remoteUrl = this.getRemoteUrl();
        final Object other$remoteUrl = other.getRemoteUrl();
        if (this$remoteUrl == null ? other$remoteUrl != null : !this$remoteUrl.equals(other$remoteUrl)) return false;
        final Object this$source = this.getSource();
        final Object other$source = other.getSource();
        if (this$source == null ? other$source != null : !this$source.equals(other$source)) return false;
        final Object this$oldHtmlId = this.getOldHtmlId();
        final Object other$oldHtmlId = other.getOldHtmlId();
        if (this$oldHtmlId == null ? other$oldHtmlId != null : !this$oldHtmlId.equals(other$oldHtmlId)) return false;
        final Object this$rejectReason = this.getRejectReason();
        final Object other$rejectReason = other.getRejectReason();
        if (this$rejectReason == null ? other$rejectReason != null : !this$rejectReason.equals(other$rejectReason)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyArticle;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $categorySn = this.getCategorySn();
        result = result * PRIME + ($categorySn == null ? 43 : $categorySn.hashCode());
        final Object $publishStatus = this.getPublishStatus();
        result = result * PRIME + ($publishStatus == null ? 43 : $publishStatus.hashCode());
        final Object $isTop = this.getIsTop();
        result = result * PRIME + ($isTop == null ? 43 : $isTop.hashCode());
        final Object $publicStatus = this.getPublicStatus();
        result = result * PRIME + ($publicStatus == null ? 43 : $publicStatus.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $questionnaireId = this.getQuestionnaireId();
        result = result * PRIME + ($questionnaireId == null ? 43 : $questionnaireId.hashCode());
        final Object $hasPreview = this.getHasPreview();
        result = result * PRIME + ($hasPreview == null ? 43 : $hasPreview.hashCode());
        final Object $hasSync = this.getHasSync();
        result = result * PRIME + ($hasSync == null ? 43 : $hasSync.hashCode());
        final Object $consoleFlag = this.getConsoleFlag();
        result = result * PRIME + ($consoleFlag == null ? 43 : $consoleFlag.hashCode());
        final Object $resourceType = this.getResourceType();
        result = result * PRIME + ($resourceType == null ? 43 : $resourceType.hashCode());
        final Object $page = this.getPage();
        result = result * PRIME + ($page == null ? 43 : $page.hashCode());
        final Object $showViews = this.getShowViews();
        result = result * PRIME + ($showViews == null ? 43 : $showViews.hashCode());
        final Object $visible = this.getVisible();
        result = result * PRIME + ($visible == null ? 43 : $visible.hashCode());
        final Object $minaShowH5 = this.getMinaShowH5();
        result = result * PRIME + ($minaShowH5 == null ? 43 : $minaShowH5.hashCode());
        final Object $viewDisplay = this.getViewDisplay();
        result = result * PRIME + ($viewDisplay == null ? 43 : $viewDisplay.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $processId = this.getProcessId();
        result = result * PRIME + ($processId == null ? 43 : $processId.hashCode());
        final Object $commitUser = this.getCommitUser();
        result = result * PRIME + ($commitUser == null ? 43 : $commitUser.hashCode());
        final Object $commitMember = this.getCommitMember();
        result = result * PRIME + ($commitMember == null ? 43 : $commitMember.hashCode());
        final Object $syncEs = this.getSyncEs();
        result = result * PRIME + ($syncEs == null ? 43 : $syncEs.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $thumbImg = this.getThumbImg();
        result = result * PRIME + ($thumbImg == null ? 43 : $thumbImg.hashCode());
        final Object $carouselImg = this.getCarouselImg();
        result = result * PRIME + ($carouselImg == null ? 43 : $carouselImg.hashCode());
        final Object $foreword = this.getForeword();
        result = result * PRIME + ($foreword == null ? 43 : $foreword.hashCode());
        final Object $publishTime = this.getPublishTime();
        result = result * PRIME + ($publishTime == null ? 43 : $publishTime.hashCode());
        final Object $contentUrl = this.getContentUrl();
        result = result * PRIME + ($contentUrl == null ? 43 : $contentUrl.hashCode());
        final Object $wxCode = this.getWxCode();
        result = result * PRIME + ($wxCode == null ? 43 : $wxCode.hashCode());
        final Object $remoteUrl = this.getRemoteUrl();
        result = result * PRIME + ($remoteUrl == null ? 43 : $remoteUrl.hashCode());
        final Object $source = this.getSource();
        result = result * PRIME + ($source == null ? 43 : $source.hashCode());
        final Object $oldHtmlId = this.getOldHtmlId();
        result = result * PRIME + ($oldHtmlId == null ? 43 : $oldHtmlId.hashCode());
        final Object $rejectReason = this.getRejectReason();
        result = result * PRIME + ($rejectReason == null ? 43 : $rejectReason.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyArticle(id=" + this.getId() + ", shId=" + this.getShId() + ", categorySn=" + this.getCategorySn() + ", title=" + this.getTitle() + ", thumbImg=" + this.getThumbImg() + ", carouselImg=" + this.getCarouselImg() + ", foreword=" + this.getForeword() + ", publishTime=" + this.getPublishTime() + ", publishStatus=" + this.getPublishStatus() + ", isTop=" + this.getIsTop() + ", contentUrl=" + this.getContentUrl() + ", publicStatus=" + this.getPublicStatus() + ", branchId=" + this.getBranchId() + ", questionnaireId=" + this.getQuestionnaireId() + ", wxCode=" + this.getWxCode() + ", hasPreview=" + this.getHasPreview() + ", hasSync=" + this.getHasSync() + ", consoleFlag=" + this.getConsoleFlag() + ", remoteUrl=" + this.getRemoteUrl() + ", resourceType=" + this.getResourceType() + ", source=" + this.getSource() + ", page=" + this.getPage() + ", oldHtmlId=" + this.getOldHtmlId() + ", showViews=" + this.getShowViews() + ", visible=" + this.getVisible() + ", minaShowH5=" + this.getMinaShowH5() + ", viewDisplay=" + this.getViewDisplay() + ", auditStatus=" + this.getAuditStatus() + ", rejectReason=" + this.getRejectReason() + ", processId=" + this.getProcessId() + ", commitUser=" + this.getCommitUser() + ", commitMember=" + this.getCommitMember() + ", syncEs=" + this.getSyncEs() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
