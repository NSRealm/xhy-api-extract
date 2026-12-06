package com.info.entity.bo;

import com.fasterxml.jackson.annotation.JsonView;
import com.info.entity.po.XhyArticle;
import com.info.enums.ArticleResourceTypeEnum;
import com.info.enums.CategoryEnum;
import com.shy.common.enums.ArticleTypeEnum;
import com.shy.common.itfc.ListView;
import com.shy.common.process.ProcessUserBo;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.util.ArticleContentUtil;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.FileUtils;
import org.springframework.stereotype.Component;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @author 
 * @since 2025-04-23
 */
@Component
public class XhyArticleBo extends XhyArticle {
    @JsonView(ListView.class)
    private Integer viewCount;
    @JsonView(ListView.class)
    private String branchName;
    private Integer isNew;
    private Integer sortOrder;
    private Integer categoryId;
    @JsonView(ListView.class)
    private String categoryName;
    private String chamberName;
    /**
     * 小程序音频详情页 path 前缀
     */
    public static final String AUDIO_DETAIL_PATH = "/package-album/pages/audioDetail/audioDetail";
    //是否打开外链
    @JsonView(ListView.class)
    private boolean openOuterLink;
    /**
     * 是否直达音频（列表点击跳过正文进入音频页，仅小程序可见）
     */
    @JsonView(ListView.class)
    private boolean openAudioLink;
    @JsonView(ListView.class)
    private Integer categorySn;
    private List<Integer> categoryIds;
    //文章发布记录分类标签
    private Integer tagId;
    //提交人登录的memberId
    private Long memberId;
    //文章来源
    @JsonView(ListView.class)
    private String tag;
    private String collectInfoThumbImg;
    private String article;
    private ProcessUserBo processUserBo;

    public static Integer getResourceType(String remoteUrl) {
        Integer resourceType = ArticleResourceTypeEnum.OUTER_ARTICLE.getResourceType();
        if (CommonUtil.isNotBlank(remoteUrl)) {
            // 小程序直达音频页
            if (remoteUrl.contains(AUDIO_DETAIL_PATH)) {
                return ArticleResourceTypeEnum.AUDIO.getResourceType();
            }
            String ext = FileUtils.getExt(remoteUrl);
            switch (ext) {
            case "pdf": 
                {
                    resourceType = ArticleResourceTypeEnum.PDF.getResourceType();
                }
                break;
            case "doc": 
            case "docx": 
                {
                    resourceType = ArticleResourceTypeEnum.DOCUMENT.getResourceType();
                }
                break;
            case "zip": 
            case "rar": 
                {
                    resourceType = ArticleResourceTypeEnum.OTHER_FILE.getResourceType();
                }
                break;
            }
            //微信公众号的文章
            if (remoteUrl.contains("mp.weixin.qq.com")) {
                resourceType = ArticleResourceTypeEnum.OUTER_ARTICLE.getResourceType();
            }
        }
        return resourceType;
    }

    public String getCategory() {
        return this.categoryName;
    }

    public void initArticle() {
        Date date = new Date();
        if (null != this.getPublishStatus() && this.getPublishStatus() == 1 && null == this.getPublishTime()) {
            this.setPublishTime(date);
        }
        if (this.isOpenAudioLink() || Objects.equals(this.getResourceType(), ArticleResourceTypeEnum.AUDIO.getResourceType())) {
            this.setResourceType(ArticleResourceTypeEnum.AUDIO.getResourceType());
            this.setVisible(2);
        } else if (this.isOpenOuterLink()) {
            Integer resourceType = getResourceType(this.getRemoteUrl());
            this.setResourceType(resourceType);
            if (Objects.equals(resourceType, ArticleResourceTypeEnum.AUDIO.getResourceType())) {
                this.setVisible(2);
            }
        } else {
            this.setResourceType(null);
            this.setRemoteUrl(null);
        }
        this.setCommitMember(memberId);
        this.setUpdateTime(new Date());
        this.setSyncEs(false);
    }

    public String articleContent() {
        return ArticleContentUtil.getFullContent(getContentUrl(), getShId(), getId(), ArticleTypeEnum.ARTICLE, getUpdateTime());
    }

    /**
     * 生成协会概况的栏目
     */
    public XhyCategoryBo chamberGuideToCategory() {
        XhyCategoryBo category = new XhyCategoryBo();
        category.setShId(this.getShId());
        category.setCategoryName(this.getCategoryName());
        category.setParentSn(CategoryEnum.CHAMBER_GUIDE.getCategorySn());
        category.setIsExtend(1);
        category.setType(1);
        category.setBranchId(this.getBranchId());
        category.setOnline(this.getPublishStatus());
        category.setDeleted(false);
        category.setIsList(0);
        return category;
    }

