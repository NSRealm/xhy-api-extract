package com.shy.db.entity;

import com.shy.common.dto.TenantShIdBody;
import com.shy.common.util.Valid;
import com.shy.db.bo.ExamPaperSettingBo;
import com.shy.db.bo.ExamPaperTypeScoreBo;
import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 考试试卷：考试与题库之间的中间层。一份试卷固定一组题目，所有考生作答同一份题目。
 */
@Table(name = "`zp_exam_paper`")
public class ZpExamPaper implements Serializable, TenantShIdBody {
    @Id
    @Column(name = "`id`")
    @NotNull(groups = Valid.Update.class, message = "id can\'t be null!")
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`title`")
    @NotBlank(groups = Valid.Create.class, message = "title can\'t be null!")
    private String title;
    /**
     * 组卷方式 1随机抽取 2手动选题
     */
    @Column(name = "`compose_type`")
    private Integer composeType;
    @Column(name = "`full_credit`")
    private Integer fullCredit;
    @Column(name = "`pass_credit`")
    private Integer passCredit;
    /**
     * 来源题库id，多个逗号分隔
     */
    @Column(name = "`questionnaire_id`")
    private String questionnaireId;
    /**
     * 随机抽取方式：0 不限题库统一抽题，1 各题库分开抽题（仅 composeType=1 使用）
     */
    @Column(name = "`bank_mode`")
    private Integer bankMode;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    /**
     * 随机抽取的题型规则（仅接收前端参数 / 详情回显，不落库）
     */
    @Transient
    private List<ExamPaperSettingBo> settings;
    /**
     * 手动选题选中的题目id（接收前端参数）
     */
    @Transient
    private List<Integer> questionIds;
    /**
     * 手动选题按题型设置的分值（接收前端参数 / 详情回显）
     */
    @Transient
    private List<ExamPaperTypeScoreBo> typeScoreList;
    /**
     * 试卷固定题目（详情回显）
     */
    @Transient
    private List<ZpExamPaperQuestion> questionList;
    private static final long serialVersionUID = 1L;

    public ZpExamPaper() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public String getTitle() {
        return this.title;
    }

    /**
     * 组卷方式 1随机抽取 2手动选题
     */
    public Integer getComposeType() {
        return this.composeType;
    }

    public Integer getFullCredit() {
        return this.fullCredit;
    }

    public Integer getPassCredit() {
        return this.passCredit;
    }

    /**
     * 来源题库id，多个逗号分隔
     */
    public String getQuestionnaireId() {
        return this.questionnaireId;
    }

