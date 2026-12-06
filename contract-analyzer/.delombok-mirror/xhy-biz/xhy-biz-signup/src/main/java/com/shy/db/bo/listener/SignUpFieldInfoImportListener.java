package com.shy.db.bo.listener;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.entity.FormOption;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.db.entity.XhyFormField;
import com.shy.db.vo.SignUpFieldInfoImportItemVo;
import com.shy.db.vo.SignUpFieldInfoImportVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 报名信息导入解析监听器：只做 Excel 解析 + 字段值校验与转换，**不读写数据库**。
 * 预检与导入共用同一份解析结果（导入复用预检结论，避免两次解析结果不一致）。
 *
 * <p>模板约定：第 1 行为提示行、第 2 行为列名行，数据从第 3 行开始；
 * 匹配列固定为「身份证」「手机号」（至少保留一列），其余列为该活动对 C 端隐藏（onShow=0）的报名字段。</p>
 *
 * @author lxl
 */
public class SignUpFieldInfoImportListener extends AnalysisEventListener<LinkedHashMap<Integer, String>> {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SignUpFieldInfoImportListener.class);
    /**
     * 匹配列：身份证（优先）
     */
    private static final String ID_CARD_HEAD = "身份证";
    /**
     * 匹配列：手机号（兜底）
     */
    private static final String MOBILE_HEAD = "手机号";
    /**
     * 列名行下标（0 基）：第 1 行是提示行，第 2 行才是列名
     */
    private static final int HEAD_ROW_INDEX = 1;
    private final List<SignUpFieldInfoImportVo> rows;
    /**
     * 允许导入的字段：列名 -> 字段定义（仅该活动 onShow=0 且可导入的字段）
     */
    private final Map<String, XhyFormField> fieldNameMap;
    /**
     * 列下标 -> 字段定义
     */
    private final Map<Integer, XhyFormField> headMap = new HashMap<>();
    private Integer idCardColumn;
    private Integer mobileColumn;

    public SignUpFieldInfoImportListener(List<SignUpFieldInfoImportVo> rows, List<XhyFormField> importFields) {
        this.rows = rows;
        // 同名去重，防止重复字段导致收集报错
        this.fieldNameMap = importFields.stream().collect(Collectors.toMap(XhyFormField::getFieldName, e -> e, (a, b) -> a));
    }

    @Override
    public void invokeHeadMap(Map<Integer, String> headMap, AnalysisContext context) {
        // 只在列名行做校验，提示行直接跳过
        if (context.readRowHolder().getRowIndex() != HEAD_ROW_INDEX) {
            return;
        }
        if (CollUtil.isEmpty(headMap)) {
            throw new ValidateException("解析错误，请确认表头在 excel 第二行，且不要改动模板表头！");
        }
        for (Map.Entry<Integer, String> entry : headMap.entrySet()) {
            String headName = StringUtils.trimToEmpty(entry.getValue());
            if (ID_CARD_HEAD.equals(headName)) {
                this.idCardColumn = entry.getKey();
                continue;
            }
            if (MOBILE_HEAD.equals(headName)) {
                this.mobileColumn = entry.getKey();
                continue;
            }
            XhyFormField field = fieldNameMap.get(headName);
            if (field == null) {
                // 只允许导入模板内的隐藏字段列：防止用户自行加列把 C 端可见字段覆盖掉
                throw new ValidateException("模板不支持的列：{}，请使用下载的模板导入", headName);
            }
            this.headMap.put(entry.getKey(), field);
        }
        if (this.idCardColumn == null && this.mobileColumn == null) {
            throw new ValidateException("模板缺少匹配列，请保留「身份证」或「手机号」列");
        }
        if (this.headMap.isEmpty()) {
            throw new ValidateException("模板中没有可导入的字段列：请先在报名设置中把需要回填的字段设为「用户不可见」");
        }
    }

    @Override
    public void invoke(LinkedHashMap<Integer, String> data, AnalysisContext context) {
        int rowNo = context.readRowHolder().getRowIndex() + 1;
        String idCard = idCardColumn == null ? null : StringUtils.trimToNull(data.get(idCardColumn));
        String mobile = mobileColumn == null ? null : StringUtils.trimToNull(data.get(mobileColumn));
        Map<Long, String> rawValues = new LinkedHashMap<>();
        Map<Long, List<FormAnswerItem>> fieldAnswers = new LinkedHashMap<>();
        List<SignUpFieldInfoImportItemVo> items = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        for (Map.Entry<Integer, XhyFormField> entry : headMap.entrySet()) {
            XhyFormField field = entry.getValue();
            String value = StringUtils.trimToNull(data.get(entry.getKey()));
            // 空单元格表示本次不动该字段（不清空已填好的值）
            if (value == null) {
                continue;
            }
            try {
                List<FormAnswerItem> answerItems = dealFieldValue(field, value);
                rawValues.put(field.getId(), value);
                fieldAnswers.put(field.getId(), answerItems);
                SignUpFieldInfoImportItemVo item = new SignUpFieldInfoImportItemVo();
                item.setFieldName(field.getFieldName());
                item.setNewValue(value);
                items.add(item);
            } catch (Exception e) {
                // 行级错误收集起来整行返回，预检时一次性提示，不在解析阶段中断整个文件
                errors.add(StringUtils.defaultIfBlank(e.getMessage(), "字段值校验失败"));
            }
        }
        // 整行（匹配列 + 所有字段列）都为空时视为空行，直接跳过
        if (idCard == null && mobile == null && rawValues.isEmpty()) {
            return;
        }
        if (idCard == null && mobile == null) {
            errors.add("身份证与手机号均为空，无法匹配报名记录");
        }
        SignUpFieldInfoImportVo row = new SignUpFieldInfoImportVo();
        row.setRowNo(rowNo);
        row.setIdCard(idCard);
        row.setMobile(mobile);
        row.setRawValues(rawValues);
        row.setFieldAnswers(fieldAnswers);
        row.setItems(items);
        row.setMatched(Boolean.FALSE);
        row.setChanged(Boolean.FALSE);
        row.setError(errors.isEmpty() ? null : String.join("；", errors));
        rows.add(row);
    }

    /**
     * 校验并转换单元格值。
     * 选项类字段必须命中字段已配置的选项（不自动新建选项）；日期字段先校验可解析性，
     * 避免 dealAnswer 解析失败后静默丢值；其余类型统一交给 dealAnswer 转换，保证与页面填写口径一致。
     */
    private List<FormAnswerItem> dealFieldValue(XhyFormField field, String value) {
        String paramType = field.getParamType();
        if (FormFieldTypeEnum.hasOption(paramType)) {
            Set<String> optionNames = CollUtil.isEmpty(field.getOption()) ? Collections.emptySet() : field.getOption().stream().map(FormOption::getT).collect(Collectors.toSet());
            for (String one : value.split(",")) {
                // 选项值允许「选项\n补充说明」两段式，取第一段比对
                String optionValue = one.trim().split("\\r?\\n")[0].trim();
                if (!optionNames.contains(optionValue)) {
                    throw new ValidateException("字段「{}」的选项值「{}」不在字段选项中", field.getFieldName(), optionValue);
                }
            }
        }
        if (FormFieldTypeEnum.DATE.getCode().equals(paramType) && !isParsableDate(value)) {
            throw new ValidateException("字段「{}」的值「{}」不是合法日期", field.getFieldName(), value);
        }
        FormFieldBo fieldBo = new FormFieldBo();
        BeanUtils.copyProperties(field, fieldBo);
        return fieldBo.dealAnswer(value, null, true);
    }

    /**
     * 日期可解析性校验（覆盖 hutool 与 DateUtils 两套解析口径）
     */
    private boolean isParsableDate(String value) {
        try {
            DateUtil.parse(value);
            return true;
        } catch (Exception e) {
            log.debug("日期字段值解析失败：{}", value);
            return false;
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        if (rows.isEmpty()) {
            throw new ValidateException("excel 中没有可导入的数据行");
        }
        // 同一文件内匹配键重复时直接报错，避免同一人被动两次
        Set<String> idCards = new HashSet<>();
        Set<String> mobiles = new HashSet<>();
        for (SignUpFieldInfoImportVo row : rows) {
            if (StringUtils.isNotBlank(row.getIdCard()) && !idCards.add(row.getIdCard())) {
                throw new ValidateException("excel 中存在重复的身份证号：{}", row.getIdCard());
            }
            if (StringUtils.isNotBlank(row.getMobile()) && !mobiles.add(row.getMobile())) {
                throw new ValidateException("excel 中存在重复的手机号：{}", row.getMobile());
            }
        }
    }
}
