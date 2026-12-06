package com.shy.common.bo;

import com.shy.common.util.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * tab页答案业务类
 * 对应表单某一页的所有答案/字段
 */
public class FormPageBo implements Serializable {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(FormPageBo.class);
    /**
     * 入参时为pageId
     * 出参时为answerId
     */
    private Long id;
    /**
     * 商会id
     */
    @NotNull(groups = Valid.Create.class, message = "shId不能为空!")
    private Integer shId;
    /**
     * 关联主体的id
     */
    @NotNull(groups = Valid.Create.class, message = "formId不能为空!")
    private Long formId;
    /**
     * 项目申报用 tab类型，对应SubjectEnum枚举
     */
    private Integer flag;
    /**
     * 该页的tab名称
     */
    @NotBlank(groups = Valid.Create.class, message = "页名称不能为空!")
    private String pageName;
    /**
     * 此表单 tab页 是否能提交多份
     */
    private Boolean multiAble;
    /**
     * 排序号
     */
    private Integer sortOrder;
    /**
     * 创建时间
     */
    private Date createTime;
    /**
     * 更新时间
     */
    private Date updateTime;
    /**
     * 逻辑删除
     */
    private Boolean deleted;
    private Long recordId;
    private String docTemplate;
    /**
     * 此页是否必须提交
     */
    private Boolean required;
    private Double scoreLimit;
    /**
     * 页得分下限（打分表单）
     */
    private Double scoreMin;
    private Long nodeId;
    /**
     * 展现形式  1 常规排列 2 table形式 如果选择table形式的前置条件有2个
     * （i 页开启了提交多份，且页内没有子表单类型的字段 ii页内全为子表单类型，且子表单题目全部一致）
     */
    private Integer showType;
    /**
     * tab页答案数据
     * 没有答案时返回字段数据
     */
    private List<PageFieldBo> pageFieldAnswers;
    /**
     * 是否固定，固定tab无法删除
     */
    private Boolean fixed;
    /**
     * 是否根据类型分页
     */
    private Boolean splitByType;
    /**
     * 关联的上级页id
     */
    private Long refPageId;
    /**
     * 得分类型
     */
    private Long scoreCategory;
    private double score;
    /**
     * 提交多份数量限制
     */
    private Integer multiLimit;

    public Double scoreLimitToCompare() {
        return scoreLimit == null || scoreLimit == 0 ? Double.MAX_VALUE : scoreLimit;
    }

    /**
     * 页得分下限：未配置或 null 时按 0（与 Bug7820 默认一致）
     */
    public Double scoreMinToCompare() {
        return scoreMin == null ? 0.0 : scoreMin;
    }

    /**
     * 将页字段得分之和裁剪到 [scoreMin, scoreLimit]
     */
    public Double clampPageScore(Double rawScore) {
        double score = rawScore == null ? 0.0 : rawScore;
        score = Math.max(score, scoreMinToCompare());
        score = Math.min(score, scoreLimitToCompare());
        return score;
    }

    public Boolean safeMultiAble() {
        return multiAble != null && multiAble;
    }

    public FormPageBo() {
    }

    /**
     * 入参时为pageId
     * 出参时为answerId
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 商会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 关联主体的id
     */
    public Long getFormId() {
        return this.formId;
    }

    /**
     * 项目申报用 tab类型，对应SubjectEnum枚举
     */
    public Integer getFlag() {
        return this.flag;
    }

    /**
     * 该页的tab名称
     */
    public String getPageName() {
        return this.pageName;
    }

    /**
     * 此表单 tab页 是否能提交多份
     */
    public Boolean getMultiAble() {
        return this.multiAble;
    }

    /**
     * 排序号
     */
    public Integer getSortOrder() {
        return this.sortOrder;
    }

    /**
     * 创建时间
     */
    public Date getCreateTime() {
        return this.createTime;
    }

    /**
     * 更新时间
     */
    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 逻辑删除
     */
    public Boolean getDeleted() {
        return this.deleted;
    }

    public Long getRecordId() {
        return this.recordId;
    }

    public String getDocTemplate() {
        return this.docTemplate;
    }

    /**
     * 此页是否必须提交
     */
    public Boolean getRequired() {
        return this.required;
    }

    public Double getScoreLimit() {
        return this.scoreLimit;
    }

    /**
     * 页得分下限（打分表单）
     */
    public Double getScoreMin() {
        return this.scoreMin;
    }

    public Long getNodeId() {
        return this.nodeId;
    }

    /**
     * 展现形式  1 常规排列 2 table形式 如果选择table形式的前置条件有2个
     * （i 页开启了提交多份，且页内没有子表单类型的字段 ii页内全为子表单类型，且子表单题目全部一致）
     */
    public Integer getShowType() {
        return this.showType;
    }

    /**
     * tab页答案数据
     * 没有答案时返回字段数据
     */
    public List<PageFieldBo> getPageFieldAnswers() {
        return this.pageFieldAnswers;
    }

    /**
     * 是否固定，固定tab无法删除
     */
    public Boolean getFixed() {
        return this.fixed;
    }

