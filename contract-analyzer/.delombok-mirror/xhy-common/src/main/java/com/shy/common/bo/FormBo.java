package com.shy.common.bo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.shy.common.dto.ScoreCategoryEmptyCorrectConfig;
import com.shy.common.util.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @Description 表单信息
 * @createTime 2024年12月25日 11:51:00
 */
public class FormBo {
    @NotNull(groups = Valid.Create.class, message = "shId不能为空!")
    private Integer shId;
    private Integer pageShowStyle;
    @NotBlank(groups = Valid.Create.class, message = "表单标题不能为空!")
    private String title;
    /**
     * 表单用途 1动态表单 2流程表单
     */
    private Integer useTo;
    private Long formId;
    private Long userId;
    private Long recordId;
    private Double score;
    @JsonIgnore
    private String auditResultType;
    @JsonIgnore
    private String remark;
    @JsonIgnore
    private String signUrl;
    /**
     * 专家评审空项修正配置，key 为 scoreCategoryId
     */
    @JsonIgnore
    private Map<Long, ScoreCategoryEmptyCorrectConfig> scoreCategoryEmptyCorrectMap;
    private List<FormPageBo> pageAnswers;

    public FormBo(List<FormPageBo> pageAnswers, Long formId, Long recordId, Long userId) {
        this.formId = formId;
        this.userId = userId;
        this.recordId = recordId;
        this.pageAnswers = pageAnswers;
    }

    public Double getScore() {
        return score == null ? 0 : score;
    }

