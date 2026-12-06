package com.shy.common.process.dto;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.util.FormAnswerUtils;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author lxl
 * @Description 流程批量审核 dto：同一操作 + 同一套表单答案，逐条复用到 ProcessAuditDto。
 * @createTime 2024年02月18日 10:36:00
 */
public class ProcessBatchAuditDto {
    private Integer shId;
    @NotNull(message = "auditStatus不能为空")
    private Integer auditStatus;
    @NotEmpty(message = "processIds不能为空")
    private List<Long> processIds;
    private String auditRemark;
    private String auditResultType;
    private Long userId;
    /**
     * 审批节点表单 id（与单条审核一致：pageAnswers 为空时可用于 answer → page 转换）
     */
    private Long formId;
    private String signUrl;
    /**
     * 单位审核场景：操作单位 id（与 ProcessAuditDto 对齐）
     */
    private Long auditCompany;
    /**
     * 是否是专家评审校对
     */
    private Boolean isChecker;
    /**
     * 项目申报-结果类型 id
     */
    private Long resultTypeId;
    /**
     * 表单内容（可与 answer 二选一传入方式同 ProcessAuditDto）
     */
    private List<FormPageBo> pageAnswers;
    /**
     * 当前节点 id（传入则与各流程实例校验必须一致）
     */
    private Long curNodeId;
    /**
     * 材料审核退回时有问题的字段标记
     */
    private List<MaterialRejectFieldMarkDto> rejectFieldMarks;
    /**
     * 扁平字段答案（可选，与 ProcessAuditDto 兜底逻辑一致）
     */
    private List<FormFieldBo> answer;

    /**
     * 与同名单条 ProcessAuditDto 一致：优先 pageAnswers，否则用 formId + answer 兜底。
     */
    public List<FormPageBo> getPageAnswers() {
        if (pageAnswers != null) {
            return pageAnswers;
        }
        return FormAnswerUtils.transField2Page(formId, answer);
    }


    public static class ProcessBatchAuditDtoBuilder {
        private Integer shId;
        private Integer auditStatus;
        private List<Long> processIds;
        private String auditRemark;
        private String auditResultType;
        private Long userId;
        private Long formId;
        private String signUrl;
        private Long auditCompany;
        private Boolean isChecker;
        private Long resultTypeId;
        private List<FormPageBo> pageAnswers;
        private Long curNodeId;
        private List<MaterialRejectFieldMarkDto> rejectFieldMarks;
        private List<FormFieldBo> answer;

        ProcessBatchAuditDtoBuilder() {
        }

