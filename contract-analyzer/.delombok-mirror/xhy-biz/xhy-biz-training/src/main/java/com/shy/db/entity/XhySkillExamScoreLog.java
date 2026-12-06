package com.shy.db.entity;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

/**
 * 职业技能认定-评分提交/修改日志（试题 page 粒度，append-only）
 */
@Table(name = "`xhy_skill_exam_score_log`")
public class XhySkillExamScoreLog implements Serializable {
    @Id
    @Column(name = "`id`")
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`exam_id`")
    private Long examId;
    @Column(name = "`exam_user_id`")
    private Long examUserId;
    @Column(name = "`paper_id`")
    private Long paperId;
    @Column(name = "`page_id`")
    private Long pageId;
    /**
     * 提交人 user_id（考评员或管理员）
     */
    @Column(name = "`operator_id`")
    private Long operatorId;
    /**
     * 准考证号（提交时快照）
     */
    @Column(name = "`admission_no`")
    private String admissionNo;
    /**
     * 考生姓名（提交时快照）
     */
    @Column(name = "`candidate_name`")
    private String candidateName;
    /**
     * 考卷名称（提交时快照）
     */
    @Column(name = "`paper_title`")
    private String paperTitle;
    /**
     * 试题名称（提交时快照）
     */
    @Column(name = "`page_name`")
    private String pageName;
    /**
     * 提交人姓名（提交时快照）
     */
    @Column(name = "`operator_name`")
    private String operatorName;
    /**
     * 评分来源：1考评员提交 2秘书处修改 3弃考
     */
    @Column(name = "`source_type`")
    private Integer sourceType;
    /**
     * 变更前快照（JSON）：该试题页总分 + 各评分项答案与得分
     */
    @Column(name = "`before_snapshot`")
    private String beforeSnapshot;
    /**
     * 变更后快照（JSON）：结构同 beforeSnapshot
     */
    @Column(name = "`after_snapshot`")
    private String afterSnapshot;
    @Column(name = "`create_time`")
    private Date createTime;
    private static final long serialVersionUID = 1L;

    public XhySkillExamScoreLog() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getExamId() {
        return this.examId;
    }

    public Long getExamUserId() {
        return this.examUserId;
    }

    public Long getPaperId() {
        return this.paperId;
    }

    public Long getPageId() {
        return this.pageId;
    }

    /**
     * 提交人 user_id（考评员或管理员）
     */
    public Long getOperatorId() {
        return this.operatorId;
    }

    /**
     * 准考证号（提交时快照）
     */
    public String getAdmissionNo() {
        return this.admissionNo;
    }

    /**
     * 考生姓名（提交时快照）
     */
    public String getCandidateName() {
        return this.candidateName;
    }

    /**
     * 考卷名称（提交时快照）
     */
    public String getPaperTitle() {
        return this.paperTitle;
    }

    /**
     * 试题名称（提交时快照）
     */
    public String getPageName() {
        return this.pageName;
    }

    /**
     * 提交人姓名（提交时快照）
     */
    public String getOperatorName() {
        return this.operatorName;
    }

    /**
     * 评分来源：1考评员提交 2秘书处修改 3弃考
     */
    public Integer getSourceType() {
        return this.sourceType;
    }

    /**
     * 变更前快照（JSON）：该试题页总分 + 各评分项答案与得分
     */
    public String getBeforeSnapshot() {
        return this.beforeSnapshot;
    }