    /**
     * 是否根据类型分页
     */
    public Boolean getSplitByType() {
        return this.splitByType;
    }

    /**
     * 关联的上级页id
     */
    public Long getRefPageId() {
        return this.refPageId;
    }

    /**
     * 得分类型
     */
    public Long getScoreCategory() {
        return this.scoreCategory;
    }

    public double getScore() {
        return this.score;
    }

    /**
     * 提交多份数量限制
     */
    public Integer getMultiLimit() {
        return this.multiLimit;
    }

    /**
     * 入参时为pageId
     * 出参时为answerId
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 商会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 关联主体的id
     */
    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    /**
     * 项目申报用 tab类型，对应SubjectEnum枚举
     */
    public void setFlag(final Integer flag) {
        this.flag = flag;
    }

    /**
     * 该页的tab名称
     */
    public void setPageName(final String pageName) {
        this.pageName = pageName;
    }

    /**
     * 此表单 tab页 是否能提交多份
     */
    public void setMultiAble(final Boolean multiAble) {
        this.multiAble = multiAble;
    }

    /**
     * 排序号
     */
    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * 创建时间
     */
    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    /**
     * 更新时间
     */
    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 逻辑删除
     */
    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setRecordId(final Long recordId) {
        this.recordId = recordId;
    }

    public void setDocTemplate(final String docTemplate) {
        this.docTemplate = docTemplate;
    }

    /**
     * 此页是否必须提交
     */
    public void setRequired(final Boolean required) {
        this.required = required;
    }

    public void setScoreLimit(final Double scoreLimit) {
        this.scoreLimit = scoreLimit;
    }

    /**
     * 页得分下限（打分表单）
     */
    public void setScoreMin(final Double scoreMin) {
        this.scoreMin = scoreMin;
    }

    public void setNodeId(final Long nodeId) {
        this.nodeId = nodeId;
    }

    /**
     * 展现形式  1 常规排列 2 table形式 如果选择table形式的前置条件有2个
     * （i 页开启了提交多份，且页内没有子表单类型的字段 ii页内全为子表单类型，且子表单题目全部一致）
     */
    public void setShowType(final Integer showType) {
        this.showType = showType;
    }

    /**
     * tab页答案数据
     * 没有答案时返回字段数据
     */
    public void setPageFieldAnswers(final List<PageFieldBo> pageFieldAnswers) {
        this.pageFieldAnswers = pageFieldAnswers;
    }

    /**
     * 是否固定，固定tab无法删除
     */
    public void setFixed(final Boolean fixed) {
        this.fixed = fixed;
    }

    /**
     * 是否根据类型分页
     */
    public void setSplitByType(final Boolean splitByType) {
        this.splitByType = splitByType;
    }

    /**
     * 关联的上级页id
     */
    public void setRefPageId(final Long refPageId) {
        this.refPageId = refPageId;
    }

    /**
     * 得分类型
     */
    public void setScoreCategory(final Long scoreCategory) {
        this.scoreCategory = scoreCategory;
    }

    public void setScore(final double score) {
        this.score = score;
    }

