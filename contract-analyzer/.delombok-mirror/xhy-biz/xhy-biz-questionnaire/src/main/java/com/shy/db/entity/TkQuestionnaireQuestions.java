package com.shy.db.entity;

import com.shy.common.dto.TenantShIdBody;
import com.shy.common.itfc.HasSort;
import com.shy.common.util.Valid;
import com.shy.db.bo.AnswerItemBo;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Table(name = "`zp_questionnaire_questions`")
public class TkQuestionnaireQuestions implements Serializable, HasSort<Integer>, TenantShIdBody {
    /**
     * 主键
     */
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @NotNull(groups = Valid.Update.class, message = "id can\'t be null!")
    private Integer id;
    /**
     * 商会id
     */
    @Column(name = "`sh_id`")
    @NotNull(groups = Valid.Create.class, message = "shId can\'t be null!")
    private Integer shId;
    @Column(name = "`sort_order`")
    private Integer sortOrder;
    /**
     * 问卷调查id
     */
    @Column(name = "`questionnaire_id`")
    @NotNull(groups = Valid.Create.class, message = "questionnaireId can\'t be null!")
    private Integer questionnaireId;
    /**
     * 问题名
     */
    @Column(name = "`question_title`")
    @NotBlank(groups = Valid.Create.class, message = "questionTitle can\'t be null!")
    private String questionTitle;
    /**
     * 题目详细内容
     */
    @Column(name = "`question_content`")
    private String questionContent;
    /**
     * 题干图片
     */
    @Column(name = "`thumb_img`")
    private String thumbImg;
    /**
     * 父级标题
     */
    @Column(name = "`parent_title`")
    private String parentTitle;
    /**
     * 正确答案。指向option表，多个id逗号拼接
     */
    @Column(name = "`correct_options`")
    private String correctOptions;
    @Column(name = "`analysis`")
    private String analysis;
    @Column(name = "`keywords`")
    private String keywords;
    /**
     * 0表示可全选，n表示可以选n个,-2表示输入题
     */
    @Column(name = "`question_type`")
    @NotNull(groups = Valid.Create.class, message = "questionType can\'t be null!")
    private Integer questionType;
    /**
     * 答案数量 填空题的空数
     */
    @Column(name = "`answer_num`")
    private Integer answerNum;
    /**
     * 多选最少选择几个选项
     */
    @Column(name = "`min_select_num`")
    private Integer minSelectNum;
    @Column(name = "`sample_file_url`")
    private String sampleFileUrl;
    /**
     * 是否必填 0-非必填 1-必填
     */
    @Column(name = "is_required")
    private Byte isRequired;
    /**
     * 是否软删除1表示删除
     */
    @Column(name = "`deleted`")
    private Integer deleted;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    /**
     * 题目出的是否有问题 由用户反馈
     */
    @Column(name = "`is_problem`")
    private Boolean isProblem;
    //答题数量
    @Transient
    private Integer answerCount;
    //正确数量
    @Transient
    private Integer rightCount;
    @Transient
    private Integer questionId;
    @Transient
    private String selectOption;
    @Transient
    private String otherOption;
    @Transient
    private Double score;
    @Transient
    private Double fullScore;
    @Transient
    private Integer examinationSort;
    /**
     * 兼容小程序
     */
    @Transient
    private List<TkQuestionnaireOptions> list;

    public boolean isSelectQuestion() {
        return questionType == null || questionType == 0 || questionType == 1 || questionType == 6;
    }

    private static final long serialVersionUID = 1L;

    public TkQuestionnaireQuestions() {
    }

    /**
     * 主键
     */
    public Integer getId() {
        return this.id;
    }

