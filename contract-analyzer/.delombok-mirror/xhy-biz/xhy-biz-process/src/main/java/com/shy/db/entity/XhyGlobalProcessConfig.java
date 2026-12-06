package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`xhy_global_process_config`")
public class XhyGlobalProcessConfig implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    /**
     * 秘书处发文审核的流程模板ID
     */
    @Column(name = "`article_secret`")
    private Integer articleSecret;
    /**
     * 分支机构发文审核的流程模板ID
     */
    @Column(name = "`article_branch`")
    private Integer articleBranch;
    /**
     * 会员投稿审核的流程模板ID
     */
    @Column(name = "`article_member`")
    private Integer articleMember;
    /**
     * 入会申请的流程模板ID
     */
    @Column(name = "`member_apply`")
    private Integer memberApply;
    /**
     * 会员任职申请流程
     */
    @Column(name = "`member_offer_apply`")
    private Integer memberOfferApply;
    /**
     * 单位入会申请的流程模板ID
     */
    @Column(name = "`company_member_apply`")
    private Integer companyMemberApply;
    /**
     * 专家申请的流程模板ID
     */
    @Column(name = "`expert_apply`")
    private Integer expertApply;
    /**
     * 专家修改的流程模板ID
     */
    @Column(name = "`expert_modify`")
    private Integer expertModify;
    /**
     * 专家积分申请 流程模板ID
     */
    @Column(name = "`expert_point_apply`")
    private Integer expertPointApply;
    /**
     * 会员积分申请 流程模板ID
     */
    @Column(name = "`member_point_apply`")
    private Integer memberPointApply;
    /**
     * 会员变更申请 流程模板ID
     */
    @Column(name = "`member_change_apply`")
    private Integer memberChangeApply;
    /**
     * 会员等级变更申请 流程模板ID
     * 从 member_change_apply 拆分而来，上线后历史数据默认复制保持一致
     */
    @Column(name = "`member_job_change_apply`")
    private Integer memberJobChangeApply;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    public Integer applyTemplate(Integer applyType, Integer memberType) {
        if (applyType == 13) {
            return memberOfferApply;
        }
        return memberType == 1 ? memberApply : companyMemberApply;
    }

    public XhyGlobalProcessConfig() {
    }

    public Integer getId() {
        return this.id;
    }

    /**
     * 秘书处发文审核的流程模板ID
     */
    public Integer getArticleSecret() {
        return this.articleSecret;
    }

    /**
     * 分支机构发文审核的流程模板ID
     */
    public Integer getArticleBranch() {
        return this.articleBranch;
    }

    /**
     * 会员投稿审核的流程模板ID
     */
    public Integer getArticleMember() {
        return this.articleMember;
    }

    /**
     * 入会申请的流程模板ID
     */
    public Integer getMemberApply() {
        return this.memberApply;
    }

    /**
     * 会员任职申请流程
     */
    public Integer getMemberOfferApply() {
        return this.memberOfferApply;
    }

    /**
     * 单位入会申请的流程模板ID
     */
    public Integer getCompanyMemberApply() {
        return this.companyMemberApply;
    }

    /**
     * 专家申请的流程模板ID
     */
    public Integer getExpertApply() {
        return this.expertApply;
    }

    /**
     * 专家修改的流程模板ID
     */
    public Integer getExpertModify() {
        return this.expertModify;
    }

    /**
     * 专家积分申请 流程模板ID
     */
    public Integer getExpertPointApply() {
        return this.expertPointApply;
    }

    /**
     * 会员积分申请 流程模板ID
     */
    public Integer getMemberPointApply() {
        return this.memberPointApply;
    }

    /**
     * 会员变更申请 流程模板ID
     */
    public Integer getMemberChangeApply() {
        return this.memberChangeApply;
    }

    /**
     * 会员等级变更申请 流程模板ID
     * 从 member_change_apply 拆分而来，上线后历史数据默认复制保持一致
     */
    public Integer getMemberJobChangeApply() {
        return this.memberJobChangeApply;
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

    public void setId(final Integer id) {
        this.id = id;
    }

    /**
     * 秘书处发文审核的流程模板ID
     */
    public void setArticleSecret(final Integer articleSecret) {
        this.articleSecret = articleSecret;
    }

    /**
     * 分支机构发文审核的流程模板ID
     */
    public void setArticleBranch(final Integer articleBranch) {
        this.articleBranch = articleBranch;
    }

    /**
     * 会员投稿审核的流程模板ID
     */
    public void setArticleMember(final Integer articleMember) {
        this.articleMember = articleMember;
    }

    /**
     * 入会申请的流程模板ID
     */
    public void setMemberApply(final Integer memberApply) {
        this.memberApply = memberApply;
    }

    /**
     * 会员任职申请流程
     */
    public void setMemberOfferApply(final Integer memberOfferApply) {
        this.memberOfferApply = memberOfferApply;
    }

    /**
     * 单位入会申请的流程模板ID
     */
    public void setCompanyMemberApply(final Integer companyMemberApply) {
        this.companyMemberApply = companyMemberApply;
    }

    /**
     * 专家申请的流程模板ID
     */
    public void setExpertApply(final Integer expertApply) {
        this.expertApply = expertApply;
    }

    /**
     * 专家修改的流程模板ID
     */
    public void setExpertModify(final Integer expertModify) {
        this.expertModify = expertModify;
    }

    /**
     * 专家积分申请 流程模板ID
     */
    public void setExpertPointApply(final Integer expertPointApply) {
        this.expertPointApply = expertPointApply;
    }

    /**
     * 会员积分申请 流程模板ID
     */
    public void setMemberPointApply(final Integer memberPointApply) {
        this.memberPointApply = memberPointApply;
    }

    /**
     * 会员变更申请 流程模板ID
     */
    public void setMemberChangeApply(final Integer memberChangeApply) {
        this.memberChangeApply = memberChangeApply;
    }

    /**
     * 会员等级变更申请 流程模板ID
     * 从 member_change_apply 拆分而来，上线后历史数据默认复制保持一致
     */
    public void setMemberJobChangeApply(final Integer memberJobChangeApply) {
        this.memberJobChangeApply = memberJobChangeApply;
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

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyGlobalProcessConfig)) return false;
        final XhyGlobalProcessConfig other = (XhyGlobalProcessConfig) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$articleSecret = this.getArticleSecret();
        final Object other$articleSecret = other.getArticleSecret();
        if (this$articleSecret == null ? other$articleSecret != null : !this$articleSecret.equals(other$articleSecret)) return false;
        final Object this$articleBranch = this.getArticleBranch();
        final Object other$articleBranch = other.getArticleBranch();
        if (this$articleBranch == null ? other$articleBranch != null : !this$articleBranch.equals(other$articleBranch)) return false;
        final Object this$articleMember = this.getArticleMember();
        final Object other$articleMember = other.getArticleMember();
        if (this$articleMember == null ? other$articleMember != null : !this$articleMember.equals(other$articleMember)) return false;
        final Object this$memberApply = this.getMemberApply();
        final Object other$memberApply = other.getMemberApply();
        if (this$memberApply == null ? other$memberApply != null : !this$memberApply.equals(other$memberApply)) return false;
        final Object this$memberOfferApply = this.getMemberOfferApply();
        final Object other$memberOfferApply = other.getMemberOfferApply();
        if (this$memberOfferApply == null ? other$memberOfferApply != null : !this$memberOfferApply.equals(other$memberOfferApply)) return false;
        final Object this$companyMemberApply = this.getCompanyMemberApply();
        final Object other$companyMemberApply = other.getCompanyMemberApply();
        if (this$companyMemberApply == null ? other$companyMemberApply != null : !this$companyMemberApply.equals(other$companyMemberApply)) return false;
        final Object this$expertApply = this.getExpertApply();
        final Object other$expertApply = other.getExpertApply();
        if (this$expertApply == null ? other$expertApply != null : !this$expertApply.equals(other$expertApply)) return false;
        final Object this$expertModify = this.getExpertModify();
        final Object other$expertModify = other.getExpertModify();
        if (this$expertModify == null ? other$expertModify != null : !this$expertModify.equals(other$expertModify)) return false;
        final Object this$expertPointApply = this.getExpertPointApply();
        final Object other$expertPointApply = other.getExpertPointApply();
        if (this$expertPointApply == null ? other$expertPointApply != null : !this$expertPointApply.equals(other$expertPointApply)) return false;
        final Object this$memberPointApply = this.getMemberPointApply();
        final Object other$memberPointApply = other.getMemberPointApply();
        if (this$memberPointApply == null ? other$memberPointApply != null : !this$memberPointApply.equals(other$memberPointApply)) return false;
        final Object this$memberChangeApply = this.getMemberChangeApply();
        final Object other$memberChangeApply = other.getMemberChangeApply();
        if (this$memberChangeApply == null ? other$memberChangeApply != null : !this$memberChangeApply.equals(other$memberChangeApply)) return false;
        final Object this$memberJobChangeApply = this.getMemberJobChangeApply();
        final Object other$memberJobChangeApply = other.getMemberJobChangeApply();
        if (this$memberJobChangeApply == null ? other$memberJobChangeApply != null : !this$memberJobChangeApply.equals(other$memberJobChangeApply)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyGlobalProcessConfig;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $articleSecret = this.getArticleSecret();
        result = result * PRIME + ($articleSecret == null ? 43 : $articleSecret.hashCode());
        final Object $articleBranch = this.getArticleBranch();
        result = result * PRIME + ($articleBranch == null ? 43 : $articleBranch.hashCode());
        final Object $articleMember = this.getArticleMember();
        result = result * PRIME + ($articleMember == null ? 43 : $articleMember.hashCode());
        final Object $memberApply = this.getMemberApply();
        result = result * PRIME + ($memberApply == null ? 43 : $memberApply.hashCode());
        final Object $memberOfferApply = this.getMemberOfferApply();
        result = result * PRIME + ($memberOfferApply == null ? 43 : $memberOfferApply.hashCode());
        final Object $companyMemberApply = this.getCompanyMemberApply();
        result = result * PRIME + ($companyMemberApply == null ? 43 : $companyMemberApply.hashCode());
        final Object $expertApply = this.getExpertApply();
        result = result * PRIME + ($expertApply == null ? 43 : $expertApply.hashCode());
        final Object $expertModify = this.getExpertModify();
        result = result * PRIME + ($expertModify == null ? 43 : $expertModify.hashCode());
        final Object $expertPointApply = this.getExpertPointApply();
        result = result * PRIME + ($expertPointApply == null ? 43 : $expertPointApply.hashCode());
        final Object $memberPointApply = this.getMemberPointApply();
        result = result * PRIME + ($memberPointApply == null ? 43 : $memberPointApply.hashCode());
        final Object $memberChangeApply = this.getMemberChangeApply();
        result = result * PRIME + ($memberChangeApply == null ? 43 : $memberChangeApply.hashCode());
        final Object $memberJobChangeApply = this.getMemberJobChangeApply();
        result = result * PRIME + ($memberJobChangeApply == null ? 43 : $memberJobChangeApply.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyGlobalProcessConfig(id=" + this.getId() + ", articleSecret=" + this.getArticleSecret() + ", articleBranch=" + this.getArticleBranch() + ", articleMember=" + this.getArticleMember() + ", memberApply=" + this.getMemberApply() + ", memberOfferApply=" + this.getMemberOfferApply() + ", companyMemberApply=" + this.getCompanyMemberApply() + ", expertApply=" + this.getExpertApply() + ", expertModify=" + this.getExpertModify() + ", expertPointApply=" + this.getExpertPointApply() + ", memberPointApply=" + this.getMemberPointApply() + ", memberChangeApply=" + this.getMemberChangeApply() + ", memberJobChangeApply=" + this.getMemberJobChangeApply() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
