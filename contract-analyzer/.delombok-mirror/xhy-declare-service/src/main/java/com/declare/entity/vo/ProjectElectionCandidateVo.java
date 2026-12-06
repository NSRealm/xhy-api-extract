package com.declare.entity.vo;

import java.math.BigDecimal;
import java.util.Map;

public class ProjectElectionCandidateVo {
    private Long subjectId;
    private Long recordId;
    private String declareNo;
    private String projectName;
    private String declarer;
    private Long projectTypeId;
    private Long resultTypeId;
    /**
     * 发起差额选举时的评审结果快照，亦作为排序依据
     */
    private String resultTypeName;
    private String resultTypeNameSnapshot;
    /**
     * 发生过评审结果修改时的当前结果
     */
    private String resultTypeNameAfterEdit;
    private Map<Long, Integer> optionCounts;
    private Integer totalVoteCount;
    private Integer sortOrder;
    private Long processId;
    private Integer processStatus;
    private Boolean eliminated;
    private Long roundId;
    private Integer roundStatus;
    private BigDecimal expertScore;
    private BigDecimal finalScore;

    public ProjectElectionCandidateVo() {
    }

    public Long getSubjectId() {
        return this.subjectId;
    }

    public Long getRecordId() {
        return this.recordId;
    }

    public String getDeclareNo() {
        return this.declareNo;
    }

    public String getProjectName() {
        return this.projectName;
    }

    public String getDeclarer() {
        return this.declarer;
    }

    public Long getProjectTypeId() {
        return this.projectTypeId;
    }

    public Long getResultTypeId() {
        return this.resultTypeId;
    }

    /**
     * 发起差额选举时的评审结果快照，亦作为排序依据
     */
    public String getResultTypeName() {
        return this.resultTypeName;
    }

    public String getResultTypeNameSnapshot() {
        return this.resultTypeNameSnapshot;
    }

    /**
     * 发生过评审结果修改时的当前结果
     */
    public String getResultTypeNameAfterEdit() {
        return this.resultTypeNameAfterEdit;
    }

    public Map<Long, Integer> getOptionCounts() {
        return this.optionCounts;
    }

