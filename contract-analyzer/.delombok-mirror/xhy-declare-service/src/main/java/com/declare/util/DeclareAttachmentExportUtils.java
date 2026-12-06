package com.declare.util;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.net.URLDecoder;
import com.declare.entity.bo.XhyProjectDeclareRecordBo;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.PageFieldBo;
import com.shy.common.enums.DeclarationSubjectEnum;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.common.util.CommonUtil;
import org.apache.commons.lang3.StringUtils;

import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 项目申报附件导出命名规则
 */
public final class DeclareAttachmentExportUtils {

    /** 按项目分组 */
    public static final int GROUP_BY_PROJECT = 1;
    /** 按字段分组 */
    public static final int GROUP_BY_FIELD = 2;

    /** 附件导出-申报表固定选项 id（非表单字段 id） */
    public static final long APPLY_DOC_FIELD_ID = -1L;
    /** 附件导出-申报表固定选项名称 */
    public static final String APPLY_DOC_FIELD_NAME = "申报表";

    private DeclareAttachmentExportUtils() {
    }

    public static boolean isApplyDocFieldId(Long fieldId) {
        return fieldId != null && fieldId == APPLY_DOC_FIELD_ID;
    }

    /**
     * 从勾选项中分离表单附件字段 id；仅勾选申报表时返回空列表（不导出全部表单附件）
     */
    public static List<Long> filterFormAttachmentFieldIds(Collection<Long> attachmentFieldIds) {
        if (CollUtil.isEmpty(attachmentFieldIds)) {
            return null;
        }
        List<Long> filtered = attachmentFieldIds.stream()
                .filter(id -> !isApplyDocFieldId(id))
                .collect(Collectors.toList());
        return filtered;
    }

    public static FormFieldBo buildApplyDocFieldOption() {
        FormFieldBo field = new FormFieldBo();
        field.setId(APPLY_DOC_FIELD_ID);
        field.setFieldName(APPLY_DOC_FIELD_NAME);
        return field;
    }

    public static boolean containsApplyDocField(Collection<Long> attachmentFieldIds) {
        if (CollUtil.isEmpty(attachmentFieldIds)) {
            return false;
        }
        return attachmentFieldIds.stream().anyMatch(DeclareAttachmentExportUtils::isApplyDocFieldId);
    }

    /**
     * 按列表顺序构建 recordId -> 全局序号（从 1 开始）
     */
    public static Map<Long, Integer> buildRecordIndexMap(List<XhyProjectDeclareRecordBo> orderedRecords) {
        if (CollUtil.isEmpty(orderedRecords)) {
            return Collections.emptyMap();
        }
        List<Long> orderedIds = orderedRecords.stream()
                .map(XhyProjectDeclareRecordBo::getId)
                .collect(Collectors.toList());
        return buildRecordIndexMapFromIds(orderedIds);
    }

    /**
     * 按已排序的 recordId 列表构建序号映射
     */
    public static Map<Long, Integer> buildRecordIndexMapFromIds(List<Long> orderedRecordIds) {
        Map<Long, Integer> recordIndexMap = new HashMap<>();
        if (CollUtil.isEmpty(orderedRecordIds)) {
            return recordIndexMap;
        }
        for (int i = 0; i < orderedRecordIds.size(); i++) {
            recordIndexMap.put(orderedRecordIds.get(i), i + 1);
        }
        return recordIndexMap;
    }

    /**
     * 申报记录是否存在多份表单页（存在 idx &gt; 1）
     */
    public static boolean hasMultipleFormEntries(List<PageFieldBo> formPageBos) {
        if (CollUtil.isEmpty(formPageBos)) {
            return false;
        }
        return formPageBos.stream()
                .map(PageFieldBo::getIdx)
                .filter(Objects::nonNull)
                .anyMatch(idx -> idx > 1);
    }

    /**
     * 申报主体根目录：序号-申报主体（不含 -1/-2 份次后缀）
     */
    public static String buildSubjectBaseFolderName(XhyProjectDeclareRecordBo record, int listSeq,
                                                    Map<Long, String> companyNameMap, Integer declarationSubject) {
        return buildProjectFolderName(record, listSeq, companyNameMap, declarationSubject, null, null);
    }

    /**
     * 附件份次目录：单份为 序号-申报主体；多份为 序号-申报主体/序号-申报主体-1、序号-申报主体-2
     */
    public static String buildAttachmentEntryFolder(String subjectBase, Integer pageIdx, boolean hasMultipleEntries) {
        if (!hasMultipleEntries) {
            return subjectBase;
        }
        int idx = pageIdx != null && pageIdx > 0 ? pageIdx : 1;
        return subjectBase + "/" + subjectBase + "-" + idx;
    }

    /**
     * 附件文件名：{字段名}-{原始文件名}
     */
    public static String buildAttachmentFileName(String fieldName, String fileUrl) {
        String sanitizedFieldName = CommonUtil.disposeFileName(StringUtils.defaultIfBlank(fieldName, "附件"));
        String originalName = sanitizeOriginalFileName(decodeOriginalFileName(fileUrl));
        return sanitizedFieldName + "-" + originalName;
    }

