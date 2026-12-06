package com.shy.common.dto.export;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.export.excel.itfc.ExportBizProp;
import lombok.*;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

public class FormExportDto extends ExportDto {
    private Integer shId;
    @NotNull(message = "formId不能为空")
    private Long formId;
    private String exportTitle;
    private String taskType;
    private Long taskId;
    private boolean needAttachments;
    private Boolean needCommitInfo;
    /**
     * 按列表列导出时，是否在最前增加「序号」列（从 1 起）
     */
    private Boolean needSerialNo;
    private boolean hasScore;
    private Boolean isUpdateAttachmentSize;
    private List<Long> recordIds;
    private Map<Long, Long> recordUserIdMap;
    /**
     * 非表单表头 -- 比如活动导出时的环节信息
     */
    private List<String> customerHeaders;
    /**
     * 非表单答案 -- 比如活动导出时的环节信息
     * recordId -> data[]
     */
    private Map<Long, List<Object>> customerData;
    private List<FormFieldBo> columnConfigs;
    /**
     * 问卷/信息收集/数据上报 id，按表头导出时使用
     */
    private Integer questionnaireId;
    /**
     * 前端当前列表可见列 fieldId，按顺序导出
     */
    private List<Long> columnIds;
    /**
     * 每行业务列对象，recordId 即其 id（如报名记录 id），与表单答案行对齐
     */
    private List<? extends ExportBizProp> bizProps;
    /**
     * 是否按 bizProps 逐条导出一行，默认 false。
     * 关闭：行数由 recordIds 决定，同一 recordId 的多条 bizProps 只取第一条（原逻辑）；
     * 开启：一条 bizProps 一行（同一 recordId 可出现多行），供同一记录多条业务结果
     * （如一人多次考试/补考）各导一行。开启时要求 bizProps 元素及 id 非空。
     */
    private Boolean exportRowsByBizProps;
    /**
     * 导出时按 recordId 补充的业务元数据（如准确提交时间、附件目录名等）
     */
    private Map<Long, ExportMetaDto> recordExportMetaMap;
    /**
     * 申报按类型分页：原页字段id -> (申报类型id -> 子页字段id)
     */
    private Map<Long, Map<Long, Long>> typePageFieldIdMap;
    /**
     * 申报记录对应的申报类型id
     */
    private Map<Long, Long> recordProjectTypeMap;
    /**
     * 申报按类型分页：父页id -> 该父页下各类型子页的独有字段，作为额外列追加在父页现有列之后
     */
    private List<TypePageExtraFieldDto> typePageExtraFields;
    /**
     * 申报按类型分页：独有字段的列id -> 归属的申报类型id。
     * 取值时用于判断「该列只对归属类型的记录取值，其他类型留空」。
     */
    private Map<Long, Long> typePageExtraFieldTypeMap;
    /**
     * 申报表单答案导出：多份页、多份子表单按份拆成多列。默认关闭，问卷等导出保持合并。
     */
    private boolean splitAnswerByCopy;
    /**
     * 行合并分组键：recordId -> 分组键。
     * 由导出框架按最终写入 Excel 的行顺序组装，避免无表单答案行导致错位。
     */
    private Map<Long, Object> mergeGroupKeyByRecordId;
    /**
     * 需要纵向合并的列：最终 Excel 表头叶子中文名（非 fieldProperty）。
     * 写 Excel 时再解析为列下标，避免业务层猜列号。
     * <p>注意：文案必须与实际写出的表头完全一致；改列名时需同步业务侧
     * customerHeaders / ORDER_EXPORT_LABELS / showColumns.fieldName，否则合并失败或合错列。</p>
     */
    private List<String> mergeColumnHeaders;

    public Boolean getNeedCommitInfo() {
        return needCommitInfo == null || needCommitInfo;
    }

    public boolean isNeedSerialNo() {
        return Boolean.TRUE.equals(needSerialNo);
    }

    public Boolean getIsUpdateAttachmentSize() {
        return isUpdateAttachmentSize == null || isUpdateAttachmentSize;
    }

    public boolean isExportRowsByBizProps() {
        return Boolean.TRUE.equals(exportRowsByBizProps);
    }


    public static class FormExportDtoBuilder {
        private Integer shId;
        private Long formId;
        private String exportTitle;
        private String taskType;
        private Long taskId;
        private boolean needAttachments;
        private Boolean needCommitInfo;
        private Boolean needSerialNo;
        private boolean hasScore;
        private Boolean isUpdateAttachmentSize;
        private List<Long> recordIds;
        private Map<Long, Long> recordUserIdMap;
        private List<String> customerHeaders;
        private Map<Long, List<Object>> customerData;
        private List<FormFieldBo> columnConfigs;
        private Integer questionnaireId;
        private List<Long> columnIds;
        private List<? extends ExportBizProp> bizProps;
        private Boolean exportRowsByBizProps;
        private Map<Long, ExportMetaDto> recordExportMetaMap;
        private Map<Long, Map<Long, Long>> typePageFieldIdMap;
        private Map<Long, Long> recordProjectTypeMap;
        private List<TypePageExtraFieldDto> typePageExtraFields;
        private Map<Long, Long> typePageExtraFieldTypeMap;
        private boolean splitAnswerByCopy;
        private Map<Long, Object> mergeGroupKeyByRecordId;
        private List<String> mergeColumnHeaders;

