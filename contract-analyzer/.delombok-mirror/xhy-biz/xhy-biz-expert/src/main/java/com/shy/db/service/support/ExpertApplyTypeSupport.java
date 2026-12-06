package com.shy.db.service.support;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.bo.PageFieldBo;
import com.shy.common.enums.SubjectEnum;
import com.shy.db.entity.XhyFormAnswer;
import com.shy.db.entity.XhyFormField;
import com.shy.db.entity.XhyGlobalFormConfig;
import com.shy.db.service.FormService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 专家申请「个人信息」页的类型化替换。
 * <p>
 * 专家属性字段只有一份通用配置（挂在全局专家表单上，所有专家类型共用、改一次全类型生效）；
 * 按专家类型变的只是"这个人是什么类型"那部分资料——所以取字段时把「个人信息」页的字段整页换成
 * 该人员类型表单（{@code xhy_actor_type.form_id}）里的字段，其余页（专家属性页）原样保留。
 * <p>
 * <b>替换时为什么要把字段的 formId / pageId 改写成专家表单那一页</b>：表单答案是按
 * 「form_id + page_id + record_id」存行的，字段归属与实际落库位置一致时，写入（{@code saveAnswer}）、
 * 读取（{@code trans2Answers} 按 pageId 过滤字段、再按 常量池id / refId / 自身id 取答案）、
 * 改单个字段（{@code upsertSingleFieldAnswer} 按字段的 formId/pageId 定位答案行）都不需要任何特判。
 * <p>
 * <b>字段的 id 与 ref_id 一律不动</b>：答案在行内的存储 key 由 {@code FormFieldBo.getAnswerMapKey()} 决定
 * （常量池字段取常量池 id，否则取 refId，再否则取自身 id）。属人字段的 key 是 refId（属人池字段 id），
 * 与全局属人池共用同一份答案，所以属人字段不会出现两个版本。
 */
