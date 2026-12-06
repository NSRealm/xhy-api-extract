package com.shy.common.bo;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateException;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.PhoneUtil;
import cn.hutool.core.util.StrUtil;
import com.shy.common.entity.FormOption;
import com.shy.common.entity.FormParamLimit;
import com.shy.common.enums.Constants;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.common.enums.GenderEnum;
import com.shy.common.enums.StaticFieldPool;
import com.shy.common.exception.BizException;
import com.shy.common.util.*;
import org.apache.commons.lang3.StringUtils;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;
import static com.shy.common.enums.StaticFieldPool.*;
import java.util.regex.Pattern;

public class FormFieldBo implements Serializable {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(FormFieldBo.class);
    private Long id;
    @NotNull(groups = Valid.Create.class, message = "shId不能为空!")
    private Integer shId;
    @NotNull(groups = Valid.Create.class, message = "pageId不能为空!")
    private Long pageId;
    /**
     * 配置关联主体的id，可能为活动、新闻、培训
     */
    @NotNull(groups = Valid.Create.class, message = "formId不能为空!")
    private Long formId;
    /**
     * 子表单类型使用，引用的formId
     */
    private Long refForm;
    /**
     * 引用的字段id，如果没有则是0
     */
    private Long refId;
    /**
     * 题目名
     */
    @NotBlank(groups = Valid.Create.class, message = "字段名称不能为空!")
    private String fieldName;
    /**
     * 校验是否唯一
     */
    private Boolean checkUnique = false;
    private Boolean modifyAudit;
    private Boolean needCover;
    /**
     * 名录列表是否标识"已过期"（仅日期字段生效）
     */
    private Boolean markExpired;
    /**
     * 名录列表列宽(px)，与表单布局 width（1标准/2双倍）无关
     */
    private String columnWidth;
    private Boolean expertShow;
    /**
     * 是否导出
     */
    private Boolean canExport;
    /**
     * 参数限制
     * 文件上传限制
     * {
     * fileSize:"", 文件大小 图片 10-50M 文件 50-200M 视频 200-1000M
     * fileNum:"", 文件数量 0-9
     * allowZip:"", 是否允许上传压缩
     * limitLength:"" 输入框限定长度 0 - 128 || 或数据库标准
     * }
     */
    private FormParamLimit formParamLimit;
    /**
     * 示例文件链接。多个示例时出参仍是第一个真实地址，完整列表见 sampleFileUrls。
     */
    private String sampleFileUrl;
    /**
     * 示例文件列表，不入库。仅多文件上传字段使用。
     */
    private List<String> sampleFileUrls;
    /**
     * 表单对应字段名
     */
    private String fieldProperty;
    /**
     * 提示信息
     */
    private String tipMsg;
    /**
     * 详细说明
     */
    private String fullTips;
    /**
     * 字段宽度 1标准宽度 2双倍宽度
     */
    private Integer width;
    /**
     * 字段得分上限
     */
    private Double scoreLimit;
    /**
     * 计分方式：1加分 2减分
     */
    private Integer scoreCalcType;
    /**
     * 题目选项  格式：[{"t":"你好"},{"t":"我好"},{"t":"大家好","i":1},{"t":"大家好","j":"123"}]
     * t表示text,i表示input用于判断是否带输入框,j表示跳转到指定题目
     */
    private List<FormOption> option;
    /**
     * 参数类型
     */
    @NotBlank(groups = Valid.Create.class, message = "字段类型不能为空!")
    private String paramType;
    private String bzType;
    /**
     * 原始字段名
     */
    private String originFieldName;
    /**
     * 字段输入正则表达式
     */
    private String regEx;
    /**
     * 是否必填
     */
    private Boolean required;
    /**
     * 固定字段，无法修改
     */
    private Boolean fixed;
    /**
     * 默认值
     */
    private String defaultValue;
    /**
     * 是否开启计数
     */
    private Boolean counterEnable;
    /**
     * 是否可编辑
     */
    private Boolean editable;
    /**
     * 是否展示
     */
    private Integer onShow;
    private Integer sortOrder;
    private Integer flag;
    /**
     * 当页允许多次提交时，页内多个答案数组下标，从1开始
     */
    private Integer idx;
    private Long recordId;
    private Long answerId;
    private Boolean deleted;
    /**
     * 复制来源字段 id。拷贝表单后 Word 模板占位符仍按源字段 id 替换，需要把这条血缘带到 BO。
     */
    private Long oldId;
    private Date createTime;
    private Date updateTime;
    private List<FormAnswerItem> answerItems;
    private Integer subjectType;
    /**
     * 子表单答案 4.4
     */
    private List<FormFieldBo> subFormAnswers;
    /**
     * 子表单答案
     */
    private List<PageFieldBo> subFieldAnswers;
    /**
     * 通行证字段特殊显示, 星星参数
     */
    private Boolean star;

    public FormFieldBo(String fieldProperty, String fieldName) {
        this.fieldProperty = fieldProperty;
        this.fieldName = fieldName;
    }

    /**
     * 兼容3.2.2
     */
    public Long getDynamicFieldId() {
        return id;
    }

    /**
     * 兼容3.2.3
     */
    public String getQuestionTitle() {
        return fieldName;
    }

    public List<FormOption> getOption() {
        return option == null ? new ArrayList<>(0) : option;
    }

    public Double scoreLimitToCompare() {
        return scoreLimit == null || scoreLimit == 0 ? Double.MAX_VALUE : scoreLimit;
    }

    public List<FormFieldBo> getSubFormAnswers() {
        return CollUtil.isNotEmpty(subFormAnswers) ? subFormAnswers : FormAnswerUtils.transPage2Field(subFieldAnswers);
    }

    /**
     * 兼容4.5
     * @return
     */
    public List<PageFieldBo> getSubFieldAnswers() {
        return subFieldAnswers != null ? subFieldAnswers : trans2(subFormAnswers);
    }

    private List<PageFieldBo> trans2(List<FormFieldBo> subFormAnswers) {
        if (subFormAnswers == null) {
            return null;
        }
        Map<Integer, List<FormFieldBo>> map = subFormAnswers.stream().collect(Collectors.groupingBy(FormFieldBo::getIdx));
        return map.entrySet().stream().map(e -> {
            PageFieldBo pageFieldBo = new PageFieldBo();
            pageFieldBo.setIdx(e.getKey());
            pageFieldBo.setFields(e.getValue());
            return pageFieldBo;
        }).collect(Collectors.toList());
    }

    public Long getPageId() {
        return pageId == null ? 0 : pageId;
    }

    public Integer getSortOrder() {
        return sortOrder == null ? -1 : sortOrder;
    }

    public Integer getIdx() {
        return idx == null ? 1 : idx;
    }

    public List<FormAnswerItem> getAnswerItems() {
        return answerItems == null ? new ArrayList<>(0) : answerItems;
    }

