package com.shy.common.util;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.net.URLDecoder;
import cn.hutool.http.HttpRequest;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.bo.PageFieldBo;
import com.shy.common.entity.FormParamLimit;
import com.shy.common.enums.FormFieldTypeEnum;
import org.apache.commons.lang3.StringUtils;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description 表单答案工具类
 * @createTime 2025年07月24日 10:59:00
 */
public class FormAnswerUtils {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(FormAnswerUtils.class);

    public static String getAnswer(List<FormAnswerItem> formAnswerItems) {
        if (CollUtil.isEmpty(formAnswerItems)) {
            return "";
        }
        return formAnswerItems.stream().map(e -> CommonUtil.isNotBlank(e.getOtherOption()) ? e.getAnswer() + ":" + e.getOtherOption() : e.getAnswer()).filter(Objects::nonNull).collect(Collectors.joining(","));
    }

    public static String getLineSeparatorAnswer(List<FormAnswerItem> formAnswerItems) {
        if (CollUtil.isEmpty(formAnswerItems)) {
            return "";
        }
        return formAnswerItems.stream().map(e -> CommonUtil.isNotBlank(e.getOtherOption()) ? e.getAnswer() + ":" + e.getOtherOption() : e.getAnswer()).filter(Objects::nonNull).collect(Collectors.joining(System.lineSeparator()));
    }

    /**
     * 合并子表单多份(idx)字段答案，与表单导出 {@code FormServiceImpl#getSubAnswers} 逻辑一致
     */
    public static List<FormFieldBo> mergeSubFormFieldAnswers(List<FormFieldBo> fieldAnswers) {
        if (CollUtil.isEmpty(fieldAnswers)) {
            return Collections.emptyList();
        }
        Map<Long, List<FormFieldBo>> subAnsMap = fieldAnswers.stream().collect(Collectors.groupingBy(FormFieldBo::getId));
        return subAnsMap.values().stream().map(e -> {
            FormFieldBo formFieldBo = e.get(0);
            List<FormAnswerItem> allAnswerItems = e.stream().flatMap(a -> a.getAnswerItems().stream()).collect(Collectors.toList());
            formFieldBo.setAnswerItems(allAnswerItems);
            return formFieldBo;
        }).sorted(Comparator.comparingInt(FormFieldBo::getSortOrder)).collect(Collectors.toList());
    }

    public static Map<Long, List<FormAnswerItem>> toFieldAnswerMap(List<FormFieldBo> mergedFields) {
        if (CollUtil.isEmpty(mergedFields)) {
            return Collections.emptyMap();
        }
        return mergedFields.stream().collect(Collectors.toMap(FormFieldBo::getId, FormFieldBo::getAnswerItems, (a, b) -> a));
    }

    /**
     * 回写归一：把客户端回传的展示文案「至今」还原成日期约定值（同一份答案里逐项处理）。
     * 只处理日期字段，其它类型不动；判空后逐项替换，避免把「至今」当成日期文本落库。
     */
    public static void normalizePresentAnswers(List<FormAnswerItem> answerItems, String paramType, FormParamLimit limit) {
        if (CollUtil.isEmpty(answerItems) || !FormFieldTypeEnum.DATE.getCode().equals(paramType)) {
            return;
        }
        for (FormAnswerItem item : answerItems) {
            if (item != null) {
                item.setAnswer(FormDateUtils.normalizePresentAnswer(item.getAnswer(), paramType, limit));
            }
        }
    }

    public static List<FormPageBo> transField2Page(Long formId, List<FormFieldBo> fieldAnswers) {
        if (fieldAnswers == null) {
            return Collections.emptyList();
        }
        return fieldAnswers.stream().collect(Collectors.groupingBy(FormFieldBo::getPageId)).entrySet().stream().map(e -> buildPage(e, formId)).map(FormAnswerUtils::buildIdx).collect(Collectors.toList());
    }

    private static FormPageBo buildIdx(PageFieldBo pageFieldBo) {
        Map<Integer, List<FormFieldBo>> idxMap = pageFieldBo.getFields().stream().collect(Collectors.groupingBy(FormFieldBo::getIdx));
        List<PageFieldBo> pageFieldBos = idxMap.entrySet().stream().map(e -> {
            PageFieldBo answer = new PageFieldBo();
            answer.setFields(e.getValue());
            answer.setPageId(pageFieldBo.getPageId());
            answer.setIdx(e.getKey());
            return answer;
        }).collect(Collectors.toList());
        FormPageBo pageBo = new FormPageBo();
        pageBo.setId(pageFieldBo.getPageId());
        pageBo.setFormId(pageFieldBo.getFormId());
        pageBo.setPageFieldAnswers(pageFieldBos);
        return pageBo;
    }