@Component
public class ExpertApplyTypeSupport {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ExpertApplyTypeSupport.class);
    @Resource
    private FormService formService;

    /**
     * 按专家类型替换「个人信息」页的字段。
     * <p>
     * 只换字段：页名、页 id、flag、排序都沿用专家表单那一页（内容换、壳不换），
     * 每份答案行的 {@link PageFieldBo} 本身保留——它承载答案行 id / idx / recordId，
     * 换掉它会让 {@code saveAnswer} 认不出已有答案行、多插一行；也会让"改单个字段"按错的记录 id
     * 去更新实体表（属人字段那一行的 record_id 是用户 id）。
     *
     * @param shId         协会id
     * @param expertFormId 全局专家表单 id（页签与答案的归属表单）
     * @param recordId     答案归属的记录 id（申请 id / 专家 id）；没有答案的场景传 null
     * @param userId       申请人 / 专家的用户 id（属人池答案挂在它名下）；没有答案的场景传 null
     * @param typeFormId   该专家类型对应的人员类型表单 id；为空表示默认专家类型，原样返回
     * @param pages        已取好的专家表单页签（含答案）
     * @return 替换后的页签；不需要替换时返回入参本身
     */
    public List<FormPageBo> replacePersonPage(Integer shId, Long expertFormId, Long recordId, Long userId, Long typeFormId, List<FormPageBo> pages) {
        if (typeFormId == null || typeFormId <= 0 || pages == null || pages.isEmpty()) {
            return pages;
        }
        FormPageBo personPage = pages.stream().filter(e -> Objects.equals(SubjectEnum.PERSON_FIELD_FORM.getSubjectType(), e.getFlag())).findFirst().orElse(null);
        if (personPage == null) {
            // 专家表单没有个人信息页：保持原样（保存专家时会另外校验该页存在）
            return pages;
        }
        List<FormFieldBo> typeFields = loadTypeFields(shId, typeFormId);
        if (typeFields.isEmpty()) {
            // 该人员类型表单没有可填字段时保留原页，避免申请页出现空白
            log.warn("专家类型的资料字段为空，保留原个人信息页。shId={}, typeFormId={}", shId, typeFormId);
            return pages;
        }
        checkFieldPropertyUnique(typeFields);
        List<PageFieldBo> pageAnswers = personPage.getPageFieldAnswers();
        Map<String, List<FormAnswerItem>> answers = collectAnswersByKey(pageAnswers);
        Map<String, List<FormAnswerItem>> storedAnswers = listStoredAnswers(shId, expertFormId, recordId, userId);
        typeFields.forEach(e -> {
            e.setFormId(expertFormId);
            e.setPageId(personPage.getId());
            // 答案优先用页上已还原好的（属人字段 key = 属人池字段 id，能从属人池取到值）；
            // 类型专属字段的答案不在任何资料池里、也不在主表单的字段表里，只能回原始答案行按 key 取，
            // 否则申请页回显、审核页、专家详情、扫描件导出里这些资料全是空的
            List<FormAnswerItem> items = answers.get(e.getAnswerMapKey());
            e.setAnswerItems(items != null ? items : storedAnswers.get(e.getAnswerMapKey()));
        });
        if (pageAnswers == null || pageAnswers.isEmpty()) {
            // 该页还没有答案行（首次填写）：造一份空的，交给 saveAnswer 走新增
            PageFieldBo empty = new PageFieldBo();
            empty.setId(0L);
            empty.setShId(shId);
            empty.setFormId(expertFormId);
            empty.setPageId(personPage.getId());
            empty.setIdx(1);
            empty.setFields(typeFields);
            personPage.setPageFieldAnswers(Collections.singletonList(empty));
        } else {
            pageAnswers.forEach(e -> e.setFields(typeFields));
        }
        return pages;
    }

    /**
     * 取人员类型表单里可填的字段（{@code on_show = 1}）。
     * 一个专家类型只对应一个人员类型，所以这批字段的显示与必填直接沿用该表单上的配置，不另配一份清单。
     * <p>
     * 除字段替换外，配置类型模板时也要用它算占位符，所以对外可见。
     */
    public List<FormFieldBo> loadTypeFields(Integer shId, Long typeFormId) {
        if (typeFormId == null || typeFormId <= 0) {
            return new ArrayList<>(0);
        }
        List<XhyFormField> fields = formService.getFields(shId, typeFormId, true);
        if (fields == null || fields.isEmpty()) {
            return new ArrayList<>(0);
        }
        return fields.stream().map(XhyFormField::trans2Bo).collect(Collectors.toList());
    }

    /**
     * 收集原页字段的答案（读取链路已解析好，含属人池 refId 的值），按存储 key 建索引。
     */
    private Map<String, List<FormAnswerItem>> collectAnswersByKey(List<PageFieldBo> pageAnswers) {
        Map<String, List<FormAnswerItem>> answers = new HashMap<>();
        if (pageAnswers == null) {
            return answers;
        }
        pageAnswers.stream().filter(e -> e.getFields() != null).flatMap(e -> e.getFields().stream()).filter(e -> StringUtils.isNotBlank(e.getAnswerMapKey()) && e.getAnswerItems() != null).forEach(e -> answers.putIfAbsent(e.getAnswerMapKey(), e.getAnswerItems()));
        return answers;
    }

    /**
     * 取该记录已存的答案，按存储 key 摊平（不做字段池还原，也不受"主表单字段定义"过滤）。
     * <p>
     * 为什么必须回到原始答案行：答案是按"主表单的字段表"还原的，人员类型表单里的专属字段不在主表单的
     * 字段表里，还原这一步会把它们的答案丢掉 —— 申请页回显、审核页、专家详情、扫描件导出都会变成空白。
     * <p>
     * 两个来源都要看：类型专属字段的答案落在专家表单的答案行（申请提交与保存专家时写入），
     * 而"改单个字段"命中的是承载该页答案的那一行（个人信息页那一行的 record_id 是用户 id、挂在属人资料池），
     * 所以专家表单（按记录 id）之外还要带上属人池（按用户 id）。
     */
    private Map<String, List<FormAnswerItem>> listStoredAnswers(Integer shId, Long expertFormId, Long recordId, Long userId) {
        Map<String, List<FormAnswerItem>> answers = new HashMap<>();
        if ((recordId == null || recordId <= 0) && (userId == null || userId <= 0)) {
            // 两个 id 都没有 = 本来就没有答案（如秘书处的申请字段配置页），不必再查配置与答案行
            return answers;
        }
        collectStoredAnswers(answers, listAnswerRows(shId, expertFormId, recordId));
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        Long userPool = formConfig == null ? null : formConfig.getUserPool();
        if (userPool != null && userId != null && userId > 0) {
            collectStoredAnswers(answers, formService.getAnsByRecordIdExact(shId, userPool, userId));
        }
        return answers;
    }

    /**
     * 取该记录的原始答案行（{@code answer} 里是按存储 key 直接索引的原始答案）。记录 id 为空时返回空集合。
     */
    private List<XhyFormAnswer> listAnswerRows(Integer shId, Long formId, Long recordId) {
        if (formId == null || recordId == null || recordId <= 0) {
            return new ArrayList<>(0);
        }
        List<XhyFormAnswer> rows = formService.getAnsByRecordIdExact(shId, formId, recordId);
        return rows == null ? new ArrayList<>(0) : rows;
    }

    /**
     * 把原始答案行里的答案按存储 key 摊平（已有 key 不被覆盖）
     */
    private void collectStoredAnswers(Map<String, List<FormAnswerItem>> answers, List<XhyFormAnswer> answerRows) {
        answerRows.stream().map(XhyFormAnswer::getAnswer).filter(Objects::nonNull).forEach(e -> e.forEach(answers::putIfAbsent));
    }

    /**
     * 该类型的资料字段里哪些是"类型专属"的：不属于属人/属专家资料池（{@code ref_id} 为空）的字段，
     * 它们的答案不会随 {@code updatePersonInfo} 写回用户资料，只能跟着专家答案一起存。
     * 保存专家时用它挑出必须落库的字段——默认专家类型没有这类字段（个人资料全是池字段）。
     */
    public List<FormFieldBo> listTypeOnlyFields(FormPageBo personPage) {
        if (personPage == null || personPage.getPageFieldAnswers() == null) {
            return new ArrayList<>(0);
        }
        return 
        // 拷一份再用：保存专家时会把这些字段的 id 改写成 refId 写回用户资料，
        // 改写后字段自己的 key 就丢了，答案会存到"null"这个 key 上
        personPage.getPageFieldAnswers().stream().filter(e -> e.getFields() != null).flatMap(e -> e.getFields().stream()).filter(e -> e.getRefId() == null).map(e -> {
            FormFieldBo copy = new FormFieldBo();
            BeanUtils.copyProperties(e, copy);
            return copy;
        }).collect(Collectors.toList());
    }

    /**
     * 替换后的字段不允许有两个相同的 field_property。
     * <p>
     * 保存专家时会用 {@code fillPropertyValues} 按 field_property 装配属性，遇到重复会直接抛"字段重复"，
     * 在这里先拦一道并给出可读提示，避免用户只看到一句无法定位的报错。
     */
    private void checkFieldPropertyUnique(List<FormFieldBo> fields) {
        Map<String, Long> propertyCount = fields.stream().map(FormFieldBo::getFieldProperty).filter(StringUtils::isNotBlank).collect(Collectors.groupingBy(e -> e, Collectors.counting()));
        List<String> duplicated = propertyCount.entrySet().stream().filter(e -> e.getValue() > 1).map(Map.Entry::getKey).collect(Collectors.toList());
        if (!duplicated.isEmpty()) {
            throw new ValidateException("该专家类型的资料字段存在重复的属性：" + String.join("、", duplicated) + "，请先在人员类型的字段管理里处理后再申请");
        }
    }

    /**
     * 导出申请表时，把「个人信息」页的表单归属指向该专家类型关联的人员类型表单。
     * <p>
     * 导出组装数据是按"页所属表单"取字段表、再逐个字段取答案的（{@code FormServiceImpl#fillFieldVarAndGenDocx}）。
     * 类型专家的个人信息页字段来自人员类型表单，若页的 formId 仍是专家表单，这批字段就遍历不到 ——
     * 模板里对应的占位符（姓名、单位、以及该类型专属字段）会空着。所以导出这一刻把页的表单归属改成人员类型表单。
     * <p>
     * 只在"页上的字段确实都来自该人员类型表单"时才改：没做过替换的页（类型表单被删空、老数据）保持原样，
     * 免得把本来能填的字段指向另一个表单反而取不到值。
     *
     * @param shId       协会id
     * @param typeFormId 该类型关联的人员类型表单 id；默认专家类型传 null / 0，方法内直接跳过
     * @param pages      即将导出的页签
     */
    public void markPersonPageFormForExport(Integer shId, Long typeFormId, List<FormPageBo> pages) {
        if (typeFormId == null || typeFormId <= 0 || pages == null || pages.isEmpty()) {
            return;
        }
        FormPageBo personPage = pages.stream().filter(e -> Objects.equals(SubjectEnum.PERSON_FIELD_FORM.getSubjectType(), e.getFlag())).findFirst().orElse(null);
        if (personPage == null || personPage.getPageFieldAnswers() == null) {
            return;
        }
        List<Long> pageFieldIds = personPage.getPageFieldAnswers().stream().filter(e -> e != null && e.getFields() != null).flatMap(e -> e.getFields().stream()).map(FormFieldBo::getId).filter(Objects::nonNull).collect(Collectors.toList());
        if (pageFieldIds.isEmpty()) {
            return;
        }
        Set<Long> typeFieldIds = formService.getFields(shId, typeFormId, false).stream().map(XhyFormField::getId).filter(Objects::nonNull).collect(Collectors.toSet());
        if (!typeFieldIds.containsAll(pageFieldIds)) {
            // 页上的字段不全来自该人员类型表单：保持原样，宁可按原来的方式取不到，也不把能填的字段弄丢
            log.warn("个人信息页的字段与人员类型表单不一致，导出不改页的表单归属。shId={}, typeFormId={}", shId, typeFormId);
            return;
        }
        personPage.setFormId(typeFormId);
    }
}