    /**
     * 变更后快照（JSON）：结构同 beforeSnapshot
     */
    public String getAfterSnapshot() {
        return this.afterSnapshot;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setExamId(final Long examId) {
        this.examId = examId;
    }

    public void setExamUserId(final Long examUserId) {
        this.examUserId = examUserId;
    }

    public void setPaperId(final Long paperId) {
        this.paperId = paperId;
    }

    public void setPageId(final Long pageId) {
        this.pageId = pageId;
    }

    /**
     * 提交人 user_id（考评员或管理员）
     */
    public void setOperatorId(final Long operatorId) {
        this.operatorId = operatorId;
    }

    /**
     * 准考证号（提交时快照）
     */
    public void setAdmissionNo(final String admissionNo) {
        this.admissionNo = admissionNo;
    }

    /**
     * 考生姓名（提交时快照）
     */
    public void setCandidateName(final String candidateName) {
        this.candidateName = candidateName;
    }

    /**
     * 考卷名称（提交时快照）
     */
    public void setPaperTitle(final String paperTitle) {
        this.paperTitle = paperTitle;
    }

    /**
     * 试题名称（提交时快照）
     */
    public void setPageName(final String pageName) {
        this.pageName = pageName;
    }

    /**
     * 提交人姓名（提交时快照）
     */
    public void setOperatorName(final String operatorName) {
        this.operatorName = operatorName;
    }

    /**
     * 评分来源：1考评员提交 2秘书处修改 3弃考
     */
    public void setSourceType(final Integer sourceType) {
        this.sourceType = sourceType;
    }

    /**
     * 变更前快照（JSON）：该试题页总分 + 各评分项答案与得分
     */
    public void setBeforeSnapshot(final String beforeSnapshot) {
        this.beforeSnapshot = beforeSnapshot;
    }

    /**
     * 变更后快照（JSON）：结构同 beforeSnapshot
     */
    public void setAfterSnapshot(final String afterSnapshot) {
        this.afterSnapshot = afterSnapshot;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhySkillExamScoreLog)) return false;
        final XhySkillExamScoreLog other = (XhySkillExamScoreLog) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$examId = this.getExamId();
        final Object other$examId = other.getExamId();
        if (this$examId == null ? other$examId != null : !this$examId.equals(other$examId)) return false;
        final Object this$examUserId = this.getExamUserId();
        final Object other$examUserId = other.getExamUserId();
        if (this$examUserId == null ? other$examUserId != null : !this$examUserId.equals(other$examUserId)) return false;
        final Object this$paperId = this.getPaperId();
        final Object other$paperId = other.getPaperId();
        if (this$paperId == null ? other$paperId != null : !this$paperId.equals(other$paperId)) return false;
        final Object this$pageId = this.getPageId();
        final Object other$pageId = other.getPageId();
        if (this$pageId == null ? other$pageId != null : !this$pageId.equals(other$pageId)) return false;
        final Object this$operatorId = this.getOperatorId();
        final Object other$operatorId = other.getOperatorId();
        if (this$operatorId == null ? other$operatorId != null : !this$operatorId.equals(other$operatorId)) return false;
        final Object this$sourceType = this.getSourceType();
        final Object other$sourceType = other.getSourceType();
        if (this$sourceType == null ? other$sourceType != null : !this$sourceType.equals(other$sourceType)) return false;
        final Object this$admissionNo = this.getAdmissionNo();
        final Object other$admissionNo = other.getAdmissionNo();
        if (this$admissionNo == null ? other$admissionNo != null : !this$admissionNo.equals(other$admissionNo)) return false;
        final Object this$candidateName = this.getCandidateName();
        final Object other$candidateName = other.getCandidateName();
        if (this$candidateName == null ? other$candidateName != null : !this$candidateName.equals(other$candidateName)) return false;
        final Object this$paperTitle = this.getPaperTitle();
        final Object other$paperTitle = other.getPaperTitle();
        if (this$paperTitle == null ? other$paperTitle != null : !this$paperTitle.equals(other$paperTitle)) return false;
        final Object this$pageName = this.getPageName();
        final Object other$pageName = other.getPageName();
        if (this$pageName == null ? other$pageName != null : !this$pageName.equals(other$pageName)) return false;
        final Object this$operatorName = this.getOperatorName();
        final Object other$operatorName = other.getOperatorName();
        if (this$operatorName == null ? other$operatorName != null : !this$operatorName.equals(other$operatorName)) return false;
        final Object this$beforeSnapshot = this.getBeforeSnapshot();
        final Object other$beforeSnapshot = other.getBeforeSnapshot();
        if (this$beforeSnapshot == null ? other$beforeSnapshot != null : !this$beforeSnapshot.equals(other$beforeSnapshot)) return false;
        final Object this$afterSnapshot = this.getAfterSnapshot();
        final Object other$afterSnapshot = other.getAfterSnapshot();
        if (this$afterSnapshot == null ? other$afterSnapshot != null : !this$afterSnapshot.equals(other$afterSnapshot)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhySkillExamScoreLog;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $examId = this.getExamId();
        result = result * PRIME + ($examId == null ? 43 : $examId.hashCode());
        final Object $examUserId = this.getExamUserId();
        result = result * PRIME + ($examUserId == null ? 43 : $examUserId.hashCode());
        final Object $paperId = this.getPaperId();
        result = result * PRIME + ($paperId == null ? 43 : $paperId.hashCode());
        final Object $pageId = this.getPageId();
        result = result * PRIME + ($pageId == null ? 43 : $pageId.hashCode());
        final Object $operatorId = this.getOperatorId();
        result = result * PRIME + ($operatorId == null ? 43 : $operatorId.hashCode());
        final Object $sourceType = this.getSourceType();
        result = result * PRIME + ($sourceType == null ? 43 : $sourceType.hashCode());
        final Object $admissionNo = this.getAdmissionNo();
        result = result * PRIME + ($admissionNo == null ? 43 : $admissionNo.hashCode());
        final Object $candidateName = this.getCandidateName();
        result = result * PRIME + ($candidateName == null ? 43 : $candidateName.hashCode());
        final Object $paperTitle = this.getPaperTitle();
        result = result * PRIME + ($paperTitle == null ? 43 : $paperTitle.hashCode());
        final Object $pageName = this.getPageName();
        result = result * PRIME + ($pageName == null ? 43 : $pageName.hashCode());
        final Object $operatorName = this.getOperatorName();
        result = result * PRIME + ($operatorName == null ? 43 : $operatorName.hashCode());
        final Object $beforeSnapshot = this.getBeforeSnapshot();
        result = result * PRIME + ($beforeSnapshot == null ? 43 : $beforeSnapshot.hashCode());
        final Object $afterSnapshot = this.getAfterSnapshot();
        result = result * PRIME + ($afterSnapshot == null ? 43 : $afterSnapshot.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhySkillExamScoreLog(id=" + this.getId() + ", shId=" + this.getShId() + ", examId=" + this.getExamId() + ", examUserId=" + this.getExamUserId() + ", paperId=" + this.getPaperId() + ", pageId=" + this.getPageId() + ", operatorId=" + this.getOperatorId() + ", admissionNo=" + this.getAdmissionNo() + ", candidateName=" + this.getCandidateName() + ", paperTitle=" + this.getPaperTitle() + ", pageName=" + this.getPageName() + ", operatorName=" + this.getOperatorName() + ", sourceType=" + this.getSourceType() + ", beforeSnapshot=" + this.getBeforeSnapshot() + ", afterSnapshot=" + this.getAfterSnapshot() + ", createTime=" + this.getCreateTime() + ")";
    }
}
