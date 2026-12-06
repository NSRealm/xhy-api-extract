package com.shy.db.constant;

import com.shy.common.entity.FormOption;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.db.entity.XhyStaticFormField;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 通用阶段任务-默认模板常量（设计说明书附录 A）。
 * <p>
 * 用途：阶段任务配置页空态时执行"初始化默认配置"，一次性生成默认阶段 + 任务 + 每个任务一张专属表单（含预置字段）。
 * 模板是"产品默认值"，只存在于代码常量里：不做可视化模板管理、不做"恢复默认/重置"，改模板需发版。
 * <p>
 * 结构：bizType → 阶段(sort) → 任务(taskName/required/multiAble/sort) → 字段清单。
 * 字段类型取 {@link FormFieldTypeEnum#getCode()}；带约定 fieldProperty（ca* 前缀）的字段是否 fixed 由业务决定 ——
 * fixed=true 用于"台账列表必需的业务列"（活动主题 / 开始时间 / 结束时间），字段配置页不显示删除按钮，
 * 防止误删导致发起不了活动；其余 ca* 字段（类型/地点/规模/负责人）允许客户删除，缺失时业务侧按空处理。
 */
public final class StageDefaultTemplate {

    /** 预置字段默认展示、可编辑（与设置页默认口径一致） */
    private static final int ON_SHOW = 1;
    private static final boolean EDITABLE = true;

    private StageDefaultTemplate() {
    }

    /**
     * 取某业务类型的默认模板；本期只有「1 专委会活动」一份，其他业务后续各自加一份。
     */
    public static List<StageTemplate> of(Integer bizType) {
        if (bizType == null) {
            return Collections.emptyList();
        }
        if (bizType == 1) {
            return committeeActivity();
        }
        return Collections.emptyList();
    }

    /**
     * 判断某条任务是否为该业务的「申请表单」= 第一个阶段（sort 最小）的第一张任务（sort 最小）。
     * 按"默认模板的 sort"判定，供业务侧（如发起活动前校验默认配置）与模板自检使用；
     * 配置页的「申请表单」标识不依赖本方法 —— 它直接取查出的第一个阶段的第一张任务（阶段/任务可被客户增删改）。
     */
    public static boolean isApplyTask(Integer bizType, Integer stageSort, Integer taskSort) {
        List<StageTemplate> stages = of(bizType);
        if (stages.isEmpty() || stageSort == null || taskSort == null) {
            return false;
        }
        StageTemplate firstStage = stages.get(0);
        if (firstStage.getTasks().isEmpty()) {
            return false;
        }
        return stageSort.equals(firstStage.getSort()) && taskSort.equals(firstStage.getTasks().get(0).getSort());
    }

    /**
     * 专委会活动默认模板：5 阶段 16 任务（申请中/筹备中/进行中/待汇报/已归档），逐条对照设计说明书附录 A。
     */
    private static List<StageTemplate> committeeActivity() {
        return Arrays.asList(applyStage(), prepareStage(), runningStage(), reportStage(), archiveStage());
    }

    /**
     * S1 申请中：活动申请表为「申请表单」（发起活动填的就是它），三个任务都必填单份。
     */
    private static StageTemplate applyStage() {
        return new StageTemplate(1, "申请中", Arrays.asList(
                new StageTaskTemplate(1, "活动申请表", true, false, Arrays.asList(
                        // 三个台账必需列：不可删（删了台账列表/活动创建取不到主题与起止时间）
                        field("活动主题", FormFieldTypeEnum.INPUT, true, null, 1, "caTitle", true),
                        field("开始时间", FormFieldTypeEnum.DATE, true, null, 3, "caStartTime", true),
                        field("结束时间", FormFieldTypeEnum.DATE, true, null, 4, "caEndTime", true),
                        // 以下字段虽带约定 property（存在即回填业务列），但允许客户删除：缺失按空处理
                        field("活动类型", FormFieldTypeEnum.SELECT, true, options("学术会议", "培训", "科普", "年会", "其他"), 2, "caActivityType", false),
                        field("活动地点", FormFieldTypeEnum.INPUT, false, null, 5, "caAddress", false),
                        field("预计规模（人）", FormFieldTypeEnum.INPUT_NUM, false, null, 6, "caPlannedScale", false),
                        field("负责人", FormFieldTypeEnum.INPUT, false, null, 7, "caLeaderName", false),
                        field("活动方案说明", FormFieldTypeEnum.TEXT_AREA, true, null, 8, null, false),
                        field("议程安排", FormFieldTypeEnum.TEXT_AREA, false, null, 9, null, false),
                        field("拟邀专家", FormFieldTypeEnum.TEXT_AREA, false, null, 10, null, false),
                        field("预期成果", FormFieldTypeEnum.TEXT_AREA, false, null, 11, null, false),
                        field("附件", FormFieldTypeEnum.MULTI_FILE_UPLOAD, false, null, 12, null, false))),
                new StageTaskTemplate(2, "活动预算表", true, false, Arrays.asList(
                        field("预算明细说明", FormFieldTypeEnum.TEXT_AREA, true, null, 1, null, false),
                        field("预算总额（元）", FormFieldTypeEnum.INPUT_NUM, true, null, 2, null, false),
                        field("经费来源", FormFieldTypeEnum.SELECT, true, options("总会拨款", "报名费", "赞助", "自筹", "其他"), 3, null, false),
                        field("预算说明", FormFieldTypeEnum.TEXT_AREA, false, null, 4, null, false))),
                new StageTaskTemplate(3, "举办承诺书", true, false, Arrays.asList(
                        field("承诺内容", FormFieldTypeEnum.TEXT_AREA, true, null, 1, null, false),
                        field("盖章文件", FormFieldTypeEnum.FILE_UPLOAD, true, null, 2, null, false),
                        field("承诺人", FormFieldTypeEnum.INPUT, false, null, 3, null, false),
                        field("承诺日期", FormFieldTypeEnum.DATE, false, null, 4, null, false)))));
    }

    /**
     * S2 筹备中：6 个任务，其中物料采购 / 供应商资质可多份。
     */
    private static StageTemplate prepareStage() {
        return new StageTemplate(2, "筹备中", Arrays.asList(
                new StageTaskTemplate(1, "场地合同申请表", true, false, Arrays.asList(
                        field("场地方/供应商名称", FormFieldTypeEnum.INPUT, true, null, 1, null, false),
                        field("合同金额（元）", FormFieldTypeEnum.INPUT_NUM, true, null, 2, null, false),
                        field("合同开始日期", FormFieldTypeEnum.DATE, false, null, 3, null, false),
                        field("合同结束日期", FormFieldTypeEnum.DATE, false, null, 4, null, false),
                        field("合同扫描件", FormFieldTypeEnum.FILE_UPLOAD, true, null, 5, null, false),
                        field("情况说明", FormFieldTypeEnum.TEXT_AREA, false, null, 6, null, false))),
                new StageTaskTemplate(2, "活动预算表（细化）", true, false, Arrays.asList(
                        field("细化预算明细", FormFieldTypeEnum.TEXT_AREA, true, null, 1, null, false),
                        field("细化后总额（元）", FormFieldTypeEnum.INPUT_NUM, true, null, 2, null, false),
                        field("与概算差异说明", FormFieldTypeEnum.TEXT_AREA, false, null, 3, null, false))),
                new StageTaskTemplate(3, "物料采购申请表", true, true, Arrays.asList(
                        field("物料名称", FormFieldTypeEnum.INPUT, true, null, 1, null, false),
                        field("数量", FormFieldTypeEnum.INPUT_NUM, true, null, 2, null, false),
                        field("供应商", FormFieldTypeEnum.INPUT, false, null, 3, null, false),
                        field("单价（元）", FormFieldTypeEnum.INPUT_NUM, false, null, 4, null, false),
                        field("金额合计（元）", FormFieldTypeEnum.INPUT_NUM, true, null, 5, null, false),
                        field("采购说明", FormFieldTypeEnum.TEXT_AREA, false, null, 6, null, false),
                        field("合同/报价单", FormFieldTypeEnum.FILE_UPLOAD, false, null, 7, null, false))),
                new StageTaskTemplate(4, "供应商资质材料", true, true, Arrays.asList(
                        field("供应商名称", FormFieldTypeEnum.INPUT, true, null, 1, null, false),
                        field("营业执照", FormFieldTypeEnum.FILE_UPLOAD, true, null, 2, null, false),
                        field("资质证明", FormFieldTypeEnum.MULTI_FILE_UPLOAD, false, null, 3, null, false),
                        field("联系人及电话", FormFieldTypeEnum.INPUT, false, null, 4, null, false))),
                new StageTaskTemplate(5, "报名方案设置表", false, false, Arrays.asList(
                        field("报名开始时间", FormFieldTypeEnum.DATE, false, null, 1, null, false),
                        field("报名截止时间", FormFieldTypeEnum.DATE, false, null, 2, null, false),
                        field("报名人数上限", FormFieldTypeEnum.INPUT_NUM, false, null, 3, null, false),
                        field("报名费（元）", FormFieldTypeEnum.INPUT_NUM, false, null, 4, null, false),
                        field("报名说明", FormFieldTypeEnum.TEXT_AREA, false, null, 5, null, false))),
                new StageTaskTemplate(6, "嘉宾邀请回执汇总", false, true, Arrays.asList(
                        field("嘉宾姓名", FormFieldTypeEnum.INPUT, true, null, 1, null, false),
                        field("单位及职务", FormFieldTypeEnum.INPUT, false, null, 2, null, false),
                        field("是否确认出席", FormFieldTypeEnum.SELECT, false, options("已确认", "待确认", "不参加"), 3, null, false),
                        field("回执附件", FormFieldTypeEnum.FILE_UPLOAD, false, null, 4, null, false),
                        field("备注", FormFieldTypeEnum.INPUT, false, null, 5, null, false)))));
    }

    /**
     * S3 进行中：两个选填多份任务（不阻断推进）。
     */
    private static StageTemplate runningStage() {
        return new StageTemplate(3, "进行中", Arrays.asList(
                new StageTaskTemplate(1, "现场签到记录表", false, true, Arrays.asList(
                        field("签到日期", FormFieldTypeEnum.DATE, true, null, 1, null, false),
                        field("实到人数", FormFieldTypeEnum.INPUT_NUM, true, null, 2, null, false),
                        field("签到表扫描件", FormFieldTypeEnum.FILE_UPLOAD, false, null, 3, null, false),
                        field("现场照片", FormFieldTypeEnum.MULTI_UPLOAD, false, null, 4, null, false),
                        field("异常说明", FormFieldTypeEnum.TEXT_AREA, false, null, 5, null, false))),
                new StageTaskTemplate(2, "突发事件记录表", false, true, Arrays.asList(
                        field("发生时间", FormFieldTypeEnum.DATE, true, null, 1, null, false),
                        field("事件描述", FormFieldTypeEnum.TEXT_AREA, true, null, 2, null, false),
                        field("处理措施", FormFieldTypeEnum.TEXT_AREA, false, null, 3, null, false),
                        field("处理结果", FormFieldTypeEnum.SELECT, false, options("已解决", "处理中", "需上报"), 4, null, false)))));
    }

    /**
     * S4 待汇报：4 个任务，发票凭证 / 活动照片课件可多份。
     */
    private static StageTemplate reportStage() {
        return new StageTemplate(4, "待汇报", Arrays.asList(
                new StageTaskTemplate(1, "活动汇报表", true, false, Arrays.asList(
                        field("活动概况", FormFieldTypeEnum.TEXT_AREA, true, null, 1, null, false),
                        field("达成成果", FormFieldTypeEnum.TEXT_AREA, true, null, 2, null, false),
                        field("专家观点摘要", FormFieldTypeEnum.TEXT_AREA, false, null, 3, null, false),
                        field("下一步计划", FormFieldTypeEnum.TEXT_AREA, false, null, 4, null, false),
                        field("现场照片", FormFieldTypeEnum.MULTI_UPLOAD, false, null, 5, null, false),
                        field("课件资料", FormFieldTypeEnum.MULTI_FILE_UPLOAD, false, null, 6, null, false))),
                new StageTaskTemplate(2, "费用结算单", true, false, Arrays.asList(
                        field("结算总额（元）", FormFieldTypeEnum.INPUT_NUM, true, null, 1, null, false),
                        field("收支明细说明", FormFieldTypeEnum.TEXT_AREA, true, null, 2, null, false),
                        field("结算单扫描件", FormFieldTypeEnum.FILE_UPLOAD, true, null, 3, null, false),
                        field("备注", FormFieldTypeEnum.TEXT_AREA, false, null, 4, null, false))),
                new StageTaskTemplate(3, "发票凭证", true, true, Arrays.asList(
                        field("发票类型", FormFieldTypeEnum.SELECT, true, options("增值税普通发票", "增值税专用发票", "收据"), 1, null, false),
                        field("发票号码", FormFieldTypeEnum.INPUT, true, null, 2, null, false),
                        field("开票金额（元）", FormFieldTypeEnum.INPUT_NUM, true, null, 3, null, false),
                        field("开票日期", FormFieldTypeEnum.DATE, false, null, 4, null, false),
                        field("发票影像", FormFieldTypeEnum.MULTI_UPLOAD, true, null, 5, null, false))),
                new StageTaskTemplate(4, "活动照片 / 课件", false, true, Arrays.asList(
                        field("资料类型", FormFieldTypeEnum.SELECT, true, options("照片", "课件", "新闻稿", "其他"), 1, null, false),
                        field("资料说明", FormFieldTypeEnum.INPUT, false, null, 2, null, false),
                        field("文件", FormFieldTypeEnum.MULTI_FILE_UPLOAD, true, null, 3, null, false)))));
    }

    /**
     * S5 已归档：归档资料清单（必填可多份）。
     */
    private static StageTemplate archiveStage() {
        return new StageTemplate(5, "已归档", Collections.singletonList(
                new StageTaskTemplate(1, "归档资料清单", true, true, Arrays.asList(
                        field("资料名称", FormFieldTypeEnum.INPUT, true, null, 1, null, false),
                        field("资料类型", FormFieldTypeEnum.SELECT, true, options("方案", "合同", "发票", "照片", "课件", "其他"), 2, null, false),
                        field("文件", FormFieldTypeEnum.MULTI_FILE_UPLOAD, true, null, 3, null, false),
                        field("归档说明", FormFieldTypeEnum.INPUT, false, null, 4, null, false)))));
    }

    /**
     * 组装一个模板字段：统一 onShow=1、editable=true，sortOrder 按表格顺序递增；
     * 带约定 property 的字段 fixed=1（字段配置页不显示删除按钮，防止误删导致发起活动取不到业务列）。
     */
    private static XhyStaticFormField field(String fieldName, FormFieldTypeEnum fieldType, boolean required,
                                            List<FormOption> option, int sortOrder, String fieldProperty, boolean fixed) {
        XhyStaticFormField field = new XhyStaticFormField();
        field.setFieldName(fieldName);
        field.setParamType(fieldType.getCode());
        field.setRequired(required);
        field.setOption(option);
        field.setSortOrder(sortOrder);
        field.setFieldProperty(fieldProperty);
        field.setFixed(fixed);
        field.setOnShow(ON_SHOW);
        field.setEditable(EDITABLE);
        return field;
    }

    /**
     * select 类型选项：前端下拉按 t 展示，选项 id 按顺序生成（不入库字典，仅本表单内有效）。
     */
    private static List<FormOption> options(String... labels) {
        List<FormOption> options = new ArrayList<>(labels.length);
        for (int i = 0; i < labels.length; i++) {
            FormOption option = new FormOption();
            option.setId(i + 1);
            option.setT(labels[i]);
            options.add(option);
        }
        return options;
    }

    /**
     * 默认阶段：sort 决定推进顺序。
     */
    public static class StageTemplate {
        private final Integer sort;
        private final String stageName;
        private final List<StageTaskTemplate> tasks;

        public StageTemplate(Integer sort, String stageName, List<StageTaskTemplate> tasks) {
            this.sort = sort;
            this.stageName = stageName;
            this.tasks = tasks;
        }

        public Integer getSort() {
            return sort;
        }

        public String getStageName() {
            return stageName;
        }

        public List<StageTaskTemplate> getTasks() {
            return tasks;
        }
    }

    /**
     * 默认任务：required=是否必填（未确认会阻断正常推进）；multiAble=是否可多份（份数上限能力已下线）。
     */
    public static class StageTaskTemplate {
        private final Integer sort;
        private final String taskName;
        private final boolean required;
        private final boolean multiAble;
        private final List<XhyStaticFormField> fields;

        public StageTaskTemplate(Integer sort, String taskName, boolean required, boolean multiAble,
                                 List<XhyStaticFormField> fields) {
            this.sort = sort;
            this.taskName = taskName;
            this.required = required;
            this.multiAble = multiAble;
            this.fields = fields;
        }

        public Integer getSort() {
            return sort;
        }

        public String getTaskName() {
            return taskName;
        }

        public boolean isRequired() {
            return required;
        }

        public boolean isMultiAble() {
            return multiAble;
        }

        public List<XhyStaticFormField> getFields() {
            return fields;
        }
    }
}
