package com.shy.db.entity;

import com.shy.common.util.Valid;
import com.shy.common.dto.TenantShIdBody;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 培训套餐
 */
@Table(name = "`xhy_training_package`")
public class XhyTrainingPackage implements Serializable, TenantShIdBody {
    @Id
    @Column(name = "`id`")
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`education_id`")
    @NotNull(groups = Valid.Create.class, message = "educationId can\'t be null!")
    private Long educationId;
    /**
     * 套餐标题
     */
    @Column(name = "`title`")
    @NotBlank(groups = Valid.Create.class, message = "title can\'t be null!")
    private String title;
    /**
     * 套餐配图
     */
    @Column(name = "`thumb_img`")
    private String thumbImg;
    /**
     * 考试id
     */
    @Column(name = "`examination_id`")
    private Long examinationId;
    /**
     * 费用id
     */
    @Column(name = "`fee_id`")
    private Long feeId;
    @Column(name = "`sort_order`")
    private Short sortOrder;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    /**
     * 套餐简介
     */
    @Column(name = "`description`")
    private String description;
    /**
     * 套餐学时
     */
    @Column(name = "`class_hours`")
    private BigDecimal classHours;
    /**
     * 套餐学分
     */
    @Column(name = "`study_credit`")
    private BigDecimal studyCredit;
    @Transient
    private List<Long> courseIds;
    @Transient
    private List<ZpTrainingCourse> courseList;
    @Transient
    private String examinationName;
    /**
     * 会员费用
     */
    @NotNull(groups = Valid.Create.class, message = "memberFee can\'t be null!")
    @Transient
    private BigDecimal memberFee;
    /**
     * 非会员费用
     */
    @NotNull(groups = Valid.Create.class, message = "noMemberFee can\'t be null!")
    @Transient
    private BigDecimal noMemberFee;
    private static final long serialVersionUID = 1L;

    public XhyTrainingPackage() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getEducationId() {
        return this.educationId;
    }

    /**
     * 套餐标题
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * 套餐配图
     */
    public String getThumbImg() {
        return this.thumbImg;
    }

    /**
     * 考试id
     */
    public Long getExaminationId() {
        return this.examinationId;
    }

    /**
     * 费用id
     */
    public Long getFeeId() {
        return this.feeId;
    }

