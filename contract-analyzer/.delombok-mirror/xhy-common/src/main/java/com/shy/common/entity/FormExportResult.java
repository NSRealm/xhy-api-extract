package com.shy.common.entity;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.PageFieldBo;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class FormExportResult {
    private Integer shId;
    private String title;
    private byte[] bytes;
    private boolean hasScore;
    private boolean needAttachments;
    private Boolean needCommitInfo;
    /**
     * 按列表列导出时，是否在最前包含「序号」列
     */
    private Boolean needSerialNo;
    private List<List<Object>> data;
    /**
     * 非表单表头 -- 比如活动导出时的一些不在表单的信息
     */
    private List<String> customerHeaders;
    /**
     * 自定义表头
     */
    private List<FormFieldBo> columnConfigs;
    private List<PageFieldBo> pageFiledList;
    /**
     * 需要导出的附件 Map<文件名，url>
     */
    private Map<String, String> attachments;
    /**
     * 行合并分组键，与导出数据行一一对应（由 FormService 按最终行序组装）
     */
    private List<Object> mergeGroupKeys;
    /**
     * 需要纵向合并的列（最终表头叶子中文名，须与写出表头文案一致）
     */
    private List<String> mergeColumnHeaders;
    /**
     * 纵向合并区域。每项 [数据行起, 数据行止, 列]，数据行从 0 起，不含表头。
     */
    private List<int[]> verticalMerges;
    /**
     * 本次导出各页的最大份序号。仅拆列导出使用，1 表示不拆。
     */
    private Map<Long, Integer> pageCopyCount;
    /**
     * 本次导出各子表单的最大份序号。仅拆列导出使用，1 表示不拆。
     */
    private Map<Long, Integer> subFormCopyCount;

    public Boolean getNeedCommitInfo() {
        return needCommitInfo == null || needCommitInfo;
    }

    public boolean isNeedSerialNo() {
        return Boolean.TRUE.equals(needSerialNo);
    }

    /**
     * 获取字段类型Map Map<字段名称，字段类型>
     * @return
     */
    public Map<String, String> getParamTypeMap() {
        Map<String, String> paramTypeMap = new HashMap<>();
        if (CollUtil.isNotEmpty(pageFiledList)) {
            paramTypeMap.putAll(pageFiledList.stream().flatMap(e -> e.getFields().stream()).flatMap(e -> {
                if (CollUtil.isNotEmpty(e.getSubFormAnswers())) {
                    return e.getSubFormAnswers().stream();
                } else {
                    return CollUtil.newArrayList(e).stream();
                }
            }).filter(bo -> bo.getFieldName() != null && bo.getParamType() != null).collect(Collectors.toMap(FormFieldBo::getFieldName, FormFieldBo::getParamType, (a, b) -> a)));
        }
        if (CollUtil.isNotEmpty(columnConfigs)) {
            paramTypeMap.putAll(columnConfigs.stream().filter(bo -> bo.getFieldName() != null && bo.getParamType() != null).collect(Collectors.toMap(FormFieldBo::getFieldName, FormFieldBo::getParamType, (a, b) -> a)));
        }
        return paramTypeMap;
    }

    public FormExportResult() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public String getTitle() {
        return this.title;
    }

    public byte[] getBytes() {
        return this.bytes;
    }

    public boolean isHasScore() {
        return this.hasScore;
    }

    public boolean isNeedAttachments() {
        return this.needAttachments;
    }

    /**
     * 按列表列导出时，是否在最前包含「序号」列
     */
    public Boolean getNeedSerialNo() {
        return this.needSerialNo;
    }

    public List<List<Object>> getData() {
        return this.data;
    }

    /**
     * 非表单表头 -- 比如活动导出时的一些不在表单的信息
     */
    public List<String> getCustomerHeaders() {
        return this.customerHeaders;
    }

    /**
     * 自定义表头
     */
    public List<FormFieldBo> getColumnConfigs() {
        return this.columnConfigs;
    }

    public List<PageFieldBo> getPageFiledList() {
        return this.pageFiledList;
    }

    /**
     * 需要导出的附件 Map<文件名，url>
     */
    public Map<String, String> getAttachments() {
        return this.attachments;
    }

    /**
     * 行合并分组键，与导出数据行一一对应（由 FormService 按最终行序组装）
     */
    public List<Object> getMergeGroupKeys() {
        return this.mergeGroupKeys;
    }

    /**
     * 需要纵向合并的列（最终表头叶子中文名，须与写出表头文案一致）
     */
    public List<String> getMergeColumnHeaders() {
        return this.mergeColumnHeaders;
    }

    /**
     * 纵向合并区域。每项 [数据行起, 数据行止, 列]，数据行从 0 起，不含表头。
     */
    public List<int[]> getVerticalMerges() {
        return this.verticalMerges;
    }

    /**
     * 本次导出各页的最大份序号。仅拆列导出使用，1 表示不拆。
     */
    public Map<Long, Integer> getPageCopyCount() {
        return this.pageCopyCount;
    }

    /**
     * 本次导出各子表单的最大份序号。仅拆列导出使用，1 表示不拆。
     */
    public Map<Long, Integer> getSubFormCopyCount() {
        return this.subFormCopyCount;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setBytes(final byte[] bytes) {
        this.bytes = bytes;
    }

    public void setHasScore(final boolean hasScore) {
        this.hasScore = hasScore;
    }

    public void setNeedAttachments(final boolean needAttachments) {
        this.needAttachments = needAttachments;
    }

    public void setNeedCommitInfo(final Boolean needCommitInfo) {
        this.needCommitInfo = needCommitInfo;
    }

    /**
     * 按列表列导出时，是否在最前包含「序号」列
     */
    public void setNeedSerialNo(final Boolean needSerialNo) {
        this.needSerialNo = needSerialNo;
    }

    public void setData(final List<List<Object>> data) {
        this.data = data;
    }

    /**
     * 非表单表头 -- 比如活动导出时的一些不在表单的信息
     */
    public void setCustomerHeaders(final List<String> customerHeaders) {
        this.customerHeaders = customerHeaders;
    }

    /**
     * 自定义表头
     */
    public void setColumnConfigs(final List<FormFieldBo> columnConfigs) {
        this.columnConfigs = columnConfigs;
    }

    public void setPageFiledList(final List<PageFieldBo> pageFiledList) {
        this.pageFiledList = pageFiledList;
    }

    /**
     * 需要导出的附件 Map<文件名，url>
     */
    public void setAttachments(final Map<String, String> attachments) {
        this.attachments = attachments;
    }

    /**
     * 行合并分组键，与导出数据行一一对应（由 FormService 按最终行序组装）
     */
    public void setMergeGroupKeys(final List<Object> mergeGroupKeys) {
        this.mergeGroupKeys = mergeGroupKeys;
    }

    /**
     * 需要纵向合并的列（最终表头叶子中文名，须与写出表头文案一致）
     */
    public void setMergeColumnHeaders(final List<String> mergeColumnHeaders) {
        this.mergeColumnHeaders = mergeColumnHeaders;
    }

    /**
     * 纵向合并区域。每项 [数据行起, 数据行止, 列]，数据行从 0 起，不含表头。
     */
    public void setVerticalMerges(final List<int[]> verticalMerges) {
        this.verticalMerges = verticalMerges;
    }

    /**
     * 本次导出各页的最大份序号。仅拆列导出使用，1 表示不拆。
     */
    public void setPageCopyCount(final Map<Long, Integer> pageCopyCount) {
        this.pageCopyCount = pageCopyCount;
    }

    /**
     * 本次导出各子表单的最大份序号。仅拆列导出使用，1 表示不拆。
     */
    public void setSubFormCopyCount(final Map<Long, Integer> subFormCopyCount) {
        this.subFormCopyCount = subFormCopyCount;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof FormExportResult)) return false;
        final FormExportResult other = (FormExportResult) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.isHasScore() != other.isHasScore()) return false;
        if (this.isNeedAttachments() != other.isNeedAttachments()) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$needCommitInfo = this.getNeedCommitInfo();
        final Object other$needCommitInfo = other.getNeedCommitInfo();
        if (this$needCommitInfo == null ? other$needCommitInfo != null : !this$needCommitInfo.equals(other$needCommitInfo)) return false;
        final Object this$needSerialNo = this.getNeedSerialNo();
        final Object other$needSerialNo = other.getNeedSerialNo();
        if (this$needSerialNo == null ? other$needSerialNo != null : !this$needSerialNo.equals(other$needSerialNo)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        if (!java.util.Arrays.equals(this.getBytes(), other.getBytes())) return false;
        final Object this$data = this.getData();
        final Object other$data = other.getData();
        if (this$data == null ? other$data != null : !this$data.equals(other$data)) return false;
        final Object this$customerHeaders = this.getCustomerHeaders();
        final Object other$customerHeaders = other.getCustomerHeaders();
        if (this$customerHeaders == null ? other$customerHeaders != null : !this$customerHeaders.equals(other$customerHeaders)) return false;
        final Object this$columnConfigs = this.getColumnConfigs();
        final Object other$columnConfigs = other.getColumnConfigs();
        if (this$columnConfigs == null ? other$columnConfigs != null : !this$columnConfigs.equals(other$columnConfigs)) return false;
        final Object this$pageFiledList = this.getPageFiledList();
        final Object other$pageFiledList = other.getPageFiledList();
        if (this$pageFiledList == null ? other$pageFiledList != null : !this$pageFiledList.equals(other$pageFiledList)) return false;
        final Object this$attachments = this.getAttachments();
        final Object other$attachments = other.getAttachments();
        if (this$attachments == null ? other$attachments != null : !this$attachments.equals(other$attachments)) return false;
        final Object this$mergeGroupKeys = this.getMergeGroupKeys();
        final Object other$mergeGroupKeys = other.getMergeGroupKeys();
        if (this$mergeGroupKeys == null ? other$mergeGroupKeys != null : !this$mergeGroupKeys.equals(other$mergeGroupKeys)) return false;
        final Object this$mergeColumnHeaders = this.getMergeColumnHeaders();
        final Object other$mergeColumnHeaders = other.getMergeColumnHeaders();
        if (this$mergeColumnHeaders == null ? other$mergeColumnHeaders != null : !this$mergeColumnHeaders.equals(other$mergeColumnHeaders)) return false;
        final Object this$verticalMerges = this.getVerticalMerges();
        final Object other$verticalMerges = other.getVerticalMerges();
        if (this$verticalMerges == null ? other$verticalMerges != null : !this$verticalMerges.equals(other$verticalMerges)) return false;
        final Object this$pageCopyCount = this.getPageCopyCount();
        final Object other$pageCopyCount = other.getPageCopyCount();
        if (this$pageCopyCount == null ? other$pageCopyCount != null : !this$pageCopyCount.equals(other$pageCopyCount)) return false;
        final Object this$subFormCopyCount = this.getSubFormCopyCount();
        final Object other$subFormCopyCount = other.getSubFormCopyCount();
        if (this$subFormCopyCount == null ? other$subFormCopyCount != null : !this$subFormCopyCount.equals(other$subFormCopyCount)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof FormExportResult;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + (this.isHasScore() ? 79 : 97);
        result = result * PRIME + (this.isNeedAttachments() ? 79 : 97);
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $needCommitInfo = this.getNeedCommitInfo();
        result = result * PRIME + ($needCommitInfo == null ? 43 : $needCommitInfo.hashCode());
        final Object $needSerialNo = this.getNeedSerialNo();
        result = result * PRIME + ($needSerialNo == null ? 43 : $needSerialNo.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        result = result * PRIME + java.util.Arrays.hashCode(this.getBytes());
        final Object $data = this.getData();
        result = result * PRIME + ($data == null ? 43 : $data.hashCode());
        final Object $customerHeaders = this.getCustomerHeaders();
        result = result * PRIME + ($customerHeaders == null ? 43 : $customerHeaders.hashCode());
        final Object $columnConfigs = this.getColumnConfigs();
        result = result * PRIME + ($columnConfigs == null ? 43 : $columnConfigs.hashCode());
        final Object $pageFiledList = this.getPageFiledList();
        result = result * PRIME + ($pageFiledList == null ? 43 : $pageFiledList.hashCode());
        final Object $attachments = this.getAttachments();
        result = result * PRIME + ($attachments == null ? 43 : $attachments.hashCode());
        final Object $mergeGroupKeys = this.getMergeGroupKeys();
        result = result * PRIME + ($mergeGroupKeys == null ? 43 : $mergeGroupKeys.hashCode());
        final Object $mergeColumnHeaders = this.getMergeColumnHeaders();
        result = result * PRIME + ($mergeColumnHeaders == null ? 43 : $mergeColumnHeaders.hashCode());
        final Object $verticalMerges = this.getVerticalMerges();
        result = result * PRIME + ($verticalMerges == null ? 43 : $verticalMerges.hashCode());
        final Object $pageCopyCount = this.getPageCopyCount();
        result = result * PRIME + ($pageCopyCount == null ? 43 : $pageCopyCount.hashCode());
        final Object $subFormCopyCount = this.getSubFormCopyCount();
        result = result * PRIME + ($subFormCopyCount == null ? 43 : $subFormCopyCount.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "FormExportResult(shId=" + this.getShId() + ", title=" + this.getTitle() + ", bytes=" + java.util.Arrays.toString(this.getBytes()) + ", hasScore=" + this.isHasScore() + ", needAttachments=" + this.isNeedAttachments() + ", needCommitInfo=" + this.getNeedCommitInfo() + ", needSerialNo=" + this.getNeedSerialNo() + ", data=" + this.getData() + ", customerHeaders=" + this.getCustomerHeaders() + ", columnConfigs=" + this.getColumnConfigs() + ", pageFiledList=" + this.getPageFiledList() + ", attachments=" + this.getAttachments() + ", mergeGroupKeys=" + this.getMergeGroupKeys() + ", mergeColumnHeaders=" + this.getMergeColumnHeaders() + ", verticalMerges=" + this.getVerticalMerges() + ", pageCopyCount=" + this.getPageCopyCount() + ", subFormCopyCount=" + this.getSubFormCopyCount() + ")";
    }
}
