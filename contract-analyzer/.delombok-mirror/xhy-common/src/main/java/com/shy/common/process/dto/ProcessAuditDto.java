package com.shy.common.process.dto;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.util.FormAnswerUtils;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author lxl
 * @Description 流程审核dto
 * @createTime 2024年02月18日 10:36:00
 */
public class ProcessAuditDto {
    private Integer shId;
    @NotNull(message = "auditStatus不能为空")
    private Integer auditStatus;
    private Long processId;
    private Long formId;
    /**
     * 上传本身不归档，审核成功时与本次日志一同保存。
     */
    private String formFile;
    private Long subjectId;
    private String nodeType;
    private String signUrl;
    private String auditRemark;
    private String auditResultType;
    private Long userId;
    private Long auditCompany;
    /**
     * 是否是专家评审校对
     */
    private Boolean isChecker;
    /**
     * 项目申报-结果类型id
     */
    private Long resultTypeId;
    /**
     * 表单内容
     */
    private List<FormPageBo> pageAnswers;
    /**
     * 当前要处理的节点id 如传参则进行校验
     */
    private Long curNodeId;
    /**
     * 材料审核退回时，有问题的字段标记（auditStatus=-1 时可选传入）
     */
    private List<MaterialRejectFieldMarkDto> rejectFieldMarks;
    /**
     * 4.6可删
     */
    private List<FormFieldBo> answer;

    /**
     * 4.6可删
     */
    public List<FormPageBo> getPageAnswers() {
        if (pageAnswers == null) {
            return FormAnswerUtils.transField2Page(formId, answer);
        }
        return pageAnswers;
    }

    public Long getProcessId() {
        return processId == null ? formId : processId;
    }

    public ProcessAuditDto(Long processId, Long userId, Integer auditStatus, String auditRemark) {
        this.processId = processId;
        this.userId = userId;
        this.auditStatus = auditStatus;
        this.auditRemark = auditRemark;
    }

    /**
     * 自动通过时使用这个构造器
     * @param processId 流程id
     * @param auditRemark 审核备注
     */
    public ProcessAuditDto(Long processId, String auditRemark) {
        this.processId = processId;
        this.userId = -1L;
        this.auditStatus = 1;
        this.auditRemark = auditRemark;
    }


    public static class ProcessAuditDtoBuilder {
        private Integer shId;
        private Integer auditStatus;
        private Long processId;
        private Long formId;
        private String formFile;
        private Long subjectId;
        private String nodeType;
        private String signUrl;
        private String auditRemark;
        private String auditResultType;
        private Long userId;
        private Long auditCompany;
        private Boolean isChecker;
        private Long resultTypeId;
        private List<FormPageBo> pageAnswers;
        private Long curNodeId;
        private List<MaterialRejectFieldMarkDto> rejectFieldMarks;
        private List<FormFieldBo> answer;

        ProcessAuditDtoBuilder() {
        }