    /**
     * 随机抽取方式：0 不限题库统一抽题，1 各题库分开抽题（仅 composeType=1 使用）
     */
    public Integer getBankMode() {
        return this.bankMode;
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

    /**
     * 随机抽取的题型规则（仅接收前端参数 / 详情回显，不落库）
     */
    public List<ExamPaperSettingBo> getSettings() {
        return this.settings;
    }

    /**
     * 手动选题选中的题目id（接收前端参数）
     */
    public List<Integer> getQuestionIds() {
        return this.questionIds;
    }

    /**
     * 手动选题按题型设置的分值（接收前端参数 / 详情回显）
     */
    public List<ExamPaperTypeScoreBo> getTypeScoreList() {
        return this.typeScoreList;
    }

    /**
     * 试卷固定题目（详情回显）
     */
    public List<ZpExamPaperQuestion> getQuestionList() {
        return this.questionList;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 组卷方式 1随机抽取 2手动选题
     */
    public void setComposeType(final Integer composeType) {
        this.composeType = composeType;
    }

    public void setFullCredit(final Integer fullCredit) {
        this.fullCredit = fullCredit;
    }

    public void setPassCredit(final Integer passCredit) {
        this.passCredit = passCredit;
    }

    /**
     * 来源题库id，多个逗号分隔
     */
    public void setQuestionnaireId(final String questionnaireId) {
        this.questionnaireId = questionnaireId;
    }

    /**
     * 随机抽取方式：0 不限题库统一抽题，1 各题库分开抽题（仅 composeType=1 使用）
     */
    public void setBankMode(final Integer bankMode) {
        this.bankMode = bankMode;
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

    /**
     * 随机抽取的题型规则（仅接收前端参数 / 详情回显，不落库）
     */
    public void setSettings(final List<ExamPaperSettingBo> settings) {
        this.settings = settings;
    }

    /**
     * 手动选题选中的题目id（接收前端参数）
     */
    public void setQuestionIds(final List<Integer> questionIds) {
        this.questionIds = questionIds;
    }

    /**
     * 手动选题按题型设置的分值（接收前端参数 / 详情回显）
     */
    public void setTypeScoreList(final List<ExamPaperTypeScoreBo> typeScoreList) {
        this.typeScoreList = typeScoreList;
    }

    /**
     * 试卷固定题目（详情回显）
     */
    public void setQuestionList(final List<ZpExamPaperQuestion> questionList) {
        this.questionList = questionList;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpExamPaper)) return false;
        final ZpExamPaper other = (ZpExamPaper) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$composeType = this.getComposeType();
        final Object other$composeType = other.getComposeType();
        if (this$composeType == null ? other$composeType != null : !this$composeType.equals(other$composeType)) return false;
        final Object this$fullCredit = this.getFullCredit();
        final Object other$fullCredit = other.getFullCredit();
        if (this$fullCredit == null ? other$fullCredit != null : !this$fullCredit.equals(other$fullCredit)) return false;
        final Object this$passCredit = this.getPassCredit();
        final Object other$passCredit = other.getPassCredit();
        if (this$passCredit == null ? other$passCredit != null : !this$passCredit.equals(other$passCredit)) return false;
        final Object this$bankMode = this.getBankMode();
        final Object other$bankMode = other.getBankMode();
        if (this$bankMode == null ? other$bankMode != null : !this$bankMode.equals(other$bankMode)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$questionnaireId = this.getQuestionnaireId();
        final Object other$questionnaireId = other.getQuestionnaireId();
        if (this$questionnaireId == null ? other$questionnaireId != null : !this$questionnaireId.equals(other$questionnaireId)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$settings = this.getSettings();
        final Object other$settings = other.getSettings();
        if (this$settings == null ? other$settings != null : !this$settings.equals(other$settings)) return false;
        final Object this$questionIds = this.getQuestionIds();
        final Object other$questionIds = other.getQuestionIds();
        if (this$questionIds == null ? other$questionIds != null : !this$questionIds.equals(other$questionIds)) return false;
        final Object this$typeScoreList = this.getTypeScoreList();
        final Object other$typeScoreList = other.getTypeScoreList();
        if (this$typeScoreList == null ? other$typeScoreList != null : !this$typeScoreList.equals(other$typeScoreList)) return false;
        final Object this$questionList = this.getQuestionList();
        final Object other$questionList = other.getQuestionList();
        if (this$questionList == null ? other$questionList != null : !this$questionList.equals(other$questionList)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpExamPaper;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $composeType = this.getComposeType();
        result = result * PRIME + ($composeType == null ? 43 : $composeType.hashCode());
        final Object $fullCredit = this.getFullCredit();
        result = result * PRIME + ($fullCredit == null ? 43 : $fullCredit.hashCode());
        final Object $passCredit = this.getPassCredit();
        result = result * PRIME + ($passCredit == null ? 43 : $passCredit.hashCode());
        final Object $bankMode = this.getBankMode();
        result = result * PRIME + ($bankMode == null ? 43 : $bankMode.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $questionnaireId = this.getQuestionnaireId();
        result = result * PRIME + ($questionnaireId == null ? 43 : $questionnaireId.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $settings = this.getSettings();
        result = result * PRIME + ($settings == null ? 43 : $settings.hashCode());
        final Object $questionIds = this.getQuestionIds();
        result = result * PRIME + ($questionIds == null ? 43 : $questionIds.hashCode());
        final Object $typeScoreList = this.getTypeScoreList();
        result = result * PRIME + ($typeScoreList == null ? 43 : $typeScoreList.hashCode());
        final Object $questionList = this.getQuestionList();
        result = result * PRIME + ($questionList == null ? 43 : $questionList.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpExamPaper(id=" + this.getId() + ", shId=" + this.getShId() + ", title=" + this.getTitle() + ", composeType=" + this.getComposeType() + ", fullCredit=" + this.getFullCredit() + ", passCredit=" + this.getPassCredit() + ", questionnaireId=" + this.getQuestionnaireId() + ", bankMode=" + this.getBankMode() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", settings=" + this.getSettings() + ", questionIds=" + this.getQuestionIds() + ", typeScoreList=" + this.getTypeScoreList() + ", questionList=" + this.getQuestionList() + ")";
    }
}