    public Short getSortOrder() {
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
     * 套餐简介
     */
    public String getDescription() {
        return this.description;
    }

    /**
     * 套餐学时
     */
    public BigDecimal getClassHours() {
        return this.classHours;
    }

    /**
     * 套餐学分
     */
    public BigDecimal getStudyCredit() {
        return this.studyCredit;
    }

    public List<Long> getCourseIds() {
        return this.courseIds;
    }

    public List<ZpTrainingCourse> getCourseList() {
        return this.courseList;
    }

    public String getExaminationName() {
        return this.examinationName;
    }

    /**
     * 会员费用
     */
    public BigDecimal getMemberFee() {
        return this.memberFee;
    }

    /**
     * 非会员费用
     */
    public BigDecimal getNoMemberFee() {
        return this.noMemberFee;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setEducationId(final Long educationId) {
        this.educationId = educationId;
    }

    /**
     * 套餐标题
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 套餐配图
     */
    public void setThumbImg(final String thumbImg) {
        this.thumbImg = thumbImg;
    }

    /**
     * 考试id
     */
    public void setExaminationId(final Long examinationId) {
        this.examinationId = examinationId;
    }

    /**
     * 费用id
     */
    public void setFeeId(final Long feeId) {
        this.feeId = feeId;
    }

    public void setSortOrder(final Short sortOrder) {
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
     * 套餐简介
     */
    public void setDescription(final String description) {
        this.description = description;
    }

    /**
     * 套餐学时
     */
    public void setClassHours(final BigDecimal classHours) {
        this.classHours = classHours;
    }

    /**
     * 套餐学分
     */
    public void setStudyCredit(final BigDecimal studyCredit) {
        this.studyCredit = studyCredit;
    }

    public void setCourseIds(final List<Long> courseIds) {
        this.courseIds = courseIds;
    }

    public void setCourseList(final List<ZpTrainingCourse> courseList) {
        this.courseList = courseList;
    }

    public void setExaminationName(final String examinationName) {
        this.examinationName = examinationName;
    }

    /**
     * 会员费用
     */
    public void setMemberFee(final BigDecimal memberFee) {
        this.memberFee = memberFee;
    }

    /**
     * 非会员费用
     */
    public void setNoMemberFee(final BigDecimal noMemberFee) {
        this.noMemberFee = noMemberFee;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyTrainingPackage)) return false;
        final XhyTrainingPackage other = (XhyTrainingPackage) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$educationId = this.getEducationId();
        final Object other$educationId = other.getEducationId();
        if (this$educationId == null ? other$educationId != null : !this$educationId.equals(other$educationId)) return false;
        final Object this$examinationId = this.getExaminationId();
        final Object other$examinationId = other.getExaminationId();
        if (this$examinationId == null ? other$examinationId != null : !this$examinationId.equals(other$examinationId)) return false;
        final Object this$feeId = this.getFeeId();
        final Object other$feeId = other.getFeeId();
        if (this$feeId == null ? other$feeId != null : !this$feeId.equals(other$feeId)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$thumbImg = this.getThumbImg();
        final Object other$thumbImg = other.getThumbImg();
        if (this$thumbImg == null ? other$thumbImg != null : !this$thumbImg.equals(other$thumbImg)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$description = this.getDescription();
        final Object other$description = other.getDescription();
        if (this$description == null ? other$description != null : !this$description.equals(other$description)) return false;
        final Object this$classHours = this.getClassHours();
        final Object other$classHours = other.getClassHours();
        if (this$classHours == null ? other$classHours != null : !this$classHours.equals(other$classHours)) return false;
        final Object this$studyCredit = this.getStudyCredit();
        final Object other$studyCredit = other.getStudyCredit();
        if (this$studyCredit == null ? other$studyCredit != null : !this$studyCredit.equals(other$studyCredit)) return false;
        final Object this$courseIds = this.getCourseIds();
        final Object other$courseIds = other.getCourseIds();
        if (this$courseIds == null ? other$courseIds != null : !this$courseIds.equals(other$courseIds)) return false;
        final Object this$courseList = this.getCourseList();
        final Object other$courseList = other.getCourseList();
        if (this$courseList == null ? other$courseList != null : !this$courseList.equals(other$courseList)) return false;
        final Object this$examinationName = this.getExaminationName();
        final Object other$examinationName = other.getExaminationName();
        if (this$examinationName == null ? other$examinationName != null : !this$examinationName.equals(other$examinationName)) return false;
        final Object this$memberFee = this.getMemberFee();
        final Object other$memberFee = other.getMemberFee();
        if (this$memberFee == null ? other$memberFee != null : !this$memberFee.equals(other$memberFee)) return false;
        final Object this$noMemberFee = this.getNoMemberFee();
        final Object other$noMemberFee = other.getNoMemberFee();
        if (this$noMemberFee == null ? other$noMemberFee != null : !this$noMemberFee.equals(other$noMemberFee)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyTrainingPackage;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $educationId = this.getEducationId();
        result = result * PRIME + ($educationId == null ? 43 : $educationId.hashCode());
        final Object $examinationId = this.getExaminationId();
        result = result * PRIME + ($examinationId == null ? 43 : $examinationId.hashCode());
        final Object $feeId = this.getFeeId();
        result = result * PRIME + ($feeId == null ? 43 : $feeId.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $thumbImg = this.getThumbImg();
        result = result * PRIME + ($thumbImg == null ? 43 : $thumbImg.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $description = this.getDescription();
        result = result * PRIME + ($description == null ? 43 : $description.hashCode());
        final Object $classHours = this.getClassHours();
        result = result * PRIME + ($classHours == null ? 43 : $classHours.hashCode());
        final Object $studyCredit = this.getStudyCredit();
        result = result * PRIME + ($studyCredit == null ? 43 : $studyCredit.hashCode());
        final Object $courseIds = this.getCourseIds();
        result = result * PRIME + ($courseIds == null ? 43 : $courseIds.hashCode());
        final Object $courseList = this.getCourseList();
        result = result * PRIME + ($courseList == null ? 43 : $courseList.hashCode());
        final Object $examinationName = this.getExaminationName();
        result = result * PRIME + ($examinationName == null ? 43 : $examinationName.hashCode());
        final Object $memberFee = this.getMemberFee();
        result = result * PRIME + ($memberFee == null ? 43 : $memberFee.hashCode());
        final Object $noMemberFee = this.getNoMemberFee();
        result = result * PRIME + ($noMemberFee == null ? 43 : $noMemberFee.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyTrainingPackage(id=" + this.getId() + ", shId=" + this.getShId() + ", educationId=" + this.getEducationId() + ", title=" + this.getTitle() + ", thumbImg=" + this.getThumbImg() + ", examinationId=" + this.getExaminationId() + ", feeId=" + this.getFeeId() + ", sortOrder=" + this.getSortOrder() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", description=" + this.getDescription() + ", classHours=" + this.getClassHours() + ", studyCredit=" + this.getStudyCredit() + ", courseIds=" + this.getCourseIds() + ", courseList=" + this.getCourseList() + ", examinationName=" + this.getExaminationName() + ", memberFee=" + this.getMemberFee() + ", noMemberFee=" + this.getNoMemberFee() + ")";
    }
}