        /**
         * @return {@code this}.
         */
        public ProcessBatchAuditDto.ProcessBatchAuditDtoBuilder shId(final Integer shId) {
            this.shId = shId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ProcessBatchAuditDto.ProcessBatchAuditDtoBuilder auditStatus(final Integer auditStatus) {
            this.auditStatus = auditStatus;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ProcessBatchAuditDto.ProcessBatchAuditDtoBuilder processIds(final List<Long> processIds) {
            this.processIds = processIds;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ProcessBatchAuditDto.ProcessBatchAuditDtoBuilder auditRemark(final String auditRemark) {
            this.auditRemark = auditRemark;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ProcessBatchAuditDto.ProcessBatchAuditDtoBuilder auditResultType(final String auditResultType) {
            this.auditResultType = auditResultType;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ProcessBatchAuditDto.ProcessBatchAuditDtoBuilder userId(final Long userId) {
            this.userId = userId;
            return this;
        }

        /**
         * 审批节点表单 id（与单条审核一致：pageAnswers 为空时可用于 answer → page 转换）
         * @return {@code this}.
         */
        public ProcessBatchAuditDto.ProcessBatchAuditDtoBuilder formId(final Long formId) {
            this.formId = formId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ProcessBatchAuditDto.ProcessBatchAuditDtoBuilder signUrl(final String signUrl) {
            this.signUrl = signUrl;
            return this;
        }

        /**
         * 单位审核场景：操作单位 id（与 ProcessAuditDto 对齐）
         * @return {@code this}.
         */
        public ProcessBatchAuditDto.ProcessBatchAuditDtoBuilder auditCompany(final Long auditCompany) {
            this.auditCompany = auditCompany;
            return this;
        }

        /**
         * 是否是专家评审校对
         * @return {@code this}.
         */
        public ProcessBatchAuditDto.ProcessBatchAuditDtoBuilder isChecker(final Boolean isChecker) {
            this.isChecker = isChecker;
            return this;
        }

        /**
         * 项目申报-结果类型 id
         * @return {@code this}.
         */
        public ProcessBatchAuditDto.ProcessBatchAuditDtoBuilder resultTypeId(final Long resultTypeId) {
            this.resultTypeId = resultTypeId;
            return this;
        }

        /**
         * 表单内容（可与 answer 二选一传入方式同 ProcessAuditDto）
         * @return {@code this}.
         */
        public ProcessBatchAuditDto.ProcessBatchAuditDtoBuilder pageAnswers(final List<FormPageBo> pageAnswers) {
            this.pageAnswers = pageAnswers;
            return this;
        }

        /**
         * 当前节点 id（传入则与各流程实例校验必须一致）
         * @return {@code this}.
         */
        public ProcessBatchAuditDto.ProcessBatchAuditDtoBuilder curNodeId(final Long curNodeId) {
            this.curNodeId = curNodeId;
            return this;
        }

        /**
         * 材料审核退回时有问题的字段标记
         * @return {@code this}.
         */
        public ProcessBatchAuditDto.ProcessBatchAuditDtoBuilder rejectFieldMarks(final List<MaterialRejectFieldMarkDto> rejectFieldMarks) {
            this.rejectFieldMarks = rejectFieldMarks;
            return this;
        }

        /**
         * 扁平字段答案（可选，与 ProcessAuditDto 兜底逻辑一致）
         * @return {@code this}.
         */
        public ProcessBatchAuditDto.ProcessBatchAuditDtoBuilder answer(final List<FormFieldBo> answer) {
            this.answer = answer;
            return this;
        }

        public ProcessBatchAuditDto build() {
            return new ProcessBatchAuditDto(this.shId, this.auditStatus, this.processIds, this.auditRemark, this.auditResultType, this.userId, this.formId, this.signUrl, this.auditCompany, this.isChecker, this.resultTypeId, this.pageAnswers, this.curNodeId, this.rejectFieldMarks, this.answer);
        }

        @Override
        public String toString() {
            return "ProcessBatchAuditDto.ProcessBatchAuditDtoBuilder(shId=" + this.shId + ", auditStatus=" + this.auditStatus + ", processIds=" + this.processIds + ", auditRemark=" + this.auditRemark + ", auditResultType=" + this.auditResultType + ", userId=" + this.userId + ", formId=" + this.formId + ", signUrl=" + this.signUrl + ", auditCompany=" + this.auditCompany + ", isChecker=" + this.isChecker + ", resultTypeId=" + this.resultTypeId + ", pageAnswers=" + this.pageAnswers + ", curNodeId=" + this.curNodeId + ", rejectFieldMarks=" + this.rejectFieldMarks + ", answer=" + this.answer + ")";
        }
    }

    public static ProcessBatchAuditDto.ProcessBatchAuditDtoBuilder builder() {
        return new ProcessBatchAuditDto.ProcessBatchAuditDtoBuilder();
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    public List<Long> getProcessIds() {
        return this.processIds;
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

    /**
     * 审批节点表单 id（与单条审核一致：pageAnswers 为空时可用于 answer → page 转换）
     */
    public Long getFormId() {
        return this.formId;
    }

    public String getSignUrl() {
        return this.signUrl;
    }

    /**
     * 单位审核场景：操作单位 id（与 ProcessAuditDto 对齐）
     */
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
     * 项目申报-结果类型 id
     */
    public Long getResultTypeId() {
        return this.resultTypeId;
    }

    /**
     * 当前节点 id（传入则与各流程实例校验必须一致）
     */
    public Long getCurNodeId() {
        return this.curNodeId;
    }

    /**
     * 材料审核退回时有问题的字段标记
     */
    public List<MaterialRejectFieldMarkDto> getRejectFieldMarks() {
        return this.rejectFieldMarks;
    }

    /**
     * 扁平字段答案（可选，与 ProcessAuditDto 兜底逻辑一致）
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

    public void setProcessIds(final List<Long> processIds) {
        this.processIds = processIds;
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

    /**
     * 审批节点表单 id（与单条审核一致：pageAnswers 为空时可用于 answer → page 转换）
     */
    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    public void setSignUrl(final String signUrl) {
        this.signUrl = signUrl;
    }

    /**
     * 单位审核场景：操作单位 id（与 ProcessAuditDto 对齐）
     */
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
     * 项目申报-结果类型 id
     */
    public void setResultTypeId(final Long resultTypeId) {
        this.resultTypeId = resultTypeId;
    }

    /**
     * 表单内容（可与 answer 二选一传入方式同 ProcessAuditDto）
     */
    public void setPageAnswers(final List<FormPageBo> pageAnswers) {
        this.pageAnswers = pageAnswers;
    }

    /**
     * 当前节点 id（传入则与各流程实例校验必须一致）
     */
    public void setCurNodeId(final Long curNodeId) {
        this.curNodeId = curNodeId;
    }

    /**
     * 材料审核退回时有问题的字段标记
     */
    public void setRejectFieldMarks(final List<MaterialRejectFieldMarkDto> rejectFieldMarks) {
        this.rejectFieldMarks = rejectFieldMarks;
    }

    /**
     * 扁平字段答案（可选，与 ProcessAuditDto 兜底逻辑一致）
     */
    public void setAnswer(final List<FormFieldBo> answer) {
        this.answer = answer;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProcessBatchAuditDto)) return false;
        final ProcessBatchAuditDto other = (ProcessBatchAuditDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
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
        final Object this$processIds = this.getProcessIds();
        final Object other$processIds = other.getProcessIds();
        if (this$processIds == null ? other$processIds != null : !this$processIds.equals(other$processIds)) return false;
        final Object this$auditRemark = this.getAuditRemark();
        final Object other$auditRemark = other.getAuditRemark();
        if (this$auditRemark == null ? other$auditRemark != null : !this$auditRemark.equals(other$auditRemark)) return false;
        final Object this$auditResultType = this.getAuditResultType();
        final Object other$auditResultType = other.getAuditResultType();
        if (this$auditResultType == null ? other$auditResultType != null : !this$auditResultType.equals(other$auditResultType)) return false;
        final Object this$signUrl = this.getSignUrl();
        final Object other$signUrl = other.getSignUrl();
        if (this$signUrl == null ? other$signUrl != null : !this$signUrl.equals(other$signUrl)) return false;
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
        return other instanceof ProcessBatchAuditDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $auditCompany = this.getAuditCompany();
        result = result * PRIME + ($auditCompany == null ? 43 : $auditCompany.hashCode());
        final Object $isChecker = this.getIsChecker();
        result = result * PRIME + ($isChecker == null ? 43 : $isChecker.hashCode());
        final Object $resultTypeId = this.getResultTypeId();
        result = result * PRIME + ($resultTypeId == null ? 43 : $resultTypeId.hashCode());
        final Object $curNodeId = this.getCurNodeId();
        result = result * PRIME + ($curNodeId == null ? 43 : $curNodeId.hashCode());
        final Object $processIds = this.getProcessIds();
        result = result * PRIME + ($processIds == null ? 43 : $processIds.hashCode());
        final Object $auditRemark = this.getAuditRemark();
        result = result * PRIME + ($auditRemark == null ? 43 : $auditRemark.hashCode());
        final Object $auditResultType = this.getAuditResultType();
        result = result * PRIME + ($auditResultType == null ? 43 : $auditResultType.hashCode());
        final Object $signUrl = this.getSignUrl();
        result = result * PRIME + ($signUrl == null ? 43 : $signUrl.hashCode());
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
        return "ProcessBatchAuditDto(shId=" + this.getShId() + ", auditStatus=" + this.getAuditStatus() + ", processIds=" + this.getProcessIds() + ", auditRemark=" + this.getAuditRemark() + ", auditResultType=" + this.getAuditResultType() + ", userId=" + this.getUserId() + ", formId=" + this.getFormId() + ", signUrl=" + this.getSignUrl() + ", auditCompany=" + this.getAuditCompany() + ", isChecker=" + this.getIsChecker() + ", resultTypeId=" + this.getResultTypeId() + ", pageAnswers=" + this.getPageAnswers() + ", curNodeId=" + this.getCurNodeId() + ", rejectFieldMarks=" + this.getRejectFieldMarks() + ", answer=" + this.getAnswer() + ")";
    }

    public ProcessBatchAuditDto() {
    }

    public ProcessBatchAuditDto(final Integer shId, final Integer auditStatus, final List<Long> processIds, final String auditRemark, final String auditResultType, final Long userId, final Long formId, final String signUrl, final Long auditCompany, final Boolean isChecker, final Long resultTypeId, final List<FormPageBo> pageAnswers, final Long curNodeId, final List<MaterialRejectFieldMarkDto> rejectFieldMarks, final List<FormFieldBo> answer) {
        this.shId = shId;
        this.auditStatus = auditStatus;
        this.processIds = processIds;
        this.auditRemark = auditRemark;
        this.auditResultType = auditResultType;
        this.userId = userId;
        this.formId = formId;
        this.signUrl = signUrl;
        this.auditCompany = auditCompany;
        this.isChecker = isChecker;
        this.resultTypeId = resultTypeId;
        this.pageAnswers = pageAnswers;
        this.curNodeId = curNodeId;
        this.rejectFieldMarks = rejectFieldMarks;
        this.answer = answer;
    }
}
