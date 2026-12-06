package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Table(name = "`zp_expert_info`")
public class ZpExpertInfo implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`user_id`")
    private Long userId;
    @Column(name = "`mc_id`")
    private Long mcId;
    /**
     * 专家编号
     */
    @Column(name = "`expert_no`")
    private String expertNo;
    /**
     * 专家简介
     */
    @Column(name = "`brief_introduction`")
    private String briefIntroduction;
    /**
     * 学位
     */
    @Column(name = "`degree`")
    private String degree;
    /**
     * 毕业时间
     */
    @Column(name = "`graduate_time`")
    private Date graduateTime;
    /**
     * 所学专业
     */
    @Column(name = "`special_study`")
    private String specialStudy;
    @Column(name = "`specialty`")
    private String specialty;
    /**
     * 从事年限
     */
    @Column(name = "`work_years`")
    private Byte workYears;
    /**
     * 资格证书
     */
    @Column(name = "`qualification`")
    private String qualification;
    /**
     * 单位类别
     */
    @Column(name = "`company_category`")
    private String companyCategory;
    /**
     * 单位性质
     */
    @Column(name = "`company_nature`")
    private String companyNature;
    @Column(name = "`company_industry`")
    private String companyIndustry;
    /**
     * 在岗状态
     */
    @Column(name = "`on_job`")
    private String onJob;
    /**
     * 工作经历
     */
    @Column(name = "`work_experience`")
    private String workExperience;
    /**
     * 业绩成果
     */
    @Column(name = "`performance_results`")
    private String performanceResults;
    /**
     * 获奖记录
     */
    @Column(name = "`award_record`")
    private String awardRecord;
    /**
     * 论著列表
     */
    @Column(name = "`treatise`")
    private String treatise;
    /**
     * 申报时间
     */
    @Column(name = "`declare_time`")
    private Date declareTime;
    /**
     * 申报专业
     */
    @Column(name = "`declare_special`")
    private String declareSpecial;
    /**
     * 申报结果
     */
    @Column(name = "`declare_pass`")
    private Boolean declarePass;
    @Column(name = "`note`")
    private String note;
    @Column(name = "`appendix`")
    private String appendix;
    @Column(name = "`sort_order`")
    private Integer sortOrder;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    /**
     * 专家状态 0-正常 1-离库 ExpertStatusEnum
     */
    @Column(name = "`status`")
    private Integer status;
    @Transient
    private String classificationTag;
    @Transient
    private List<Integer> classificationIdList;
    private static final long serialVersionUID = 1L;

    public ZpExpertInfo() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Long getMcId() {
        return this.mcId;
    }

    /**
     * 专家编号
     */
    public String getExpertNo() {
        return this.expertNo;
    }

    /**
     * 专家简介
     */
    public String getBriefIntroduction() {
        return this.briefIntroduction;
    }

    /**
     * 学位
     */
    public String getDegree() {
        return this.degree;
    }

    /**
     * 毕业时间
     */
    public Date getGraduateTime() {
        return this.graduateTime;
    }

    /**
     * 所学专业
     */
    public String getSpecialStudy() {
        return this.specialStudy;
    }

    public String getSpecialty() {
        return this.specialty;
    }

    /**
     * 从事年限
     */
    public Byte getWorkYears() {
        return this.workYears;
    }

    /**
     * 资格证书
     */
    public String getQualification() {
        return this.qualification;
    }

    /**
     * 单位类别
     */
    public String getCompanyCategory() {
        return this.companyCategory;
    }

    /**
     * 单位性质
     */
    public String getCompanyNature() {
        return this.companyNature;
    }

    public String getCompanyIndustry() {
        return this.companyIndustry;
    }

    /**
     * 在岗状态
     */
    public String getOnJob() {
        return this.onJob;
    }

    /**
     * 工作经历
     */
    public String getWorkExperience() {
        return this.workExperience;
    }

    /**
     * 业绩成果
     */
    public String getPerformanceResults() {
        return this.performanceResults;
    }

    /**
     * 获奖记录
     */
    public String getAwardRecord() {
        return this.awardRecord;
    }

    /**
     * 论著列表
     */
    public String getTreatise() {
        return this.treatise;
    }

    /**
     * 申报时间
     */
    public Date getDeclareTime() {
        return this.declareTime;
    }

    /**
     * 申报专业
     */
    public String getDeclareSpecial() {
        return this.declareSpecial;
    }

    /**
     * 申报结果
     */
    public Boolean getDeclarePass() {
        return this.declarePass;
    }

    public String getNote() {
        return this.note;
    }

    public String getAppendix() {
        return this.appendix;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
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
     * 专家状态 0-正常 1-离库 ExpertStatusEnum
     */
    public Integer getStatus() {
        return this.status;
    }

    public String getClassificationTag() {
        return this.classificationTag;
    }

    public List<Integer> getClassificationIdList() {
        return this.classificationIdList;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setMcId(final Long mcId) {
        this.mcId = mcId;
    }

    /**
     * 专家编号
     */
    public void setExpertNo(final String expertNo) {
        this.expertNo = expertNo;
    }

    /**
     * 专家简介
     */
    public void setBriefIntroduction(final String briefIntroduction) {
        this.briefIntroduction = briefIntroduction;
    }

    /**
     * 学位
     */
    public void setDegree(final String degree) {
        this.degree = degree;
    }

    /**
     * 毕业时间
     */
    public void setGraduateTime(final Date graduateTime) {
        this.graduateTime = graduateTime;
    }

    /**
     * 所学专业
     */
    public void setSpecialStudy(final String specialStudy) {
        this.specialStudy = specialStudy;
    }

    public void setSpecialty(final String specialty) {
        this.specialty = specialty;
    }

    /**
     * 从事年限
     */
    public void setWorkYears(final Byte workYears) {
        this.workYears = workYears;
    }

    /**
     * 资格证书
     */
    public void setQualification(final String qualification) {
        this.qualification = qualification;
    }

    /**
     * 单位类别
     */
    public void setCompanyCategory(final String companyCategory) {
        this.companyCategory = companyCategory;
    }

    /**
     * 单位性质
     */
    public void setCompanyNature(final String companyNature) {
        this.companyNature = companyNature;
    }

    public void setCompanyIndustry(final String companyIndustry) {
        this.companyIndustry = companyIndustry;
    }

    /**
     * 在岗状态
     */
    public void setOnJob(final String onJob) {
        this.onJob = onJob;
    }

    /**
     * 工作经历
     */
    public void setWorkExperience(final String workExperience) {
        this.workExperience = workExperience;
    }

    /**
     * 业绩成果
     */
    public void setPerformanceResults(final String performanceResults) {
        this.performanceResults = performanceResults;
    }

    /**
     * 获奖记录
     */
    public void setAwardRecord(final String awardRecord) {
        this.awardRecord = awardRecord;
    }

    /**
     * 论著列表
     */
    public void setTreatise(final String treatise) {
        this.treatise = treatise;
    }

    /**
     * 申报时间
     */
    public void setDeclareTime(final Date declareTime) {
        this.declareTime = declareTime;
    }

    /**
     * 申报专业
     */
    public void setDeclareSpecial(final String declareSpecial) {
        this.declareSpecial = declareSpecial;
    }

    /**
     * 申报结果
     */
    public void setDeclarePass(final Boolean declarePass) {
        this.declarePass = declarePass;
    }

    public void setNote(final String note) {
        this.note = note;
    }

    public void setAppendix(final String appendix) {
        this.appendix = appendix;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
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
     * 专家状态 0-正常 1-离库 ExpertStatusEnum
     */
    public void setStatus(final Integer status) {
        this.status = status;
    }

    public void setClassificationTag(final String classificationTag) {
        this.classificationTag = classificationTag;
    }

    public void setClassificationIdList(final List<Integer> classificationIdList) {
        this.classificationIdList = classificationIdList;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpExpertInfo)) return false;
        final ZpExpertInfo other = (ZpExpertInfo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$mcId = this.getMcId();
        final Object other$mcId = other.getMcId();
        if (this$mcId == null ? other$mcId != null : !this$mcId.equals(other$mcId)) return false;
        final Object this$workYears = this.getWorkYears();
        final Object other$workYears = other.getWorkYears();
        if (this$workYears == null ? other$workYears != null : !this$workYears.equals(other$workYears)) return false;
        final Object this$declarePass = this.getDeclarePass();
        final Object other$declarePass = other.getDeclarePass();
        if (this$declarePass == null ? other$declarePass != null : !this$declarePass.equals(other$declarePass)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$status = this.getStatus();
        final Object other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
        final Object this$expertNo = this.getExpertNo();
        final Object other$expertNo = other.getExpertNo();
        if (this$expertNo == null ? other$expertNo != null : !this$expertNo.equals(other$expertNo)) return false;
        final Object this$briefIntroduction = this.getBriefIntroduction();
        final Object other$briefIntroduction = other.getBriefIntroduction();
        if (this$briefIntroduction == null ? other$briefIntroduction != null : !this$briefIntroduction.equals(other$briefIntroduction)) return false;
        final Object this$degree = this.getDegree();
        final Object other$degree = other.getDegree();
        if (this$degree == null ? other$degree != null : !this$degree.equals(other$degree)) return false;
        final Object this$graduateTime = this.getGraduateTime();
        final Object other$graduateTime = other.getGraduateTime();
        if (this$graduateTime == null ? other$graduateTime != null : !this$graduateTime.equals(other$graduateTime)) return false;
        final Object this$specialStudy = this.getSpecialStudy();
        final Object other$specialStudy = other.getSpecialStudy();
        if (this$specialStudy == null ? other$specialStudy != null : !this$specialStudy.equals(other$specialStudy)) return false;
        final Object this$specialty = this.getSpecialty();
        final Object other$specialty = other.getSpecialty();
        if (this$specialty == null ? other$specialty != null : !this$specialty.equals(other$specialty)) return false;
        final Object this$qualification = this.getQualification();
        final Object other$qualification = other.getQualification();
        if (this$qualification == null ? other$qualification != null : !this$qualification.equals(other$qualification)) return false;
        final Object this$companyCategory = this.getCompanyCategory();
        final Object other$companyCategory = other.getCompanyCategory();
        if (this$companyCategory == null ? other$companyCategory != null : !this$companyCategory.equals(other$companyCategory)) return false;
        final Object this$companyNature = this.getCompanyNature();
        final Object other$companyNature = other.getCompanyNature();
        if (this$companyNature == null ? other$companyNature != null : !this$companyNature.equals(other$companyNature)) return false;
        final Object this$companyIndustry = this.getCompanyIndustry();
        final Object other$companyIndustry = other.getCompanyIndustry();
        if (this$companyIndustry == null ? other$companyIndustry != null : !this$companyIndustry.equals(other$companyIndustry)) return false;
        final Object this$onJob = this.getOnJob();
        final Object other$onJob = other.getOnJob();
        if (this$onJob == null ? other$onJob != null : !this$onJob.equals(other$onJob)) return false;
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
        final Object this$declareTime = this.getDeclareTime();
        final Object other$declareTime = other.getDeclareTime();
        if (this$declareTime == null ? other$declareTime != null : !this$declareTime.equals(other$declareTime)) return false;
        final Object this$declareSpecial = this.getDeclareSpecial();
        final Object other$declareSpecial = other.getDeclareSpecial();
        if (this$declareSpecial == null ? other$declareSpecial != null : !this$declareSpecial.equals(other$declareSpecial)) return false;
        final Object this$note = this.getNote();
        final Object other$note = other.getNote();
        if (this$note == null ? other$note != null : !this$note.equals(other$note)) return false;
        final Object this$appendix = this.getAppendix();
        final Object other$appendix = other.getAppendix();
        if (this$appendix == null ? other$appendix != null : !this$appendix.equals(other$appendix)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$classificationTag = this.getClassificationTag();
        final Object other$classificationTag = other.getClassificationTag();
        if (this$classificationTag == null ? other$classificationTag != null : !this$classificationTag.equals(other$classificationTag)) return false;
        final Object this$classificationIdList = this.getClassificationIdList();
        final Object other$classificationIdList = other.getClassificationIdList();
        if (this$classificationIdList == null ? other$classificationIdList != null : !this$classificationIdList.equals(other$classificationIdList)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpExpertInfo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $mcId = this.getMcId();
        result = result * PRIME + ($mcId == null ? 43 : $mcId.hashCode());
        final Object $workYears = this.getWorkYears();
        result = result * PRIME + ($workYears == null ? 43 : $workYears.hashCode());
        final Object $declarePass = this.getDeclarePass();
        result = result * PRIME + ($declarePass == null ? 43 : $declarePass.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $status = this.getStatus();
        result = result * PRIME + ($status == null ? 43 : $status.hashCode());
        final Object $expertNo = this.getExpertNo();
        result = result * PRIME + ($expertNo == null ? 43 : $expertNo.hashCode());
        final Object $briefIntroduction = this.getBriefIntroduction();
        result = result * PRIME + ($briefIntroduction == null ? 43 : $briefIntroduction.hashCode());
        final Object $degree = this.getDegree();
        result = result * PRIME + ($degree == null ? 43 : $degree.hashCode());
        final Object $graduateTime = this.getGraduateTime();
        result = result * PRIME + ($graduateTime == null ? 43 : $graduateTime.hashCode());
        final Object $specialStudy = this.getSpecialStudy();
        result = result * PRIME + ($specialStudy == null ? 43 : $specialStudy.hashCode());
        final Object $specialty = this.getSpecialty();
        result = result * PRIME + ($specialty == null ? 43 : $specialty.hashCode());
        final Object $qualification = this.getQualification();
        result = result * PRIME + ($qualification == null ? 43 : $qualification.hashCode());
        final Object $companyCategory = this.getCompanyCategory();
        result = result * PRIME + ($companyCategory == null ? 43 : $companyCategory.hashCode());
        final Object $companyNature = this.getCompanyNature();
        result = result * PRIME + ($companyNature == null ? 43 : $companyNature.hashCode());
        final Object $companyIndustry = this.getCompanyIndustry();
        result = result * PRIME + ($companyIndustry == null ? 43 : $companyIndustry.hashCode());
        final Object $onJob = this.getOnJob();
        result = result * PRIME + ($onJob == null ? 43 : $onJob.hashCode());
        final Object $workExperience = this.getWorkExperience();
        result = result * PRIME + ($workExperience == null ? 43 : $workExperience.hashCode());
        final Object $performanceResults = this.getPerformanceResults();
        result = result * PRIME + ($performanceResults == null ? 43 : $performanceResults.hashCode());
        final Object $awardRecord = this.getAwardRecord();
        result = result * PRIME + ($awardRecord == null ? 43 : $awardRecord.hashCode());
        final Object $treatise = this.getTreatise();
        result = result * PRIME + ($treatise == null ? 43 : $treatise.hashCode());
        final Object $declareTime = this.getDeclareTime();
        result = result * PRIME + ($declareTime == null ? 43 : $declareTime.hashCode());
        final Object $declareSpecial = this.getDeclareSpecial();
        result = result * PRIME + ($declareSpecial == null ? 43 : $declareSpecial.hashCode());
        final Object $note = this.getNote();
        result = result * PRIME + ($note == null ? 43 : $note.hashCode());
        final Object $appendix = this.getAppendix();
        result = result * PRIME + ($appendix == null ? 43 : $appendix.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $classificationTag = this.getClassificationTag();
        result = result * PRIME + ($classificationTag == null ? 43 : $classificationTag.hashCode());
        final Object $classificationIdList = this.getClassificationIdList();
        result = result * PRIME + ($classificationIdList == null ? 43 : $classificationIdList.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpExpertInfo(id=" + this.getId() + ", shId=" + this.getShId() + ", userId=" + this.getUserId() + ", mcId=" + this.getMcId() + ", expertNo=" + this.getExpertNo() + ", briefIntroduction=" + this.getBriefIntroduction() + ", degree=" + this.getDegree() + ", graduateTime=" + this.getGraduateTime() + ", specialStudy=" + this.getSpecialStudy() + ", specialty=" + this.getSpecialty() + ", workYears=" + this.getWorkYears() + ", qualification=" + this.getQualification() + ", companyCategory=" + this.getCompanyCategory() + ", companyNature=" + this.getCompanyNature() + ", companyIndustry=" + this.getCompanyIndustry() + ", onJob=" + this.getOnJob() + ", workExperience=" + this.getWorkExperience() + ", performanceResults=" + this.getPerformanceResults() + ", awardRecord=" + this.getAwardRecord() + ", treatise=" + this.getTreatise() + ", declareTime=" + this.getDeclareTime() + ", declareSpecial=" + this.getDeclareSpecial() + ", declarePass=" + this.getDeclarePass() + ", note=" + this.getNote() + ", appendix=" + this.getAppendix() + ", sortOrder=" + this.getSortOrder() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", status=" + this.getStatus() + ", classificationTag=" + this.getClassificationTag() + ", classificationIdList=" + this.getClassificationIdList() + ")";
    }
}
