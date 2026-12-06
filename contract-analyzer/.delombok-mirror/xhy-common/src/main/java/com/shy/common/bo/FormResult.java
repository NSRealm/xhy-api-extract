package com.shy.common.bo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.shy.common.dto.ScoreCategoryEmptyCorrectConfig;
import com.shy.common.util.Valid;
import lombok.NoArgsConstructor;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @Description 表单信息
 * @createTime 2024年12月25日 11:51:00
 */
public class FormResult {
    /**
     * 表单用途 1动态表单 2流程表单
     */
    private Double score;
    private String auditResultType;
    private String remark;
    private String signUrl;
    private List<FormPageBo> pageAnswers;

    public Double getScore() {
        return score == null ? 0 : score;
    }

    public FormResult() {
    }

    public String getAuditResultType() {
        return this.auditResultType;
    }

    public String getRemark() {
        return this.remark;
    }

    public String getSignUrl() {
        return this.signUrl;
    }

    public List<FormPageBo> getPageAnswers() {
        return this.pageAnswers;
    }

    /**
     * 表单用途 1动态表单 2流程表单
     */
    public void setScore(final Double score) {
        this.score = score;
    }

    public void setAuditResultType(final String auditResultType) {
        this.auditResultType = auditResultType;
    }

    public void setRemark(final String remark) {
        this.remark = remark;
    }

    public void setSignUrl(final String signUrl) {
        this.signUrl = signUrl;
    }

    public void setPageAnswers(final List<FormPageBo> pageAnswers) {
        this.pageAnswers = pageAnswers;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof FormResult)) return false;
        final FormResult other = (FormResult) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$score = this.getScore();
        final Object other$score = other.getScore();
        if (this$score == null ? other$score != null : !this$score.equals(other$score)) return false;
        final Object this$auditResultType = this.getAuditResultType();
        final Object other$auditResultType = other.getAuditResultType();
        if (this$auditResultType == null ? other$auditResultType != null : !this$auditResultType.equals(other$auditResultType)) return false;
        final Object this$remark = this.getRemark();
        final Object other$remark = other.getRemark();
        if (this$remark == null ? other$remark != null : !this$remark.equals(other$remark)) return false;
        final Object this$signUrl = this.getSignUrl();
        final Object other$signUrl = other.getSignUrl();
        if (this$signUrl == null ? other$signUrl != null : !this$signUrl.equals(other$signUrl)) return false;
        final Object this$pageAnswers = this.getPageAnswers();
        final Object other$pageAnswers = other.getPageAnswers();
        if (this$pageAnswers == null ? other$pageAnswers != null : !this$pageAnswers.equals(other$pageAnswers)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof FormResult;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $score = this.getScore();
        result = result * PRIME + ($score == null ? 43 : $score.hashCode());
        final Object $auditResultType = this.getAuditResultType();
        result = result * PRIME + ($auditResultType == null ? 43 : $auditResultType.hashCode());
        final Object $remark = this.getRemark();
        result = result * PRIME + ($remark == null ? 43 : $remark.hashCode());
        final Object $signUrl = this.getSignUrl();
        result = result * PRIME + ($signUrl == null ? 43 : $signUrl.hashCode());
        final Object $pageAnswers = this.getPageAnswers();
        result = result * PRIME + ($pageAnswers == null ? 43 : $pageAnswers.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "FormResult(score=" + this.getScore() + ", auditResultType=" + this.getAuditResultType() + ", remark=" + this.getRemark() + ", signUrl=" + this.getSignUrl() + ", pageAnswers=" + this.getPageAnswers() + ")";
    }
}
