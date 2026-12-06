package com.shy.db.constant;

import cn.hutool.core.util.ReflectUtil;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.bo.PageFieldBo;
import com.shy.db.entity.XhyCommitteeActivity;
import org.apache.commons.lang3.StringUtils;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 专委会活动约定字段映射（设计说明书**附录 B**）：申请表单里的固定 fieldProperty → 活动业务列。
 * <p>
 * <b>通用引擎不感知任何业务列</b>：xhy-biz-stage 只负责"任务 + 表单 + 提交记录"，字段与业务列的对应关系
 * 全部落在业务侧本常量类里，通用模块的代码与表结构中不出现任何活动字段。
 * <p>
 * <b>回填方式（本轮改造）</b>：**复用仓库既有做法** —— 先由 {@link #toFormAnswers(List)} 把答案里的
 * {@code caXxx} 翻译成 {@link com.shy.db.dto.CommitteeActivityApplyFormDto} 的字段名，再交给
 * {@code BizFormDtoToFieldAnswer#fillPropertyValues()} 做"一次索引 + 类型驱动赋值"，业务侧只保留
 * 翻译、必填校验与数值/时间转换。改造前是"每个业务列各写一个 Setter + 取值函数"，属重复实现。
 * <p>
 * 校验口径：{@link #findMissingLabels(XhyCommitteeActivity)} 按映射原顺序判必填列（以业务列**最终取值**为准，
 * 日期答案格式非法 → 解析后仍为 null → 同样算缺失），缺哪个报哪个；再由业务层校验开始时间 ≤ 结束时间。
 * <p>
 * <b>与改造前的取值口径差异（已核对：当前 7 个字段无差异，将来要注意）</b>：
 * {@code fillPropertyValues()} 对普通字段只取<**第一个 AnswerItem** 的 {@code answer}；
 * 而改造前用的 {@code FormFieldBo#getAnswer()} 是**整组拼接**（多个答案项用逗号连接、且带 {@code otherOption} 后缀）。
 * 目前附录 B 的 7 个约定字段全是单值（input/select/date/inputNum，没有 multiUpload / checkbox / 多选），
 * 两条路径取到的是同一个字符串，故**当前无差异**；将来若增加"多值约定字段"，两种口径会不一致
 * （新口径只拿第一项），届时要单独处理：给 DTO 字段加 {@code @BizField} 走 bizValue 数字解析，
 * 或在本类里为该字段自定义转换（不要指望 fillPropertyValues 帮你拼多值）。
 * <p>
 * ⚠️ <b>护栏（写给后来人）</b>：约定字段的 {@code fieldProperty} **必须带 {@code ca} 前缀，不要改成与实体字段同名**
 * （如 {@code address}）。因为 {@code StaticFieldPool.PROPERTY_ID_MAP} 里存在 {@code address}(201909180017)、
 * {@code note} 这类通用字段名，而 {@code XhyFormField#getAnswerMapKey()}（全仓多处使用）**会优先返回池里的常量 id
 * 当答案 key** → 一旦同名，约定字段的答案就会与"个人字段 / 单位字段"的答案串在一起。
 */
public final class CommitteeActivityFieldMapping {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(CommitteeActivityFieldMapping.class);
    /**
     * 活动主题 → title（必填，台账列表必需列，表单里 fixed 不可删）
     */
    public static final String CA_TITLE = "caTitle";
    /**
     * 活动类型 → activity_type_name（选填：字段允许客户删除，缺失按空处理）
     */
    public static final String CA_ACTIVITY_TYPE = "caActivityType";
    /**
     * 开始时间 → start_time（必填，台账列表必需列，表单里 fixed 不可删）
     */
    public static final String CA_START_TIME = "caStartTime";
    /**
     * 结束时间 → end_time（必填，台账列表必需列，表单里 fixed 不可删）
     */
    public static final String CA_END_TIME = "caEndTime";
    /**
     * 活动地点 → address（选填）
     */
    public static final String CA_ADDRESS = "caAddress";
    /**
     * 预计规模（人） → planned_scale（选填）
     */
    public static final String CA_PLANNED_SCALE = "caPlannedScale";
    /**
     * 负责人 → leader_name（选填，为空取发起人姓名）
     */
    public static final String CA_LEADER_NAME = "caLeaderName";
    /**
     * 附录 B 全部映射（顺序即提示语里"缺少必要字段"的展示顺序）
     */
    private static final List<FieldMapping> MAPPINGS;
    /**
     * property → DTO 字段名（翻译层用；LinkedHashMap 保持声明顺序）
     */
    private static final Map<String, String> PROPERTY_TO_FIELD_NAME;

    static {
        List<FieldMapping> mappings = new ArrayList<>(7);
        // property / DTO 字段名 / 中文标签（缺字段提示用）/ 是否必填
        // 必填只有 3 个：它们回填台账列表必需列；其余字段允许客户在表单配置里删除，缺失一律按空处理
        mappings.add(new FieldMapping(CA_TITLE, "title", "活动主题", true));
        mappings.add(new FieldMapping(CA_ACTIVITY_TYPE, "activityTypeName", "活动类型", false));
        // 时间列是 datetime，答案来自 date 类型字段；解析失败（非法日期）由 parseDate 返回 null，按"未取到值"处理
        mappings.add(new FieldMapping(CA_START_TIME, "startTime", "开始时间", true));
        mappings.add(new FieldMapping(CA_END_TIME, "endTime", "结束时间", true));
        mappings.add(new FieldMapping(CA_ADDRESS, "address", "活动地点", false));
        mappings.add(new FieldMapping(CA_PLANNED_SCALE, "plannedScale", "预计规模（人）", false));
        mappings.add(new FieldMapping(CA_LEADER_NAME, "leaderName", "负责人", false));
        MAPPINGS = Collections.unmodifiableList(mappings);
        Map<String, String> propertyToField = new LinkedHashMap<>(mappings.size());
        for (FieldMapping mapping : mappings) {
            propertyToField.put(mapping.getProperty(), mapping.getFieldName());
        }
        PROPERTY_TO_FIELD_NAME = Collections.unmodifiableMap(propertyToField);
    }

    private CommitteeActivityFieldMapping() {
    }

    /**
     * 附录 B 全部映射（只读，顺序稳定）。
     */
    public static List<FieldMapping> mappings() {
        return MAPPINGS;
    }

    /**
     * 把申请表单答案翻译成"DTO 字段名"的答案列表，供
     * {@code BizFormDtoToFieldAnswer#fillPropertyValues()} 回填（一次遍历 pages → pageFieldAnswers → fields）。
     * <p>
     * 三个口径：
     * ① {@code fieldProperty} 不在映射表里的字段**跳过**（不是我们的约定字段，可能存在别的用途）；
     * ② 同一 DTO 字段名重复出现时**只保留第一条并记 warn**（与原实现"取第一个"一致）—— 这一步同时把"重复 property"
     *    挡在前面，因此不会触发 {@code fillPropertyValues} 内部 {@code FunctionUtils.mapMergeThrow("字段重复")}
     *    抛出的 {@code ValidateException}；
     * ③ 答案为空白（或没有答案项）时**不放进结果**，让 DTO 字段保持 null —— 与原实现"空白即未取到值"一致
     *    （否则空串会占位，必填校验判 null 就漏了）。
     * <p>
     * 取值口径与原实现对齐：取第一个答案项的 answer 并 **trim**（原实现 findAnswer 末尾也 trim）；
     * 这里克隆一份答案项再写 trim 后的值，**不改动原始答案对象**（原答案仍按原样落 xhy_form_answer）。
     *
     * @param pages 提交的表单页答案
     * @return 已翻译的答案列表（可能为空列表，调用方据此走"全部缺失"分支）
     */
    public static List<FormFieldBo> toFormAnswers(List<FormPageBo> pages) {
        List<FormFieldBo> answers = new ArrayList<>(MAPPINGS.size());
        if (pages == null || pages.isEmpty()) {
            return answers;
        }
        for (FormPageBo page : pages) {
            if (page == null || page.getPageFieldAnswers() == null) {
                continue;
            }
            for (PageFieldBo pageField : page.getPageFieldAnswers()) {
                if (pageField == null || pageField.getFields() == null) {
                    continue;
                }
                for (FormFieldBo field : pageField.getFields()) {
                    collectMappedAnswer(field, answers);
                }
            }
        }
        return answers;
    }

    /**
     * 单个字段的翻译：命中映射 → 翻译成 DTO 字段名并收集；重复则保留第一条 + warn；空白/无答案项则跳过。
     */
    private static void collectMappedAnswer(FormFieldBo field, List<FormFieldBo> answers) {
        if (field == null) {
            return;
        }
        String dtoFieldName = PROPERTY_TO_FIELD_NAME.get(field.getFieldProperty());
        if (dtoFieldName == null) {
            // 非约定字段（没有 ca 前缀或不在附录 B 里）：不参与回填
            return;
        }
        List<FormAnswerItem> items = field.getAnswerItems();
        if (items.isEmpty()) {
            return;
        }
        String answer = StringUtils.trimToNull(items.get(0).getAnswer());
        if (answer == null) {
            return;
        }
        for (FormFieldBo exist : answers) {
            if (dtoFieldName.equals(exist.getFieldProperty())) {
                log.warn("申请表单约定字段重复，取第一个字段的答案：fieldProperty={}, dtoField={}", field.getFieldProperty(), dtoFieldName);
                return;
            }
        }
        // 克隆答案项（保留 bizValue / otherOption）后写 trim 结果，避免改动原始答案对象
        FormAnswerItem item = items.get(0).clone();
        item.setAnswer(answer);
        FormFieldBo translated = new FormFieldBo();
        translated.setFieldProperty(dtoFieldName);
        translated.setAnswerItems(Collections.singletonList(item));
        answers.add(translated);
    }

    /**
     * 按映射顺序做"必填列是否取到值"的校验，返回缺失字段的中文标签（顺序即提示语顺序）。
     * <p>
     * 用反射读**实体**上的同名字段：以业务列最终取值为准（例如开始时间答案格式非法 → {@code parseDate} 返回 null，
     * 同样算缺失；活动类型为空串也会因"空白不放进答案"而保持 null），与原实现逐条等价。
     *
     * @param activity 回填后的活动实体
     * @return 缺失的标签列表（空列表 = 必填齐备）
     */
    public static List<String> findMissingLabels(XhyCommitteeActivity activity) {
        List<String> missing = new ArrayList<>(4);
        for (FieldMapping mapping : MAPPINGS) {
            if (!mapping.isRequired()) {
                continue;
            }
            Object value = ReflectUtil.getFieldValue(activity, mapping.getFieldName());
            if (value == null) {
                missing.add(mapping.getLabel());
            }
        }
        return missing;
    }

    /**
     * 预计规模解析（业务侧显式转）：表单是 inputNum 字段，答案应为数字；
     * 非法值记 warn 并按未填处理（列本身是可空选填）—— 与改造前口径一致。
     * <p>
     * 为什么要业务侧转：DTO 故意用 String 收该字段，见 {@code CommitteeActivityApplyFormDto} 类注释。
     */
    public static Integer parseScale(String value) {
        if (StringUtils.isBlank(value)) {
            return null;
        }
        try {
            return Integer.valueOf(value.trim());
        } catch (NumberFormatException e) {
            log.warn("申请表单预计规模取值非法，按未填处理：answer={}", value);
            return null;
        }
    }


    /**
     * 一条约定字段映射：property（表单字段上的固定标识）+ fieldName（DTO 字段名）+ label（缺字段提示文案）+ 是否必填。
     * <p>
     * 改造后这里**不再持有 Setter / 取值函数**：回填交给通用 {@code fillPropertyValues}，校验交给
     * {@link #findMissingLabels(XhyCommitteeActivity)}（反射读同名字段），本类只负责"翻译 + 业务转换"。
     */
    public static class FieldMapping {
        /** 约定 fieldProperty（表单字段上的固定标识，必须带 ca 前缀，见类注释护栏） */
        private final String property;
        /** DTO 字段名（与 XhyCommitteeActivity 的业务列同名） */
        private final String fieldName;
        /** 字段默认标签（仅用于"缺少必要字段"的提示文案） */
        private final String label;
        /** 业务必填列（取不到值则拒绝发起活动） */
        private final boolean required;

        FieldMapping(String property, String fieldName, String label, boolean required) {
            this.property = property;
            this.fieldName = fieldName;
            this.label = label;
            this.required = required;
        }

        public String getProperty() {
            return this.property;
        }

        public String getFieldName() {
            return this.fieldName;
        }

        public String getLabel() {
            return this.label;
        }

        public boolean isRequired() {
            return this.required;
        }
    }
}