    public List<FormAnswerItem> answerItemWithRecordId() {
        //如果是子表单类型，把recordId放到answer里面，用于前端取子表单的答案
        if (Objects.equals(paramType, FormFieldTypeEnum.SUB_FORM.getCode())) {
            return Collections.singletonList(new FormAnswerItem(recordId));
        }
        return answerItems;
    }

    public void setAnswerItems(List<FormAnswerItem> answerItems) {
        if (answerItems != null && FormFieldTypeEnum.DATE.getCode().equals(this.paramType)) {
            // 客户端可能把展示文案「至今」原样回写：先按日期粒度还原成 9998 约定值，再做分隔符归一
            FormAnswerUtils.normalizePresentAnswers(answerItems, this.paramType, this.formParamLimit);
            answerItems.forEach(a -> {
                if (a != null && a.getAnswer() != null) {
                    a.setAnswer(a.getAnswer().replace('/', '-'));
                }
            });
        }
        this.answerItems = answerItems;
    }

    public String joinBizValue() {
        return getAnswerItems().stream().map(FormAnswerItem::getBizValue).filter(CommonUtil::isNotBlank).collect(Collectors.joining(";"));
    }

    public void resetId() {
        if (this.refId != null && this.refId > 0) {
            this.id = refId;
        }
    }

    public String getAnswer() {
        return FormAnswerUtils.getAnswer(answerItems);
    }

    public String lineSeparatorAnswer() {
        return FormAnswerUtils.getLineSeparatorAnswer(answerItems);
    }