    /**
     * 提交多份数量限制
     */
    public void setMultiLimit(final Integer multiLimit) {
        this.multiLimit = multiLimit;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof FormPageBo)) return false;
        final FormPageBo other = (FormPageBo) o;
        if (!other.canEqual((Object) this)) return false;
        if (Double.compare(this.getScore(), other.getScore()) != 0) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$flag = this.getFlag();
        final Object other$flag = other.getFlag();
        if (this$flag == null ? other$flag != null : !this$flag.equals(other$flag)) return false;
        final Object this$multiAble = this.getMultiAble();
        final Object other$multiAble = other.getMultiAble();
        if (this$multiAble == null ? other$multiAble != null : !this$multiAble.equals(other$multiAble)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$recordId = this.getRecordId();
        final Object other$recordId = other.getRecordId();
        if (this$recordId == null ? other$recordId != null : !this$recordId.equals(other$recordId)) return false;
        final Object this$required = this.getRequired();
        final Object other$required = other.getRequired();
        if (this$required == null ? other$required != null : !this$required.equals(other$required)) return false;
        final Object this$scoreLimit = this.getScoreLimit();
        final Object other$scoreLimit = other.getScoreLimit();
        if (this$scoreLimit == null ? other$scoreLimit != null : !this$scoreLimit.equals(other$scoreLimit)) return false;
        final Object this$scoreMin = this.getScoreMin();
        final Object other$scoreMin = other.getScoreMin();
        if (this$scoreMin == null ? other$scoreMin != null : !this$scoreMin.equals(other$scoreMin)) return false;
        final Object this$nodeId = this.getNodeId();
        final Object other$nodeId = other.getNodeId();
        if (this$nodeId == null ? other$nodeId != null : !this$nodeId.equals(other$nodeId)) return false;
        final Object this$showType = this.getShowType();
        final Object other$showType = other.getShowType();
        if (this$showType == null ? other$showType != null : !this$showType.equals(other$showType)) return false;
        final Object this$fixed = this.getFixed();
        final Object other$fixed = other.getFixed();
        if (this$fixed == null ? other$fixed != null : !this$fixed.equals(other$fixed)) return false;
        final Object this$splitByType = this.getSplitByType();
        final Object other$splitByType = other.getSplitByType();
        if (this$splitByType == null ? other$splitByType != null : !this$splitByType.equals(other$splitByType)) return false;
        final Object this$refPageId = this.getRefPageId();
        final Object other$refPageId = other.getRefPageId();
        if (this$refPageId == null ? other$refPageId != null : !this$refPageId.equals(other$refPageId)) return false;
        final Object this$scoreCategory = this.getScoreCategory();
        final Object other$scoreCategory = other.getScoreCategory();
        if (this$scoreCategory == null ? other$scoreCategory != null : !this$scoreCategory.equals(other$scoreCategory)) return false;
        final Object this$multiLimit = this.getMultiLimit();
        final Object other$multiLimit = other.getMultiLimit();
        if (this$multiLimit == null ? other$multiLimit != null : !this$multiLimit.equals(other$multiLimit)) return false;
        final Object this$pageName = this.getPageName();
        final Object other$pageName = other.getPageName();
        if (this$pageName == null ? other$pageName != null : !this$pageName.equals(other$pageName)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$docTemplate = this.getDocTemplate();
        final Object other$docTemplate = other.getDocTemplate();
        if (this$docTemplate == null ? other$docTemplate != null : !this$docTemplate.equals(other$docTemplate)) return false;
        final Object this$pageFieldAnswers = this.getPageFieldAnswers();
        final Object other$pageFieldAnswers = other.getPageFieldAnswers();
        if (this$pageFieldAnswers == null ? other$pageFieldAnswers != null : !this$pageFieldAnswers.equals(other$pageFieldAnswers)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof FormPageBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final long $score = Double.doubleToLongBits(this.getScore());
        result = result * PRIME + (int) ($score >>> 32 ^ $score);
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $flag = this.getFlag();
        result = result * PRIME + ($flag == null ? 43 : $flag.hashCode());
        final Object $multiAble = this.getMultiAble();
        result = result * PRIME + ($multiAble == null ? 43 : $multiAble.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $recordId = this.getRecordId();
        result = result * PRIME + ($recordId == null ? 43 : $recordId.hashCode());
        final Object $required = this.getRequired();
        result = result * PRIME + ($required == null ? 43 : $required.hashCode());
        final Object $scoreLimit = this.getScoreLimit();
        result = result * PRIME + ($scoreLimit == null ? 43 : $scoreLimit.hashCode());
        final Object $scoreMin = this.getScoreMin();
        result = result * PRIME + ($scoreMin == null ? 43 : $scoreMin.hashCode());
        final Object $nodeId = this.getNodeId();
        result = result * PRIME + ($nodeId == null ? 43 : $nodeId.hashCode());
        final Object $showType = this.getShowType();
        result = result * PRIME + ($showType == null ? 43 : $showType.hashCode());
        final Object $fixed = this.getFixed();
        result = result * PRIME + ($fixed == null ? 43 : $fixed.hashCode());
        final Object $splitByType = this.getSplitByType();
        result = result * PRIME + ($splitByType == null ? 43 : $splitByType.hashCode());
        final Object $refPageId = this.getRefPageId();
        result = result * PRIME + ($refPageId == null ? 43 : $refPageId.hashCode());
        final Object $scoreCategory = this.getScoreCategory();
        result = result * PRIME + ($scoreCategory == null ? 43 : $scoreCategory.hashCode());
        final Object $multiLimit = this.getMultiLimit();
        result = result * PRIME + ($multiLimit == null ? 43 : $multiLimit.hashCode());
        final Object $pageName = this.getPageName();
        result = result * PRIME + ($pageName == null ? 43 : $pageName.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $docTemplate = this.getDocTemplate();
        result = result * PRIME + ($docTemplate == null ? 43 : $docTemplate.hashCode());
        final Object $pageFieldAnswers = this.getPageFieldAnswers();
        result = result * PRIME + ($pageFieldAnswers == null ? 43 : $pageFieldAnswers.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "FormPageBo(id=" + this.getId() + ", shId=" + this.getShId() + ", formId=" + this.getFormId() + ", flag=" + this.getFlag() + ", pageName=" + this.getPageName() + ", multiAble=" + this.getMultiAble() + ", sortOrder=" + this.getSortOrder() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", recordId=" + this.getRecordId() + ", docTemplate=" + this.getDocTemplate() + ", required=" + this.getRequired() + ", scoreLimit=" + this.getScoreLimit() + ", scoreMin=" + this.getScoreMin() + ", nodeId=" + this.getNodeId() + ", showType=" + this.getShowType() + ", pageFieldAnswers=" + this.getPageFieldAnswers() + ", fixed=" + this.getFixed() + ", splitByType=" + this.getSplitByType() + ", refPageId=" + this.getRefPageId() + ", scoreCategory=" + this.getScoreCategory() + ", score=" + this.getScore() + ", multiLimit=" + this.getMultiLimit() + ")";
    }
}
