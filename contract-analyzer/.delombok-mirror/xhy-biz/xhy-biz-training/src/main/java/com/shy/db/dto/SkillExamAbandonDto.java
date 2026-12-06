package com.shy.db.dto;

/**
 * 职业技能认定-弃考
 */
public class SkillExamAbandonDto {
    private Integer shId;
    private Long paperId;
    private Long signUserId;
    /**
     * 手写签名图地址。本卷有手写签名字段时必填，没有则忽略。
     */
    private String signUrl;

    public SkillExamAbandonDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getPaperId() {
        return this.paperId;
    }

    public Long getSignUserId() {
        return this.signUserId;
    }

    /**
     * 手写签名图地址。本卷有手写签名字段时必填，没有则忽略。
     */
    public String getSignUrl() {
        return this.signUrl;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setPaperId(final Long paperId) {
        this.paperId = paperId;
    }

    public void setSignUserId(final Long signUserId) {
        this.signUserId = signUserId;
    }

    /**
     * 手写签名图地址。本卷有手写签名字段时必填，没有则忽略。
     */
    public void setSignUrl(final String signUrl) {
        this.signUrl = signUrl;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SkillExamAbandonDto)) return false;
        final SkillExamAbandonDto other = (SkillExamAbandonDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$paperId = this.getPaperId();
        final Object other$paperId = other.getPaperId();
        if (this$paperId == null ? other$paperId != null : !this$paperId.equals(other$paperId)) return false;
        final Object this$signUserId = this.getSignUserId();
        final Object other$signUserId = other.getSignUserId();
        if (this$signUserId == null ? other$signUserId != null : !this$signUserId.equals(other$signUserId)) return false;
        final Object this$signUrl = this.getSignUrl();
        final Object other$signUrl = other.getSignUrl();
        if (this$signUrl == null ? other$signUrl != null : !this$signUrl.equals(other$signUrl)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SkillExamAbandonDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $paperId = this.getPaperId();
        result = result * PRIME + ($paperId == null ? 43 : $paperId.hashCode());
        final Object $signUserId = this.getSignUserId();
        result = result * PRIME + ($signUserId == null ? 43 : $signUserId.hashCode());
        final Object $signUrl = this.getSignUrl();
        result = result * PRIME + ($signUrl == null ? 43 : $signUrl.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SkillExamAbandonDto(shId=" + this.getShId() + ", paperId=" + this.getPaperId() + ", signUserId=" + this.getSignUserId() + ", signUrl=" + this.getSignUrl() + ")";
    }
}