    /**
     * 项目文件夹名（含份次时仅用于拼接 -1/-2；根目录请用 {@link #buildSubjectBaseFolderName}）
     */
    public static String buildProjectFolderName(XhyProjectDeclareRecordBo record, int listSeq,
                                                Map<Long, String> companyNameMap, Integer declarationSubject,
                                                Integer pageIdx, String pageCompanyName) {
        String folderName;
        if (DeclarationSubjectEnum.COMPANY.getType().equals(declarationSubject)) {
            folderName = listSeq + "-" + StringUtils.defaultString(record.getDeclarer());
        } else if (DeclarationSubjectEnum.PERSON.getType().equals(declarationSubject)) {
            folderName = listSeq + "-" + StringUtils.defaultString(record.getDeclarer());
            if (StringUtils.isNotBlank(record.getCompanyName())) {
                folderName = folderName + "-" + record.getCompanyName();
            }
        } else if (DeclarationSubjectEnum.PROJECT.getType().equals(declarationSubject)) {
            String projectName = StringUtils.isNotBlank(record.getProjectName())
                    ? record.getProjectName() : StringUtils.defaultString(record.getDeclarer());
            folderName = listSeq + "-" + projectName;
            String companyName = StringUtils.isNotBlank(pageCompanyName)
                    ? pageCompanyName : companyNameMap.getOrDefault(record.getId(), "");
            if (StringUtils.isNotBlank(companyName)) {
                folderName = folderName + "-" + companyName;
            }
        } else {
            folderName = listSeq + "-" + StringUtils.defaultString(record.getDeclarer());
        }
        if (pageIdx != null) {
            folderName = folderName + "-" + pageIdx;
        }
        return CommonUtil.disposeFileName(folderName);
    }

    /**
     * 单文件附件路径：{项目文件夹}/{字段名}-{原始文件名}
     */
    public static String buildSingleFileZipPath(String projectFolder, String fieldName, String fileUrl) {
        return projectFolder + "/" + buildAttachmentFileName(fieldName, fileUrl);
    }

    /**
     * 流程申报文档：放在申报主体根目录，与 Console 单文件附件命名一致
     */
    public static void putApplyDocAttachment(Map<String, String> attachments, XhyProjectDeclareRecordBo record,
                                             int listSeq, Map<Long, String> companyNameMap,
                                             Integer declarationSubject, FormFieldBo applyDocField) {
        putApplyDocAttachment(attachments, record, listSeq, companyNameMap, declarationSubject, applyDocField, null);
    }

    /**
     * 流程申报文档：exportFieldName 为空时使用流程字段名
     */
    public static void putApplyDocAttachment(Map<String, String> attachments, XhyProjectDeclareRecordBo record,
                                             int listSeq, Map<Long, String> companyNameMap,
                                             Integer declarationSubject, FormFieldBo applyDocField,
                                             String exportFieldName) {
        putApplyDocAttachment(attachments, record, listSeq, companyNameMap, declarationSubject,
                applyDocField, exportFieldName, GROUP_BY_PROJECT);
    }

    /**
     * 流程申报文档：按项目时为 序号-主体/申报表-...；按字段时为 申报表/序号-主体-申报表-...
     */
    public static void putApplyDocAttachment(Map<String, String> attachments, XhyProjectDeclareRecordBo record,
                                             int listSeq, Map<Long, String> companyNameMap,
                                             Integer declarationSubject, FormFieldBo applyDocField,
                                             String exportFieldName, int attachmentGroupType) {
        if (applyDocField == null || StringUtils.isBlank(applyDocField.getAnswer())) {
            return;
        }
        String fieldName = CommonUtil.disposeFileName(StringUtils.defaultIfBlank(exportFieldName,
                StringUtils.defaultIfBlank(applyDocField.getFieldName(), APPLY_DOC_FIELD_NAME)));
        String subjectBase = buildSubjectBaseFolderName(record, listSeq, companyNameMap, declarationSubject);
        String originalName = sanitizeOriginalFileName(decodeOriginalFileName(applyDocField.getAnswer()));
        String zipPath = buildZipPath(subjectBase, fieldName, originalName, false, 1, attachmentGroupType);
        attachments.put(zipPath, applyDocField.getAnswer());
    }

