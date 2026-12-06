package com.shy.common.vo;

import com.shy.common.bo.FormAnswerItem;
import java.util.List;

/**
 * @author lxl
 * @Description 证书字段答案jsonVO
 * @createTime 2023年11月28日 09:45:00
 */
public class CertAnswerVo {
    private Long permitId;
    private Long levelId;
    private String answer;
    /**
     * 保留多选字段的完整答案项，避免审核快照把多张图片压成一个字符串。
     */
    private List<FormAnswerItem> answerItems;

    public CertAnswerVo() {
    }

    public Long getPermitId() {
        return this.permitId;
    }

    public Long getLevelId() {
        return this.levelId;
    }

    public String getAnswer() {
        return this.answer;
    }

    /**
     * 保留多选字段的完整答案项，避免审核快照把多张图片压成一个字符串。
     */
    public List<FormAnswerItem> getAnswerItems() {
        return this.answerItems;
    }

    public void setPermitId(final Long permitId) {
        this.permitId = permitId;
    }

    public void setLevelId(final Long levelId) {
        this.levelId = levelId;
    }

    public void setAnswer(final String answer) {
        this.answer = answer;
    }

    /**
     * 保留多选字段的完整答案项，避免审核快照把多张图片压成一个字符串。
     */
    public void setAnswerItems(final List<FormAnswerItem> answerItems) {
        this.answerItems = answerItems;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CertAnswerVo)) return false;
        final CertAnswerVo other = (CertAnswerVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$permitId = this.getPermitId();
        final Object other$permitId = other.getPermitId();
        if (this$permitId == null ? other$permitId != null : !this$permitId.equals(other$permitId)) return false;
        final Object this$levelId = this.getLevelId();
        final Object other$levelId = other.getLevelId();
        if (this$levelId == null ? other$levelId != null : !this$levelId.equals(other$levelId)) return false;
        final Object this$answer = this.getAnswer();
        final Object other$answer = other.getAnswer();
        if (this$answer == null ? other$answer != null : !this$answer.equals(other$answer)) return false;
        final Object this$answerItems = this.getAnswerItems();
        final Object other$answerItems = other.getAnswerItems();
        if (this$answerItems == null ? other$answerItems != null : !this$answerItems.equals(other$answerItems)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CertAnswerVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $permitId = this.getPermitId();
        result = result * PRIME + ($permitId == null ? 43 : $permitId.hashCode());
        final Object $levelId = this.getLevelId();
        result = result * PRIME + ($levelId == null ? 43 : $levelId.hashCode());
        final Object $answer = this.getAnswer();
        result = result * PRIME + ($answer == null ? 43 : $answer.hashCode());
        final Object $answerItems = this.getAnswerItems();
        result = result * PRIME + ($answerItems == null ? 43 : $answerItems.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CertAnswerVo(permitId=" + this.getPermitId() + ", levelId=" + this.getLevelId() + ", answer=" + this.getAnswer() + ", answerItems=" + this.getAnswerItems() + ")";
    }
}
