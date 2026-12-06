package com.shy.db.vo;

import java.util.Date;

public class ZpPcWebActivityDetail {
    private String article;
    private String wxacode;
    private String title;
    private Integer id;
    private Integer categorySn;
    private String categoryName;
    private Date updateTime;
    private Boolean agendaCentralized;
    private Boolean paySite;
    /**
     * 报名开始 时间
     */
    private Date registrationBeginsTime;
    /**
     * 报名结束时间
     */
    private Date registrationEndTime;
    private Long suId;

    public ZpPcWebActivityDetail() {
    }

    public String getArticle() {
        return this.article;
    }

    public String getWxacode() {
        return this.wxacode;
    }

    public String getTitle() {
        return this.title;
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getCategorySn() {
        return this.categorySn;
    }

    public String getCategoryName() {
        return this.categoryName;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Boolean getAgendaCentralized() {
        return this.agendaCentralized;
    }

    public Boolean getPaySite() {
        return this.paySite;
    }

    /**
     * 报名开始 时间
     */
    public Date getRegistrationBeginsTime() {
        return this.registrationBeginsTime;
    }

    /**
     * 报名结束时间
     */
    public Date getRegistrationEndTime() {
        return this.registrationEndTime;
    }

    public Long getSuId() {
        return this.suId;
    }

    public void setArticle(final String article) {
        this.article = article;
    }

    public void setWxacode(final String wxacode) {
        this.wxacode = wxacode;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setCategorySn(final Integer categorySn) {
        this.categorySn = categorySn;
    }

    public void setCategoryName(final String categoryName) {
        this.categoryName = categoryName;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setAgendaCentralized(final Boolean agendaCentralized) {
        this.agendaCentralized = agendaCentralized;
    }

    public void setPaySite(final Boolean paySite) {
        this.paySite = paySite;
    }

    /**
     * 报名开始 时间
     */
    public void setRegistrationBeginsTime(final Date registrationBeginsTime) {
        this.registrationBeginsTime = registrationBeginsTime;
    }

    /**
     * 报名结束时间
     */
    public void setRegistrationEndTime(final Date registrationEndTime) {
        this.registrationEndTime = registrationEndTime;
    }

    public void setSuId(final Long suId) {
        this.suId = suId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpPcWebActivityDetail)) return false;
        final ZpPcWebActivityDetail other = (ZpPcWebActivityDetail) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$categorySn = this.getCategorySn();
        final Object other$categorySn = other.getCategorySn();
        if (this$categorySn == null ? other$categorySn != null : !this$categorySn.equals(other$categorySn)) return false;
        final Object this$agendaCentralized = this.getAgendaCentralized();
        final Object other$agendaCentralized = other.getAgendaCentralized();
        if (this$agendaCentralized == null ? other$agendaCentralized != null : !this$agendaCentralized.equals(other$agendaCentralized)) return false;
        final Object this$paySite = this.getPaySite();
        final Object other$paySite = other.getPaySite();
        if (this$paySite == null ? other$paySite != null : !this$paySite.equals(other$paySite)) return false;
        final Object this$suId = this.getSuId();
        final Object other$suId = other.getSuId();
        if (this$suId == null ? other$suId != null : !this$suId.equals(other$suId)) return false;
        final Object this$article = this.getArticle();
        final Object other$article = other.getArticle();
        if (this$article == null ? other$article != null : !this$article.equals(other$article)) return false;
        final Object this$wxacode = this.getWxacode();
        final Object other$wxacode = other.getWxacode();
        if (this$wxacode == null ? other$wxacode != null : !this$wxacode.equals(other$wxacode)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$categoryName = this.getCategoryName();
        final Object other$categoryName = other.getCategoryName();
        if (this$categoryName == null ? other$categoryName != null : !this$categoryName.equals(other$categoryName)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$registrationBeginsTime = this.getRegistrationBeginsTime();
        final Object other$registrationBeginsTime = other.getRegistrationBeginsTime();
        if (this$registrationBeginsTime == null ? other$registrationBeginsTime != null : !this$registrationBeginsTime.equals(other$registrationBeginsTime)) return false;
        final Object this$registrationEndTime = this.getRegistrationEndTime();
        final Object other$registrationEndTime = other.getRegistrationEndTime();
        if (this$registrationEndTime == null ? other$registrationEndTime != null : !this$registrationEndTime.equals(other$registrationEndTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpPcWebActivityDetail;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $categorySn = this.getCategorySn();
        result = result * PRIME + ($categorySn == null ? 43 : $categorySn.hashCode());
        final Object $agendaCentralized = this.getAgendaCentralized();
        result = result * PRIME + ($agendaCentralized == null ? 43 : $agendaCentralized.hashCode());
        final Object $paySite = this.getPaySite();
        result = result * PRIME + ($paySite == null ? 43 : $paySite.hashCode());
        final Object $suId = this.getSuId();
        result = result * PRIME + ($suId == null ? 43 : $suId.hashCode());
        final Object $article = this.getArticle();
        result = result * PRIME + ($article == null ? 43 : $article.hashCode());
        final Object $wxacode = this.getWxacode();
        result = result * PRIME + ($wxacode == null ? 43 : $wxacode.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $categoryName = this.getCategoryName();
        result = result * PRIME + ($categoryName == null ? 43 : $categoryName.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $registrationBeginsTime = this.getRegistrationBeginsTime();
        result = result * PRIME + ($registrationBeginsTime == null ? 43 : $registrationBeginsTime.hashCode());
        final Object $registrationEndTime = this.getRegistrationEndTime();
        result = result * PRIME + ($registrationEndTime == null ? 43 : $registrationEndTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpPcWebActivityDetail(article=" + this.getArticle() + ", wxacode=" + this.getWxacode() + ", title=" + this.getTitle() + ", id=" + this.getId() + ", categorySn=" + this.getCategorySn() + ", categoryName=" + this.getCategoryName() + ", updateTime=" + this.getUpdateTime() + ", agendaCentralized=" + this.getAgendaCentralized() + ", paySite=" + this.getPaySite() + ", registrationBeginsTime=" + this.getRegistrationBeginsTime() + ", registrationEndTime=" + this.getRegistrationEndTime() + ", suId=" + this.getSuId() + ")";
    }
}
