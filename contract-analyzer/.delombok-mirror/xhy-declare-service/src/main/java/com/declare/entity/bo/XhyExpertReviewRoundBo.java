package com.declare.entity.bo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.shy.common.dto.ProcessGroupUserDto;
import com.shy.common.process.ProcessUserBo;
import org.springframework.stereotype.Component;
import com.declare.entity.po.XhyExpertReviewRound;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @author 
 * @since 2026-06-22
 */
public class XhyExpertReviewRoundBo extends XhyExpertReviewRound {
   /**
    * 当前轮次分配的专家
    */
   private List<ProcessGroupUserDto> groupUsers;
   /**
    * 当前轮次评审记录-指定专家指定节点
    */
   private XhyExpertReviewSubmissionBo submissionBo;
   /**
    * 当前轮次评审记录
    */
   private List<XhyExpertReviewSubmissionBo> submissions;
   private XhyProjectDeclareRecordBo recordBo;
   private String nodeName;
   /**
    * 该专家是否已提交。全部页按这一行自己的状态显示。
    */
   private Boolean reviewed;
   private String groupName;
   private Integer nodeSort;

   public List<XhyExpertReviewSubmissionBo> getSubmissions() {
      return submissions == null ? new ArrayList<>(0) : submissions;
   }

   public Integer safeNodeSort() {
      return nodeSort == null ? Integer.MAX_VALUE : nodeSort;
   }

   public Integer getExpertNum() {
      return groupUsers == null ? 0 : groupUsers.size();
   }

   public Integer getSubmitNum() {
      return getSubmissions().size();
   }

   public List<XhyExpertReviewSubmissionBo> safeSubmissions() {
      return submissions == null ? Collections.emptyList() : submissions;
   }

   @Override
   public boolean equals(final Object o) {
      if (o == this) return true;
      if (!(o instanceof XhyExpertReviewRoundBo)) return false;
      final XhyExpertReviewRoundBo other = (XhyExpertReviewRoundBo) o;
      if (!other.canEqual((Object) this)) return false;
      if (!super.equals(o)) return false;
      final Object this$reviewed = this.getReviewed();
      final Object other$reviewed = other.getReviewed();
      if (this$reviewed == null ? other$reviewed != null : !this$reviewed.equals(other$reviewed)) return false;
      final Object this$nodeSort = this.getNodeSort();
      final Object other$nodeSort = other.getNodeSort();
      if (this$nodeSort == null ? other$nodeSort != null : !this$nodeSort.equals(other$nodeSort)) return false;
      final Object this$groupUsers = this.getGroupUsers();
      final Object other$groupUsers = other.getGroupUsers();
      if (this$groupUsers == null ? other$groupUsers != null : !this$groupUsers.equals(other$groupUsers)) return false;
      final Object this$submissionBo = this.getSubmissionBo();
      final Object other$submissionBo = other.getSubmissionBo();
      if (this$submissionBo == null ? other$submissionBo != null : !this$submissionBo.equals(other$submissionBo)) return false;
      final Object this$submissions = this.getSubmissions();
      final Object other$submissions = other.getSubmissions();
      if (this$submissions == null ? other$submissions != null : !this$submissions.equals(other$submissions)) return false;
      final Object this$recordBo = this.getRecordBo();
      final Object other$recordBo = other.getRecordBo();
      if (this$recordBo == null ? other$recordBo != null : !this$recordBo.equals(other$recordBo)) return false;
      final Object this$nodeName = this.getNodeName();
      final Object other$nodeName = other.getNodeName();
      if (this$nodeName == null ? other$nodeName != null : !this$nodeName.equals(other$nodeName)) return false;
      final Object this$groupName = this.getGroupName();
      final Object other$groupName = other.getGroupName();
      if (this$groupName == null ? other$groupName != null : !this$groupName.equals(other$groupName)) return false;
      return true;
   }

   protected boolean canEqual(final Object other) {
      return other instanceof XhyExpertReviewRoundBo;
   }

   @Override
   public int hashCode() {
      final int PRIME = 59;
      int result = super.hashCode();
      final Object $reviewed = this.getReviewed();
      result = result * PRIME + ($reviewed == null ? 43 : $reviewed.hashCode());
      final Object $nodeSort = this.getNodeSort();
      result = result * PRIME + ($nodeSort == null ? 43 : $nodeSort.hashCode());
      final Object $groupUsers = this.getGroupUsers();
      result = result * PRIME + ($groupUsers == null ? 43 : $groupUsers.hashCode());
      final Object $submissionBo = this.getSubmissionBo();
      result = result * PRIME + ($submissionBo == null ? 43 : $submissionBo.hashCode());
      final Object $submissions = this.getSubmissions();
      result = result * PRIME + ($submissions == null ? 43 : $submissions.hashCode());
      final Object $recordBo = this.getRecordBo();
      result = result * PRIME + ($recordBo == null ? 43 : $recordBo.hashCode());
      final Object $nodeName = this.getNodeName();
      result = result * PRIME + ($nodeName == null ? 43 : $nodeName.hashCode());
      final Object $groupName = this.getGroupName();
      result = result * PRIME + ($groupName == null ? 43 : $groupName.hashCode());
      return result;
   }

   public XhyExpertReviewRoundBo() {
   }

   /**
    * 当前轮次分配的专家
    */
   public List<ProcessGroupUserDto> getGroupUsers() {
      return this.groupUsers;
   }

   /**
    * 当前轮次评审记录-指定专家指定节点
    */
   public XhyExpertReviewSubmissionBo getSubmissionBo() {
      return this.submissionBo;
   }

   public XhyProjectDeclareRecordBo getRecordBo() {
      return this.recordBo;
   }

   public String getNodeName() {
      return this.nodeName;
   }

   /**
    * 该专家是否已提交。全部页按这一行自己的状态显示。
    */
   public Boolean getReviewed() {
      return this.reviewed;
   }

   public String getGroupName() {
      return this.groupName;
   }

   public Integer getNodeSort() {
      return this.nodeSort;
   }

   /**
    * 当前轮次分配的专家
    */
   public void setGroupUsers(final List<ProcessGroupUserDto> groupUsers) {
      this.groupUsers = groupUsers;
   }

   /**
    * 当前轮次评审记录-指定专家指定节点
    */
   public void setSubmissionBo(final XhyExpertReviewSubmissionBo submissionBo) {
      this.submissionBo = submissionBo;
   }

   /**
    * 当前轮次评审记录
    */
   public void setSubmissions(final List<XhyExpertReviewSubmissionBo> submissions) {
      this.submissions = submissions;
   }

   public void setRecordBo(final XhyProjectDeclareRecordBo recordBo) {
      this.recordBo = recordBo;
   }

   public void setNodeName(final String nodeName) {
      this.nodeName = nodeName;
   }

   /**
    * 该专家是否已提交。全部页按这一行自己的状态显示。
    */
   public void setReviewed(final Boolean reviewed) {
      this.reviewed = reviewed;
   }

   public void setGroupName(final String groupName) {
      this.groupName = groupName;
   }

   public void setNodeSort(final Integer nodeSort) {
      this.nodeSort = nodeSort;
   }

   @Override
   public String toString() {
      return "XhyExpertReviewRoundBo(groupUsers=" + this.getGroupUsers() + ", submissionBo=" + this.getSubmissionBo() + ", submissions=" + this.getSubmissions() + ", recordBo=" + this.getRecordBo() + ", nodeName=" + this.getNodeName() + ", reviewed=" + this.getReviewed() + ", groupName=" + this.getGroupName() + ", nodeSort=" + this.getNodeSort() + ")";
   }
}