    /**
     * 商会id
     */
    public Integer getShId() {
        return this.shId;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    /**
     * 问卷调查id
     */
    public Integer getQuestionnaireId() {
        return this.questionnaireId;
    }

    /**
     * 问题名
     */
    public String getQuestionTitle() {
        return this.questionTitle;
    }

    /**
     * 题目详细内容
     */
    public String getQuestionContent() {
        return this.questionContent;
    }

    /**
     * 题干图片
     */
    public String getThumbImg() {
        return this.thumbImg;
    }

    /**
     * 父级标题
     */
    public String getParentTitle() {
        return this.parentTitle;
    }

    /**
     * 正确答案。指向option表，多个id逗号拼接
     */
    public String getCorrectOptions() {
        return this.correctOptions;
    }

    public String getAnalysis() {
        return this.analysis;
    }

    public String getKeywords() {
        return this.keywords;
    }

    /**
     * 0表示可全选，n表示可以选n个,-2表示输入题
     */
    public Integer getQuestionType() {
        return this.questionType;
    }

    /**
     * 答案数量 填空题的空数
     */
    public Integer getAnswerNum() {
        return this.answerNum;
    }

    /**
     * 多选最少选择几个选项
     */
    public Integer getMinSelectNum() {
        return this.minSelectNum;
    }

    public String getSampleFileUrl() {
        return this.sampleFileUrl;
    }

    /**
     * 是否必填 0-非必填 1-必填
     */
    public Byte getIsRequired() {
        return this.isRequired;
    }

    /**
     * 是否软删除1表示删除
     */
    public Integer getDeleted() {
        return this.deleted;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 题目出的是否有问题 由用户反馈
     */
    public Boolean getIsProblem() {
        return this.isProblem;
    }

    public Integer getAnswerCount() {
        return this.answerCount;
    }

    public Integer getRightCount() {
        return this.rightCount;
    }

    public Integer getQuestionId() {
        return this.questionId;
    }

    public String getSelectOption() {
        return this.selectOption;
    }

    public String getOtherOption() {
        return this.otherOption;
    }

    public Double getScore() {
        return this.score;
    }

    public Double getFullScore() {
        return this.fullScore;
    }

    public Integer getExaminationSort() {
        return this.examinationSort;
    }

    /**
     * 兼容小程序
     */
    public List<TkQuestionnaireOptions> getList() {
        return this.list;
    }

    /**
     * 主键
     */
    public void setId(final Integer id) {
        this.id = id;
    }

    /**
     * 商会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * 问卷调查id
     */
    public void setQuestionnaireId(final Integer questionnaireId) {
        this.questionnaireId = questionnaireId;
    }

    /**
     * 问题名
     */
    public void setQuestionTitle(final String questionTitle) {
        this.questionTitle = questionTitle;
    }

    /**
     * 题目详细内容
     */
    public void setQuestionContent(final String questionContent) {
        this.questionContent = questionContent;
    }

    /**
     * 题干图片
     */
    public void setThumbImg(final String thumbImg) {
        this.thumbImg = thumbImg;
    }

    /**
     * 父级标题
     */
    public void setParentTitle(final String parentTitle) {
        this.parentTitle = parentTitle;
    }

    /**
     * 正确答案。指向option表，多个id逗号拼接
     */
    public void setCorrectOptions(final String correctOptions) {
        this.correctOptions = correctOptions;
    }

    public void setAnalysis(final String analysis) {
        this.analysis = analysis;
    }

    public void setKeywords(final String keywords) {
        this.keywords = keywords;
    }

    /**
     * 0表示可全选，n表示可以选n个,-2表示输入题
     */
    public void setQuestionType(final Integer questionType) {
        this.questionType = questionType;
    }

    /**
     * 答案数量 填空题的空数
     */
    public void setAnswerNum(final Integer answerNum) {
        this.answerNum = answerNum;
    }

    /**
     * 多选最少选择几个选项
     */
    public void setMinSelectNum(final Integer minSelectNum) {
        this.minSelectNum = minSelectNum;
    }

    public void setSampleFileUrl(final String sampleFileUrl) {
        this.sampleFileUrl = sampleFileUrl;
    }

    /**
     * 是否必填 0-非必填 1-必填
     */
    public void setIsRequired(final Byte isRequired) {
        this.isRequired = isRequired;
    }

    /**
     * 是否软删除1表示删除
     */
    public void setDeleted(final Integer deleted) {
        this.deleted = deleted;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 题目出的是否有问题 由用户反馈
     */
    public void setIsProblem(final Boolean isProblem) {
        this.isProblem = isProblem;
    }

    public void setAnswerCount(final Integer answerCount) {
        this.answerCount = answerCount;
    }

    public void setRightCount(final Integer rightCount) {
        this.rightCount = rightCount;
    }

    public void setQuestionId(final Integer questionId) {
        this.questionId = questionId;
    }

    public void setSelectOption(final String selectOption) {
        this.selectOption = selectOption;
    }

    public void setOtherOption(final String otherOption) {
        this.otherOption = otherOption;
    }

    public void setScore(final Double score) {
        this.score = score;
    }

    public void setFullScore(final Double fullScore) {
        this.fullScore = fullScore;
    }

    public void setExaminationSort(final Integer examinationSort) {
        this.examinationSort = examinationSort;
    }

    /**
     * 兼容小程序
     */
    public void setList(final List<TkQuestionnaireOptions> list) {
        this.list = list;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof TkQuestionnaireQuestions)) return false;
        final TkQuestionnaireQuestions other = (TkQuestionnaireQuestions) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$questionnaireId = this.getQuestionnaireId();
        final Object other$questionnaireId = other.getQuestionnaireId();
        if (this$questionnaireId == null ? other$questionnaireId != null : !this$questionnaireId.equals(other$questionnaireId)) return false;
        final Object this$questionType = this.getQuestionType();
        final Object other$questionType = other.getQuestionType();
        if (this$questionType == null ? other$questionType != null : !this$questionType.equals(other$questionType)) return false;
        final Object this$answerNum = this.getAnswerNum();
        final Object other$answerNum = other.getAnswerNum();
        if (this$answerNum == null ? other$answerNum != null : !this$answerNum.equals(other$answerNum)) return false;
        final Object this$minSelectNum = this.getMinSelectNum();
        final Object other$minSelectNum = other.getMinSelectNum();
        if (this$minSelectNum == null ? other$minSelectNum != null : !this$minSelectNum.equals(other$minSelectNum)) return false;
        final Object this$isRequired = this.getIsRequired();
        final Object other$isRequired = other.getIsRequired();
        if (this$isRequired == null ? other$isRequired != null : !this$isRequired.equals(other$isRequired)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$isProblem = this.getIsProblem();
        final Object other$isProblem = other.getIsProblem();
        if (this$isProblem == null ? other$isProblem != null : !this$isProblem.equals(other$isProblem)) return false;
        final Object this$answerCount = this.getAnswerCount();
        final Object other$answerCount = other.getAnswerCount();
        if (this$answerCount == null ? other$answerCount != null : !this$answerCount.equals(other$answerCount)) return false;
        final Object this$rightCount = this.getRightCount();
        final Object other$rightCount = other.getRightCount();
        if (this$rightCount == null ? other$rightCount != null : !this$rightCount.equals(other$rightCount)) return false;
        final Object this$questionId = this.getQuestionId();
        final Object other$questionId = other.getQuestionId();
        if (this$questionId == null ? other$questionId != null : !this$questionId.equals(other$questionId)) return false;
        final Object this$score = this.getScore();
        final Object other$score = other.getScore();
        if (this$score == null ? other$score != null : !this$score.equals(other$score)) return false;
        final Object this$fullScore = this.getFullScore();
        final Object other$fullScore = other.getFullScore();
        if (this$fullScore == null ? other$fullScore != null : !this$fullScore.equals(other$fullScore)) return false;
        final Object this$examinationSort = this.getExaminationSort();
        final Object other$examinationSort = other.getExaminationSort();
        if (this$examinationSort == null ? other$examinationSort != null : !this$examinationSort.equals(other$examinationSort)) return false;
        final Object this$questionTitle = this.getQuestionTitle();
        final Object other$questionTitle = other.getQuestionTitle();
        if (this$questionTitle == null ? other$questionTitle != null : !this$questionTitle.equals(other$questionTitle)) return false;
        final Object this$questionContent = this.getQuestionContent();
        final Object other$questionContent = other.getQuestionContent();
        if (this$questionContent == null ? other$questionContent != null : !this$questionContent.equals(other$questionContent)) return false;
        final Object this$thumbImg = this.getThumbImg();
        final Object other$thumbImg = other.getThumbImg();
        if (this$thumbImg == null ? other$thumbImg != null : !this$thumbImg.equals(other$thumbImg)) return false;
        final Object this$parentTitle = this.getParentTitle();
        final Object other$parentTitle = other.getParentTitle();
        if (this$parentTitle == null ? other$parentTitle != null : !this$parentTitle.equals(other$parentTitle)) return false;
        final Object this$correctOptions = this.getCorrectOptions();
        final Object other$correctOptions = other.getCorrectOptions();
        if (this$correctOptions == null ? other$correctOptions != null : !this$correctOptions.equals(other$correctOptions)) return false;
        final Object this$analysis = this.getAnalysis();
        final Object other$analysis = other.getAnalysis();
        if (this$analysis == null ? other$analysis != null : !this$analysis.equals(other$analysis)) return false;
        final Object this$keywords = this.getKeywords();
        final Object other$keywords = other.getKeywords();
        if (this$keywords == null ? other$keywords != null : !this$keywords.equals(other$keywords)) return false;
        final Object this$sampleFileUrl = this.getSampleFileUrl();
        final Object other$sampleFileUrl = other.getSampleFileUrl();
        if (this$sampleFileUrl == null ? other$sampleFileUrl != null : !this$sampleFileUrl.equals(other$sampleFileUrl)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$selectOption = this.getSelectOption();
        final Object other$selectOption = other.getSelectOption();
        if (this$selectOption == null ? other$selectOption != null : !this$selectOption.equals(other$selectOption)) return false;
        final Object this$otherOption = this.getOtherOption();
        final Object other$otherOption = other.getOtherOption();
        if (this$otherOption == null ? other$otherOption != null : !this$otherOption.equals(other$otherOption)) return false;
        final Object this$list = this.getList();
        final Object other$list = other.getList();
        if (this$list == null ? other$list != null : !this$list.equals(other$list)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof TkQuestionnaireQuestions;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $questionnaireId = this.getQuestionnaireId();
        result = result * PRIME + ($questionnaireId == null ? 43 : $questionnaireId.hashCode());
        final Object $questionType = this.getQuestionType();
        result = result * PRIME + ($questionType == null ? 43 : $questionType.hashCode());
        final Object $answerNum = this.getAnswerNum();
        result = result * PRIME + ($answerNum == null ? 43 : $answerNum.hashCode());
        final Object $minSelectNum = this.getMinSelectNum();
        result = result * PRIME + ($minSelectNum == null ? 43 : $minSelectNum.hashCode());
        final Object $isRequired = this.getIsRequired();
        result = result * PRIME + ($isRequired == null ? 43 : $isRequired.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $isProblem = this.getIsProblem();
        result = result * PRIME + ($isProblem == null ? 43 : $isProblem.hashCode());
        final Object $answerCount = this.getAnswerCount();
        result = result * PRIME + ($answerCount == null ? 43 : $answerCount.hashCode());
        final Object $rightCount = this.getRightCount();
        result = result * PRIME + ($rightCount == null ? 43 : $rightCount.hashCode());
        final Object $questionId = this.getQuestionId();
        result = result * PRIME + ($questionId == null ? 43 : $questionId.hashCode());
        final Object $score = this.getScore();
        result = result * PRIME + ($score == null ? 43 : $score.hashCode());
        final Object $fullScore = this.getFullScore();
        result = result * PRIME + ($fullScore == null ? 43 : $fullScore.hashCode());
        final Object $examinationSort = this.getExaminationSort();
        result = result * PRIME + ($examinationSort == null ? 43 : $examinationSort.hashCode());
        final Object $questionTitle = this.getQuestionTitle();
        result = result * PRIME + ($questionTitle == null ? 43 : $questionTitle.hashCode());
        final Object $questionContent = this.getQuestionContent();
        result = result * PRIME + ($questionContent == null ? 43 : $questionContent.hashCode());
        final Object $thumbImg = this.getThumbImg();
        result = result * PRIME + ($thumbImg == null ? 43 : $thumbImg.hashCode());
        final Object $parentTitle = this.getParentTitle();
        result = result * PRIME + ($parentTitle == null ? 43 : $parentTitle.hashCode());
        final Object $correctOptions = this.getCorrectOptions();
        result = result * PRIME + ($correctOptions == null ? 43 : $correctOptions.hashCode());
        final Object $analysis = this.getAnalysis();
        result = result * PRIME + ($analysis == null ? 43 : $analysis.hashCode());
        final Object $keywords = this.getKeywords();
        result = result * PRIME + ($keywords == null ? 43 : $keywords.hashCode());
        final Object $sampleFileUrl = this.getSampleFileUrl();
        result = result * PRIME + ($sampleFileUrl == null ? 43 : $sampleFileUrl.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $selectOption = this.getSelectOption();
        result = result * PRIME + ($selectOption == null ? 43 : $selectOption.hashCode());
        final Object $otherOption = this.getOtherOption();
        result = result * PRIME + ($otherOption == null ? 43 : $otherOption.hashCode());
        final Object $list = this.getList();
        result = result * PRIME + ($list == null ? 43 : $list.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "TkQuestionnaireQuestions(id=" + this.getId() + ", shId=" + this.getShId() + ", sortOrder=" + this.getSortOrder() + ", questionnaireId=" + this.getQuestionnaireId() + ", questionTitle=" + this.getQuestionTitle() + ", questionContent=" + this.getQuestionContent() + ", thumbImg=" + this.getThumbImg() + ", parentTitle=" + this.getParentTitle() + ", correctOptions=" + this.getCorrectOptions() + ", analysis=" + this.getAnalysis() + ", keywords=" + this.getKeywords() + ", questionType=" + this.getQuestionType() + ", answerNum=" + this.getAnswerNum() + ", minSelectNum=" + this.getMinSelectNum() + ", sampleFileUrl=" + this.getSampleFileUrl() + ", isRequired=" + this.getIsRequired() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", isProblem=" + this.getIsProblem() + ", answerCount=" + this.getAnswerCount() + ", rightCount=" + this.getRightCount() + ", questionId=" + this.getQuestionId() + ", selectOption=" + this.getSelectOption() + ", otherOption=" + this.getOtherOption() + ", score=" + this.getScore() + ", fullScore=" + this.getFullScore() + ", examinationSort=" + this.getExaminationSort() + ", list=" + this.getList() + ")";
    }
}
