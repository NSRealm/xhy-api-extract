package com.shy.common.dto.export;

import java.util.List;

public class BatchExamResultExportDto extends ExportDto {
    private Integer shId;
    /**
     * 成绩主体id：考试id / 培训课程id / 继续教育id
     */
    private Long subjectId;
    /**
     * 报名类型：考试3 / 培训2 / 继续教育5，与成绩列表页面来源一致
     */
    private Integer subType;
    private Integer examType;
    private List<Long> resultIds;
    private String keyword;
    private Boolean pass;

    public BatchExamResultExportDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 成绩主体id：考试id / 培训课程id / 继续教育id
     */
    public Long getSubjectId() {
        return this.subjectId;
    }

    /**
     * 报名类型：考试3 / 培训2 / 继续教育5，与成绩列表页面来源一致
     */
    public Integer getSubType() {
        return this.subType;
    }

    public Integer getExamType() {
        return this.examType;
    }

    public List<Long> getResultIds() {
        return this.resultIds;
    }

    public String getKeyword() {
        return this.keyword;
    }

    public Boolean getPass() {
        return this.pass;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 成绩主体id：考试id / 培训课程id / 继续教育id
     */
    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    /**
     * 报名类型：考试3 / 培训2 / 继续教育5，与成绩列表页面来源一致
     */
    public void setSubType(final Integer subType) {
        this.subType = subType;
    }

    public void setExamType(final Integer examType) {
        this.examType = examType;
    }

    public void setResultIds(final List<Long> resultIds) {
        this.resultIds = resultIds;
    }

    public void setKeyword(final String keyword) {
        this.keyword = keyword;
    }

    public void setPass(final Boolean pass) {
        this.pass = pass;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof BatchExamResultExportDto)) return false;
        final BatchExamResultExportDto other = (BatchExamResultExportDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$subType = this.getSubType();
        final Object other$subType = other.getSubType();
        if (this$subType == null ? other$subType != null : !this$subType.equals(other$subType)) return false;
        final Object this$examType = this.getExamType();
        final Object other$examType = other.getExamType();
        if (this$examType == null ? other$examType != null : !this$examType.equals(other$examType)) return false;
        final Object this$pass = this.getPass();
        final Object other$pass = other.getPass();
        if (this$pass == null ? other$pass != null : !this$pass.equals(other$pass)) return false;
        final Object this$resultIds = this.getResultIds();
        final Object other$resultIds = other.getResultIds();
        if (this$resultIds == null ? other$resultIds != null : !this$resultIds.equals(other$resultIds)) return false;
        final Object this$keyword = this.getKeyword();
        final Object other$keyword = other.getKeyword();
        if (this$keyword == null ? other$keyword != null : !this$keyword.equals(other$keyword)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof BatchExamResultExportDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $subType = this.getSubType();
        result = result * PRIME + ($subType == null ? 43 : $subType.hashCode());
        final Object $examType = this.getExamType();
        result = result * PRIME + ($examType == null ? 43 : $examType.hashCode());
        final Object $pass = this.getPass();
        result = result * PRIME + ($pass == null ? 43 : $pass.hashCode());
        final Object $resultIds = this.getResultIds();
        result = result * PRIME + ($resultIds == null ? 43 : $resultIds.hashCode());
        final Object $keyword = this.getKeyword();
        result = result * PRIME + ($keyword == null ? 43 : $keyword.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "BatchExamResultExportDto(shId=" + this.getShId() + ", subjectId=" + this.getSubjectId() + ", subType=" + this.getSubType() + ", examType=" + this.getExamType() + ", resultIds=" + this.getResultIds() + ", keyword=" + this.getKeyword() + ", pass=" + this.getPass() + ")";
    }
}
