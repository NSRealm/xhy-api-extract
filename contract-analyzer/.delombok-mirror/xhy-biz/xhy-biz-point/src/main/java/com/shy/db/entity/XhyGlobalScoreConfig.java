package com.shy.db.entity;

import com.shy.common.util.Valid;
import javax.persistence.*;
import javax.validation.constraints.Min;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`xhy_global_score_config`")
public class XhyGlobalScoreConfig implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    /**
     * 登录
     */
    @Column(name = "`login`")
    private Integer login;
    /**
     * 文章阅读
     */
    @Column(name = "`article_view`")
    private Integer articleView;
    /**
     * 新闻投稿
     */
    @Column(name = "`article_commit`")
    private Integer articleCommit;
    /**
     * 对文章活动等进行了评论
     */
    @Column(name = "`comment`")
    private Integer comment;
    /**
     * 会员名片联系了一次
     */
    @Column(name = "`member_card_concat`")
    private Integer memberCardConcat;
    /**
     * 发布供求，获得积分
     */
    @Column(name = "`supply_demand`")
    private Integer supplyDemand;
    /**
     * 对文章活动等进行了点赞
     */
    @Column(name = "`article_likes`")
    private Integer articleLikes;
    /**
     * 参与活动赞助
     */
    @Column(name = "`donate`")
    private Integer donate;
    /**
     * 会费缴纳
     */
    @Column(name = "`member_pay`")
    private Integer memberPay;
    /**
     * 用户积分有效天数，空或0表示永久有效；按积分事项时间 eventTime 起算
     */
    @Column(name = "`user_point_valid_days`")
    @Min(value = 0, groups = Valid.Update.class, message = "用户积分有效天数不能小于0")
    private Integer userPointValidDays;
    /**
     * 会员积分有效天数，空或0表示永久有效；按积分事项时间 eventTime 起算
     */
    @Column(name = "`member_point_valid_days`")
    @Min(value = 0, groups = Valid.Update.class, message = "会员积分有效天数不能小于0")
    private Integer memberPointValidDays;
    /**
     * 专家积分有效天数，空或0表示永久有效；按积分事项时间 eventTime 起算
     */
    @Column(name = "`expert_point_valid_days`")
    @Min(value = 0, groups = Valid.Update.class, message = "专家积分有效天数不能小于0")
    private Integer expertPointValidDays;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    public XhyGlobalScoreConfig() {
    }

    public Integer getId() {
        return this.id;
    }

    /**
     * 登录
     */
    public Integer getLogin() {
        return this.login;
    }

    /**
     * 文章阅读
     */
    public Integer getArticleView() {
        return this.articleView;
    }

    /**
     * 新闻投稿
     */
    public Integer getArticleCommit() {
        return this.articleCommit;
    }

    /**
     * 对文章活动等进行了评论
     */
    public Integer getComment() {
        return this.comment;
    }

    /**
     * 会员名片联系了一次
     */
    public Integer getMemberCardConcat() {
        return this.memberCardConcat;
    }

    /**
     * 发布供求，获得积分
     */
    public Integer getSupplyDemand() {
        return this.supplyDemand;
    }

    /**
     * 对文章活动等进行了点赞
     */
    public Integer getArticleLikes() {
        return this.articleLikes;
    }

    /**
     * 参与活动赞助
     */
    public Integer getDonate() {
        return this.donate;
    }

    /**
     * 会费缴纳
     */
    public Integer getMemberPay() {
        return this.memberPay;
    }

    /**
     * 用户积分有效天数，空或0表示永久有效；按积分事项时间 eventTime 起算
     */
    public Integer getUserPointValidDays() {
        return this.userPointValidDays;
    }

    /**
     * 会员积分有效天数，空或0表示永久有效；按积分事项时间 eventTime 起算
     */
    public Integer getMemberPointValidDays() {
        return this.memberPointValidDays;
    }

    /**
     * 专家积分有效天数，空或0表示永久有效；按积分事项时间 eventTime 起算
     */
    public Integer getExpertPointValidDays() {
        return this.expertPointValidDays;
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
     * 登录
     */
    public void setLogin(final Integer login) {
        this.login = login;
    }

    /**
     * 文章阅读
     */
    public void setArticleView(final Integer articleView) {
        this.articleView = articleView;
    }

    /**
     * 新闻投稿
     */
    public void setArticleCommit(final Integer articleCommit) {
        this.articleCommit = articleCommit;
    }

    /**
     * 对文章活动等进行了评论
     */
    public void setComment(final Integer comment) {
        this.comment = comment;
    }

    /**
     * 会员名片联系了一次
     */
    public void setMemberCardConcat(final Integer memberCardConcat) {
        this.memberCardConcat = memberCardConcat;
    }

    /**
     * 发布供求，获得积分
     */
    public void setSupplyDemand(final Integer supplyDemand) {
        this.supplyDemand = supplyDemand;
    }

    /**
     * 对文章活动等进行了点赞
     */
    public void setArticleLikes(final Integer articleLikes) {
        this.articleLikes = articleLikes;
    }

    /**
     * 参与活动赞助
     */
    public void setDonate(final Integer donate) {
        this.donate = donate;
    }

    /**
     * 会费缴纳
     */
    public void setMemberPay(final Integer memberPay) {
        this.memberPay = memberPay;
    }

    /**
     * 用户积分有效天数，空或0表示永久有效；按积分事项时间 eventTime 起算
     */
    public void setUserPointValidDays(final Integer userPointValidDays) {
        this.userPointValidDays = userPointValidDays;
    }

    /**
     * 会员积分有效天数，空或0表示永久有效；按积分事项时间 eventTime 起算
     */
    public void setMemberPointValidDays(final Integer memberPointValidDays) {
        this.memberPointValidDays = memberPointValidDays;
    }

    /**
     * 专家积分有效天数，空或0表示永久有效；按积分事项时间 eventTime 起算
     */
    public void setExpertPointValidDays(final Integer expertPointValidDays) {
        this.expertPointValidDays = expertPointValidDays;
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
        if (!(o instanceof XhyGlobalScoreConfig)) return false;
        final XhyGlobalScoreConfig other = (XhyGlobalScoreConfig) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$login = this.getLogin();
        final Object other$login = other.getLogin();
        if (this$login == null ? other$login != null : !this$login.equals(other$login)) return false;
        final Object this$articleView = this.getArticleView();
        final Object other$articleView = other.getArticleView();
        if (this$articleView == null ? other$articleView != null : !this$articleView.equals(other$articleView)) return false;
        final Object this$articleCommit = this.getArticleCommit();
        final Object other$articleCommit = other.getArticleCommit();
        if (this$articleCommit == null ? other$articleCommit != null : !this$articleCommit.equals(other$articleCommit)) return false;
        final Object this$comment = this.getComment();
        final Object other$comment = other.getComment();
        if (this$comment == null ? other$comment != null : !this$comment.equals(other$comment)) return false;
        final Object this$memberCardConcat = this.getMemberCardConcat();
        final Object other$memberCardConcat = other.getMemberCardConcat();
        if (this$memberCardConcat == null ? other$memberCardConcat != null : !this$memberCardConcat.equals(other$memberCardConcat)) return false;
        final Object this$supplyDemand = this.getSupplyDemand();
        final Object other$supplyDemand = other.getSupplyDemand();
        if (this$supplyDemand == null ? other$supplyDemand != null : !this$supplyDemand.equals(other$supplyDemand)) return false;
        final Object this$articleLikes = this.getArticleLikes();
        final Object other$articleLikes = other.getArticleLikes();
        if (this$articleLikes == null ? other$articleLikes != null : !this$articleLikes.equals(other$articleLikes)) return false;
        final Object this$donate = this.getDonate();
        final Object other$donate = other.getDonate();
        if (this$donate == null ? other$donate != null : !this$donate.equals(other$donate)) return false;
        final Object this$memberPay = this.getMemberPay();
        final Object other$memberPay = other.getMemberPay();
        if (this$memberPay == null ? other$memberPay != null : !this$memberPay.equals(other$memberPay)) return false;
        final Object this$userPointValidDays = this.getUserPointValidDays();
        final Object other$userPointValidDays = other.getUserPointValidDays();
        if (this$userPointValidDays == null ? other$userPointValidDays != null : !this$userPointValidDays.equals(other$userPointValidDays)) return false;
        final Object this$memberPointValidDays = this.getMemberPointValidDays();
        final Object other$memberPointValidDays = other.getMemberPointValidDays();
        if (this$memberPointValidDays == null ? other$memberPointValidDays != null : !this$memberPointValidDays.equals(other$memberPointValidDays)) return false;
        final Object this$expertPointValidDays = this.getExpertPointValidDays();
        final Object other$expertPointValidDays = other.getExpertPointValidDays();
        if (this$expertPointValidDays == null ? other$expertPointValidDays != null : !this$expertPointValidDays.equals(other$expertPointValidDays)) return false;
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
        return other instanceof XhyGlobalScoreConfig;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $login = this.getLogin();
        result = result * PRIME + ($login == null ? 43 : $login.hashCode());
        final Object $articleView = this.getArticleView();
        result = result * PRIME + ($articleView == null ? 43 : $articleView.hashCode());
        final Object $articleCommit = this.getArticleCommit();
        result = result * PRIME + ($articleCommit == null ? 43 : $articleCommit.hashCode());
        final Object $comment = this.getComment();
        result = result * PRIME + ($comment == null ? 43 : $comment.hashCode());
        final Object $memberCardConcat = this.getMemberCardConcat();
        result = result * PRIME + ($memberCardConcat == null ? 43 : $memberCardConcat.hashCode());
        final Object $supplyDemand = this.getSupplyDemand();
        result = result * PRIME + ($supplyDemand == null ? 43 : $supplyDemand.hashCode());
        final Object $articleLikes = this.getArticleLikes();
        result = result * PRIME + ($articleLikes == null ? 43 : $articleLikes.hashCode());
        final Object $donate = this.getDonate();
        result = result * PRIME + ($donate == null ? 43 : $donate.hashCode());
        final Object $memberPay = this.getMemberPay();
        result = result * PRIME + ($memberPay == null ? 43 : $memberPay.hashCode());
        final Object $userPointValidDays = this.getUserPointValidDays();
        result = result * PRIME + ($userPointValidDays == null ? 43 : $userPointValidDays.hashCode());
        final Object $memberPointValidDays = this.getMemberPointValidDays();
        result = result * PRIME + ($memberPointValidDays == null ? 43 : $memberPointValidDays.hashCode());
        final Object $expertPointValidDays = this.getExpertPointValidDays();
        result = result * PRIME + ($expertPointValidDays == null ? 43 : $expertPointValidDays.hashCode());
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
        return "XhyGlobalScoreConfig(id=" + this.getId() + ", login=" + this.getLogin() + ", articleView=" + this.getArticleView() + ", articleCommit=" + this.getArticleCommit() + ", comment=" + this.getComment() + ", memberCardConcat=" + this.getMemberCardConcat() + ", supplyDemand=" + this.getSupplyDemand() + ", articleLikes=" + this.getArticleLikes() + ", donate=" + this.getDonate() + ", memberPay=" + this.getMemberPay() + ", userPointValidDays=" + this.getUserPointValidDays() + ", memberPointValidDays=" + this.getMemberPointValidDays() + ", expertPointValidDays=" + this.getExpertPointValidDays() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