    public XhyArticleBo toCopy(Integer shId, Integer publishStatus) {
        XhyArticleBo copy = new XhyArticleBo();
        copy.setShId(shId);
        copy.setPublishStatus(publishStatus);
        copy.setPublishTime(new Date());
        copy.setThumbImg(this.getThumbImg());
        copy.setTitle(this.getTitle());
        copy.setForeword(this.getForeword());
        copy.setVisible(this.getVisible());
        return copy;
    }

    public boolean processEnd() {
        return Objects.equals(getProcessUserBo().getNodeType(), ProcessNodeTypeEnum.END.getCode());
    }

    public XhyArticleBo() {
    }

    public Integer getViewCount() {
        return this.viewCount;
    }

    public String getBranchName() {
        return this.branchName;
    }

    public Integer getIsNew() {
        return this.isNew;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public Integer getCategoryId() {
        return this.categoryId;
    }

    public String getCategoryName() {
        return this.categoryName;
    }

    public String getChamberName() {
        return this.chamberName;
    }

    public boolean isOpenOuterLink() {
        return this.openOuterLink;
    }

    /**
     * 是否直达音频（列表点击跳过正文进入音频页，仅小程序可见）
     */
    public boolean isOpenAudioLink() {
        return this.openAudioLink;
    }

    public Integer getCategorySn() {
        return this.categorySn;
    }

    public List<Integer> getCategoryIds() {
        return this.categoryIds;
    }

    public Integer getTagId() {
        return this.tagId;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public String getTag() {
        return this.tag;
    }

    public String getCollectInfoThumbImg() {
        return this.collectInfoThumbImg;
    }

    public String getArticle() {
        return this.article;
    }

    public ProcessUserBo getProcessUserBo() {
        return this.processUserBo;
    }

    @JsonView(ListView.class)
    public void setViewCount(final Integer viewCount) {
        this.viewCount = viewCount;
    }

    @JsonView(ListView.class)
    public void setBranchName(final String branchName) {
        this.branchName = branchName;
    }

    public void setIsNew(final Integer isNew) {
        this.isNew = isNew;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setCategoryId(final Integer categoryId) {
        this.categoryId = categoryId;
    }

    @JsonView(ListView.class)
    public void setCategoryName(final String categoryName) {
        this.categoryName = categoryName;
    }

    public void setChamberName(final String chamberName) {
        this.chamberName = chamberName;
    }

    @JsonView(ListView.class)
    public void setOpenOuterLink(final boolean openOuterLink) {
        this.openOuterLink = openOuterLink;
    }

    /**
     * 是否直达音频（列表点击跳过正文进入音频页，仅小程序可见）
     */
    @JsonView(ListView.class)
    public void setOpenAudioLink(final boolean openAudioLink) {
        this.openAudioLink = openAudioLink;
    }

    @JsonView(ListView.class)
    public void setCategorySn(final Integer categorySn) {
        this.categorySn = categorySn;
    }

    public void setCategoryIds(final List<Integer> categoryIds) {
        this.categoryIds = categoryIds;
    }

    public void setTagId(final Integer tagId) {
        this.tagId = tagId;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    @JsonView(ListView.class)
    public void setTag(final String tag) {
        this.tag = tag;
    }

    public void setCollectInfoThumbImg(final String collectInfoThumbImg) {
        this.collectInfoThumbImg = collectInfoThumbImg;
    }

    public void setArticle(final String article) {
        this.article = article;
    }

    public void setProcessUserBo(final ProcessUserBo processUserBo) {
        this.processUserBo = processUserBo;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyArticleBo)) return false;
        final XhyArticleBo other = (XhyArticleBo) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.isOpenOuterLink() != other.isOpenOuterLink()) return false;
        if (this.isOpenAudioLink() != other.isOpenAudioLink()) return false;
        final Object this$viewCount = this.getViewCount();
        final Object other$viewCount = other.getViewCount();
        if (this$viewCount == null ? other$viewCount != null : !this$viewCount.equals(other$viewCount)) return false;
        final Object this$isNew = this.getIsNew();
        final Object other$isNew = other.getIsNew();
        if (this$isNew == null ? other$isNew != null : !this$isNew.equals(other$isNew)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$categoryId = this.getCategoryId();
        final Object other$categoryId = other.getCategoryId();
        if (this$categoryId == null ? other$categoryId != null : !this$categoryId.equals(other$categoryId)) return false;
        final Object this$categorySn = this.getCategorySn();
        final Object other$categorySn = other.getCategorySn();
        if (this$categorySn == null ? other$categorySn != null : !this$categorySn.equals(other$categorySn)) return false;
        final Object this$tagId = this.getTagId();
        final Object other$tagId = other.getTagId();
        if (this$tagId == null ? other$tagId != null : !this$tagId.equals(other$tagId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$branchName = this.getBranchName();
        final Object other$branchName = other.getBranchName();
        if (this$branchName == null ? other$branchName != null : !this$branchName.equals(other$branchName)) return false;
        final Object this$categoryName = this.getCategoryName();
        final Object other$categoryName = other.getCategoryName();
        if (this$categoryName == null ? other$categoryName != null : !this$categoryName.equals(other$categoryName)) return false;
        final Object this$chamberName = this.getChamberName();
        final Object other$chamberName = other.getChamberName();
        if (this$chamberName == null ? other$chamberName != null : !this$chamberName.equals(other$chamberName)) return false;
        final Object this$categoryIds = this.getCategoryIds();
        final Object other$categoryIds = other.getCategoryIds();
        if (this$categoryIds == null ? other$categoryIds != null : !this$categoryIds.equals(other$categoryIds)) return false;
        final Object this$tag = this.getTag();
        final Object other$tag = other.getTag();
        if (this$tag == null ? other$tag != null : !this$tag.equals(other$tag)) return false;
        final Object this$collectInfoThumbImg = this.getCollectInfoThumbImg();
        final Object other$collectInfoThumbImg = other.getCollectInfoThumbImg();
        if (this$collectInfoThumbImg == null ? other$collectInfoThumbImg != null : !this$collectInfoThumbImg.equals(other$collectInfoThumbImg)) return false;
        final Object this$article = this.getArticle();
        final Object other$article = other.getArticle();
        if (this$article == null ? other$article != null : !this$article.equals(other$article)) return false;
        final Object this$processUserBo = this.getProcessUserBo();
        final Object other$processUserBo = other.getProcessUserBo();
        if (this$processUserBo == null ? other$processUserBo != null : !this$processUserBo.equals(other$processUserBo)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyArticleBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + (this.isOpenOuterLink() ? 79 : 97);
        result = result * PRIME + (this.isOpenAudioLink() ? 79 : 97);
        final Object $viewCount = this.getViewCount();
        result = result * PRIME + ($viewCount == null ? 43 : $viewCount.hashCode());
        final Object $isNew = this.getIsNew();
        result = result * PRIME + ($isNew == null ? 43 : $isNew.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $categoryId = this.getCategoryId();
        result = result * PRIME + ($categoryId == null ? 43 : $categoryId.hashCode());
        final Object $categorySn = this.getCategorySn();
        result = result * PRIME + ($categorySn == null ? 43 : $categorySn.hashCode());
        final Object $tagId = this.getTagId();
        result = result * PRIME + ($tagId == null ? 43 : $tagId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $branchName = this.getBranchName();
        result = result * PRIME + ($branchName == null ? 43 : $branchName.hashCode());
        final Object $categoryName = this.getCategoryName();
        result = result * PRIME + ($categoryName == null ? 43 : $categoryName.hashCode());
        final Object $chamberName = this.getChamberName();
        result = result * PRIME + ($chamberName == null ? 43 : $chamberName.hashCode());
        final Object $categoryIds = this.getCategoryIds();
        result = result * PRIME + ($categoryIds == null ? 43 : $categoryIds.hashCode());
        final Object $tag = this.getTag();
        result = result * PRIME + ($tag == null ? 43 : $tag.hashCode());
        final Object $collectInfoThumbImg = this.getCollectInfoThumbImg();
        result = result * PRIME + ($collectInfoThumbImg == null ? 43 : $collectInfoThumbImg.hashCode());
        final Object $article = this.getArticle();
        result = result * PRIME + ($article == null ? 43 : $article.hashCode());
        final Object $processUserBo = this.getProcessUserBo();
        result = result * PRIME + ($processUserBo == null ? 43 : $processUserBo.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyArticleBo(viewCount=" + this.getViewCount() + ", branchName=" + this.getBranchName() + ", isNew=" + this.getIsNew() + ", sortOrder=" + this.getSortOrder() + ", categoryId=" + this.getCategoryId() + ", categoryName=" + this.getCategoryName() + ", chamberName=" + this.getChamberName() + ", openOuterLink=" + this.isOpenOuterLink() + ", openAudioLink=" + this.isOpenAudioLink() + ", categorySn=" + this.getCategorySn() + ", categoryIds=" + this.getCategoryIds() + ", tagId=" + this.getTagId() + ", memberId=" + this.getMemberId() + ", tag=" + this.getTag() + ", collectInfoThumbImg=" + this.getCollectInfoThumbImg() + ", article=" + this.getArticle() + ", processUserBo=" + this.getProcessUserBo() + ")";
    }
}
