package com.shy.common.dto.bizForm;

import com.shy.common.annotation.BizField;
import com.shy.common.annotation.Ignore;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.itfc.BizFormDtoToFieldAnswer;
import java.util.Date;
import java.util.List;

/**
 * @author lxl
 * @Description 表单-专家默认字段映射对象
 * @createTime 2024年06月21日 14:07:00
 */
public class ExpertFormDto implements BizFormDtoToFieldAnswer {
    @Ignore
    private Long expertId;
    @Ignore
    private Long userId;
    @BizField(BizField.BizType.CLASSIFICATION)
    private List<Integer> classificationIdList;
    private Date declareTime;
    private String declareSpecial;
    private String note;
    private String specialty;
    private String workYears;
    private String qualification;
    private String workExperience;
    private String performanceResults;
    private String awardRecord;
    private String treatise;
    private String appendix;
    private String expertNo;
    private String briefIntroduction;
    @Ignore
    private List<FormFieldBo> formAnswers;

    @Override
    public Boolean needAssemblePropertyAnswerMap() {
        return true;
    }

    public ExpertFormDto() {
    }

    public Long getExpertId() {
        return this.expertId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public List<Integer> getClassificationIdList() {
        return this.classificationIdList;
    }

    public Date getDeclareTime() {
        return this.declareTime;
    }

    public String getDeclareSpecial() {
        return this.declareSpecial;
    }

    public String getNote() {
        return this.note;
    }

    public String getSpecialty() {
        return this.specialty;
    }

    public String getWorkYears() {
        return this.workYears;
    }

    public String getQualification() {
        return this.qualification;
    }

    public String getWorkExperience() {
        return this.workExperience;
    }

    public String getPerformanceResults() {
        return this.performanceResults;
    }

    public String getAwardRecord() {
        return this.awardRecord;
    }

    public String getTreatise() {
        return this.treatise;
    }

    public String getAppendix() {
        return this.appendix;
    }

    public String getExpertNo() {
        return this.expertNo;
    }

    public String getBriefIntroduction() {
        return this.briefIntroduction;
    }

    public List<FormFieldBo> getFormAnswers() {
        return this.formAnswers;
    }

    public void setExpertId(final Long expertId) {
        this.expertId = expertId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setClassificationIdList(final List<Integer> classificationIdList) {
        this.classificationIdList = classificationIdList;
    }

    public void setDeclareTime(final Date declareTime) {
        this.declareTime = declareTime;
    }

    public void setDeclareSpecial(final String declareSpecial) {
        this.declareSpecial = declareSpecial;
    }

    public void setNote(final String note) {
        this.note = note;
    }

    public void setSpecialty(final String specialty) {
        this.specialty = specialty;
    }

    public void setWorkYears(final String workYears) {
        this.workYears = workYears;
    }

    public void setQualification(final String qualification) {
        this.qualification = qualification;
    }

    public void setWorkExperience(final String workExperience) {
        this.workExperience = workExperience;
    }

    public void setPerformanceResults(final String performanceResults) {
        this.performanceResults = performanceResults;
    }

    public void setAwardRecord(final String awardRecord) {
        this.awardRecord = awardRecord;
    }

    public void setTreatise(final String treatise) {
        this.treatise = treatise;
    }

    public void setAppendix(final String appendix) {
        this.appendix = appendix;
    }

    public void setExpertNo(final String expertNo) {
        this.expertNo = expertNo;
    }

    public void setBriefIntroduction(final String briefIntroduction) {
        this.briefIntroduction = briefIntroduction;
    }

    public void setFormAnswers(final List<FormFieldBo> formAnswers) {
        this.formAnswers = formAnswers;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ExpertFormDto)) return false;
        final ExpertFormDto other = (ExpertFormDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$expertId = this.getExpertId();
        final Object other$expertId = other.getExpertId();
        if (this$expertId == null ? other$expertId != null : !this$expertId.equals(other$expertId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$classificationIdList = this.getClassificationIdList();
        final Object other$classificationIdList = other.getClassificationIdList();
        if (this$classificationIdList == null ? other$classificationIdList != null : !this$classificationIdList.equals(other$classificationIdList)) return false;
        final Object this$declareTime = this.getDeclareTime();
        final Object other$declareTime = other.getDeclareTime();
        if (this$declareTime == null ? other$declareTime != null : !this$declareTime.equals(other$declareTime)) return false;
        final Object this$declareSpecial = this.getDeclareSpecial();
        final Object other$declareSpecial = other.getDeclareSpecial();
        if (this$declareSpecial == null ? other$declareSpecial != null : !this$declareSpecial.equals(other$declareSpecial)) return false;
        final Object this$note = this.getNote();
        final Object other$note = other.getNote();
        if (this$note == null ? other$note != null : !this$note.equals(other$note)) return false;
        final Object this$specialty = this.getSpecialty();
        final Object other$specialty = other.getSpecialty();
        if (this$specialty == null ? other$specialty != null : !this$specialty.equals(other$specialty)) return false;
        final Object this$workYears = this.getWorkYears();
        final Object other$workYears = other.getWorkYears();
        if (this$workYears == null ? other$workYears != null : !this$workYears.equals(other$workYears)) return false;
        final Object this$qualification = this.getQualification();
        final Object other$qualification = other.getQualification();
        if (this$qualification == null ? other$qualification != null : !this$qualification.equals(other$qualification)) return false;
        final Object this$workExperience = this.getWorkExperience();
        final Object other$workExperience = other.getWorkExperience();
        if (this$workExperience == null ? other$workExperience != null : !this$workExperience.equals(other$workExperience)) return false;
        final Object this$performanceResults = this.getPerformanceResults();
        final Object other$performanceResults = other.getPerformanceResults();
        if (this$performanceResults == null ? other$performanceResults != null : !this$performanceResults.equals(other$performanceResults)) return false;
        final Object this$awardRecord = this.getAwardRecord();
        final Object other$awardRecord = other.getAwardRecord();
        if (this$awardRecord == null ? other$awardRecord != null : !this$awardRecord.equals(other$awardRecord)) return false;
        final Object this$treatise = this.getTreatise();
        final Object other$treatise = other.getTreatise();
        if (this$treatise == null ? other$treatise != null : !this$treatise.equals(other$treatise)) return false;
        final Object this$appendix = this.getAppendix();
        final Object other$appendix = other.getAppendix();
        if (this$appendix == null ? other$appendix != null : !this$appendix.equals(other$appendix)) return false;
        final Object this$expertNo = this.getExpertNo();
        final Object other$expertNo = other.getExpertNo();
        if (this$expertNo == null ? other$expertNo != null : !this$expertNo.equals(other$expertNo)) return false;
        final Object this$briefIntroduction = this.getBriefIntroduction();
        final Object other$briefIntroduction = other.getBriefIntroduction();
        if (this$briefIntroduction == null ? other$briefIntroduction != null : !this$briefIntroduction.equals(other$briefIntroduction)) return false;
        final Object this$formAnswers = this.getFormAnswers();
        final Object other$formAnswers = other.getFormAnswers();
        if (this$formAnswers == null ? other$formAnswers != null : !this$formAnswers.equals(other$formAnswers)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ExpertFormDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $expertId = this.getExpertId();
        result = result * PRIME + ($expertId == null ? 43 : $expertId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $classificationIdList = this.getClassificationIdList();
        result = result * PRIME + ($classificationIdList == null ? 43 : $classificationIdList.hashCode());
        final Object $declareTime = this.getDeclareTime();
        result = result * PRIME + ($declareTime == null ? 43 : $declareTime.hashCode());
        final Object $declareSpecial = this.getDeclareSpecial();
        result = result * PRIME + ($declareSpecial == null ? 43 : $declareSpecial.hashCode());
        final Object $note = this.getNote();
        result = result * PRIME + ($note == null ? 43 : $note.hashCode());
        final Object $specialty = this.getSpecialty();
        result = result * PRIME + ($specialty == null ? 43 : $specialty.hashCode());
        final Object $workYears = this.getWorkYears();
        result = result * PRIME + ($workYears == null ? 43 : $workYears.hashCode());
        final Object $qualification = this.getQualification();
        result = result * PRIME + ($qualification == null ? 43 : $qualification.hashCode());
        final Object $workExperience = this.getWorkExperience();
        result = result * PRIME + ($workExperience == null ? 43 : $workExperience.hashCode());
        final Object $performanceResults = this.getPerformanceResults();
        result = result * PRIME + ($performanceResults == null ? 43 : $performanceResults.hashCode());
        final Object $awardRecord = this.getAwardRecord();
        result = result * PRIME + ($awardRecord == null ? 43 : $awardRecord.hashCode());
        final Object $treatise = this.getTreatise();
        result = result * PRIME + ($treatise == null ? 43 : $treatise.hashCode());
        final Object $appendix = this.getAppendix();
        result = result * PRIME + ($appendix == null ? 43 : $appendix.hashCode());
        final Object $expertNo = this.getExpertNo();
        result = result * PRIME + ($expertNo == null ? 43 : $expertNo.hashCode());
        final Object $briefIntroduction = this.getBriefIntroduction();
        result = result * PRIME + ($briefIntroduction == null ? 43 : $briefIntroduction.hashCode());
        final Object $formAnswers = this.getFormAnswers();
        result = result * PRIME + ($formAnswers == null ? 43 : $formAnswers.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ExpertFormDto(expertId=" + this.getExpertId() + ", userId=" + this.getUserId() + ", classificationIdList=" + this.getClassificationIdList() + ", declareTime=" + this.getDeclareTime() + ", declareSpecial=" + this.getDeclareSpecial() + ", note=" + this.getNote() + ", specialty=" + this.getSpecialty() + ", workYears=" + this.getWorkYears() + ", qualification=" + this.getQualification() + ", workExperience=" + this.getWorkExperience() + ", performanceResults=" + this.getPerformanceResults() + ", awardRecord=" + this.getAwardRecord() + ", treatise=" + this.getTreatise() + ", appendix=" + this.getAppendix() + ", expertNo=" + this.getExpertNo() + ", briefIntroduction=" + this.getBriefIntroduction() + ", formAnswers=" + this.getFormAnswers() + ")";
    }
}