        /**
         * @return {@code this}.
         */
        public ProcessAuditDto.ProcessAuditDtoBuilder shId(final Integer shId) {
            this.shId = shId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ProcessAuditDto.ProcessAuditDtoBuilder auditStatus(final Integer auditStatus) {
            this.auditStatus = auditStatus;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ProcessAuditDto.ProcessAuditDtoBuilder processId(final Long processId) {
            this.processId = processId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ProcessAuditDto.ProcessAuditDtoBuilder formId(final Long formId) {
            this.formId = formId;
            return this;
        }

        /**
         * 上传本身不归档，审核成功时与本次日志一同保存。
         * @return {@code this}.
         */
        public ProcessAuditDto.ProcessAuditDtoBuilder formFile(final String formFile) {
            this.formFile = formFile;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ProcessAuditDto.ProcessAuditDtoBuilder subjectId(final Long subjectId) {
            this.subjectId = subjectId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ProcessAuditDto.ProcessAuditDtoBuilder nodeType(final String nodeType) {
            this.nodeType = nodeType;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ProcessAuditDto.ProcessAuditDtoBuilder signUrl(final String signUrl) {
            this.signUrl = signUrl;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ProcessAuditDto.ProcessAuditDtoBuilder auditRemark(final String auditRemark) {
            this.auditRemark = auditRemark;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ProcessAuditDto.ProcessAuditDtoBuilder auditResultType(final String auditResultType) {
            this.auditResultType = auditResultType;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ProcessAuditDto.ProcessAuditDtoBuilder userId(final Long userId) {
            this.userId = userId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ProcessAuditDto.ProcessAuditDtoBuilder auditCompany(final Long auditCompany) {
            this.auditCompany = auditCompany;
            return this;
        }

        /**
         * 是否是专家评审校对
         * @return {@code this}.
         */
        public ProcessAuditDto.ProcessAuditDtoBuilder isChecker(final Boolean isChecker) {
            this.isChecker = isChecker;
            return this;
        }

        /**
         * 项目申报-结果类型id
         * @return {@code this}.
         */
        public ProcessAuditDto.ProcessAuditDtoBuilder resultTypeId(final Long resultTypeId) {
            this.resultTypeId = resultTypeId;
            return this;
        }

        /**
         * 表单内容
         * @return {@code this}.
         */
        public ProcessAuditDto.ProcessAuditDtoBuilder pageAnswers(final List<FormPageBo> pageAnswers) {
            this.pageAnswers = pageAnswers;
            return this;
        }

        /**
         * 当前要处理的节点id 如传参则进行校验
         * @return {@code this}.
         */
        public ProcessAuditDto.ProcessAuditDtoBuilder curNodeId(final Long curNodeId) {
            this.curNodeId = curNodeId;
            return this;
        }

        /**
         * 材料审核退回时，有问题的字段标记（auditStatus=-1 时可选传入）
         * @return {@code this}.
         */
        public ProcessAuditDto.ProcessAuditDtoBuilder rejectFieldMarks(final List<MaterialRejectFieldMarkDto> rejectFieldMarks) {
            this.rejectFieldMarks = rejectFieldMarks;
            return this;
        }

        /**
         * 4.6可删
         * @return {@code this}.
         */
        public ProcessAuditDto.ProcessAuditDtoBuilder answer(final List<FormFieldBo> answer) {
            this.answer = answer;
            return this;
        }

        public ProcessAuditDto build() {
            return new ProcessAuditDto(this.shId, this.auditStatus, this.processId, this.formId, this.formFile, this.subjectId, this.nodeType, this.signUrl, this.auditRemark, this.auditResultType, this.userId, this.auditCompany, this.isChecker, this.resultTypeId, this.pageAnswers, this.curNodeId, this.rejectFieldMarks, this.answer);
        }

        @Override
        public String toString() {
            return "ProcessAuditDto.ProcessAuditDtoBuilder(shId=" + this.shId + ", auditStatus=" + this.auditStatus + ", processId=" + this.processId + ", formId=" + this.formId + ", formFile=" + this.formFile + ", subjectId=" + this.subjectId + ", nodeType=" + this.nodeType + ", signUrl=" + this.signUrl + ", auditRemark=" + this.auditRemark + ", auditResultType=" + this.auditResultType + ", userId=" + this.userId + ", auditCompany=" + this.auditCompany + ", isChecker=" + this.isChecker + ", resultTypeId=" + this.resultTypeId + ", pageAnswers=" + this.pageAnswers + ", curNodeId=" + this.curNodeId + ", rejectFieldMarks=" + this.rejectFieldMarks + ", answer=" + this.answer + ")";
        }
    }

    public static ProcessAuditDto.ProcessAuditDtoBuilder builder() {
        return new ProcessAuditDto.ProcessAuditDtoBuilder();
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    public Long getFormId() {
        return this.formId;
    }

    /**
     * 上传本身不归档，审核成功时与本次日志一同保存。
     */
    public String getFormFile() {
        return this.formFile;
    }

    public Long getSubjectId() {
        return this.subjectId;
    }

    public String getNodeType() {
        return this.nodeType;
    }

    public String getSignUrl() {
        return this.signUrl;
    }

    public String getAuditRemark() {
        return this.auditRemark;
    }

    public String getAuditResultType() {
        return this.auditResultType;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Long getAuditCompany() {
        return this.auditCompany;
    }

    /**
     * 是否是专家评审校对
     */
    public Boolean getIsChecker() {
        return this.isChecker;
    }

    /**
     * 项目申报-结果类型id
     */
    public Long getResultTypeId() {
        return this.resultTypeId;
    }

    /**
     * 当前要处理的节点id 如传参则进行校验
     */
    public Long getCurNodeId() {
        return this.curNodeId;
    }

    /**
     * 材料审核退回时，有问题的字段标记（auditStatus=-1 时可选传入）
     */
    public List<MaterialRejectFieldMarkDto> getRejectFieldMarks() {
        return this.rejectFieldMarks;
    }

    /**
     * 4.6可删
     */
    public List<FormFieldBo> getAnswer() {
        return this.answer;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    public void setProcessId(final Long processId) {
        this.processId = processId;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    /**
     * 上传本身不归档，审核成功时与本次日志一同保存。
     */
    public void setFormFile(final String formFile) {
        this.formFile = formFile;
    }

    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    public void setNodeType(final String nodeType) {
        this.nodeType = nodeType;
    }

    public void setSignUrl(final String signUrl) {
        this.signUrl = signUrl;
    }

    public void setAuditRemark(final String auditRemark) {
        this.auditRemark = auditRemark;
    }

    public void setAuditResultType(final String auditResultType) {
        this.auditResultType = auditResultType;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setAuditCompany(final Long auditCompany) {
        this.auditCompany = auditCompany;
    }

    /**
     * 是否是专家评审校对
     */
    public void setIsChecker(final Boolean isChecker) {
        this.isChecker = isChecker;
    }

    /**
     * 项目申报-结果类型id
     */
    public void setResultTypeId(final Long resultTypeId) {
        this.resultTypeId = resultTypeId;
    }

    /**
     * 表单内容
     */
    public void setPageAnswers(final List<FormPageBo> pageAnswers) {
        this.pageAnswers = pageAnswers;
    }

    /**
     * 当前要处理的节点id 如传参则进行校验
     */
    public void setCurNodeId(final Long curNodeId) {
        this.curNodeId = curNodeId;
    }

    /**
     * 材料审核退回时，有问题的字段标记（auditStatus=-1 时可选传入）
     */
    public void setRejectFieldMarks(final List<MaterialRejectFieldMarkDto> rejectFieldMarks) {
        this.rejectFieldMarks = rejectFieldMarks;
    }

    /**
     * 4.6可删
     */
    public void setAnswer(final List<FormFieldBo> answer) {
        this.answer = answer;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProcessAuditDto)) return false;
        final ProcessAuditDto other = (ProcessAuditDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$processId = this.getProcessId();
        final Object other$processId = other.getProcessId();
        if (this$processId == null ? other$processId != null : !this$processId.equals(other$processId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$auditCompany = this.getAuditCompany();
        final Object other$auditCompany = other.getAuditCompany();
        if (this$auditCompany == null ? other$auditCompany != null : !this$auditCompany.equals(other$auditCompany)) return false;
        final Object this$isChecker = this.getIsChecker();
        final Object other$isChecker = other.getIsChecker();
        if (this$isChecker == null ? other$isChecker != null : !this$isChecker.equals(other$isChecker)) return false;
        final Object this$resultTypeId = this.getResultTypeId();
        final Object other$resultTypeId = other.getResultTypeId();
        if (this$resultTypeId == null ? other$resultTypeId != null : !this$resultTypeId.equals(other$resultTypeId)) return false;
        final Object this$curNodeId = this.getCurNodeId();
        final Object other$curNodeId = other.getCurNodeId();
        if (this$curNodeId == null ? other$curNodeId != null : !this$curNodeId.equals(other$curNodeId)) return false;
        final Object this$formFile = this.getFormFile();
        final Object other$formFile = other.getFormFile();
        if (this$formFile == null ? other$formFile != null : !this$formFile.equals(other$formFile)) return false;
        final Object this$nodeType = this.getNodeType();
        final Object other$nodeType = other.getNodeType();
        if (this$nodeType == null ? other$nodeType != null : !this$nodeType.equals(other$nodeType)) return false;
        final Object this$signUrl = this.getSignUrl();
        final Object other$signUrl = other.getSignUrl();
        if (this$signUrl == null ? other$signUrl != null : !this$signUrl.equals(other$signUrl)) return false;
        final Object this$auditRemark = this.getAuditRemark();
        final Object other$auditRemark = other.getAuditRemark();
        if (this$auditRemark == null ? other$auditRemark != null : !this$auditRemark.equals(other$auditRemark)) return false;
        final Object this$auditResultType = this.getAuditResultType();
        final Object other$auditResultType = other.getAuditResultType();
        if (this$auditResultType == null ? other$auditResultType != null : !this$auditResultType.equals(other$auditResultType)) return false;
        final Object this$pageAnswers = this.getPageAnswers();
        final Object other$pageAnswers = other.getPageAnswers();
        if (this$pageAnswers == null ? other$pageAnswers != null : !this$pageAnswers.equals(other$pageAnswers)) return false;
        final Object this$rejectFieldMarks = this.getRejectFieldMarks();
        final Object other$rejectFieldMarks = other.getRejectFieldMarks();
        if (this$rejectFieldMarks == null ? other$rejectFieldMarks != null : !this$rejectFieldMarks.equals(other$rejectFieldMarks)) return false;
        final Object this$answer = this.getAnswer();
        final Object other$answer = other.getAnswer();
        if (this$answer == null ? other$answer != null : !this$answer.equals(other$answer)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProcessAuditDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $processId = this.getProcessId();
        result = result * PRIME + ($processId == null ? 43 : $processId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $auditCompany = this.getAuditCompany();
        result = result * PRIME + ($auditCompany == null ? 43 : $auditCompany.hashCode());
        final Object $isChecker = this.getIsChecker();
        result = result * PRIME + ($isChecker == null ? 43 : $isChecker.hashCode());
        final Object $resultTypeId = this.getResultTypeId();
        result = result * PRIME + ($resultTypeId == null ? 43 : $resultTypeId.hashCode());
        final Object $curNodeId = this.getCurNodeId();
        result = result * PRIME + ($curNodeId == null ? 43 : $curNodeId.hashCode());
        final Object $formFile = this.getFormFile();
        result = result * PRIME + ($formFile == null ? 43 : $formFile.hashCode());
        final Object $nodeType = this.getNodeType();
        result = result * PRIME + ($nodeType == null ? 43 : $nodeType.hashCode());
        final Object $signUrl = this.getSignUrl();
        result = result * PRIME + ($signUrl == null ? 43 : $signUrl.hashCode());
        final Object $auditRemark = this.getAuditRemark();
        result = result * PRIME + ($auditRemark == null ? 43 : $auditRemark.hashCode());
        final Object $auditResultType = this.getAuditResultType();
        result = result * PRIME + ($auditResultType == null ? 43 : $auditResultType.hashCode());
        final Object $pageAnswers = this.getPageAnswers();
        result = result * PRIME + ($pageAnswers == null ? 43 : $pageAnswers.hashCode());
        final Object $rejectFieldMarks = this.getRejectFieldMarks();
        result = result * PRIME + ($rejectFieldMarks == null ? 43 : $rejectFieldMarks.hashCode());
        final Object $answer = this.getAnswer();
        result = result * PRIME + ($answer == null ? 43 : $answer.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProcessAuditDto(shId=" + this.getShId() + ", auditStatus=" + this.getAuditStatus() + ", processId=" + this.getProcessId() + ", formId=" + this.getFormId() + ", formFile=" + this.getFormFile() + ", subjectId=" + this.getSubjectId() + ", nodeType=" + this.getNodeType() + ", signUrl=" + this.getSignUrl() + ", auditRemark=" + this.getAuditRemark() + ", auditResultType=" + this.getAuditResultType() + ", userId=" + this.getUserId() + ", auditCompany=" + this.getAuditCompany() + ", isChecker=" + this.getIsChecker() + ", resultTypeId=" + this.getResultTypeId() + ", pageAnswers=" + this.getPageAnswers() + ", curNodeId=" + this.getCurNodeId() + ", rejectFieldMarks=" + this.getRejectFieldMarks() + ", answer=" + this.getAnswer() + ")";
    }

    public ProcessAuditDto() {
    }

    public ProcessAuditDto(final Integer shId, final Integer auditStatus, final Long processId, final Long formId, final String formFile, final Long subjectId, final String nodeType, final String signUrl, final String auditRemark, final String auditResultType, final Long userId, final Long auditCompany, final Boolean isChecker, final Long resultTypeId, final List<FormPageBo> pageAnswers, final Long curNodeId, final List<MaterialRejectFieldMarkDto> rejectFieldMarks, final List<FormFieldBo> answer) {
        this.shId = shId;
        this.auditStatus = auditStatus;
        this.processId = processId;
        this.formId = formId;
        this.formFile = formFile;
        this.subjectId = subjectId;
        this.nodeType = nodeType;
        this.signUrl = signUrl;
        this.auditRemark = auditRemark;
        this.auditResultType = auditResultType;
        this.userId = userId;
        this.auditCompany = auditCompany;
        this.isChecker = isChecker;
        this.resultTypeId = resultTypeId;
        this.pageAnswers = pageAnswers;
        this.curNodeId = curNodeId;
        this.rejectFieldMarks = rejectFieldMarks;
        this.answer = answer;
    }
}