    /**
     * @param needTrimAll 是否去除首尾空格
     * @return
     */
    public List<FormAnswerItem> dealAnswer(String answer, Map<String, Integer> industryMap, boolean needTrimAll) {
        if (answer == null) {
            return Collections.emptyList();
        }
        if (needTrimAll) {
            answer = StrUtil.trimStart(answer);
            answer = StrUtil.trimEnd(answer);
        }
        List<FormAnswerItem> ans = new ArrayList<>();
        if (StringUtils.isBlank(answer)) {
            return ans;
        }
        if (MOBILE.getFieldProperty().equals(this.getFieldProperty()) && Constants.isProd()) {
            List<String> mobiles = CommonUtil.getTrimBothCharsArray(answer);
            for (String mobile : mobiles) {
                if (!PhoneUtil.isPhone(mobile)) {
                    throw new BizException("手机号码{}不合法！", answer);
                }
            }
        }
        try {
            if (GENDER.getFieldProperty().equals(this.getFieldProperty())) {
                FormAnswerItem answerItem = new FormAnswerItem();
                answerItem.setAnswer(GenderEnum.getByGender(answer));
                answerItem.setBizValue(GenderEnum.getByDescStrict(answer));
                ans.add(answerItem);
            } else if (INDUSTRY_IDS.getFieldProperty().equals(this.getFieldProperty()) || CLASSIFICATION_ID_LIST.getFieldProperty().equals(this.getFieldProperty())) {
                ans = Arrays.stream(answer.split(",")).map(e -> {
                    FormAnswerItem answerItem = new FormAnswerItem();
                    answerItem.setAnswer(e);
                    answerItem.setBizValue(industryMap == null ? null : industryMap.getOrDefault(e, 0).toString());
                    return answerItem;
                }).collect(Collectors.toList());
            } else if (FormFieldTypeEnum.REGION.getCode().equals(paramType)) {
                ans = Collections.singletonList(new FormAnswerItem(answer, RegionCache.getCodeByFullName(answer)));
            } else if (INTERNATIONAL_CODE.getFieldProperty().equals(this.getFieldProperty())) {
                ans = Collections.singletonList(new FormAnswerItem(answer, RegionCache.getRegionSelectionCode(answer)));
            } else if (FormFieldTypeEnum.hasOption(this.getParamType())) {
                Map<String, Integer> optionMap = this.getOption().stream().collect(Collectors.toMap(FormOption::getT, FormOption::getId));
                if (FormFieldTypeEnum.multiSelect(this.getParamType())) {
                    ans = Arrays.stream(answer.split(",")).map(e -> {
                        String[] arr = e.trim().split("\\r?\\n");
                        FormAnswerItem answerItem = new FormAnswerItem();
                        answerItem.setAnswer(arr[0]);
                        answerItem.setBizValue(optionMap.getOrDefault(arr[0], 0).toString());
                        if (arr.length == 2) {
                            answerItem.setOtherOption(arr[1]);
                        }
                        return answerItem;
                    }).collect(Collectors.toList());
                } else {
                    String[] arr = answer.split("\\r?\\n");
                    FormAnswerItem answerItem = new FormAnswerItem(arr[0], optionMap.getOrDefault(arr[0], 0).toString());
                    if (arr.length == 2) {
                        answerItem.setOtherOption(arr[1]);
                    }
                    ans = Collections.singletonList(answerItem);
                }
            } else if (FormFieldTypeEnum.SECONDARY_LINKAGE.getCode().equals(this.getParamType())) {
                List<FormOption> childOptions = this.getOption().stream().filter(e -> e.getChildren() != null).flatMap(e -> e.getChildren().stream()).collect(Collectors.toList());
                Map<String, Integer> childOptionMap = childOptions.stream().collect(Collectors.toMap(FormOption::getT, FormOption::getId));
                String option = answer.split("\\r?\\n")[0].trim();
                if (!childOptionMap.containsKey(option)) {
                    throw new BizException("字段：{}，选项：{}不存在", this.getFieldName(), option);
                }
                Integer id = childOptionMap.get(option);
                for (FormOption formOption : this.getOption()) {
                    for (FormOption child : formOption.getChildren()) {
                        if (child.getId().equals(id)) {
                            option = formOption.getT() + "," + child.getT();
                            break;
                        }
                    }
                }
                FormAnswerItem answerItem = new FormAnswerItem(option, id.toString());
                ans = Collections.singletonList(answerItem);
            } else if (FormFieldTypeEnum.DATE.getCode().equals(this.getParamType())) {
                try {
                    DateTime date = DateUtil.parse(answer);
                    ans = Collections.singletonList(new FormAnswerItem(DateUtil.format(date, getDateFormatter())));
                } catch (Exception e) {
                    try {
                        Date dateTime = DateUtils.parseDate(answer);
                        ans = Collections.singletonList(new FormAnswerItem(DateUtil.format(dateTime, getDateFormatter())));
                    } catch (DateException ex) {
                        log.error(ex.getMessage());
                    }
                }
            } else if (FormFieldTypeEnum.MULTI_UPLOAD.getCode().equals(this.getParamType()) || FormFieldTypeEnum.MULTI_FILE_UPLOAD.getCode().equals(this.getParamType())) {
                return Arrays.stream(answer.split(",")).map(FormAnswerItem::new).collect(Collectors.toList());
            } else {
                ans = Collections.singletonList(new FormAnswerItem(answer));
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
        return ans;
    }

    private String getDateFormatter() {
        if (this.getFormParamLimit() == null || StringUtils.isBlank(this.getFormParamLimit().getDateSize()) || this.getFormParamLimit().getDateSize().equals("day")) {
            return "yyyy-MM-dd";
        }
        if (this.getFormParamLimit().getDateSize().equals("month")) {
            return "yyyy-MM";
        }
        return "yyyy";
    }

    /**
     * 获取答案映射key
     */
    public String getAnswerMapKey() {
        //优先取常量池id
        if (StringUtils.isNotBlank(this.fieldProperty) && StaticFieldPool.PROPERTY_ID_MAP.containsKey(this.fieldProperty)) {
            return StaticFieldPool.getIdByFieldProperty(this.fieldProperty).toString();
        }
        //如果字段不在常量池，再取引用的id，如果不是引用的字段，则取自身的id当做key
        return this.refId == null || this.refId == -1 ? (this.id == null ? null : this.id.toString()) : this.refId.toString();
    }

    public List<FormAnswerItem> getAnswerItemsByPriority(Map<String, List<FormAnswerItem>> answer) {
        if (answer == null) {
            return null;
        }
        //优先取常量池id
        if (answer.containsKey(StaticFieldPool.getIdByFieldProperty(fieldProperty).toString())) {
            return answer.get(StaticFieldPool.getIdByFieldProperty(fieldProperty).toString());
        }
        //如果字段不在常量池，再取引用的id
        if (this.refId != null && this.refId != -1 && answer.containsKey(this.refId.toString())) {
            return answer.get(this.refId.toString());
        }
        //如果不是引用的字段，则取自身的id
        return answer.get(this.id.toString());
    }

    public String finalDateAnswer(String answer) {
        Date date = DateUtils.parseDate(answer);
        return DateUtils.formatDate(date, getDateFormatter());
    }

    public static List<FormFieldBo> assembleAnswers(List<FormFieldBo> to, List<FormFieldBo> from) {
        Map<String, List<FormAnswerItem>> listMap = from.stream().collect(Collectors.toMap(FormFieldBo::getAnswerMapKey, FormFieldBo::getAnswerItems));
        to.forEach(field -> {
            String answerMapKey = field.getAnswerMapKey();
            //创建新对象，避免破坏引用的值
            List<FormAnswerItem> answerItemList = listMap.getOrDefault(answerMapKey, new ArrayList<>(0)).stream().map(FormAnswerItem::clone).collect(Collectors.toList());
            //如果没有答案，需要创建一个空对象，方便对齐
            if (answerItemList.isEmpty()) {
                answerItemList.add(new FormAnswerItem("-"));
            }
            if (field.getAnswerItems() == null) {
                field.setAnswerItems(answerItemList);
            } else {
                field.getAnswerItems().addAll(answerItemList);
            }
        });
        return to;
    }

    public String uniqueKey() {
        return StringUtils.isNotBlank(fieldProperty) ? fieldProperty : fieldName;
    }

    /**
     * 根据formParamLimit和其他字段约束验证answerItems。
     * 如果验证失败，抛出ValidateException异常。
     */
    public void validateAnswerItems() {
        // 1. 基础验证
        validateBasicRequirements();
        // 2. 如果没有参数限制，直接返回
        if (formParamLimit == null) return;
        // 3. 获取字段类型枚举
        FormFieldTypeEnum type = FormFieldTypeEnum.getByCode(paramType);
        if (type == null) return;
        // 4. 验证多选项数量限制
        validateMultiItemCount();
        // 5. 验证文件上传限制
        validateFileUploadLimits();
        // 6. 验证每个答案项
        validateIndividualAnswers();
        // 7. 验证选项有效性
        validateOptionSelections();
    }

    /**
     * 基础验证：必填项检查和初始化
     */
    private void validateBasicRequirements() {
        if (answerItems == null) {
            answerItems = new ArrayList<>();
        }
        if (required != null && required && answerItems.isEmpty()) {
            throw new ValidateException("字段为必填项：" + fieldName);
        }
    }

    /**
     * 验证多选项数量限制
     */
    private void validateMultiItemCount() {
        int itemCount = answerItems.size();
        // 多选字段验证
        if (FormFieldTypeEnum.multiSelect(paramType)) {
            validateSelectLimits(itemCount, "选项");
        }
        // 多文件上传验证
        if (isMultiFileUploadType()) {
            validateSelectLimits(itemCount, "文件");
        }
    }

    /**
     * 验证选择数量限制
     */
    private void validateSelectLimits(int itemCount, String itemType) {
        if (formParamLimit.getSelectLimitMin() != null && itemCount < formParamLimit.getSelectLimitMin()) {
            throw new ValidateException("选择的" + itemType + "数量过少，字段：" + fieldName + "，最少需要：" + formParamLimit.getSelectLimitMin());
        }
        if (formParamLimit.getSelectLimitMax() != null && itemCount > formParamLimit.getSelectLimitMax()) {
            throw new ValidateException("选择的" + itemType + "数量过多，字段：" + fieldName + "，最多允许：" + formParamLimit.getSelectLimitMax());
        }
    }

    /**
     * 验证文件上传限制
     */
    private void validateFileUploadLimits() {
        if (!isFileUploadType()) return;
        int itemCount = answerItems.size();
        // 最小文件数量验证
        if (formParamLimit.getMinFileNum() != null && itemCount < formParamLimit.getMinFileNum()) {
            throw new ValidateException("上传的文件数量过少，字段：" + fieldName + "，最少需要：" + formParamLimit.getMinFileNum() + "个文件");
        }
        // 最大文件数量验证
        if (formParamLimit.getFileNum() != null && itemCount > formParamLimit.getFileNum()) {
            throw new ValidateException("上传的文件数量过多，字段：" + fieldName + "，最多允许：" + formParamLimit.getFileNum() + "个文件");
        }
        // 注意：文件大小验证应在文件上传时处理，FormAnswerItem不存储文件大小信息
    }

    /**
     * 验证每个答案项
     */
    private void validateIndividualAnswers() {
        for (FormAnswerItem item : answerItems) {
            String ans = item.getAnswer();
            if (ans == null) continue;
            // 文本长度验证
            validateTextLength(ans);
            // 数字格式验证
            validateNumberFormat(ans);
            // 日期格式验证
            validateDateFormat(ans);
            // 正则表达式验证
            validateRegexPattern(ans);
        }
    }

    /**
     * 验证文本长度
     */
    private void validateTextLength(String answer) {
        if (!isTextInputType()) return;
        double len = answer.length();
        // 最小长度验证
        if (formParamLimit.getMinLimitLength() != null && len < formParamLimit.getMinLimitLength()) {
            throw new ValidateException("输入内容过短，字段：" + fieldName + "，最少需要：" + formParamLimit.getMinLimitLength() + "个字符");
        }
        // 最大长度验证
        if (formParamLimit.getMaxLimitLength() != null && len > formParamLimit.getMaxLimitLength()) {
            throw new ValidateException("输入内容过长，字段：" + fieldName + "，最多允许：" + formParamLimit.getMaxLimitLength() + "个字符");
        }
    }

    /**
     * 验证数字格式
     */
    private void validateNumberFormat(String answer) {
        if (!paramType.equals(FormFieldTypeEnum.INPUT_NUM.getCode())) return;
        try {
            double num = Double.parseDouble(answer);
            // 最小值验证
            if (formParamLimit.getMinValue() != null && num < formParamLimit.getMinValue()) {
                throw new ValidateException("数字值过小，字段：" + fieldName + "，最小值：" + formParamLimit.getMinValue());
            }
            // 最大值验证
            if (formParamLimit.getMaxValue() != null && num > formParamLimit.getMaxValue()) {
                throw new ValidateException("数字值过大，字段：" + fieldName + "，最大值：" + formParamLimit.getMaxValue());
            }
            // 小数位数验证
            validateDecimalPlaces(answer);
        } catch (NumberFormatException e) {
            throw new ValidateException("数字格式无效，字段：" + fieldName);
        }
    }

    /**
     * 验证小数位数
     */
    private void validateDecimalPlaces(String answer) {
        if (formParamLimit.getDecimalLength() == null) return;
        String[] parts = answer.split("\\.");
        if (parts.length > 1 && parts[1].length() > formParamLimit.getDecimalLength()) {
            throw new ValidateException("小数位数过多，字段：" + fieldName + "，最多允许：" + formParamLimit.getDecimalLength() + "位小数");
        }
    }

    /**
     * 验证日期格式
     */
    private void validateDateFormat(String answer) {
        if (!paramType.equals(FormFieldTypeEnum.DATE.getCode())) return;
        try {
            DateUtil.parse(answer, getDateFormatter());
        } catch (Exception e) {
            throw new ValidateException("日期格式无效，字段：" + fieldName);
        }
    }

    /**
     * 验证正则表达式
     */
    private void validateRegexPattern(String answer) {
        if (StringUtils.isBlank(regEx)) return;
        if (!Pattern.matches(regEx, answer)) {
            throw new ValidateException("输入内容不符合格式要求，字段：" + fieldName);
        }
    }

    /**
     * 验证选项选择的有效性
     */
    private void validateOptionSelections() {
        if (!FormFieldTypeEnum.hasOption(paramType)) return;
        Set<String> validOptions = getOption().stream().map(FormOption::getT).collect(Collectors.toSet());
        for (FormAnswerItem item : answerItems) {
            if (!validOptions.contains(item.getAnswer()) && StringUtils.isNotBlank(item.getAnswer())) {
                throw new ValidateException("选择的选项无效，字段：" + fieldName + "，无效选项：" + item.getAnswer());
            }
        }
    }

    /**
     * 判断是否为文本输入类型
     */
    private boolean isTextInputType() {
        return paramType.equals(FormFieldTypeEnum.INPUT.getCode()) || paramType.equals(FormFieldTypeEnum.TEXT_AREA.getCode()) || paramType.equals(FormFieldTypeEnum.FULL_INPUT.getCode()) || paramType.equals(FormFieldTypeEnum.ADDRESS.getCode());
    }

    /**
     * 判断是否为文件上传类型
     */
    private boolean isFileUploadType() {
        return paramType.equals(FormFieldTypeEnum.IMG_UPLOAD.getCode()) || paramType.equals(FormFieldTypeEnum.FILE_UPLOAD.getCode()) || paramType.equals(FormFieldTypeEnum.MULTI_UPLOAD.getCode()) || paramType.equals(FormFieldTypeEnum.MULTI_FILE_UPLOAD.getCode()) || paramType.equals(FormFieldTypeEnum.VIDEO.getCode());
    }

    /**
     * 判断是否为多文件上传类型
     */
    private boolean isMultiFileUploadType() {
        return paramType.equals(FormFieldTypeEnum.MULTI_UPLOAD.getCode()) || paramType.equals(FormFieldTypeEnum.MULTI_FILE_UPLOAD.getCode());
    }

    /**
     * 虚拟字段名录模板浅拷贝，避免并发修改 Provider 内复用的模板实例。
     */
    public static FormFieldBo copyVirtualTemplate(FormFieldBo template) {
        if (template == null) {
            return null;
        }
        FormFieldBo bo = new FormFieldBo();
        bo.setId(template.getId());
        bo.setFieldProperty(template.getFieldProperty());
        bo.setFieldName(template.getFieldName());
        bo.setParamType(template.getParamType());
        bo.setEditable(template.getEditable());
        bo.setRequired(template.getRequired());
        bo.setFixed(template.getFixed());
        bo.setSortOrder(template.getSortOrder());
        return bo;
    }

    /**
     * 拷贝主要字段属性
     */
    public void copyMainProperties(FormFieldBo field) {
        field.setFieldName(this.getFieldName());
        field.setTipMsg(this.getTipMsg());
        field.setOnShow(this.getOnShow());
        field.setRequired(this.getRequired());
        field.setFormParamLimit(this.getFormParamLimit());
    }

    /**
     * 获取字段权重
     */
    public BigDecimal weightPercent() {
        if (getFormParamLimit() == null) {
            return new BigDecimal(1);
        }
        if (getFormParamLimit().getWeightPercent() == null) {
            return new BigDecimal(1);
        }
        return new BigDecimal(getFormParamLimit().getWeightPercent()).divide(new BigDecimal(100), 2, RoundingMode.UP);
    }

    /**
     * 多文件示例从 sampleFileUrl 拆成列表，并把 sampleFileUrl 收成第一个真实地址
     */
    public void fillSampleFileUrls() {
        if (!FormFieldTypeEnum.MULTI_FILE_UPLOAD.getCode().equals(this.paramType)) {
            return;
        }
        List<String> urls = parseSampleFileUrlList(this.sampleFileUrl);
        this.sampleFileUrls = urls;
        if (!urls.isEmpty()) {
            this.sampleFileUrl = urls.get(0);
        }
    }

    public static List<String> parseSampleFileUrlList(String raw) {
        if (StringUtils.isBlank(raw)) {
            return new ArrayList<>();
        }
        String text = raw.trim();
        if (text.startsWith("[")) {
            return parseJsonSampleFileUrls(text);
        }
        List<String> urls = new ArrayList<>();
        for (String part : text.split(",")) {
            if (StringUtils.isNotBlank(part)) {
                urls.add(part.trim());
            }
        }
        return urls;
    }

    /**
     * 已存过的 JSON 数组仍能拆开，新数据按逗号存
     */
    private static List<String> parseJsonSampleFileUrls(String text) {
        JSONArray array = JSON.parseArray(text);
        List<String> urls = new ArrayList<>();
        if (array == null) {
            return urls;
        }
        for (int i = 0; i < array.size(); i++) {
            String url = array.getString(i);
            if (StringUtils.isNotBlank(url)) {
                urls.add(url.trim());
            }
        }
        return urls;
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 配置关联主体的id，可能为活动、新闻、培训
     */
    public Long getFormId() {
        return this.formId;
    }

    /**
     * 子表单类型使用，引用的formId
     */
    public Long getRefForm() {
        return this.refForm;
    }

    /**
     * 引用的字段id，如果没有则是0
     */
    public Long getRefId() {
        return this.refId;
    }

    /**
     * 题目名
     */
    public String getFieldName() {
        return this.fieldName;
    }

    /**
     * 校验是否唯一
     */
    public Boolean getCheckUnique() {
        return this.checkUnique;
    }

    public Boolean getModifyAudit() {
        return this.modifyAudit;
    }

    public Boolean getNeedCover() {
        return this.needCover;
    }

    /**
     * 名录列表是否标识"已过期"（仅日期字段生效）
     */
    public Boolean getMarkExpired() {
        return this.markExpired;
    }

    /**
     * 名录列表列宽(px)，与表单布局 width（1标准/2双倍）无关
     */
    public String getColumnWidth() {
        return this.columnWidth;
    }

    public Boolean getExpertShow() {
        return this.expertShow;
    }

    /**
     * 是否导出
     */
    public Boolean getCanExport() {
        return this.canExport;
    }

    /**
     * 参数限制
     * 文件上传限制
     * {
     * fileSize:"", 文件大小 图片 10-50M 文件 50-200M 视频 200-1000M
     * fileNum:"", 文件数量 0-9
     * allowZip:"", 是否允许上传压缩
     * limitLength:"" 输入框限定长度 0 - 128 || 或数据库标准
     * }
     */
    public FormParamLimit getFormParamLimit() {
        return this.formParamLimit;
    }

    /**
     * 示例文件链接。多个示例时出参仍是第一个真实地址，完整列表见 sampleFileUrls。
     */
    public String getSampleFileUrl() {
        return this.sampleFileUrl;
    }

    /**
     * 示例文件列表，不入库。仅多文件上传字段使用。
     */
    public List<String> getSampleFileUrls() {
        return this.sampleFileUrls;
    }

    /**
     * 表单对应字段名
     */
    public String getFieldProperty() {
        return this.fieldProperty;
    }

    /**
     * 提示信息
     */
    public String getTipMsg() {
        return this.tipMsg;
    }

    /**
     * 详细说明
     */
    public String getFullTips() {
        return this.fullTips;
    }

    /**
     * 字段宽度 1标准宽度 2双倍宽度
     */
    public Integer getWidth() {
        return this.width;
    }

    /**
     * 字段得分上限
     */
    public Double getScoreLimit() {
        return this.scoreLimit;
    }

    /**
     * 计分方式：1加分 2减分
     */
    public Integer getScoreCalcType() {
        return this.scoreCalcType;
    }

    /**
     * 参数类型
     */
    public String getParamType() {
        return this.paramType;
    }

    public String getBzType() {
        return this.bzType;
    }

    /**
     * 原始字段名
     */
    public String getOriginFieldName() {
        return this.originFieldName;
    }

    /**
     * 字段输入正则表达式
     */
    public String getRegEx() {
        return this.regEx;
    }

    /**
     * 是否必填
     */
    public Boolean getRequired() {
        return this.required;
    }

    /**
     * 固定字段，无法修改
     */
    public Boolean getFixed() {
        return this.fixed;
    }

    /**
     * 默认值
     */
    public String getDefaultValue() {
        return this.defaultValue;
    }

    /**
     * 是否开启计数
     */
    public Boolean getCounterEnable() {
        return this.counterEnable;
    }

    /**
     * 是否可编辑
     */
    public Boolean getEditable() {
        return this.editable;
    }

    /**
     * 是否展示
     */
    public Integer getOnShow() {
        return this.onShow;
    }

    public Integer getFlag() {
        return this.flag;
    }

    public Long getRecordId() {
        return this.recordId;
    }

    public Long getAnswerId() {
        return this.answerId;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    /**
     * 复制来源字段 id。拷贝表单后 Word 模板占位符仍按源字段 id 替换，需要把这条血缘带到 BO。
     */
    public Long getOldId() {
        return this.oldId;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Integer getSubjectType() {
        return this.subjectType;
    }

    /**
     * 通行证字段特殊显示, 星星参数
     */
    public Boolean getStar() {
        return this.star;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setPageId(final Long pageId) {
        this.pageId = pageId;
    }

    /**
     * 配置关联主体的id，可能为活动、新闻、培训
     */
    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    /**
     * 子表单类型使用，引用的formId
     */
    public void setRefForm(final Long refForm) {
        this.refForm = refForm;
    }

    /**
     * 引用的字段id，如果没有则是0
     */
    public void setRefId(final Long refId) {
        this.refId = refId;
    }

    /**
     * 题目名
     */
    public void setFieldName(final String fieldName) {
        this.fieldName = fieldName;
    }

    /**
     * 校验是否唯一
     */
    public void setCheckUnique(final Boolean checkUnique) {
        this.checkUnique = checkUnique;
    }

    public void setModifyAudit(final Boolean modifyAudit) {
        this.modifyAudit = modifyAudit;
    }

    public void setNeedCover(final Boolean needCover) {
        this.needCover = needCover;
    }

    /**
     * 名录列表是否标识"已过期"（仅日期字段生效）
     */
    public void setMarkExpired(final Boolean markExpired) {
        this.markExpired = markExpired;
    }

    /**
     * 名录列表列宽(px)，与表单布局 width（1标准/2双倍）无关
     */
    public void setColumnWidth(final String columnWidth) {
        this.columnWidth = columnWidth;
    }

    public void setExpertShow(final Boolean expertShow) {
        this.expertShow = expertShow;
    }

    /**
     * 是否导出
     */
    public void setCanExport(final Boolean canExport) {
        this.canExport = canExport;
    }

    /**
     * 参数限制
     * 文件上传限制
     * {
     * fileSize:"", 文件大小 图片 10-50M 文件 50-200M 视频 200-1000M
     * fileNum:"", 文件数量 0-9
     * allowZip:"", 是否允许上传压缩
     * limitLength:"" 输入框限定长度 0 - 128 || 或数据库标准
     * }
     */
    public void setFormParamLimit(final FormParamLimit formParamLimit) {
        this.formParamLimit = formParamLimit;
    }

    /**
     * 示例文件链接。多个示例时出参仍是第一个真实地址，完整列表见 sampleFileUrls。
     */
    public void setSampleFileUrl(final String sampleFileUrl) {
        this.sampleFileUrl = sampleFileUrl;
    }

    /**
     * 示例文件列表，不入库。仅多文件上传字段使用。
     */
    public void setSampleFileUrls(final List<String> sampleFileUrls) {
        this.sampleFileUrls = sampleFileUrls;
    }

    /**
     * 表单对应字段名
     */
    public void setFieldProperty(final String fieldProperty) {
        this.fieldProperty = fieldProperty;
    }

    /**
     * 提示信息
     */
    public void setTipMsg(final String tipMsg) {
        this.tipMsg = tipMsg;
    }

    /**
     * 详细说明
     */
    public void setFullTips(final String fullTips) {
        this.fullTips = fullTips;
    }

    /**
     * 字段宽度 1标准宽度 2双倍宽度
     */
    public void setWidth(final Integer width) {
        this.width = width;
    }

    /**
     * 字段得分上限
     */
    public void setScoreLimit(final Double scoreLimit) {
        this.scoreLimit = scoreLimit;
    }

    /**
     * 计分方式：1加分 2减分
     */
    public void setScoreCalcType(final Integer scoreCalcType) {
        this.scoreCalcType = scoreCalcType;
    }

    /**
     * 题目选项  格式：[{"t":"你好"},{"t":"我好"},{"t":"大家好","i":1},{"t":"大家好","j":"123"}]
     * t表示text,i表示input用于判断是否带输入框,j表示跳转到指定题目
     */
    public void setOption(final List<FormOption> option) {
        this.option = option;
    }

    /**
     * 参数类型
     */
    public void setParamType(final String paramType) {
        this.paramType = paramType;
    }

    public void setBzType(final String bzType) {
        this.bzType = bzType;
    }

    /**
     * 原始字段名
     */
    public void setOriginFieldName(final String originFieldName) {
        this.originFieldName = originFieldName;
    }

    /**
     * 字段输入正则表达式
     */
    public void setRegEx(final String regEx) {
        this.regEx = regEx;
    }

    /**
     * 是否必填
     */
    public void setRequired(final Boolean required) {
        this.required = required;
    }

    /**
     * 固定字段，无法修改
     */
    public void setFixed(final Boolean fixed) {
        this.fixed = fixed;
    }

    /**
     * 默认值
     */
    public void setDefaultValue(final String defaultValue) {
        this.defaultValue = defaultValue;
    }

    /**
     * 是否开启计数
     */
    public void setCounterEnable(final Boolean counterEnable) {
        this.counterEnable = counterEnable;
    }

    /**
     * 是否可编辑
     */
    public void setEditable(final Boolean editable) {
        this.editable = editable;
    }

    /**
     * 是否展示
     */
    public void setOnShow(final Integer onShow) {
        this.onShow = onShow;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setFlag(final Integer flag) {
        this.flag = flag;
    }

    /**
     * 当页允许多次提交时，页内多个答案数组下标，从1开始
     */
    public void setIdx(final Integer idx) {
        this.idx = idx;
    }

    public void setRecordId(final Long recordId) {
        this.recordId = recordId;
    }

    public void setAnswerId(final Long answerId) {
        this.answerId = answerId;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    /**
     * 复制来源字段 id。拷贝表单后 Word 模板占位符仍按源字段 id 替换，需要把这条血缘带到 BO。
     */
    public void setOldId(final Long oldId) {
        this.oldId = oldId;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setSubjectType(final Integer subjectType) {
        this.subjectType = subjectType;
    }

    /**
     * 子表单答案 4.4
     */
    public void setSubFormAnswers(final List<FormFieldBo> subFormAnswers) {
        this.subFormAnswers = subFormAnswers;
    }

    /**
     * 子表单答案
     */
    public void setSubFieldAnswers(final List<PageFieldBo> subFieldAnswers) {
        this.subFieldAnswers = subFieldAnswers;
    }

    /**
     * 通行证字段特殊显示, 星星参数
     */
    public void setStar(final Boolean star) {
        this.star = star;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof FormFieldBo)) return false;
        final FormFieldBo other = (FormFieldBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$pageId = this.getPageId();
        final Object other$pageId = other.getPageId();
        if (this$pageId == null ? other$pageId != null : !this$pageId.equals(other$pageId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$refForm = this.getRefForm();
        final Object other$refForm = other.getRefForm();
        if (this$refForm == null ? other$refForm != null : !this$refForm.equals(other$refForm)) return false;
        final Object this$refId = this.getRefId();
        final Object other$refId = other.getRefId();
        if (this$refId == null ? other$refId != null : !this$refId.equals(other$refId)) return false;
        final Object this$checkUnique = this.getCheckUnique();
        final Object other$checkUnique = other.getCheckUnique();
        if (this$checkUnique == null ? other$checkUnique != null : !this$checkUnique.equals(other$checkUnique)) return false;
        final Object this$modifyAudit = this.getModifyAudit();
        final Object other$modifyAudit = other.getModifyAudit();
        if (this$modifyAudit == null ? other$modifyAudit != null : !this$modifyAudit.equals(other$modifyAudit)) return false;
        final Object this$needCover = this.getNeedCover();
        final Object other$needCover = other.getNeedCover();
        if (this$needCover == null ? other$needCover != null : !this$needCover.equals(other$needCover)) return false;
        final Object this$markExpired = this.getMarkExpired();
        final Object other$markExpired = other.getMarkExpired();
        if (this$markExpired == null ? other$markExpired != null : !this$markExpired.equals(other$markExpired)) return false;
        final Object this$expertShow = this.getExpertShow();
        final Object other$expertShow = other.getExpertShow();
        if (this$expertShow == null ? other$expertShow != null : !this$expertShow.equals(other$expertShow)) return false;
        final Object this$canExport = this.getCanExport();
        final Object other$canExport = other.getCanExport();
        if (this$canExport == null ? other$canExport != null : !this$canExport.equals(other$canExport)) return false;
        final Object this$width = this.getWidth();
        final Object other$width = other.getWidth();
        if (this$width == null ? other$width != null : !this$width.equals(other$width)) return false;
        final Object this$scoreLimit = this.getScoreLimit();
        final Object other$scoreLimit = other.getScoreLimit();
        if (this$scoreLimit == null ? other$scoreLimit != null : !this$scoreLimit.equals(other$scoreLimit)) return false;
        final Object this$scoreCalcType = this.getScoreCalcType();
        final Object other$scoreCalcType = other.getScoreCalcType();
        if (this$scoreCalcType == null ? other$scoreCalcType != null : !this$scoreCalcType.equals(other$scoreCalcType)) return false;
        final Object this$required = this.getRequired();
        final Object other$required = other.getRequired();
        if (this$required == null ? other$required != null : !this$required.equals(other$required)) return false;
        final Object this$fixed = this.getFixed();
        final Object other$fixed = other.getFixed();
        if (this$fixed == null ? other$fixed != null : !this$fixed.equals(other$fixed)) return false;
        final Object this$counterEnable = this.getCounterEnable();
        final Object other$counterEnable = other.getCounterEnable();
        if (this$counterEnable == null ? other$counterEnable != null : !this$counterEnable.equals(other$counterEnable)) return false;
        final Object this$editable = this.getEditable();
        final Object other$editable = other.getEditable();
        if (this$editable == null ? other$editable != null : !this$editable.equals(other$editable)) return false;
        final Object this$onShow = this.getOnShow();
        final Object other$onShow = other.getOnShow();
        if (this$onShow == null ? other$onShow != null : !this$onShow.equals(other$onShow)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$flag = this.getFlag();
        final Object other$flag = other.getFlag();
        if (this$flag == null ? other$flag != null : !this$flag.equals(other$flag)) return false;
        final Object this$idx = this.getIdx();
        final Object other$idx = other.getIdx();
        if (this$idx == null ? other$idx != null : !this$idx.equals(other$idx)) return false;
        final Object this$recordId = this.getRecordId();
        final Object other$recordId = other.getRecordId();
        if (this$recordId == null ? other$recordId != null : !this$recordId.equals(other$recordId)) return false;
        final Object this$answerId = this.getAnswerId();
        final Object other$answerId = other.getAnswerId();
        if (this$answerId == null ? other$answerId != null : !this$answerId.equals(other$answerId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$oldId = this.getOldId();
        final Object other$oldId = other.getOldId();
        if (this$oldId == null ? other$oldId != null : !this$oldId.equals(other$oldId)) return false;
        final Object this$subjectType = this.getSubjectType();
        final Object other$subjectType = other.getSubjectType();
        if (this$subjectType == null ? other$subjectType != null : !this$subjectType.equals(other$subjectType)) return false;
        final Object this$star = this.getStar();
        final Object other$star = other.getStar();
        if (this$star == null ? other$star != null : !this$star.equals(other$star)) return false;
        final Object this$fieldName = this.getFieldName();
        final Object other$fieldName = other.getFieldName();
        if (this$fieldName == null ? other$fieldName != null : !this$fieldName.equals(other$fieldName)) return false;
        final Object this$columnWidth = this.getColumnWidth();
        final Object other$columnWidth = other.getColumnWidth();
        if (this$columnWidth == null ? other$columnWidth != null : !this$columnWidth.equals(other$columnWidth)) return false;
        final Object this$formParamLimit = this.getFormParamLimit();
        final Object other$formParamLimit = other.getFormParamLimit();
        if (this$formParamLimit == null ? other$formParamLimit != null : !this$formParamLimit.equals(other$formParamLimit)) return false;
        final Object this$sampleFileUrl = this.getSampleFileUrl();
        final Object other$sampleFileUrl = other.getSampleFileUrl();
        if (this$sampleFileUrl == null ? other$sampleFileUrl != null : !this$sampleFileUrl.equals(other$sampleFileUrl)) return false;
        final Object this$sampleFileUrls = this.getSampleFileUrls();
        final Object other$sampleFileUrls = other.getSampleFileUrls();
        if (this$sampleFileUrls == null ? other$sampleFileUrls != null : !this$sampleFileUrls.equals(other$sampleFileUrls)) return false;
        final Object this$fieldProperty = this.getFieldProperty();
        final Object other$fieldProperty = other.getFieldProperty();
        if (this$fieldProperty == null ? other$fieldProperty != null : !this$fieldProperty.equals(other$fieldProperty)) return false;
        final Object this$tipMsg = this.getTipMsg();
        final Object other$tipMsg = other.getTipMsg();
        if (this$tipMsg == null ? other$tipMsg != null : !this$tipMsg.equals(other$tipMsg)) return false;
        final Object this$fullTips = this.getFullTips();
        final Object other$fullTips = other.getFullTips();
        if (this$fullTips == null ? other$fullTips != null : !this$fullTips.equals(other$fullTips)) return false;
        final Object this$option = this.getOption();
        final Object other$option = other.getOption();
        if (this$option == null ? other$option != null : !this$option.equals(other$option)) return false;
        final Object this$paramType = this.getParamType();
        final Object other$paramType = other.getParamType();
        if (this$paramType == null ? other$paramType != null : !this$paramType.equals(other$paramType)) return false;
        final Object this$bzType = this.getBzType();
        final Object other$bzType = other.getBzType();
        if (this$bzType == null ? other$bzType != null : !this$bzType.equals(other$bzType)) return false;
        final Object this$originFieldName = this.getOriginFieldName();
        final Object other$originFieldName = other.getOriginFieldName();
        if (this$originFieldName == null ? other$originFieldName != null : !this$originFieldName.equals(other$originFieldName)) return false;
        final Object this$regEx = this.getRegEx();
        final Object other$regEx = other.getRegEx();
        if (this$regEx == null ? other$regEx != null : !this$regEx.equals(other$regEx)) return false;
        final Object this$defaultValue = this.getDefaultValue();
        final Object other$defaultValue = other.getDefaultValue();
        if (this$defaultValue == null ? other$defaultValue != null : !this$defaultValue.equals(other$defaultValue)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$answerItems = this.getAnswerItems();
        final Object other$answerItems = other.getAnswerItems();
        if (this$answerItems == null ? other$answerItems != null : !this$answerItems.equals(other$answerItems)) return false;
        final Object this$subFormAnswers = this.getSubFormAnswers();
        final Object other$subFormAnswers = other.getSubFormAnswers();
        if (this$subFormAnswers == null ? other$subFormAnswers != null : !this$subFormAnswers.equals(other$subFormAnswers)) return false;
        final Object this$subFieldAnswers = this.getSubFieldAnswers();
        final Object other$subFieldAnswers = other.getSubFieldAnswers();
        if (this$subFieldAnswers == null ? other$subFieldAnswers != null : !this$subFieldAnswers.equals(other$subFieldAnswers)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof FormFieldBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $pageId = this.getPageId();
        result = result * PRIME + ($pageId == null ? 43 : $pageId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $refForm = this.getRefForm();
        result = result * PRIME + ($refForm == null ? 43 : $refForm.hashCode());
        final Object $refId = this.getRefId();
        result = result * PRIME + ($refId == null ? 43 : $refId.hashCode());
        final Object $checkUnique = this.getCheckUnique();
        result = result * PRIME + ($checkUnique == null ? 43 : $checkUnique.hashCode());
        final Object $modifyAudit = this.getModifyAudit();
        result = result * PRIME + ($modifyAudit == null ? 43 : $modifyAudit.hashCode());
        final Object $needCover = this.getNeedCover();
        result = result * PRIME + ($needCover == null ? 43 : $needCover.hashCode());
        final Object $markExpired = this.getMarkExpired();
        result = result * PRIME + ($markExpired == null ? 43 : $markExpired.hashCode());
        final Object $expertShow = this.getExpertShow();
        result = result * PRIME + ($expertShow == null ? 43 : $expertShow.hashCode());
        final Object $canExport = this.getCanExport();
        result = result * PRIME + ($canExport == null ? 43 : $canExport.hashCode());
        final Object $width = this.getWidth();
        result = result * PRIME + ($width == null ? 43 : $width.hashCode());
        final Object $scoreLimit = this.getScoreLimit();
        result = result * PRIME + ($scoreLimit == null ? 43 : $scoreLimit.hashCode());
        final Object $scoreCalcType = this.getScoreCalcType();
        result = result * PRIME + ($scoreCalcType == null ? 43 : $scoreCalcType.hashCode());
        final Object $required = this.getRequired();
        result = result * PRIME + ($required == null ? 43 : $required.hashCode());
        final Object $fixed = this.getFixed();
        result = result * PRIME + ($fixed == null ? 43 : $fixed.hashCode());
        final Object $counterEnable = this.getCounterEnable();
        result = result * PRIME + ($counterEnable == null ? 43 : $counterEnable.hashCode());
        final Object $editable = this.getEditable();
        result = result * PRIME + ($editable == null ? 43 : $editable.hashCode());
        final Object $onShow = this.getOnShow();
        result = result * PRIME + ($onShow == null ? 43 : $onShow.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $flag = this.getFlag();
        result = result * PRIME + ($flag == null ? 43 : $flag.hashCode());
        final Object $idx = this.getIdx();
        result = result * PRIME + ($idx == null ? 43 : $idx.hashCode());
        final Object $recordId = this.getRecordId();
        result = result * PRIME + ($recordId == null ? 43 : $recordId.hashCode());
        final Object $answerId = this.getAnswerId();
        result = result * PRIME + ($answerId == null ? 43 : $answerId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $oldId = this.getOldId();
        result = result * PRIME + ($oldId == null ? 43 : $oldId.hashCode());
        final Object $subjectType = this.getSubjectType();
        result = result * PRIME + ($subjectType == null ? 43 : $subjectType.hashCode());
        final Object $star = this.getStar();
        result = result * PRIME + ($star == null ? 43 : $star.hashCode());
        final Object $fieldName = this.getFieldName();
        result = result * PRIME + ($fieldName == null ? 43 : $fieldName.hashCode());
        final Object $columnWidth = this.getColumnWidth();
        result = result * PRIME + ($columnWidth == null ? 43 : $columnWidth.hashCode());
        final Object $formParamLimit = this.getFormParamLimit();
        result = result * PRIME + ($formParamLimit == null ? 43 : $formParamLimit.hashCode());
        final Object $sampleFileUrl = this.getSampleFileUrl();
        result = result * PRIME + ($sampleFileUrl == null ? 43 : $sampleFileUrl.hashCode());
        final Object $sampleFileUrls = this.getSampleFileUrls();
        result = result * PRIME + ($sampleFileUrls == null ? 43 : $sampleFileUrls.hashCode());
        final Object $fieldProperty = this.getFieldProperty();
        result = result * PRIME + ($fieldProperty == null ? 43 : $fieldProperty.hashCode());
        final Object $tipMsg = this.getTipMsg();
        result = result * PRIME + ($tipMsg == null ? 43 : $tipMsg.hashCode());
        final Object $fullTips = this.getFullTips();
        result = result * PRIME + ($fullTips == null ? 43 : $fullTips.hashCode());
        final Object $option = this.getOption();
        result = result * PRIME + ($option == null ? 43 : $option.hashCode());
        final Object $paramType = this.getParamType();
        result = result * PRIME + ($paramType == null ? 43 : $paramType.hashCode());
        final Object $bzType = this.getBzType();
        result = result * PRIME + ($bzType == null ? 43 : $bzType.hashCode());
        final Object $originFieldName = this.getOriginFieldName();
        result = result * PRIME + ($originFieldName == null ? 43 : $originFieldName.hashCode());
        final Object $regEx = this.getRegEx();
        result = result * PRIME + ($regEx == null ? 43 : $regEx.hashCode());
        final Object $defaultValue = this.getDefaultValue();
        result = result * PRIME + ($defaultValue == null ? 43 : $defaultValue.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $answerItems = this.getAnswerItems();
        result = result * PRIME + ($answerItems == null ? 43 : $answerItems.hashCode());
        final Object $subFormAnswers = this.getSubFormAnswers();
        result = result * PRIME + ($subFormAnswers == null ? 43 : $subFormAnswers.hashCode());
        final Object $subFieldAnswers = this.getSubFieldAnswers();
        result = result * PRIME + ($subFieldAnswers == null ? 43 : $subFieldAnswers.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "FormFieldBo(id=" + this.getId() + ", shId=" + this.getShId() + ", pageId=" + this.getPageId() + ", formId=" + this.getFormId() + ", refForm=" + this.getRefForm() + ", refId=" + this.getRefId() + ", fieldName=" + this.getFieldName() + ", checkUnique=" + this.getCheckUnique() + ", modifyAudit=" + this.getModifyAudit() + ", needCover=" + this.getNeedCover() + ", markExpired=" + this.getMarkExpired() + ", columnWidth=" + this.getColumnWidth() + ", expertShow=" + this.getExpertShow() + ", canExport=" + this.getCanExport() + ", formParamLimit=" + this.getFormParamLimit() + ", sampleFileUrl=" + this.getSampleFileUrl() + ", sampleFileUrls=" + this.getSampleFileUrls() + ", fieldProperty=" + this.getFieldProperty() + ", tipMsg=" + this.getTipMsg() + ", fullTips=" + this.getFullTips() + ", width=" + this.getWidth() + ", scoreLimit=" + this.getScoreLimit() + ", scoreCalcType=" + this.getScoreCalcType() + ", option=" + this.getOption() + ", paramType=" + this.getParamType() + ", bzType=" + this.getBzType() + ", originFieldName=" + this.getOriginFieldName() + ", regEx=" + this.getRegEx() + ", required=" + this.getRequired() + ", fixed=" + this.getFixed() + ", defaultValue=" + this.getDefaultValue() + ", counterEnable=" + this.getCounterEnable() + ", editable=" + this.getEditable() + ", onShow=" + this.getOnShow() + ", sortOrder=" + this.getSortOrder() + ", flag=" + this.getFlag() + ", idx=" + this.getIdx() + ", recordId=" + this.getRecordId() + ", answerId=" + this.getAnswerId() + ", deleted=" + this.getDeleted() + ", oldId=" + this.getOldId() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", answerItems=" + this.getAnswerItems() + ", subjectType=" + this.getSubjectType() + ", subFormAnswers=" + this.getSubFormAnswers() + ", subFieldAnswers=" + this.getSubFieldAnswers() + ", star=" + this.getStar() + ")";
    }

    public FormFieldBo() {
    }
}