    /**
     * 批量收集申报记录表单附件；attachmentFieldIds 为空时导出全部附件类字段
     */
    public static Map<String, String> collectRecordsFormAttachments(List<XhyProjectDeclareRecordBo> records,
                                                                    Map<Long, List<PageFieldBo>> recordAnsMap,
                                                                    Map<Long, Integer> recordIndexMap,
                                                                    Map<Long, String> companyNameMap,
                                                                    Integer declarationSubject,
                                                                    Collection<Long> attachmentFieldIds,
                                                                    int attachmentGroupType) {
        Map<String, String> attachments = new LinkedHashMap<>();
        if (CollUtil.isEmpty(records) || CollUtil.isEmpty(recordAnsMap)) {
            return attachments;
        }
        for (XhyProjectDeclareRecordBo record : records) {
            List<PageFieldBo> formPageBos = recordAnsMap.get(record.getId());
            if (CollUtil.isEmpty(formPageBos)) {
                continue;
            }
            int listSeq = recordIndexMap.getOrDefault(record.getId(), 0);
            boolean hasMultiple = hasMultipleFormEntries(formPageBos);
            String subjectBase = buildSubjectBaseFolderName(record, listSeq, companyNameMap, declarationSubject);
            for (PageFieldBo formPageBo : formPageBos) {
                String projectFolder = buildAttachmentEntryFolder(subjectBase, formPageBo.getIdx(), hasMultiple);
                for (FormFieldBo field : formPageBo.getFields()) {
                    if (shouldCollectField(field, attachmentFieldIds)) {
                        collectFieldAttachments(attachments, field, projectFolder, attachmentGroupType);
                    }
                }
            }
        }
        return attachments;
    }

    /**
     * 收集单个附件字段到导出 Map
     */
    public static void collectFieldAttachments(Map<String, String> attachments, FormFieldBo field,
                                               String projectFolder, int attachmentGroupType) {
        if (!FormFieldTypeEnum.needHyperlink(field.getParamType())) {
            return;
        }
        List<FormAnswerItem> items = getAttachmentItems(field);
        if (items.isEmpty()) {
            return;
        }
        String fieldName = CommonUtil.disposeFileName(field.getFieldName());
        boolean multiFile = items.size() > 1;
        for (int i = 0; i < items.size(); i++) {
            String originalName = sanitizeOriginalFileName(decodeOriginalFileName(items.get(i).getAnswer()));
            String zipPath = buildZipPath(projectFolder, fieldName, originalName, multiFile, i + 1, attachmentGroupType);
            attachments.put(zipPath, items.get(i).getAnswer());
        }
    }

    private static List<FormAnswerItem> getAttachmentItems(FormFieldBo field) {
        if (CollUtil.isNotEmpty(field.getAnswerItems())) {
            return field.getAnswerItems().stream()
                    .filter(e -> StringUtils.isNotBlank(e.getAnswer()))
                    .collect(Collectors.toList());
        }
        if (StringUtils.isNotBlank(field.getAnswer())) {
            FormAnswerItem item = new FormAnswerItem();
            item.setAnswer(field.getAnswer());
            return Collections.singletonList(item);
        }
        return Collections.emptyList();
    }

    private static String decodeOriginalFileName(String url) {
        if (StringUtils.isBlank(url)) {
            return "file";
        }
        String path = url.split("\\?")[0];
        int lastSlashIndex = path.lastIndexOf('/');
        if (lastSlashIndex != -1 && lastSlashIndex + 1 < path.length()) {
            path = path.substring(lastSlashIndex + 1);
        }
        return URLDecoder.decode(path, StandardCharsets.UTF_8);
    }

    private static String sanitizeOriginalFileName(String originalName) {
        String sanitized = CommonUtil.disposeFileName(originalName);
        return StringUtils.isNotBlank(sanitized) ? sanitized : "file";
    }

    private static boolean shouldCollectField(FormFieldBo field, Collection<Long> attachmentFieldIds) {
        if (!FormFieldTypeEnum.needHyperlink(field.getParamType())) {
            return false;
        }
        return CollUtil.isEmpty(attachmentFieldIds) || attachmentFieldIds.contains(field.getId());
    }

    private static String buildZipPath(String projectFolder, String fieldName, String originalName,
                                       boolean multiFile, int fileSeq, int attachmentGroupType) {
        if (attachmentGroupType == GROUP_BY_FIELD) {
            return buildFieldGroupZipPath(projectFolder, fieldName, originalName, multiFile, fileSeq);
        }
        if (multiFile) {
            return projectFolder + "/" + fieldName + "/" + fieldName + "-" + fileSeq + "-" + originalName;
        }
        return projectFolder + "/" + fieldName + "-" + originalName;
    }

    /**
     * 按字段导出路径：单份为 字段名/序号-主体-字段名-...；多份为 字段名/序号-主体/序号-主体-N/序号-主体-N-字段名-...
     */
    private static String buildFieldGroupZipPath(String entryFolderPath, String fieldName, String originalName,
                                                 boolean multiFile, int fileSeq) {
        String namePrefix;
        if (entryFolderPath.contains("/")) {
            String entryFolder = entryFolderPath.substring(entryFolderPath.lastIndexOf('/') + 1);
            namePrefix = entryFolder + "-" + fieldName;
            if (multiFile) {
                namePrefix = namePrefix + "-" + fileSeq;
            }
            return fieldName + "/" + entryFolderPath + "/" + namePrefix + "-" + originalName;
        }
        namePrefix = entryFolderPath + "-" + fieldName;
        if (multiFile) {
            namePrefix = namePrefix + "-" + fileSeq;
        }
        return fieldName + "/" + namePrefix + "-" + originalName;
    }
}
