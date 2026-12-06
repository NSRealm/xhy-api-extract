package com.shy.db.dto;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.TenantShIdBody;
import java.util.List;

/**
 * 职业技能认定-秘书处修改大题页评分
 */
public class SkillExamScoreModifyDto implements TenantShIdBody {
    private Integer shId;
    private Long paperId;
    private Long examUserId;
    private Long pageId;
    private List<FormFieldBo> answers;

    public SkillExamScoreModifyDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getPaperId() {
        return this.paperId;
    }

    public Long getExamUserId() {
        return this.examUserId;
    }

    public Long getPageId() {
        return this.pageId;
    }

    public List<FormFieldBo> getAnswers() {
        return this.answers;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setPaperId(final Long paperId) {
        this.paperId = paperId;
    }

    public void setExamUserId(final Long examUserId) {
        this.examUserId = examUserId;
    }

    public void setPageId(final Long pageId) {
        this.pageId = pageId;
    }

    public void setAnswers(final List<FormFieldBo> answers) {
        this.answers = answers;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SkillExamScoreModifyDto)) return false;
        final SkillExamScoreModifyDto other = (SkillExamScoreModifyDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$paperId = this.getPaperId();
        final Object other$paperId = other.getPaperId();
        if (this$paperId == null ? other$paperId != null : !this$paperId.equals(other$paperId)) return false;
        final Object this$examUserId = this.getExamUserId();
        final Object other$examUserId = other.getExamUserId();
        if (this$examUserId == null ? other$examUserId != null : !this$examUserId.equals(other$examUserId)) return false;
        final Object this$pageId = this.getPageId();
        final Object other$pageId = other.getPageId();
        if (this$pageId == null ? other$pageId != null : !this$pageId.equals(other$pageId)) return false;
        final Object this$answers = this.getAnswers();
        final Object other$answers = other.getAnswers();
        if (this$answers == null ? other$answers != null : !this$answers.equals(other$answers)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SkillExamScoreModifyDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $paperId = this.getPaperId();
        result = result * PRIME + ($paperId == null ? 43 : $paperId.hashCode());
        final Object $examUserId = this.getExamUserId();
        result = result * PRIME + ($examUserId == null ? 43 : $examUserId.hashCode());
        final Object $pageId = this.getPageId();
        result = result * PRIME + ($pageId == null ? 43 : $pageId.hashCode());
        final Object $answers = this.getAnswers();
        result = result * PRIME + ($answers == null ? 43 : $answers.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SkillExamScoreModifyDto(shId=" + this.getShId() + ", paperId=" + this.getPaperId() + ", examUserId=" + this.getExamUserId() + ", pageId=" + this.getPageId() + ", answers=" + this.getAnswers() + ")";
    }
}
