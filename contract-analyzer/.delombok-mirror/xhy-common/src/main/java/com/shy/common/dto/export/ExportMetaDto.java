package com.shy.common.dto.export;

import io.swagger.v3.oas.annotations.Hidden;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

public class ExportMetaDto extends ExportDto {
    @NotNull(message = "shId不能为空")
    private Integer shId;
    @NotNull(message = "subjectId不能为空")
    private Long subjectId;
    private List<Long> recordId;
    private Boolean needAttachments = false;
    /**
     * 主体目录名称
     * 项目类：项目名称+申报单位
     * 人才类：姓名+所在单位
     * 集体类：单位名称
     */
    @Hidden
    private String declarerDirectoryName;
    /**
     * 提交时间
     */
    @Hidden
    private Date submitTime;

    public ExportMetaDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getSubjectId() {
        return this.subjectId;
    }

    public List<Long> getRecordId() {
        return this.recordId;
    }

    public Boolean getNeedAttachments() {
        return this.needAttachments;
    }

    /**
     * 主体目录名称
     * 项目类：项目名称+申报单位
     * 人才类：姓名+所在单位
     * 集体类：单位名称
     */
    public String getDeclarerDirectoryName() {
        return this.declarerDirectoryName;
    }

    /**
     * 提交时间
     */
    public Date getSubmitTime() {
        return this.submitTime;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    public void setRecordId(final List<Long> recordId) {
        this.recordId = recordId;
    }

    public void setNeedAttachments(final Boolean needAttachments) {
        this.needAttachments = needAttachments;
    }

    /**
     * 主体目录名称
     * 项目类：项目名称+申报单位
     * 人才类：姓名+所在单位
     * 集体类：单位名称
     */
    public void setDeclarerDirectoryName(final String declarerDirectoryName) {
        this.declarerDirectoryName = declarerDirectoryName;
    }

    /**
     * 提交时间
     */
    public void setSubmitTime(final Date submitTime) {
        this.submitTime = submitTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ExportMetaDto)) return false;
        final ExportMetaDto other = (ExportMetaDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$needAttachments = this.getNeedAttachments();
        final Object other$needAttachments = other.getNeedAttachments();
        if (this$needAttachments == null ? other$needAttachments != null : !this$needAttachments.equals(other$needAttachments)) return false;
        final Object this$recordId = this.getRecordId();
        final Object other$recordId = other.getRecordId();
        if (this$recordId == null ? other$recordId != null : !this$recordId.equals(other$recordId)) return false;
        final Object this$declarerDirectoryName = this.getDeclarerDirectoryName();
        final Object other$declarerDirectoryName = other.getDeclarerDirectoryName();
        if (this$declarerDirectoryName == null ? other$declarerDirectoryName != null : !this$declarerDirectoryName.equals(other$declarerDirectoryName)) return false;
        final Object this$submitTime = this.getSubmitTime();
        final Object other$submitTime = other.getSubmitTime();
        if (this$submitTime == null ? other$submitTime != null : !this$submitTime.equals(other$submitTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ExportMetaDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $needAttachments = this.getNeedAttachments();
        result = result * PRIME + ($needAttachments == null ? 43 : $needAttachments.hashCode());
        final Object $recordId = this.getRecordId();
        result = result * PRIME + ($recordId == null ? 43 : $recordId.hashCode());
        final Object $declarerDirectoryName = this.getDeclarerDirectoryName();
        result = result * PRIME + ($declarerDirectoryName == null ? 43 : $declarerDirectoryName.hashCode());
        final Object $submitTime = this.getSubmitTime();
        result = result * PRIME + ($submitTime == null ? 43 : $submitTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ExportMetaDto(shId=" + this.getShId() + ", subjectId=" + this.getSubjectId() + ", recordId=" + this.getRecordId() + ", needAttachments=" + this.getNeedAttachments() + ", declarerDirectoryName=" + this.getDeclarerDirectoryName() + ", submitTime=" + this.getSubmitTime() + ")";
    }
}