    public Integer getTotalVoteCount() {
        return this.totalVoteCount;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public Long getProcessId() {
        return this.processId;
    }

    public Integer getProcessStatus() {
        return this.processStatus;
    }

    public Boolean getEliminated() {
        return this.eliminated;
    }

    public Long getRoundId() {
        return this.roundId;
    }

    public Integer getRoundStatus() {
        return this.roundStatus;
    }

    public BigDecimal getExpertScore() {
        return this.expertScore;
    }

    public BigDecimal getFinalScore() {
        return this.finalScore;
    }

    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    public void setRecordId(final Long recordId) {
        this.recordId = recordId;
    }

    public void setDeclareNo(final String declareNo) {
        this.declareNo = declareNo;
    }

    public void setProjectName(final String projectName) {
        this.projectName = projectName;
    }

    public void setDeclarer(final String declarer) {
        this.declarer = declarer;
    }

    public void setProjectTypeId(final Long projectTypeId) {
        this.projectTypeId = projectTypeId;
    }

    public void setResultTypeId(final Long resultTypeId) {
        this.resultTypeId = resultTypeId;
    }

    /**
     * 发起差额选举时的评审结果快照，亦作为排序依据
     */
    public void setResultTypeName(final String resultTypeName) {
        this.resultTypeName = resultTypeName;
    }

    public void setResultTypeNameSnapshot(final String resultTypeNameSnapshot) {
        this.resultTypeNameSnapshot = resultTypeNameSnapshot;
    }

    /**
     * 发生过评审结果修改时的当前结果
     */
    public void setResultTypeNameAfterEdit(final String resultTypeNameAfterEdit) {
        this.resultTypeNameAfterEdit = resultTypeNameAfterEdit;
    }

    public void setOptionCounts(final Map<Long, Integer> optionCounts) {
        this.optionCounts = optionCounts;
    }

    public void setTotalVoteCount(final Integer totalVoteCount) {
        this.totalVoteCount = totalVoteCount;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setProcessId(final Long processId) {
        this.processId = processId;
    }

    public void setProcessStatus(final Integer processStatus) {
        this.processStatus = processStatus;
    }

    public void setEliminated(final Boolean eliminated) {
        this.eliminated = eliminated;
    }

    public void setRoundId(final Long roundId) {
        this.roundId = roundId;
    }

    public void setRoundStatus(final Integer roundStatus) {
        this.roundStatus = roundStatus;
    }

    public void setExpertScore(final BigDecimal expertScore) {
        this.expertScore = expertScore;
    }

    public void setFinalScore(final BigDecimal finalScore) {
        this.finalScore = finalScore;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProjectElectionCandidateVo)) return false;
        final ProjectElectionCandidateVo other = (ProjectElectionCandidateVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$recordId = this.getRecordId();
        final Object other$recordId = other.getRecordId();
        if (this$recordId == null ? other$recordId != null : !this$recordId.equals(other$recordId)) return false;
        final Object this$projectTypeId = this.getProjectTypeId();
        final Object other$projectTypeId = other.getProjectTypeId();
        if (this$projectTypeId == null ? other$projectTypeId != null : !this$projectTypeId.equals(other$projectTypeId)) return false;
        final Object this$resultTypeId = this.getResultTypeId();
        final Object other$resultTypeId = other.getResultTypeId();
        if (this$resultTypeId == null ? other$resultTypeId != null : !this$resultTypeId.equals(other$resultTypeId)) return false;
        final Object this$totalVoteCount = this.getTotalVoteCount();
        final Object other$totalVoteCount = other.getTotalVoteCount();
        if (this$totalVoteCount == null ? other$totalVoteCount != null : !this$totalVoteCount.equals(other$totalVoteCount)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$processId = this.getProcessId();
        final Object other$processId = other.getProcessId();
        if (this$processId == null ? other$processId != null : !this$processId.equals(other$processId)) return false;
        final Object this$processStatus = this.getProcessStatus();
        final Object other$processStatus = other.getProcessStatus();
        if (this$processStatus == null ? other$processStatus != null : !this$processStatus.equals(other$processStatus)) return false;
        final Object this$eliminated = this.getEliminated();
        final Object other$eliminated = other.getEliminated();
        if (this$eliminated == null ? other$eliminated != null : !this$eliminated.equals(other$eliminated)) return false;
        final Object this$roundId = this.getRoundId();
        final Object other$roundId = other.getRoundId();
        if (this$roundId == null ? other$roundId != null : !this$roundId.equals(other$roundId)) return false;
        final Object this$roundStatus = this.getRoundStatus();
        final Object other$roundStatus = other.getRoundStatus();
        if (this$roundStatus == null ? other$roundStatus != null : !this$roundStatus.equals(other$roundStatus)) return false;
        final Object this$declareNo = this.getDeclareNo();
        final Object other$declareNo = other.getDeclareNo();
        if (this$declareNo == null ? other$declareNo != null : !this$declareNo.equals(other$declareNo)) return false;
        final Object this$projectName = this.getProjectName();
        final Object other$projectName = other.getProjectName();
        if (this$projectName == null ? other$projectName != null : !this$projectName.equals(other$projectName)) return false;
        final Object this$declarer = this.getDeclarer();
        final Object other$declarer = other.getDeclarer();
        if (this$declarer == null ? other$declarer != null : !this$declarer.equals(other$declarer)) return false;
        final Object this$resultTypeName = this.getResultTypeName();
        final Object other$resultTypeName = other.getResultTypeName();
        if (this$resultTypeName == null ? other$resultTypeName != null : !this$resultTypeName.equals(other$resultTypeName)) return false;
        final Object this$resultTypeNameSnapshot = this.getResultTypeNameSnapshot();
        final Object other$resultTypeNameSnapshot = other.getResultTypeNameSnapshot();
        if (this$resultTypeNameSnapshot == null ? other$resultTypeNameSnapshot != null : !this$resultTypeNameSnapshot.equals(other$resultTypeNameSnapshot)) return false;
        final Object this$resultTypeNameAfterEdit = this.getResultTypeNameAfterEdit();
        final Object other$resultTypeNameAfterEdit = other.getResultTypeNameAfterEdit();
        if (this$resultTypeNameAfterEdit == null ? other$resultTypeNameAfterEdit != null : !this$resultTypeNameAfterEdit.equals(other$resultTypeNameAfterEdit)) return false;
        final Object this$optionCounts = this.getOptionCounts();
        final Object other$optionCounts = other.getOptionCounts();
        if (this$optionCounts == null ? other$optionCounts != null : !this$optionCounts.equals(other$optionCounts)) return false;
        final Object this$expertScore = this.getExpertScore();
        final Object other$expertScore = other.getExpertScore();
        if (this$expertScore == null ? other$expertScore != null : !this$expertScore.equals(other$expertScore)) return false;
        final Object this$finalScore = this.getFinalScore();
        final Object other$finalScore = other.getFinalScore();
        if (this$finalScore == null ? other$finalScore != null : !this$finalScore.equals(other$finalScore)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProjectElectionCandidateVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $recordId = this.getRecordId();
        result = result * PRIME + ($recordId == null ? 43 : $recordId.hashCode());
        final Object $projectTypeId = this.getProjectTypeId();
        result = result * PRIME + ($projectTypeId == null ? 43 : $projectTypeId.hashCode());
        final Object $resultTypeId = this.getResultTypeId();
        result = result * PRIME + ($resultTypeId == null ? 43 : $resultTypeId.hashCode());
        final Object $totalVoteCount = this.getTotalVoteCount();
        result = result * PRIME + ($totalVoteCount == null ? 43 : $totalVoteCount.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $processId = this.getProcessId();
        result = result * PRIME + ($processId == null ? 43 : $processId.hashCode());
        final Object $processStatus = this.getProcessStatus();
        result = result * PRIME + ($processStatus == null ? 43 : $processStatus.hashCode());
        final Object $eliminated = this.getEliminated();
        result = result * PRIME + ($eliminated == null ? 43 : $eliminated.hashCode());
        final Object $roundId = this.getRoundId();
        result = result * PRIME + ($roundId == null ? 43 : $roundId.hashCode());
        final Object $roundStatus = this.getRoundStatus();
        result = result * PRIME + ($roundStatus == null ? 43 : $roundStatus.hashCode());
        final Object $declareNo = this.getDeclareNo();
        result = result * PRIME + ($declareNo == null ? 43 : $declareNo.hashCode());
        final Object $projectName = this.getProjectName();
        result = result * PRIME + ($projectName == null ? 43 : $projectName.hashCode());
        final Object $declarer = this.getDeclarer();
        result = result * PRIME + ($declarer == null ? 43 : $declarer.hashCode());
        final Object $resultTypeName = this.getResultTypeName();
        result = result * PRIME + ($resultTypeName == null ? 43 : $resultTypeName.hashCode());
        final Object $resultTypeNameSnapshot = this.getResultTypeNameSnapshot();
        result = result * PRIME + ($resultTypeNameSnapshot == null ? 43 : $resultTypeNameSnapshot.hashCode());
        final Object $resultTypeNameAfterEdit = this.getResultTypeNameAfterEdit();
        result = result * PRIME + ($resultTypeNameAfterEdit == null ? 43 : $resultTypeNameAfterEdit.hashCode());
        final Object $optionCounts = this.getOptionCounts();
        result = result * PRIME + ($optionCounts == null ? 43 : $optionCounts.hashCode());
        final Object $expertScore = this.getExpertScore();
        result = result * PRIME + ($expertScore == null ? 43 : $expertScore.hashCode());
        final Object $finalScore = this.getFinalScore();
        result = result * PRIME + ($finalScore == null ? 43 : $finalScore.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProjectElectionCandidateVo(subjectId=" + this.getSubjectId() + ", recordId=" + this.getRecordId() + ", declareNo=" + this.getDeclareNo() + ", projectName=" + this.getProjectName() + ", declarer=" + this.getDeclarer() + ", projectTypeId=" + this.getProjectTypeId() + ", resultTypeId=" + this.getResultTypeId() + ", resultTypeName=" + this.getResultTypeName() + ", resultTypeNameSnapshot=" + this.getResultTypeNameSnapshot() + ", resultTypeNameAfterEdit=" + this.getResultTypeNameAfterEdit() + ", optionCounts=" + this.getOptionCounts() + ", totalVoteCount=" + this.getTotalVoteCount() + ", sortOrder=" + this.getSortOrder() + ", processId=" + this.getProcessId() + ", processStatus=" + this.getProcessStatus() + ", eliminated=" + this.getEliminated() + ", roundId=" + this.getRoundId() + ", roundStatus=" + this.getRoundStatus() + ", expertScore=" + this.getExpertScore() + ", finalScore=" + this.getFinalScore() + ")";
    }
}