    private static PageFieldBo buildPage(Map.Entry<Long, List<FormFieldBo>> pageFieldAnswer, Long formId) {
        PageFieldBo answer = new PageFieldBo();
        answer.setFields(pageFieldAnswer.getValue());
        answer.setPageId(pageFieldAnswer.getKey());
        answer.setFormId(formId);
        return answer;
    }

    public static List<FormFieldBo> transPage2Field(List<PageFieldBo> subFieldAnswers) {
        if (CollUtil.isEmpty(subFieldAnswers)) {
            return Collections.emptyList();
        }
        return subFieldAnswers.stream().flatMap(e -> e.getFields().stream().peek(f -> f.setIdx(e.getIdx()))).collect(Collectors.toList());
    }

    public static void dealRowData(Map<String, String> attachments, List<Object> rowData, FormFieldBo answer, String attachmentFileName, boolean needDir) {
        if (answer == null || StringUtils.isBlank(answer.getAnswer())) {
            rowData.add("");
            return;
        }
        if (FormFieldTypeEnum.needHyperlink(answer.getParamType())) {
            String ans = COSClientUtils.dealExportAddress(answer.getAnswer());
            if (StringUtils.isNotBlank(ans)) {
                //多文件上传字段和answerItems有多个的情况（page可以提交多页）需要逐个处理
                ans = answer.getAnswerItems().stream().filter(e -> StringUtils.isNotBlank(e.getAnswer())).map(e -> {
                    String fileName = attachmentFileName + getFileName(e, answer, needDir);
                    attachments.put(fileName, e.getAnswer());
                    return COSClientUtils.dealExportAddress(e.getAnswer());
                }).collect(Collectors.joining(";"));
            }
            rowData.add(ans);
        } else if (FormFieldTypeEnum.HAND_SIGN.getCode().equals(answer.getParamType())) {
            try {
                String ans = COSClientUtils.dealExportAddress(answer.getAnswer());
                // 手写签名图片下载必须带超时（Hutool 便捷方法默认无超时）
                rowData.add(HttpRequest.get(ans).timeout(HttpTimeout.FILE_MS).execute().bodyBytes());
            } catch (Exception e) {
                log.error(e.getMessage());
                rowData.add("");
            }
        } else if (FormFieldTypeEnum.FULL_INPUT.getCode().equals(answer.getParamType())) {
            String content = COSClientUtils.getContentByUrl(answer.getAnswer());
            rowData.add(HtmlUtils.html2Text(content));
        } else {
            // 日期「至今」在导出时转成展示文案，其余类型保持原答案
            rowData.add(FormDateUtils.displayAnswer(answer.lineSeparatorAnswer(), answer.getParamType(), answer.getFormParamLimit()));
        }
    }

    private static String getFileName(FormAnswerItem answerItem, FormFieldBo fieldBo, boolean needDir) {
        String url = answerItem.getAnswer().split("\\?")[0];
        // 找到最后一个 '/' 的位置
        int lastSlashIndex = url.lastIndexOf('/');
        // 如果找到，则截取该位置之后的部分；否则返回整个字符串
        if (lastSlashIndex != -1 && lastSlashIndex + 1 < url.length()) {
            url = url.substring(lastSlashIndex + 1);
        }
        if (needDir) {
            //单个文件名带上字段名
            String prefix = CollUtil.isNotEmpty(fieldBo.getAnswerItems()) && fieldBo.getAnswerItems().size() > 1 ? "" : fieldBo.getFieldName() + "_";
            return prefix + URLDecoder.decode(url, StandardCharsets.UTF_8);
        }
        return "_" + URLDecoder.decode(url, StandardCharsets.UTF_8);
    }

    private static String getSuffix(String answers) {
        if (StringUtils.isBlank(answers)) {
            return "";
        }
        if (answers.contains(COSClientUtils.DOT)) {
            if (answers.contains(COSClientUtils.QUESTION_MARK)) {
                return answers.substring(answers.lastIndexOf(COSClientUtils.DOT), answers.lastIndexOf(COSClientUtils.QUESTION_MARK)).toLowerCase();
            }
            return answers.substring(answers.lastIndexOf(COSClientUtils.DOT)).toLowerCase();
        }
        return answers;
    }
}
