package com.shy.common.dto;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Builder;

/**
 * @author lxl
 * @Description
 * @createTime 2025年03月26日 10:59:00
 */
public class ArticleSearchDto extends BaseSearchBo {
   private Integer categorySn;
   private Integer publishStatus;
   private String source;
   private DateDuration publishTime;
   private Integer branchId;
   private Integer tagId;
   private Long adminId;
   private Integer visible;
   /**
    * 更多搜索「文章内容」关键字，走 ES 检索。
    * 页面主搜索框的 keyword 已改为数据库标题模糊匹配，不再进 ES。
    */
   private String contentKeyword;
   @JsonIgnore
   private List<Integer> leaveList;
   @JsonIgnore
   private List<Integer> articleIds;

   public ArticleSearchDto() {
   }

   public Integer getCategorySn() {
      return this.categorySn;
   }

   public Integer getPublishStatus() {
      return this.publishStatus;
   }

   public String getSource() {
      return this.source;
   }

   public DateDuration getPublishTime() {
      return this.publishTime;
   }

   public Integer getBranchId() {
      return this.branchId;
   }

   public Integer getTagId() {
      return this.tagId;
   }

   public Long getAdminId() {
      return this.adminId;
   }

   public Integer getVisible() {
      return this.visible;
   }

   /**
    * 更多搜索「文章内容」关键字，走 ES 检索。
    * 页面主搜索框的 keyword 已改为数据库标题模糊匹配，不再进 ES。
    */
   public String getContentKeyword() {
      return this.contentKeyword;
   }

   public List<Integer> getLeaveList() {
      return this.leaveList;
   }

   public List<Integer> getArticleIds() {
      return this.articleIds;
   }

   public void setCategorySn(final Integer categorySn) {
      this.categorySn = categorySn;
   }

   public void setPublishStatus(final Integer publishStatus) {
      this.publishStatus = publishStatus;
   }

   public void setSource(final String source) {
      this.source = source;
   }

   public void setPublishTime(final DateDuration publishTime) {
      this.publishTime = publishTime;
   }

   public void setBranchId(final Integer branchId) {
      this.branchId = branchId;
   }

   public void setTagId(final Integer tagId) {
      this.tagId = tagId;
   }

   public void setAdminId(final Long adminId) {
      this.adminId = adminId;
   }

   public void setVisible(final Integer visible) {
      this.visible = visible;
   }

   /**
    * 更多搜索「文章内容」关键字，走 ES 检索。
    * 页面主搜索框的 keyword 已改为数据库标题模糊匹配，不再进 ES。
    */
   public void setContentKeyword(final String contentKeyword) {
      this.contentKeyword = contentKeyword;
   }

   @JsonIgnore
   public void setLeaveList(final List<Integer> leaveList) {
      this.leaveList = leaveList;
   }

   @JsonIgnore
   public void setArticleIds(final List<Integer> articleIds) {
      this.articleIds = articleIds;
   }

   @Override
   public boolean equals(final Object o) {
      if (o == this) return true;
      if (!(o instanceof ArticleSearchDto)) return false;
      final ArticleSearchDto other = (ArticleSearchDto) o;
      if (!other.canEqual((Object) this)) return false;
      final Object this$categorySn = this.getCategorySn();
      final Object other$categorySn = other.getCategorySn();
      if (this$categorySn == null ? other$categorySn != null : !this$categorySn.equals(other$categorySn)) return false;
      final Object this$publishStatus = this.getPublishStatus();
      final Object other$publishStatus = other.getPublishStatus();
      if (this$publishStatus == null ? other$publishStatus != null : !this$publishStatus.equals(other$publishStatus)) return false;
      final Object this$branchId = this.getBranchId();
      final Object other$branchId = other.getBranchId();
      if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
      final Object this$tagId = this.getTagId();
      final Object other$tagId = other.getTagId();
      if (this$tagId == null ? other$tagId != null : !this$tagId.equals(other$tagId)) return false;
      final Object this$adminId = this.getAdminId();
      final Object other$adminId = other.getAdminId();
      if (this$adminId == null ? other$adminId != null : !this$adminId.equals(other$adminId)) return false;
      final Object this$visible = this.getVisible();
      final Object other$visible = other.getVisible();
      if (this$visible == null ? other$visible != null : !this$visible.equals(other$visible)) return false;
      final Object this$source = this.getSource();
      final Object other$source = other.getSource();
      if (this$source == null ? other$source != null : !this$source.equals(other$source)) return false;
      final Object this$publishTime = this.getPublishTime();
      final Object other$publishTime = other.getPublishTime();
      if (this$publishTime == null ? other$publishTime != null : !this$publishTime.equals(other$publishTime)) return false;
      final Object this$contentKeyword = this.getContentKeyword();
      final Object other$contentKeyword = other.getContentKeyword();
      if (this$contentKeyword == null ? other$contentKeyword != null : !this$contentKeyword.equals(other$contentKeyword)) return false;
      final Object this$leaveList = this.getLeaveList();
      final Object other$leaveList = other.getLeaveList();
      if (this$leaveList == null ? other$leaveList != null : !this$leaveList.equals(other$leaveList)) return false;
      final Object this$articleIds = this.getArticleIds();
      final Object other$articleIds = other.getArticleIds();
      if (this$articleIds == null ? other$articleIds != null : !this$articleIds.equals(other$articleIds)) return false;
      return true;
   }

   protected boolean canEqual(final Object other) {
      return other instanceof ArticleSearchDto;
   }

   @Override
   public int hashCode() {
      final int PRIME = 59;
      int result = 1;
      final Object $categorySn = this.getCategorySn();
      result = result * PRIME + ($categorySn == null ? 43 : $categorySn.hashCode());
      final Object $publishStatus = this.getPublishStatus();
      result = result * PRIME + ($publishStatus == null ? 43 : $publishStatus.hashCode());
      final Object $branchId = this.getBranchId();
      result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
      final Object $tagId = this.getTagId();
      result = result * PRIME + ($tagId == null ? 43 : $tagId.hashCode());
      final Object $adminId = this.getAdminId();
      result = result * PRIME + ($adminId == null ? 43 : $adminId.hashCode());
      final Object $visible = this.getVisible();
      result = result * PRIME + ($visible == null ? 43 : $visible.hashCode());
      final Object $source = this.getSource();
      result = result * PRIME + ($source == null ? 43 : $source.hashCode());
      final Object $publishTime = this.getPublishTime();
      result = result * PRIME + ($publishTime == null ? 43 : $publishTime.hashCode());
      final Object $contentKeyword = this.getContentKeyword();
      result = result * PRIME + ($contentKeyword == null ? 43 : $contentKeyword.hashCode());
      final Object $leaveList = this.getLeaveList();
      result = result * PRIME + ($leaveList == null ? 43 : $leaveList.hashCode());
      final Object $articleIds = this.getArticleIds();
      result = result * PRIME + ($articleIds == null ? 43 : $articleIds.hashCode());
      return result;
   }

   @Override
   public String toString() {
      return "ArticleSearchDto(categorySn=" + this.getCategorySn() + ", publishStatus=" + this.getPublishStatus() + ", source=" + this.getSource() + ", publishTime=" + this.getPublishTime() + ", branchId=" + this.getBranchId() + ", tagId=" + this.getTagId() + ", adminId=" + this.getAdminId() + ", visible=" + this.getVisible() + ", contentKeyword=" + this.getContentKeyword() + ", leaveList=" + this.getLeaveList() + ", articleIds=" + this.getArticleIds() + ")";
   }
}