        FormExportDtoBuilder() {
        }

        /**
         * @return {@code this}.
         */
        public FormExportDto.FormExportDtoBuilder shId(final Integer shId) {
            this.shId = shId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public FormExportDto.FormExportDtoBuilder formId(final Long formId) {
            this.formId = formId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public FormExportDto.FormExportDtoBuilder exportTitle(final String exportTitle) {
            this.exportTitle = exportTitle;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public FormExportDto.FormExportDtoBuilder taskType(final String taskType) {
            this.taskType = taskType;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public FormExportDto.FormExportDtoBuilder taskId(final Long taskId) {
            this.taskId = taskId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public FormExportDto.FormExportDtoBuilder needAttachments(final boolean needAttachments) {
            this.needAttachments = needAttachments;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public FormExportDto.FormExportDtoBuilder needCommitInfo(final Boolean needCommitInfo) {
            this.needCommitInfo = needCommitInfo;
            return this;
        }

        /**
         * 按列表列导出时，是否在最前增加「序号」列（从 1 起）
         * @return {@code this}.
         */
        public FormExportDto.FormExportDtoBuilder needSerialNo(final Boolean needSerialNo) {
            this.needSerialNo = needSerialNo;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public FormExportDto.FormExportDtoBuilder hasScore(final boolean hasScore) {
            this.hasScore = hasScore;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public FormExportDto.FormExportDtoBuilder isUpdateAttachmentSize(final Boolean isUpdateAttachmentSize) {
            this.isUpdateAttachmentSize = isUpdateAttachmentSize;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public FormExportDto.FormExportDtoBuilder recordIds(final List<Long> recordIds) {
            this.recordIds = recordIds;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public FormExportDto.FormExportDtoBuilder recordUserIdMap(final Map<Long, Long> recordUserIdMap) {
            this.recordUserIdMap = recordUserIdMap;
            return this;
        }

        /**
         * 非表单表头 -- 比如活动导出时的环节信息
         * @return {@code this}.
         */
        public FormExportDto.FormExportDtoBuilder customerHeaders(final List<String> customerHeaders) {
            this.customerHeaders = customerHeaders;
            return this;
        }

        /**
         * 非表单答案 -- 比如活动导出时的环节信息
         * recordId -> data[]
         * @return {@code this}.
         */
        public FormExportDto.FormExportDtoBuilder customerData(final Map<Long, List<Object>> customerData) {
            this.customerData = customerData;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public FormExportDto.FormExportDtoBuilder columnConfigs(final List<FormFieldBo> columnConfigs) {
            this.columnConfigs = columnConfigs;
            return this;
        }

        /**
         * 问卷/信息收集/数据上报 id，按表头导出时使用
         * @return {@code this}.
         */
        public FormExportDto.FormExportDtoBuilder questionnaireId(final Integer questionnaireId) {
            this.questionnaireId = questionnaireId;
            return this;
        }

        /**
         * 前端当前列表可见列 fieldId，按顺序导出
         * @return {@code this}.
         */
        public FormExportDto.FormExportDtoBuilder columnIds(final List<Long> columnIds) {
            this.columnIds = columnIds;
            return this;
        }

        /**
         * 每行业务列对象，recordId 即其 id（如报名记录 id），与表单答案行对齐
         * @return {@code this}.
         */
        public FormExportDto.FormExportDtoBuilder bizProps(final List<? extends ExportBizProp> bizProps) {
            this.bizProps = bizProps;
            return this;
        }

        /**
         * 是否按 bizProps 逐条导出一行，默认 false。
         * 关闭：行数由 recordIds 决定，同一 recordId 的多条 bizProps 只取第一条（原逻辑）；
         * 开启：一条 bizProps 一行（同一 recordId 可出现多行），供同一记录多条业务结果
         * （如一人多次考试/补考）各导一行。开启时要求 bizProps 元素及 id 非空。
         * @return {@code this}.
         */
        public FormExportDto.FormExportDtoBuilder exportRowsByBizProps(final Boolean exportRowsByBizProps) {
            this.exportRowsByBizProps = exportRowsByBizProps;
            return this;
        }

        /**
         * 导出时按 recordId 补充的业务元数据（如准确提交时间、附件目录名等）
         * @return {@code this}.
         */
        public FormExportDto.FormExportDtoBuilder recordExportMetaMap(final Map<Long, ExportMetaDto> recordExportMetaMap) {
            this.recordExportMetaMap = recordExportMetaMap;
            return this;
        }

        /**
         * 申报按类型分页：原页字段id -> (申报类型id -> 子页字段id)
         * @return {@code this}.
         */
        public FormExportDto.FormExportDtoBuilder typePageFieldIdMap(final Map<Long, Map<Long, Long>> typePageFieldIdMap) {
            this.typePageFieldIdMap = typePageFieldIdMap;
            return this;
        }

        /**
         * 申报记录对应的申报类型id
         * @return {@code this}.
         */
        public FormExportDto.FormExportDtoBuilder recordProjectTypeMap(final Map<Long, Long> recordProjectTypeMap) {
            this.recordProjectTypeMap = recordProjectTypeMap;
            return this;
        }

        /**
         * 申报按类型分页：父页id -> 该父页下各类型子页的独有字段，作为额外列追加在父页现有列之后
         * @return {@code this}.
         */
        public FormExportDto.FormExportDtoBuilder typePageExtraFields(final List<TypePageExtraFieldDto> typePageExtraFields) {
            this.typePageExtraFields = typePageExtraFields;
            return this;
        }

        /**
         * 申报按类型分页：独有字段的列id -> 归属的申报类型id。
         * 取值时用于判断「该列只对归属类型的记录取值，其他类型留空」。
         * @return {@code this}.
         */
        public FormExportDto.FormExportDtoBuilder typePageExtraFieldTypeMap(final Map<Long, Long> typePageExtraFieldTypeMap) {
            this.typePageExtraFieldTypeMap = typePageExtraFieldTypeMap;
            return this;
        }

        /**
         * 申报表单答案导出：多份页、多份子表单按份拆成多列。默认关闭，问卷等导出保持合并。
         * @return {@code this}.
         */
        public FormExportDto.FormExportDtoBuilder splitAnswerByCopy(final boolean splitAnswerByCopy) {
            this.splitAnswerByCopy = splitAnswerByCopy;
            return this;
        }

        /**
         * 行合并分组键：recordId -> 分组键。
         * 由导出框架按最终写入 Excel 的行顺序组装，避免无表单答案行导致错位。
         * @return {@code this}.
         */
        public FormExportDto.FormExportDtoBuilder mergeGroupKeyByRecordId(final Map<Long, Object> mergeGroupKeyByRecordId) {
            this.mergeGroupKeyByRecordId = mergeGroupKeyByRecordId;
            return this;
        }

        /**
         * 需要纵向合并的列：最终 Excel 表头叶子中文名（非 fieldProperty）。
         * 写 Excel 时再解析为列下标，避免业务层猜列号。
         * <p>注意：文案必须与实际写出的表头完全一致；改列名时需同步业务侧
         * customerHeaders / ORDER_EXPORT_LABELS / showColumns.fieldName，否则合并失败或合错列。</p>
         * @return {@code this}.
         */
        public FormExportDto.FormExportDtoBuilder mergeColumnHeaders(final List<String> mergeColumnHeaders) {
            this.mergeColumnHeaders = mergeColumnHeaders;
            return this;
        }

        public FormExportDto build() {
            return new FormExportDto(this.shId, this.formId, this.exportTitle, this.taskType, this.taskId, this.needAttachments, this.needCommitInfo, this.needSerialNo, this.hasScore, this.isUpdateAttachmentSize, this.recordIds, this.recordUserIdMap, this.customerHeaders, this.customerData, this.columnConfigs, this.questionnaireId, this.columnIds, this.bizProps, this.exportRowsByBizProps, this.recordExportMetaMap, this.typePageFieldIdMap, this.recordProjectTypeMap, this.typePageExtraFields, this.typePageExtraFieldTypeMap, this.splitAnswerByCopy, this.mergeGroupKeyByRecordId, this.mergeColumnHeaders);
        }

        @Override
        public String toString() {
            return "FormExportDto.FormExportDtoBuilder(shId=" + this.shId + ", formId=" + this.formId + ", exportTitle=" + this.exportTitle + ", taskType=" + this.taskType + ", taskId=" + this.taskId + ", needAttachments=" + this.needAttachments + ", needCommitInfo=" + this.needCommitInfo + ", needSerialNo=" + this.needSerialNo + ", hasScore=" + this.hasScore + ", isUpdateAttachmentSize=" + this.isUpdateAttachmentSize + ", recordIds=" + this.recordIds + ", recordUserIdMap=" + this.recordUserIdMap + ", customerHeaders=" + this.customerHeaders + ", customerData=" + this.customerData + ", columnConfigs=" + this.columnConfigs + ", questionnaireId=" + this.questionnaireId + ", columnIds=" + this.columnIds + ", bizProps=" + this.bizProps + ", exportRowsByBizProps=" + this.exportRowsByBizProps + ", recordExportMetaMap=" + this.recordExportMetaMap + ", typePageFieldIdMap=" + this.typePageFieldIdMap + ", recordProjectTypeMap=" + this.recordProjectTypeMap + ", typePageExtraFields=" + this.typePageExtraFields + ", typePageExtraFieldTypeMap=" + this.typePageExtraFieldTypeMap + ", splitAnswerByCopy=" + this.splitAnswerByCopy + ", mergeGroupKeyByRecordId=" + this.mergeGroupKeyByRecordId + ", mergeColumnHeaders=" + this.mergeColumnHeaders + ")";
        }
    }

    public static FormExportDto.FormExportDtoBuilder builder() {
        return new FormExportDto.FormExportDtoBuilder();
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof FormExportDto)) return false;
        final FormExportDto other = (FormExportDto) o;
        if (!other.canEqual((Object) this)) return false;
        if (!super.equals(o)) return false;
        if (this.isNeedAttachments() != other.isNeedAttachments()) return false;
        if (this.isHasScore() != other.isHasScore()) return false;
        if (this.isSplitAnswerByCopy() != other.isSplitAnswerByCopy()) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$taskId = this.getTaskId();
        final Object other$taskId = other.getTaskId();
        if (this$taskId == null ? other$taskId != null : !this$taskId.equals(other$taskId)) return false;
        final Object this$needCommitInfo = this.getNeedCommitInfo();
        final Object other$needCommitInfo = other.getNeedCommitInfo();
        if (this$needCommitInfo == null ? other$needCommitInfo != null : !this$needCommitInfo.equals(other$needCommitInfo)) return false;
        final Object this$needSerialNo = this.getNeedSerialNo();
        final Object other$needSerialNo = other.getNeedSerialNo();
        if (this$needSerialNo == null ? other$needSerialNo != null : !this$needSerialNo.equals(other$needSerialNo)) return false;
        final Object this$isUpdateAttachmentSize = this.getIsUpdateAttachmentSize();
        final Object other$isUpdateAttachmentSize = other.getIsUpdateAttachmentSize();
        if (this$isUpdateAttachmentSize == null ? other$isUpdateAttachmentSize != null : !this$isUpdateAttachmentSize.equals(other$isUpdateAttachmentSize)) return false;
        final Object this$questionnaireId = this.getQuestionnaireId();
        final Object other$questionnaireId = other.getQuestionnaireId();
        if (this$questionnaireId == null ? other$questionnaireId != null : !this$questionnaireId.equals(other$questionnaireId)) return false;
        final Object this$exportRowsByBizProps = this.getExportRowsByBizProps();
        final Object other$exportRowsByBizProps = other.getExportRowsByBizProps();
        if (this$exportRowsByBizProps == null ? other$exportRowsByBizProps != null : !this$exportRowsByBizProps.equals(other$exportRowsByBizProps)) return false;
        final Object this$exportTitle = this.getExportTitle();
        final Object other$exportTitle = other.getExportTitle();
        if (this$exportTitle == null ? other$exportTitle != null : !this$exportTitle.equals(other$exportTitle)) return false;
        final Object this$taskType = this.getTaskType();
        final Object other$taskType = other.getTaskType();
        if (this$taskType == null ? other$taskType != null : !this$taskType.equals(other$taskType)) return false;
        final Object this$recordIds = this.getRecordIds();
        final Object other$recordIds = other.getRecordIds();
        if (this$recordIds == null ? other$recordIds != null : !this$recordIds.equals(other$recordIds)) return false;
        final Object this$recordUserIdMap = this.getRecordUserIdMap();
        final Object other$recordUserIdMap = other.getRecordUserIdMap();
        if (this$recordUserIdMap == null ? other$recordUserIdMap != null : !this$recordUserIdMap.equals(other$recordUserIdMap)) return false;
        final Object this$customerHeaders = this.getCustomerHeaders();
        final Object other$customerHeaders = other.getCustomerHeaders();
        if (this$customerHeaders == null ? other$customerHeaders != null : !this$customerHeaders.equals(other$customerHeaders)) return false;
        final Object this$customerData = this.getCustomerData();
        final Object other$customerData = other.getCustomerData();
        if (this$customerData == null ? other$customerData != null : !this$customerData.equals(other$customerData)) return false;
        final Object this$columnConfigs = this.getColumnConfigs();
        final Object other$columnConfigs = other.getColumnConfigs();
        if (this$columnConfigs == null ? other$columnConfigs != null : !this$columnConfigs.equals(other$columnConfigs)) return false;
        final Object this$columnIds = this.getColumnIds();
        final Object other$columnIds = other.getColumnIds();
        if (this$columnIds == null ? other$columnIds != null : !this$columnIds.equals(other$columnIds)) return false;
        final Object this$bizProps = this.getBizProps();
        final Object other$bizProps = other.getBizProps();
        if (this$bizProps == null ? other$bizProps != null : !this$bizProps.equals(other$bizProps)) return false;
        final Object this$recordExportMetaMap = this.getRecordExportMetaMap();
        final Object other$recordExportMetaMap = other.getRecordExportMetaMap();
        if (this$recordExportMetaMap == null ? other$recordExportMetaMap != null : !this$recordExportMetaMap.equals(other$recordExportMetaMap)) return false;
        final Object this$typePageFieldIdMap = this.getTypePageFieldIdMap();
        final Object other$typePageFieldIdMap = other.getTypePageFieldIdMap();
        if (this$typePageFieldIdMap == null ? other$typePageFieldIdMap != null : !this$typePageFieldIdMap.equals(other$typePageFieldIdMap)) return false;
        final Object this$recordProjectTypeMap = this.getRecordProjectTypeMap();
        final Object other$recordProjectTypeMap = other.getRecordProjectTypeMap();
        if (this$recordProjectTypeMap == null ? other$recordProjectTypeMap != null : !this$recordProjectTypeMap.equals(other$recordProjectTypeMap)) return false;
        final Object this$typePageExtraFields = this.getTypePageExtraFields();
        final Object other$typePageExtraFields = other.getTypePageExtraFields();
        if (this$typePageExtraFields == null ? other$typePageExtraFields != null : !this$typePageExtraFields.equals(other$typePageExtraFields)) return false;
        final Object this$typePageExtraFieldTypeMap = this.getTypePageExtraFieldTypeMap();
        final Object other$typePageExtraFieldTypeMap = other.getTypePageExtraFieldTypeMap();
        if (this$typePageExtraFieldTypeMap == null ? other$typePageExtraFieldTypeMap != null : !this$typePageExtraFieldTypeMap.equals(other$typePageExtraFieldTypeMap)) return false;
        final Object this$mergeGroupKeyByRecordId = this.getMergeGroupKeyByRecordId();
        final Object other$mergeGroupKeyByRecordId = other.getMergeGroupKeyByRecordId();
        if (this$mergeGroupKeyByRecordId == null ? other$mergeGroupKeyByRecordId != null : !this$mergeGroupKeyByRecordId.equals(other$mergeGroupKeyByRecordId)) return false;
        final Object this$mergeColumnHeaders = this.getMergeColumnHeaders();
        final Object other$mergeColumnHeaders = other.getMergeColumnHeaders();
        if (this$mergeColumnHeaders == null ? other$mergeColumnHeaders != null : !this$mergeColumnHeaders.equals(other$mergeColumnHeaders)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof FormExportDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = super.hashCode();
        result = result * PRIME + (this.isNeedAttachments() ? 79 : 97);
        result = result * PRIME + (this.isHasScore() ? 79 : 97);
        result = result * PRIME + (this.isSplitAnswerByCopy() ? 79 : 97);
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $taskId = this.getTaskId();
        result = result * PRIME + ($taskId == null ? 43 : $taskId.hashCode());
        final Object $needCommitInfo = this.getNeedCommitInfo();
        result = result * PRIME + ($needCommitInfo == null ? 43 : $needCommitInfo.hashCode());
        final Object $needSerialNo = this.getNeedSerialNo();
        result = result * PRIME + ($needSerialNo == null ? 43 : $needSerialNo.hashCode());
        final Object $isUpdateAttachmentSize = this.getIsUpdateAttachmentSize();
        result = result * PRIME + ($isUpdateAttachmentSize == null ? 43 : $isUpdateAttachmentSize.hashCode());
        final Object $questionnaireId = this.getQuestionnaireId();
        result = result * PRIME + ($questionnaireId == null ? 43 : $questionnaireId.hashCode());
        final Object $exportRowsByBizProps = this.getExportRowsByBizProps();
        result = result * PRIME + ($exportRowsByBizProps == null ? 43 : $exportRowsByBizProps.hashCode());
        final Object $exportTitle = this.getExportTitle();
        result = result * PRIME + ($exportTitle == null ? 43 : $exportTitle.hashCode());
        final Object $taskType = this.getTaskType();
        result = result * PRIME + ($taskType == null ? 43 : $taskType.hashCode());
        final Object $recordIds = this.getRecordIds();
        result = result * PRIME + ($recordIds == null ? 43 : $recordIds.hashCode());
        final Object $recordUserIdMap = this.getRecordUserIdMap();
        result = result * PRIME + ($recordUserIdMap == null ? 43 : $recordUserIdMap.hashCode());
        final Object $customerHeaders = this.getCustomerHeaders();
        result = result * PRIME + ($customerHeaders == null ? 43 : $customerHeaders.hashCode());
        final Object $customerData = this.getCustomerData();
        result = result * PRIME + ($customerData == null ? 43 : $customerData.hashCode());
        final Object $columnConfigs = this.getColumnConfigs();
        result = result * PRIME + ($columnConfigs == null ? 43 : $columnConfigs.hashCode());
        final Object $columnIds = this.getColumnIds();
        result = result * PRIME + ($columnIds == null ? 43 : $columnIds.hashCode());
        final Object $bizProps = this.getBizProps();
        result = result * PRIME + ($bizProps == null ? 43 : $bizProps.hashCode());
        final Object $recordExportMetaMap = this.getRecordExportMetaMap();
        result = result * PRIME + ($recordExportMetaMap == null ? 43 : $recordExportMetaMap.hashCode());
        final Object $typePageFieldIdMap = this.getTypePageFieldIdMap();
        result = result * PRIME + ($typePageFieldIdMap == null ? 43 : $typePageFieldIdMap.hashCode());
        final Object $recordProjectTypeMap = this.getRecordProjectTypeMap();
        result = result * PRIME + ($recordProjectTypeMap == null ? 43 : $recordProjectTypeMap.hashCode());
        final Object $typePageExtraFields = this.getTypePageExtraFields();
        result = result * PRIME + ($typePageExtraFields == null ? 43 : $typePageExtraFields.hashCode());
        final Object $typePageExtraFieldTypeMap = this.getTypePageExtraFieldTypeMap();
        result = result * PRIME + ($typePageExtraFieldTypeMap == null ? 43 : $typePageExtraFieldTypeMap.hashCode());
        final Object $mergeGroupKeyByRecordId = this.getMergeGroupKeyByRecordId();
        result = result * PRIME + ($mergeGroupKeyByRecordId == null ? 43 : $mergeGroupKeyByRecordId.hashCode());
        final Object $mergeColumnHeaders = this.getMergeColumnHeaders();
        result = result * PRIME + ($mergeColumnHeaders == null ? 43 : $mergeColumnHeaders.hashCode());
        return result;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getFormId() {
        return this.formId;
    }

    public String getExportTitle() {
        return this.exportTitle;
    }

    public String getTaskType() {
        return this.taskType;
    }

    public Long getTaskId() {
        return this.taskId;
    }

    public boolean isNeedAttachments() {
        return this.needAttachments;
    }

    /**
     * 按列表列导出时，是否在最前增加「序号」列（从 1 起）
     */
    public Boolean getNeedSerialNo() {
        return this.needSerialNo;
    }

    public boolean isHasScore() {
        return this.hasScore;
    }

    public List<Long> getRecordIds() {
        return this.recordIds;
    }

    public Map<Long, Long> getRecordUserIdMap() {
        return this.recordUserIdMap;
    }

    /**
     * 非表单表头 -- 比如活动导出时的环节信息
     */
    public List<String> getCustomerHeaders() {
        return this.customerHeaders;
    }

    /**
     * 非表单答案 -- 比如活动导出时的环节信息
     * recordId -> data[]
     */
    public Map<Long, List<Object>> getCustomerData() {
        return this.customerData;
    }

    public List<FormFieldBo> getColumnConfigs() {
        return this.columnConfigs;
    }

    /**
     * 问卷/信息收集/数据上报 id，按表头导出时使用
     */
    public Integer getQuestionnaireId() {
        return this.questionnaireId;
    }

    /**
     * 前端当前列表可见列 fieldId，按顺序导出
     */
    public List<Long> getColumnIds() {
        return this.columnIds;
    }

    /**
     * 每行业务列对象，recordId 即其 id（如报名记录 id），与表单答案行对齐
     */
    public List<? extends ExportBizProp> getBizProps() {
        return this.bizProps;
    }

    /**
     * 是否按 bizProps 逐条导出一行，默认 false。
     * 关闭：行数由 recordIds 决定，同一 recordId 的多条 bizProps 只取第一条（原逻辑）；
     * 开启：一条 bizProps 一行（同一 recordId 可出现多行），供同一记录多条业务结果
     * （如一人多次考试/补考）各导一行。开启时要求 bizProps 元素及 id 非空。
     */
    public Boolean getExportRowsByBizProps() {
        return this.exportRowsByBizProps;
    }

    /**
     * 导出时按 recordId 补充的业务元数据（如准确提交时间、附件目录名等）
     */
    public Map<Long, ExportMetaDto> getRecordExportMetaMap() {
        return this.recordExportMetaMap;
    }

    /**
     * 申报按类型分页：原页字段id -> (申报类型id -> 子页字段id)
     */
    public Map<Long, Map<Long, Long>> getTypePageFieldIdMap() {
        return this.typePageFieldIdMap;
    }

    /**
     * 申报记录对应的申报类型id
     */
    public Map<Long, Long> getRecordProjectTypeMap() {
        return this.recordProjectTypeMap;
    }

    /**
     * 申报按类型分页：父页id -> 该父页下各类型子页的独有字段，作为额外列追加在父页现有列之后
     */
    public List<TypePageExtraFieldDto> getTypePageExtraFields() {
        return this.typePageExtraFields;
    }

    /**
     * 申报按类型分页：独有字段的列id -> 归属的申报类型id。
     * 取值时用于判断「该列只对归属类型的记录取值，其他类型留空」。
     */
    public Map<Long, Long> getTypePageExtraFieldTypeMap() {
        return this.typePageExtraFieldTypeMap;
    }

    /**
     * 申报表单答案导出：多份页、多份子表单按份拆成多列。默认关闭，问卷等导出保持合并。
     */
    public boolean isSplitAnswerByCopy() {
        return this.splitAnswerByCopy;
    }

    /**
     * 行合并分组键：recordId -> 分组键。
     * 由导出框架按最终写入 Excel 的行顺序组装，避免无表单答案行导致错位。
     */
    public Map<Long, Object> getMergeGroupKeyByRecordId() {
        return this.mergeGroupKeyByRecordId;
    }

    /**
     * 需要纵向合并的列：最终 Excel 表头叶子中文名（非 fieldProperty）。
     * 写 Excel 时再解析为列下标，避免业务层猜列号。
     * <p>注意：文案必须与实际写出的表头完全一致；改列名时需同步业务侧
     * customerHeaders / ORDER_EXPORT_LABELS / showColumns.fieldName，否则合并失败或合错列。</p>
     */
    public List<String> getMergeColumnHeaders() {
        return this.mergeColumnHeaders;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    public void setExportTitle(final String exportTitle) {
        this.exportTitle = exportTitle;
    }

    public void setTaskType(final String taskType) {
        this.taskType = taskType;
    }

    public void setTaskId(final Long taskId) {
        this.taskId = taskId;
    }

    public void setNeedAttachments(final boolean needAttachments) {
        this.needAttachments = needAttachments;
    }

    public void setNeedCommitInfo(final Boolean needCommitInfo) {
        this.needCommitInfo = needCommitInfo;
    }

    /**
     * 按列表列导出时，是否在最前增加「序号」列（从 1 起）
     */
    public void setNeedSerialNo(final Boolean needSerialNo) {
        this.needSerialNo = needSerialNo;
    }

    public void setHasScore(final boolean hasScore) {
        this.hasScore = hasScore;
    }

    public void setIsUpdateAttachmentSize(final Boolean isUpdateAttachmentSize) {
        this.isUpdateAttachmentSize = isUpdateAttachmentSize;
    }

    public void setRecordIds(final List<Long> recordIds) {
        this.recordIds = recordIds;
    }

    public void setRecordUserIdMap(final Map<Long, Long> recordUserIdMap) {
        this.recordUserIdMap = recordUserIdMap;
    }

    /**
     * 非表单表头 -- 比如活动导出时的环节信息
     */
    public void setCustomerHeaders(final List<String> customerHeaders) {
        this.customerHeaders = customerHeaders;
    }

    /**
     * 非表单答案 -- 比如活动导出时的环节信息
     * recordId -> data[]
     */
    public void setCustomerData(final Map<Long, List<Object>> customerData) {
        this.customerData = customerData;
    }

    public void setColumnConfigs(final List<FormFieldBo> columnConfigs) {
        this.columnConfigs = columnConfigs;
    }

    /**
     * 问卷/信息收集/数据上报 id，按表头导出时使用
     */
    public void setQuestionnaireId(final Integer questionnaireId) {
        this.questionnaireId = questionnaireId;
    }

    /**
     * 前端当前列表可见列 fieldId，按顺序导出
     */
    public void setColumnIds(final List<Long> columnIds) {
        this.columnIds = columnIds;
    }

    /**
     * 每行业务列对象，recordId 即其 id（如报名记录 id），与表单答案行对齐
     */
    public void setBizProps(final List<? extends ExportBizProp> bizProps) {
        this.bizProps = bizProps;
    }

    /**
     * 是否按 bizProps 逐条导出一行，默认 false。
     * 关闭：行数由 recordIds 决定，同一 recordId 的多条 bizProps 只取第一条（原逻辑）；
     * 开启：一条 bizProps 一行（同一 recordId 可出现多行），供同一记录多条业务结果
     * （如一人多次考试/补考）各导一行。开启时要求 bizProps 元素及 id 非空。
     */
    public void setExportRowsByBizProps(final Boolean exportRowsByBizProps) {
        this.exportRowsByBizProps = exportRowsByBizProps;
    }

    /**
     * 导出时按 recordId 补充的业务元数据（如准确提交时间、附件目录名等）
     */
    public void setRecordExportMetaMap(final Map<Long, ExportMetaDto> recordExportMetaMap) {
        this.recordExportMetaMap = recordExportMetaMap;
    }

    /**
     * 申报按类型分页：原页字段id -> (申报类型id -> 子页字段id)
     */
    public void setTypePageFieldIdMap(final Map<Long, Map<Long, Long>> typePageFieldIdMap) {
        this.typePageFieldIdMap = typePageFieldIdMap;
    }

    /**
     * 申报记录对应的申报类型id
     */
    public void setRecordProjectTypeMap(final Map<Long, Long> recordProjectTypeMap) {
        this.recordProjectTypeMap = recordProjectTypeMap;
    }

    /**
     * 申报按类型分页：父页id -> 该父页下各类型子页的独有字段，作为额外列追加在父页现有列之后
     */
    public void setTypePageExtraFields(final List<TypePageExtraFieldDto> typePageExtraFields) {
        this.typePageExtraFields = typePageExtraFields;
    }

    /**
     * 申报按类型分页：独有字段的列id -> 归属的申报类型id。
     * 取值时用于判断「该列只对归属类型的记录取值，其他类型留空」。
     */
    public void setTypePageExtraFieldTypeMap(final Map<Long, Long> typePageExtraFieldTypeMap) {
        this.typePageExtraFieldTypeMap = typePageExtraFieldTypeMap;
    }

    /**
     * 申报表单答案导出：多份页、多份子表单按份拆成多列。默认关闭，问卷等导出保持合并。
     */
    public void setSplitAnswerByCopy(final boolean splitAnswerByCopy) {
        this.splitAnswerByCopy = splitAnswerByCopy;
    }

    /**
     * 行合并分组键：recordId -> 分组键。
     * 由导出框架按最终写入 Excel 的行顺序组装，避免无表单答案行导致错位。
     */
    public void setMergeGroupKeyByRecordId(final Map<Long, Object> mergeGroupKeyByRecordId) {
        this.mergeGroupKeyByRecordId = mergeGroupKeyByRecordId;
    }

    /**
     * 需要纵向合并的列：最终 Excel 表头叶子中文名（非 fieldProperty）。
     * 写 Excel 时再解析为列下标，避免业务层猜列号。
     * <p>注意：文案必须与实际写出的表头完全一致；改列名时需同步业务侧
     * customerHeaders / ORDER_EXPORT_LABELS / showColumns.fieldName，否则合并失败或合错列。</p>
     */
    public void setMergeColumnHeaders(final List<String> mergeColumnHeaders) {
        this.mergeColumnHeaders = mergeColumnHeaders;
    }

    @Override
    public String toString() {
        return "FormExportDto(shId=" + this.getShId() + ", formId=" + this.getFormId() + ", exportTitle=" + this.getExportTitle() + ", taskType=" + this.getTaskType() + ", taskId=" + this.getTaskId() + ", needAttachments=" + this.isNeedAttachments() + ", needCommitInfo=" + this.getNeedCommitInfo() + ", needSerialNo=" + this.getNeedSerialNo() + ", hasScore=" + this.isHasScore() + ", isUpdateAttachmentSize=" + this.getIsUpdateAttachmentSize() + ", recordIds=" + this.getRecordIds() + ", recordUserIdMap=" + this.getRecordUserIdMap() + ", customerHeaders=" + this.getCustomerHeaders() + ", customerData=" + this.getCustomerData() + ", columnConfigs=" + this.getColumnConfigs() + ", questionnaireId=" + this.getQuestionnaireId() + ", columnIds=" + this.getColumnIds() + ", bizProps=" + this.getBizProps() + ", exportRowsByBizProps=" + this.getExportRowsByBizProps() + ", recordExportMetaMap=" + this.getRecordExportMetaMap() + ", typePageFieldIdMap=" + this.getTypePageFieldIdMap() + ", recordProjectTypeMap=" + this.getRecordProjectTypeMap() + ", typePageExtraFields=" + this.getTypePageExtraFields() + ", typePageExtraFieldTypeMap=" + this.getTypePageExtraFieldTypeMap() + ", splitAnswerByCopy=" + this.isSplitAnswerByCopy() + ", mergeGroupKeyByRecordId=" + this.getMergeGroupKeyByRecordId() + ", mergeColumnHeaders=" + this.getMergeColumnHeaders() + ")";
    }

    public FormExportDto() {
    }

    public FormExportDto(final Integer shId, final Long formId, final String exportTitle, final String taskType, final Long taskId, final boolean needAttachments, final Boolean needCommitInfo, final Boolean needSerialNo, final boolean hasScore, final Boolean isUpdateAttachmentSize, final List<Long> recordIds, final Map<Long, Long> recordUserIdMap, final List<String> customerHeaders, final Map<Long, List<Object>> customerData, final List<FormFieldBo> columnConfigs, final Integer questionnaireId, final List<Long> columnIds, final List<? extends ExportBizProp> bizProps, final Boolean exportRowsByBizProps, final Map<Long, ExportMetaDto> recordExportMetaMap, final Map<Long, Map<Long, Long>> typePageFieldIdMap, final Map<Long, Long> recordProjectTypeMap, final List<TypePageExtraFieldDto> typePageExtraFields, final Map<Long, Long> typePageExtraFieldTypeMap, final boolean splitAnswerByCopy, final Map<Long, Object> mergeGroupKeyByRecordId, final List<String> mergeColumnHeaders) {
        this.shId = shId;
        this.formId = formId;
        this.exportTitle = exportTitle;
        this.taskType = taskType;
        this.taskId = taskId;
        this.needAttachments = needAttachments;
        this.needCommitInfo = needCommitInfo;
        this.needSerialNo = needSerialNo;
        this.hasScore = hasScore;
        this.isUpdateAttachmentSize = isUpdateAttachmentSize;
        this.recordIds = recordIds;
        this.recordUserIdMap = recordUserIdMap;
        this.customerHeaders = customerHeaders;
        this.customerData = customerData;
        this.columnConfigs = columnConfigs;
        this.questionnaireId = questionnaireId;
        this.columnIds = columnIds;
        this.bizProps = bizProps;
        this.exportRowsByBizProps = exportRowsByBizProps;
        this.recordExportMetaMap = recordExportMetaMap;
        this.typePageFieldIdMap = typePageFieldIdMap;
        this.recordProjectTypeMap = recordProjectTypeMap;
        this.typePageExtraFields = typePageExtraFields;
        this.typePageExtraFieldTypeMap = typePageExtraFieldTypeMap;
        this.splitAnswerByCopy = splitAnswerByCopy;
        this.mergeGroupKeyByRecordId = mergeGroupKeyByRecordId;
        this.mergeColumnHeaders = mergeColumnHeaders;
    }
}