    public FormResult toResult() {
        FormResult result = new FormResult();
        result.setScore(getScore());
        result.setRemark(getRemark());
        result.setAuditResultType(getAuditResultType());
        result.setSignUrl(getSignUrl());
        result.setPageAnswers(pageAnswers);
        return result;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getPageShowStyle() {
        return this.pageShowStyle;
    }

    public String getTitle() {
        return this.title;
    }

    /**
     * 表单用途 1动态表单 2流程表单
     */
    public Integer getUseTo() {
        return this.useTo;
    }

    public Long getFormId() {
        return this.formId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Long getRecordId() {
        return this.recordId;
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

    /**
     * 专家评审空项修正配置，key 为 scoreCategoryId
     */
    public Map<Long, ScoreCategoryEmptyCorrectConfig> getScoreCategoryEmptyCorrectMap() {
        return this.scoreCategoryEmptyCorrectMap;
    }

    public List<FormPageBo> getPageAnswers() {
        return this.pageAnswers;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setPageShowStyle(final Integer pageShowStyle) {
        this.pageShowStyle = pageShowStyle;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 表单用途 1动态表单 2流程表单
     */
    public void setUseTo(final Integer useTo) {
        this.useTo = useTo;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setRecordId(final Long recordId) {
        this.recordId = recordId;
    }

    public void setScore(final Double score) {
        this.score = score;
    }

    @JsonIgnore
    public void setAuditResultType(final String auditResultType) {
        this.auditResultType = auditResultType;
    }

    @JsonIgnore
    public void setRemark(final String remark) {
        this.remark = remark;
    }

    @JsonIgnore
    public void setSignUrl(final String signUrl) {
        this.signUrl = signUrl;
    }

    /**
     * 专家评审空项修正配置，key 为 scoreCategoryId
     */
    @JsonIgnore
    public void setScoreCategoryEmptyCorrectMap(final Map<Long, ScoreCategoryEmptyCorrectConfig> scoreCategoryEmptyCorrectMap) {
        this.scoreCategoryEmptyCorrectMap = scoreCategoryEmptyCorrectMap;
    }

    public void setPageAnswers(final List<FormPageBo> pageAnswers) {
        this.pageAnswers = pageAnswers;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof FormBo)) return false;
        final FormBo other = (FormBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$pageShowStyle = this.getPageShowStyle();
        final Object other$pageShowStyle = other.getPageShowStyle();
        if (this$pageShowStyle == null ? other$pageShowStyle != null : !this$pageShowStyle.equals(other$pageShowStyle)) return false;
        final Object this$useTo = this.getUseTo();
        final Object other$useTo = other.getUseTo();
        if (this$useTo == null ? other$useTo != null : !this$useTo.equals(other$useTo)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$recordId = this.getRecordId();
        final Object other$recordId = other.getRecordId();
        if (this$recordId == null ? other$recordId != null : !this$recordId.equals(other$recordId)) return false;
        final Object this$score = this.getScore();
        final Object other$score = other.getScore();
        if (this$score == null ? other$score != null : !this$score.equals(other$score)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$auditResultType = this.getAuditResultType();
        final Object other$auditResultType = other.getAuditResultType();
        if (this$auditResultType == null ? other$auditResultType != null : !this$auditResultType.equals(other$auditResultType)) return false;
        final Object this$remark = this.getRemark();
        final Object other$remark = other.getRemark();
        if (this$remark == null ? other$remark != null : !this$remark.equals(other$remark)) return false;
        final Object this$signUrl = this.getSignUrl();
        final Object other$signUrl = other.getSignUrl();
        if (this$signUrl == null ? other$signUrl != null : !this$signUrl.equals(other$signUrl)) return false;
        final Object this$scoreCategoryEmptyCorrectMap = this.getScoreCategoryEmptyCorrectMap();
        final Object other$scoreCategoryEmptyCorrectMap = other.getScoreCategoryEmptyCorrectMap();
        if (this$scoreCategoryEmptyCorrectMap == null ? other$scoreCategoryEmptyCorrectMap != null : !this$scoreCategoryEmptyCorrectMap.equals(other$scoreCategoryEmptyCorrectMap)) return false;
        final Object this$pageAnswers = this.getPageAnswers();
        final Object other$pageAnswers = other.getPageAnswers();
        if (this$pageAnswers == null ? other$pageAnswers != null : !this$pageAnswers.equals(other$pageAnswers)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof FormBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $pageShowStyle = this.getPageShowStyle();
        result = result * PRIME + ($pageShowStyle == null ? 43 : $pageShowStyle.hashCode());
        final Object $useTo = this.getUseTo();
        result = result * PRIME + ($useTo == null ? 43 : $useTo.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $recordId = this.getRecordId();
        result = result * PRIME + ($recordId == null ? 43 : $recordId.hashCode());
        final Object $score = this.getScore();
        result = result * PRIME + ($score == null ? 43 : $score.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $auditResultType = this.getAuditResultType();
        result = result * PRIME + ($auditResultType == null ? 43 : $auditResultType.hashCode());
        final Object $remark = this.getRemark();
        result = result * PRIME + ($remark == null ? 43 : $remark.hashCode());
        final Object $signUrl = this.getSignUrl();
        result = result * PRIME + ($signUrl == null ? 43 : $signUrl.hashCode());
        final Object $scoreCategoryEmptyCorrectMap = this.getScoreCategoryEmptyCorrectMap();
        result = result * PRIME + ($scoreCategoryEmptyCorrectMap == null ? 43 : $scoreCategoryEmptyCorrectMap.hashCode());
        final Object $pageAnswers = this.getPageAnswers();
        result = result * PRIME + ($pageAnswers == null ? 43 : $pageAnswers.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "FormBo(shId=" + this.getShId() + ", pageShowStyle=" + this.getPageShowStyle() + ", title=" + this.getTitle() + ", useTo=" + this.getUseTo() + ", formId=" + this.getFormId() + ", userId=" + this.getUserId() + ", recordId=" + this.getRecordId() + ", score=" + this.getScore() + ", auditResultType=" + this.getAuditResultType() + ", remark=" + this.getRemark() + ", signUrl=" + this.getSignUrl() + ", scoreCategoryEmptyCorrectMap=" + this.getScoreCategoryEmptyCorrectMap() + ", pageAnswers=" + this.getPageAnswers() + ")";
    }

    public FormBo() {
    }
}
