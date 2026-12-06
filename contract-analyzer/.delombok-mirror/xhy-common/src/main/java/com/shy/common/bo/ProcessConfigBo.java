package com.shy.common.bo;

import java.io.Serializable;

public class ProcessConfigBo implements Serializable {
    private static final long serialVersionUID = 1L;
    private Integer id;
    /**
     * 秘书处发文审核的流程模板ID
     */
    private Integer articleSecret;
    /**
     * 分支机构发文审核的流程模板ID
     */
    private Integer articleBranch;
    /**
     * 会员投稿审核的流程模板ID
     */
    private Integer articleMember;
    /**
     * 入会申请的流程模板ID
     */
    private Integer memberApply;
    /**
     * 单位入会申请的流程模板ID
     */
    private Integer companyMemberApply;
    /**
     * 专家申请的流程模板ID
     */
    private Integer expertApply;
    /**
     * 专家修改的流程模板ID
     */
    private Integer expertModify;

    public ProcessConfigBo() {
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

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProcessConfigBo)) return false;
        final ProcessConfigBo other = (ProcessConfigBo) o;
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
        final Object this$companyMemberApply = this.getCompanyMemberApply();
        final Object other$companyMemberApply = other.getCompanyMemberApply();
        if (this$companyMemberApply == null ? other$companyMemberApply != null : !this$companyMemberApply.equals(other$companyMemberApply)) return false;
        final Object this$expertApply = this.getExpertApply();
        final Object other$expertApply = other.getExpertApply();
        if (this$expertApply == null ? other$expertApply != null : !this$expertApply.equals(other$expertApply)) return false;
        final Object this$expertModify = this.getExpertModify();
        final Object other$expertModify = other.getExpertModify();
        if (this$expertModify == null ? other$expertModify != null : !this$expertModify.equals(other$expertModify)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProcessConfigBo;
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
        final Object $companyMemberApply = this.getCompanyMemberApply();
        result = result * PRIME + ($companyMemberApply == null ? 43 : $companyMemberApply.hashCode());
        final Object $expertApply = this.getExpertApply();
        result = result * PRIME + ($expertApply == null ? 43 : $expertApply.hashCode());
        final Object $expertModify = this.getExpertModify();
        result = result * PRIME + ($expertModify == null ? 43 : $expertModify.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProcessConfigBo(id=" + this.getId() + ", articleSecret=" + this.getArticleSecret() + ", articleBranch=" + this.getArticleBranch() + ", articleMember=" + this.getArticleMember() + ", memberApply=" + this.getMemberApply() + ", companyMemberApply=" + this.getCompanyMemberApply() + ", expertApply=" + this.getExpertApply() + ", expertModify=" + this.getExpertModify() + ")";
    }
}
