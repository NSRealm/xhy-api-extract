package com.shy.db.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.metadata.data.ImageData;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.util.BooleanUtils;
import com.alibaba.excel.write.handler.CellWriteHandler;
import com.alibaba.excel.write.handler.SheetWriteHandler;
import com.alibaba.excel.write.handler.context.CellWriteHandlerContext;
import com.alibaba.excel.write.handler.context.SheetWriteHandlerContext;
import com.alibaba.excel.write.metadata.style.WriteCellStyle;
import com.alibaba.excel.write.metadata.style.WriteFont;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deepoove.poi.XWPFTemplate;
import com.deepoove.poi.config.Configure;
import com.deepoove.poi.config.ConfigureBuilder;
import com.deepoove.poi.data.ByteArrayPictureRenderData;
import com.deepoove.poi.data.PictureType;
import com.deepoove.poi.data.style.PictureStyle;
import com.deepoove.poi.plugin.table.LoopRowTableRenderPolicy;
import com.deepoove.poi.xwpf.WidthScalePattern;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import com.shy.common.bo.*;
import com.shy.common.dto.*;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.common.dto.export.ExportMetaDto;
import com.shy.common.dto.export.FormExportDto;
import com.shy.common.dto.export.TypePageExtraFieldDto;
import com.shy.common.entity.FormExportResult;
import com.shy.common.entity.FormOption;
import com.shy.common.entity.FormParamLimit;
import com.shy.common.entity.RegionInfo;
import com.shy.common.enums.*;
import com.shy.common.event.ChamberInitEvent;
import com.shy.common.event.MemberModifyEvent;
import com.shy.common.event.UserPersonInfoSyncEvent;
import com.shy.common.exception.BizException;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.export.excel.exp.FormExportUtils;
import com.shy.common.export.excel.itfc.ExportBizProp;
import com.shy.common.itfc.ListColumnItem;
import com.shy.common.itfc.SortDragEnable;
import com.shy.common.poi.DocxMergeUtil;
import com.shy.common.poi.SubTemplateData;
import com.shy.common.util.*;
import com.shy.common.vo.*;
import com.shy.db.bo.listener.FormAnswerImportListener;
import com.shy.db.bo.FormStatSearchBo;
import com.shy.db.dao.*;
import com.shy.db.entity.*;
import com.shy.db.service.*;
import com.shy.db.service.support.FormFieldReadSupport;
import com.shy.db.spi.user.UserReadSpi;
import com.shy.db.spi.chamber.ChamberReadSpi;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.FormStatRespVo;
import com.shy.db.vo.FormStatSearchVo;
import com.shy.db.vo.QuestionVo;
import com.shy.db.vo.QuestionnaireOptionsForExport;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.ddr.poi.html.HtmlRenderPolicy;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;
import javax.annotation.Nullable;
import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import static com.shy.common.enums.StaticFieldPool.*;

/**
 * @author lxl
 * @Description 动态表单api
 * @createTime 2024年04月29日 09:45:00
 */
@Service
public class FormServiceImpl implements FormService, SortDragEnable {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(FormServiceImpl.class);
    /**
     * 字段统计分批读取批次大小：recordIds 集合可能很大(4w+)，但每批只读 answer 列很轻，
     * 放大到 2000 减少 DB 往返，IN 长度仍在 MySQL 舒适区。
     */
    private static final int FIELD_STAT_BATCH_SIZE = 2000;
    /**
     * 跳题链路最大展开层数。processed 已防环，但仍限制递归深度，避免异常配置把调用栈打爆。
     */
    private static final int MAX_JUMP_CHAIN_DEPTH = 32;
    @Autowired
    private XhyFormMapper formMapper;
    @Autowired
    private XhyFormFieldMapper fieldMapper;
    @Autowired
    private XhyFormAnswerMapper answerMapper;
    @Autowired
    private XhyFormPageMapper pageMapper;
    @Autowired
    private XhyStaticFormFieldMapper staticFormFieldMapper;
    @Autowired
    private XhyGlobalFormConfigMapper formConfigMapper;
    // 表单只读查询服务（mapper-only）：承接 FormService 的只读面，供环内调用方直用（#4049）
    @Autowired
    private FormQueryService formQueryService;
    @Autowired
    private ChamberReadSpi chamberService;
    @Autowired
    private UserReadSpi userReadSpi;
    @Autowired
    private FormFieldReadSupport formFieldReadSupport;
    @Autowired
    private COSClientUtils cosClientUtils;
    @Autowired
    private RedisUtil redisUtil;
    @Resource
    private XhyFormStatMapper formStatMapper;
    @Resource
    private XhyApplyFieldMapper applyFieldMapper;
    private volatile Map<String, String> staticFieldPropertyCache;
    private final List<String> improveFields = Stream.of("ownAvatar", "username", "companyName", "companyJob").collect(Collectors.toList());
    /**
     * 无页表单的约定页 id。
     * 表单没有 xhy_form_page 行时，读取端 {@link #getPageListWithDefault} 会虚拟出 id = 0、名为"表单信息"的默认页，
     * 因此字段/答案侧必须同样用 0 才能对上（{@link #initFormWithFields} 与答案写入路径都遵循该约定）。
     */
    private static final Long NO_PAGE_ID = 0L;

    @Override
    public Long createForm(Integer shId, Integer pageShowStyle, String title) {
        XhyForm form = buildForm(shId, pageShowStyle, title);
        formMapper.insertSelective(form);
        return form.getId();
    }

    @Override
    public Long createForm(FormBo formBo) {
        XhyForm form = buildForm(formBo);
        formMapper.insertSelective(form);
        return form.getId();
    }

    private XhyForm buildForm(Integer shId, Integer pageShowStyle, String title) {
        XhyForm form = new XhyForm();
        form.setShId(shId);
        form.setId(SequenceUtils.getLongSequence());
        form.setCreateTime(new Date());
        form.setPageShowStyle(pageShowStyle);
        form.setTitle(title);
        form.setUpdateTime(new Date());
        form.setUseTo(1);
        return form;
    }

    private XhyForm buildForm(FormBo formBo) {
        XhyForm form = new XhyForm();
        form.setId(SequenceUtils.getLongSequence());
        form.setShId(formBo.getShId());
        form.setTitle(formBo.getTitle());
        form.setCreateTime(new Date());
        form.setUpdateTime(new Date());
        if (formBo.getPageShowStyle() == null) {
            form.setPageShowStyle(1);
        }
        if (formBo.getUseTo() == null) {
            form.setUseTo(1);
        }
        return form;
    }

    @Override
    public void batchInsertField(List<XhyFormField> fieldList) {
        if (!fieldList.isEmpty()) {
            fieldMapper.batchInsertSelectiveWithoutGeneratedKeys(fieldList);
        }
    }

    @Override
    public void batchInsertPage(List<XhyFormPage> pageList) {
        if (!pageList.isEmpty()) {
            pageMapper.batchInsertSelectiveWithoutGeneratedKeys(pageList);
        }
    }

    @Override
    public void batchInsertForm(List<XhyForm> formList) {
        if (!formList.isEmpty()) {
            formMapper.batchInsertSelectiveWithoutGeneratedKeys(formList);
        }
    }

    @Override
    public List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow) {
        // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
        return formQueryService.getFields(shId, formId, onlyShow);
    }

    @Override
    public List<XhyFormField> getFields(Integer shId, Long formId, Boolean onlyShow, Boolean hiddenSign) {
        // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
        return formQueryService.getFields(shId, formId, onlyShow, hiddenSign);
    }

    public List<XhyFormField> getCheckUniqueFields(Integer shId, Long formId) {
        ZPExample example = new ZPExample(XhyFormField.class);
        example.or().andEqualTo("formId", formId).andEqualTo("shId", shId).andEqualTo("checkUnique", 1).andEqualTo("deleted", 0);
        return fieldMapper.selectByExample(example);
    }

    @Override
    public Long initForm(Integer shId, SubjectEnum subjectType, Integer pageShowStyle) {
        Long formId = createForm(shId, pageShowStyle, subjectType.getDesc());
        List<XhyFormField> fieldList = transStatic2Field(shId, subjectType, formId);
        batchInsertField(fieldList);
        return formId;
    }

    @Override
    public Long getProductFormId(Integer shId) {
        XhyGlobalFormConfig formConfig = getGlobalFormConfig(shId);
        return formConfig == null ? null : formConfig.getProductForm();
    }

    private List<XhyFormField> transStatic2Field(Integer shId, SubjectEnum subjectType, Long formId) {
        List<XhyStaticFormField> staticFormFields = getStaticField(subjectType);
        return transStatic2Field(shId, staticFormFields, formId, null);
    }

    /**
     * 把模板字段（静态字段池或调用方直接传入的模板）转成表单字段。
     * 参数化改造：原 {@link #transStatic2Field(Integer, SubjectEnum, Long)} 只换成"先取字段池、再委派到这里"，
     * 字段复制、雪花 id、跳题映射等逻辑一字未改，保证 initForm 既有调用路径行为不变。
     *
     * @param staticFormFields 模板字段清单
     * @param formId           目标表单 id
     * @param pageId           目标页 id；为 null 时不设置（保持 initForm 原有行为——不落页、
     *                         由 xhyForm 按需使用默认页），非 null 时必须落库（XhyFormField.pageId 是 @NotNull）
     */
    private List<XhyFormField> transStatic2Field(Integer shId, List<XhyStaticFormField> staticFormFields, Long formId, Long pageId) {
        List<XhyFormField> fieldList = new ArrayList<>(8);
        Map<Integer, String> jumpMap = new HashMap<>(0);
        //倒序排列，先生成要跳转的题目
        staticFormFields = staticFormFields.stream().sorted(Comparator.comparingInt(XhyStaticFormField::getSortOrder).reversed()).collect(Collectors.toList());
        for (XhyStaticFormField staticFormField : staticFormFields) {
            XhyFormField field = new XhyFormField();
            BeanUtils.copyProperties(staticFormField, field);
            field.setParamType(staticFormField.getParamType());
            field.setShId(shId);
            field.setId(SequenceUtils.getLongSequence());
            field.setFormId(formId);
            if (pageId != null) {
                field.setPageId(pageId);
            }
            field.setCreateTime(new Date());
            field.setUpdateTime(new Date());
            field.setFormParamLimit(staticFormField.getFormParamLimit());
            jumpMap.put(staticFormField.getSortOrder(), field.getId().toString());
            field.setOption(dealOptions(staticFormField.getOption(), jumpMap));
            fieldList.add(field);
        }
        return fieldList;
    }

    @Override
    public List<XhyStaticFormField> getStaticField(SubjectEnum subjectType) {
        ZPExample example = new ZPExample(XhyStaticFormField.class);
        Example.Criteria criteria = example.and().andEqualTo("subjectType", subjectType.getSubjectType());
        return staticFormFieldMapper.selectByExample(example);
    }

    private List<FormOption> dealOptions(List<FormOption> options, Map<Integer, String> jumpMap) {
        if (CollUtil.isEmpty(options)) {
            return options;
        }
        options.forEach(e -> {
            if (StringUtils.isNotBlank(e.getJ())) {
                e.setJ(jumpMap.get(Integer.parseInt(e.getJ())));
            }
        });
        return options;
    }

    @Override
    public XhyForm getForm(Long formId) {
        return formMapper.selectByPrimaryKey(formId);
    }

    @Override
    public void assertFormTenant(Long formId, Integer shId) {
        // 统一按 id + sh_id 取数，跨协会的表单 / 字段 / 页面 / 答案一律视为不存在
        AssertUtils.error(formId == null || formMapper.selectByPrimaryKeyWithTenant(formId, shId) == null, "未找到表单信息！");
    }

    @Override
    public void assertFieldTenant(Long fieldId, Integer shId) {
        AssertUtils.error(fieldId == null || fieldMapper.selectByPrimaryKeyWithTenant(fieldId, shId) == null, "未找到字段信息！");
    }

    @Override
    public void assertPageTenant(Long pageId, Integer shId) {
        AssertUtils.error(pageId == null || pageMapper.selectByPrimaryKeyWithTenant(pageId, shId) == null, "未找到表单页面！");
    }

    @Override
    public void assertAnswerTenant(Long answerId, Integer shId) {
        AssertUtils.error(answerId == null || answerMapper.selectByPrimaryKeyWithTenant(answerId, shId) == null, "未找到表单答案！");
    }

    @Override
    public void assertApplyFieldTenant(Long fieldId, Integer shId) {
        AssertUtils.error(fieldId == null || applyFieldMapper.selectByPrimaryKeyWithTenant(fieldId, shId) == null, "未找到申请字段！");
    }

    @Override
    public void assertFormStatTenant(Integer id, Integer shId) {
        AssertUtils.error(id == null || formStatMapper.selectByPrimaryKeyWithTenant(id, shId) == null, "未找到统计报表！");
    }

    @Override
    public Long copyForm(Long formId, String title, Integer flag, Long replaceForm) {
        return doCopyForm(formId, title, flag, replaceForm);
    }

    private Long doCopyForm(Long formId, String title, Integer flag, Long replaceForm) {
        AssertUtils.error(formId == null || formId <= 0, "未找到表单信息！");
        XhyForm form = getForm(formId);
        AssertUtils.error(form == null, "未找到表单信息！");
        Long formIdNew = createForm(form.getShId(), form.getPageShowStyle(), title);
        List<XhyFormPage> pages = getPageList(form.getShId(), formId);
        Map<Long, Long> pageMap = new HashMap<>();
        Map<Long, Integer> pageFlagMap = new HashMap<>();
        pages.forEach(e -> {
            Long oldId = e.getId();
            e.setFormId(formIdNew);
            e.setId(SequenceUtils.getLongSequence());
            e.setCreateTime(new Date());
            e.setUpdateTime(new Date());
            pageMap.put(oldId, e.getId());
            pageFlagMap.put(e.getId(), e.getFlag());
        });
        batchInsertPage(pages);
        List<XhyFormField> fields = getFields(form.getShId(), formId, false);
        resetFields(formIdNew, pageMap, fields, null);
        //移除特殊页字段
        fields.removeIf(e -> flag != null && flag.equals(pageFlagMap.get(e.getPageId())));
        //替换特殊页字段
        if (replaceForm != null) {
            List<XhyFormField> replaceFields = getFields(form.getShId(), replaceForm, true);
            pages.forEach(e -> {
                if (flag != null && flag.equals(e.getFlag())) {
                    resetFields(formIdNew, pageMap, replaceFields, e.getId());
                }
            });
            fields.addAll(replaceFields);
        }
        batchInsertField(fields);
        return formIdNew;
    }

    private void resetFields(Long formIdNew, Map<Long, Long> pageMap, List<XhyFormField> fields, Long pageId) {
        Map<Long, Long> jumpMap = new HashMap<>();
        fields.forEach(e -> {
            Long id = e.getId();
            e.setFormId(formIdNew);
            e.setPageId(pageId != null ? pageId : pageMap.get(e.getPageId()));
            e.setId(SequenceUtils.getLongSequence());
            e.setCreateTime(new Date());
            e.setUpdateTime(new Date());
            jumpMap.put(id, e.getId());
        });
        fields.forEach(e -> {
            if (CollUtil.isNotEmpty(e.getOption())) {
                e.getOption().forEach(o -> {
                    //重置跳题id
                    if (StringUtils.isNotBlank(o.getJ())) {
                        String newJ = Arrays.stream(o.getJ().split(",")).map(j -> jumpMap.get(Long.parseLong(j))).filter(Objects::nonNull).map(String::valueOf).collect(Collectors.joining(","));
                        o.setJ(newJ);
                    }
                    //重置page
                    if (o.getPage() != null) {
                        o.setPage(null);
                    }
                });
            }
            //重置子表单
            if (FormFieldTypeEnum.SUB_FORM.getCode().equals(e.getParamType()) && e.getRefForm() != null) {
                Long subFormId = copyForm(e.getRefForm(), e.getFieldName() + "_复制");
                e.setRefForm(subFormId);
            }
        });
    }

    @Override
    public Long copyForm(Long formId, String title) {
        return copyForm(formId, title, null, null);
    }

    @Override
    public Long initDeclareForm(Integer shId, Integer declarationSubject) {
        List<SubjectEnum> tabs = new ArrayList<>();
        switch (declarationSubject) {
        case 1: 
            tabs.add(SubjectEnum.DECLARE_COMPANY_FORM);
            break;
        case 2: 
            tabs.add(SubjectEnum.DECLARE_PERSON_FORM);
            break;
        case 3: 
            tabs.add(SubjectEnum.PROJECT_DECL_MATERIAL);
            tabs.add(SubjectEnum.PROJECT_DECL_COMPANY);
            tabs.add(SubjectEnum.PROJECT_DECL_PERSON);
            break;
        }
        Long formId = createForm(shId, 1, "项目申报");
        Date now = new Date();
        AtomicInteger sort = new AtomicInteger(1);
        List<XhyFormPage> pageList = 
        //只有申报类型为项目类型时完成人员和完成单位才能设置多个
        tabs.stream().map(e -> {
            XhyFormPage formPage = new XhyFormPage();
            formPage.setShId(shId);
            formPage.setId(SequenceUtils.getLongSequence());
            formPage.setFormId(formId);
            formPage.setPageName(e.getDesc());
            formPage.setFlag(e.getSubjectType());
            formPage.setMultiAble(!Lists.newArrayList(1, 2).contains(declarationSubject) && !e.equals(SubjectEnum.PROJECT_DECL_MATERIAL));
            formPage.setSortOrder(sort.getAndIncrement());
            formPage.setCreateTime(now);
            formPage.setUpdateTime(now);
            List<XhyFormField> fieldList = transStatic2Field(shId, e, formId);
            fieldList.forEach(f -> {
                f.setPageId(formPage.getId());
                f.setDeleted(formPage.getDeleted());
            });
            batchInsertField(fieldList);
            return formPage;
        }).collect(Collectors.toList());
        batchInsertPage(pageList);
        return formId;
    }

    @Override
    public List<XhyFormField> getJumpFields(Integer shId, Long fieldId) {
        XhyFormField field = fieldMapper.selectByPrimaryKey(fieldId);
        AssertUtils.error(field == null, "未找到字段信息！");
        List<Long> filterIds = new ArrayList<>();
        //过滤自己
        filterIds.add(fieldId);
        List<XhyFormField> fieldList = this.getPageFields(shId, field.getFormId(), field.getPageId());
        //过滤已选过的题目，只能往后跳，不能往前跳
        for (XhyFormField item : fieldList) {
            if (!item.getId().equals(fieldId)) {
                //当前题目已选择的题目不进行过滤
                if (CollUtil.isNotEmpty(item.getOption())) {
                    List<FormOption> options = item.getOption();
                    for (FormOption option : options) {
                        if (StringUtils.isBlank(option.getJ())) {
                            continue;
                        }
                        for (String s : option.getJ().split(",")) {
                            filterIds.add(Long.parseLong(s));
                        }
                    }
                }
            }
        }
        return fieldList.stream().filter(e -> e.getSortOrder() > field.getSortOrder() && !filterIds.contains(e.getId())).collect(Collectors.toList());
    }

    @Override
    public Set<Long> getUntriggeredJumpFieldIds(Collection<XhyFormField> fields, Map<Long, FormFieldBo> answerByFieldId) {
        if (CollUtil.isEmpty(fields)) {
            return Collections.emptySet();
        }
        Map<Long, FormFieldBo> answers = answerByFieldId == null ? Collections.emptyMap() : answerByFieldId;
        Map<Long, XhyFormField> fieldMap = fields.stream().filter(f -> f != null && f.getId() != null).collect(Collectors.toMap(XhyFormField::getId, Function.identity(), (a, b) -> a));
        // 与前端 initHiddenJumpMixin 一致：出现在选项 j 上的字段默认隐藏
        Set<Long> jumpTargets = collectJumpTargetIds(fieldMap.values());
        if (jumpTargets.isEmpty()) {
            return Collections.emptySet();
        }
        Set<Long> shownJumpIds = new HashSet<>();
        Set<Long> processed = new HashSet<>();
        for (XhyFormField field : fieldMap.values()) {
            // 非跳题目标默认展示，从已展示字段出发收集被当前作答触发的跳题
            if (!jumpTargets.contains(field.getId())) {
                collectShownJumpIds(field, fieldMap, answers, shownJumpIds, processed, 0);
            }
        }
        jumpTargets.removeAll(shownJumpIds);
        return jumpTargets;
    }

    private Set<Long> collectJumpTargetIds(Collection<XhyFormField> fields) {
        Set<Long> ids = new HashSet<>();
        for (XhyFormField field : fields) {
            if (!FormFieldTypeEnum.supportJump(field.getParamType()) || CollUtil.isEmpty(field.getOption())) {
                continue;
            }
            for (FormOption option : field.getOption()) {
                ids.addAll(parseJumpFieldIds(option.getJ()));
            }
        }
        return ids;
    }

    /**
     * 与前端 getShowJumpIds 一致：从当前选中选项递归收集被触发显示的跳题目标。
     */
    private void collectShownJumpIds(XhyFormField field, Map<Long, XhyFormField> fieldMap, Map<Long, FormFieldBo> answerByFieldId, Set<Long> shownJumpIds, Set<Long> processed, int depth) {
        if (depth >= MAX_JUMP_CHAIN_DEPTH) {
            log.warn("跳题链路超过{}层，停止继续展开, fieldId={}", MAX_JUMP_CHAIN_DEPTH, field != null ? field.getId() : null);
            return;
        }
        if (field == null || field.getId() == null || processed.contains(field.getId())) {
            return;
        }
        processed.add(field.getId());
        if (!FormFieldTypeEnum.supportJump(field.getParamType()) || CollUtil.isEmpty(field.getOption())) {
            return;
        }
        FormFieldBo answer = answerByFieldId.get(field.getId());
        if (answer == null || CollUtil.isEmpty(answer.getAnswerItems())) {
            return;
        }
        for (FormOption option : field.getOption()) {
            if (!optionMatchedByAnswer(option, answer.getAnswerItems())) {
                continue;
            }
            for (Long jumpId : parseJumpFieldIds(option.getJ())) {
                shownJumpIds.add(jumpId);
                collectShownJumpIds(fieldMap.get(jumpId), fieldMap, answerByFieldId, shownJumpIds, processed, depth + 1);
            }
        }
    }

    private boolean optionMatchedByAnswer(FormOption option, List<FormAnswerItem> answerItems) {
        if (option == null || CollUtil.isEmpty(answerItems)) {
            return false;
        }
        String optionId = option.getId() == null ? null : option.getId().toString();
        String optionText = option.getT();
        for (FormAnswerItem item : answerItems) {
            if (item == null) {
                continue;
            }
            String bizValue = item.getBizValue();
            String answerText = item.getAnswer();
            // 与前端 getShowJumpIds 一致：选项 id / 文案 对 bizValue、answer 任一匹配即视为选中
            if (StringUtils.isNotBlank(bizValue) && (Objects.equals(bizValue, optionId) || Objects.equals(bizValue, optionText))) {
                return true;
            }
            if (StringUtils.isNotBlank(answerText) && (Objects.equals(answerText, optionId) || Objects.equals(answerText, optionText))) {
                return true;
            }
        }
        return false;
    }

    private Set<Long> parseJumpFieldIds(String jump) {
        if (StringUtils.isBlank(jump)) {
            return Collections.emptySet();
        }
        Set<Long> ids = new HashSet<>();
        for (String part : jump.split(",")) {
            if (StringUtils.isBlank(part)) {
                continue;
            }
            try {
                ids.add(Long.parseLong(part.trim()));
            } catch (NumberFormatException e) {
                log.warn("解析跳题字段ID失败: {}", part);
            }
        }
        return ids;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void upsertField(XhyFormField formField) {
        Date now = new Date();
        packMultiSampleFiles(formField);
        valid(formField);
        if (formField.getId() == null) {
            formField.setId(SequenceUtils.getLongSequence());
            //获取序号
            formField.setSortOrder(getMaxSortOrder(formField.getShId(), formField.getFormId(), formField.getPageId()) + 1);
            formField.setCreateTime(new Date());
            formField.setUpdateTime(new Date());
            //子表单需要区分两种情况，一种是新增，此时没有refForm，还有一种是引用，此时有refForm 无需再创建，共用一个引用的表单
            if (formField.getParamType().equals(FormFieldTypeEnum.SUB_FORM.getCode())) {
                if (formField.getRefForm() == null) {
                    Long form = createForm(formField.getShId(), 1, formField.getFieldName());
                    formField.setRefForm(form);
                }
            }
            fieldMapper.insertSelective(formField);
        } else {
            checkId(formField.getId(), formField.getFormId());
            // 获取修改前的数据
            XhyFormField field = fieldMapper.selectByPrimaryKey(formField.getId());
            String originFieldName = field.getOriginFieldName();
            // 如果是默认字段并且原始字段名不存在，则将现有字段保存为原始字段名
            formField.setOriginFieldName(StringUtils.isBlank(originFieldName) && StringUtils.isNotBlank(field.getFieldProperty()) ? field.getFieldName() : originFieldName);
            formField.setUpdateTime(now);
            fieldMapper.updateByPrimaryKeySelective(formField);
            XhyGlobalFormConfig formConfig = getGlobalFormConfig(field.getShId());
            if (formConfig.inPoolField(field.getFormId())) {
                updateRefField(formField);
            }
        }
        //选项计数存入redis
        if (formField.getCounterEnable() != null && formField.getCounterEnable()) {
            formField.getOption().forEach(e -> redisUtil.set(Constants.FIELD_OPTION_COUNT + formField.getId() + ":" + e.getId(), e.getC()));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long upsertField(FormFieldBo fieldBo) {
        XhyFormField field = new XhyFormField();
        BeanUtil.copyProperties(fieldBo, field);
        upsertField(field);
        return field.getId();
    }

    /**
     * 多文件上传的示例列表收成 sample_file_url：多个用英文逗号拼接，超过 10 个或 1024 字符拒绝
     */
    private void packMultiSampleFiles(XhyFormField formField) {
        if (formField == null || !FormFieldTypeEnum.MULTI_FILE_UPLOAD.getCode().equals(formField.getParamType())) {
            return;
        }
        if (formField.getSampleFileUrls() == null) {
            return;
        }
        List<String> urls = formField.getSampleFileUrls().stream().filter(StringUtils::isNotBlank).map(String::trim).collect(Collectors.toList());
        if (urls.size() > 10) {
            throw new ValidateException("示例文件最多 10 个");
        }
        String stored = String.join(",", urls);
        if (stored.length() > 1024) {
            throw new ValidateException("示例文件地址过长，请减少示例文件");
        }
        formField.setSampleFileUrl(stored);
    }

    private void updateRefField(XhyFormField formField) {
        ZPExample example = new ZPExample(XhyFormField.class);
        example.or().andEqualTo("shId", formField.getShId()).andEqualTo("deleted", 0).andEqualTo("refId", formField.getId());
        XhyFormField update = new XhyFormField();
        update.setParamType(formField.getParamType());
        update.setFieldName(formField.getFieldName());
        update.setOriginFieldName(formField.getOriginFieldName());
        update.setTipMsg(formField.getTipMsg());
        update.setFullTips(formField.getFullTips());
        update.setOption(formField.getOption());
        update.setBzType(formField.getBzType());
        update.setRegEx(formField.getRegEx());
        update.setSampleFileUrl(formField.getSampleFileUrl());
        update.setFormParamLimit(formField.getFormParamLimit());
        fieldMapper.updateByExampleSelective(update, example);
    }

    private void checkId(Long id, Long formId) {
        XhyFormField formField = fieldMapper.selectByPrimaryKey(id);
        AssertUtils.error(formField == null, "未找到字段信息！");
        if (!formField.getFormId().equals(formId)) {
            throw new ValidateException("添加失败，请刷新页面后重试！");
        }
    }

    private void valid(XhyFormField formField) {
        if (!FormFieldTypeEnum.checkType(formField.getParamType())) {
            throw new ValidateException("字段类型错误！");
        }
        if (FormFieldTypeEnum.hasOption(formField.getParamType()) && StringUtils.isBlank(formField.getFieldProperty())) {
            List<FormOption> option = formField.getOption();
            AssertUtils.error(CollUtil.isEmpty(option), "请传入选项！");
            option.stream().filter(e -> StringUtils.isBlank(e.getT())).findAny().ifPresent(e -> {
                throw new ValidateException("选项题目不能为空！");
            });
        }
        //设置选项id
        setOptionId(formField);
        if (formField.getCounterEnable() != null && formField.getCounterEnable()) {
            AssertUtils.error(!FormFieldTypeEnum.hasOption(formField.getParamType()), "当前字段类型不支持计数！");
            formField.getOption().stream().filter(e -> formField.getCounterEnable() && e.getC() == null).findAny().ifPresent(e -> {
                throw new ValidateException("选项：{}，计数值不能为空！", e.getT());
            });
        }
        validFieldName(formField);
        if (FormFieldTypeEnum.AUTO_CALC.getCode().equals(formField.getParamType())) {
            validAutoCalcField(formField);
        }
        if (FormFieldTypeEnum.STATISTICS.getCode().equals(formField.getParamType())) {
            validStatField(formField);
        }
        if (FormFieldTypeEnum.TEMPLATE_SIGN.getCode().equals(formField.getParamType())) {
            validTemplateSignField(formField);
        }
    }

    /**
     * 模板签署字段：模板地址必填且为可信 COS，并禁止放在子表单（子表单答案随主子表保存，签署流程只支持页级）。
     */
    private void validTemplateSignField(XhyFormField formField) {
        FormParamLimit limit = formField.getFormParamLimit();
        AssertUtils.error(limit == null || StringUtils.isBlank(limit.getSignTemplateUrl()), "承诺书字段请先配置模板");
        AssertUtils.error(!XhyStorageUrlUtils.isTrustedStorageUrl(limit.getSignTemplateUrl()), "承诺书模板地址无效");
        // 子表单字段的 formId 会被父表单的 SUB_FORM 字段 refForm 引用，命中即说明当前字段在子表单内
        ZPExample subFormExample = new ZPExample(XhyFormField.class);
        subFormExample.and().andEqualTo("shId", formField.getShId()).andEqualTo("deleted", false).andEqualTo("refForm", formField.getFormId());
        AssertUtils.error(fieldMapper.selectCountByExample(subFormExample) > 0, "模板签署字段不能放在子表单中");
    }

    /**
     * 自动计算（statistics）：同一级可裸写数字输入框和其它自动计算；子表单里的自动计算只能 sum/avg。
     * 同一级出现环（含自己引用自己）则拒绝，已保存的公式不动。
     */
    private void validStatField(XhyFormField formField) {
        FormParamLimit limit = formField.getFormParamLimit();
        if (limit == null) {
            throw new ValidateException("请配置自动计算字段");
        }
        if (StringUtils.isBlank(limit.getStatFormula())) {
            throw new ValidateException("请配置计算公式");
        }
        String formula = StringUtils.trimToEmpty(limit.getStatFormula());
        if (formField.getId() != null && StatFormulaUtil.extractBareFieldIds(formula).contains(formField.getId())) {
            throw new ValidateException("自动计算字段不能循环引用");
        }
        List<XhyFormField> formFields = getFields(formField.getShId(), formField.getFormId(), false);
        Set<Long> bareAllowed = new HashSet<>();
        List<XhyFormField> sameLevelStats = new ArrayList<>();
        collectSameLevelStatRefs(formField, formFields, bareAllowed, sameLevelStats);
        Set<Long> aggAllowed = listChildStatFieldIds(formField, formFields);
        if (bareAllowed.isEmpty() && aggAllowed.isEmpty()) {
            throw new ValidateException("当前表单没有可引用的数字输入框，无法配置自动计算字段");
        }
        try {
            StatFormulaUtil.validateFormula(formula, bareAllowed, aggAllowed);
        } catch (BizException ex) {
            throw new ValidateException(ex.getMessage());
        }
        assertNoStatCycle(formField, formula, sameLevelStats);
    }

    /**
     * 同一级：常规页只看同页；子表单内字段没有 pageId，按同 formId。不含自己。
     */
    private void collectSameLevelStatRefs(XhyFormField statField, List<XhyFormField> formFields, Set<Long> bareAllowed, List<XhyFormField> sameLevelStats) {
        boolean samePageOnly = statField.getPageId() != null && statField.getPageId() > 0;
        for (XhyFormField field : formFields) {
            if (field == null || Objects.equals(field.getId(), statField.getId())) {
                continue;
            }
            if (samePageOnly && !Objects.equals(field.getPageId(), statField.getPageId())) {
                continue;
            }
            boolean inputNum = FormFieldTypeEnum.INPUT_NUM.getCode().equals(field.getParamType());
            boolean statistics = FormFieldTypeEnum.STATISTICS.getCode().equals(field.getParamType());
            if (inputNum || statistics) {
                bareAllowed.add(field.getId());
            }
            if (statistics) {
                sameLevelStats.add(field);
            }
        }
    }

    /**
     * 父表单可汇总的字段：本表单各子表单里的自动计算。字段本身在子表单内时不允许 sum/avg。
     */
    private Set<Long> listChildStatFieldIds(XhyFormField statField, List<XhyFormField> formFields) {
        if (isInsideSubForm(statField)) {
            return Collections.emptySet();
        }
        List<Long> childFormIds = new ArrayList<>();
        for (XhyFormField field : formFields) {
            if (field != null && FormFieldTypeEnum.SUB_FORM.getCode().equals(field.getParamType()) && field.getRefForm() != null && !childFormIds.contains(field.getRefForm())) {
                childFormIds.add(field.getRefForm());
            }
        }
        if (childFormIds.isEmpty()) {
            return Collections.emptySet();
        }
        ZPExample example = new ZPExample(XhyFormField.class);
        example.or().andEqualTo("shId", statField.getShId()).andEqualTo("deleted", 0).andEqualTo("paramType", FormFieldTypeEnum.STATISTICS.getCode()).andIn("formId", childFormIds);
        Set<Long> ids = new HashSet<>();
        for (XhyFormField field : fieldMapper.selectByExample(example)) {
            if (field.getId() != null) {
                ids.add(field.getId());
            }
        }
        return ids;
    }

    /**
     * 当前字段所在表单被某个子表单字段引用，说明它在子表单里面。
     */
    private boolean isInsideSubForm(XhyFormField field) {
        ZPExample example = new ZPExample(XhyFormField.class);
        example.and().andEqualTo("shId", field.getShId()).andEqualTo("deleted", 0).andEqualTo("paramType", FormFieldTypeEnum.SUB_FORM.getCode()).andEqualTo("refForm", field.getFormId());
        return fieldMapper.selectCountByExample(example) > 0;
    }

    /**
     * 把同一级已有公式和本次公式拼成引用关系。环只拒绝本次保存。
     */
    private void assertNoStatCycle(XhyFormField current, String formula, List<XhyFormField> otherStats) {
        Map<Long, Set<Long>> graph = new HashMap<>();
        Set<Long> statIds = new HashSet<>();
        for (XhyFormField field : otherStats) {
            if (field.getId() != null) {
                statIds.add(field.getId());
            }
        }
        if (current.getId() != null) {
            statIds.add(current.getId());
        }
        for (XhyFormField field : otherStats) {
            if (field.getId() == null) {
                continue;
            }
            graph.put(field.getId(), bareStatDeps(readStatFormula(field), statIds));
        }
        if (current.getId() != null) {
            graph.put(current.getId(), bareStatDeps(formula, statIds));
        }
        if (orderStatFields(graph).size() != graph.size()) {
            throw new ValidateException("自动计算字段不能循环引用");
        }
    }

    private Set<Long> bareStatDeps(String formula, Set<Long> statIds) {
        Set<Long> deps = new HashSet<>(StatFormulaUtil.extractBareFieldIds(formula));
        deps.retainAll(statIds);
        return deps;
    }

    private String readStatFormula(XhyFormField field) {
        if (field == null || field.getFormParamLimit() == null) {
            return "";
        }
        return StringUtils.trimToEmpty(field.getFormParamLimit().getStatFormula());
    }

    /**
     * 自动计算字段：校验 {@link FormParamLimit#getAutoCalcFormula()} 及引用统计字段白名单。
     */
    private void validAutoCalcField(XhyFormField formField) {
        FormParamLimit limit = formField.getFormParamLimit();
        if (limit == null || StringUtils.isBlank(limit.getAutoCalcFormula())) {
            throw new ValidateException("请填写自动计算公式");
        }
        Set<Long> allowedFieldIds = getAutoCalcFields(formField.getShId(), formField.getCalForm()).stream().map(XhyFormField::getId).collect(Collectors.toSet());
        if (CollUtil.isEmpty(allowedFieldIds)) {
            throw new ValidateException("当前表单没有可引用的统计字段");
        }
        try {
            AutoCalcFormulaUtil.validateFormula(StringUtils.trimToEmpty(limit.getAutoCalcFormula()), allowedFieldIds);
        } catch (BizException ex) {
            throw new ValidateException(ex.getMessage());
        }
    }

    private void setOptionId(XhyFormField formField) {
        if (CollUtil.isEmpty(formField.getOption())) {
            return;
        }
        List<Integer> existIds = formField.getOption().stream().map(FormOption::getId).filter(Objects::nonNull).collect(Collectors.toList());
        List<Integer> childrenIds = formField.getOption().stream().filter(e -> e.getChildren() != null).map(FormOption::getId).filter(Objects::nonNull).collect(Collectors.toList());
        existIds.addAll(childrenIds);
        formField.getOption().forEach(e -> {
            genOptionId(e, existIds);
            if (e.getChildren() != null) {
                e.getChildren().forEach(o -> genOptionId(o, existIds));
            }
        });
    }

    private void genOptionId(FormOption e, List<Integer> existIds) {
        if (e.getId() == null) {
            int id = RandomUtil.randomInt(0, 9999999);
            int counter = 0;
            while (existIds.contains(id)) {
                counter++;
                id = RandomUtil.randomInt(0, 9999999);
                if (counter > 100) {
                    throw new ValidateException("选项id生成失败！");
                }
            }
            e.setId(id);
            existIds.add(id);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteField(Long id) {
        XhyFormField field = fieldMapper.selectByPrimaryKey(id);
        checkJump(field);
        fieldMapper.logicDeleteById(id);
        ZPExample example = new ZPExample(XhyFormField.class);
        //同时删除引用字段
        example.and().andEqualTo("refId", id);
        XhyFormField record = new XhyFormField();
        record.setDeleted(true);
        record.setUpdateTime(new Date());
        fieldMapper.updateByExampleSelective(record, example);
    }

    @Override
    public List<XhyFormPage> getPageList(Integer shId, Long formId) {
        ZPExample example = new ZPExample(XhyFormPage.class);
        example.and().andEqualTo("shId", shId).andEqualTo("formId", formId).andEqualTo("deleted", 0);
        example.setOrderByClause("sort_order");
        return pageMapper.selectByExample(example);
    }

    @Override
    public void addPage(XhyFormPage page) {
        validPageName(page);
        page.setId(SequenceUtils.getLongSequence());
        page.setCreateTime(new Date());
        page.setUpdateTime(new Date());
        page.setSortOrder(getPageMaxSort(page.getShId(), page.getFormId()) + 1);
        page.setFixed(false);
        pageMapper.insertSelective(page);
    }

    @Override
    public Long addPage(FormPageBo pageBo) {
        XhyFormPage page = new XhyFormPage();
        BeanUtil.copyProperties(pageBo, page);
        addPage(page);
        return page.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePage(Long pageId) {
        XhyFormPage formPage = pageMapper.selectByPrimaryKey(pageId);
        AssertUtils.error(formPage == null, "未找到表单页！");
        pageMapper.logicDeleteById(pageId);
        deleteFieldByPageId(pageId);
        deletePageByRefPage(pageId);
    }

    /**
     * 删除关联的下级表单页
     */
    private void deletePageByRefPage(Long refPageId) {
        ZPExample example = new ZPExample(XhyFormPage.class);
        example.or().andEqualTo("refPageId", refPageId);
        XhyFormPage page = new XhyFormPage();
        page.setDeleted(true);
        pageMapper.updateByExampleSelective(page, example);
    }

    @Override
    public void updatePage(XhyFormPage page) {
        validPageName(page);
        validPageConfig(page);
        page.setUpdateTime(new Date());
        pageMapper.updateByPrimaryKeySelective(page);
        //存在子表单页 则随主表单页配置一起变化
        updateSubPage(page);
        if (page.getNodeId() == null) {
            pageMapper.clearNodeId(page.getId());
        }
    }

    private void validPageConfig(XhyFormPage page) {
        if (page.getShowType() == 1) {
            return;
        }
        //如果页的展示方式为table，则需要校验字段数据
        List<XhyFormField> pageFields = getPageFields(page.getShId(), page.getFormId(), page.getId());
        if (page.getMultiAble()) {
            pageFields.stream().filter(x -> x.getParamType().equals(FormFieldTypeEnum.SUB_FORM.getCode())).findAny().ifPresent(x -> {
                throw new ValidateException("无法开启table展示，字段含有子表单类型！");
            });
        } else {
            pageFields.stream().filter(x -> !x.getParamType().equals(FormFieldTypeEnum.SUB_FORM.getCode())).findAny().ifPresent(x -> {
                throw new ValidateException("无法开启table展示，字段需全是子表单类型！");
            });
        }
    }

    /**
     * 更新子表单页配置
     */
    private void updateSubPage(XhyFormPage page) {
        page.setSortOrder(null);
        page.setSplitByType(null);
        ZPExample example = new ZPExample(XhyFormPage.class);
        example.createCriteria().andEqualTo("refPageId", page.getId()).andEqualTo("deleted", 0);
        pageMapper.updateByExampleSelective(page, example);
    }

    @Override
    public FormCopyResultDto copyDecForm(Integer shId, Long formId) {
        List<XhyForm> newForms = new ArrayList<>();
        List<XhyFormPage> newPages = new ArrayList<>();
        List<XhyFormField> newFields = new ArrayList<>();
        Map<Long, Long> pageIdMap = new HashMap<>();
        Map<Long, Long> fieldIdMap = new HashMap<>();
        //构造复制的数据
        Long formIdNew = buildCopyForm(shId, formId, "项目申报", newForms, newPages, newFields, pageIdMap, fieldIdMap);
        // 字段已换新id，选项j仍是旧字段id；插入前按fieldIdMap对齐，否则复制后跳题对不上
        remapCopiedFormJumpIds(newFields, fieldIdMap);
        batchInsertForm(newForms);
        batchInsertPage(newPages);
        batchInsertField(newFields);
        FormCopyResultDto resultDto = new FormCopyResultDto();
        resultDto.setFormId(formIdNew);
        resultDto.setPageIdMap(pageIdMap);
        resultDto.setFieldIdMap(fieldIdMap);
        return resultDto;
    }

    @Override
    public void remapPageScoreCategory(Integer shId, Long formId, Map<Long, Long> categoryIdMap) {
        if (formId == null || CollUtil.isEmpty(categoryIdMap)) {
            return;
        }
        List<XhyFormPage> pages = getPageList(shId, formId);
        Date now = new Date();
        for (XhyFormPage page : pages) {
            Long newCategoryId = categoryIdMap.get(page.getScoreCategory());
            if (newCategoryId == null) {
                continue;
            }
            XhyFormPage update = new XhyFormPage();
            update.setId(page.getId());
            update.setScoreCategory(newCategoryId);
            update.setUpdateTime(now);
            pageMapper.updateByPrimaryKeySelective(update);
        }
    }

    /**
     * 构造复制的数据
     * @return
     */
    private Long buildCopyForm(Integer shId, Long formId, String title, List<XhyForm> newForms, List<XhyFormPage> newPages, List<XhyFormField> newFields, Map<Long, Long> pageIdMap, Map<Long, Long> fieldIdMap) {
        //构造表单
        XhyForm newForm = buildForm(shId, 1, title);
        Long newFormId = newForm.getId();
        newForms.add(newForm);
        //构造表单页
        List<XhyFormPage> pageList = getPageList(shId, formId);
        //上级页排在前面 方便处理带有refPageId的页
        pageList.sort(Comparator.comparing(XhyFormPage::getRefPageId, Comparator.nullsFirst(Comparator.naturalOrder())));
        Map<Long, Long> currentPageIdMap = new HashMap<>();
        pageList.forEach(e -> {
            Long oldId = e.getId();
            e.setId(SequenceUtils.getLongSequence());
            e.setFormId(newFormId);
            e.setCreateTime(new Date());
            e.setUpdateTime(new Date());
            if (e.getRefPageId() != null) {
                e.setRefPageId(currentPageIdMap.get(e.getRefPageId()));
            }
            currentPageIdMap.put(oldId, e.getId());
            pageIdMap.put(oldId, e.getId());
            newPages.add(e);
        });
        //获取待复制的字段
        List<XhyFormField> fields = getFields(shId, formId, false);
        //构造字段
        fields.forEach(e -> {
            Long sourceFieldId = e.getId();
            Long templateFieldId = e.getOldId() != null && e.getOldId() > 0 ? e.getOldId() : sourceFieldId;
            e.setId(SequenceUtils.getLongSequence());
            e.setFormId(newFormId);
            e.setPageId(currentPageIdMap.get(e.getPageId()));
            e.setCreateTime(new Date());
            e.setUpdateTime(new Date());
            e.setOldId(templateFieldId);
            fieldIdMap.put(sourceFieldId, e.getId());
            if (templateFieldId != null) {
                fieldIdMap.putIfAbsent(templateFieldId, e.getId());
            }
            //处理子表单字段
            if (e.getRefForm() != null && e.getRefForm() != 0) {
                Long newRefFromId = buildCopyForm(shId, e.getRefForm(), "子表单", newForms, newPages, newFields, pageIdMap, fieldIdMap);
                e.setRefForm(newRefFromId);
            }
            //项目类型有些老数据是自定义数据源（项目类型），这种形式已弃用，统一使用下拉单选
            if ("projectType".equals(e.getFieldProperty())) {
                e.setParamType(FormFieldTypeEnum.SELECT.getCode());
            }
            newFields.add(e);
        });
        return newFormId;
    }

    /**
     * 复制后把选项跳题id换成新字段id，逻辑与 copyForm.resetFields 一致。
     */
    private void remapCopiedFormJumpIds(List<XhyFormField> fields, Map<Long, Long> fieldIdMap) {
        if (CollUtil.isEmpty(fields) || CollUtil.isEmpty(fieldIdMap)) {
            return;
        }
        for (XhyFormField field : fields) {
            if (CollUtil.isEmpty(field.getOption())) {
                continue;
            }
            for (FormOption option : field.getOption()) {
                if (StringUtils.isBlank(option.getJ())) {
                    continue;
                }
                // j 可能逗号分隔多个目标字段，映射不到的丢掉，避免仍指向原表单
                String newJ = Arrays.stream(option.getJ().split(",")).map(j -> fieldIdMap.get(Long.parseLong(j))).filter(Objects::nonNull).map(String::valueOf).collect(Collectors.joining(","));
                option.setJ(newJ);
            }
        }
    }

    @Override
    public Map<Long, List<XhyFormAnswer>> getAnsByRecordId(Integer shId, Long formId, Long recordId) {
        if (recordId == null) {
            return new HashMap<>(0);
        }
        //看当前表单是否引用自字段池，如果是的话，表单答案的formId为poolForm
        XhyGlobalFormConfig formConfig = getGlobalFormConfig(shId);
        Long poolForm = formConfig.subjectPoolForm(formId);
        ZPExample example = new ZPExample(XhyFormAnswer.class);
        example.or().andEqualTo("shId", shId).andEqualTo("formId", poolForm).andEqualTo("recordId", recordId).andEqualTo("deleted", 0);
        //页内多份答案用于界面按顺序展示，历史数据存在序号为空、为0或重复的行，用行标识兜底保证顺序确定
        example.setOrderByClause("idx asc, id asc");
        List<XhyFormAnswer> formAnswers = answerMapper.selectByExample(example);
        List<XhyFormField> fields = formFieldReadSupport.getFormAllFields(shId, formId);
        formAnswers.forEach(e -> e.trans2Answers(fields));
        return formAnswers.stream().collect(Collectors.groupingBy(XhyFormAnswer::getPageId));
    }

    @Override
    public List<XhyFormAnswer> getAnsByRecordIdExact(Integer shId, Long formId, Long recordId) {
        // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
        return formQueryService.getAnsByRecordIdExact(shId, formId, recordId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAnswer(Long recordId, Long formId) {
        XhyForm form = formMapper.selectByPrimaryKey(formId);
        if (form == null) {
            return;
        }
        List<XhyFormField> fields = getFields(form.getShId(), formId, false);
        List<Long> subFormIds = fields.stream().filter(e -> Objects.equals(FormFieldTypeEnum.SUB_FORM.getCode(), e.getParamType())).map(XhyFormField::getRefForm).collect(Collectors.toList());
        List<XhyFormAnswer> subAnswers = getAnswerByFormIds(form.getShId(), subFormIds, recordId);
        List<XhyFormAnswer> answerList = getAnsByRecordId(formId, recordId);
        if (answerList.isEmpty()) {
            return;
        }
        //恢复选项计数
        recoverOptionCounter(answerList, formId);
        //删除答案/子表单答案
        answerList.addAll(subAnswers);
        answerList.forEach(e -> {
            e.setDeleted(true);
            e.setAnswers(null);
            e.setUpdateTime(new Date());
        });
        answerMapper.batchUpdateSelective(answerList);
    }

    private List<XhyFormAnswer> getAnsByRecordId(Long formId, Long recordId) {
        ZPExample example = new ZPExample(XhyFormAnswer.class);
        example.or().andEqualTo("formId", formId).andEqualTo("recordId", recordId).andEqualTo("deleted", 0);
        return answerMapper.selectByExample(example);
    }

    private void recoverOptionCounter(List<XhyFormAnswer> answerList, Long formId) {
        if (CommonUtil.collectionIsNotNull(answerList)) {
            Integer shId = answerList.get(0).getShId();
            Map<Long, XhyFormField> fieldMap = getFieldMap(shId, formId);
            dealOptionCounter(fieldMap, answerList, Collections.emptyList());
        }
    }

    private void dealOptionCounter(XhyFormField field, List<FormAnswerItem> oldAnswers, List<FormAnswerItem> newAnswers) {
        if (!field.getCounterEnable() || CollUtil.isEmpty(field.getOption())) {
            return;
        }
        Map<String, Long> existMap = oldAnswers.stream().collect(Collectors.groupingBy(FormAnswerItem::getBizValue, Collectors.counting()));
        Map<String, Long> newMap = newAnswers.stream().collect(Collectors.groupingBy(FormAnswerItem::getBizValue, Collectors.counting()));
        //先校验数量再更新redis
        for (FormOption formOption : field.getOption()) {
            String key = Constants.FIELD_OPTION_COUNT + field.getId() + ":" + formOption.getId();
            Long inc = existMap.getOrDefault(formOption.getId().toString(), 0L);
            Long dec = newMap.getOrDefault(formOption.getId().toString(), 0L) * -1;
            long diff = inc + dec;
            if (diff < 0) {
                Object count = redisUtil.get(key);
                AssertUtils.error(count == null || Integer.parseInt(count.toString()) + diff < 0, "选项：" + formOption.getT() + "，数量已满！");
            }
        }
        field.getOption().forEach(e -> {
            String key = Constants.FIELD_OPTION_COUNT + field.getId() + ":" + e.getId();
            Long inc = existMap.getOrDefault(e.getId().toString(), 0L);
            Long dec = newMap.getOrDefault(e.getId().toString(), 0L) * -1;
            long diff = inc + dec;
            if (diff != 0) {
                Long cur = redisUtil.incr(key, diff);
                log.info("=========选项：{},计数：{}", e.getT(), cur);
            }
        });
    }

    @Override
    public List<QuestionVo> answerStat(Integer shId, Long formId) {
        //查询当前问卷提交的所有答案
        List<XhyFormAnswer> formAnswers = getAnsByFormId(shId, formId);
        return doAnswerStat(shId, formId, formAnswers, false);
    }

    /**
     * 统计表单的题目答案
     *
     * @param shId        社团id
     * @param formId      当前待统计的表单id（可能是主表单或子表单）
     * @param formAnswers 表单答题记录
     * @param isSubForm   是否是子表单统计场景，子表单场景下 submitCount 按"子表单行数"统计（recordId+idx）
     * @return 每个字段的统计结果；子表单字段的 subQuestions 存放其引用表单的字段统计
     */
    private List<QuestionVo> doAnswerStat(Integer shId, Long formId, List<XhyFormAnswer> formAnswers, boolean isSubForm) {
        if (CollUtil.isEmpty(formAnswers)) {
            return Collections.emptyList();
        }
        List<FormFieldBo> allAnswers = new ArrayList<>();
        Set<String> submissionKeys = new HashSet<>();
        for (XhyFormAnswer formAnswer : formAnswers) {
            List<FormFieldBo> answers = formAnswer.getAnswers();
            if (answers == null) {
                continue;
            }
            if (isSubForm) {
                //子表单：每一行（同一父 recordId 下不同 idx）算作一次提交
                for (FormFieldBo answer : answers) {
                    submissionKeys.add(formAnswer.getRecordId() + ":" + answer.getIdx());
                }
            } else {
                //主表单：一个 recordId 算作一次提交
                submissionKeys.add(String.valueOf(formAnswer.getRecordId()));
            }
            allAnswers.addAll(answers);
        }
        int submitCount = submissionKeys.size();
        if (submitCount == 0) {
            return Collections.emptyList();
        }
        //查找所有的question
        NumberFormat numberFormat = NumberFormat.getInstance();
        // 设置精确到小数点后2位
        numberFormat.setMaximumFractionDigits(2);
        List<QuestionVo> result = new ArrayList<>();
        List<XhyFormField> fieldList = getFields(shId, formId, false);
        List<Long> hasOptionIds = fieldList.stream().filter(e -> FormFieldTypeEnum.hasOption(e.getParamType())).map(XhyFormField::getId).collect(Collectors.toList());
        //对所有的答案按题目进行分组
        Map<Long, List<FormFieldBo>> answerMap = allAnswers.stream().collect(Collectors.groupingBy(FormFieldBo::getId));
        for (XhyFormField field : fieldList) {
            //根据选项进行分组
            List<FormFieldBo> answers = answerMap.get(field.getId());
            QuestionVo questionVo = new QuestionVo();
            questionVo.setQuestionId(field.getId());
            questionVo.setQuestionTitle(field.getFieldName());
            FormFieldTypeEnum formFieldTypeEnum = FormFieldTypeEnum.getByCode(field.getParamType());
            if (formFieldTypeEnum != null) {
                questionVo.setQuestionType(formFieldTypeEnum.getDesc());
            }
            //子表单：递归统计引用表单的字段
            if (FormFieldTypeEnum.SUB_FORM.getCode().equals(field.getParamType()) && field.getRefForm() != null && field.getRefForm() > 0) {
                if (answers != null) {
                    questionVo.setAnswerCount(answers.size());
                }
                questionVo.setList(new ArrayList<>());
                List<XhyFormAnswer> subFormAnswers = getAnsByFormId(shId, field.getRefForm());
                questionVo.setSubQuestions(doAnswerStat(shId, field.getRefForm(), subFormAnswers, true));
                result.add(questionVo);
                continue;
            }
            Map<String, List<FormAnswerItem>> optionAnswersMap = new HashMap<>();
            if (answers != null) {
                questionVo.setAnswerCount(answers.size());
                //所有选择题型的答案
                List<FormAnswerItem> optionAnswers = new ArrayList<>();
                for (FormFieldBo answer : answers) {
                    if (hasOptionIds.contains(answer.getId()) && !answer.getAnswerItems().isEmpty()) {
                        optionAnswers.addAll(answer.getAnswerItems());
                    }
                }
                optionAnswersMap = optionAnswers.stream().filter(e -> CommonUtil.isNotBlank(e.getAnswer())).collect(Collectors.groupingBy(FormAnswerItem::getAnswer));
            }
            if (CollUtil.isNotEmpty(field.getOption())) {
                //统计带选项的
                Map<String, List<FormAnswerItem>> finalOptionAnswersMap = optionAnswersMap;
                List<QuestionnaireOptionsForExport> optionList = field.getOption().stream().map(e -> {
                    QuestionnaireOptionsForExport optionsForExport = new QuestionnaireOptionsForExport();
                    optionsForExport.setOption(e.getT());
                    optionsForExport.setSelectCount(finalOptionAnswersMap.getOrDefault(e.getT(), new ArrayList<>()).size());
                    optionsForExport.setPercentage(numberFormat.format((float) optionsForExport.getSelectCount() / (float) submitCount * 100));
                    return optionsForExport;
                }).collect(Collectors.toList());
                questionVo.setList(optionList);
            } else {
                //统计不带选项的，譬如填空题
                List<QuestionnaireOptionsForExport> options = new ArrayList<>();
                QuestionnaireOptionsForExport optionsForExport = new QuestionnaireOptionsForExport();
                optionsForExport.setOption("");
                optionsForExport.setSelectCount(questionVo.getAnswerCount());
                optionsForExport.setPercentage(numberFormat.format((float) questionVo.getAnswerCount() / (float) submitCount * 100));
                options.add(optionsForExport);
                questionVo.setList(options);
            }
            result.add(questionVo);
        }
        return result;
    }

    @Override
    public XhyFormAnswer getAnsByRecordIdLimitOne(Integer shId, Long formId, Long recordId) {
        // 实现已下沉到 FormQueryService（mapper-only + 字段只读支撑），此处保留对外方法做转发（#4049）
        return formQueryService.getAnsByRecordIdLimitOne(shId, formId, recordId);
    }

    @Override
    public Map<String, String> getFieldPropertyAnswer(List<FormFieldBo> answers) {
        List<Long> fieldIds = answers.stream().map(FormFieldBo::getId).collect(Collectors.toList());
        Map<Long, XhyFormField> fieldMap = getFieldByIds(fieldIds);
        return getFieldPropertyAnswer(answers, fieldMap);
    }

    @Override
    public Map<String, String> getFieldPropertyAnswer(List<FormFieldBo> answers, Map<Long, XhyFormField> fieldMap) {
        return answers.stream().collect(Collectors.toMap(e -> propertyKey(fieldMap, e), e -> propertyValue(fieldMap, e), (a, b) -> a));
    }

    private String propertyValue(Map<Long, XhyFormField> fieldMap, FormFieldBo answer) {
        XhyFormField field = fieldMap.get(answer.getId());
        if (FormFieldTypeEnum.REGION.getCode().equals(field.getParamType()) && StringUtils.isNotBlank(answer.getAnswer())) {
            return RegionCache.getCodeByFullName(answer.getAnswer());
        }
        return answer.getAnswer();
    }

    private String propertyKey(Map<Long, XhyFormField> fieldMap, FormFieldBo answer) {
        XhyFormField field = fieldMap.get(answer.getId());
        return field == null ? "" : StringUtils.isBlank(field.getFieldProperty()) ? field.getFieldName() : field.getFieldProperty();
    }

    @Override
    public void deleteAnswerByRecordIds(Integer shId, Long formId, List<Long> recordIds) {
        List<XhyFormAnswer> answerList = getAnsByRecordIds(shId, formId, recordIds);
        if (answerList.isEmpty()) {
            return;
        }
        //恢复选项计数
        recoverOptionCounter(answerList, formId);
        //删除答案
        answerList.forEach(e -> {
            e.setDeleted(true);
            e.setAnswers(null);
            e.setUpdateTime(new Date());
        });
        answerMapper.batchUpdateSelective(answerList);
    }

    @Override
    public Map<Long, XhyFormField> getFieldByIds(List<Long> fieldIds) {
        if (fieldIds.isEmpty()) {
            return new HashMap<>(0);
        }
        ZPExample example = new ZPExample(XhyFormField.class);
        example.or().andIn("id", fieldIds).andEqualTo("deleted", 0);
        return fieldMapper.selectByExample(example).stream().collect(Collectors.toMap(XhyFormField::getId, e -> e));
    }

    private Map<Long, XhyFormField> getFieldByIds(Integer shId, List<Long> fieldIds) {
        if (CollUtil.isEmpty(fieldIds) || shId == null) {
            return new HashMap<>(0);
        }
        // 管理端答案保存只接受登录租户内的字段定义，避免请求体字段 id 读取他租户字段
        ZPExample example = new ZPExample(XhyFormField.class);
        example.or().andIn("id", fieldIds).andEqualTo("shId", shId).andEqualTo("deleted", 0);
        return fieldMapper.selectByExample(example).stream().collect(Collectors.toMap(XhyFormField::getId, e -> e));
    }

    @EventListener(ChamberInitEvent.class)
    public void initGlobalFormConfig(ChamberInitEvent event) {
        Integer shId = event.getChamberBo().getId();
        XhyGlobalFormConfig formConfig = new XhyGlobalFormConfig();
        formConfig.setId(shId);
        formConfig.setCreateTime(new Date());
        formConfig.setInvoiceReceiverForm(initForm(shId, SubjectEnum.INVOICE_RECEIVER, 1));
        formConfig.setInvoiceCompanySpecialForm(initForm(shId, SubjectEnum.INVOICE_COMPANY_SPECIAL, 1));
        formConfig.setInvoiceCompanyNormalForm(initForm(shId, SubjectEnum.INVOICE_COMPANY_NORMAL, 1));
        formConfig.setInvoicePersonNormalForm(initForm(shId, SubjectEnum.INVOICE_PERSON_NORMAL, 1));
        formConfig.setUserBasicInfoForm(createForm(shId, 1, SubjectEnum.USER_IMPROVE_FORM.getDesc()));
        formConfig.setUserForm(createForm(shId, 1, SubjectEnum.PERSON_FIELD_FORM.getDesc()));
        formConfig.setCompanyForm(createForm(shId, 1, SubjectEnum.COMPANY_FIELD_FORM.getDesc()));
        formConfig.setUserPool(initForm(shId, SubjectEnum.PERSON_FIELD_FORM, 1));
        formConfig.setCompanyPool(initForm(shId, SubjectEnum.COMPANY_FIELD_FORM, 1));
        formConfig.setMemberPool(initForm(shId, SubjectEnum.MEMBER_FIELD_FORM, 1));
        formConfig.setExpertForm(initApplyForm(shId, 3, SubjectEnum.EXPERT_FIELD_FORM.getDesc()));
        // 产品库表单：产品名称/编号等 11 个初始化字段由 xhy_static_form_field(subject_type=46) 生成
        formConfig.setProductForm(initForm(shId, SubjectEnum.PRODUCT_LIB, 1));
        formConfig.setOfferForm(initApplyForm(shId, 4, "任职信息"));
        formConfig.setCompanyMemberForm(initApplyForm(shId, 2, "会员信息"));
        formConfig.setPersonalMemberForm(initApplyForm(shId, 1, "会员信息"));
        formConfig.setSettleApplyForm(initApplyForm(shId, 2, "入驻申请"));
        formConfig.setActivityDocForm(initForm(shId, SubjectEnum.ACTIVITY_DOC, 1));
        // 默认报名表单已下线，改走活动设置模板；列可空，新协会不再 initForm
        // 完善信息表单初始字段：姓名、手机号码（引用用户字段池，仅新建协会）
        initUserImproveFormFields(shId, formConfig.getUserBasicInfoForm(), formConfig.getUserPool());
        formConfigMapper.insertSelective(formConfig);
    }

    /**
     * 新建协会时，完善信息表单写入姓名、手机号码初始字段（引用 userPool）
     */
    private void initUserImproveFormFields(Integer shId, Long userBasicInfoForm, Long userPool) {
        List<String> properties = Arrays.asList(USERNAME.getFieldProperty(), MOBILE.getFieldProperty());
        Map<String, XhyFormField> poolFieldMap = listFieldsByProperties(shId, userPool, properties).stream().collect(Collectors.toMap(XhyFormField::getFieldProperty, Function.identity(), (a, b) -> a));
        List<XhyFormField> fields = new ArrayList<>(properties.size());
        int sortOrder = 1;
        Date now = new Date();
        for (String property : properties) {
            XhyFormField poolField = poolFieldMap.get(property);
            if (poolField == null) {
                continue;
            }
            XhyFormField field = new XhyFormField();
            BeanUtils.copyProperties(poolField, field);
            field.setId(SequenceUtils.getLongSequence());
            field.setFormId(userBasicInfoForm);
            field.setPageId(0L);
            field.setRefId(poolField.getId());
            field.setRequired(true);
            field.setOnShow(1);
            field.setEditable(true);
            field.setFixed(false);
            field.setSortOrder(sortOrder++);
            field.setCreateTime(now);
            field.setUpdateTime(now);
            fields.add(field);
        }
        batchInsertField(fields);
    }

    @Override
    public Object getImproveFieldConfig(Integer shId) {
        String key = Constants.IMPROVE_FIELD_CONFIG + shId;
        if (redisUtil.hasKey(key)) {
            return redisUtil.get(key);
        }
        XhyGlobalFormConfig formConfig = formConfigMapper.selectByPrimaryKey(shId);
        ZPExample example = new ZPExample(XhyFormField.class);
        example.and().andEqualTo("shId", shId).andEqualTo("formId", formConfig.getUserPool()).andIn("fieldProperty", improveFields);
        List<XhyFormField> fields = fieldMapper.selectByExample(example);
        Map<String, Integer> map = fields.stream().collect(Collectors.toMap(XhyFormField::getFieldProperty, e -> e.getRequired() ? 1 : 0));
        redisUtil.set(key, map, 5 * 60);
        return map;
    }

    @Override
    public XhyGlobalFormConfig getGlobalFormConfig(Integer shId) {
        // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
        return formQueryService.getGlobalFormConfig(shId);
    }

    @Override
    public XhyFormField getFieldByProperty(Integer shId, Long formId, String fieldProperty) {
        // 实现已下沉到 FormQueryService（mapper-only），此处保留对外方法做转发（#4049）
        return formQueryService.getFieldByProperty(shId, formId, fieldProperty);
    }

    @Override
    public List<XhyFormField> listFieldsByProperties(Integer shId, Long formId, Collection<String> fieldProperties) {
        if (CollUtil.isEmpty(fieldProperties)) {
            return Collections.emptyList();
        }
        ZPExample example = new ZPExample(XhyFormField.class);
        example.and().andEqualTo("shId", shId).andEqualTo("formId", formId).andIn("fieldProperty", fieldProperties).andEqualTo("deleted", 0);
        return fieldMapper.selectByExample(example);
    }

    @Override
    public List<FormPageBo> getPagesWithAnswer(Integer shId, Long formId, Long recordId, boolean onlyShow) {
        //兼容小程序5.0以下，联络人表单
        XhyGlobalFormConfig formConfig = getGlobalFormConfig(shId);
        if (Objects.equals(formConfig.getContactForm(), formId)) {
            BizFormRecordIdComposite composite = BizFormRecordIdComposite.builder().shId(shId).formId(formConfig.getCompanyMemberForm()).contactIds(Collections.singletonList(recordId)).pageFlag(SubjectEnum.CONTACT_FIELD_FORM).build();
            return getBizFormAnswers(composite);
        }
        return getPagesWithAnswer(shId, formId, recordId, onlyShow, false);
    }

    @Override
    public List<FormPageBo> getPagesWithAnswer(Integer shId, Long formId, Long recordId, boolean onlyShow, boolean isApply) {
        List<XhyFormPage> pageList = getPageListWithDefault(shId, formId);
        Map<Long, List<XhyFormAnswer>> ansMap = getAnsByRecordId(shId, formId, recordId);
        Map<Long, List<XhyFormField>> pageFieldMap = dealPageFieldMap(shId, formId, onlyShow, isApply);
        return pageList.stream().map(e -> {
            FormPageBo pageBo = new FormPageBo();
            BeanUtils.copyProperties(e, pageBo);
            setPageField(pageBo, ansMap, pageFieldMap);
            return pageBo;
        }).collect(Collectors.toList());
    }

    @Override
    public List<FormPageBo> getPagesWithAnswer(Integer shId, Long formId, List<Long> recordIds, boolean onlyShow, boolean isApply) {
        List<XhyFormPage> pageList = getPageListWithDefault(shId, formId);
        Map<Long, List<XhyFormAnswer>> ansMap = getAnsByRecordIds(shId, formId, recordIds).stream().collect(Collectors.groupingBy(XhyFormAnswer::getPageId));
        Map<Long, List<XhyFormField>> pageFieldMap = dealPageFieldMap(shId, formId, onlyShow, isApply);
        return pageList.stream().map(e -> {
            FormPageBo pageBo = new FormPageBo();
            BeanUtils.copyProperties(e, pageBo);
            setPageField(pageBo, ansMap, pageFieldMap);
            return pageBo;
        }).collect(Collectors.toList());
    }

    private Map<Long, List<XhyFormField>> dealPageFieldMap(Integer shId, Long formId, boolean onlyShow, boolean isApply) {
        List<XhyFormField> fields = getFields(shId, formId, onlyShow);
        if (isApply) {
            //如果是申请表单
            List<XhyApplyField> applyFields = getApplyFields(formId);
            List<Long> applyFieldIds = applyFields.stream().map(XhyApplyField::getId).collect(Collectors.toList());
            fields.removeIf(e -> !applyFieldIds.contains(e.getId()));
            Map<Long, XhyApplyField> applyFieldMap = applyFields.stream().collect(Collectors.toMap(XhyApplyField::getId, e -> e));
            fields.forEach(e -> {
                BeanUtils.copyProperties(applyFieldMap.get(e.getId()), e);
            });
        }
        return fields.stream().collect(Collectors.groupingBy(XhyFormField::getPageId));
    }

    private List<XhyFormPage> getPageListWithDefault(Integer shId, Long formId) {
        List<XhyFormPage> pageList = getPageList(shId, formId);
        if (pageList.isEmpty()) {
            XhyFormPage defaultPage = new XhyFormPage();
            defaultPage.setId(0L);
            defaultPage.setFlag(-1);
            defaultPage.setMultiAble(false);
            defaultPage.setPageName("表单信息");
            defaultPage.setSortOrder(1);
            defaultPage.setFormId(formId);
            defaultPage.setShId(shId);
            pageList.add(defaultPage);
        }
        return pageList;
    }

    @Override
    public List<XhyFormField> getChosenAbleFields(Integer shId, Long formId, Long pageId) {
        //获取当前页可以引用的字段
        //查询页的信息
        XhyFormPage formPage = getPageById(pageId);
        AssertUtils.error(formPage == null, "未找到该页信息！");
        if (formPage.getFlag() == -1) {
            return null;
        }
        XhyGlobalFormConfig formConfig = getGlobalFormConfig(shId);
        List<XhyFormField> exist = getPageFields(shId, formId, pageId);
        Set<String> existFlags = exist.stream().map(XhyFormField::getAnswerMapKey).collect(Collectors.toSet());
        //专家字段有点特殊，没有字段池，此时需要从专家的默认字段取
        if (formPage.getFlag() == SubjectEnum.EXPERT_FIELD_FORM.getSubjectType()) {
            List<XhyStaticFormField> staticField = getStaticField(SubjectEnum.EXPERT_FIELD_FORM);
            return staticField.stream().map(e -> {
                XhyFormField field = new XhyFormField();
                BeanUtils.copyProperties(e, field);
                field.setFixed(false);
                field.setIsRef(false);
                return field;
            }).filter(e -> !existFlags.contains(e.getAnswerMapKey())).collect(Collectors.toList());
        }
        //其他类型的默认页从对应的字段池取
        // 申报人员/申报单位分页（29/30）在池映射表里没有登记，直接取会员字段池：
        // 申报表单里的「会员信息字段」（如会员证号码）要按会员表单答案带出
        int pageFlag = formPage.getFlag();
        Long refForm;
        if (pageFlag == SubjectEnum.DECLARE_PERSON_FORM.getSubjectType() || pageFlag == SubjectEnum.DECLARE_COMPANY_FORM.getSubjectType()) {
            refForm = formConfig.getMemberPool();
            // 租户未初始化会员表单时会员池为空，此时没有可引用字段：直接返回空候选，避免用 null formId 查询报错
            if (refForm == null) {
                return Collections.emptyList();
            }
        } else {
            refForm = formConfig.refForm(pageFlag);
        }
        List<XhyFormField> fieldList = getFields(shId, refForm, false);
        fieldList.removeIf(e -> existFlags.contains(e.getAnswerMapKey()));
        removeOfferExpireTimeField(formConfig, formId, fieldList);
        fieldList.forEach(e -> e.setFixed(false));
        return fieldList;
    }

    private void removeOfferExpireTimeField(XhyGlobalFormConfig formConfig, Long formId, List<XhyFormField> fieldList) {
        if (!Objects.equals(formConfig.getOfferForm(), formId)) {
            return;
        }
        fieldList.removeIf(e -> Objects.equals(EXPIRE_TIME.getFieldProperty(), e.getFieldProperty()));
    }

    @Override
    public String exportFormDocByTemplate(FormDocExportDto docExportDto) {
        List<FormPageBo> formPages = docExportDto.getFormPages();
        //获取表单及答案
        if (formPages == null) {
            formPages = new ArrayList<>();
        }
        if (docExportDto.getRecordId() != null) {
            List<FormPageBo> formPageBos = dealDocPageByRecordId(docExportDto.getShId(), docExportDto.getFormId(), docExportDto.getRecordId());
            formPages.addAll(formPageBos);
        }
        AssertUtils.error(CollUtil.isEmpty(formPages), "未找到该记录信息！");
        AssertUtils.error(StringUtils.isBlank(docExportDto.getDocTemplate()), "生成失败，无找到模板！");
        if (Boolean.TRUE.equals(docExportDto.getValidateFieldAliases())) {
            validateTemplateAliases(formPages, docExportDto.getDocTemplate());
        }
        //获取导出类型 默认word
        ExportTypeEnum exportTypeEnum = ExportTypeEnum.getByKey(docExportDto.getExportType());
        if (exportTypeEnum == null) {
            exportTypeEnum = ExportTypeEnum.WORD;
        }
        Map<String, String> extInfo = new HashMap<>();
        extInfo.put("finishCompany", docExportDto.getFinishCompany());
        extInfo.put("finishUser", docExportDto.getFinishUser());
        extInfo.put("declare", docExportDto.getDeclare());
        return fillFieldVarAndGenDocx(docExportDto.getShId(), formPages, UUIDGen.getUUID(), docExportDto.getDocTemplate(), exportTypeEnum, extInfo);
    }

    @Override
    public String exportFormDoc(Integer shId, Long formId, Long recordId) {
        List<FormPageBo> pageBos = dealDocPageByRecordId(shId, formId, recordId);
        return exportFormDoc(shId, formId, pageBos);
    }

    private List<FormPageBo> dealDocPageByRecordId(Integer shId, Long formId, Long recordId) {
        List<FormPageBo> pageBos = getPagesWithAnswer(shId, formId, recordId, false);
        List<FormFieldBo> subFormFields = pageBos.stream().flatMap(e -> e.getPageFieldAnswers().stream()).flatMap(e -> e.getFields().stream()).filter(e -> e.getRefForm() > 0).collect(Collectors.toList());
        subFormFields.forEach(e -> {
            Map<Long, List<XhyFormAnswer>> map = getAnsByRecordId(shId, e.getRefForm(), recordId);
            List<PageFieldBo> fieldBos = map.values().stream().flatMap(Collection::stream).map(XhyFormAnswer::toPageFieldAnswerBo).collect(Collectors.toList());
            e.setSubFieldAnswers(fieldBos);
        });
        return pageBos;
    }

    @Override
    public String exportFormDoc(Integer shId, Long formId, List<FormPageBo> formPages) {
        XhyForm form = getForm(formId);
        AssertUtils.error(form == null, "未找到该表单信息！");
        String docTemplate = form.getDocTemplate();
        AssertUtils.error(StringUtils.isBlank(docTemplate), "生成失败，无找到模板！");
        //填充page属性，不确定前端是否传了必要的字段
        fillDocPageBos(shId, formId, formPages);
        return fillFieldVarAndGenDocx(shId, formPages, UUIDGen.getUUID(), docTemplate, ExportTypeEnum.WORD, new HashMap<>(0));
    }

    @Override
    public void validateDocTemplateAliases(List<FormPageBo> pages, String mainTemplate) {
        // 复用导出前的同一套校验：模板里同一别名落到多个字段时，导出会对不上号
        validateTemplateAliases(pages == null ? Collections.emptyList() : pages, mainTemplate);
    }

    @Override
    public void validateDocTemplatePlaceholders(List<FormPageBo> pages, String mainTemplate) {
        if (StringUtils.isBlank(mainTemplate)) {
            return;
        }
        // 已知集合 = 这些页签上字段的 id / 旧 id、页 id（可重复页与公式用的就是页 id），外加子表单内部的字段
        Set<Long> knownIds = collectDocTemplateKnownIds(pages);
        byte[] fileBytes = cosClientUtils.getFileBytesFromUrl(mainTemplate);
        AssertUtils.error(fileBytes == null || fileBytes.length == 0, "模板文件下载失败或文件为空！");
        Set<Long> usedIds;
        try {
            usedIds = FormTemplateCopyUtils.collectTemplatePlaceholderIds(fileBytes);
        } catch (Exception exception) {
            throw new ValidateException("模板字段校验失败，请检查模板文件", exception);
        }
        usedIds.removeAll(knownIds);
        if (!usedIds.isEmpty()) {
            throw new ValidateException("模板里的占位符找不到对应字段：" + usedIds.stream().map(String::valueOf).collect(Collectors.joining("、")) + "。请确认模板与该专家类型的资料字段一致后重新上传");
        }
    }

    /**
     * 模板占位符能对上的 id 集合：页 id + 页签上字段的 id / 旧 id，外加子表单内部的字段 id / 旧 id。
     * <p>
     * 子表单的字段挂在另一张表单（refForm）上，父表单的页签里只有「子表单」这一个字段本身；
     * 但模板的循环表格行内写的就是子表单字段的 id，导出时按行回填（dealSubFormData），
     * 所以这些 id 同样是合法占位符。不补进来会把配置了子表单字段的模板误判成「占位符找不到对应字段」。
     */
    private Set<Long> collectDocTemplateKnownIds(List<FormPageBo> pages) {
        Set<Long> knownIds = new HashSet<>();
        if (CollUtil.isEmpty(pages)) {
            return knownIds;
        }
        Integer shId = null;
        // 先收集页签上子表单字段的 refForm，页签遍历完再统一展开，避免边遍历边查库
        Set<Long> subFormIds = new LinkedHashSet<>();
        for (FormPageBo page : pages) {
            if (page.getId() != null) {
                knownIds.add(page.getId());
            }
            if (shId == null) {
                shId = page.getShId();
            }
            if (CollUtil.isEmpty(page.getPageFieldAnswers())) {
                continue;
            }
            for (PageFieldBo row : page.getPageFieldAnswers()) {
                if (row == null || CollUtil.isEmpty(row.getFields())) {
                    continue;
                }
                for (FormFieldBo field : row.getFields()) {
                    if (field.getId() != null) {
                        knownIds.add(field.getId());
                    }
                    if (field.getOldId() != null && field.getOldId() > 0) {
                        knownIds.add(field.getOldId());
                    }
                    if (field.getRefForm() != null && field.getRefForm() > 0) {
                        subFormIds.add(field.getRefForm());
                    }
                }
            }
        }
        if (shId == null || subFormIds.isEmpty()) {
            return knownIds;
        }
        // 子表单理论上不能再套子表单，visited 兜住历史脏数据，防止 refForm 成环时无限递归
        Set<Long> visited = new HashSet<>();
        Deque<Long> pending = new ArrayDeque<>(subFormIds);
        while (!pending.isEmpty()) {
            Long formId = pending.poll();
            if (formId == null || !visited.add(formId)) {
                continue;
            }
            List<XhyFormField> fields = getFields(shId, formId, false);
            if (CollUtil.isEmpty(fields)) {
                continue;
            }
            for (XhyFormField field : fields) {
                if (field.getId() != null) {
                    knownIds.add(field.getId());
                }
                if (field.getOldId() != null && field.getOldId() > 0) {
                    knownIds.add(field.getOldId());
                }
                if (field.getRefForm() != null && field.getRefForm() > 0) {
                    pending.add(field.getRefForm());
                }
            }
        }
        return knownIds;
    }

    private void validateTemplateAliases(List<FormPageBo> pages, String mainTemplate) {
        Map<Long, Long> conflicts = FormTemplateCopyUtils.getAmbiguousAliases(pages);
        if (conflicts.isEmpty()) {
            return;
        }
        Set<String> templates = pages.stream().map(FormPageBo::getDocTemplate).filter(StringUtils::isNotBlank).collect(Collectors.toSet());
        templates.add(mainTemplate);
        for (String template : templates) {
            try {
                byte[] bytes = cosClientUtils.getFileBytesFromUrl(template);
                FormTemplateCopyUtils.replaceTemplatePlaceholdersInDocx(bytes, conflicts, Collections.emptyMap());
            } catch (BizException exception) {
                throw exception;
            } catch (Exception exception) {
                throw new ValidateException("模板字段校验失败，请检查模板文件", exception);
            }
        }
    }

    @Override
    public void fillDocPageBos(Integer shId, Long formId, List<FormPageBo> formPages) {
        // 填充page属性，不确定前端是否传了必要的字段
        List<XhyFormPage> pageList = getPageList(shId, formId);
        Map<Long, XhyFormPage> pageMap = pageList.stream().collect(Collectors.toMap(XhyFormPage::getId, e -> e));
        formPages.forEach(e -> {
            e.setFormId(formId);
            if (pageMap.containsKey(e.getId())) {
                XhyFormPage formPage = pageMap.get(e.getId());
                e.setDocTemplate(formPage.getDocTemplate());
                e.setMultiAble(formPage.getMultiAble());
                e.setFlag(formPage.getFlag());
            }
        });
    }

    @Override
    public String exportFormDoc(Integer shId, Long formId, List<FormFieldBo> answers, String fileName) {
        XhyForm form = getForm(formId);
        AssertUtils.error(form == null, "未找到表单信息！");
        String docTemplate = form.getDocTemplate();
        AssertUtils.error(StringUtils.isBlank(docTemplate), "生成失败，未找到模板！");
        //将数据转换成formPage格式
        List<XhyFormPage> pageList = getPageList(shId, formId);
        Map<Long, List<FormFieldBo>> pageFieldMap = answers.stream().collect(Collectors.groupingBy(FormFieldBo::getPageId));
        List<FormPageBo> pageBoList = pageList.stream().map(e -> {
            List<FormFieldBo> fieldBos = pageFieldMap.getOrDefault(e.getId(), new ArrayList<>(0));
            FormPageBo pageBo = new FormPageBo();
            BeanUtils.copyProperties(e, pageBo);
            List<PageFieldBo> pageFieldBos = fieldBos.stream().collect(Collectors.groupingBy(FormFieldBo::getIdx)).values().stream().map(formFieldBos -> {
                PageFieldBo answerBo = new PageFieldBo();
                answerBo.setFields(formFieldBos);
                return answerBo;
            }).collect(Collectors.toList());
            pageBo.setPageFieldAnswers(pageFieldBos);
            return pageBo;
        }).collect(Collectors.toList());
        return fillFieldVarAndGenDocx(shId, pageBoList, fileName, docTemplate, ExportTypeEnum.WORD, new HashMap<>(0));
    }

    private String fillFieldVarAndGenDocx(Integer shId, List<FormPageBo> allPageList, String fileName, String docTemplate, ExportTypeEnum exportType, Map<String, String> extInfo) {
        //允许传入不同form的page 首先根据formId分类
        Map<Long, List<FormPageBo>> formPagesMap = allPageList.stream().collect(Collectors.groupingBy(FormPageBo::getFormId));
        ConfigureBuilder builder = Configure.builder();
        //存放所有的字段
        List<XhyFormField> allFields = new ArrayList<>();
        //遍历每个表单的page 构造dataMap
        Map<String, Object> dataMap = new HashMap<>();
        for (Map.Entry<Long, List<FormPageBo>> entry : formPagesMap.entrySet()) {
            Long formId = entry.getKey();
            List<FormPageBo> formPages = entry.getValue();
            //处理tab页的数据
            for (FormPageBo formPage : formPages) {
                List<PageFieldBo> pageFieldAnswers = formPage.getPageFieldAnswers();
                if (CollUtil.isEmpty(pageFieldAnswers) || !formPage.safeMultiAble()) {
                    continue;
                }
                dealMultiPageData(dataMap, builder, formPage);
            }
            //处理字段数据
            List<FormFieldBo> fieldAnswers = formPages.stream().flatMap(e -> e.getPageFieldAnswers().stream()).flatMap(e -> e.getFields().stream()).collect(Collectors.toList());
            //获取所有需要展示的字段
            List<XhyFormField> fields = getFields(shId, formId, false);
            allFields.addAll(fields);
            //初始化填充数据
            dealDocxDataMap(dataMap, fields, fieldAnswers, builder);
        }
        ChamberBo chamber = chamberService.getById(shId);
        dataMap.put("chamberName", chamber.getName());
        dataMap.putAll(extInfo);
        ByteArrayOutputStream bos = null;
        InputStream inputStream = null;
        try {
            bos = new ByteArrayOutputStream();
            //获取模板
            byte[] fileBytes = cosClientUtils.getFileBytesFromUrl(docTemplate);
            inputStream = new ByteArrayInputStream(fileBytes);
            //渲染模板数据
            XWPFTemplate.compile(inputStream, builder.build()).render(dataMap, bos);
            //尝试渲染合并tab页配置的子模版
            //替换主模版中的占位符
            byte[] mergeFileBytes = replaceSubDocPlaceholder(allPageList, bos, allFields);
            //根据导出文件类型 转换文件
            byte[] finalBytes = convertFile(mergeFileBytes, exportType);
            return cosClientUtils.uploadFile(finalBytes, shId, fileName, exportType.getCosFilePath(), exportType.getFileSuffix());
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new ValidateException("文件生成失败，请联系系统管理员！", e);
        } finally {
            IoUtil.close(bos);
            IoUtil.close(inputStream);
        }
    }

    /**
     * 根据导出文件类型 转换文件
     */
    private byte[] convertFile(byte[] bytes, ExportTypeEnum exportType) {
        switch (exportType) {
        case PDF: 
            return PdfUtils.wordToPdf(bytes, true);
        case WORD: 
        default: 
            return bytes;
        }
    }

    /**
     * 处理生成docx文档所需要的dataMap数据
     * @param dataMap 结果数据
     * @param fields 所有需要展示的字段
     * @param fieldAnswers 字段答案集合
     */
    private void dealDocxDataMap(Map<String, Object> dataMap, List<XhyFormField> fields, List<FormFieldBo> fieldAnswers, ConfigureBuilder builder) {
        //<id, answer>集合 筛选id，answer都不为空的元素 ，如page中存在多条数据 取第一条
        Map<Long, FormFieldBo> fieldAnsMap = fieldAnswers.stream().filter(e -> e.getAnswer() != null && e.getId() != null).collect(Collectors.toMap(FormFieldBo::getId, e -> e, (a, b) -> a));
        for (XhyFormField field : fields) {
            //处理子表单数据
            if (field.getRefForm() > 0) {
                dealSubFormData(dataMap, field, builder, fieldAnsMap);
                continue;
            }
            //根据字段id获取对应的answer
            FormFieldBo fieldBo = fieldAnsMap.get(field.getId());
            //如果没取到再用refId取一下
            if (fieldBo == null) {
                fieldBo = fieldAnsMap.get(field.getRefId());
            }
            String answer = fieldBo != null ? FormDateUtils.displayAnswer(fieldBo.lineSeparatorAnswer(), fieldBo.getParamType(), fieldBo.getFormParamLimit()) : null;
            //如果answer为空直接到下一个字段
            if (StringUtils.isBlank(answer)) {
                continue;
            }
            String tagName = field.getOldId() > 0 ? field.getOldId().toString() : field.getId().toString();
            dataMap.put(tagName, answer);
            //兼容代码
            if (tagName.equals(field.getOldId().toString())) {
                dataMap.put(field.getId().toString(), answer);
            }
            //根据字段类型特殊处理
            dealFieldData(field.getId().toString(), field.getParamType(), dataMap, answer, tagName, builder);
        }
    }

    /**
     * 根据字段类型特殊处理
     */
    private void dealFieldData(String fieldId, String paramType, Map<String, Object> dataMap, String answer, @Nullable String tagName, @Nullable ConfigureBuilder builder) {
        //根据字段类型特殊处理
        if (FormFieldTypeEnum.FULL_INPUT.getCode().equals(paramType)) {
            HtmlRenderPolicy htmlRenderPolicy = new HtmlRenderPolicy();
            String content = COSClientUtils.getContentByUrl(answer);
            content = RichTextHtmlUtils.stripImagesIfTotalSizeExceeds(content, cosClientUtils);
            dataMap.put(tagName, content);
            dataMap.put(fieldId, content);
            if (builder != null) {
                builder.bind(fieldId, htmlRenderPolicy);
                if (tagName != null) {
                    builder.bind(tagName, htmlRenderPolicy);
                }
            }
        } else if (FormFieldTypeEnum.IMG_UPLOAD.getCode().equals(paramType) || FormFieldTypeEnum.HAND_SIGN.getCode().equals(paramType)) {
            ByteArrayPictureRenderData pictureRenderData = dealPicData(answer);
            dataMap.put(fieldId, pictureRenderData);
            if (tagName != null) {
                dataMap.put(tagName, pictureRenderData);
            }
        } else if (FormFieldTypeEnum.MULTI_UPLOAD.getCode().equals(paramType)) {
            List<Map<String, Object>> pictureRenderDataList = new ArrayList<>();
            for (String ans : answer.split(System.lineSeparator())) {
                ByteArrayPictureRenderData pictureRenderData = dealPicData(ans);
                Map<String, Object> sectionMap = new HashMap<>();
                sectionMap.put(tagName, pictureRenderData);
                sectionMap.put(fieldId, pictureRenderData);
                pictureRenderDataList.add(sectionMap);
            }
            dataMap.put(fieldId, pictureRenderDataList);
            if (tagName != null) {
                dataMap.put(tagName, pictureRenderDataList);
            }
        }
    }

    /**
     * 处理图片数据
     */
    private ByteArrayPictureRenderData dealPicData(String answer) {
        ByteArrayPictureRenderData pictureRenderData;
        byte[] imgBytes = cosClientUtils.getFileBytesFromUrl(answer);
        String ext = COSClientUtils.getExtBySrcBytes(imgBytes);
        //不支持渲染webp格式，需要转成jpg
        if (Constants.IMG_EXT_WEBP.equals(ext)) {
            imgBytes = WebpUtil.webp2Jpg(imgBytes, "jpg");
        }
        // 2. 按比例缩放
        PictureStyle pictureStyle = new PictureStyle();
        pictureStyle.setScalePattern(WidthScalePattern.FIT);
        if (answer.split("\\?")[0].endsWith(".jpg")) {
            pictureRenderData = new ByteArrayPictureRenderData(imgBytes, PictureType.JPEG);
        } else {
            pictureRenderData = new ByteArrayPictureRenderData(imgBytes);
        }
        pictureRenderData.setPictureStyle(pictureStyle);
        pictureRenderData.setAltMeta("{{图片无法展示}}");
        return pictureRenderData;
    }

    private byte[] replaceSubDocPlaceholder(List<FormPageBo> formPages, ByteArrayOutputStream bos, List<XhyFormField> fields) throws Exception {
        Map<String, File> fileMap = new HashMap<>();
        //根据page划分字段
        Map<Long, List<XhyFormField>> pageFiledsMap = fields.stream().collect(Collectors.groupingBy(XhyFormField::getPageId));
        //遍历有子模版的page
        for (FormPageBo formPage : formPages) {
            if (formPage.safeMultiAble() && StringUtils.isNotBlank(formPage.getDocTemplate())) {
                //渲染子模版（Configure 需在多行答案间复用并交给 XWPFTemplate.compile，否则 FULL_INPUT 等 HtmlRenderPolicy 不会生效）
                List<Map<String, Object>> subData = new ArrayList<>();
                //获取page需要处理的字段
                List<XhyFormField> pageFields = pageFiledsMap.get(formPage.getId());
                ConfigureBuilder subConfigureBuilder = Configure.builder();
                //一个page可能存在多页答案（字段相同） 遍历每页答案
                for (PageFieldBo pageFieldBo : formPage.getPageFieldAnswers()) {
                    Map<String, Object> dataMap = new HashMap<>();
                    dealDocxDataMap(dataMap, pageFields, pageFieldBo.getFields(), subConfigureBuilder);
                    subData.add(dataMap);
                }
                SubTemplateData templateData = new SubTemplateData(formPage.getDocTemplate(), subData, subConfigureBuilder.build());
                File subFile = DocxMergeUtil.mergeSubDocx(templateData, cosClientUtils);
                fileMap.put(formPage.getId().toString(), subFile);
            }
        }
        return DocxMergeUtil.insertDocxAtPlaceholders(bos.toByteArray(), fileMap);
    }

    @Override
    public void uploadDocTemplate(Long formId, String docTemplate) {
        // 非空时校验模板格式必须为 docx（基于文件内容 magic bytes，非简单后缀判断）
        if (StringUtils.isNotBlank(docTemplate)) {
            byte[] fileBytes = cosClientUtils.getFileBytesFromUrl(docTemplate);
            AssertUtils.error(fileBytes == null || fileBytes.length == 0, "模板文件下载失败或文件为空！");
            String actualExt = Base64FileUtils.getExtByFileHeader(fileBytes);
            AssertUtils.error(!".docx".equalsIgnoreCase(actualExt), "模板格式错误，仅支持 docx 格式文件！");
        }
        XhyForm form = new XhyForm();
        form.setId(formId);
        form.setDocTemplate(docTemplate);
        formMapper.updateByPrimaryKeySelective(form);
    }

    @Override
    public String getDocTemplate(Long formId) {
        XhyForm form = getForm(formId);
        AssertUtils.error(form == null, "未找到表单信息！");
        return form.getDocTemplate();
    }

    @Override
    public List<FormPageBo> getApplyPageFields(Integer shId, Long formId, boolean showAllPage) {
        List<XhyApplyField> applyFields = getApplyFields(formId);
        Map<Long, XhyApplyField> applyFieldMap = applyFields.stream().collect(Collectors.toMap(XhyApplyField::getId, Function.identity()));
        Map<Long, XhyFormField> fieldMap = getFieldByIds(new ArrayList<>(applyFieldMap.keySet()));
        Map<Long, List<XhyFormField>> pageFieldMap = fieldMap.values().stream().peek(e -> BeanUtils.copyProperties(applyFieldMap.get(e.getId()), e)).collect(Collectors.groupingBy(XhyFormField::getPageId));
        List<XhyFormPage> pageList = getPageList(shId, formId);
        return pageList.stream().filter(e -> showAllPage || pageFieldMap.containsKey(e.getId())).map(e -> {
            FormPageBo pageBo = new FormPageBo();
            BeanUtils.copyProperties(e, pageBo);
            List<FormFieldBo> fieldList = pageFieldMap.getOrDefault(e.getId(), new ArrayList<>()).stream().map(f -> {
                FormFieldBo formFieldBo = f.trans2Bo();
                formFieldBo.setEditable(true);
                return formFieldBo;
            }).sorted(Comparator.comparing(FormFieldBo::getSortOrder)).collect(Collectors.toList());
            PageFieldBo pageFieldBo = new PageFieldBo();
            pageFieldBo.setIdx(1);
            pageFieldBo.setFields(fieldList);
            pageBo.setPageFieldAnswers(Collections.singletonList(pageFieldBo));
            return pageBo;
        }).collect(Collectors.toList());
    }

    @Override
    public List<XhyApplyField> getApplyFields(Long formId) {
        ZPExample example = new ZPExample(XhyApplyField.class);
        example.and().andEqualTo("formId", formId).andEqualTo("deleted", 0);
        return applyFieldMapper.selectByExample(example);
    }

    @Override
    public void updateApplyFieldName(Long fieldId, String fieldName) {
        XhyApplyField applyField = new XhyApplyField();
        applyField.setId(fieldId);
        applyField.setFieldName(fieldName);
        applyFieldMapper.updateByPrimaryKeySelective(applyField);
    }

    @Override
    public void updateApplyFieldRequired(Long fieldId, Boolean required) {
        XhyApplyField applyField = new XhyApplyField();
        applyField.setId(fieldId);
        applyField.setRequired(required);
        applyFieldMapper.updateByPrimaryKeySelective(applyField);
    }

    @Override
    public void deleteApplyField(Long fieldId) {
        applyFieldMapper.logicDeleteById(fieldId);
    }

    @Override
    public List<XhyFormField> getChosenAbleApplyFields(Integer shId, Long formId, Long pageId) {
        List<XhyFormField> pageFields = getPageFields(shId, formId, pageId);
        List<XhyApplyField> applyFields = getApplyFields(formId);
        Set<Long> existIds = applyFields.stream().map(XhyApplyField::getId).collect(Collectors.toSet());
        pageFields.removeIf(e -> existIds.contains(e.getId()) || e.getOnShow() == 0);
        return pageFields;
    }

    @Override
    public List<FormPageBo> getApplyAnswers(Integer shId, Long formId, Long recordId) {
        List<XhyFormPage> pageList = getPageList(shId, formId);
        List<XhyFormAnswer> answerList = getAnsByRecordId(formId, recordId);
        List<XhyApplyField> applyFields = getApplyFields(formId);
        Map<Long, Boolean> fieldRequiredMap = applyFields.stream().collect(Collectors.toMap(XhyApplyField::getId, XhyApplyField::getRequired));
        Map<Long, XhyFormField> fieldMap = getFieldByIds(new ArrayList<>(fieldRequiredMap.keySet()));
        fieldMap.values().forEach(e -> {
            e.setRequired(fieldRequiredMap.getOrDefault(e.getId(), false));
            e.setEditable(true);
        });
        answerList.forEach(e -> e.trans2Answers(new ArrayList<>(fieldMap.values())));
        Map<Long, List<XhyFormAnswer>> pageMap = answerList.stream().collect(Collectors.groupingBy(XhyFormAnswer::getPageId));
        return pageList.stream().filter(e -> pageMap.containsKey(e.getId())).map(e -> {
            FormPageBo pageBo = new FormPageBo();
            BeanUtils.copyProperties(e, pageBo);
            List<XhyFormAnswer> formAnswers = pageMap.get(e.getId());
            pageBo.setPageFieldAnswers(formAnswers.stream().map(XhyFormAnswer::toPageFieldAnswerBo).collect(Collectors.toList()));
            return pageBo;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void upsertSingleFieldAnswerByAnsId(SingleFieldAnswer answers) {
        answerMapper.upsertSingleFieldAnswerById(answers.getAnswerId(), answers.getFieldId(), JsonUtils.objectToJson(answers.getAnswers()));
        XhyFormField formField = getFieldById(answers.getFieldId());
        if (formField.getParamType().equals(FormFieldTypeEnum.INPUT_NUM.getCode())) {
            updateStatAns(formField, answers);
        }
    }

    @Override
    public void deleteAnswerById(Long answerId) {
        answerMapper.logicDeleteById(answerId);
    }

    @Override
    public List<FormPageBo> getMemberPagesWithAnswer(Integer shId, Long recordId, Integer memberType, boolean onlyShow) {
        XhyGlobalFormConfig formConfig = getGlobalFormConfig(shId);
        Long formId = formConfig.memberForm(memberType);
        BizFormRecordIdComposite composite = BizFormRecordIdComposite.builder().shId(shId).formId(formId).recordId(recordId).memberId(recordId).pageFlag(SubjectEnum.MEMBER_FIELD_FORM).build();
        return getBizFormAnswers(composite);
    }

    @Override
    public List<FormPageBo> getUserPagesWithAnswer(Integer shId, Long recordId, boolean onlyShow) {
        XhyGlobalFormConfig formConfig = getGlobalFormConfig(shId);
        return getPagesWithAnswer(shId, formConfig.getUserForm(), recordId, onlyShow);
    }

    @Override
    public List<FormPageBo> getCompanyPagesWithAnswer(Integer shId, Long recordId, boolean onlyShow) {
        XhyGlobalFormConfig formConfig = getGlobalFormConfig(shId);
        return getPagesWithAnswer(shId, formConfig.getCompanyForm(), recordId, onlyShow);
    }

    @Override
    public void updateOnshow(Long id, Integer onShow) {
        fieldMapper.updateById(id, "on_show", onShow);
    }

    @Override
    public void updateEditable(Long id, Boolean editable) {
        XhyFormField formField = fieldMapper.selectByPrimaryKey(id);
        AssertUtils.error(formField == null, "未找到该字段信息！");
        if (StaticFieldPool.userEditForbidden(formField.getFieldProperty()) && editable) {
            throw new ValidateException("该字段无法开启用户可编辑！");
        }
        formField.setEditable(editable);
        fieldMapper.updateByPrimaryKeySelective(formField);
    }

    @Override
    public String genImportTemplate(Integer shId, Long formId, String sheetName, List<String> extraColumnNames) {
        List<XhyFormField> fieldList = getFields(shId, formId, false);
        //过滤上传类型和子表单
        fieldList.removeIf(e -> FormFieldTypeEnum.needHyperlink(e.getParamType()) || e.getParamType().equals(FormFieldTypeEnum.SUB_FORM.getCode()));
        //表头按页分组
        List<XhyFormPage> pageList = getPageList(shId, formId);
        Map<Long, String> pageMap = pageList.stream().collect(Collectors.toMap(XhyFormPage::getId, XhyFormPage::getPageName));
        List<List<String>> headers = fieldList.stream().sorted(Comparator.comparing(XhyFormField::getPageId).thenComparing(XhyFormField::getSortOrder)).map(e -> getPageFieldList(e, pageMap)).collect(Collectors.toList());
        // 额外列（不属于表单任何一页的列）插在最前面：两行表头都用同一个列名，
        // 这样导入端能按"页名行"认出它是额外列，不必也不该去按页名找页
        if (CollUtil.isNotEmpty(extraColumnNames)) {
            List<List<String>> extraHeaders = new ArrayList<>(extraColumnNames.size());
            for (String columnName : extraColumnNames) {
                extraHeaders.add(Arrays.asList(columnName, columnName));
            }
            headers.addAll(0, extraHeaders);
        }
        Map<String, XhyFormField> fieldMap = fieldList.stream().collect(Collectors.toMap(XhyFormField::getFieldName, e -> e, (a, b) -> a));
        // 额外列由调用方声明为必填，与表单里的必填字段一样标红，提醒导入的人这一列不能空
        Set<String> extraColumnSet = CollUtil.isEmpty(extraColumnNames) ? Collections.emptySet() : new HashSet<>(extraColumnNames);
        byte[] bytes = ExcelUtils.writeExcel(Collections.emptyList(), sheetName, headers, null, new CellWriteHandler() {
            @Override
            public void afterCellDispose(CellWriteHandlerContext context) {
                // 当前事件会在 数据设置到poi的cell里面才会回调
                // 判断不是头的情况 如果是fill 的情况 这里会==null 所以用true
                if (BooleanUtils.isTrue(context.getHead())) {
                    // 第一个单元格
                    // 只要不是头 一定会有数据 当然fill的情况 可能要context.getCellDataList() ,这个需要看模板，因为一个单元格会有多个 WriteCellData
                    // 这里需要去cellData 获取样式
                    // 很重要的一个原因是 WriteCellStyle 和 dataFormatData绑定的 简单的说 比如你加了 DateTimeFormat
                    // ，已经将writeCellStyle里面的dataFormatData 改了 如果你自己new了一个WriteCellStyle，可能注解的样式就失效了
                    // 然后 getOrCreateStyle 用于返回一个样式，如果为空，则创建一个后返回
                    String headName = context.getFirstCellData().getStringValue();
                    XhyFormField headField = fieldMap.get(headName);
                    if (extraColumnSet.contains(headName) || (headField != null && BooleanUtils.isTrue(headField.getRequired()))) {
                        WriteCellStyle writeCellStyle = context.getFirstCellData().getOrCreateStyle();
                        WriteFont font = new WriteFont();
                        font.setFontHeightInPoints((short) 14);
                        font.setColor(IndexedColors.RED1.getIndex());
                        writeCellStyle.setWriteFont(font);
                        // 这里需要指定 FillPatternType 为FillPatternType.SOLID_FOREGROUND
                        writeCellStyle.setFillPatternType(FillPatternType.SOLID_FOREGROUND);
                    }
                }
                // 这样样式就设置好了 后面有个FillStyleCellWriteHandler 默认会将 WriteCellStyle 设置到 cell里面去 所以可以不用管了
            }
        });
        return cosClientUtils.uploadTmpFile(bytes, CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    @Override
    public String genImportTemplateByPages(Integer shId, List<FormPageBo> pages, String sheetName, List<String> extraColumnNames) {
        List<FormFieldBo> fieldList = new ArrayList<>();
        Map<Long, String> pageMap = new HashMap<>();
        for (FormPageBo page : pages) {
            pageMap.put(page.getId(), page.getPageName());
            if (CollUtil.isEmpty(page.getPageFieldAnswers())) {
                continue;
            }
            for (PageFieldBo pageField : page.getPageFieldAnswers()) {
                if (CollUtil.isEmpty(pageField.getFields())) {
                    continue;
                }
                for (FormFieldBo field : pageField.getFields()) {
                    // 上传类/子表单不生成导入列，与按表单生成模板的口径保持一致
                    if (field == null || StringUtils.isBlank(field.getFieldName()) || FormFieldTypeEnum.needHyperlink(field.getParamType()) || FormFieldTypeEnum.SUB_FORM.getCode().equals(field.getParamType())) {
                        continue;
                    }
                    fieldList.add(field);
                }
            }
        }
        // 两行表头：第一行页名、第二行字段名；额外列两行同名，导入端据此识别
        List<List<String>> headers = fieldList.stream().map(field -> Arrays.asList(pageMap.getOrDefault(field.getPageId(), ""), field.getFieldName())).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(extraColumnNames)) {
            List<List<String>> extraHeaders = new ArrayList<>(extraColumnNames.size());
            for (String columnName : extraColumnNames) {
                extraHeaders.add(Arrays.asList(columnName, columnName));
            }
            headers.addAll(0, extraHeaders);
        }
        Map<String, FormFieldBo> fieldMap = fieldList.stream().collect(Collectors.toMap(FormFieldBo::getFieldName, e -> e, (a, b) -> a));
        Set<String> extraColumnSet = CollUtil.isEmpty(extraColumnNames) ? Collections.emptySet() : new HashSet<>(extraColumnNames);
        byte[] bytes = ExcelUtils.writeExcel(Collections.emptyList(), sheetName, headers, null, new CellWriteHandler() {
            @Override
            public void afterCellDispose(CellWriteHandlerContext context) {
                if (BooleanUtils.isTrue(context.getHead())) {
                    String headName = context.getFirstCellData().getStringValue();
                    FormFieldBo headField = fieldMap.get(headName);
                    if (extraColumnSet.contains(headName) || (headField != null && BooleanUtils.isTrue(headField.getRequired()))) {
                        WriteCellStyle writeCellStyle = context.getFirstCellData().getOrCreateStyle();
                        WriteFont font = new WriteFont();
                        font.setFontHeightInPoints((short) 14);
                        font.setColor(IndexedColors.RED1.getIndex());
                        writeCellStyle.setWriteFont(font);
                        writeCellStyle.setFillPatternType(FillPatternType.SOLID_FOREGROUND);
                    }
                }
            }
        });
        return cosClientUtils.uploadTmpFile(bytes, CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    @Override
    public void simpleSaveAnswers(XhyFormAnswer formAnswer) {
        Date now = new Date();
        formAnswer.setCreateTime(now);
        formAnswer.setUpdateTime(now);
        formAnswer.setId(SequenceUtils.getLongSequence());
        answerMapper.insertSelective(formAnswer);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long initApplyForm(Integer shId, Integer memberType, String typeName) {
        Long form = createForm(shId, 1, typeName);
        Stream<SubjectEnum> defaultPages = getSubjectEnumStream(memberType);
        AtomicInteger sort = new AtomicInteger(0);
        List<XhyFormPage> pageList = defaultPages.map(e -> {
            XhyFormPage page = new XhyFormPage();
            page.setId(SequenceUtils.getLongSequence());
            page.setFormId(form);
            page.setPageName(e.getDesc());
            page.setFlag(e.getSubjectType());
            page.setShId(shId);
            page.setFixed(true);
            page.setMultiAble(e.equals(SubjectEnum.CONTACT_FIELD_FORM));
            page.setSortOrder(sort.incrementAndGet());
            return page;
        }).collect(Collectors.toList());
        pageMapper.batchInsertSelectiveWithoutGeneratedKeys(pageList);
        return form;
    }

    private Stream<SubjectEnum> getSubjectEnumStream(Integer memberType) {
        Stream<SubjectEnum> defaultPages;
        switch (memberType) {
        case 1: 
            defaultPages = Stream.of(SubjectEnum.MEMBER_FIELD_FORM, SubjectEnum.PERSON_FIELD_FORM);
            break;
        case 4: 
            defaultPages = Stream.of(SubjectEnum.MEMBER_OFFER_FORM, SubjectEnum.PERSON_FIELD_FORM);
            break;
        case 2: 
            defaultPages = Stream.of(SubjectEnum.MEMBER_FIELD_FORM, SubjectEnum.COMPANY_FIELD_FORM, SubjectEnum.DELEGATE_FIELD_FORM, SubjectEnum.CONTACT_FIELD_FORM);
            break;
        default: 
            defaultPages = Stream.of(SubjectEnum.PERSON_FIELD_FORM, SubjectEnum.EXPERT_FIELD_FORM);
            break;
        }
        return defaultPages;
    }

    @Override
    public List<Long> searchRecord(Integer shId, Long formId, List<SearchFieldVo> searchCondition, Boolean throwException) {
        List<XhyFormAnswer> formAnswers = getByConditions(shId, formId, searchCondition, Lists.newArrayList("record_id"));
        if (throwException && formAnswers.isEmpty()) {
            throw new ValidateException("暂无数据！");
        }
        return formAnswers.stream().map(XhyFormAnswer::getRecordId).distinct().collect(Collectors.toList());
    }

    @Override
    public List<Long> searchRecordOr(Integer shId, Long formId, List<SearchFieldVo> searchCondition, Boolean throwException) {
        if (CollUtil.isEmpty(searchCondition)) {
            if (Boolean.TRUE.equals(throwException)) {
                throw new ValidateException("暂无数据！");
            }
            return new ArrayList<>(0);
        }
        setStaticFieldId(searchCondition);
        List<XhyFormAnswer> formAnswers = answerMapper.getByOrConditions(formId, searchCondition, "record_id");
        if (Boolean.TRUE.equals(throwException) && formAnswers.isEmpty()) {
            throw new ValidateException("暂无数据！");
        }
        return formAnswers.stream().map(XhyFormAnswer::getRecordId).distinct().collect(Collectors.toList());
    }

    @Override
    public List<XhyFormAnswer> importAnswerByFile(Integer shId, Long formId, InputStream fileInputStream, Long userId) {
        List<XhyFormAnswer> answers = new ArrayList<>();
        EasyExcel.read(fileInputStream, new FormAnswerImportListener(shId, formId, this, answers)).headRowNumber(1).doReadAll();
        return answers;
    }

    @Override
    public String getImportExcelTemplate(Integer shId, List<Long> formIds, String sheetName, List<String> filterProp, Boolean onlyShow) {
        List<XhyFormField> fieldList = getImportFields(shId, formIds, onlyShow, filterProp);
        // 过滤出必填列
        List<String> mustColumnList = fieldList.stream().filter(XhyFormField::getRequired).map(XhyFormField::getFieldName).collect(Collectors.toList());
        // 制作表头
        List<List<String>> headers = fieldList.stream().map(e -> Collections.singletonList(e.getFieldName())).collect(Collectors.toList());
        XhyFormField invalidField = fieldList.stream().filter(e -> FormFieldTypeEnum.hasOption(e.getParamType())).filter(e -> CollUtil.isEmpty(e.getOption())).findAny().orElse(null);
        if (invalidField != null) {
            throw new ValidateException("字段：{}未配置选项！", invalidField.getFieldName());
        }
        Map<String, List<FormOption>> optionMap = fieldList.stream().filter(e -> FormFieldTypeEnum.hasOption(e.getParamType())).collect(Collectors.toMap(XhyFormField::getFieldName, XhyFormField::getOption));
        int col = 0;
        Map<Integer, List<String>> validMap = new HashMap<>();
        for (List<String> header : headers) {
            if (optionMap.containsKey(header.get(0))) {
                List<String> list = optionMap.get(header.get(0)).stream().map(FormOption::getT).collect(Collectors.toList());
                validMap.put(col, list);
            }
            col++;
        }
        byte[] bytes = ExcelUtils.writeExcel(Collections.emptyList(), sheetName, headers, null, new CellWriteHandler() {
            @Override
            public void afterCellDispose(CellWriteHandlerContext context) {
                if (BooleanUtils.isTrue(context.getHead())) {
                    WriteCellData<?> cellData = context.getFirstCellData();
                    if (mustColumnList.contains(cellData.getStringValue())) {
                        WriteCellStyle writeCellStyle = cellData.getOrCreateStyle();
                        WriteFont font = new WriteFont();
                        font.setFontHeightInPoints((short) 14);
                        font.setColor(IndexedColors.RED1.getIndex());
                        writeCellStyle.setWriteFont(font);
                        writeCellStyle.setFillPatternType(FillPatternType.SOLID_FOREGROUND);
                    }
                }
            }
        }, new SheetWriteHandler() {
            @Override
            public void afterSheetCreate(SheetWriteHandlerContext context) {
                Sheet sheet = context.getWriteSheetHolder().getSheet();
                // 设置下拉选项
                for (Map.Entry<Integer, List<String>> entry : validMap.entrySet()) {
                    DataValidationHelper helper = sheet.getDataValidationHelper();
                    DataValidationConstraint constraint = helper.createExplicitListConstraint(entry.getValue().toArray(new String[0]));
                    // 设置下拉范围
                    // 对应头的列，行范围从1到10001
                    CellRangeAddressList addressList = new CellRangeAddressList(0, 10000, entry.getKey(), entry.getKey());
                    // 创建数据验证
                    DataValidation validation = helper.createValidation(constraint, addressList);
                    sheet.addValidationData(validation);
                }
            }
        });
        return cosClientUtils.uploadTmpFile(bytes, CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    @Override
    public List<XhyFormField> chosenAbleMemberFields(Integer shId, Long formId) {
        XhyGlobalFormConfig formConfig = getGlobalFormConfig(shId);
        List<XhyFormField> fields = getFields(shId, formId, false);
        Set<String> existKey = fields.stream().map(XhyFormField::getAnswerMapKey).collect(Collectors.toSet());
        List<XhyFormField> userFields = getFields(shId, formConfig.getMemberPool(), false);
        userFields.removeIf(e -> existKey.contains(e.getAnswerMapKey()));
        userFields.forEach(e -> e.setFixed(false));
        return userFields;
    }

    @Override
    public void updateModifyAudit(Long id, Boolean modifyAudit) {
        fieldMapper.updateById(id, "modify_audit", modifyAudit);
    }

    @Override
    public List<XhyFormField> findFieldByBzType(Integer shId, List<Long> formIds, List<String> bzType) {
        ZPExample example = new ZPExample(XhyFormField.class);
        example.and().andEqualTo("shId", shId).andIn("bzType", bzType).andIn("formId", formIds).andEqualTo("deleted", false);
        return fieldMapper.selectByExample(example);
    }

    @Override
    public void modifyExpertShow(Long id, Boolean expertShow) {
        fieldMapper.updateById(id, "expert_show", expertShow);
    }

    @Override
    public XhyFormField getRootField(Long fieldId) {
        XhyFormField field = getFieldById(fieldId);
        if (field.getRefId() > 0) {
            XhyFormField refField = getFieldById(field.getRefId());
            if (refField != null) {
                field = refField;
            }
        }
        return field;
    }

    @Override
    public List<XhyFormField> getImportFields(Integer shId, List<Long> formIds, Boolean onlyShow, List<String> filterPro) {
        List<XhyFormField> fieldList = new ArrayList<>();
        Set<String> fieldNameSet = new HashSet<>();
        List<XhyFormField> fields = getFieldsByFormIds(shId, formIds, onlyShow);
        for (XhyFormField field : fields) {
            String fieldName = field.getFieldName();
            if (fieldNameSet.contains(fieldName)) {
                throw new ValidateException("字段名称重复：{}", field.getFieldName());
            }
            if (FormFieldTypeEnum.needHyperlink(field.getParamType())) {
                continue;
            }
            if (filterPro.contains(field.getFieldProperty())) {
                continue;
            }
            fieldNameSet.add(fieldName);
            fieldList.add(field);
        }
        return fieldList;
    }

    private List<String> getPageFieldList(XhyFormField field, Map<Long, String> pageMap) {
        if (pageMap.containsKey(field.getPageId())) {
            return Arrays.asList(pageMap.get(field.getPageId()), field.getFieldName());
        }
        return Collections.singletonList(field.getFieldName());
    }

    private void dealMultiPageData(Map<String, Object> dataMap, ConfigureBuilder builder, FormPageBo pageBo) {
        Long pageId = pageBo.getId();
        // 添加数据行
        List<Map<String, Object>> subData = new LinkedList<>();
        for (PageFieldBo pageFieldBo : pageBo.getPageFieldAnswers()) {
            Map<String, Object> row = new HashMap<>();
            for (FormFieldBo fieldBo : pageFieldBo.getFields()) {
                row.put(fieldBo.getId().toString(), FormDateUtils.displayAnswer(fieldBo.lineSeparatorAnswer(), fieldBo.getParamType(), fieldBo.getFormParamLimit()));
            }
            subData.add(row);
        }
        if (StringUtils.isBlank(pageBo.getDocTemplate())) {
            LoopRowTableRenderPolicy policy = new LoopRowTableRenderPolicy();
            builder.bind(pageId.toString(), policy);
            dataMap.put(pageId.toString(), subData);
        }
    }

    private void dealSubFormData(Map<String, Object> dataMap, XhyFormField field, ConfigureBuilder builder, Map<Long, FormFieldBo> fieldAnsMap) {
        FormFieldBo fieldAnswer = fieldAnsMap.get(field.getId());
        if (fieldAnswer == null || CollUtil.isEmpty(fieldAnswer.getSubFieldAnswers())) {
            dataMap.put(field.getId().toString(), Collections.emptyList());
            return;
        }
        LoopRowTableRenderPolicy policy = new LoopRowTableRenderPolicy();
        builder.bind(field.getId().toString(), policy);
        // 添加数据行
        List<Map<String, String>> subData = new LinkedList<>();
        for (PageFieldBo pageFieldBo : fieldAnswer.getSubFieldAnswers()) {
            Map<String, String> row = new HashMap<>();
            for (FormFieldBo fieldBo : pageFieldBo.getFields()) {
                row.put(fieldBo.getId().toString(), FormDateUtils.displayAnswer(fieldBo.getAnswer(), fieldBo.getParamType(), fieldBo.getFormParamLimit()));
            }
            subData.add(row);
        }
        dataMap.put(field.getId().toString(), subData);
    }

    private void setPageField(FormPageBo pageBo, Map<Long, List<XhyFormAnswer>> ansMap, Map<Long, List<XhyFormField>> pageFieldMap) {
        List<XhyFormAnswer> formAnswers = ansMap.get(pageBo.getId());
        if (formAnswers != null) {
            List<PageFieldBo> fieldList = formAnswers.stream().map(XhyFormAnswer::toPageFieldAnswerBo).collect(Collectors.toList());
            pageBo.setPageFieldAnswers(fieldList);
        } else {
            List<XhyFormField> fieldList = pageFieldMap.getOrDefault(pageBo.getId(), new ArrayList<>(0));
            PageFieldBo pageFieldBo = getPageFields(fieldList);
            pageBo.setPageFieldAnswers(Collections.singletonList(pageFieldBo));
        }
    }

    @Override
    public Map<Long, List<List<FormFieldBo>>> getFieldsWithAnswer(Integer shId, Long formId, Long recordId, Boolean onlyShow) {
        List<XhyFormField> fields = getFields(shId, formId, onlyShow);
        Map<Long, List<XhyFormAnswer>> ansMap = getAnsByRecordId(shId, formId, recordId);
        // pageId -> idx -> field
        //把表单字段转换成多份
        Map<Long, Map<Integer, List<FormFieldBo>>> pageMap = fields.stream().flatMap(e -> getPageFieldStream(ansMap, e)).collect(Collectors.groupingBy(FormFieldBo::getPageId, Collectors.groupingBy(FormFieldBo::getIdx, Collectors.toList())));
        // ansMap结构：pageId -> 答案数组
        //将当前记录的answer转换成pageId -> idx -> fieldId -> answer[]
        Map<Long, Map<Integer, Map<Long, List<FormAnswerItem>>>> pageIdxFieldAnsMap = ansMap.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, e -> ansToFieldList(e.getValue())));
        // pageId -> field[][]
        return pageMap.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, e -> getPageAnswers(pageIdxFieldAnsMap, e)));
    }

    private List<List<FormFieldBo>> getPageAnswers(Map<Long, Map<Integer, Map<Long, List<FormAnswerItem>>>> pageIdxFieldAnsMap, Map.Entry<Long, Map<Integer, List<FormFieldBo>>> idxFieldEntry) {
        return idxFieldEntry.getValue().entrySet().stream().sorted(Comparator.comparingInt(Map.Entry::getKey)).map(Map.Entry::getValue).peek(fieldList -> setFieldAnswer(pageIdxFieldAnsMap, fieldList)).collect(Collectors.toList());
    }

    private void setFieldAnswer(Map<Long, Map<Integer, Map<Long, List<FormAnswerItem>>>> pageIdxFieldAnsMap, List<FormFieldBo> fieldList) {
        fieldList.forEach(f -> {
            f.setAnswerItems(pageIdxFieldAnsMap.getOrDefault(f.getPageId(), Collections.emptyMap()).getOrDefault(f.getIdx(), Collections.emptyMap()).get(f.getId()));
        });
    }

    private Map<Integer, Map<Long, List<FormAnswerItem>>> ansToFieldList(List<XhyFormAnswer> ans) {
        //将所有的答案先根据提交时的下标排序，然后再解析记录里的答案信息，然后根据下标分组
        return ans.stream().sorted(Comparator.comparingInt(XhyFormAnswer::getIdx)).flatMap(e -> e.getAnswers().stream()).collect(Collectors.groupingBy(FormFieldBo::getIdx, Collectors.toMap(FormFieldBo::getId, FormFieldBo::getAnswerItems, (a, b) -> a)));
    }

    private Stream<FormFieldBo> getPageFieldStream(Map<Long, List<XhyFormAnswer>> ansMap, XhyFormField field) {
        //获取当前页的答案
        List<XhyFormAnswer> pageAnswerList = ansMap.getOrDefault(field.getPageId(), new ArrayList<>());
        //如果页没有答案，则创建一个空的字段数组，用于前端渲染
        int size = pageAnswerList.isEmpty() ? 1 : pageAnswerList.size();
        List<FormFieldBo> list = new ArrayList<>(size);
        //根据当前页的答案份数，创建对应数量的字段对象
        //当前字段会出现多次，因为页存在提交多份的情况
        for (int i = 0; i < size; i++) {
            FormFieldBo fieldBo = field.trans2Bo();
            fieldBo.setIdx(i + 1);
            list.add(fieldBo);
        }
        return list.stream();
    }

    @Override
    public XhyFormPage getPageById(Long pageId) {
        return pageMapper.selectByPrimaryKey(pageId);
    }

    @Override
    public List<XhyFormPage> getPageByIds(List<Long> pageIds) {
        ZPExample example = new ZPExample(XhyFormPage.class);
        example.and().andIn("id", pageIds).andEqualTo("deleted", false);
        return pageMapper.selectByExample(example);
    }

    @Override
    public void updateFieldAns(Integer shId, Long formId, Long recordId, Long pageId, String ans, String fieldProperty) {
        Map<Long, List<XhyFormAnswer>> ansMap = getAnsByRecordId(shId, formId, recordId);
        List<XhyFormAnswer> answerList = ansMap.get(pageId);
        if (CollUtil.isEmpty(answerList)) {
            log.error("未找到pageId={}的答案,recordId:{},formId:{}", pageId, recordId, formId);
            return;
        }
        XhyFormField formField = getFieldByProperty(shId, formId, fieldProperty);
        if (formField == null) {
            log.error("未找到fieldProperty={}的答案,formId:{}", fieldProperty, formId);
            return;
        }
        answerList.forEach(e -> {
            e.setUpdateTime(new Date());
            e.getAnswer().put(formField.getAnswerMapKey(), Collections.singletonList(new FormAnswerItem(ans)));
        });
        answerMapper.batchUpdate(answerList);
    }

    /**
     * 批量更新字段答案
     */
    @Override
    public void updateFieldAns(Integer shId, Long formId, List<Long> recordIds, Long pageId, String ans, String fieldProperty) {
        List<XhyFormAnswer> answerList = getAnsByRecordIds(shId, formId, recordIds);
        if (pageId != null) {
            Map<Long, List<XhyFormAnswer>> ansMap = answerList.stream().collect(Collectors.groupingBy(XhyFormAnswer::getPageId));
            answerList = ansMap.get(pageId);
        }
        if (CollUtil.isEmpty(answerList)) {
            throw new ValidateException("未找到pageId={}的答案,recordIds:{},formId:{}", pageId, recordIds, formId);
        }
        XhyFormField formField = getFieldByProperty(shId, formId, fieldProperty);
        if (formField == null) {
            throw new ValidateException("未找到fieldProperty={}的字段,formId:{}", fieldProperty, formId);
        }
        answerList.forEach(e -> {
            e.setUpdateTime(new Date());
            e.getAnswer().put(formField.getAnswerMapKey(), Collections.singletonList(new FormAnswerItem(ans)));
        });
        answerMapper.batchUpdate(answerList);
    }

    /**
     * 获取会员的表单字段信息
     * @param shId shId
     * @param memberType 0仅会员字段 1 个人会员字段 2 单位会员字段
     * @return 会员的表单字段信息
     */
    @Override
    public List<PageFieldBo> getMemberPageFields(Integer shId, Integer memberType) {
        XhyGlobalFormConfig formConfig = getGlobalFormConfig(shId);
        if (memberType == null || memberType == 0) {
            List<XhyFormField> poolFields = getFields(shId, formConfig.getMemberPool(), false);
            List<XhyFormField> companyMemberFields = getFields(shId, formConfig.getCompanyMemberForm(), false);
            List<XhyFormField> personalMemberFields = getFields(shId, formConfig.getPersonalMemberForm(), false);
            companyMemberFields.addAll(personalMemberFields);
            List<String> fieldKeys = companyMemberFields.stream().map(XhyFormField::getAnswerMapKey).distinct().collect(Collectors.toList());
            poolFields.removeIf(e -> !fieldKeys.contains(e.getAnswerMapKey()));
            List<XhyFormPage> pageList = getPageList(shId, formConfig.getCompanyMemberForm());
            return pageList.stream().filter(e -> Objects.equals(e.getFlag(), SubjectEnum.MEMBER_FIELD_FORM.getSubjectType())).map(e -> {
                List<FormFieldBo> fieldBos = poolFields.stream().peek(f -> f.setPageId(e.getId())).map(XhyFormField::trans2Bo).collect(Collectors.toList());
                PageFieldBo pageFieldBo = new PageFieldBo();
                BeanUtils.copyProperties(e, pageFieldBo);
                pageFieldBo.setPageId(e.getId());
                pageFieldBo.setFields(fieldBos);
                return pageFieldBo;
            }).collect(Collectors.toList());
        }
        Long formId;
        if (memberType == 1) {
            formId = formConfig.getPersonalMemberForm();
        } else if (memberType == 2) {
            formId = formConfig.getCompanyMemberForm();
        } else {
            formId = formConfig.getOfferForm();
        }
        return getPageWithFields(shId, formId);
    }

    @Override
    public List<PageFieldBo> getPageWithFields(Integer shId, Long formId) {
        List<XhyFormPage> pageList = getPageList(shId, formId);
        List<XhyFormField> fields = getFields(shId, formId, false);
        Map<Long, List<XhyFormField>> pageFieldMap = fields.stream().collect(Collectors.groupingBy(XhyFormField::getPageId));
        return pageList.stream().map(e -> {
            List<FormFieldBo> fieldBos = pageFieldMap.getOrDefault(e.getId(), new ArrayList<>(0)).stream().map(XhyFormField::trans2Bo).peek(f -> f.setFlag(e.getFlag())).collect(Collectors.toList());
            PageFieldBo pageFieldBo = new PageFieldBo();
            BeanUtils.copyProperties(e, pageFieldBo);
            pageFieldBo.setPageId(e.getId());
            pageFieldBo.setFields(fieldBos);
            return pageFieldBo;
        }).collect(Collectors.toList());
    }

    @Override
    public List<XhyFormField> getFieldsByFormIds(Integer shId, List<Long> formIds, Boolean onlyShow) {
        if (CollUtil.isEmpty(formIds)) {
            return Collections.emptyList();
        }
        ZPExample example = new ZPExample(XhyFormField.class);
        Example.Criteria criteria = example.createCriteria().andEqualTo("deleted", 0).andIn("formId", formIds);
        if (onlyShow != null && onlyShow) {
            criteria.andEqualTo("onShow", 1);
        }
        if (shId != null) {
            criteria.andEqualTo("shId", shId);
        }
        example.setOrderByClause("page_id,sort_order");
        return fieldMapper.selectByExample(example);
    }

    @Override
    public List<XhyFormField> getFieldsByFormIdsWithoutMultiPageField(Integer shId, List<Long> formIds, Boolean onlyShow) {
        if (CollUtil.isEmpty(formIds)) {
            return Collections.emptyList();
        }
        return fieldMapper.getFieldsByFormIdsWithoutMultiPageField(shId, formIds, onlyShow);
    }

    @Override
    public List<XhyFormAnswer> getAnsByFormId(Integer shId, Long formId) {
        ZPExample example = new ZPExample(XhyFormAnswer.class);
        example.or().andEqualTo("shId", shId).andEqualTo("formId", formId).andEqualTo("deleted", 0);
        example.setOrderByClause("idx asc");
        List<XhyFormAnswer> answers = answerMapper.selectByExample(example);
        List<XhyFormField> fields = formFieldReadSupport.getFormAllFields(shId, formId);
        answers.forEach(e -> e.trans2Answers(fields));
        return answers;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long savePageAnswers(PageFieldBo pageAnswers) {
        XhyFormAnswer formAnswer = new XhyFormAnswer();
        BeanUtils.copyProperties(pageAnswers, formAnswer);
        formAnswer.setAnswers(pageAnswers.getFields());
        List<XhyFormField> fieldDefs = getFields(pageAnswers.getShId(), pageAnswers.getFormId(), false);
        mergeFieldDefsIntoAnswers(formAnswer.getAnswers(), fieldDefs);
        recalcStatisticsFields(formAnswer.getAnswers(), fieldDefs, pageAnswers.getShId(), pageAnswers.getRecordId());
        Map<String, List<FormAnswerItem>> answerMap = formAnswer.assembleAnswerMap();
        formAnswer.setAnswer(answerMap);
        formAnswer.setUpdateTime(new Date());
        if (formAnswer.getId() == null) {
            formAnswer.setCreateTime(new Date());
            formAnswer.setId(SequenceUtils.getLongSequence());
            answerMapper.insertSelective(formAnswer);
        } else {
            // 编辑答案前按 id + shId 校验归属，并确认表单/页面/记录一致，避免跨租户改写
            XhyFormAnswer exist = answerMapper.selectByPrimaryKeyWithTenant(formAnswer.getId(), pageAnswers.getShId());
            AssertUtils.error(exist == null || !Objects.equals(exist.getFormId(), pageAnswers.getFormId()) || !Objects.equals(exist.getPageId(), pageAnswers.getPageId()) || !Objects.equals(exist.getRecordId(), pageAnswers.getRecordId()), "未找到表单答案！");
            ZPExample answerExample = new ZPExample(XhyFormAnswer.class);
            answerExample.or().andEqualTo("id", formAnswer.getId()).andEqualTo("shId", pageAnswers.getShId());
            answerMapper.updateByExampleSelective(formAnswer, answerExample);
        }
        return formAnswer.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reorderPageAnswers(FormAnswerReorderDto dto) {
        List<Long> answerIds = dto.getAnswerIds();
        AssertUtils.error(CollUtil.isEmpty(answerIds), "重排参数不能为空");
        // 同一份答案不能出现两次，否则 idx 会互相覆盖
        AssertUtils.error(answerIds.stream().distinct().count() != answerIds.size(), "答案顺序参数有误");
        // 只接受本租户、本表单、本页、本记录下的答案，防止跨记录/跨页改顺序
        ZPExample example = new ZPExample(XhyFormAnswer.class);
        example.or().andEqualTo("shId", dto.getShId()).andEqualTo("formId", dto.getFormId()).andEqualTo("pageId", dto.getPageId()).andEqualTo("recordId", dto.getRecordId()).andEqualTo("deleted", 0).andIn("id", answerIds);
        List<XhyFormAnswer> existList = answerMapper.selectByExample(example);
        AssertUtils.error(existList.size() != answerIds.size(), "表单份数已变化，请刷新后重试");
        Map<Long, XhyFormAnswer> existMap = existList.stream().collect(Collectors.toMap(XhyFormAnswer::getId, Function.identity()));
        List<XhyFormAnswer> updateList = new ArrayList<>(answerIds.size());
        for (int i = 0; i < answerIds.size(); i++) {
            XhyFormAnswer exist = existMap.get(answerIds.get(i));
            AssertUtils.error(exist == null, "表单答案不存在或已变更");
            XhyFormAnswer update = new XhyFormAnswer();
            update.setId(exist.getId());
            update.setIdx(i + 1);
            update.setUpdateTime(new Date());
            updateList.add(update);
        }
        // idx 无唯一索引，直接按新顺序覆盖；每份答案的 id 不变，顺序即答案本身
        batchUpdateAnswer(updateList);
    }

    @Override
    public List<CalculatedFieldVo> previewStatFields(PageFieldBo preview) {
        List<XhyFormField> fieldDefs = getFields(preview.getShId(), preview.getFormId(), false);
        List<FormFieldBo> answers = preview.getFields();
        if (CollUtil.isEmpty(answers)) {
            return Collections.emptyList();
        }
        mergeFieldDefsIntoAnswers(answers, fieldDefs);
        recalcStatisticsFields(answers, fieldDefs, preview.getShId(), preview.getRecordId());
        return answers.stream().filter(e -> FormFieldTypeEnum.STATISTICS.getCode().equals(e.getParamType())).map(e -> new CalculatedFieldVo(e.getId(), StringUtils.trimToEmpty(e.getAnswer()))).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveAnswer(FormBo formBo) {
        AssertUtils.error(formBo.getRecordId() == null, "recordId不能为空！");
        AssertUtils.error(formBo.getFormId() == null, "formId不能为空！");
        AssertUtils.error(formBo.getPageAnswers() == null, "表单答案不能为空！");
        XhyForm form = getForm(formBo.getFormId());
        List<XhyFormField> fields = getFields(form.getShId(), form.getId(), false);
        List<XhyFormPage> pageList = getPageList(form.getShId(), form.getId());
        Map<Long, XhyFormField> fieldMap = fields.stream().collect(Collectors.toMap(XhyFormField::getId, Function.identity()));
        Map<Long, XhyFormPage> pageMap = pageList.stream().collect(Collectors.toMap(XhyFormPage::getId, Function.identity()));
        formBo.setScore(0.0);
        //填充页/字段数据
        formBo.getPageAnswers().forEach(e -> {
            XhyFormPage formPage = pageMap.get(e.getId());
            if (formPage != null) {
                e.setFlag(formPage.getFlag());
                e.setScoreLimit(formPage.getScoreLimit());
                e.setScoreMin(formPage.getScoreMin());
                e.setScoreCategory(formPage.getScoreCategory());
                //校验是否符合提交多份的限制
                int pageMultiNum = e.getPageFieldAnswers() == null ? 0 : e.getPageFieldAnswers().size();
                int multiLimit = !formPage.getMultiAble() ? 1 : formPage.getMultiLimit() == null || formPage.getMultiLimit() == 0 ? Integer.MAX_VALUE : formPage.getMultiLimit();
                if (pageMultiNum > multiLimit) {
                    throw new ValidateException(StrUtil.format("超过【{}】表单页多份数量限制，请检查提交数据", formPage.getPageName()));
                }
            }
        });
        List<FormFieldBo> answerFields = formBo.getPageAnswers().stream().flatMap(e -> e.getPageFieldAnswers().stream()).flatMap(e -> e.getFields().stream()).collect(Collectors.toList());
        answerFields.forEach(e -> {
            if (fieldMap.containsKey(e.getId())) {
                XhyFormField field = fieldMap.get(e.getId());
                BeanUtils.copyProperties(field, e, "answerItems");
            }
        });
        //删除表单没有的字段，有可能用户提交的时候，表单里有字段被删了
        answerFields.removeIf(e -> !fieldMap.containsKey(e.getId()));
        Map<Long, List<XhyFormAnswer>> exist = getAnsByRecordId(form.getShId(), formBo.getFormId(), formBo.getRecordId());
        //处理子表单答案
        List<FormFieldBo> subFormAnswers = answerFields.stream().filter(e -> e.getParamType().equals(FormFieldTypeEnum.SUB_FORM.getCode())).collect(Collectors.toList());
        dealSubFormAnswer(subFormAnswers, formBo.getRecordId(), formBo.getUserId());
        //按页处理数据
        for (FormPageBo pageBo : formBo.getPageAnswers()) {
            if (exist.containsKey(pageBo.getId())) {
                doUpdatePageAns(form.getShId(), pageBo, fieldMap, exist.get(pageBo.getId()), formBo);
            } else {
                doAddPageAns(form.getShId(), pageBo, fieldMap, formBo);
            }
        }
    }

    private void doAddPageAns(Integer shId, FormPageBo pageBo, Map<Long, XhyFormField> fieldMap, FormBo formBo) {
        List<XhyFormAnswer> answers = pageBo.getPageFieldAnswers().stream().map(e -> {
            e.setFormId(formBo.getFormId());
            e.setRecordId(formBo.getRecordId());
            e.setShId(shId);
            e.setUserId(formBo.getUserId());
            e.setPageId(pageBo.getId());
            return dealAns(e, null, fieldMap, formBo);
        }).collect(Collectors.toList());
        Double rawScore = answers.stream().map(XhyFormAnswer::getScore).filter(Objects::nonNull).reduce(Double::sum).orElse(0.0);
        Double score = pageBo.clampPageScore(rawScore);
        pageBo.setScore(score);
        formBo.setScore(formBo.getScore() + score);
        //处理字段选项计数
        List<FormFieldBo> ans = pageBo.getPageFieldAnswers().stream().flatMap(e -> e.getFields().stream()).collect(Collectors.toList());
        dealOptionCounter(fieldMap, Collections.emptyList(), ans);
        batchInsertAnswer(answers);
    }

    private void doUpdatePageAns(Integer shId, FormPageBo pageBo, Map<Long, XhyFormField> fieldMap, List<XhyFormAnswer> existList, FormBo formBo) {
        // 更新选项计数器，处理新增和更新的答案
        List<FormFieldBo> allFieldAnswers = pageBo.getPageFieldAnswers().stream().flatMap(e -> e.getFields().stream()).collect(Collectors.toList());
        dealOptionCounter(fieldMap, existList, allFieldAnswers);
        // 根据索引对答案进行分组，以便后续处理
        // 将已存在的答案按索引进行映射，方便后续的查找和更新操作
        Map<Long, XhyFormAnswer> existMap = existList.stream().collect(Collectors.toMap(XhyFormAnswer::getId, e -> e));
        // 初始化待更新、待新增和待删除的答案列表
        List<XhyFormAnswer> updateList = new ArrayList<>(10);
        List<XhyFormAnswer> addList = new ArrayList<>(10);
        List<Long> removeList = new ArrayList<>(10);
        // 遍历新的答案分组，对比已存在的答案，进行更新或新增操作
        for (PageFieldBo pageFieldBo : pageBo.getPageFieldAnswers()) {
            pageFieldBo.setShId(shId);
            pageFieldBo.setFormId(formBo.getFormId());
            pageFieldBo.setRecordId(formBo.getRecordId());
            pageFieldBo.setUserId(formBo.getUserId());
            pageFieldBo.setPageId(pageBo.getId());
            if (existMap.containsKey(pageFieldBo.getId())) {
                XhyFormAnswer exist = existMap.get(pageFieldBo.getId());
                // 对已存在的答案进行更新操作
                XhyFormAnswer answer = dealAns(pageFieldBo, exist, fieldMap, formBo);
                answer.setCreateTime(null);
                updateList.add(answer);
            } else {
                // 对不存在的答案进行新增操作
                XhyFormAnswer answer = dealAns(pageFieldBo, null, fieldMap, formBo);
                addList.add(answer);
            }
        }
        // 遍历已存在的答案，找出已删除的答案，加入待删除列表
        List<Long> ids = pageBo.getPageFieldAnswers().stream().map(PageFieldBo::getId).collect(Collectors.toList());
        for (Map.Entry<Long, XhyFormAnswer> entry : existMap.entrySet()) {
            if (!ids.contains(entry.getKey())) {
                removeList.add(entry.getKey());
            }
        }
        // 批量处理新增、更新和删除操作
        batchInsertAnswer(addList);
        batchUpdateAnswer(updateList);
        batchDeleteAnswer(removeList);
        addList.addAll(updateList);
        Double rawScore = addList.stream().map(XhyFormAnswer::getScore).filter(Objects::nonNull).reduce(Double::sum).orElse(0.0);
        Double score = pageBo.clampPageScore(rawScore);
        pageBo.setScore(score);
        formBo.setScore(formBo.getScore() + score);
    }

    private XhyFormAnswer dealAns(PageFieldBo pageFieldBo, XhyFormAnswer exist, Map<Long, XhyFormField> fieldMap, FormBo formBo) {
        // 生成或使用已有的答案ID
        Long id = exist == null ? SequenceUtils.getLongSequence() : exist.getId();
        // 创建新的答案实体
        XhyFormAnswer answer = new XhyFormAnswer();
        answer.setAnswers(pageFieldBo.getFields());
        recalcStatisticsFields(pageFieldBo.getFields(), new ArrayList<>(fieldMap.values()), pageFieldBo.getShId(), pageFieldBo.getRecordId());
        //替换表单中默认字段的存储key
        Map<String, List<FormAnswerItem>> existAnswerMap = resetAnswerMapKey(answer, exist, fieldMap);
        // 复制formAnswers的基本属性到answer中，保持答案的基本信息一致
        // 设置新答案的唯一标识ID
        BeanUtils.copyProperties(pageFieldBo, answer);
        answer.setId(id);
        // 将答案列表转换为Map格式，键为问题ID，值为答案项集合
        answer.setAnswer(existAnswerMap);
        answer.setScore(getScoreFromAnswers(pageFieldBo.getFields()));
        // 设置答案的创建时间和更新时间
        answer.setCreateTime(new Date());
        answer.setUpdateTime(new Date());
        //查找评审结果和备注
        pageFieldBo.getFields().stream().filter(e -> FormFieldBzTypeEnum.AUDIT_RESULT_TYPE.getCode().equals(e.getBzType())).findFirst().ifPresent(e -> formBo.setAuditResultType(e.getAnswer()));
        pageFieldBo.getFields().stream().filter(e -> FormFieldBzTypeEnum.AUDIT_REMARK.getCode().equals(e.getBzType())).findFirst().ifPresent(e -> formBo.setRemark(e.getAnswer()));
        //手签
        pageFieldBo.getFields().stream().filter(e -> Objects.equals(e.getParamType(), FormFieldTypeEnum.HAND_SIGN.getCode())).filter(e -> StringUtils.isNotBlank(e.getAnswer())).findFirst().ifPresent(e -> formBo.setSignUrl(e.getAnswer()));
        return answer;
    }

    private void dealSubFormAnswer(List<FormFieldBo> subFormAnswers, Long recordId, Long userId) {
        if (CollUtil.isEmpty(subFormAnswers)) {
            return;
        }
        subFormAnswers.forEach(e -> {
            FormPageBo subFormAnswer = new FormPageBo();
            subFormAnswer.setId(0L);
            subFormAnswer.setPageFieldAnswers(e.getSubFieldAnswers());
            saveAnswer(new FormBo(Collections.singletonList(subFormAnswer), e.getRefForm(), recordId, userId));
        });
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveAnswers(XhyFormAnswer formAnswers, boolean updateUserInfo) {
        AssertUtils.error(formAnswers.getRecordId() == null, "recordId不能为空！");
        AssertUtils.error(formAnswers.getShId() == null, "shId不能为空！");
        AssertUtils.error(formAnswers.getFormId() == null, "formId不能为空！");
        AssertUtils.error(formAnswers.getAnswers() == null, "表单答案不能为空！");
        //字段唯一性校验
        if (formAnswers.getUserId() != null && formAnswers.getUserId() > 0) {
            boolean pass = checkUniqueField(formAnswers.getShId(), formAnswers.getFormId(), formAnswers.getUserId(), formAnswers.getAnswers(), formAnswers.getRecordId());
            AssertUtils.error(!pass, "您已提交，请勿重复提交");
        }
        Map<Long, List<XhyFormAnswer>> exist = getAnsByRecordId(formAnswers.getShId(), formAnswers.getFormId(), formAnswers.getRecordId());
        //填充字段数据
        Map<Long, XhyFormField> fieldMap = fillAnswerFields(formAnswers.getShId(), formAnswers.getAnswers());
        //处理子表单答案
        List<FormFieldBo> subFormAnswers = formAnswers.getAnswers().stream().filter(e -> e.getParamType().equals(FormFieldTypeEnum.SUB_FORM.getCode())).collect(Collectors.toList());
        dealSubFormAnswer(subFormAnswers, formAnswers.getShId(), formAnswers.getRecordId());
        //按页处理数据
        Map<Long, List<FormFieldBo>> pageAnswerMap = formAnswers.getAnswers().stream().collect(Collectors.groupingBy(FormFieldBo::getPageId));
        for (Map.Entry<Long, List<FormFieldBo>> entry : pageAnswerMap.entrySet()) {
            if (exist.containsKey(entry.getKey())) {
                doUpdatePageAns(entry.getValue(), exist.get(entry.getKey()), formAnswers, entry.getKey(), fieldMap);
            } else {
                doAddPageAns(entry.getValue(), formAnswers, entry.getKey(), fieldMap);
            }
        }
        if (updateUserInfo) {
            //是否需要同步更新用户字段答案
            updateUserInfoByAnswers(formAnswers);
        }
    }

    private Map<Long, XhyFormField> fillAnswerFields(Integer shId, List<FormFieldBo> answers) {
        List<Long> fieldIds = answers.stream().map(FormFieldBo::getId).distinct().collect(Collectors.toList());
        Map<Long, XhyFormField> fieldMap = getFieldByIds(shId, fieldIds);
        //如果通过字段id没有查到数据，那么id应该是常量池id，即通过表单对象反射生成的
        answers.forEach(e -> {
            Integer idx = e.getIdx();
            List<FormAnswerItem> answerItems = e.getAnswerItems();
            XhyFormField formField = fieldMap.get(e.getId());
            if (formField == null) {
                log.info("=====填充表单答案字段未找到原字段映射：{}", JsonUtils.objectToJson(e));
            } else {
                BeanUtils.copyProperties(formField, e);
            }
            e.setAnswerItems(answerItems);
            e.setIdx(idx);
        });
        //移除未找到的字段
        answers.removeIf(e -> !fieldMap.containsKey(e.getId()));
        return fieldMap;
    }

    private void dealSubFormAnswer(List<FormFieldBo> subFormAnswers, Integer shId, Long recordId) {
        if (CollUtil.isEmpty(subFormAnswers)) {
            return;
        }
        subFormAnswers.stream().map(e -> {
            XhyFormAnswer subFormAnswer = new XhyFormAnswer();
            subFormAnswer.setShId(shId);
            subFormAnswer.setAnswers(e.getSubFormAnswers());
            subFormAnswer.setFormId(e.getRefForm());
            subFormAnswer.setRecordId(recordId);
            return subFormAnswer;
        }).forEach(e -> saveAnswers(e, false));
    }

    private void doAddPageAns(List<FormFieldBo> answerList, XhyFormAnswer formAnswer, Long pageId, Map<Long, XhyFormField> fieldMap) {
        Map<Integer, List<FormFieldBo>> idxMap = answerList.stream().collect(Collectors.groupingBy(FormFieldBo::getIdx));
        List<XhyFormAnswer> formAnswers = idxMap.entrySet().stream().map(e -> dealAns(formAnswer, pageId, e.getKey(), e.getValue(), null, fieldMap)).collect(Collectors.toList());
        //处理字段选项计数
        dealOptionCounter(fieldMap, Collections.emptyList(), answerList);
        batchInsertAnswer(formAnswers);
    }

    /**
     * 处理答案对象，创建一个新的答案实体。
     * 该方法主要用于将前端提交的答案数据转换为后端存储的对象格式。
     *
     * @param formAnswers 前端提交的的答案对象，包含所有页面的答案信息。
     * @param pageId      当前处理的页面ID，用于标识答案所属的页面。
     * @param idx         答案在页面中的顺序索引，用于保持答案的顺序。
     * @param answers     当前页面的答案列表，包含用户针对当前页面每个问题的回答。
     * @param exist       已有的答案记录，如果不存在即为null
     * @param fieldMap    问题与字段的映射关系，用于计算答案的得分。
     * @return 返回处理后的答案实体。
     */
    private XhyFormAnswer dealAns(XhyFormAnswer formAnswers, Long pageId, Integer idx, List<FormFieldBo> answers, XhyFormAnswer exist, Map<Long, XhyFormField> fieldMap) {
        // 生成或使用已有的答案ID
        Long id = exist == null ? SequenceUtils.getLongSequence() : exist.getId();
        // 创建新的答案实体
        XhyFormAnswer answer = new XhyFormAnswer();
        answer.setAnswers(answers);
        //替换表单中默认字段的存储key
        Map<String, List<FormAnswerItem>> existAnswerMap = resetAnswerMapKey(answer, exist, fieldMap);
        // 复制formAnswers的基本属性到answer中，保持答案的基本信息一致
        BeanUtils.copyProperties(formAnswers, answer);
        // 设置新答案的唯一标识ID
        answer.setId(id);
        // 设置答案所属的页面ID
        answer.setPageId(pageId);
        // 设置答案在页面中的顺序索引
        answer.setIdx(idx);
        // 将答案列表转换为Map格式，键为问题ID，值为答案项集合
        answer.setAnswer(existAnswerMap);
        // 根据答案和字段映射关系计算答案得分
        answer.setScore(getScoreFromAnswers(answers));
        // 设置答案的创建时间和更新时间
        answer.setCreateTime(new Date());
        answer.setUpdateTime(new Date());
        formAnswers.setScore(answer.getScore());
        return answer;
    }

    @Override
    public Double calcFieldScore(FormFieldBo field) {
        if (field == null) {
            return 0.0;
        }
        return calcScoreField(field);
    }

    /**
     * 根据答案列表和字段映射计算得分。
     * 该方法通过流式处理答案列表，对每个答案项的得分进行累加，最终返回总得分。
     * 在处理过程中，使用字段映射来查找每个答案项对应的字段选项，根据选项的T和V值来计算得分。
     *
     * @param answers 答案列表，包含用户提交的每个问题的回答项。
     * @return 返回计算得到的总得分。
     */
    private Double getScoreFromAnswers(List<FormFieldBo> answers) {
        try {
            return answers.stream().filter(e -> FormFieldBzTypeEnum.SCORE.getCode().equals(e.getBzType()) || Objects.equals(e.getParamType(), FormFieldTypeEnum.AUTO_CALC.getCode())).map(this::calcScoreField).reduce(Double::sum).orElse(0.0);
        } catch (Exception e) {
            log.error("计算得分异常", e);
            return 0.0;
        }
    }

    /**
     * 单题得分：加分从下限起算、减分从上限起算，再裁剪到 [scoreMin, scoreMax]；
     * 未配置上下限/减分时保持旧逻辑（增量封顶 scoreLimit）。
     */
    private Double calcScoreField(FormFieldBo e) {
        if (FormFieldTypeEnum.INPUT_MORE.getCode().equals(e.getParamType())) {
            return e.getAnswerItems().stream().filter(Objects::nonNull).map(item -> Double.parseDouble(item.getOtherOption())).reduce(Double::sum).orElse(0.0);
        }
        FormParamLimit limit = e.getFormParamLimit();
        boolean useNewCalc = limit != null && (limit.getScoreMin() != null || limit.getScoreMax() != null || (e.getScoreCalcType() != null && e.getScoreCalcType() == 2));
        double delta;
        if (FormFieldTypeEnum.hasOption(e.getParamType())) {
            if (e.getOption() == null) {
                e.setOption(new ArrayList<>(0));
            }
            Map<String, FormOption> optionMap = e.getOption().stream().filter(o -> StringUtils.isNotBlank(o.getT())).collect(Collectors.toMap(FormOption::getT, o -> o, (a, b) -> a));
            delta = 0.0;
            if (CollUtil.isNotEmpty(e.getAnswerItems())) {
                for (FormAnswerItem item : e.getAnswerItems()) {
                    if (item == null || CommonUtil.isBlank(item.getAnswer())) {
                        continue;
                    }
                    FormOption opt = optionMap.get(item.getAnswer());
                    if (opt == null) {
                        continue;
                    }
                    double v = opt.getV() == null ? 0.0 : Math.abs(opt.getV());
                    delta += v * item.safeSelectNum();
                }
            }
        } else {
            delta = e.getAnswerItems().stream().filter(Objects::nonNull).map(item -> {
                try {
                    return Math.abs(Double.parseDouble(item.getAnswer()));
                } catch (Exception ex) {
                    return 0.0;
                }
            }).reduce(Double::sum).orElse(0.0);
        }
        if (!useNewCalc) {
            return Math.min(delta, e.scoreLimitToCompare());
        }
        int calcType = e.getScoreCalcType() == null ? 1 : e.getScoreCalcType();
        Double scoreMin = limit.getScoreMin();
        Double scoreMax = limit.getScoreMax() != null ? limit.getScoreMax() : e.getScoreLimit();
        // 加分取最小值起算，减分取最大值起算（Bug7820 去除基准分）
        double start = calcType == 2 ? (scoreMax == null ? 0.0 : scoreMax) : (scoreMin == null ? 0.0 : scoreMin);
        double raw = calcType == 2 ? start - delta : start + delta;
        if (scoreMin != null) {
            raw = Math.max(raw, scoreMin);
        }
        if (scoreMax != null) {
            raw = Math.min(raw, scoreMax);
        } else if (e.getScoreLimit() != null) {
            raw = Math.min(raw, e.getScoreLimit());
        }
        return raw;
    }

    @Override
    public void batchInsertAnswer(List<XhyFormAnswer> xhyFormAnswers) {
        if (xhyFormAnswers.isEmpty()) {
            return;
        }
        answerMapper.batchInsertSelectiveWithoutGeneratedKeys(xhyFormAnswers);
    }

    @Override
    public Map<String, String> getFieldIdAnswerMap(Integer shId, Long formId, Long recordId) {
        XhyFormAnswer formAnswer = getAnsByRecordIdLimitOne(shId, formId, recordId);
        if (formAnswer == null) {
            return Collections.emptyMap();
        }
        return formAnswer.getAnswers().stream().collect(Collectors.toMap(e -> e.getId().toString(), FormFieldBo::getAnswer));
    }

    @Override
    public XhyFormField getFieldById(Long fieldId) {
        return fieldMapper.selectByPrimaryKey(fieldId);
    }

    @Override
    public XhyFormField getFieldById(Long fieldId, Integer shId) {
        if (fieldId == null || shId == null) {
            return null;
        }
        ZPExample example = new ZPExample(XhyFormField.class);
        example.or().andEqualTo("id", fieldId).andEqualTo("shId", shId);
        return fieldMapper.selectByExampleLimitOne(example);
    }

    @Override
    public XhyFormField getRootField(Long fieldId, Integer shId) {
        XhyFormField field = getFieldById(fieldId, shId);
        if (field == null) {
            return null;
        }
        if (field.getRefId() > 0) {
            XhyFormField refField = getFieldById(field.getRefId(), shId);
            if (refField != null) {
                field = refField;
            }
        }
        return field;
    }

    /**
     * 更新页答案。
     * 根据提供的答案列表和已存在的答案列表，更新数据库中的答案信息。
     * 包括新增答案、更新已有答案和删除已不存在的答案。
     *
     * @param answerList 新的答案列表，包含需要新增和更新的答案。
     * @param existList 已存在的答案列表，用于比对和更新操作。
     * @param formAnswers 答案的汇总实体，可能包含需要新增或更新的答案信息。
     * @param pageId 页面ID，用于关联答案和页面。
     * @param fieldMap 字段映射表，用于快速查找字段信息。
     */
    private void doUpdatePageAns(List<FormFieldBo> answerList, List<XhyFormAnswer> existList, XhyFormAnswer formAnswers, Long pageId, Map<Long, XhyFormField> fieldMap) {
        // 更新选项计数器，处理新增和更新的答案
        dealOptionCounter(fieldMap, existList, answerList);
        // 根据索引对答案进行分组，以便后续处理
        Map<Integer, List<FormFieldBo>> idxMap = answerList.stream().collect(Collectors.groupingBy(FormFieldBo::getIdx));
        // 将已存在的答案按索引进行映射，方便后续的查找和更新操作
        Map<Integer, XhyFormAnswer> existIdx = existList.stream().collect(Collectors.toMap(XhyFormAnswer::getIdx, e -> e));
        // 初始化待更新、待新增和待删除的答案列表
        List<XhyFormAnswer> updateList = new ArrayList<>(10);
        List<XhyFormAnswer> addList = new ArrayList<>(10);
        List<Long> removeList = new ArrayList<>(10);
        // 遍历新的答案分组，对比已存在的答案，进行更新或新增操作
        for (Map.Entry<Integer, List<FormFieldBo>> entry : idxMap.entrySet()) {
            if (existIdx.containsKey(entry.getKey())) {
                XhyFormAnswer exist = existIdx.get(entry.getKey());
                // 对已存在的答案进行更新操作
                XhyFormAnswer answer = dealAns(formAnswers, pageId, entry.getKey(), entry.getValue(), exist, fieldMap);
                answer.setCreateTime(null);
                updateList.add(answer);
            } else {
                // 对不存在的答案进行新增操作
                XhyFormAnswer answer = dealAns(formAnswers, pageId, entry.getKey(), entry.getValue(), null, fieldMap);
                addList.add(answer);
            }
        }
        // 遍历已存在的答案，找出已删除的答案，加入待删除列表
        for (Map.Entry<Integer, XhyFormAnswer> entry : existIdx.entrySet()) {
            if (!idxMap.containsKey(entry.getKey())) {
                removeList.add(entry.getValue().getId());
            }
        }
        // 批量处理新增、更新和删除操作
        batchInsertAnswer(addList);
        batchUpdateAnswer(updateList);
        batchDeleteAnswer(removeList);
        addList.addAll(updateList);
    }

    private void batchDeleteAnswer(List<Long> removeIds) {
        if (removeIds.isEmpty()) {
            return;
        }
        ZPExample example = new ZPExample(XhyFormAnswer.class);
        example.or().andIn("id", removeIds);
        XhyFormAnswer answer = new XhyFormAnswer();
        answer.setDeleted(true);
        answer.setUpdateTime(new Date());
        answerMapper.updateByExampleSelective(answer, example);
    }

    @Override
    public void batchUpdateAnswer(List<XhyFormAnswer> updateList) {
        if (updateList.isEmpty()) {
            return;
        }
        answerMapper.batchUpdateSelective(updateList);
    }

    @Override
    public void updateField(XhyFormField formField) {
        formField.setUpdateTime(new Date());
        fieldMapper.updateByPrimaryKeySelective(formField);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpsertAnswer(List<XhyFormAnswer> answers, boolean ignoreEmpty) {
        if (answers.isEmpty()) {
            return;
        }
        Long formId = answers.get(0).getFormId();
        Integer shId = answers.get(0).getShId();
        answers.forEach(e -> {
            if (e.getAnswer() == null) {
                e.setAnswer(e.assembleAnswerMap());
            }
        });
        List<XhyFormField> fieldList = getFields(shId, formId, false);
        Map<Long, XhyFormField> fieldMap = fieldList.stream().collect(Collectors.toMap(XhyFormField::getId, e -> e));
        List<Long> recordIds = answers.stream().map(XhyFormAnswer::getRecordId).distinct().collect(Collectors.toList());
        List<XhyFormAnswer> answerList = getAnsByRecordIds(shId, formId, recordIds);
        //map结构 recordId -> pageId -> idx -> answer
        Map<Long, Map<Long, Map<Integer, XhyFormAnswer>>> existMap = answerList.stream().collect(Collectors.groupingBy(XhyFormAnswer::getRecordId, Collectors.groupingBy(XhyFormAnswer::safePageId, Collectors.toMap(XhyFormAnswer::safeIdx, e -> e))));
        List<XhyFormAnswer> addList = answers.stream().filter(e -> !existMap.containsKey(e.getRecordId()) || !existMap.get(e.getRecordId()).containsKey(e.safePageId()) || !existMap.get(e.getRecordId()).get(e.safePageId()).containsKey(e.safeIdx())).peek(e -> {
            e.setId(SequenceUtils.getLongSequence());
            e.setCreateTime(new Date());
            e.setUpdateTime(new Date());
        }).collect(Collectors.toList());
        List<XhyFormAnswer> updateList = 
        // 空答案过滤下沉到 resetAnswerMapKey 内执行，避免 assembleAnswerMap 重新生成后失效
        answers.stream().filter(e -> existMap.containsKey(e.getRecordId()) && existMap.get(e.getRecordId()).containsKey(e.safePageId()) && existMap.get(e.getRecordId()).get(e.safePageId()).containsKey(e.safeIdx())).peek(e -> {
            Map<Long, Map<Integer, XhyFormAnswer>> pageMap = existMap.get(e.getRecordId());
            XhyFormAnswer exist = pageMap.get(e.safePageId()).get(e.safeIdx());
            Map<String, List<FormAnswerItem>> answerMap = resetAnswerMapKey(e, exist, fieldMap, ignoreEmpty);
            e.setAnswer(answerMap);
            e.setId(exist.getId());
            e.setUpdateTime(new Date());
        }).collect(Collectors.toList());
        batchInsertAnswer(addList);
        batchUpdateAnswer(updateList);
        //尝试更新选项计数
        //调用方可能没有字段答案，过滤这一部分
        List<FormFieldBo> newAnswers = answers.stream().filter(e -> CollUtil.isNotEmpty(e.getAnswers())).flatMap(e -> e.getAnswers().stream()).collect(Collectors.toList());
        if (!newAnswers.isEmpty()) {
            dealOptionCounter(fieldMap, answerList, newAnswers);
        }
    }

    @Override
    public List<XhyFormField> getUserFields(Integer shId) {
        XhyGlobalFormConfig formConfig = getGlobalFormConfig(shId);
        return getFields(shId, formConfig.getUserPool(), false);
    }

    @Override
    public void upsertSingleFieldAnswer(Integer shId, StaticFieldPool fieldProperty, SubjectEnum subjectEnum, Long recordId, FormAnswerItem answer) {
        XhyGlobalFormConfig formConfig = getGlobalFormConfig(shId);
        Long formId = formConfig.subjectPoolForm(subjectEnum);
        answerMapper.upsertSingleFieldAnswer(shId, formId, recordId, fieldProperty.getId(), JsonUtils.objectToJson(Collections.singletonList(answer)));
    }

    @Override
    public void upsertSingleFieldAnswerByRecordIds(Integer shId, StaticFieldPool fieldPool, SubjectEnum subjectEnum, List<Long> recordIds, List<FormAnswerItem> answers) {
        XhyGlobalFormConfig formConfig = getGlobalFormConfig(shId);
        Long formId = formConfig.subjectPoolForm(subjectEnum);
        answerMapper.upsertSingleFieldAnswerByRecordIds(shId, formId, recordIds, fieldPool.getId(), JsonUtils.objectToJson(answers));
    }

    @Override
    public Map<Long, XhyForm> getByFormIds(Integer shId, List<Long> formIds) {
        ZPExample example = new ZPExample(XhyForm.class);
        example.and().andEqualTo("shId", shId).andIn("id", formIds).andEqualTo("deleted", false);
        List<XhyForm> list = formMapper.selectByExample(example);
        return list.stream().collect(Collectors.toMap(XhyForm::getId, e -> e));
    }

    @Override
    public List<XhyFormField> getFieldListByIds(List<Long> fieldIds) {
        if (fieldIds.isEmpty()) {
            return new ArrayList<>(0);
        }
        ZPExample example = new ZPExample(XhyFormField.class);
        example.or().andIn("id", fieldIds);
        return fieldMapper.selectByExample(example);
    }

    /**
     * 查询被删除的模板页
     */
    @Override
    public List<XhyFormPage> getDefaultPagesDeleted(Integer shId, Long formId) {
        ZPExample example = new ZPExample(XhyFormPage.class);
        example.and().andEqualTo("shId", shId).andEqualTo("formId", formId).andNotEqualTo("flag", -1).andEqualTo("deleted", true);
        example.setOrderByClause("sort_order");
        return pageMapper.selectByExample(example);
    }

    @Override
    public List<XhyFormField> getStaticFields(Integer shId, Long formId) {
        XhyGlobalFormConfig formConfig = getGlobalFormConfig(shId);
        SubjectEnum subjectEnum = formConfig.poolType(formId, true);
        List<XhyStaticFormField> staticField = getStaticField(subjectEnum);
        List<XhyFormField> fields = getFields(shId, formId, false);
        Set<String> exist = fields.stream().map(XhyFormField::getFieldProperty).filter(StringUtils::isNotBlank).collect(Collectors.toSet());
        return staticField.stream().filter(e -> !exist.contains(e.getFieldProperty())).map(e -> {
            XhyFormField field = new XhyFormField();
            BeanUtils.copyProperties(e, field);
            field.setParamType(e.getParamType());
            field.setId(e.getId());
            return field;
        }).collect(Collectors.toList());
    }

    @Override
    public void openDefaultPages(Long pageId) {
        XhyFormPage formPage = pageMapper.selectByPrimaryKey(pageId);
        formPage.setDeleted(false);
        pageMapper.updateByPrimaryKeySelective(formPage);
        ZPExample example = new ZPExample(XhyFormField.class);
        example.and().andEqualTo("shId", formPage.getShId()).andEqualTo("formId", formPage.getFormId()).andEqualTo("pageId", formPage.getId());
        XhyFormField formField = new XhyFormField();
        formField.setDeleted(false);
        fieldMapper.updateByExampleSelective(formField, example);
    }

    @Override
    public void addApplyField(XhyApplyField applyField) {
        XhyApplyField exist = applyFieldMapper.selectByPrimaryKey(applyField.getId());
        if (exist == null) {
            applyField.setCreateTime(new Date());
            applyFieldMapper.insertSelective(applyField);
        } else {
            applyField.setDeleted(false);
            applyFieldMapper.updateByPrimaryKeySelective(applyField);
        }
    }

    @Override
    public void saveUserFieldAnswer(XhyFormAnswer formAnswer) {
        XhyFormAnswer exist = getAnsByRecordIdLimitOne(formAnswer.getShId(), formAnswer.getFormId(), formAnswer.getRecordId());
        if (exist == null) {
            formAnswer.setId(SequenceUtils.getLongSequence());
            formAnswer.setCreateTime(new Date());
            formAnswer.setUpdateTime(new Date());
            answerMapper.insertSelective(formAnswer);
        } else {
            List<XhyFormField> fieldList = getFields(exist.getShId(), exist.getFormId(), false);
            Map<Long, XhyFormField> fieldMap = fieldList.stream().collect(Collectors.toMap(XhyFormField::getId, e -> e));
            Map<String, List<FormAnswerItem>> answerMap = resetAnswerMapKey(formAnswer, exist, fieldMap);
            exist.setAnswer(answerMap);
            exist.setUpdateTime(new Date());
            answerMapper.updateByPrimaryKeySelective(exist);
        }
    }

    private Map<String, List<FormAnswerItem>> resetAnswerMapKey(XhyFormAnswer formAnswer, XhyFormAnswer exist, Map<Long, XhyFormField> fieldMap) {
        return resetAnswerMapKey(formAnswer, exist, fieldMap, false);
    }

    /**
     * @param ignoreEmpty true 时新答案中的空答案项不覆盖已有值，用于代报名导入补充已有人员信息
     */
    private Map<String, List<FormAnswerItem>> resetAnswerMapKey(XhyFormAnswer formAnswer, XhyFormAnswer exist, Map<Long, XhyFormField> fieldMap, boolean ignoreEmpty) {
        // 初始化或获取已有的答案映射，用于存储答案项
        Map<String, List<FormAnswerItem>> existAnswerMap = exist == null ? new HashMap<>(0) : new HashMap<>(exist.getAnswer());
        // 可能有部分默认字段不在表单答案，需要通过反射去获取
        Map<String, List<FormAnswerItem>> newAnswerMap = formAnswer.assembleAnswerMap();
        //有些情况下并没有字段数组
        if (newAnswerMap.isEmpty() && formAnswer.getAnswer() != null) {
            newAnswerMap = formAnswer.getAnswer();
        }
        //空答案项不覆盖已有值（忽略空答案）
        if (ignoreEmpty) {
            newAnswerMap.entrySet().removeIf(a -> CollUtil.isEmpty(a.getValue()));
        }
        //移除不存在/替换掉答案中存在的默认字段
        Map<String, List<FormAnswerItem>> finalNewAnswerMap = newAnswerMap;
        existAnswerMap.entrySet().removeIf(e -> {
            XhyFormField formField = fieldMap.get(Long.valueOf(e.getKey()));
            //如果字段中不存在，有可能已经被替换成了常量字段中的id
            if (formField == null) {
                return false;
            }
            //没有做数据迁移，避免同一个字段在答案map中存在多份映射
            //避免同时在答案中存在不同的key映射的答案
            return !e.getKey().equals(formField.getAnswerMapKey()) && finalNewAnswerMap.containsKey(formField.getAnswerMapKey());
        });
        existAnswerMap.putAll(newAnswerMap);
        return existAnswerMap;
    }

    @Override
    public List<XhyFormField> getChosenAbleUserFields(Integer shId, Long formId, Long pageId) {
        XhyGlobalFormConfig formConfig = getGlobalFormConfig(shId);
        List<XhyFormField> fields = getFields(shId, formId, false);
        if (pageId != null) {
            fields = fields.stream().filter(e -> e.getPageId().equals(pageId)).collect(Collectors.toList());
        }
        Set<String> existKey = fields.stream().map(XhyFormField::getAnswerMapKey).collect(Collectors.toSet());
        List<XhyFormField> userFields = getFields(shId, formConfig.getUserPool(), false);
        userFields.removeIf(e -> existKey.contains(e.getAnswerMapKey()));
        userFields.forEach(e -> e.setFixed(false));
        return userFields;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int syncApplyInfoFields(Integer shId, Long sourceFormId, Integer sourcePageFlag, Long targetFormId, Long targetPageId) {
        boolean companyPage = Objects.equals(sourcePageFlag, SubjectEnum.COMPANY_FIELD_FORM.getSubjectType());
        boolean personPage = Objects.equals(sourcePageFlag, SubjectEnum.PERSON_FIELD_FORM.getSubjectType());
        AssertUtils.error(!companyPage && !personPage, "仅支持同步个人信息或单位信息字段！");
        AssertUtils.error(sourceFormId == null || targetFormId == null, "表单不能为空！");
        if (targetPageId == null) {
            targetPageId = 0L;
        }
        XhyForm sourceForm = getForm(sourceFormId);
        XhyForm targetForm = getForm(targetFormId);
        AssertUtils.error(sourceForm == null || Boolean.TRUE.equals(sourceForm.getDeleted()) || !Objects.equals(sourceForm.getShId(), shId), "未找到入会申请表单！");
        AssertUtils.error(targetForm == null || Boolean.TRUE.equals(targetForm.getDeleted()) || !Objects.equals(targetForm.getShId(), shId), "未找到目标表单！");
        String pageName = companyPage ? SubjectEnum.COMPANY_FIELD_FORM.getDesc() : SubjectEnum.PERSON_FIELD_FORM.getDesc();
        XhyFormPage sourcePage = getPageList(shId, sourceFormId).stream().filter(page -> Objects.equals(page.getFlag(), sourcePageFlag)).min(Comparator.comparing((XhyFormPage page) -> pageName.equals(page.getPageName()) ? 0 : 1).thenComparing(XhyFormPage::getSortOrder, Comparator.nullsLast(Integer::compareTo))).orElse(null);
        AssertUtils.error(sourcePage == null, "入会申请未配置" + pageName + "页！");
        if (targetPageId != 0L) {
            XhyFormPage targetPage = getPageById(targetPageId);
            AssertUtils.error(targetPage == null || Boolean.TRUE.equals(targetPage.getDeleted()) || !Objects.equals(targetPage.getFormId(), targetFormId) || !Objects.equals(targetPage.getShId(), shId), "未找到目标页！");
            // 个人字段、单位字段没有分页标识；有标识的页必须和来源页一致，避免同步到会员信息、代表人信息等页
            Integer targetFlag = targetPage.getFlag();
            if (targetFlag != null && targetFlag != -1) {
                AssertUtils.error(!Objects.equals(targetFlag, sourcePageFlag), "当前页不能同步" + pageName + "字段！");
            }
        }
        XhyGlobalFormConfig formConfig = getGlobalFormConfig(shId);
        Long poolFormId = companyPage ? formConfig.getCompanyPool() : formConfig.getUserPool();
        Map<String, Long> poolRefByProperty = new HashMap<>();
        Map<Long, XhyFormField> poolById = new HashMap<>();
        if (poolFormId != null) {
            for (XhyFormField field : getFields(shId, poolFormId, false)) {
                poolById.put(field.getId(), field);
                if (StringUtils.isNotBlank(field.getFieldProperty())) {
                    poolRefByProperty.putIfAbsent(field.getFieldProperty(), field.getId());
                }
            }
        }
        List<XhyFormField> targetFields = getPageFields(shId, targetFormId, targetPageId);
        Set<String> existKeys = new HashSet<>();
        targetFields.forEach(field -> collectFieldIdentity(existKeys, field));
        Integer maxSort = getMaxSortOrder(shId, targetFormId, targetPageId);
        int sortOrder = maxSort == null ? 0 : maxSort;
        Date now = new Date();
        List<XhyFormField> toInsert = new ArrayList<>();
        for (XhyFormField sourceField : getPageFields(shId, sourceFormId, sourcePage.getId())) {
            if (skipSyncFieldType(sourceField.getParamType())) {
                continue;
            }
            Long refId = resolvePoolRefId(sourceField, poolRefByProperty);
            if (!isApplyInfoField(sourceField, refId)) {
                continue;
            }
            XhyFormField poolField = refId == null ? null : poolById.get(refId);
            XhyFormField copy = buildSyncedField(sourceField, targetFormId, targetPageId, refId, poolField, ++sortOrder, now);
            if (fieldAlreadyExists(existKeys, copy)) {
                sortOrder--;
                // 已经同步过的字段补上字段池的不可删除标记，和手动添加保持一致
                keepPoolFixed(targetFields, copy, poolField);
                continue;
            }
            collectFieldIdentity(existKeys, copy);
            toInsert.add(copy);
        }
        batchInsertField(toInsert);
        return toInsert.size();
    }

    private void collectFieldIdentity(Set<String> existKeys, XhyFormField field) {
        existKeys.add(field.getAnswerMapKey());
        if (StringUtils.isNotBlank(field.getFieldProperty())) {
            existKeys.add("p:" + field.getFieldProperty());
        }
        if (field.getRefId() != null && field.getRefId() > 0) {
            existKeys.add("r:" + field.getRefId());
        }
    }

    private boolean fieldAlreadyExists(Set<String> existKeys, XhyFormField field) {
        if (existKeys.contains(field.getAnswerMapKey())) {
            return true;
        }
        if (StringUtils.isNotBlank(field.getFieldProperty()) && existKeys.contains("p:" + field.getFieldProperty())) {
            return true;
        }
        return field.getRefId() != null && field.getRefId() > 0 && existKeys.contains("r:" + field.getRefId());
    }

    /**
     * 子表单、统计、自动计算依赖页内其他字段，原样复制后引用会失效。
     */
    private boolean skipSyncFieldType(String paramType) {
        return FormFieldTypeEnum.SUB_FORM.getCode().equals(paramType) || FormFieldTypeEnum.STATISTICS.getCode().equals(paramType) || FormFieldTypeEnum.AUTO_CALC.getCode().equals(paramType);
    }

    private Long resolvePoolRefId(XhyFormField sourceField, Map<String, Long> poolRefByProperty) {
        if (sourceField.getRefId() != null && sourceField.getRefId() > 0) {
            return sourceField.getRefId();
        }
        if (StringUtils.isNotBlank(sourceField.getFieldProperty())) {
            return poolRefByProperty.get(sourceField.getFieldProperty());
        }
        return null;
    }

    /**
     * 只同步能挂到个人/单位字段池的字段。申请页上的自定义字段不进入会员资料。
     */
    private boolean isApplyInfoField(XhyFormField sourceField, Long refId) {
        if (refId != null && refId > 0) {
            return true;
        }
        return StringUtils.isNotBlank(sourceField.getFieldProperty());
    }

    /**
     * 入会申请里引用字段时会把 fixed 清掉，姓名、手机号、单位名称因此变成可删除。
     * 手动从字段池添加时保留的是字段池上的 fixed，这里同样以字段池为准。
     */
    private void keepPoolFixed(List<XhyFormField> targetFields, XhyFormField incoming, XhyFormField poolField) {
        if (poolField == null || !Boolean.TRUE.equals(poolField.getFixed())) {
            return;
        }
        XhyFormField target = findSameField(targetFields, incoming);
        if (target == null || Boolean.TRUE.equals(target.getFixed())) {
            return;
        }
        XhyFormField update = new XhyFormField();
        update.setId(target.getId());
        update.setFixed(true);
        update.setUpdateTime(new Date());
        fieldMapper.updateByPrimaryKeySelective(update);
        target.setFixed(true);
    }

    private XhyFormField findSameField(List<XhyFormField> targetFields, XhyFormField incoming) {
        for (XhyFormField target : targetFields) {
            if (StringUtils.isNotBlank(incoming.getFieldProperty()) && incoming.getFieldProperty().equals(target.getFieldProperty())) {
                return target;
            }
            if (incoming.getRefId() != null && incoming.getRefId() > 0 && incoming.getRefId().equals(target.getRefId())) {
                return target;
            }
        }
        return null;
    }

    private XhyFormField buildSyncedField(XhyFormField sourceField, Long targetFormId, Long targetPageId, Long refId, XhyFormField poolField, int sortOrder, Date now) {
        XhyFormField copy = new XhyFormField();
        BeanUtils.copyProperties(sourceField, copy);
        copy.setId(SequenceUtils.getLongSequence());
        copy.setFormId(targetFormId);
        copy.setPageId(targetPageId);
        copy.setRefId(refId != null ? refId : sourceField.getRefId());
        if (poolField != null && poolField.getFixed() != null) {
            copy.setFixed(poolField.getFixed());
        }
        copy.setRefForm(0L);
        copy.setSortOrder(sortOrder);
        copy.setCreateTime(now);
        copy.setUpdateTime(now);
        copy.setDeleted(false);
        copy.setOldId(null);
        copy.setCheckUnique(false);
        copy.setCounterEnable(false);
        copy.setModifyAudit(null);
        copy.setExpertShow(null);
        copy.setAnswerItems(null);
        copy.setOption(copyOptionsWithoutJump(sourceField.getOption()));
        return copy;
    }

    /**
     * 跳题指向的是申请表字段 id，同步后不再保留，避免跳到另一张表单。
     */
    private List<FormOption> copyOptionsWithoutJump(List<FormOption> options) {
        if (CollUtil.isEmpty(options)) {
            return null;
        }
        List<FormOption> copied = JsonUtils.jsonToList(JsonUtils.objectToJson(options), FormOption.class);
        AssertUtils.error(copied == null, "同步字段选项失败！");
        clearOptionJump(copied);
        return copied;
    }

    private void clearOptionJump(List<FormOption> options) {
        if (CollUtil.isEmpty(options)) {
            return;
        }
        for (FormOption option : options) {
            option.setJ(null);
            option.setC(null);
            option.setPage(null);
            clearOptionJump(option.getChildren());
        }
    }

    @Override
    public List<XhyFormField> chosenAbleExpertFields(Integer shId, Long formId) {
        XhyGlobalFormConfig formConfig = getGlobalFormConfig(shId);
        List<XhyFormField> fields = getFields(shId, formId, false);
        Set<String> existKey = fields.stream().map(XhyFormField::getAnswerMapKey).collect(Collectors.toSet());
        List<XhyFormField> expertFields = getFields(shId, formConfig.getExpertForm(), false);
        //移除自定义页的字段
        List<XhyFormPage> pageList = getPageList(shId, formConfig.getExpertForm());
        Map<Long, Integer> pageFlagMap = pageList.stream().collect(Collectors.toMap(XhyFormPage::getId, XhyFormPage::getFlag));
        expertFields.forEach(e -> e.setFlag(pageFlagMap.get(e.getPageId())));
        expertFields.removeIf(e -> e.getFlag() == null || e.getFlag() == -1);
        //移除表单已经添加的字段
        expertFields.removeIf(e -> existKey.contains(e.getAnswerMapKey()));
        expertFields.forEach(e -> {
            e.setFixed(false);
            e.setId(e.getRefId() > 0 ? e.getRefId() : e.getId());
        });
        return expertFields.stream().sorted(Comparator.comparing(XhyFormField::getFlag).thenComparing(XhyFormField::getSortOrder)).collect(Collectors.toList());
    }

    @Override
    public Map<Long, Map<Long, List<FormAnswerItem>>> getFieldAnswers(Integer shId, Long formId, List<Long> recordIds) {
        List<XhyFormAnswer> answerList = getAnsByRecordIds(shId, formId, recordIds);
        //根据recordId分组，当表单有多页时，对应每页存储了多条数据
        Map<Long, List<XhyFormAnswer>> recordMap = answerList.stream().collect(Collectors.groupingBy(XhyFormAnswer::getRecordId));
        //取出每页的答案合并，制作映射
        return recordMap.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue().stream().filter(a -> a.getAnswers() != null).flatMap(a -> a.getAnswers().stream()).filter(f -> CollUtil.isNotEmpty(f.answerItemWithRecordId())).collect(Collectors.toMap(FormFieldBo::getId, FormFieldBo::answerItemWithRecordId, (a, b) -> a))));
    }

    @Override
    public Map<Long, Map<Long, List<FormAnswerItem>>> getMergedSubFormFieldAnswers(Integer shId, Long refFormId, List<Long> recordIds) {
        List<XhyFormAnswer> answerList = getAnsByRecordIds(shId, refFormId, recordIds);
        Map<Long, List<XhyFormAnswer>> recordMap = answerList.stream().collect(Collectors.groupingBy(XhyFormAnswer::getRecordId));
        return recordMap.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, e -> {
            List<FormFieldBo> fieldAnswers = e.getValue().stream().filter(a -> a.getAnswers() != null).flatMap(a -> a.getAnswers().stream()).collect(Collectors.toList());
            return FormAnswerUtils.toFieldAnswerMap(FormAnswerUtils.mergeSubFormFieldAnswers(fieldAnswers));
        }));
    }

    @Override
    public void upsertStaticFieldAnswer(Integer shId, Long formId, Long recordId, StaticFieldPool staticField, List<FormAnswerItem> answer) {
        answerMapper.upsertSingleFieldAnswer(shId, formId, recordId, staticField.getId(), JsonUtils.objectToJson(answer));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void upsertSingleFieldAnswer(XhyFormField field, SingleFieldAnswer fieldAnswer) {
        // 客户端可能把展示文案「至今」原样写回（如开放接口读到展示值后提交），先按字段日期粒度还原成约定值
        FormAnswerUtils.normalizePresentAnswers(fieldAnswer.getAnswers(), field.getParamType(), field.getFormParamLimit());
        XhyFormAnswer answer;
        if (fieldAnswer.getAnswerId() != null) {
            // 按答案 id + 字段所属租户取回，禁止用客户端 answerId 改写其他协会答案
            answer = answerMapper.selectByPrimaryKeyWithTenant(fieldAnswer.getAnswerId(), field.getShId());
            if (answer == null) {
                throw new ValidateException("未找到表单答案！");
            }
        } else {
            Long formId = field.getFormId();
            Long pageId = field.getPageId();
            //如果是引用的字段，formId需要替换成引用字段的formId
            //如果根据字段本身的formId没找到答案
            List<XhyFormAnswer> answerList = getAnsByRecordId(formId, fieldAnswer.getRecordId());
            if (answerList.isEmpty()) {
                //通过引用字段的formId再查一下
                XhyFormField rootField = getRootField(fieldAnswer.getFieldId());
                answerList = getAnsByRecordId(rootField.getFormId(), fieldAnswer.getRecordId());
                if (answerList.isEmpty()) {
                    throw new ValidateException("未找到表单答案！");
                }
                pageId = rootField.getPageId();
            }
            //筛选出字段所在页的答案
            Long finalPageId = pageId;
            List<XhyFormAnswer> pageAnswers = answerList.stream().filter(e -> e.getPageId().equals(finalPageId)).collect(Collectors.toList());
            if (pageAnswers.size() != 1) {
                throw new ValidateException("修改失败！");
            }
            answer = pageAnswers.get(0);
        }
        if (answer == null) {
            throw new ValidateException("参数错误，未找到表单答案！");
        }
        fieldAnswer.setRecordId(answer.getRecordId());
        List<FormAnswerItem> oldAnswers = answer.getAnswer().get(field.getAnswerMapKey());
        if (oldAnswers == null) {
            oldAnswers = answer.getAnswer().getOrDefault(field.getId().toString(), new ArrayList<>());
        }
        //处理选项计数
        dealOptionCounter(field, oldAnswers, fieldAnswer.getAnswers());
        //处理得分
        try {
            dealAnswerScore(answer, oldAnswers, fieldAnswer.getAnswers(), field);
        } catch (Exception e) {
            throw new ValidateException("保存失败，计算得分异常！");
        }
        //处理统计字段
        updateStatAns(field, fieldAnswer);
        //处理跳题
        dealJump(field, fieldAnswer.getAnswers(), answer, oldAnswers);
        //更新答案
        answer.getAnswer().put(field.getAnswerMapKey(), fieldAnswer.getAnswers());
        answer.setUpdateTime(new Date());
        answerMapper.updateByPrimaryKeySelective(answer);
        SpringUtil.publishEvent(MemberModifyEvent.builder().answer(fieldAnswer).build());
    }

    private void dealJump(XhyFormField field, List<FormAnswerItem> newAnswer, XhyFormAnswer answer, List<FormAnswerItem> oldAnswer) {
        if (!FormFieldTypeEnum.supportJump(field.getParamType())) {
            return;
        }
        // 获取旧答案和新答案中选中的选项ID
        Set<String> oldSelectedOptions = getSelectedOptionIds(oldAnswer);
        Set<String> newSelectedOptions = getSelectedOptionIds(newAnswer);
        // 找出被取消选择的选项（旧答案有，新答案没有）
        Set<String> removedOptions = new HashSet<>(oldSelectedOptions);
        removedOptions.removeAll(newSelectedOptions);
        // 处理被取消选择的选项的跳题逻辑
        if (!removedOptions.isEmpty()) {
            clearJumpAnswers(field, removedOptions, answer);
        }
    }

    /**
     * 获取答案中选中的选项ID集合
     */
    private Set<String> getSelectedOptionIds(List<FormAnswerItem> answers) {
        if (CollUtil.isEmpty(answers)) {
            return new HashSet<>();
        }
        return answers.stream().filter(item -> item != null && StringUtils.isNotBlank(item.getBizValue())).map(FormAnswerItem::getBizValue).collect(Collectors.toSet());
    }

    /**
     * 清空跳题答案
     * @param field 当前字段
     * @param removedOptions 被移除的选项ID集合
     * @param answer 答案对象
     */
    private void clearJumpAnswers(XhyFormField field, Set<String> removedOptions, XhyFormAnswer answer) {
        if (CollUtil.isEmpty(field.getOption()) || CollUtil.isEmpty(removedOptions)) {
            return;
        }
        // 获取被移除选项对应的跳题字段ID
        Set<Long> jumpFieldIds = new HashSet<>();
        for (FormOption option : field.getOption()) {
            if (removedOptions.contains(option.getId().toString()) && StringUtils.isNotBlank(option.getJ())) {
                // 解析跳题字段ID（支持多个字段，用逗号分隔）
                String[] jumpIds = option.getJ().split(",");
                for (String jumpId : jumpIds) {
                    try {
                        jumpFieldIds.add(Long.parseLong(jumpId.trim()));
                    } catch (NumberFormatException e) {
                        log.error("解析跳题字段ID失败: {}", jumpId, e);
                    }
                }
            }
        }
        if (jumpFieldIds.isEmpty()) {
            return;
        }
        log.debug("字段 {} 的选项 {} 被移除，需要清空跳题字段 {} 的答案", field.getId(), removedOptions, jumpFieldIds);
        // 获取表单的所有字段信息
        List<XhyFormField> allFields = getFields(answer.getShId(), answer.getFormId(), false);
        Map<Long, XhyFormField> fieldMap = allFields.stream().collect(Collectors.toMap(XhyFormField::getId, e -> e));
        // 递归清空跳题答案
        clearJumpAnswersRecursively(jumpFieldIds, answer, new HashSet<>(), fieldMap);
    }

    /**
     * 递归清空跳题答案
     *
     * @param fieldIds        需要清空的字段ID集合
     * @param answer          答案对象
     * @param processedFields 已处理的字段ID集合，防止循环引用
     * @param fieldMap 字段字典
     */
    private void clearJumpAnswersRecursively(Set<Long> fieldIds, XhyFormAnswer answer, Set<Long> processedFields, Map<Long, XhyFormField> fieldMap) {
        if (CollUtil.isEmpty(fieldIds) || answer == null || answer.getAnswer() == null) {
            return;
        }
        Set<Long> nextJumpFieldIds = new HashSet<>();
        for (Long fieldId : fieldIds) {
            // 防止循环处理
            if (processedFields.contains(fieldId)) {
                continue;
            }
            processedFields.add(fieldId);
            XhyFormField jumpField = fieldMap.get(fieldId);
            if (jumpField == null) {
                continue;
            }
            // 清空当前跳题字段的答案
            String answerMapKey = jumpField.getAnswerMapKey();
            if (answer.getAnswer().containsKey(answerMapKey)) {
                List<FormAnswerItem> jumpAnswers = answer.getAnswer().get(answerMapKey);
                if (CollUtil.isNotEmpty(jumpAnswers)) {
                    log.debug("清空字段 {} 的答案: {}", fieldId, jumpAnswers);
                    answer.getAnswer().put(answerMapKey, new ArrayList<>());
                }
                //处理计数
                dealOptionCounter(jumpField, jumpAnswers, Collections.emptyList());
            }
            // 如果当前跳题字段也支持跳题，需要继续处理其跳题答案
            if (FormFieldTypeEnum.supportJump(jumpField.getParamType()) && CollUtil.isNotEmpty(jumpField.getOption())) {
                // 获取当前跳题字段的所有跳题目标字段ID
                Set<Long> subJumpFieldIds = new HashSet<>();
                for (FormOption option : jumpField.getOption()) {
                    if (StringUtils.isNotBlank(option.getJ())) {
                        String[] subJumpIds = option.getJ().split(",");
                        for (String subJumpId : subJumpIds) {
                            try {
                                subJumpFieldIds.add(Long.parseLong(subJumpId.trim()));
                            } catch (NumberFormatException e) {
                                log.warn("解析子跳题字段ID失败: {}", subJumpId, e);
                            }
                        }
                    }
                }
                nextJumpFieldIds.addAll(subJumpFieldIds);
            }
        }
        // 递归处理下一层跳题
        if (!nextJumpFieldIds.isEmpty()) {
            clearJumpAnswersRecursively(nextJumpFieldIds, answer, processedFields, fieldMap);
        }
    }

    private void dealAnswerScore(XhyFormAnswer answer, List<FormAnswerItem> oldAnswers, List<FormAnswerItem> newAnswers, XhyFormField field) {
        if (Objects.equals(field.getBzType(), FormFieldBzTypeEnum.SCORE.getCode())) {
            if (FormFieldTypeEnum.hasOption(field.getParamType())) {
                // 确保字段的选项列表不为空
                if (field.getOption() == null) {
                    field.setOption(new ArrayList<>(0));
                }
                // 将字段的选项列表转换为T-V映射，用于快速查找得分值
                Map<String, Double> tvMap = field.getOption().stream().filter(o -> o.getV() != null).collect(Collectors.toMap(e -> e.getId().toString(), FormOption::getV));
                // 对答案项的得分进行映射并累加
                Double oldScore = oldAnswers.stream().filter(item -> item != null && CommonUtil.isNotBlank(item.getAnswer())).map(item -> tvMap.getOrDefault(item.getBizValue(), 0.0)).reduce(Double::sum).orElse(0.0);
                Double newScore = newAnswers.stream().filter(item -> item != null && CommonUtil.isNotBlank(item.getAnswer())).map(item -> tvMap.getOrDefault(item.getBizValue(), 0.0)).reduce(Double::sum).orElse(0.0);
                answer.setScore(answer.getScore() - oldScore + newScore);
            } else {
                Double oldScore = oldAnswers.stream().filter(Objects::nonNull).map(item -> Double.parseDouble(item.getAnswer())).reduce(Double::sum).orElse(0.0);
                Double newScore = newAnswers.stream().filter(Objects::nonNull).map(item -> Double.parseDouble(item.getAnswer())).reduce(Double::sum).orElse(0.0);
                answer.setScore(answer.getScore() - oldScore + newScore);
            }
        }
    }

    private void dealOptionCounter(Map<Long, XhyFormField> fieldMap, List<XhyFormAnswer> oldAnswers, List<FormFieldBo> newAnswers) {
        List<XhyFormField> counterFields = fieldMap.values().stream().filter(XhyFormField::getCounterEnable).collect(Collectors.toList());
        if (counterFields.isEmpty()) {
            return;
        }
        Map<Long, List<FormAnswerItem>> oldAnsItemMap = oldAnswers.stream().peek(e -> e.trans2Answers(new ArrayList<>(fieldMap.values()))).flatMap(e -> e.getAnswers().stream()).collect(Collectors.toMap(FormFieldBo::getId, FormFieldBo::getAnswerItems, this::mergeAnswer));
        Map<Long, List<FormAnswerItem>> ansItemMap = newAnswers.stream().collect(Collectors.toMap(FormFieldBo::getId, FormFieldBo::getAnswerItems, this::mergeAnswer));
        counterFields.forEach(e -> {
            List<FormAnswerItem> oldAns = oldAnsItemMap.getOrDefault(e.getId(), new ArrayList<>());
            List<FormAnswerItem> newAns = ansItemMap.getOrDefault(e.getId(), new ArrayList<>());
            dealOptionCounter(e, oldAns, newAns);
        });
    }

    private List<FormAnswerItem> mergeAnswer(List<FormAnswerItem> answerItems, List<FormAnswerItem> answerItems1) {
        answerItems.addAll(answerItems1);
        return answerItems;
    }

    @Override
    public void upsertSingleFieldAnswerByRecordIds(Integer shId, Long formId, List<Long> recordIds, StaticFieldPool staticField, String answer) {
        List<FormAnswerItem> answerItems = Collections.singletonList(new FormAnswerItem(answer));
        answerMapper.upsertSingleFieldAnswerByRecordIds(shId, formId, recordIds, staticField.getId(), JsonUtils.objectToJson(answerItems));
    }

    @Override
    public List<XhyFormAnswer> getByConditions(Integer shId, Long formId, List<SearchFieldVo> conditions) {
        return getByConditions(shId, formId, null, conditions, null);
    }

    @Override
    public List<XhyFormAnswer> getByConditions(Integer shId, Long formId, List<SearchFieldVo> conditions, List<String> resultProperties) {
        return getByConditions(shId, formId, null, conditions, resultProperties);
    }

    @Override
    public List<XhyFormAnswer> getByConditions(Integer shId, Long formId, Long userId, List<SearchFieldVo> conditions, List<String> resultProperties) {
        setStaticFieldId(conditions);
        String result = "*";
        if (CollUtil.isNotEmpty(resultProperties)) {
            result = StringUtils.join(resultProperties, ",");
        }
        return answerMapper.getByConditions(formId, userId, conditions, result);
    }

    private void setStaticFieldId(List<SearchFieldVo> conditions) {
        List<Long> fieldIds = conditions.stream().map(SearchFieldVo::getFieldId).collect(Collectors.toList());
        Map<Long, XhyFormField> fieldMap = getFieldByIds(fieldIds);
        conditions.forEach(e -> {
            XhyFormField formField = fieldMap.getOrDefault(e.getFieldId(), new XhyFormField());
            e.setStaticFieldId(StaticFieldPool.getIdByFieldProperty(formField.getFieldProperty()));
            if (e.getCanVague() == null) {
                //没有配置则赋予默认值
                e.setCanVague(FormFieldTypeEnum.canVague(formField.getParamType()));
            }
            if (FormFieldTypeEnum.REGION.getCode().equals(formField.getParamType()) && StrUtil.isNumeric(e.getKeyword())) {
                e.setKeyword(RegionCache.getDistrictsByCodeLike(Integer.parseInt(e.getKeyword())));
                e.setRegion(true);
            }
            e.setSelect(FormFieldTypeEnum.hasOption(formField.getParamType()));
            e.setParamType(formField.getParamType());
        });
    }

    @Override
    public void setListColumnFormAnswers(Integer shId, Long formId, List<? extends ListColumnItem> columnItems, boolean refIdAsKey) {
        List<Long> recordIds = columnItems.stream().map(ListColumnItem::getId).collect(Collectors.toList());
        if (recordIds.isEmpty()) {
            return;
        }
        //设置列表元素的答案
        Map<Long, Map<Long, List<FormAnswerItem>>> fieldAnswers = getFieldAnswers(shId, formId, recordIds);
        columnItems.forEach(e -> e.setFieldAnswers(fieldAnswers.getOrDefault(e.getId(), new HashMap<>(0))));
        //看是否有引用用户或者单位的字段
        List<Long> subjectIds = columnItems.stream().filter(ListColumnItem::hasRefSubjectFields).map(ListColumnItem::getSubjectId).collect(Collectors.toList());
        if (subjectIds.isEmpty()) {
            return;
        }
        //如果引用了字段，需要查询对应主体的信息，填充字段答案
        SubjectEnum refSubject = columnItems.get(0).formSubject();
        XhyGlobalFormConfig formConfig = getGlobalFormConfig(shId);
        Long refFormId = formConfig.subjectPoolForm(refSubject);
        Map<Long, Map<Long, List<FormAnswerItem>>> refFieldAnswers = getFieldAnswers(shId, refFormId, subjectIds);
        List<XhyFormField> fieldList = getFields(shId, formId, false);
        columnItems.forEach(e -> {
            Map<Long, List<FormAnswerItem>> map = refFieldAnswers.getOrDefault(e.getSubjectId(), new HashMap<>());
            Map<Long, List<FormAnswerItem>> refAnswerMap = fieldList.stream().filter(f -> f.getRefId() > 0 && map.containsKey(f.getRefId())).collect(Collectors.toMap(refIdAsKey ? XhyFormField::getRefId : XhyFormField::getId, f -> map.get(f.getRefId())));
            e.getFieldAnswers().putAll(refAnswerMap);
        });
    }

    @Override
    public List<XhyFormField> chosenAbleCompanyFields(Integer shId, Long formId) {
        XhyGlobalFormConfig formConfig = getGlobalFormConfig(shId);
        List<XhyFormField> fields = getFields(shId, formId, false);
        Set<String> existKey = fields.stream().map(XhyFormField::getAnswerMapKey).collect(Collectors.toSet());
        List<XhyFormField> companyFields = getFields(shId, formConfig.getCompanyPool(), false);
        companyFields.removeIf(e -> existKey.contains(e.getAnswerMapKey()));
        return companyFields;
    }

    @Override
    public Boolean checkUniqueField(Integer shId, Long formId, Long userId, List<FormFieldBo> answers, Long recordId) {
        boolean pass = true;
        List<XhyFormField> fields = getCheckUniqueFields(shId, formId);
        if (CollUtil.isEmpty(fields)) {
            return true;
        }
        Map<Long, XhyFormField> fieldIdMap = fields.stream().collect(Collectors.toMap(XhyFormField::getId, e -> e));
        List<SearchFieldVo> conditions = answers.stream().filter(e -> fieldIdMap.containsKey(e.getId())).map(e -> {
            SearchFieldVo fieldVo = new SearchFieldVo();
            XhyFormField field = fieldIdMap.get(e.getId());
            fieldVo.setSelect(FormFieldTypeEnum.hasOption(field.getParamType()));
            fieldVo.setFieldName(field.getFieldName());
            fieldVo.setFieldId(e.getId());
            if (CollUtil.isNotEmpty(e.getAnswerItems())) {
                if (e.getAnswerItems().get(0).getBizValue() != null) {
                    fieldVo.setOptionId(e.getAnswerItems().get(0).getBizValue());
                }
                if (e.getAnswerItems().get(0).getAnswer() != null) {
                    fieldVo.setKeyword(e.getAnswerItems().get(0).getAnswer());
                }
            }
            fieldVo.setCanVague(false);
            return fieldVo;
        }).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(conditions)) {
            List<XhyFormAnswer> formAnswers = getByConditions(shId, formId, userId, conditions, Lists.newArrayList("id, record_id"));
            if (recordId != null) {
                //如果是编辑表单，则需要将当前记录过滤掉在做比较
                formAnswers = formAnswers.stream().filter(e -> !Objects.equals(e.getRecordId(), recordId)).collect(Collectors.toList());
            }
            pass = CollUtil.isEmpty(formAnswers);
        }
        return pass;
    }

    @Override
    public void saveFormStat(XhyFormStat formStat) {
        //checkStatParam(formStat);
        if (formStat.getId() == null) {
            AssertUtils.error(formStat.getShId() == null, "参数错误");
            AssertUtils.error(formStat.getStatName() == null, "统计名称不能为空");
            //AssertUtils.error(CollUtil.isEmpty(formStat.getGroupFields()), "分组字段不能为空");
            //AssertUtils.error(CollUtil.isEmpty(formStat.getResultFieldConfig()), "统计规则不能为空");
            formStatMapper.insertSelective(formStat);
        } else {
            formStatMapper.updateByPrimaryKeySelective(formStat);
        }
    }

    private void checkStatParam(XhyFormStat formStat) {
        try {
            if (CollUtil.isEmpty(formStat.getGroupFields())) {
                throw new ValidateException("请选择分组字段");
            }
            formStat.getGroupFields().forEach(Long::parseLong);
            if (CollUtil.isNotEmpty(formStat.getResultFieldConfig())) {
                Set<String> resultFieldKeySet = new HashSet<>();
                for (FormStatResultVo e : formStat.getResultFieldConfig()) {
                    Long.parseLong(e.getFieldId());
                    if (!Arrays.asList("avg", "sum", "count", "").contains(e.getStatType())) {
                        throw new ValidateException("参数不合法");
                    }
                    String key = e.getFieldId() + ":" + (e.getStatType() != null ? e.getStatType() : "");
                    if (!resultFieldKeySet.add(key)) {
                        throw new ValidateException("统计结果字段中，同一字段的统计方式不能重复");
                    }
                }
            }
            if (CollUtil.isNotEmpty(formStat.getSecondStatConfig())) {
                Set<String> secondStatKeySet = new HashSet<>();
                for (FormStatResultVo e : formStat.getSecondStatConfig()) {
                    String key = e.getFieldId() + ":" + (e.getStatType() != null ? e.getStatType() : "");
                    if (!secondStatKeySet.add(key)) {
                        throw new ValidateException("二次统计字段中，同一字段的统计方式不能重复");
                    }
                }
            }
            //联合统计校验：字段多选非空、类型白名单、结果列名安全且唯一
            if (CollUtil.isNotEmpty(formStat.getUnionStatConfig())) {
                Set<String> unionResultFieldSet = new HashSet<>();
                for (FormStatResultVo e : formStat.getUnionStatConfig()) {
                    if (CollUtil.isEmpty(e.getFieldIds())) {
                        throw new ValidateException("联合统计字段不能为空");
                    }
                    //参与字段 ID 必须合法
                    e.getFieldIds().forEach(Long::parseLong);
                    if (!UNION_AGG_FUNC_MAP.containsKey(e.getStatType())) {
                        throw new ValidateException("联合统计类型不合法");
                    }
                    if (StrUtil.isBlank(e.getAlias())) {
                        throw new ValidateException("联合统计列名不能为空");
                    }
                    //结果列 key 由前端生成，仅允许字母数字下划线（SQL 列别名安全要求）
                    if (StrUtil.isBlank(e.getResultField()) || !e.getResultField().matches("[A-Za-z0-9_]+")) {
                        throw new ValidateException("联合统计标识不合法");
                    }
                    if (!unionResultFieldSet.add(e.getResultField())) {
                        throw new ValidateException("联合统计结果列不能重复");
                    }
                }
            }
            if (CollUtil.isNotEmpty(formStat.getSortConfig())) {
                formStat.getSortConfig().forEach(e -> {
                    Long.parseLong(e.getFieldId());
                    if (!Arrays.asList("asc", "desc").contains(e.getOrderBy())) {
                        throw new ValidateException("参数不合法");
                    }
                });
            }
        } catch (ValidateException e) {
            throw new BizException(e.getMessage());
        } catch (Exception e) {
            throw new BizException("参数不合法！");
        }
    }

    @Override
    public List<Map<String, Object>> getFormStat(FormStatSearchBo searchBo) {
        XhyFormStat formStat = formStatMapper.selectByPrimaryKeyWithTenant(searchBo.getFormStatId(), searchBo.getShId());
        if (formStat == null) {
            throw new ValidateException("未找到统计报表！");
        }
        //组装筛选条件 传参+表单统计配置
        List<SearchFieldVo> searchConditions = new ArrayList<>();
        if (CollUtil.isNotEmpty(searchBo.getSearchCondition())) {
            searchConditions.addAll(searchBo.getSearchCondition());
        }
        if (CollUtil.isNotEmpty(formStat.getSearchFields())) {
            searchConditions.addAll(formStat.getSearchFields());
        }
        if (CollUtil.isNotEmpty(searchConditions)) {
            setStaticFieldId(searchConditions);
        }
        List<Map<String, Object>> list = answerMapper.getFormStat(searchBo.getShId(), formStat, searchConditions);
        //联合统计：走独立 SQL，按分组字段 merge 到主结果；主 SQL 不受影响
        mergeUnionStat(searchBo.getShId(), formStat, list, searchConditions);
        if (CollUtil.isNotEmpty(list) && CollUtil.isNotEmpty(formStat.getSecondStatConfig())) {
            // 判断排序方向：获取第一个排序配置的排序方向
            // 如果是倒序（desc），第一行（最新日期）应该有环比，最后一行不应该有环比
            // 如果是正序（asc），第一行不应该有环比，最后一行应该有环比
            boolean isDesc = false;
            if (CollUtil.isNotEmpty(formStat.getSortConfig())) {
                String firstOrderBy = formStat.getSortConfig().get(0).getOrderBy();
                isDesc = "desc".equalsIgnoreCase(firstOrderBy);
            }
            for (FormStatResultVo item : formStat.getSecondStatConfig()) {
                if (isDesc) {
                    // 倒序：从第一行开始计算环比，最后一行不计算（因为没有"前一个"数据）
                    for (int i = 0; i < list.size() - 1; i++) {
                        Map<String, Object> curMap = list.get(i);
                        Map<String, Object> lastMap = list.get(i + 1); // 倒序时，前一个数据在下一行
                        double curVal = Double.parseDouble(curMap.getOrDefault(item.getFieldId(), "0").toString());
                        double lastVal = Double.parseDouble(lastMap.getOrDefault(item.getFieldId(), "0").toString());
                        if ("qoq".equalsIgnoreCase(item.getStatType())) {
                            //环比
                            double qoq = lastVal == 0 ? curVal * 100 : (curVal - lastVal) / lastVal * 100;
                            curMap.put(item.getResultField(), BigDecimal.valueOf(qoq).setScale(2, RoundingMode.HALF_UP));
                        } else if ("incr".equalsIgnoreCase(item.getStatType())) {
                            //增量
                            double incr = curVal - lastVal;
                            curMap.put(item.getResultField(), BigDecimal.valueOf(incr).setScale(2, RoundingMode.HALF_UP));
                        }
                    }
                } else {
                    // 正序：从第二行开始计算环比，第一行不计算（因为没有"前一个"数据）
                    for (int i = 1; i < list.size(); i++) {
                        Map<String, Object> curMap = list.get(i);
                        Map<String, Object> lastMap = list.get(i - 1);
                        double curVal = Double.parseDouble(curMap.getOrDefault(item.getFieldId(), "0").toString());
                        double lastVal = Double.parseDouble(lastMap.getOrDefault(item.getFieldId(), "0").toString());
                        if ("qoq".equalsIgnoreCase(item.getStatType())) {
                            //环比
                            double qoq = lastVal == 0 ? curVal * 100 : (curVal - lastVal) / lastVal * 100;
                            curMap.put(item.getResultField(), BigDecimal.valueOf(qoq).setScale(2, RoundingMode.HALF_UP));
                        } else if ("incr".equalsIgnoreCase(item.getStatType())) {
                            //增量
                            double incr = curVal - lastVal;
                            curMap.put(item.getResultField(), BigDecimal.valueOf(incr).setScale(2, RoundingMode.HALF_UP));
                        }
                    }
                }
            }
        }
        return list;
    }

    /**
     * 联合统计支持的类型到底层聚合函数的映射（白名单，防 SQL 注入）
     */
    private static final Map<String, String> UNION_AGG_FUNC_MAP = new HashMap<String, String>() {
        {
            put("union_avg", "avg");
            put("union_sum", "sum");
            put("union_count", "count");
        }
    };

    /**
     * 处理联合统计：为每个联合配置执行一条独立 SQL，按分组字段 merge 到主结果 list
     * <p>每条 SQL 会将多个字段的原始值用 UNION ALL 堆叠后聚合，实现整体（加权）平均/求和/计数
     *
     * @param shId             商会 ID
     * @param formStat         统计配置
     * @param list             主查询结果，将就地写入联合统计列
     * @param searchConditions 筛选条件（复用主查询）
     */
    private void mergeUnionStat(Integer shId, XhyFormStat formStat, List<Map<String, Object>> list, List<SearchFieldVo> searchConditions) {
        if (CollUtil.isEmpty(list) || CollUtil.isEmpty(formStat.getUnionStatConfig())) {
            return;
        }
        List<String> groupFields = formStat.getGroupFields();
        for (FormStatResultVo cfg : formStat.getUnionStatConfig()) {
            //白名单校验聚合函数，防止注入
            String aggFunc = UNION_AGG_FUNC_MAP.get(cfg.getStatType());
            if (aggFunc == null || CollUtil.isEmpty(cfg.getFieldIds()) || StrUtil.isBlank(cfg.getResultField())) {
                continue;
            }
            //结果列别名安全校验，仅允许字母数字下划线
            String resultField = cfg.getResultField();
            if (!resultField.matches("[A-Za-z0-9_]+")) {
                continue;
            }
            List<Map<String, Object>> unionList = answerMapper.getUnionStat(shId, formStat.getFormId(), groupFields, cfg.getFieldIds(), aggFunc, resultField, searchConditions);
            //按分组字段拼 key，映射到联合结果值
            Map<String, Object> keyToResult = new HashMap<>();
            for (Map<String, Object> row : unionList) {
                keyToResult.put(buildGroupKey(groupFields, row), row.get(resultField));
            }
            //将联合结果回填到主 list 的对应行
            for (Map<String, Object> row : list) {
                row.put(resultField, keyToResult.get(buildGroupKey(groupFields, row)));
            }
        }
    }

    /**
     * 根据分组字段值拼接唯一 key，用于主结果与联合统计结果对齐
     */
    private String buildGroupKey(List<String> groupFields, Map<String, Object> row) {
        if (CollUtil.isEmpty(groupFields)) {
            return "";
        }
        return groupFields.stream().map(g -> String.valueOf(row.get(g))).collect(Collectors.joining("\001"));
    }

    @Override
    public XhyFormStat getFormStatById(Integer formStatId) {
        return formStatMapper.selectByPrimaryKey(formStatId);
    }

    @Override
    public List<XhyFormStat> formStatList(Integer shId, Long formId) {
        ZPExample example = new ZPExample(XhyFormStat.class);
        Example.Criteria criteria = example.and().andEqualTo("shId", shId).andEqualTo("deleted", false);
        if (formId != null) {
            criteria.andEqualTo("formId", formId);
        }
        return formStatMapper.selectByExample(example);
    }

    @Override
    public void removeFormStat(Integer id) {
        formStatMapper.logicDeleteById(id);
    }

    @Override
    public List<XhyFormField> getEditableFields(Integer shId, Long formId) {
        ZPExample example = new ZPExample(XhyFormField.class);
        example.or().andEqualTo("formId", formId).andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("editable", 1);
        example.setOrderByClause("sort_order");
        return fieldMapper.selectByExample(example);
    }

    @Override
    public void setFieldRefId(Long formId, Integer shId, SubjectEnum subjectEnum) {
        XhyGlobalFormConfig formConfig = getGlobalFormConfig(shId);
        Long subjectFormId = formConfig.subjectPoolForm(subjectEnum);
        List<XhyFormField> fields = getFields(shId, formId, false);
        List<XhyFormField> subFields = getFields(shId, subjectFormId, false);
        Map<String, Long> subFieldMap = subFields.stream().collect(Collectors.toMap(XhyFormField::getAnswerMapKey, XhyFormField::getId));
        fields.forEach(e -> e.setRefId(subFieldMap.get(e.getAnswerMapKey())));
        if (!fields.isEmpty()) {
            fieldMapper.batchUpdateSelective(fields);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSingleFieldAns(SingleFieldAnswer fieldAnswer, boolean isUserEdit, boolean outerModify) {
        updateSingleFieldAns(fieldAnswer, isUserEdit, outerModify, null);
    }

    @Override
    public void updateSingleFieldAns(SingleFieldAnswer fieldAnswer, boolean isUserEdit, boolean outerModify, Integer shId) {
        XhyFormField field = shId == null ? getFieldById(fieldAnswer.getFieldId()) : getFieldById(fieldAnswer.getFieldId(), shId);
        AssertUtils.error(field == null, "字段不存在");
        if (outerModify && (bizFields().contains(field.getFieldProperty()) || checkFields().contains(field.getFieldProperty()))) {
            throw new ValidateException("调用错误！");
        }
        if (isUserEdit && !field.getEditable()) {
            throw new BizException("该字段无法修改！");
        }
        if (isUserEdit && StaticFieldPool.userEditForbidden(field.getFieldProperty())) {
            throw new BizException("信息无法修改！");
        }
        //修改表单答案
        upsertSingleFieldAnswer(field, fieldAnswer);
        //修改实体表数据
        StaticFieldPool staticField = PROPERTY_MAP.get(field.getFieldProperty());
        //如果字段没有属性值说明是自定义字段
        if (staticField == null || StaticFieldPool.ignoreTableField().contains(field.getFieldProperty())) {
            return;
        }
        //修改实体表数据
        String answer = null;
        if (!fieldAnswer.getAnswers().isEmpty()) {
            FormAnswerItem answerItem = fieldAnswer.getAnswers().get(0);
            answer = StringUtils.isNotBlank(answerItem.getBizValue()) && StaticFieldPool.updateBizValue().contains(staticField.getFieldProperty()) ? answerItem.getBizValue() : answerItem.getAnswer();
        }
        if (!StaticFieldPool.bizFields().contains(field.getFieldProperty())) {
            answerMapper.updateSingleColumnById(field.getShId(), staticField, fieldAnswer.getRecordId(), answer);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateSingleFieldAnsWithoutBiz(SingleFieldAnswer fieldAnswer) {
        XhyFormField field = getFieldById(fieldAnswer.getFieldId());
        AssertUtils.error(field == null, "字段不存在");
        //修改表单答案
        upsertSingleFieldAnswer(field, fieldAnswer);
    }

    /**
     * 数字框单字段更新后，重算同表单内的自动计算字段（子表单场景即该子表单内的统计字段）。
     */
    private void updateStatAns(XhyFormField field, SingleFieldAnswer fieldAnswer) {
        if (!field.getParamType().equals(FormFieldTypeEnum.INPUT_NUM.getCode())) {
            return;
        }
        List<XhyFormField> fields = getFields(field.getShId(), field.getFormId(), false);
        boolean hasStatField = fields.stream().anyMatch(e -> FormFieldTypeEnum.STATISTICS.getCode().equals(e.getParamType()));
        if (!hasStatField) {
            return;
        }
        if (fieldAnswer.getAnswerId() == null) {
            return;
        }
        XhyFormAnswer answer = answerMapper.selectByPrimaryKeyWithTenant(fieldAnswer.getAnswerId(), field.getShId());
        if (answer == null) {
            throw new ValidateException("未找到表单答案！");
        }
        answer.trans2Answers(fields);
        answer.getAnswers().forEach(e -> {
            if (e.getAnswerMapKey().equals(field.getAnswerMapKey())) {
                e.setAnswerItems(fieldAnswer.getAnswers());
            }
        });
        recalcStatisticsFields(answer.getAnswers(), fields, field.getShId(), answer.getRecordId());
        answer.setAnswer(answer.assembleAnswerMap());
        answerMapper.updateByPrimaryKeySelective(answer);
    }

    private void mergeFieldDefsIntoAnswers(List<FormFieldBo> answers, List<XhyFormField> fieldDefs) {
        if (CollUtil.isEmpty(answers) || CollUtil.isEmpty(fieldDefs)) {
            return;
        }
        Map<Long, XhyFormField> defMap = fieldDefs.stream().collect(Collectors.toMap(XhyFormField::getId, Function.identity(), (a, b) -> a));
        answers.forEach(answer -> {
            XhyFormField def = defMap.get(answer.getId());
            if (def == null) {
                return;
            }
            if (StringUtils.isBlank(answer.getParamType())) {
                answer.setParamType(def.getParamType());
            }
            if (answer.getFormParamLimit() == null) {
                answer.setFormParamLimit(def.getFormParamLimit());
            }
        });
    }

    /**
     * 先算子表单每一行（含行内同级引用），再按当前 recordId 做 sum/avg，最后算本级自动计算。
     * 预览请求里带了子表单行就用请求值，否则按 recordId + 子表单 formId 读已保存答案。
     */
    private void recalcStatisticsFields(List<FormFieldBo> answers, List<XhyFormField> fieldDefs, Integer shId, Long recordId) {
        if (CollUtil.isEmpty(answers) || CollUtil.isEmpty(fieldDefs)) {
            return;
        }
        mergeFieldDefsIntoAnswers(answers, fieldDefs);
        Map<Long, BigDecimal> sumByField = new HashMap<>();
        Map<Long, BigDecimal> avgByField = new HashMap<>();
        fillSubFormAggregates(answers, fieldDefs, shId, recordId, sumByField, avgByField);
        applyStatistics(answers, fieldDefs, sumByField, avgByField);
    }

    private void fillSubFormAggregates(List<FormFieldBo> answers, List<XhyFormField> fieldDefs, Integer shId, Long recordId, Map<Long, BigDecimal> sumByField, Map<Long, BigDecimal> avgByField) {
        Set<Long> aggIds = collectAggFieldIds(answers, fieldDefs);
        if (aggIds.isEmpty() || shId == null) {
            return;
        }
        Map<Long, Long> fieldFormIds = new HashMap<>();
        Set<Long> formIds = new LinkedHashSet<>();
        for (XhyFormField field : listFieldsByIds(shId, aggIds)) {
            if (field.getFormId() == null || !FormFieldTypeEnum.STATISTICS.getCode().equals(field.getParamType())) {
                continue;
            }
            fieldFormIds.put(field.getId(), field.getFormId());
            formIds.add(field.getFormId());
        }
        if (formIds.isEmpty()) {
            return;
        }
        Map<Long, List<XhyFormField>> defsByForm = groupFieldsByFormId(listFieldsByFormIds(shId, formIds));
        Map<Long, List<List<FormFieldBo>>> requestRows = readRequestSubRows(answers);
        List<Long> dbFormIds = new ArrayList<>();
        for (Long formId : formIds) {
            if (!requestRows.containsKey(formId)) {
                dbFormIds.add(formId);
            }
        }
        Map<Long, List<List<FormFieldBo>>> dbRows = loadSubFormRows(shId, recordId, dbFormIds, defsByForm);
        for (Long formId : formIds) {
            List<List<FormFieldBo>> rows = requestRows.containsKey(formId) ? requestRows.get(formId) : dbRows.getOrDefault(formId, Collections.emptyList());
            List<Long> targetIds = new ArrayList<>();
            for (Map.Entry<Long, Long> entry : fieldFormIds.entrySet()) {
                if (formId.equals(entry.getValue())) {
                    targetIds.add(entry.getKey());
                }
            }
            accumulateSubRows(rows, defsByForm.getOrDefault(formId, Collections.emptyList()), targetIds, sumByField, avgByField);
        }
    }

    private Set<Long> collectAggFieldIds(List<FormFieldBo> answers, List<XhyFormField> fieldDefs) {
        Map<Long, XhyFormField> defMap = fieldDefs.stream().collect(Collectors.toMap(XhyFormField::getId, Function.identity(), (left, right) -> left));
        Set<Long> ids = new LinkedHashSet<>();
        for (FormFieldBo answer : answers) {
            if (answer == null || !FormFieldTypeEnum.STATISTICS.getCode().equals(answer.getParamType())) {
                continue;
            }
            ids.addAll(StatFormulaUtil.extractAggFieldIds(resolveStatFormula(answer, defMap)));
        }
        return ids;
    }

    private Map<Long, List<List<FormFieldBo>>> readRequestSubRows(List<FormFieldBo> answers) {
        Map<Long, List<List<FormFieldBo>>> rowsByForm = new HashMap<>();
        for (FormFieldBo field : answers) {
            if (field == null || field.getRefForm() == null || !FormFieldTypeEnum.SUB_FORM.getCode().equals(field.getParamType())) {
                continue;
            }
            List<PageFieldBo> subRows = field.getSubFieldAnswers();
            if (subRows == null) {
                continue;
            }
            List<List<FormFieldBo>> rows = new ArrayList<>();
            for (PageFieldBo row : subRows) {
                rows.add(row == null || CollUtil.isEmpty(row.getFields()) ? Collections.emptyList() : row.getFields());
            }
            rowsByForm.put(field.getRefForm(), rows);
        }
        return rowsByForm;
    }

    private Map<Long, List<List<FormFieldBo>>> loadSubFormRows(Integer shId, Long recordId, List<Long> formIds, Map<Long, List<XhyFormField>> defsByForm) {
        Map<Long, List<List<FormFieldBo>>> rowsByForm = new HashMap<>();
        if (CollUtil.isEmpty(formIds) || recordId == null || recordId <= 0) {
            return rowsByForm;
        }
        Map<Long, Map<Integer, List<XhyFormAnswer>>> grouped = new HashMap<>();
        for (XhyFormAnswer answer : getAnswerByFormIds(shId, formIds, recordId)) {
            grouped.computeIfAbsent(answer.getFormId(), key -> new TreeMap<>()).computeIfAbsent(answer.safeIdx(), key -> new ArrayList<>()).add(answer);
        }
        for (Map.Entry<Long, Map<Integer, List<XhyFormAnswer>>> formEntry : grouped.entrySet()) {
            List<XhyFormField> defs = defsByForm.getOrDefault(formEntry.getKey(), Collections.emptyList());
            List<List<FormFieldBo>> rows = new ArrayList<>();
            for (List<XhyFormAnswer> idxAnswers : formEntry.getValue().values()) {
                List<FormFieldBo> row = new ArrayList<>();
                for (XhyFormAnswer answer : idxAnswers) {
                    answer.trans2Answers(defs);
                    if (CollUtil.isNotEmpty(answer.getAnswers())) {
                        row.addAll(answer.getAnswers());
                    }
                }
                rows.add(row);
            }
            rowsByForm.put(formEntry.getKey(), rows);
        }
        return rowsByForm;
    }

    /**
     * 没有行时 sum/avg 都是 0。空值或非数字按 0，行数仍计入平均数分母。
     */
    private void accumulateSubRows(List<List<FormFieldBo>> rows, List<XhyFormField> defs, List<Long> targetIds, Map<Long, BigDecimal> sumByField, Map<Long, BigDecimal> avgByField) {
        Map<Long, BigDecimal> sums = new HashMap<>();
        for (Long targetId : targetIds) {
            sums.put(targetId, BigDecimal.ZERO);
        }
        int count = rows == null ? 0 : rows.size();
        if (rows != null) {
            for (List<FormFieldBo> row : rows) {
                List<FormFieldBo> fields = withMissingStatFields(row, defs);
                applyStatistics(fields, defs, Collections.emptyMap(), Collections.emptyMap());
                for (Long targetId : targetIds) {
                    sums.put(targetId, sums.get(targetId).add(readFieldNumber(fields, targetId)));
                }
            }
        }
        for (Long targetId : targetIds) {
            BigDecimal sum = sums.getOrDefault(targetId, BigDecimal.ZERO);
            sumByField.put(targetId, sum);
            avgByField.put(targetId, count == 0 ? BigDecimal.ZERO : sum.divide(BigDecimal.valueOf(count), 12, RoundingMode.HALF_UP));
        }
    }

    private void applyStatistics(List<FormFieldBo> answers, List<XhyFormField> fieldDefs, Map<Long, BigDecimal> sumByField, Map<Long, BigDecimal> avgByField) {
        if (CollUtil.isEmpty(answers)) {
            return;
        }
        mergeFieldDefsIntoAnswers(answers, fieldDefs);
        Map<Long, XhyFormField> defMap = fieldDefs == null ? Collections.emptyMap() : fieldDefs.stream().collect(Collectors.toMap(XhyFormField::getId, Function.identity(), (left, right) -> left));
        Map<Long, FormFieldBo> statAnswers = new LinkedHashMap<>();
        Map<Long, String> formulas = new HashMap<>();
        Map<Long, Set<Long>> graph = new HashMap<>();
        for (FormFieldBo answer : answers) {
            if (answer == null || answer.getId() == null || !FormFieldTypeEnum.STATISTICS.getCode().equals(answer.getParamType())) {
                continue;
            }
            String formula = resolveStatFormula(answer, defMap);
            if (StringUtils.isBlank(formula)) {
                continue;
            }
            statAnswers.put(answer.getId(), answer);
            formulas.put(answer.getId(), formula);
            graph.put(answer.getId(), new HashSet<>(StatFormulaUtil.extractBareFieldIds(formula)));
        }
        Set<Long> statIds = statAnswers.keySet();
        for (Set<Long> deps : graph.values()) {
            deps.retainAll(statIds);
        }
        Map<Long, BigDecimal> values = buildInputNumValueMap(answers);
        List<Long> order = orderStatFields(graph);
        for (Long fieldId : order) {
            writeStatAnswer(statAnswers.get(fieldId), fieldId, formulas.get(fieldId), values, sumByField, avgByField);
        }
        for (Map.Entry<Long, FormFieldBo> entry : statAnswers.entrySet()) {
            if (!order.contains(entry.getKey())) {
                entry.getValue().setAnswerItems(Collections.singletonList(new FormAnswerItem("0")));
            }
        }
    }

    private void writeStatAnswer(FormFieldBo statAnswer, Long fieldId, String formula, Map<Long, BigDecimal> values, Map<Long, BigDecimal> sumByField, Map<Long, BigDecimal> avgByField) {
        try {
            BigDecimal result = StatFormulaUtil.evaluate(formula, values, sumByField, avgByField);
            values.put(fieldId, result);
            statAnswer.setAnswerItems(Collections.singletonList(new FormAnswerItem(formatStatValue(result))));
        } catch (BizException ex) {
            log.error("recalcStatisticsFields fieldId={}", fieldId, ex);
            values.put(fieldId, BigDecimal.ZERO);
            statAnswer.setAnswerItems(Collections.singletonList(new FormAnswerItem("0")));
        }
    }

    private String resolveStatFormula(FormFieldBo answer, Map<Long, XhyFormField> defMap) {
        FormParamLimit limit = answer.getFormParamLimit();
        if (limit == null) {
            XhyFormField def = defMap.get(answer.getId());
            limit = def == null ? null : def.getFormParamLimit();
        }
        return limit == null ? "" : StringUtils.trimToEmpty(limit.getStatFormula());
    }

    /**
     * 同一级自动计算的依赖顺序。成环的节点不会出现在结果里，调用方据此拒绝保存或按 0 处理。
     */
    private List<Long> orderStatFields(Map<Long, Set<Long>> graph) {
        Map<Long, Integer> indegree = new HashMap<>();
        Map<Long, List<Long>> dependents = new HashMap<>();
        for (Long fieldId : graph.keySet()) {
            indegree.put(fieldId, 0);
            dependents.put(fieldId, new ArrayList<>());
        }
        for (Map.Entry<Long, Set<Long>> entry : graph.entrySet()) {
            for (Long depId : entry.getValue()) {
                if (depId.equals(entry.getKey())) {
                    indegree.merge(entry.getKey(), 1, Integer::sum);
                    continue;
                }
                if (!graph.containsKey(depId)) {
                    continue;
                }
                indegree.merge(entry.getKey(), 1, Integer::sum);
                dependents.get(depId).add(entry.getKey());
            }
        }
        ArrayDeque<Long> ready = new ArrayDeque<>();
        for (Map.Entry<Long, Integer> entry : indegree.entrySet()) {
            if (entry.getValue() == 0) {
                ready.add(entry.getKey());
            }
        }
        List<Long> order = new ArrayList<>();
        while (!ready.isEmpty()) {
            Long fieldId = ready.removeFirst();
            order.add(fieldId);
            for (Long nextId : dependents.getOrDefault(fieldId, Collections.emptyList())) {
                int left = indegree.merge(nextId, -1, Integer::sum);
                if (left == 0) {
                    ready.add(nextId);
                }
            }
        }
        return order;
    }

    /**
     * 请求里的行可能只有已填字段。补上缺失的自动计算定义，才能按行内数字把公式算出来。
     */
    private List<FormFieldBo> withMissingStatFields(List<FormFieldBo> row, List<XhyFormField> defs) {
        List<FormFieldBo> fields = row == null ? new ArrayList<>() : new ArrayList<>(row);
        Set<Long> exists = new HashSet<>();
        for (FormFieldBo field : fields) {
            if (field != null && field.getId() != null) {
                exists.add(field.getId());
            }
        }
        if (defs == null) {
            return fields;
        }
        for (XhyFormField def : defs) {
            if (def.getId() == null || exists.contains(def.getId()) || !FormFieldTypeEnum.STATISTICS.getCode().equals(def.getParamType())) {
                continue;
            }
            FormFieldBo extra = new FormFieldBo();
            extra.setId(def.getId());
            extra.setParamType(def.getParamType());
            extra.setFormParamLimit(def.getFormParamLimit());
            fields.add(extra);
        }
        return fields;
    }

    private BigDecimal readFieldNumber(List<FormFieldBo> row, Long fieldId) {
        if (CollUtil.isEmpty(row) || fieldId == null) {
            return BigDecimal.ZERO;
        }
        for (FormFieldBo field : row) {
            if (field != null && fieldId.equals(field.getId())) {
                return parseDecimal(field.getAnswer());
            }
        }
        return BigDecimal.ZERO;
    }

    private BigDecimal parseDecimal(String raw) {
        if (StringUtils.isBlank(raw)) {
            return BigDecimal.ZERO;
        }
        try {
            return new BigDecimal(raw.trim());
        } catch (NumberFormatException ex) {
            return BigDecimal.ZERO;
        }
    }

    private List<XhyFormField> listFieldsByIds(Integer shId, Collection<Long> fieldIds) {
        if (shId == null || CollUtil.isEmpty(fieldIds)) {
            return Collections.emptyList();
        }
        ZPExample example = new ZPExample(XhyFormField.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andIn("id", new ArrayList<>(fieldIds));
        return fieldMapper.selectByExample(example);
    }

    private List<XhyFormField> listFieldsByFormIds(Integer shId, Collection<Long> formIds) {
        if (shId == null || CollUtil.isEmpty(formIds)) {
            return Collections.emptyList();
        }
        ZPExample example = new ZPExample(XhyFormField.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andIn("formId", new ArrayList<>(formIds));
        return fieldMapper.selectByExample(example);
    }

    private Map<Long, List<XhyFormField>> groupFieldsByFormId(List<XhyFormField> fields) {
        Map<Long, List<XhyFormField>> grouped = new HashMap<>();
        for (XhyFormField field : fields) {
            grouped.computeIfAbsent(field.getFormId(), key -> new ArrayList<>()).add(field);
        }
        return grouped;
    }

    private Map<Long, BigDecimal> buildInputNumValueMap(List<FormFieldBo> answers) {
        Map<Long, BigDecimal> values = new HashMap<>();
        answers.stream().filter(e -> FormFieldTypeEnum.INPUT_NUM.getCode().equals(e.getParamType())).forEach(e -> {
            String raw = StringUtils.trimToEmpty(e.getAnswer());
            if (StringUtils.isBlank(raw) && CollUtil.isNotEmpty(e.getAnswerItems())) {
                raw = StringUtils.trimToEmpty(e.getAnswerItems().get(0).getAnswer());
            }
            if (StringUtils.isBlank(raw)) {
                values.put(e.getId(), BigDecimal.ZERO);
                return;
            }
            try {
                values.put(e.getId(), new BigDecimal(raw));
            } catch (NumberFormatException ex) {
                values.put(e.getId(), BigDecimal.ZERO);
            }
        });
        return values;
    }

    private String formatStatValue(BigDecimal value) {
        if (value == null) {
            return "0";
        }
        BigDecimal normalized = value.setScale(2, RoundingMode.HALF_UP);
        if (normalized.compareTo(BigDecimal.ZERO) == 0) {
            return "0";
        }
        return NumberUtil.decimalFormat("#0.00", normalized);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public XhyFormField upsertSingleFieldAnswer(SingleFieldAnswer fieldAnswer) {
        XhyFormField field = getFieldById(fieldAnswer.getFieldId());
        AssertUtils.error(field == null, "字段不存在");
        //修改表单答案
        upsertSingleFieldAnswer(field, fieldAnswer);
        return field;
    }

    @Override
    public List<XhyFormAnswer> getByConditionsWithRecordIds(Integer shId, Long formId, List<SearchFieldVo> conditions, List<Long> recordIds) {
        List<Long> fieldIds = conditions.stream().map(SearchFieldVo::getFieldId).collect(Collectors.toList());
        Map<Long, XhyFormField> fieldMap = getFieldByIds(fieldIds);
        conditions.forEach(e -> {
            XhyFormField formField = fieldMap.get(e.getFieldId());
            e.setStaticFieldId(StaticFieldPool.getIdByFieldProperty(formField.getFieldProperty()));
        });
        return answerMapper.getByConditionsWithRecordIds(formId, conditions, recordIds);
    }

    private void updateUserInfoByAnswers(XhyFormAnswer formAnswers) {
        if (formAnswers.getUserId() == null) {
            return;
        }
        //更新用户字段答案(引用字段和默认字段)
        List<FormFieldBo> ans = formAnswers.getAnswers().stream().filter(e -> CollUtil.isNotEmpty(e.getAnswerItems()) && (e.getRefId() > 0 || StringUtils.isNotBlank(e.getFieldProperty()))).collect(Collectors.toList());
        Map<String, List<FormAnswerItem>> ansMap = ans.stream().collect(Collectors.toMap(FormFieldBo::getAnswerMapKey, FormFieldBo::getAnswerItems));
        if (!ansMap.containsKey(MOBILE.getId().toString()) && !ansMap.containsKey(ID_CARD.getId().toString())) {
            return;
        }
        //判断表单mobile与user表是否一致
        UserBo user = userReadSpi.getById(formAnswers.getUserId());
        List<FormAnswerItem> mobile = ansMap.get(MOBILE.getId().toString());
        List<FormAnswerItem> idCard = ansMap.get(ID_CARD.getId().toString());
        String uniqKey = mobile == null ? idCard.get(0).getAnswer() : mobile.get(0).getAnswer();
        //不一致就不更新
        if (user == null || user.getMobile() == null || !user.getMobile().equals(uniqKey)) {
            return;
        }
        //引用字段重置id
        ans.forEach(e -> {
            if (e.getRefId() > 0) {
                e.setId(e.getRefId());
            }
        });
        //更新xhy_user表信息
        UserFormDto userFormDto = new UserFormDto();
        userFormDto.setShId(formAnswers.getShId());
        userFormDto.setFormAnswers(ans);
        userFormDto.fillPropertyValues();
        // 用户写入路径会回调表单答案保存（UserWriteService → UserPoolFormSupport → FormService），
        // 直接调用会让表单与用户写服务互注成环；改为提交后事件，由用户侧监听器落库（#4049 环1）
        SpringUtil.publishEvent(new UserPersonInfoSyncEvent(userFormDto, OpEnum.PERSON.getCode(), true, false));
    }

    @Override
    public List<FormPageBo> getBizFormAnswers(BizFormRecordIdComposite composite) {
        Integer shId = composite.getShId();
        AssertUtils.error(composite.getFormId() == null, "表单id不能为空！");
        XhyGlobalFormConfig formConfig = getGlobalFormConfig(shId);
        List<XhyFormPage> pageList = getPageList(shId, composite.getFormId());
        List<XhyFormField> fieldList = getFields(shId, composite.getFormId(), composite.isOnlyShow());
        Map<Long, List<XhyFormField>> fieldMap = fieldList.stream().collect(Collectors.groupingBy(XhyFormField::getPageId));
        Map<Long, List<XhyFormAnswer>> ansMap = getAnsByRecordId(shId, composite.getFormId(), composite.getRecordId());
        return 
        // 如果请求中指定了页面类型（pageFlag），则只返回对应类型的页面
        pageList.stream().filter(e -> composite.getPageFlag() == null || Objects.equals(e.getFlag(), composite.getPageFlag().getSubjectType())).map(e -> buildPageFieldAnswer(shId, composite, e, ansMap, fieldMap.getOrDefault(e.getId(), new ArrayList<>(0)), formConfig)).collect(Collectors.toList());
    }

    @Override
    public XhyFormAnswer getAnswerById(Long answerId) {
        XhyFormAnswer answer = answerMapper.selectByPrimaryKey(answerId);
        if (answer == null) {
            return null;
        }
        List<XhyFormField> fields = formFieldReadSupport.getFormAllFields(answer.getShId(), answer.getFormId());
        answer.trans2Answers(fields);
        return answer;
    }

    /**
     * 根据传入的参数构建并填充一个表单页面业务对象（FormPageBo）。
     * <p>
     * 此方法会根据页面的类型（flag）来决定如何填充页面的答案数据。
     * 1.  如果页面有对应的答案（在ansMap中），则直接使用这些答案。
     * 2.  如果页面没有直接对应的答案，则会根据页面的flag判断是否为特殊的业务字段页面（如个人、企业、会员、联系人信息），
     *     并从相应的"资料池"中获取数据进行填充。
     * 3.  对于联系人这类可能有多条记录的页面，会遍历所有联系人ID并分别为其构建答案。
     * 4.  如果以上情况都不是，则表示这是一个尚未填写的页面，只包含字段定义，不包含答案。
     *
     * @param shId       商会ID
     * @param composite  业务表单记录ID的复合对象，包含了如userId, companyId等
     * @param page       当前的表单页面对象
     * @param ansMap     一个Map，存储了已填写的表单答案，key为页面ID
     * @param fields     当前页面的字段定义列表
     * @param formConfig 全局表单配置，包含了各种资料池的ID
     * @return 返回一个填充了数据（或仅有字段定义）的FormPageBo对象
     */
    private FormPageBo buildPageFieldAnswer(Integer shId, BizFormRecordIdComposite composite, XhyFormPage page, Map<Long, List<XhyFormAnswer>> ansMap, List<XhyFormField> fields, XhyGlobalFormConfig formConfig) {
        FormPageBo pageBo = new FormPageBo();
        BeanUtils.copyProperties(page, pageBo);
        pageBo.setRecordId(composite.getRecordId());
        List<XhyFormAnswer> formAnswers = ansMap.get(page.getId());
        // 查到有表单答案说明是非业务tab（即普通填写的表单页面）
        if (formAnswers != null) {
            List<PageFieldBo> pageFieldBos = formAnswers.stream().map(XhyFormAnswer::toPageFieldAnswerBo).collect(Collectors.toList());
            pageBo.setPageFieldAnswers(pageFieldBos);
        } else if (page.getFlag().equals(SubjectEnum.PERSON_FIELD_FORM.getSubjectType())) {
            // 个人字段表单：从用户资料池获取信息
            XhyFormAnswer answer = getAnsByRecordIdLimitOne(shId, formConfig.getUserPool(), composite.getUserId());
            PageFieldBo pageFieldBo = buildPageFields(answer, fields, 1, composite.getUserId());
            pageBo.setPageFieldAnswers(Collections.singletonList(pageFieldBo));
            pageBo.setRecordId(composite.getUserId());
        } else if (page.getFlag().equals(SubjectEnum.COMPANY_FIELD_FORM.getSubjectType())) {
            // 企业字段表单：从企业资料池获取信息
            XhyFormAnswer answer = getAnsByRecordIdLimitOne(shId, formConfig.getCompanyPool(), composite.getCompanyId());
            PageFieldBo pageFieldBo = buildPageFields(answer, fields, 1, composite.getCompanyId());
            pageBo.setPageFieldAnswers(Collections.singletonList(pageFieldBo));
            pageBo.setRecordId(composite.getCompanyId());
        } else if (page.getFlag().equals(SubjectEnum.MEMBER_FIELD_FORM.getSubjectType())) {
            // 会员字段表单：从会员资料池获取信息
            XhyFormAnswer answer = getAnsByRecordIdLimitOne(shId, formConfig.getMemberPool(), composite.getMemberId());
            PageFieldBo pageFieldBo = buildPageFields(answer, fields, 1, composite.getMemberId());
            pageBo.setPageFieldAnswers(Collections.singletonList(pageFieldBo));
            pageBo.setRecordId(composite.getMemberId());
        } else if (page.getFlag().equals(SubjectEnum.CONTACT_FIELD_FORM.getSubjectType())) {
            // 联系人字段表单：从用户资料池获取多个联系人的信息
            List<XhyFormAnswer> formAnswer = getAnsByRecordIds(shId, formConfig.getUserPool(), composite.getContactIds());
            Map<Long, XhyFormAnswer> answerMap = formAnswer.stream().collect(Collectors.toMap(XhyFormAnswer::getRecordId, e -> e));
            AtomicInteger idx = new AtomicInteger(1);
            // 为每个联系人构建一个PageFieldBo
            List<PageFieldBo> fieldAnswerBos = composite.getContactIds().stream().map(e -> buildPageFields(answerMap.get(e), fields, idx.getAndIncrement(), e)).collect(Collectors.toList());
            // 如果没有联系人信息，则创建一个只包含字段定义的空答案，并标记为无答案
            if (fieldAnswerBos.isEmpty()) {
                PageFieldBo pageFieldBo = getPageFields(fields);
                fieldAnswerBos = Collections.singletonList(pageFieldBo);
            }
            pageBo.setPageFieldAnswers(fieldAnswerBos);
        } else {
            // 对于没有答案且非业务字段的普通页面，只返回字段定义
            PageFieldBo pageFieldBo = getPageFields(fields);
            pageFieldBo.setRecordId(composite.getRecordId());
            pageBo.setPageFieldAnswers(Collections.singletonList(pageFieldBo));
        }
        return pageBo;
    }

    /**
     * 辅助方法：根据单个表单答案和字段定义列表，构建一个带有完整字段和答案的PageFieldBo对象。
     * 这个方法将答案（XhyFormAnswer）中的数据项（FormAnswerItem）匹配到对应的字段（XhyFormField）上。
     *
     * @param formAnswer 单个记录的表单答案
     * @param fields     该页面对应的所有字段定义
     * @param idx        当前答案在页面中的索引（用于支持页面内有多条记录的情况，如联系人）
     * @param recordId
     * @return 返回一个组装好的PageFieldBo对象
     */
    private PageFieldBo buildPageFields(XhyFormAnswer formAnswer, List<XhyFormField> fields, int idx, Long recordId) {
        if (formAnswer == null) {
            PageFieldBo pageFields = getPageFields(fields);
            pageFields.setRecordId(recordId);
            return pageFields;
        }
        Map<String, List<FormAnswerItem>> realedAnswerItemMap = formAnswer.answerKeyItemMap();
        List<FormFieldBo> fieldBoList = fields.stream().map(f -> {
            FormFieldBo fieldBo = f.trans2Bo();
            fieldBo.setAnswerId(formAnswer.getId());
            fieldBo.setAnswerItems(realedAnswerItemMap.get(f.getAnswerMapKey()));
            return fieldBo;
        }).collect(Collectors.toList());
        PageFieldBo pageFieldBo = formAnswer.toPageFieldAnswerBo();
        pageFieldBo.setFields(fieldBoList);
        pageFieldBo.setIdx(idx);
        return pageFieldBo;
    }

    private PageFieldBo getPageFields(List<XhyFormField> fieldMap) {
        List<FormFieldBo> fieldBoList = fieldMap.stream().map(XhyFormField::trans2Bo).collect(Collectors.toList());
        PageFieldBo pageFieldBo = new PageFieldBo();
        pageFieldBo.setFields(fieldBoList);
        pageFieldBo.setIdx(1);
        return pageFieldBo;
    }

    @Override
    public String exportByColumn(FormExportDto formExportDto) {
        FormExportResult result = getExportDataByColumn(formExportDto);
        return uploadToCos(formExportDto, result);
    }

    private FormExportResult getExportDataByColumn(FormExportDto exportDto) {
        AssertUtils.error(exportDto.getColumnConfigs() == null, "导出表头不能为空！");
        // 1. 数据准备
        Integer shId = exportDto.getShId();
        List<Long> recordIds = exportDto.getRecordIds();
        Long formId = exportDto.getFormId();
        List<XhyFormAnswer> answersList = getAnswers(shId, formId, recordIds);
        //refFormId -> recordId -> list<XhyFormAnswer>
        List<Long> refFormIds = exportDto.getColumnConfigs().stream().filter(e -> e.getRefForm() != null && e.getRefForm() > 0).map(FormFieldBo::getRefForm).collect(Collectors.toList());
        List<XhyFormField> subFields = getFieldsByFormIds(shId, refFormIds, false);
        //设置子表单
        Map<Long, List<FormFieldBo>> subFormFieldMap = subFields.stream().map(XhyFormField::trans2Bo).collect(Collectors.groupingBy(FormFieldBo::getFormId));
        exportDto.getColumnConfigs().forEach(e -> {
            if (e.getRefForm() != null && e.getRefForm() > 0) {
                e.setSubFormAnswers(subFormFieldMap.get(e.getRefForm()));
            }
        });
        Map<Long, Map<Long, List<XhyFormAnswer>>> subFormAnswers = refFormIds.stream().map(e -> getAnsByFormId(shId, e)).flatMap(Collection::stream).collect(Collectors.groupingBy(XhyFormAnswer::getFormId, Collectors.groupingBy(XhyFormAnswer::getRecordId)));
        // 2. 行数据组装：按行数据来源拆成两条独立私有路径，避免开关判断混在主循环中
        Map<Long, List<XhyFormAnswer>> recordAnswerMap = answersList.stream().collect(Collectors.groupingBy(XhyFormAnswer::getRecordId));
        if (exportDto.isExportRowsByBizProps()) {
            // 按 bizProps 逐条成行（同一 recordId 可出现多行），供同一报名记录多条业务结果各导一行
            return buildExportByBizProps(exportDto, recordAnswerMap, subFormAnswers);
        }
        // 普通导出（默认）：行数由 recordIds 决定，业务列按 recordId 去重取唯一 bizProp，保持原有行为
        return buildExportByRecordIds(exportDto, recordIds, recordAnswerMap, subFormAnswers);
    }

    /**
     * 普通导出路径（exportRowsByBizProps 关闭，默认）：行数由 recordIds 决定，
     * 同一 recordId 对应多条 bizProps 时只取第一条（与原逻辑一致）
     */
    private FormExportResult buildExportByRecordIds(FormExportDto exportDto, List<Long> recordIds, Map<Long, List<XhyFormAnswer>> recordAnswerMap, Map<Long, Map<Long, List<XhyFormAnswer>>> subFormAnswers) {
        Map<Long, ExportBizProp> recordBizPropMap = CollUtil.isEmpty(exportDto.getBizProps()) ? Collections.emptyMap() : exportDto.getBizProps().stream().collect(Collectors.toMap(ExportBizProp::getId, Function.identity(), (a, b) -> a));
        List<Long> exportRecordIds = CollUtil.isNotEmpty(recordIds) ? recordIds : new ArrayList<>(recordAnswerMap.keySet());
        Map<String, String> attachments = new HashMap<>();
        AtomicInteger rowIdx = new AtomicInteger(0);
        List<Object> orderedMergeGroupKeys = null;
        if (CollUtil.isNotEmpty(exportDto.getMergeGroupKeyByRecordId())) {
            orderedMergeGroupKeys = new ArrayList<>();
        }
        // 无表单答案也保留行（后台导入/未填表常见）
        List<List<Object>> data = new ArrayList<>();
        for (Long recordId : exportRecordIds) {
            List<XhyFormAnswer> recordAnswers = recordAnswerMap.getOrDefault(recordId, Collections.emptyList());
            rowIdx.incrementAndGet();
            ExportBizProp exportBizProp = recordBizPropMap.get(recordId);
            data.add(CollUtil.isEmpty(recordAnswers) ? buildBizOnlyRowData(recordId, exportDto, rowIdx, attachments, exportBizProp) : buildRowData(recordAnswers, exportDto, rowIdx, subFormAnswers, attachments, exportBizProp));
            if (orderedMergeGroupKeys != null) {
                Object key = exportDto.getMergeGroupKeyByRecordId().get(recordId);
                orderedMergeGroupKeys.add(key != null ? String.valueOf(key) : ("user:" + recordId));
            }
        }
        return assembleExportResult(exportDto, data, attachments, orderedMergeGroupKeys);
    }

    /**
     * 按 bizProps 逐条成行导出（exportRowsByBizProps 开启）：一条 bizProps 对应一行，
     * 行的 recordId 取该条 bizProps 的 id、业务列取该条自身；同一 recordId 可出现多行
     * （如一人多次考试/补考），调用方需保证 bizProps 元素及其 id 非空
     */
    private FormExportResult buildExportByBizProps(FormExportDto exportDto, Map<Long, List<XhyFormAnswer>> recordAnswerMap, Map<Long, Map<Long, List<XhyFormAnswer>>> subFormAnswers) {
        Map<String, String> attachments = new HashMap<>();
        AtomicInteger rowIdx = new AtomicInteger(0);
        List<Object> orderedMergeGroupKeys = null;
        if (CollUtil.isNotEmpty(exportDto.getMergeGroupKeyByRecordId())) {
            orderedMergeGroupKeys = new ArrayList<>();
        }
        List<List<Object>> data = new ArrayList<>();
        for (ExportBizProp bizProp : exportDto.getBizProps()) {
            Long recordId = bizProp.getId();
            List<XhyFormAnswer> recordAnswers = recordAnswerMap.getOrDefault(recordId, Collections.emptyList());
            rowIdx.incrementAndGet();
            data.add(CollUtil.isEmpty(recordAnswers) ? buildBizOnlyRowData(recordId, exportDto, rowIdx, attachments, bizProp) : buildRowData(recordAnswers, exportDto, rowIdx, subFormAnswers, attachments, bizProp));
            if (orderedMergeGroupKeys != null) {
                Object key = exportDto.getMergeGroupKeyByRecordId().get(recordId);
                orderedMergeGroupKeys.add(key != null ? String.valueOf(key) : ("user:" + recordId));
            }
        }
        return assembleExportResult(exportDto, data, attachments, orderedMergeGroupKeys);
    }

    /**
     * 组装导出结果（写数据行 + 合并分组键），两条导出路径共用
     */
    private FormExportResult assembleExportResult(FormExportDto exportDto, List<List<Object>> data, Map<String, String> attachments, List<Object> orderedMergeGroupKeys) {
        FormExportResult result = buildExportDataDto(exportDto, data, new ArrayList<>(0), attachments);
        result.setMergeGroupKeys(orderedMergeGroupKeys);
        result.setMergeColumnHeaders(exportDto.getMergeColumnHeaders());
        return result;
    }

    /**
     * 无表单答案时仍导出业务列 + 自定义列（参会者后台导入等场景）
     */
    private List<Object> buildBizOnlyRowData(Long recordId, FormExportDto formExportDto, AtomicInteger rowIdx, Map<String, String> attachments, ExportBizProp exportBizProp) {
        List<Object> rowData = new ArrayList<>();
        if (formExportDto.isNeedSerialNo()) {
            rowData.add(String.valueOf(rowIdx.get()));
        }
        Map<String, String> propValueMap = exportBizProp == null ? Collections.emptyMap() : exportBizProp.getPropValueMap();
        String username = exportBizProp == null ? null : exportBizProp.getUsername();
        String idCard = exportBizProp == null ? null : exportBizProp.getIdCard();
        for (FormFieldBo formField : formExportDto.getColumnConfigs()) {
            String attachmentFileName = genAttachmentFileName(rowIdx, formField.getFieldName(), username, idCard, null);
            if (propValueMap.containsKey(formField.getFieldProperty())) {
                String value = propValueMap.get(formField.getFieldProperty());
                if ("signPic".equals(formField.getFieldProperty())) {
                    rowData.add(StringUtils.isBlank(value) ? null : buildSignPicCellData(cosClientUtils.getFileBytesFromUrl(value)));
                } else {
                    rowData.add(value);
                }
            } else if (CollUtil.isNotEmpty(formField.getSubFormAnswers())) {
                for (FormFieldBo ignored : formField.getSubFormAnswers()) {
                    FormAnswerUtils.dealRowData(attachments, rowData, null, attachmentFileName, false);
                }
            } else {
                FormAnswerUtils.dealRowData(attachments, rowData, null, attachmentFileName, false);
            }
        }
        if (CollUtil.isNotEmpty(formExportDto.getCustomerData())) {
            rowData.addAll(formExportDto.getCustomerData().getOrDefault(recordId, new ArrayList<>()));
        }
        return rowData;
    }

    private List<Object> buildRowData(List<XhyFormAnswer> answers, FormExportDto formExportDto, AtomicInteger rowIdx, Map<Long, Map<Long, List<XhyFormAnswer>>> subFormAnswers, Map<String, String> attachments, ExportBizProp exportBizProp) {
        XhyFormAnswer formAnswer = answers.get(0);
        Long recordId = formAnswer.getRecordId();
        List<Object> rowData = new ArrayList<>();
        if (formExportDto.isNeedSerialNo()) {
            rowData.add(String.valueOf(rowIdx.get()));
        }
        Map<String, String> propValueMap = exportBizProp == null ? Collections.emptyMap() : exportBizProp.getPropValueMap();
        String username = exportBizProp == null ? null : exportBizProp.getUsername();
        String idCard = exportBizProp == null ? null : exportBizProp.getIdCard();
        // 合并同一字段的所有答案
        Map<Long, List<FormFieldBo>> ansMap = answers.stream().flatMap(e -> e.getAnswers().stream()).collect(Collectors.groupingBy(FormFieldBo::getId));
        Map<Long, FormFieldBo> formAnswerMap = new HashMap<>(ansMap.size());
        for (Map.Entry<Long, List<FormFieldBo>> entry : ansMap.entrySet()) {
            List<FormAnswerItem> answerItemList = entry.getValue().stream().flatMap(e -> e.getAnswerItems().stream()).collect(Collectors.toList());
            FormFieldBo fieldAnswer = entry.getValue().get(0);
            //处理子表单答案
            if (fieldAnswer.getRefForm() != null && fieldAnswer.getRefForm() > 0) {
                List<FormFieldBo> subAnswers = getSubAnswers(subFormAnswers, fieldAnswer, recordId, formExportDto);
                fieldAnswer.setSubFormAnswers(subAnswers);
            } else {
                fieldAnswer.setAnswerItems(answerItemList);
            }
            formAnswerMap.put(entry.getKey(), fieldAnswer);
        }
        for (FormFieldBo formField : formExportDto.getColumnConfigs()) {
            FormFieldBo answer = formAnswerMap.get(formField.getId());
            String attachmentFileName = genAttachmentFileName(rowIdx, formField.getFieldName(), username, idCard, null);
            if (propValueMap.containsKey(formField.getFieldProperty())) {
                String value = propValueMap.get(formField.getFieldProperty());
                if ("signPic".equals(formField.getFieldProperty())) {
                    rowData.add(StringUtils.isBlank(value) ? null : buildSignPicCellData(cosClientUtils.getFileBytesFromUrl(value)));
                } else {
                    rowData.add(value);
                }
            } else if (CollUtil.isNotEmpty(formField.getSubFormAnswers())) {
                Map<String, FormFieldBo> subAnswerMap = answer == null || answer.getSubFormAnswers() == null ? new HashMap<>() : answer.getSubFormAnswers().stream().collect(Collectors.toMap(FormFieldBo::getAnswerMapKey, e -> e));
                for (FormFieldBo subFormAnswer : formField.getSubFormAnswers()) {
                    answer = subAnswerMap.get(subFormAnswer.getAnswerMapKey());
                    if (answer == null) {
                        // 占位，避免子表列与表头列数不一致导致后续订单列错位
                        FormAnswerUtils.dealRowData(attachments, rowData, null, attachmentFileName, false);
                        continue;
                    }
                    attachmentFileName = genAttachmentFileName(rowIdx, answer.getFieldName(), username, idCard, null);
                    FormAnswerUtils.dealRowData(attachments, rowData, answer, attachmentFileName, false);
                }
            } else {
                FormAnswerUtils.dealRowData(attachments, rowData, answer, attachmentFileName, false);
            }
        }
        if (CollUtil.isNotEmpty(formExportDto.getCustomerData())) {
            rowData.addAll(formExportDto.getCustomerData().getOrDefault(recordId, new ArrayList<>()));
        }
        return rowData;
    }

    private String uploadToCos(FormExportDto formExportDto, FormExportResult result) {
        if (!result.isNeedAttachments()) {
            byte[] bytes = FormExportUtils.writeFormExcel(result);
            return cosClientUtils.uploadFile(bytes, formExportDto.getShId(), result.getTitle(), CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
        } else {
            return cosClientUtils.uploadZipCos(result.getShId(), formExportDto.getExportTitle(), Lists.newArrayList(result), formExportDto.getTaskId());
        }
    }

    /**
     * 签到图片四周留白（像素）：EasyExcel 默认把 byte[] 图片锚定并铺满整个单元格，
     * 图片会盖住单元格框线；留出边距后框线可见。
     */
    private static final int SIGN_PIC_CELL_MARGIN_PX = 3;

    /**
     * 构造签到图片单元格：用带锚点偏移的 WriteCellData 代替裸 byte[]，
     * 让图片在单元格内四周各留 {@link #SIGN_PIC_CELL_MARGIN_PX} 像素。
     */
    private WriteCellData<?> buildSignPicCellData(byte[] imageBytes) {
        WriteCellData<Void> cellData = new WriteCellData<>(imageBytes);
        if (cellData.getImageDataList() == null) {
            return cellData;
        }
        for (ImageData imageData : cellData.getImageDataList()) {
            imageData.setLeft(SIGN_PIC_CELL_MARGIN_PX);
            imageData.setTop(SIGN_PIC_CELL_MARGIN_PX);
            imageData.setRight(SIGN_PIC_CELL_MARGIN_PX);
            imageData.setBottom(SIGN_PIC_CELL_MARGIN_PX);
        }
        return cellData;
    }

    /**
     * 导出表单数据
     * @param formExportDto 导出参数dto
     * @return url
     */
    @Override
    public String exportExcel(FormExportDto formExportDto) {
        FormExportResult result = formExportDataByPage(formExportDto);
        return uploadToCos(formExportDto, result);
    }

    @Override
    public FormExportResult formExportDataByPage(FormExportDto formExportDto) {
        // 1. 数据准备
        Integer shId = formExportDto.getShId();
        List<Long> recordIds = formExportDto.getRecordIds();
        Long formId = formExportDto.getFormId();
        List<XhyFormAnswer> answersList = getAnswers(shId, formId, recordIds);
        if (CollUtil.isNotEmpty(recordIds) && CollUtil.isEmpty(answersList)) {
            throw new ValidateException("暂无数据！");
        }
        Map<Long, UserBo> userMap = getUserMap(answersList);
        List<XhyFormField> fieldList = this.getFields(shId, formId, true);
        List<PageFieldBo> pageFiledList = genPageFiledList(shId, formId, fieldList, formExportDto);
        //refFormId -> recordId -> list<XhyFormAnswer>
        Map<Long, Map<Long, List<XhyFormAnswer>>> subFormAnswers = getSubFormAnswers(shId, subFormRefIds(fieldList, formExportDto));
        boolean hasScore = fieldList.stream().anyMatch(e -> FormFieldBzTypeEnum.SCORE.getCode().equals(e.getBzType()));
        formExportDto.setHasScore(hasScore);
        AtomicInteger rowIdx = new AtomicInteger(0);
        Map<String, String> attachments = new HashMap<>();
        List<List<XhyFormAnswer>> answerList = groupAndSortAnswers(answersList, recordIds);
        //填充引用的user字段
        fillUserAnswer(shId, formExportDto.getRecordUserIdMap(), answerList, pageFiledList);
        // 2. 数据主循环。多份按份往下加行，列数与原来一致
        List<List<Object>> data = new ArrayList<>();
        List<int[]> verticalMerges = new ArrayList<>();
        int dataRow = 0;
        for (List<XhyFormAnswer> recordAnswers : answerList) {
            if (recordAnswers.isEmpty()) continue;
            Long recordId = recordAnswers.get(0).getRecordId();
            Long subOwnerId = formExportDto.getRecordUserIdMap() == null ? null : formExportDto.getRecordUserIdMap().get(recordId);
            int copies = formExportDto.isSplitAnswerByCopy() ? recordCopyCount(recordAnswers, subFormAnswers, recordId, subOwnerId) : 1;
            if (copies > 1) {
                addSingleValueMerges(verticalMerges, dataRow, copies, recordAnswers, formExportDto, subFormAnswers, pageFiledList, recordId, subOwnerId);
            }
            for (int copy = 1; copy <= copies; copy++) {
                data.add(buildRowData(recordAnswers, userMap, formExportDto, rowIdx, subFormAnswers, pageFiledList, attachments, copy));
            }
            dataRow += copies;
        }
        // 3. 组装返回对象。不是多份的列，把这条申报拆出的几行合并成一个格子
        FormExportResult result = buildExportDataDto(formExportDto, data, pageFiledList, attachments);
        result.setVerticalMerges(verticalMerges);
        return result;
    }

    private void fillUserAnswer(Integer shId, Map<Long, Long> recordUserIdMap, List<List<XhyFormAnswer>> answersList, List<PageFieldBo> pageFiledList) {
        if (CollUtil.isEmpty(recordUserIdMap)) {
            return;
        }
        PageFieldBo userPage = pageFiledList.stream().filter(e -> e.getFlag().equals(SubjectEnum.PERSON_FIELD_FORM.getSubjectType())).findAny().orElse(null);
        if (userPage == null) {
            return;
        }
        XhyGlobalFormConfig formConfig = getGlobalFormConfig(shId);
        List<XhyFormAnswer> answerList = getAnsByRecordIds(shId, formConfig.getUserPool(), new ArrayList<>(recordUserIdMap.values()));
        Map<Long, XhyFormAnswer> answerMap = answerList.stream().collect(Collectors.toMap(XhyFormAnswer::getRecordId, e -> e));
        answersList.forEach(e -> {
            Long recordId = e.get(0).getRecordId();
            XhyFormAnswer userAnswer = answerMap.get(recordUserIdMap.get(recordId));
            //移除获取过user的记录
            recordUserIdMap.remove(recordId);
            if (userAnswer != null) {
                Map<String, List<FormAnswerItem>> userFieldAnswerMap = userAnswer.getAnswers().stream().collect(Collectors.toMap(FormFieldBo::getAnswerMapKey, FormFieldBo::getAnswerItems));
                List<FormFieldBo> pageAnswers = userPage.getFields().stream().map(f -> {
                    FormFieldBo copy = new FormFieldBo();
                    BeanUtils.copyProperties(f, copy);
                    copy.setAnswerItems(userFieldAnswerMap.get(f.getAnswerMapKey()));
                    return copy;
                }).collect(Collectors.toList());
                userAnswer.setRecordId(recordId);
                userAnswer.setPageId(userPage.getId());
                userAnswer.setAnswers(pageAnswers);
                e.add(userAnswer);
            }
        });
        //如果map还剩数据，说明主体表单没有答案，此时需要把user的信息添加到导出数据
        for (Map.Entry<Long, Long> entry : recordUserIdMap.entrySet()) {
            XhyFormAnswer userAnswer = answerMap.get(entry.getValue());
            if (userAnswer != null) {
                Map<String, List<FormAnswerItem>> userFieldAnswerMap = userAnswer.getAnswers().stream().collect(Collectors.toMap(FormFieldBo::getAnswerMapKey, FormFieldBo::getAnswerItems));
                List<FormFieldBo> pageAnswers = userPage.getFields().stream().map(f -> {
                    FormFieldBo copy = new FormFieldBo();
                    BeanUtils.copyProperties(f, copy);
                    copy.setAnswerItems(userFieldAnswerMap.get(f.getAnswerMapKey()));
                    return copy;
                }).collect(Collectors.toList());
                userAnswer.setRecordId(entry.getKey());
                userAnswer.setPageId(userPage.getId());
                userAnswer.setAnswers(pageAnswers);
                answersList.add(Collections.singletonList(userAnswer));
            }
        }
    }

    // 组装每一行数据
    private List<Object> buildRowData(List<XhyFormAnswer> answers, Map<Long, UserBo> userMap, FormExportDto formExportDto, AtomicInteger rowIdx, Map<Long, Map<Long, List<XhyFormAnswer>>> subFormAnswers, List<PageFieldBo> pageFiledList, Map<String, String> attachments, int copyIndex) {
        XhyFormAnswer formAnswer = answers.get(0);
        Long recordId = formAnswer.getRecordId();
        List<Object> rowData = new ArrayList<>();
        // 获取用户信息
        UserBo user = userMap.getOrDefault(formAnswer.getUserId(), new UserBo());
        // 用户信息补全
        fillUserInfo(answers, user);
        //如果需要导出提交信息 添加默认表头值（序号、姓名、单位、手机号、提交时间）
        if (formExportDto.getNeedCommitInfo()) {
            // 同一条申报拆出的多行共用一个序号
            if (copyIndex <= 1) {
                rowIdx.incrementAndGet();
            }
            rowData.add(String.valueOf(rowIdx.get()));
            rowData.add(user.getUsername());
            rowData.add(user.getCompanyName());
            rowData.add(user.getMobile());
            //表单创建时间可能与提交时间不一致 获取准确的提交时间
            Date submitTime = formAnswer.getCreateTime();
            if (CollUtil.isNotEmpty(formExportDto.getRecordExportMetaMap())) {
                Date declareTime = formExportDto.getRecordExportMetaMap().getOrDefault(recordId, new ExportMetaDto()).getSubmitTime();
                if (declareTime != null) {
                    submitTime = declareTime;
                }
            }
            rowData.add(DateUtil.format(submitTime, "yyyy-MM-dd HH:mm:ss"));
        }
        if (formExportDto.isHasScore()) {
            rowData.add(String.valueOf(answers.stream().filter(Objects::nonNull).map(XhyFormAnswer::getScore).reduce(0.0, Double::sum)));
        }
        // 先按份抄出答案。后面合并会改掉第一份字段上的 answerItems
        Map<Long, Map<Integer, FormFieldBo>> answerByCopy = formExportDto.isSplitAnswerByCopy() ? indexAnswersByCopy(answers) : Collections.emptyMap();
        // 合并同一字段的所有答案
        Map<Long, List<FormFieldBo>> ansMap = answers.stream().flatMap(e -> e.getAnswers().stream()).collect(Collectors.groupingBy(FormFieldBo::getId));
        Map<Long, FormFieldBo> formAnswerMap = new HashMap<>(ansMap.size());
        for (Map.Entry<Long, List<FormFieldBo>> entry : ansMap.entrySet()) {
            List<FormAnswerItem> answerItemList = entry.getValue().stream().flatMap(e -> e.getAnswerItems().stream()).collect(Collectors.toList());
            FormFieldBo fieldAnswer = entry.getValue().get(0);
            // 子表单按份拆行时不能合并。合并会把各份答案写进第一份的字段对象，第一行就会拼在一起
            if (fieldAnswer.getRefForm() != null && fieldAnswer.getRefForm() > 0 && !formExportDto.isSplitAnswerByCopy()) {
                List<FormFieldBo> subAnswers = getSubAnswers(subFormAnswers, fieldAnswer, recordId, formExportDto);
                fieldAnswer.setSubFormAnswers(subAnswers);
            } else if (fieldAnswer.getRefForm() == null || fieldAnswer.getRefForm() <= 0) {
                fieldAnswer.setAnswerItems(answerItemList);
            }
            formAnswerMap.put(entry.getKey(), fieldAnswer);
        }
        for (PageFieldBo pageFieldDto : pageFiledList) {
            for (FormFieldBo formField : pageFieldDto.getFields()) {
                // 子页独有字段列只对归属申报类型的记录取值；其他类型必须占一格写空，
                // 不能跳过，否则该行后续单元格整体左移与表头错位
                FormFieldBo answer = answerOfColumn(formField, recordId, formExportDto, formAnswerMap);
                // 主体目录名称
                String declarer = formExportDto.getRecordExportMetaMap() == null ? null : formExportDto.getRecordExportMetaMap().getOrDefault(recordId, new ExportMetaDto()).getDeclarerDirectoryName();
                String attachmentFileName = genAttachmentFileName(rowIdx, formField.getFieldName(), user.getUsername(), user.getCompanyName(), declarer);
                if (formExportDto.isSplitAnswerByCopy()) {
                    writeSplitCopyCells(rowData, attachments, rowIdx, formExportDto, recordId, formField, answerByCopy, subFormAnswers, user, declarer, copyIndex);
                    continue;
                }
                if (CollUtil.isNotEmpty(formField.getSubFormAnswers())) {
                    Map<String, FormFieldBo> subAnswerMap = answer == null || answer.getSubFormAnswers() == null ? new HashMap<>() : answer.getSubFormAnswers().stream().collect(Collectors.toMap(FormFieldBo::getAnswerMapKey, e -> e));
                    for (FormFieldBo subFormAnswer : formField.getSubFormAnswers()) {
                        answer = subAnswerMap.get(subFormAnswer.getAnswerMapKey());
                        if (answer == null) {
                            FormAnswerUtils.dealRowData(attachments, rowData, null, attachmentFileName, false);
                            continue;
                        }
                        attachmentFileName = genAttachmentFileName(rowIdx, answer.getFieldName(), user.getUsername(), user.getCompanyName(), declarer);
                        FormAnswerUtils.dealRowData(attachments, rowData, answer, attachmentFileName, false);
                    }
                } else {
                    FormAnswerUtils.dealRowData(attachments, rowData, answer, attachmentFileName, false);
                }
            }
        }
        if (CollUtil.isNotEmpty(formExportDto.getCustomerData())) {
            rowData.addAll(formExportDto.getCustomerData().getOrDefault(recordId, new ArrayList<>()));
        }
        return rowData;
    }

    /**
     * 按答案行的份序号索引字段，缺号不前移。答案项单独拷贝，避免被后面的合并改掉
     */
    private Map<Long, Map<Integer, FormFieldBo>> indexAnswersByCopy(List<XhyFormAnswer> answers) {
        Map<Long, Map<Integer, FormFieldBo>> indexed = new HashMap<>();
        for (XhyFormAnswer answer : answers) {
            if (answer.getAnswers() == null) {
                continue;
            }
            int idx = answer.safeIdx();
            for (FormFieldBo field : answer.getAnswers()) {
                if (field == null || field.getId() == null) {
                    continue;
                }
                FormFieldBo snapshot = new FormFieldBo();
                BeanUtils.copyProperties(field, snapshot);
                if (field.getAnswerItems() != null) {
                    snapshot.setAnswerItems(new ArrayList<>(field.getAnswerItems()));
                }
                indexed.computeIfAbsent(field.getId(), key -> new HashMap<>()).put(idx, snapshot);
            }
        }
        return indexed;
    }

    /**
     * 这条申报拆成几行。页和子表单各自取最大份序号，对不上的那一行留空
     */
    private int recordCopyCount(List<XhyFormAnswer> answers, Map<Long, Map<Long, List<XhyFormAnswer>>> subFormAnswers, Long recordId, Long subOwnerId) {
        int max = 1;
        if (answers != null) {
            for (XhyFormAnswer answer : answers) {
                max = Math.max(max, answer.safeIdx());
            }
        }
        if (subFormAnswers == null) {
            return max;
        }
        for (Map<Long, List<XhyFormAnswer>> byRecord : subFormAnswers.values()) {
            max = Math.max(max, maxIdx(byRecord.get(recordId)));
            if (subOwnerId != null && !subOwnerId.equals(recordId)) {
                max = Math.max(max, maxIdx(byRecord.get(subOwnerId)));
            }
        }
        return max;
    }

    private int maxIdx(List<XhyFormAnswer> answers) {
        int max = 1;
        if (answers == null) {
            return max;
        }
        for (XhyFormAnswer answer : answers) {
            max = Math.max(max, answer.safeIdx());
        }
        return max;
    }

    /**
     * 一条申报拆成多行时，没有多份的列合并成一个格子
     */
    private void addSingleValueMerges(List<int[]> merges, int dataRow, int copies, List<XhyFormAnswer> answers, FormExportDto formExportDto, Map<Long, Map<Long, List<XhyFormAnswer>>> subFormAnswers, List<PageFieldBo> pages, Long recordId, Long subOwnerId) {
        Map<Long, Map<Integer, FormFieldBo>> answerByCopy = indexAnswersByCopy(answers);
        int col = 0;
        if (Boolean.TRUE.equals(formExportDto.getNeedCommitInfo())) {
            col = markMergedColumns(merges, dataRow, copies, col, 5);
        }
        if (formExportDto.isHasScore()) {
            col = markMergedColumns(merges, dataRow, copies, col, 1);
        }
        for (PageFieldBo page : pages) {
            if (page.getFields() == null) {
                continue;
            }
            for (FormFieldBo field : page.getFields()) {
                if (CollUtil.isNotEmpty(field.getSubFormAnswers())) {
                    int width = field.getSubFormAnswers().size();
                    if (subFormHasMulti(subFormAnswers, field.getRefForm(), recordId, subOwnerId)) {
                        col += width;
                    } else {
                        col = markMergedColumns(merges, dataRow, copies, col, width);
                    }
                } else if (fieldHasMulti(answerByCopy, field.getId(), recordId, formExportDto)) {
                    col++;
                } else {
                    col = markMergedColumns(merges, dataRow, copies, col, 1);
                }
            }
        }
        if (CollUtil.isNotEmpty(formExportDto.getCustomerData())) {
            int width = formExportDto.getCustomerData().getOrDefault(recordId, Collections.emptyList()).size();
            markMergedColumns(merges, dataRow, copies, col, width);
        }
    }

    private int markMergedColumns(List<int[]> merges, int dataRow, int copies, int col, int width) {
        for (int i = 0; i < width; i++) {
            merges.add(new int[] {dataRow, dataRow + copies - 1, col + i});
        }
        return col + width;
    }

    private boolean fieldHasMulti(Map<Long, Map<Integer, FormFieldBo>> answerByCopy, Long fieldId, Long recordId, FormExportDto formExportDto) {
        Long answerFieldId = resolveTypePageAnswerFieldId(fieldId, recordId, formExportDto);
        Map<Integer, FormFieldBo> byIdx = answerByCopy.get(answerFieldId);
        return byIdx != null && byIdx.size() > 1;
    }

    private boolean subFormHasMulti(Map<Long, Map<Long, List<XhyFormAnswer>>> subFormAnswers, Long refForm, Long recordId, Long subOwnerId) {
        if (subFormAnswers == null || refForm == null) {
            return false;
        }
        Map<Long, List<XhyFormAnswer>> byRecord = subFormAnswers.get(refForm);
        if (byRecord == null) {
            return false;
        }
        int max = maxIdx(byRecord.get(recordId));
        if (subOwnerId != null && !subOwnerId.equals(recordId)) {
            max = Math.max(max, maxIdx(byRecord.get(subOwnerId)));
        }
        return max > 1;
    }

    private void writeSplitCopyCells(List<Object> rowData, Map<String, String> attachments, AtomicInteger rowIdx, FormExportDto formExportDto, Long recordId, FormFieldBo formField, Map<Long, Map<Integer, FormFieldBo>> answerByCopy, Map<Long, Map<Long, List<XhyFormAnswer>>> subFormAnswers, UserBo user, String declarer, int copyIndex) {
        if (CollUtil.isNotEmpty(formField.getSubFormAnswers())) {
            Map<Integer, Map<String, FormFieldBo>> byIdx = subAnswersByIdx(subFormAnswers, formField, recordId, formExportDto);
            for (FormFieldBo subField : formField.getSubFormAnswers()) {
                FormFieldBo one = byIdx.getOrDefault(copyIndex, Collections.emptyMap()).get(subField.getAnswerMapKey());
                String fileName = genAttachmentFileName(rowIdx, subField.getFieldName(), user.getUsername(), user.getCompanyName(), declarer);
                FormAnswerUtils.dealRowData(attachments, rowData, one, fileName, false);
            }
            return;
        }
        if (columnSkippedForType(formField, recordId, formExportDto)) {
            FormAnswerUtils.dealRowData(attachments, rowData, null, "", false);
            return;
        }
        Long answerFieldId = resolveTypePageAnswerFieldId(formField.getId(), recordId, formExportDto);
        Map<Integer, FormFieldBo> byIdx = answerByCopy.getOrDefault(answerFieldId, Collections.emptyMap());
        String fileName = genAttachmentFileName(rowIdx, formField.getFieldName(), user.getUsername(), user.getCompanyName(), declarer);
        FormAnswerUtils.dealRowData(attachments, rowData, byIdx.get(copyIndex), fileName, false);
    }

    private Map<Integer, Map<String, FormFieldBo>> subAnswersByIdx(Map<Long, Map<Long, List<XhyFormAnswer>>> subFormAnswers, FormFieldBo fieldAnswer, Long recordId, FormExportDto formExportDto) {
        List<XhyFormAnswer> subAns = subFormAnswers.getOrDefault(fieldAnswer.getRefForm(), new HashMap<>()).getOrDefault(recordId, Collections.emptyList());
        if (subAns.isEmpty() && CollUtil.isNotEmpty(formExportDto.getRecordUserIdMap()) && formExportDto.getRecordUserIdMap().containsKey(recordId)) {
            subAns = subFormAnswers.getOrDefault(fieldAnswer.getRefForm(), new HashMap<>()).getOrDefault(formExportDto.getRecordUserIdMap().get(recordId), Collections.emptyList());
        }
        Map<Integer, Map<String, FormFieldBo>> byIdx = new HashMap<>();
        for (XhyFormAnswer answer : subAns) {
            if (answer.getAnswers() == null) {
                continue;
            }
            Map<String, FormFieldBo> fields = byIdx.computeIfAbsent(answer.safeIdx(), key -> new HashMap<>());
            for (FormFieldBo field : answer.getAnswers()) {
                fields.put(field.getAnswerMapKey(), field);
            }
        }
        return byIdx;
    }

    private boolean columnSkippedForType(FormFieldBo formField, Long recordId, FormExportDto formExportDto) {
        Long columnTypeId = CollUtil.isEmpty(formExportDto.getTypePageExtraFieldTypeMap()) ? null : formExportDto.getTypePageExtraFieldTypeMap().get(formField.getId());
        if (columnTypeId == null) {
            return false;
        }
        Long recordTypeId = formExportDto.getRecordProjectTypeMap() == null ? null : formExportDto.getRecordProjectTypeMap().get(recordId);
        return !Objects.equals(columnTypeId, recordTypeId);
    }

    /**
     * 申报按类型分页时，将列表/导出列的原页字段id解析为当前记录对应子页字段id
     */
    private Long resolveTypePageAnswerFieldId(Long columnFieldId, Long recordId, FormExportDto formExportDto) {
        if (columnFieldId == null || CollUtil.isEmpty(formExportDto.getTypePageFieldIdMap()) || CollUtil.isEmpty(formExportDto.getRecordProjectTypeMap())) {
            return columnFieldId;
        }
        Long projectTypeId = formExportDto.getRecordProjectTypeMap().get(recordId);
        if (projectTypeId == null) {
            return columnFieldId;
        }
        Map<Long, Long> typeMap = formExportDto.getTypePageFieldIdMap().get(columnFieldId);
        if (CollUtil.isEmpty(typeMap)) {
            return columnFieldId;
        }
        return typeMap.getOrDefault(projectTypeId, columnFieldId);
    }

    /**
     * 取该列在当前记录下应渲染的答案：null 表示本列留空（仍占一格）。
     * <p>
     * 子页独有字段列的列id就是子页字段id，只对归属类型的记录取答案；其他类型返回 null 写空。
     * 该列与父页同 uniqueKey 的合并列走 typePageFieldIdMap 映射，不在此判断内。
     */
    private FormFieldBo answerOfColumn(FormFieldBo formField, Long recordId, FormExportDto formExportDto, Map<Long, FormFieldBo> formAnswerMap) {
        if (formField == null) {
            return null;
        }
        Long columnTypeId = CollUtil.isEmpty(formExportDto.getTypePageExtraFieldTypeMap()) ? null : formExportDto.getTypePageExtraFieldTypeMap().get(formField.getId());
        if (columnTypeId != null) {
            Long recordTypeId = formExportDto.getRecordProjectTypeMap() == null ? null : formExportDto.getRecordProjectTypeMap().get(recordId);
            if (!Objects.equals(columnTypeId, recordTypeId)) {
                return null;
            }
        }
        return formAnswerMap.get(resolveTypePageAnswerFieldId(formField.getId(), recordId, formExportDto));
    }

    private void fillUserInfo(List<XhyFormAnswer> answers, UserBo user) {
        String userName = user.getUsername();
        String companyName = user.getCompanyName();
        if (CommonUtil.isBlank(userName) && CommonUtil.isBlank(companyName)) {
            for (XhyFormAnswer answer : answers) {
                FormFieldBo usernameField = answer.getAnswers().stream().filter(e -> USERNAME.getFieldProperty().equals(e.getFieldProperty()) && CommonUtil.isNotBlank(e.getAnswer())).findFirst().orElse(null);
                FormFieldBo companyField = answer.getAnswers().stream().filter(e -> COMPANY_NAME.getFieldProperty().equals(e.getFieldProperty()) && CommonUtil.isNotBlank(e.getAnswer())).findFirst().orElse(null);
                if (usernameField != null || companyField != null) {
                    userName = usernameField != null ? usernameField.getAnswer() : null;
                    user.setUsername(userName);
                    companyName = companyField != null ? companyField.getAnswer() : null;
                    user.setCompanyName(companyName);
                    break;
                }
            }
        }
    }

    private List<FormFieldBo> getSubAnswers(Map<Long, Map<Long, List<XhyFormAnswer>>> subFormAnswers, FormFieldBo fieldAnswer, Long recordId, FormExportDto formExportDto) {
        //子表单所有的答案
        List<XhyFormAnswer> subAns = subFormAnswers.getOrDefault(fieldAnswer.getRefForm(), new HashMap<>()).getOrDefault(recordId, Collections.emptyList());
        if (subAns.isEmpty() && CollUtil.isNotEmpty(formExportDto.getRecordUserIdMap()) && formExportDto.getRecordUserIdMap().containsKey(recordId)) {
            subAns = subFormAnswers.getOrDefault(fieldAnswer.getRefForm(), new HashMap<>()).getOrDefault(formExportDto.getRecordUserIdMap().get(recordId), Collections.emptyList());
        }
        List<FormFieldBo> fieldAnswers = subAns.stream().filter(a -> a.getAnswers() != null).flatMap(a -> a.getAnswers().stream()).collect(Collectors.toList());
        return FormAnswerUtils.mergeSubFormFieldAnswers(fieldAnswers);
    }

    // 组装导出数据对象
    private FormExportResult buildExportDataDto(FormExportDto formExportDto, List<List<Object>> data, List<PageFieldBo> pageFiledList, Map<String, String> attachments) {
        FormExportResult formExportResult = new FormExportResult();
        formExportResult.setShId(formExportDto.getShId());
        formExportResult.setHasScore(formExportDto.isHasScore());
        formExportResult.setTitle(titleFormat(CommonUtil.isNotBlank(formExportDto.getExportTitle()) ? formExportDto.getExportTitle() : "结果导出"));
        formExportResult.setNeedAttachments(formExportDto.isNeedAttachments() || formExportDto.getNeedAttachments());
        formExportResult.setData(data);
        formExportResult.setNeedCommitInfo(formExportDto.getNeedCommitInfo());
        formExportResult.setNeedSerialNo(formExportDto.isNeedSerialNo());
        formExportResult.setPageFiledList(pageFiledList);
        formExportResult.setColumnConfigs(formExportDto.getColumnConfigs());
        formExportResult.setCustomerHeaders(formExportDto.getCustomerHeaders());
        formExportResult.setAttachments(attachments);
        return formExportResult;
    }

    // 根据recordIds或formId获取答题数据
    private List<XhyFormAnswer> getAnswers(Integer shId, Long formId, List<Long> recordIds) {
        return CollUtil.isNotEmpty(recordIds) ? this.getAnsByRecordIds(shId, formId, recordIds) : this.getAnsByFormId(shId, formId);
    }

    // 批量获取用户信息（导出用）
    // 注：UserReadSpi.getByIds 返回的是裸 user（不含会籍装配），消费方 buildRowData / fillUserInfo 只读
    // username、companyName、mobile 三个 XhyUser 自身字段；若后续要读 jobName / memberId 等会籍字段，
    // 请改用 MemberUserSpi / MemberUserQueryService，不要直接在这里加字段读取（#4049）
    private Map<Long, UserBo> getUserMap(List<XhyFormAnswer> answersList) {
        List<Long> userIds = answersList.stream().map(XhyFormAnswer::getUserId).collect(Collectors.toList());
        if (!userIds.isEmpty()) {
            return userReadSpi.getByIds(userIds);
        }
        return new HashMap<>();
    }

    // 按recordId分组并按提交时间排序
    private List<List<XhyFormAnswer>> groupAndSortAnswers(List<XhyFormAnswer> answersList, List<Long> recordIds) {
        Map<Long, List<XhyFormAnswer>> recordMap = answersList.stream().collect(Collectors.groupingBy(XhyFormAnswer::getRecordId));
        if (CollUtil.isNotEmpty(recordIds)) {
            return recordIds.stream().map(recordMap::get).filter(Objects::nonNull).collect(Collectors.toList());
        }
        return recordMap.values().stream().filter(CollUtil::isNotEmpty).sorted(Comparator.comparing(e -> e.get(0).getCreateTime())).collect(Collectors.toList());
    }

    private Map<Long, Map<Long, List<XhyFormAnswer>>> getSubFormAnswers(Integer shId, List<Long> refFormIds) {
        return refFormIds.stream().distinct().map(e -> getAnsByFormId(shId, e)).flatMap(Collection::stream).collect(Collectors.groupingBy(XhyFormAnswer::getFormId, Collectors.groupingBy(XhyFormAnswer::getRecordId)));
    }

    /**
     * 收集需要取答案的子表单id：主表单引用表单 + 类型分页独有字段引用的表单。
     * 独有字段可能是子表单字段，漏掉会导致该列没有子表单答案。
     */
    private List<Long> subFormRefIds(List<XhyFormField> fieldList, FormExportDto formExportDto) {
        List<Long> refFormIds = fieldList.stream().filter(e -> e.getRefForm() != null && e.getRefForm() > 0).map(XhyFormField::getRefForm).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(formExportDto.getTypePageExtraFields())) {
            formExportDto.getTypePageExtraFields().stream().map(TypePageExtraFieldDto::getField).filter(e -> e != null && e.getRefForm() != null && e.getRefForm() > 0).map(FormFieldBo::getRefForm).forEach(refFormIds::add);
        }
        return refFormIds;
    }

    private List<PageFieldBo> genPageFiledList(Integer shId, Long formId, List<XhyFormField> fieldList, FormExportDto formExportDto) {
        List<XhyFormPage> pageList = this.getPageListWithDefault(shId, formId);
        // 申报按类型分页：子页独有字段按父页分组，追加到该父页现有列之后
        Map<Long, List<TypePageExtraFieldDto>> extraFieldMap = CollUtil.isEmpty(formExportDto.getTypePageExtraFields()) ? Collections.emptyMap() : formExportDto.getTypePageExtraFields().stream().filter(e -> e.getField() != null).collect(Collectors.groupingBy(TypePageExtraFieldDto::getOriginPageId));
        // 子表单字段要按所属表单取子字段，独有字段可能是子表单字段
        List<XhyFormField> subFields = getFieldsByFormIds(shId, subFormRefIds(fieldList, formExportDto), false);
        Map<Long, List<FormFieldBo>> subFormFieldMap = subFields.stream().filter(XhyFormField::getCanExport).map(XhyFormField::trans2Bo).collect(Collectors.groupingBy(FormFieldBo::getFormId));
        Map<Long, List<XhyFormField>> map = fieldList.stream().filter(XhyFormField::getCanExport).collect(Collectors.groupingBy(XhyFormField::getPageId));
        return 
        // 独有字段本身不是子表单字段，只补表头与取值，不能展开成子表单列
        // 独有字段也可能是子表单字段，按父页字段同样口径展开子表单列，否则列数与表头不一致
        pageList.stream().filter(e -> e.getRefPageId() == null).map(e -> {
            PageFieldBo pageFieldDto = new PageFieldBo();
            BeanUtils.copyProperties(e, pageFieldDto);
            List<FormFieldBo> fieldDtoList = map.getOrDefault(e.getId(), new ArrayList<>()).stream().map(f -> {
                FormFieldBo fieldDto = f.trans2Bo();
                List<FormFieldBo> subFormFields = subFormFieldMap.get(f.getRefForm());
                fieldDto.setSubFormAnswers(subFormFields);
                return fieldDto;
            }).sorted(Comparator.comparingInt(FormFieldBo::getSortOrder)).collect(Collectors.toList());
            extraFieldMap.getOrDefault(e.getId(), Collections.emptyList()).stream().map(TypePageExtraFieldDto::getField).forEach(extraField -> {
                extraField.setSubFormAnswers(subFormFieldMap.get(extraField.getRefForm()));
                fieldDtoList.add(extraField);
            });
            pageFieldDto.setFields(fieldDtoList);
            return pageFieldDto;
        }).filter(e -> CollUtil.isNotEmpty(e.getFields())).collect(Collectors.toList());
    }

    @Override
    public List<XhyFormAnswer> getAnsByRecordIds(Integer shId, Long formId, List<Long> recordId) {
        if (CollUtil.isEmpty(recordId)) {
            return new ArrayList<>(0);
        }
        //看当前表单是否引用自字段池，如果是的话，表单答案的formId为poolForm
        XhyGlobalFormConfig formConfig = getGlobalFormConfig(shId);
        Long poolForm = formConfig.subjectPoolForm(formId);
        // 分批按 recordId 查后合并（去重/批大小/告警由 BatchExecutor 处理），避免超长 IN 触发全表扫
        List<XhyFormAnswer> answers = BatchExecutor.batch(log, recordId, CallerStackUtil.DEFAULT_BATCH_SIZE, batch -> {
            ZPExample example = new ZPExample(XhyFormAnswer.class);
            example.or().andEqualTo("shId", shId).andEqualTo("formId", poolForm).andIn("recordId", batch).andEqualTo("deleted", 0);
            example.setOrderByClause("idx asc");
            return answerMapper.selectByExample(example);
        });
        // 分批会打乱批间顺序，按 idx 恢复原排序
        answers.sort(Comparator.comparing(XhyFormAnswer::safeIdx));
        List<XhyFormField> fields = formFieldReadSupport.getFormAllFields(shId, formId);
        answers.forEach(e -> e.trans2Answers(fields));
        return answers;
    }

    @Override
    public List<JSONArray> answerReport(Integer shId, Long formId, List<Long> registeredUserIds) {
        List<JSONArray> result = new ArrayList<>();
        Set<Long> ruIds = new HashSet<>(registeredUserIds);
        List<XhyFormAnswer> answers = this.getAnsByFormId(shId, formId);
        if (answers != null && !answers.isEmpty()) {
            List<XhyFormField> fieldList = this.getFields(shId, formId, true);
            for (XhyFormAnswer formAnswers : answers) {
                //过滤那些报名取消或待审核的数据
                if (!ruIds.contains(formAnswers.getUserId())) {
                    continue;
                }
                JSONArray array = new JSONArray();
                if (formAnswers.getAnswers() != null && !formAnswers.getAnswers().isEmpty()) {
                    Map<Long, FormFieldBo> formAnswerMap = formAnswers.getAnswers().stream().collect(Collectors.toMap(FormFieldBo::getId, e -> e));
                    for (XhyFormField question : fieldList) {
                        //跳过上传类型
                        if (FormFieldTypeEnum.needHyperlink(question.getParamType())) {
                            continue;
                        }
                        JSONObject obj = new JSONObject();
                        if (formAnswerMap.containsKey(question.getId())) {
                            FormFieldBo answer = formAnswerMap.get(question.getId());
                            obj.put(question.getFieldName(), answer.getAnswerItems());
                            array.add(obj);
                        } else {
                            obj.put(question.getFieldName(), "");
                            array.add(obj);
                        }
                    }
                    if (!array.isEmpty()) {
                        result.add(array);
                    }
                }
            }
        }
        return result;
    }

    @Override
    public void movePage(Integer shId, Long formId, Long pageId, Integer sortOrder) {
        List<XhyFormPage> pageList = getPageList(shId, formId);
        arrangeSort(pageList, sortOrder, pageId);
        pageMapper.batchUpdateSelective(pageList);
    }

    @Override
    public void deleteFieldByFieldName(Long formId, Long pageId, String fieldName) {
        ZPExample example = new ZPExample(XhyFormField.class);
        example.and().andEqualTo("formId", formId).andEqualTo("pageId", pageId).andEqualTo("fieldName", fieldName).andEqualTo("deleted", 0);
        XhyFormField field = new XhyFormField();
        field.setDeleted(true);
        field.setUpdateTime(new Date());
        fieldMapper.updateByExampleSelective(field, example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createProcessForm(XhyForm form) {
        form.setCreateTime(new Date());
        form.setUpdateTime(new Date());
        form.setId(SequenceUtils.getLongSequence());
        formMapper.insertSelective(form);
        //如果是打分表单，需要初始化页和评审意见字段
        if (form.getUseTo() == 3) {
            XhyFormPage page = new XhyFormPage();
            page.setFormId(form.getId());
            page.setShId(form.getShId());
            page.setPageName("第一项");
            //添加默认页
            addPage(page);
            //添加默认评审意见字段
            addRemarkField(form.getShId(), form.getId(), page.getId());
        }
        return form.getId();
    }

    private void addRemarkField(Integer shId, Long formId, Long pageId) {
        XhyFormField field = new XhyFormField();
        field.setBzType(FormFieldBzTypeEnum.AUDIT_REMARK.getCode());
        field.setFieldName(FormFieldBzTypeEnum.AUDIT_REMARK.getDesc());
        field.setShId(shId);
        field.setFormId(formId);
        field.setPageId(pageId);
        field.setParamType(FormFieldTypeEnum.INPUT.getCode());
        field.setRequired(true);
        field.setSortOrder(1);
        field.setId(SequenceUtils.getLongSequence());
        fieldMapper.insertSelective(field);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long createProcessForm(Integer shId, Integer useTo, String title) {
        XhyForm form = new XhyForm();
        form.setCreateTime(new Date());
        form.setUpdateTime(new Date());
        form.setTitle(title);
        form.setUseTo(useTo);
        form.setShId(shId);
        form.setId(SequenceUtils.getLongSequence());
        formMapper.insertSelective(form);
        if (form.getUseTo() == 3) {
            XhyFormPage page = new XhyFormPage();
            page.setFormId(form.getId());
            page.setShId(form.getShId());
            page.setPageName("第一项");
            addPage(page);
        }
        return form.getId();
    }

    @Override
    public Map<String, Object> getProcessForms(Integer shId, String title, Integer page, Integer size, Integer useTo) {
        PageHelper.startPage(page, size);
        ZPExample example = new ZPExample(XhyForm.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        if (StringUtils.isNotBlank(title)) {
            criteria.andLike("title", "%" + title + "%");
        }
        if (useTo != null) {
            criteria.andEqualTo("useTo", useTo);
        } else {
            criteria.andIn("useTo", Arrays.asList(2, 3));
        }
        example.setOrderByClause("create_time desc");
        List<XhyForm> forms = formMapper.selectByExample(example);
        Map<String, Object> map = new HashMap<>(2);
        map.put("list", forms);
        map.put("total", ((int) PageInfo.of(forms).getTotal()));
        return map;
    }

    @Override
    public void updateForm(XhyForm form) {
        updateForm(form, null);
    }

    @Override
    public void updateForm(XhyForm form, Integer shId) {
        form.setUpdateTime(new Date());
        if (shId == null) {
            formMapper.updateByPrimaryKeySelective(form);
            return;
        }
        // 租户条件直接下推到 update，避免 check-then-act 窗口内被并发改走
        ZPExample example = new ZPExample(XhyForm.class);
        example.or().andEqualTo("id", form.getId()).andEqualTo("shId", shId);
        int rows = formMapper.updateByExampleSelective(form, example);
        AssertUtils.error(rows == 0, "表单不存在！");
    }

    @Override
    public void deleteForm(Long formId) {
        deleteForm(formId, null);
    }

    @Override
    public void deleteForm(Long formId, Integer shId) {
        // 管理端删除表单前按当前登录租户校验归属，避免按 id 跨租户删除
        if (shId != null) {
            XhyForm form = formMapper.selectByPrimaryKeyWithTenant(formId, shId);
            AssertUtils.error(form == null, "表单不存在！");
        }
        formMapper.logicDeleteById(formId);
    }

    @Override
    public void updateFieldSort(Long id, Integer sortOrder) {
        XhyFormField formField = fieldMapper.selectByPrimaryKey(id);
        AssertUtils.error(formField == null, "未找到表单字段！");
        List<XhyFormField> fields = getPageFields(formField.getShId(), formField.getFormId(), formField.getPageId());
        arrangeSort(fields, sortOrder, id);
        fieldMapper.batchUpdateSelective(fields);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdateFieldLayoutByParamsList(List<FormFieldLayoutParamsRowDto> paramsList) {
        AssertUtils.error(CollUtil.isEmpty(paramsList), "paramsList不能为空");
        Integer shId0 = paramsList.get(0).getShId();
        Long formId0 = paramsList.get(0).getFormId();
        for (FormFieldLayoutParamsRowDto row : paramsList) {
            AssertUtils.error(!Objects.equals(row.getShId(), shId0) || !Objects.equals(row.getFormId(), formId0), "paramsList须为同一shId、formId");
        }
        Map<Long, List<FormFieldLayoutParamsRowDto>> byPage = paramsList.stream().collect(Collectors.groupingBy(FormFieldLayoutParamsRowDto::getPageId));
        List<Long> pageIdSorted = new ArrayList<>(byPage.keySet());
        Collections.sort(pageIdSorted);
        for (Long pageId : pageIdSorted) {
            List<FormFieldLayoutParamsRowDto> rows = new ArrayList<>(byPage.get(pageId));
            rows.sort(Comparator.comparing(FormFieldLayoutParamsRowDto::getSortOrder));
            List<FormFieldLayoutItemDto> items = new ArrayList<>();
            for (FormFieldLayoutParamsRowDto r : rows) {
                long fieldId;
                try {
                    fieldId = Long.parseLong(r.getId().trim());
                } catch (NumberFormatException e) {
                    throw new BizException("字段id非法：" + r.getId());
                }
                FormFieldLayoutItemDto it = new FormFieldLayoutItemDto();
                it.setId(fieldId);
                it.setSortOrder(r.getSortOrder());
                it.setWidth(r.getWidth());
                items.add(it);
            }
            applyBatchUpdateFieldLayoutCore(shId0, formId0, pageId, items);
        }
    }

    /**
     * 仅更新该页字段的 sort_order、width（及 update_time）；由 {@link #batchUpdateFieldLayoutByParamsList} 按页调用。
     */
    private void applyBatchUpdateFieldLayoutCore(Integer shId, Long formId, Long pageId, List<FormFieldLayoutItemDto> items) {
        AssertUtils.error(CollUtil.isEmpty(items), "字段列表不能为空");
        List<XhyFormField> dbFields = getPageFields(shId, formId, pageId);
        AssertUtils.error(CollUtil.isEmpty(dbFields), "未找到表单页字段");
        Set<Long> reqIds = items.stream().map(FormFieldLayoutItemDto::getId).collect(Collectors.toSet());
        if (reqIds.size() != items.size()) {
            Map<Long, Long> idCnt = items.stream().collect(Collectors.groupingBy(FormFieldLayoutItemDto::getId, Collectors.counting()));
            String dupPart = idCnt.entrySet().stream().filter(e -> e.getValue() > 1).map(e -> e.getKey() + "×" + e.getValue()).collect(Collectors.joining(","));
            AssertUtils.error(true, "存在重复的字段id：" + dupPart);
        }
        AssertUtils.error(items.size() != dbFields.size(), "提交的字段数量与当前页不一致");
        Map<Long, XhyFormField> dbById = dbFields.stream().collect(Collectors.toMap(XhyFormField::getId, e -> e));
        AssertUtils.error(!reqIds.equals(dbById.keySet()), "字段id与当前页不匹配");
        List<Integer> sortedOrders = items.stream().map(FormFieldLayoutItemDto::getSortOrder).sorted().collect(Collectors.toList());
        for (int i = 0; i < sortedOrders.size(); i++) {
            AssertUtils.error(!sortedOrders.get(i).equals(i + 1), "排序号须从1连续递增");
        }
        Date now = new Date();
        List<XhyFormField> toUpdate = new ArrayList<>();
        for (FormFieldLayoutItemDto it : items) {
            validFieldLayoutWidth(it.getWidth());
            XhyFormField row = new XhyFormField();
            row.setId(it.getId());
            row.setSortOrder(it.getSortOrder());
            row.setWidth(it.getWidth());
            row.setUpdateTime(now);
            toUpdate.add(row);
        }
        fieldMapper.batchUpdateSelective(toUpdate);
    }

    /**
     * width：1、2 为 {@code xhy_form_field} 历史约定；3–100 为排版百分比（Console 等对老 1/2 多提交 50、100）。
     */
    private void validFieldLayoutWidth(Integer width) {
        AssertUtils.error(width == null, "width不能为空");
        if (Objects.equals(width, 1) || Objects.equals(width, 2)) {
            return;
        }
        AssertUtils.error(width < 3 || width > 100, "width须为1、2（库内历史）或3–100（排版百分比）");
    }

    @Override
    public void recoverOptionCounter(Integer shId, List<Long> recordIds, Long formId) {
        List<XhyFormAnswer> answerList = getAnsByRecordIds(shId, formId, recordIds);
        recoverOptionCounter(answerList, formId);
    }

    private Map<Long, XhyFormField> getFieldMap(Integer shId, Long formId) {
        List<XhyFormField> fieldList = getFields(shId, formId, false);
        return fieldList.stream().collect(Collectors.toMap(XhyFormField::getId, e -> e));
    }

    private List<XhyFormField> getPageFields(Integer shId, Long formId, Long pageId) {
        ZPExample example = new ZPExample(XhyFormField.class);
        example.and().andEqualTo("shId", shId).andEqualTo("formId", formId).andEqualTo("pageId", pageId).andEqualTo("deleted", 0);
        example.setOrderByClause("sort_order");
        return fieldMapper.selectByExample(example);
    }

    private String titleFormat(String title) {
        if (title.contains("/") || title.contains(".") || title.contains(":")) {
            title = title.replace("/", "").replace(".", "").replace(":", "");
        }
        return title.trim();
    }

    private String genAttachmentFileName(AtomicInteger rowIdx, String fieldName, String userName, String companyName, String declarer) {
        if (StringUtils.isNotBlank(declarer)) {
            return declarer + "/" + fieldName;
        }
        return rowIdx.get() + (CommonUtil.isNotBlank(fieldName) ? "-" + fieldName : "") + (CommonUtil.isNotBlank(userName) ? "-" + userName : "") + (CommonUtil.isNotBlank(companyName) ? "-" + companyName : "");
    }

    private void deleteFieldByPageId(Long pageId) {
        ZPExample example = new ZPExample(XhyFormField.class);
        example.or().andEqualTo("pageId", pageId);
        XhyFormField field = new XhyFormField();
        field.setDeleted(true);
        field.setUpdateTime(new Date());
        fieldMapper.updateByExampleSelective(field, example);
    }

    private Integer getPageMaxSort(Integer shId, Long formId) {
        return pageMapper.getPageMaxSort(shId, formId);
    }

    private void validPageName(XhyFormPage page) {
        ZPExample example = new ZPExample(XhyFormPage.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", page.getShId()).andEqualTo("formId", page.getFormId()).andEqualTo("deleted", 0).andEqualTo("pageName", page.getPageName()).andIsNull("refPageId");
        if (page.getId() != null) {
            criteria.andNotEqualTo("id", page.getId());
        }
        XhyFormPage formPage = pageMapper.selectByExampleLimitOne(example);
        AssertUtils.error(formPage != null, "分页名称已存在！");
    }

    private void checkJump(XhyFormField field) {
        List<XhyFormField> fieldList = this.getFields(field.getShId(), field.getFormId(), false);
        for (XhyFormField item : fieldList) {
            //当前题目已选择的题目不进行过滤
            if (item.getOption() != null) {
                for (FormOption option : item.getOption()) {
                    if (StringUtils.isBlank(option.getJ())) {
                        continue;
                    }
                    for (String s : option.getJ().split(",")) {
                        if (field.getId() == Long.parseLong(s)) {
                            throw new ValidateException("题目被关联跳转，无法删除！");
                        }
                    }
                }
            }
        }
    }

    private void validFieldName(XhyFormField formField) {
        ZPExample example = new ZPExample(XhyFormField.class);
        Example.Criteria criteria = example.and().andEqualTo("shId", formField.getShId()).andEqualTo("formId", formField.getFormId()).andEqualTo("deleted", 0);
        if (formField.getPageId() != null && formField.getPageId() > 0) {
            criteria.andEqualTo("pageId", formField.getPageId());
        }
        if (StringUtils.isNotBlank(formField.getFieldProperty())) {
            criteria.andEqualTo("fieldProperty", formField.getFieldProperty());
        } else {
            criteria.andEqualTo("fieldName", formField.getFieldName());
        }
        if (formField.getId() != null) {
            criteria.andNotEqualTo("id", formField.getId());
        }
        XhyFormField field = fieldMapper.selectByExampleLimitOne(example);
        AssertUtils.error(field != null, "字段已存在！");
    }

    private Integer getMaxSortOrder(Integer shId, Long formId, Long pageId) {
        return fieldMapper.getMaxSortOrder(shId, formId, pageId);
    }

    /**
     * 表单统计结果（数据看板）
     * @return
     */
    @Override
    public FormStatRespVo formStatDashboard(Integer formStatId, List<FormStatSearchVo> searchVos) {
        //获取表单统计对象
        XhyFormStat formStat = getFormStatById(formStatId);
        AssertUtils.error(formStat == null, "获取表单统计配置失败！");
        //组装统计参数
        FormStatSearchBo searchBo = buildFormStatSearchBo(formStat, searchVos);
        //获取统计数据
        List<Map<String, Object>> formStatList = getFormStat(searchBo);
        //获取字段信息
        List<XhyFormField> fields = formStat.getFormId() == null ? new ArrayList<>() : getFields(formStat.getShId(), formStat.getFormId(), true);
        //特殊处理区域数据
        formStatList = dealRegion(fields, formStatList, searchVos);
        return new FormStatRespVo(formStat, formStatList, fields);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createFormWithPage(Integer shId, Integer pageShowStyle, String title) {
        Long formId = createForm(shId, pageShowStyle, title);
        XhyFormPage page = new XhyFormPage();
        page.setShId(shId);
        page.setFormId(formId);
        page.setPageName("第一页");
        addPage(page);
        return formId;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long initFormWithFields(Integer shId, Integer pageShowStyle, String title, List<XhyStaticFormField> templateFields) {
        // 与既有 initForm 口径一致：只建表单、**不建页**（"无页表单"）。
        // 字段 page_id 统一落 0：读取端 getPageListWithDefault 会为无页表单纯拟出 id=0 的"表单信息"页，
        // 写入端 saveAnswers 又按 pageId 分组（传 null 会 NPE），两侧都用 0 才能对上；
        // 另外字段配置页（/form/setFormField）本就是 with-page=false，不提供页管理入口，建了页也没处维护。
        Long formId = createForm(shId, pageShowStyle, title);
        List<XhyFormField> fieldList = transStatic2Field(shId, templateFields, formId, NO_PAGE_ID);
        batchInsertField(fieldList);
        return formId;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchInsertAnswerWithDealOptionCounter(Integer shId, Long formId, List<XhyFormAnswer> results) {
        batchInsertAnswer(results);
        List<XhyFormField> fields = getFields(shId, formId, false);
        Map<Long, XhyFormField> fieldMap = fields.stream().collect(Collectors.toMap(XhyFormField::getId, Function.identity()));
        List<FormFieldBo> ans = results.stream().flatMap(e -> e.getAnswers().stream()).collect(Collectors.toList());
        dealOptionCounter(fieldMap, Collections.emptyList(), ans);
    }

    @Override
    public List<FormPageBo> getSubFormAnswers(Integer shId, List<Long> formIds, Long recordId, boolean onlyShow) {
        if (formIds.isEmpty()) {
            return Collections.emptyList();
        }
        List<XhyFormAnswer> answers;
        if (recordId == null) {
            answers = Collections.emptyList();
        } else {
            answers = getAnswerByFormIds(shId, formIds, recordId);
        }
        List<XhyFormField> fieldList = getFieldsByFormIds(shId, formIds, onlyShow);
        Map<Long, List<XhyFormField>> fieldMap = fieldList.stream().collect(Collectors.groupingBy(XhyFormField::getFormId));
        answers.forEach(e -> e.trans2Answers(fieldMap.getOrDefault(e.getFormId(), new ArrayList<>())));
        Map<Long, List<XhyFormAnswer>> ansMap = answers.stream().collect(Collectors.groupingBy(XhyFormAnswer::getFormId));
        return formIds.stream().map(e -> {
            List<XhyFormAnswer> list = ansMap.get(e);
            FormPageBo bo = new FormPageBo();
            bo.setFormId(e);
            if (list == null) {
                List<XhyFormField> formFields = fieldMap.getOrDefault(e, Collections.emptyList());
                List<FormPageBo> formPageBos = FormAnswerUtils.transField2Page(e, formFields.stream().map(XhyFormField::trans2Bo).collect(Collectors.toList()));
                return formPageBos.isEmpty() ? null : formPageBos.get(0);
            }
            List<PageFieldBo> fieldBos = list.stream().map(XhyFormAnswer::toPageFieldAnswerBo).collect(Collectors.toList());
            bo.setPageFieldAnswers(fieldBos);
            return bo;
        }).filter(Objects::nonNull).collect(Collectors.toList());
    }

    private List<XhyFormAnswer> getAnswerByFormIds(Integer shId, List<Long> formIds, Long recordId) {
        if (formIds.isEmpty()) {
            return Collections.emptyList();
        }
        ZPExample example = new ZPExample(XhyFormAnswer.class);
        example.or().andEqualTo("shId", shId).andEqualTo("recordId", recordId).andIn("formId", formIds).andEqualTo("deleted", 0);
        //子表单题内的多个条目同样按序号展示，历史数据存在序号为空、为0或重复的行，用行标识兜底
        example.setOrderByClause("idx asc, id asc");
        return answerMapper.selectByExample(example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void copyFormAnswer(Integer shId, Long formId, Long originRecordId, Long recordId) {
        List<XhyFormAnswer> answerList = getAnsByRecordId(formId, originRecordId);
        List<XhyFormField> fields = getFields(shId, formId, false);
        List<Long> refFormIds = fields.stream().filter(e -> Objects.equals(e.getParamType(), FormFieldTypeEnum.SUB_FORM.getCode())).map(XhyFormField::getRefForm).collect(Collectors.toList());
        List<XhyFormAnswer> subFormAns = getAnswerByFormIds(shId, refFormIds, originRecordId);
        answerList.addAll(subFormAns);
        answerList.forEach(e -> {
            e.setId(SequenceUtils.getLongSequence());
            e.setRecordId(recordId);
            e.setCreateTime(new Date());
            e.setUpdateTime(new Date());
        });
        if (!answerList.isEmpty()) {
            answerMapper.batchInsertSelectiveWithoutGeneratedKeys(answerList);
        }
    }

    /**
     * 复制表单答案时跳过绑定流程节点的表单页。
     * <p>
     * 节点页（如材料补充节点）上的答案是流程走到该节点后用户补录的内容，不属于申报本身的初始填报；
     * 直接整表复制会让新记录带着上一份的补录信息，等于没走流程就已经补充过材料。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void copyFormAnswerWithoutNodePages(Integer shId, Long formId, Long originRecordId, Long recordId) {
        // 绑定流程节点的表单页：其答案属于节点补录，复制时丢弃
        ZPExample pageExample = new ZPExample(XhyFormPage.class);
        pageExample.or().andEqualTo("formId", formId).andIsNotNull("nodeId").andEqualTo("deleted", 0);
        Set<Long> nodePageIds = pageMapper.selectByExample(pageExample).stream().map(XhyFormPage::getId).collect(Collectors.toSet());
        List<XhyFormAnswer> answerList = getAnsByRecordId(formId, originRecordId);
        if (!nodePageIds.isEmpty()) {
            answerList.removeIf(e -> nodePageIds.contains(e.getPageId()));
        }
        // 子表单字段本身挂在节点页面上时，明细答案同样属于节点补录，整张子表单一起跳过
        List<XhyFormField> fields = getFields(shId, formId, false);
        List<Long> refFormIds = fields.stream().filter(e -> Objects.equals(e.getParamType(), FormFieldTypeEnum.SUB_FORM.getCode())).filter(e -> !nodePageIds.contains(e.getPageId())).map(XhyFormField::getRefForm).filter(Objects::nonNull).collect(Collectors.toList());
        if (!refFormIds.isEmpty()) {
            answerList.addAll(getAnswerByFormIds(shId, refFormIds, originRecordId));
        }
        // 换主键与记录号后批量写入，与原复制口径一致
        answerList.forEach(e -> {
            e.setId(SequenceUtils.getLongSequence());
            e.setRecordId(recordId);
            e.setCreateTime(new Date());
            e.setUpdateTime(new Date());
        });
        if (!answerList.isEmpty()) {
            answerMapper.batchInsertSelectiveWithoutGeneratedKeys(answerList);
        }
    }

    @Override
    public List<FormFieldBo> getStatFields(Integer shId, Long formId) {
        List<XhyFormField> fields = getFields(shId, formId, false);
        return fields.stream().filter(e -> FormFieldTypeEnum.hasOption(e.getParamType())).map(XhyFormField::trans2Bo).collect(Collectors.toList());
    }

    @Override
    public List<FieldStatVo> fieldStat(FieldStatDto statDto) {
        XhyFormField field = fieldMapper.selectByPrimaryKey(statDto.getFieldId());
        List<Long> recordIds = statDto.getRecordIds();
        if (CollUtil.isEmpty(recordIds)) {
            return Collections.emptyList();
        }
        // 分块读答案 + 内存聚合：避免一个巨型 record_id IN 列表，分块后逐块计数，再汇总
        Map<String, Long> optionCountMap = new HashMap<>();
        for (List<Long> batch : Lists.partition(recordIds, FIELD_STAT_BATCH_SIZE)) {
            statDto.setRecordIds(batch);
            List<FieldStatAnswer> result = answerMapper.fieldStat(statDto, field.getAnswerMapKey(), field.getPageId());
            result.stream().filter(Objects::nonNull).flatMap(e -> e.getAnswers().stream()).forEach(v -> optionCountMap.merge(v, 1L, Long::sum));
        }
        return optionCountMap.entrySet().stream().map(e -> {
            FieldStatVo statVo = new FieldStatVo();
            statVo.setName(e.getKey());
            statVo.setValue(e.getValue().intValue());
            return statVo;
        }).sorted(Comparator.comparing(FieldStatVo::getValue).reversed()).collect(Collectors.toList());
    }

    @Override
    public Long initSignForm(Integer shId, SubjectEnum subjectType) {
        XhyGlobalFormConfig formConfig = getGlobalFormConfig(shId);
        // 新协会不再写 default_sign_form，没有母本就直接用系统字段
        if (formConfig == null || formConfig.getDefaultSignForm() == null || formConfig.getDefaultSignForm() == 0L) {
            return initForm(shId, subjectType, 1);
        }
        List<XhyFormField> fields = getFields(shId, formConfig.getDefaultSignForm(), false);
        if (fields.isEmpty()) {
            return initForm(shId, subjectType, 1);
        }
        Long form = createForm(shId, 1, subjectType.getDesc());
        // 报名表单是自持字段（不引用字段池），沿用普通复制口径
        resetFields(form, null, fields, 0L);
        batchInsertField(fields);
        return form;
    }

    /**
     * 组装统计参数
     * @return
     */
    private FormStatSearchBo buildFormStatSearchBo(XhyFormStat formStat, List<FormStatSearchVo> searchVos) {
        FormStatSearchBo searchBo = new FormStatSearchBo();
        searchBo.setFormStatId(formStat.getId());
        searchBo.setShId(formStat.getShId());
        searchBo.setSearchCondition(new ArrayList<>());
        //遍历查询条件
        if (CollUtil.isNotEmpty(searchVos)) {
            for (FormStatSearchVo searchVo : searchVos) {
                Long fieldId = searchVo.getFieldId();
                String keyword = searchVo.getKeyword();
                //获取查询的字段信息
                XhyFormField field = getFieldById(fieldId);
                AssertUtils.error(field == null, "查询字段信息为空！请检查参数");
                //组装搜索条件
                SearchFieldVo searchFieldVo = new SearchFieldVo();
                searchFieldVo.setFieldId(fieldId);
                if (StrUtil.isNotBlank(keyword)) {
                    if (FormFieldTypeEnum.SELECT.getCode().equals(field.getParamType()) || FormFieldTypeEnum.RADIO.getCode().equals(field.getParamType())) {
                        //查询选项
                        searchFieldVo.setSelect(true);
                        searchFieldVo.setOptionId(keyword);
                    } else if (FormFieldTypeEnum.REGION.getCode().equals(field.getParamType()) || FormFieldTypeEnum.ADDRESS.getCode().equals(field.getParamType())) {
                        //查询区域
                        searchFieldVo.setRegion(true);
                        //处理区域编码 匹配所有下级区域
                        searchFieldVo.setKeyword(buildRegionCodeFormat(keyword));
                    } else if (FormFieldTypeEnum.DATE.getCode().equals(field.getParamType())) {
                        //时间范围查询
                        if (searchVo.getStartTime() != null && searchVo.getEndTime() != null) {
                            searchFieldVo.setParamType(field.getParamType());
                            searchFieldVo.setStartTime(DateUtil.format(searchVo.getStartTime(), DatePattern.NORM_DATE_PATTERN));
                            searchFieldVo.setEndTime(DateUtil.format(searchVo.getEndTime(), DatePattern.NORM_DATE_PATTERN));
                        }
                    } else if (StrUtil.isNotBlank(keyword)) {
                        //查询关键字
                        searchFieldVo.setKeyword(keyword);
                        //是否模糊查询
                        searchFieldVo.setCanVague(searchVo.getCanVague());
                    }
                    searchBo.getSearchCondition().add(searchFieldVo);
                }
            }
        }
        return searchBo;
    }

    /**
     * 处理区域编码 构造表达式 匹配所有下级区域
     * @param regionCode
     * @return
     */
    private String buildRegionCodeFormat(String regionCode) {
        if (StrUtil.isBlank(regionCode)) {
            return regionCode;
        }
        StringBuilder builder = new StringBuilder();
        Integer regionCodeNum = Integer.valueOf(regionCode);
        while (regionCodeNum > 0) {
            if (regionCodeNum % 100 == 0) {
                builder.insert(0, "_%_%");
            } else {
                builder.insert(0, StrUtil.fillBefore(String.valueOf(regionCodeNum % 100), '0', 2));
            }
            regionCodeNum /= 100;
        }
        return builder.toString();
    }

    /**
     * 特殊处理区域数据
     */
    private List<Map<String, Object>> dealRegion(List<XhyFormField> fields, List<Map<String, Object>> formStatList, List<FormStatSearchVo> searchVos) {
        //是否存在区域查询条件
        FormStatSearchVo regionSearchVo = null;
        if (CollUtil.isNotEmpty(searchVos)) {
            Map<Long, XhyFormField> fieldMap = fields.stream().collect(Collectors.toMap(XhyFormField::getFormId, e -> e, (a, b) -> a));
            regionSearchVo = searchVos.stream().filter(e -> fieldMap.containsKey(e.getFieldId()) && FormFieldTypeEnum.REGION.getCode().equals(fieldMap.get(e.getFieldId()).getParamType())).findAny().orElse(null);
        }
        //如果标明查询省级区域 需要将数据按省分类
        if (regionSearchVo != null) {
            Long fieldId = regionSearchVo.getFieldId();
            String keyword = regionSearchVo.getKeyword();
            //获取查询的字段信息
            XhyFormField field = getFieldById(fieldId);
            //查询的是省级区域
            if (field != null && "000000".equals(keyword) && (FormFieldTypeEnum.REGION.getCode().equals(field.getParamType()) || FormFieldTypeEnum.ADDRESS.getCode().equals(field.getParamType()))) {
                formStatList = 
                //合并所有的数字项
                //区域字段只保留省区域
                //处理数字 将其合并
                formStatList.stream().filter(e -> e.get(String.valueOf(fieldId)) instanceof String && StrUtil.isNotBlank((String) e.get(String.valueOf(fieldId)))).collect(Collectors.toMap(e -> ((String) e.get(String.valueOf(fieldId))).split(",")[0], e -> e, (o1, o2) -> {
                    for (Map.Entry<String, Object> entry : o1.entrySet()) {
                        String key = entry.getKey();
                        Object value = entry.getValue();
                        if (key.equals(String.valueOf(fieldId)) && value instanceof String) {
                            entry.setValue(((String) value).split(",")[0]);
                        }
                        if (value instanceof String && NumberUtil.isNumber((String) value) && o2.get(key) instanceof String && NumberUtil.isNumber((String) o2.get(key))) {
                            BigDecimal add = NumberUtil.add((String) value, (String) o2.get(key));
                            entry.setValue(add.toString());
                        }
                    }
                    return o1;
                })).values().stream().collect(Collectors.toList());
            }
        }
        //如果有区域字段需要补充经纬度
        List<XhyFormField> regionField = fields.stream().filter(field -> FormFieldTypeEnum.REGION.getCode().equals(field.getParamType()) || FormFieldTypeEnum.ADDRESS.getCode().equals(field.getParamType())).collect(Collectors.toList());
        //遍历每条数据
        for (Map<String, Object> statMap : formStatList) {
            for (XhyFormField field : regionField) {
                Object regionName = statMap.get(String.valueOf(field.getId()));
                if (regionName instanceof String) {
                    RegionInfo regionInfo = RegionCache.getRegionInfoByFullName((String) regionName);
                    if (regionInfo != null) {
                        statMap.put("lat", regionInfo.getLat());
                        statMap.put("lng", regionInfo.getLng());
                    }
                }
            }
        }
        return formStatList;
    }

    /**
     * 复制表单页
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long copyPage(Long pageId, Boolean isSubPage) {
        XhyFormPage page = getPageById(pageId);
        AssertUtils.error(page == null, "要复制的表单页不存在！");
        List<XhyFormField> fields = getPageFields(page.getShId(), page.getFormId(), pageId);
        //保存page
        Date now = new Date();
        page.setId(SequenceUtils.getLongSequence());
        page.setCreateTime(now);
        page.setUpdateTime(now);
        page.setSortOrder(getPageMaxSort(page.getShId(), page.getFormId()) + 1);
        if (isSubPage != null && isSubPage) {
            page.setRefPageId(pageId);
            page.setSplitByType(false);
        }
        pageMapper.insert(page);
        //保存字段
        for (XhyFormField field : fields) {
            //子表单特殊处理
            if (FormFieldTypeEnum.SUB_FORM.getCode().equals(field.getParamType())) {
                field.setRefForm(copySubForm(field.getShId(), field.getRefForm()));
            }
            field.setId(SequenceUtils.getLongSequence());
            field.setPageId(page.getId());
            field.setCreateTime(now);
            field.setUpdateTime(now);
        }
        if (CollUtil.isNotEmpty(fields)) {
            fieldMapper.batchInsertSelectiveWithoutGeneratedKeys(fields);
        }
        return page.getId();
    }

    /**
     * 处理子表单的复制
     */
    private Long copySubForm(Integer shId, Long formId) {
        if (shId == null || formId == null) {
            return 0L;
        }
        XhyForm form = getForm(formId);
        if (form == null) {
            return 0L;
        }
        List<XhyFormField> fields = getPageFields(shId, formId, 0L);
        if (CollUtil.isEmpty(fields)) {
            return 0L;
        }
        //保存form
        form.setId(SequenceUtils.getLongSequence());
        Date now = new Date();
        form.setCreateTime(now);
        form.setUpdateTime(now);
        formMapper.insert(form);
        //保存字段
        for (XhyFormField field : fields) {
            field.setId(SequenceUtils.getLongSequence());
            field.setFormId(form.getId());
            field.setCreateTime(now);
            field.setUpdateTime(now);
        }
        if (CollUtil.isNotEmpty(fields)) {
            fieldMapper.batchInsertSelectiveWithoutGeneratedKeys(fields);
        }
        return form.getId();
    }

    @Override
    public Long getContactPageId(Integer shId, Long companyMemberForm) {
        List<XhyFormPage> pageList = getPageList(shId, companyMemberForm);
        return pageList.stream().filter(e -> e.getFlag().equals(SubjectEnum.CONTACT_FIELD_FORM.getSubjectType())).map(XhyFormPage::getId).findAny().orElse(null);
    }

    @Override
    public List<XhyFormField> getAutoCalcFields(Integer shId, Long formId) {
        Map<Long, String> subformIds = getFields(shId, formId, false).stream().filter(e -> FormFieldTypeEnum.SUB_FORM.getCode().equals(e.getParamType())).collect(Collectors.toMap(XhyFormField::getRefForm, XhyFormField::getFieldName));
        if (CollUtil.isEmpty(subformIds)) {
            return Collections.emptyList();
        }
        return getFieldsByFormIds(shId, new ArrayList<>(subformIds.keySet()), false).stream().filter(e -> FormFieldTypeEnum.STATISTICS.getCode().equals(e.getParamType())).peek(e -> e.setFormName(subformIds.get(e.getFormId()))).collect(Collectors.toList());
    }

    @Override
    public List<FormFieldBo> fillAutoCalFieldAns(AutoCalFieldDto autoCalFieldDto) {
        Integer shId = autoCalFieldDto.getShId();
        Long recordId = autoCalFieldDto.getRecordId();
        List<XhyFormField> autoCalcFields = getAutoCalcFields(shId, autoCalFieldDto.getCalForm());
        Map<Long, XhyFormField> statFieldMap = autoCalcFields.stream().collect(Collectors.toMap(XhyFormField::getId, Function.identity(), (a, b) -> a));
        autoCalFieldDto.getFields().forEach(e -> {
            FormParamLimit limit = e.getFormParamLimit();
            if (limit == null || StringUtils.isBlank(limit.getAutoCalcFormula())) {
                return;
            }
            String formula = limit.getAutoCalcFormula().trim();
            Set<Long> refFieldIds = AutoCalcFormulaUtil.extractFieldIds(formula);
            Map<Long, BigDecimal> values = new HashMap<>();
            Map<Long, AutoCalcAggResult> aggs = new HashMap<>();
            for (Long fieldId : refFieldIds) {
                XhyFormField statDef = statFieldMap.get(fieldId);
                if (statDef == null) {
                    log.warn("fillAutoCalFieldAns unknown stat fieldId={}", fieldId);
                    continue;
                }
                Long subFormId = statDef.getFormId();
                values.put(fieldId, getAutoCalValue(shId, subFormId, fieldId, recordId));
                aggs.put(fieldId, answerMapper.getAutoAggResult(shId, subFormId, fieldId));
            }
            try {
                BigDecimal finalScore = AutoCalcFormulaUtil.evaluate(formula, values, aggs);
                e.setAnswerItems(Collections.singletonList(new FormAnswerItem(formatAutoCalcScore(finalScore))));
            } catch (Exception ex) {
                log.warn("fillAutoCalFieldAns fieldId={}", e.getId(), ex);
            }
        });
        return autoCalFieldDto.getFields();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long saveForm(SimpleFormInfo formInfo, Integer shId) {
        ZPExample example = new ZPExample(XhyForm.class);
        example.and().andEqualTo("shId", shId).andEqualTo("title", formInfo.getFormName()).andEqualTo("deleted", 0);
        XhyForm exist = formMapper.selectByExampleLimitOne(example);
        if (exist != null) {
            throw new BizException("保存失败，表单已存在，如果需改表单信息，可获取表单字段后修改！formId:{}", exist.getId());
        }
        XhyForm form = buildForm(shId, 1, formInfo.getFormName());
        form.setUseTo(formInfo.getUseTo());
        formMapper.insertSelective(form);
        List<XhyFormPage> pageList = 
        // 任务 3990：透传页得分上限（打分表单每页上限）
        formInfo.getPageInfos().stream().map(e -> {
            XhyFormPage page = new XhyFormPage();
            page.setId(SequenceUtils.getLongSequence());
            page.setPageName(e.getPageName());
            page.setMultiAble(e.getMultiAble());
            page.setScoreLimit(e.getScoreLimit());
            page.setShId(shId);
            page.setFlag(SubjectEnum.getTypeByDesc(page.getPageName()));
            page.setFormId(form.getId());
            resolveFieldInfo(e, page);
            return page;
        }).collect(Collectors.toList());
        pageMapper.batchInsertSelectiveWithoutGeneratedKeys(pageList);
        return form.getId();
    }

    private void resolveFieldInfo(SimplePageInfo pageInfo, XhyFormPage page) {
        AtomicInteger incId = new AtomicInteger(1);
        AtomicInteger sort = new AtomicInteger(1);
        List<XhyFormField> fieldList = 
        // 任务 3990：透传字段打分属性（业务类型/计分方式/得分上限/数值范围/选项分值）
        // 任务 3990：子表字段同样透传打分属性
        pageInfo.getFieldInfos().stream().map(e -> {
            XhyFormField field = new XhyFormField();
            field.setShId(page.getShId());
            field.setFormId(page.getFormId());
            field.setSortOrder(sort.getAndIncrement());
            field.setPageId(page.getId());
            field.setId(SequenceUtils.getLongSequence());
            field.setTipMsg(e.getTipMsg());
            if (StringUtils.isNotBlank(e.getFullTips())) {
                field.setFullTips(cosClientUtils.uploadContent(e.getFullTips(), page.getShId()));
            }
            field.setFieldName(e.getFieldName());
            field.setParamType(e.getParamType());
            field.setRequired(e.getRequired());
            field.setFieldProperty(resolveFieldProperty(e.getFieldName()));
            fillScoreProps(field, e, incId);
            if (CollUtil.isNotEmpty(e.getNestedFields())) {
                AtomicInteger subSort = new AtomicInteger(1);
                field.setRefForm(createForm(page.getShId(), 1, field.getFieldName()));
                List<XhyFormField> subFields = e.getNestedFields().stream().map(f -> {
                    XhyFormField subField = new XhyFormField();
                    subField.setShId(page.getShId());
                    subField.setFormId(field.getRefForm());
                    subField.setSortOrder(subSort.getAndIncrement());
                    subField.setId(SequenceUtils.getLongSequence());
                    subField.setFieldName(f.getFieldName());
                    subField.setParamType(f.getParamType());
                    subField.setRequired(f.getRequired());
                    subField.setFieldProperty(resolveFieldProperty(f.getFieldName()));
                    fillScoreProps(subField, f, incId);
                    subField.setTipMsg(f.getTipMsg());
                    if (StringUtils.isNotBlank(f.getFullTips())) {
                        subField.setFullTips(cosClientUtils.uploadContent(f.getFullTips(), page.getShId()));
                    }
                    return subField;
                }).collect(Collectors.toList());
                fieldMapper.batchInsertSelectiveWithoutGeneratedKeys(subFields);
            }
            return field;
        }).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(fieldList)) {
            fieldMapper.batchInsertSelectiveWithoutGeneratedKeys(fieldList);
        }
    }

    /**
     * 任务 3990：透传打分属性到字段（业务类型/计分方式/得分上限/扩展参数/选项分值），
     * 字段级与子表单级共用，避免重复拼装
     */
    private void fillScoreProps(XhyFormField field, SimpleFieldInfo info, AtomicInteger incId) {
        field.setBzType(info.getBzType());
        field.setScoreCalcType(info.getScoreCalcType());
        field.setScoreLimit(info.getScoreLimit());
        field.setFormParamLimit(info.toFormParamLimit());
        if (CollUtil.isNotEmpty(info.getOptions())) {
            field.setOption(buildOptionsWithScore(info.getOptions(), info.getOptionScores(), incId));
        }
    }

    /**
     * 组装选项列表；选项分值按 optionScores 索引对应（长度不足时对应选项不带分值）
     */
    private List<FormOption> buildOptionsWithScore(List<String> options, List<Double> scores, AtomicInteger incId) {
        List<FormOption> optionList = new ArrayList<>();
        for (int i = 0; i < options.size(); i++) {
            FormOption option = new FormOption();
            option.setT(options.get(i));
            option.setId(incId.getAndIncrement());
            if (scores != null && i < scores.size() && scores.get(i) != null) {
                option.setV(scores.get(i));
            }
            optionList.add(option);
        }
        return optionList;
    }

    /**
     * 从 xhy_static_form_field 表中根据 fieldName 匹配 fieldProperty（用于 addForm 自动填充）。
     * 加缓存，整个 saveForm 过程只查一次。
     */
    private String resolveFieldProperty(String fieldName) {
        if (StringUtils.isBlank(fieldName)) {
            return null;
        }
        String trimmed = fieldName.trim();
        return buildStaticFieldPropertyCache().get(trimmed);
    }

    private Map<String, String> buildStaticFieldPropertyCache() {
        if (staticFieldPropertyCache != null) {
            return staticFieldPropertyCache;
        }
        synchronized (this) {
            if (staticFieldPropertyCache == null) {
                List<XhyStaticFormField> all = staticFormFieldMapper.selectAll();
                staticFieldPropertyCache = all.stream().filter(e -> StringUtils.isNotBlank(e.getFieldName()) && StringUtils.isNotBlank(e.getFieldProperty())).collect(Collectors.toMap(XhyStaticFormField::getFieldName, XhyStaticFormField::getFieldProperty, (a, b) -> a));
            }
            return staticFieldPropertyCache;
        }
    }

    private String formatAutoCalcScore(BigDecimal score) {
        if (score == null || score.setScale(2, RoundingMode.HALF_EVEN).compareTo(BigDecimal.ZERO) == 0) {
            return "0";
        }
        return NumberUtil.decimalFormat("#0.00", score);
    }

    private BigDecimal getAutoCalValue(Integer shId, Long formId, Long fieldId, Long recordId) {
        XhyFormAnswer answer = getAnsByRecordIdLimitOne(shId, formId, recordId);
        if (answer == null || CollUtil.isEmpty(answer.getAnswers())) {
            return BigDecimal.ZERO;
        }
        FormFieldBo statField = answer.getAnswers().stream().filter(f -> Objects.equals(fieldId, f.getId())).findAny().orElse(null);
        if (statField == null) {
            return BigDecimal.ZERO;
        }
        String raw = StringUtils.trimToEmpty(statField.getAnswer());
        if (StringUtils.isBlank(raw)) {
            List<XhyFormField> fieldDefs = getFields(shId, formId, false);
            recalcStatisticsFields(answer.getAnswers(), fieldDefs, shId, recordId);
            raw = StringUtils.trimToEmpty(statField.getAnswer());
            if (StringUtils.isNotBlank(raw)) {
                answer.setAnswer(answer.assembleAnswerMap());
                answerMapper.updateByPrimaryKeySelective(answer);
            }
        }
        try {
            return new BigDecimal(raw);
        } catch (NumberFormatException ex) {
            return BigDecimal.ZERO;
        }
    }
}
