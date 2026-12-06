package com.shy.db.bo.listener;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.exceptions.ExceptionUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.dto.UserExpertDto;
import com.shy.common.dto.bizForm.ExpertFormDto;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.common.entity.FormOption;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.common.enums.StaticFieldPool;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.db.entity.*;
import com.shy.db.service.ActorTypeRefService;
import com.shy.db.service.ExpertApplyTypeService;
import com.shy.db.service.ExpertCoreService;
import com.shy.db.service.ExpertFormService;
import com.shy.db.service.ExpertTagService;
import com.shy.db.service.UserService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author lxl
 * @date 2022/1/25
 * @desc
 */
public class ExpertImportListener extends AnalysisEventListener<Map<Integer, String>> {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ExpertImportListener.class);
    /**
     * 导入模板最前面那一列「专家类型」的列名：模板生成与本监听按同一个名字对上。
     * 它不属于专家表单的任何一页，一行填一个专家类型名称（填默认专家类型那行表示不归入任何类型）。
     */
    public static final String EXPERT_TYPE_COLUMN_NAME = "专家类型";
    /**
     * 主体类型：1 人员（对应 {@code xhy_actor_type_ref.subject_type}）
     */
    private static final Integer SUBJECT_TYPE_PERSON = 1;
    private final Integer shId;
    private final ExpertCoreService expertCoreService;
    private final ExpertFormService expertFormService;
    private final ExpertTagService expertTagService;
    private final UserService userService;
    /**
     * 归属回写入口：导入成功的人按它选中的专家类型建一条主体↔类型归属
     */
    private final ActorTypeRefService actorTypeRefService;
    private final List<UserExpertDto> allList;
    private final Map<String, Integer> tagAndIdMap;
    private final List<String> errorInfo;
    private final Map<Long, Map<String, FormFieldBo>> fieldMap;
    private final Map<Integer, String> headNameMaps;
    private final Map<Integer, String> colPageMaps;
    private final Map<String, FormPageBo> pageMap;
    /**
     * 本次导入固定的专家类型（人员类型 id；0=默认类型），所有行都归入该类型
     */
    private final Long actorTypeId;
    /**
     * 本次导入固定的专家类型名称，用于校验模板里的「专家类型」列
     */
    private final String actorTypeName;
    private final Long userPageId;
    private final Set<String> expertNos;

    public ExpertImportListener(ExpertCoreService expertCoreService, ExpertFormService expertFormService, ExpertTagService expertTagService, UserService userService, Integer shId, Map<String, Integer> tagAndIdMap, List<String> errorInfo, ActorTypeRefService actorTypeRefService, Long actorTypeId, String actorTypeName, List<FormPageBo> pages) {
        this.shId = shId;
        this.expertCoreService = expertCoreService;
        this.expertFormService = expertFormService;
        this.expertTagService = expertTagService;
        this.userService = userService;
        this.actorTypeRefService = actorTypeRefService;
        this.tagAndIdMap = tagAndIdMap;
        this.colPageMaps = new HashMap<>();
        this.allList = new ArrayList<>();
        this.headNameMaps = new HashMap<>();
        this.errorInfo = errorInfo;
        this.actorTypeId = actorTypeId == null ? 0L : actorTypeId;
        this.actorTypeName = StringUtils.isBlank(actorTypeName) ? "默认专家" : actorTypeName;
        // 模板/字段已按本次导入的专家类型准备好：页名→页、页id→字段名→字段，逐行解析不再查库
        this.pageMap = pages.stream().filter(e -> StringUtils.isNotBlank(e.getPageName())).collect(Collectors.toMap(FormPageBo::getPageName, e -> e, (a, b) -> a));
        Map<Long, Map<String, FormFieldBo>> pageFields = new HashMap<>();
        for (FormPageBo page : pages) {
            Map<String, FormFieldBo> fields = page.getPageFieldAnswers() == null ? new HashMap<>() : page.getPageFieldAnswers().stream().filter(e -> e != null && e.getFields() != null).flatMap(e -> e.getFields().stream()).filter(e -> e != null && StringUtils.isNotBlank(e.getFieldName())).collect(Collectors.toMap(FormFieldBo::getFieldName, e -> e, (a, b) -> a));
            pageFields.put(page.getId(), fields);
        }
        this.fieldMap = pageFields;
        FormPageBo userPage = pages.stream().filter(e -> Objects.equals(SubjectEnum.PERSON_FIELD_FORM.getSubjectType(), e.getFlag())).findAny().orElse(null);
        AssertUtils.error(userPage == null, "未找到个人信息页！");
        this.userPageId = userPage.getId();
        this.expertNos = new HashSet<>();
    }

    @Override
    public void invokeHeadMap(Map<Integer, String> headMap, AnalysisContext context) {
        Integer rowIndex = context.readRowHolder().getRowIndex();
        if (rowIndex == 1) {
            headNameMaps.putAll(headMap);
        } else {
            colPageMaps.putAll(headMap);
        }
    }

    @Override
    public void invoke(Map<Integer, String> data, AnalysisContext analysisContext) {
        UserFormDto userFormDto = new UserFormDto();
        ExpertFormDto expertFormDto = new ExpertFormDto();
        List<FormFieldBo> formAnswers = new ArrayList<>();
        int row = analysisContext.readRowHolder().getRowIndex() + 1;
        List<String> nonexistentTag = new ArrayList<>();
        for (Map.Entry<Integer, String> entry : data.entrySet()) {
            Integer col = entry.getKey();
            String ans = entry.getValue();
            // 「专家类型」是模板额外加的一列，不属于任何一页，必须在按页名找页之前处理；
            // 本次导入类型由下载模板时选定的类型决定，这里只做一致性校验，避免导入到别的类型
            if (EXPERT_TYPE_COLUMN_NAME.equals(colPageMaps.get(col))) {
                if (StringUtils.isNotBlank(ans)) {
                    String typeName = ans.trim();
                    AssertUtils.error(!typeName.equals(actorTypeName), "第{}行专家类型：{}与当前导入的专家类型「{}」不一致", row, typeName, actorTypeName);
                }
                continue;
            }
            FormPageBo page = pageMap.get(colPageMaps.get(col));
            AssertUtils.error(page == null, "第{}行未找到tab页信息！", row);
            String fieldName = headNameMaps.get(col);
            Map<String, FormFieldBo> pageFields = fieldMap.get(page.getId());
            FormFieldBo field = pageFields == null ? null : pageFields.get(fieldName);
            AssertUtils.error(field == null, "第{}行解析失败，请勿修改表头信息！", row);
            if (Boolean.TRUE.equals(field.getRequired()) && StringUtils.isBlank(ans)) {
                throw new ValidateException("字段：{}为必填项！", field.getFieldName());
            }
            if (StringUtils.isBlank(ans)) {
                continue;
            }
            String[] splitAns = ans.replaceAll(" ", "").split(",+|，+|\n+");
            List<String> options = field.getOption() == null ? Collections.emptyList() : field.getOption().stream().map(FormOption::getT).collect(Collectors.toList());
            if (FormFieldTypeEnum.hasOption(field.getParamType()) && !StaticFieldPool.CLASSIFICATION_ID_LIST.getFieldProperty().equals(field.getFieldProperty())) {
                Stream.of(splitAns).filter(e -> !options.contains(e)).findAny().ifPresent(option -> {
                    throw new ValidateException("字段：{}输入不合法，可选值：{}", field.getFieldName(), String.join(",", options));
                });
            }
            if (StaticFieldPool.CLASSIFICATION_ID_LIST.getFieldProperty().equals(field.getFieldProperty())) {
                //分割
                //去重 导入的时候专家类型名可能有重复
                splitAns = Stream.of(splitAns).distinct().toArray(String[]::new);
                for (String item : splitAns) {
                    if (!tagAndIdMap.containsKey(item)) {
                        nonexistentTag.add(item);
                    }
                }
                ans = Arrays.stream(splitAns).filter(t -> !nonexistentTag.contains(t)).collect(Collectors.joining(","));
            }
            FormFieldBo formFieldBo = new FormFieldBo();
            BeanUtils.copyProperties(field, formFieldBo);
            // 属人池字段用 refId 作为答案 key；类型专属字段没有 refId，保留字段自身 id
            if (Objects.equals(field.getPageId(), userPageId) && field.getRefId() != null && field.getRefId() > 0) {
                formFieldBo.setId(field.getRefId());
            }
            if (page.getMultiAble()) {
                List<FormFieldBo> fieldBos = dealMultiPage(formFieldBo, ans);
                formAnswers.addAll(fieldBos);
            } else {
                formFieldBo.setAnswerItems(formFieldBo.dealAnswer(ans, tagAndIdMap, true));
                formAnswers.add(formFieldBo);
            }
        }
        Map<Long, List<FormFieldBo>> map = formAnswers.stream().collect(Collectors.groupingBy(FormFieldBo::getPageId));
        List<FormFieldBo> expertFormAns = formAnswers.stream().filter(e -> !e.getPageId().equals(userPageId)).collect(Collectors.toList());
        userFormDto.setFormAnswers(map.get(userPageId));
        userFormDto.fillPropertyValues();
        if (StringUtils.isBlank(userFormDto.getMobile())) {
            userFormDto.setMobile(userFormDto.getIdCard());
        }
        AssertUtils.error(StringUtils.isBlank(userFormDto.getMobile()), "第{}行未输入手机号或身份证号", row);
        expertFormDto.setFormAnswers(expertFormAns);
        expertFormDto.fillPropertyValues();
        //添加提示, 只添加一次
        if (row == 2) {
            errorInfo.add("下列行中不存在这些专家分类 导入时已经忽略, 如需要请先在系统中添加后再导入");
        }
        //将错误信息存入
        if (!nonexistentTag.isEmpty()) {
            errorInfo.add("行数" + row + "：" + nonexistentTag);
        }
        nonexistentTag.clear();
        UserExpertDto userExpert = new UserExpertDto();
        userExpert.setExpert(expertFormDto);
        userExpert.setUser(userFormDto);
        userExpert.setActorTypeId(actorTypeId);
        if (CommonUtil.isNotBlank(expertFormDto.getExpertNo())) {
            if (expertNos.contains(expertFormDto.getExpertNo())) {
                errorInfo.add("专家编号：" + expertFormDto.getExpertNo() + "重复");
            } else {
                expertNos.add(expertFormDto.getExpertNo());
            }
        }
        allList.add(userExpert);
    }

    private List<FormFieldBo> dealMultiPage(FormFieldBo formFieldBo, String ans) {
        List<String> list = CommonUtil.getTrimBothCharsArray(ans);
        AtomicInteger idx = new AtomicInteger(0);
        return list.stream().map(e -> {
            FormFieldBo item = new FormFieldBo();
            BeanUtils.copyProperties(formFieldBo, item);
            item.setIdx(idx.incrementAndGet());
            item.setAnswerItems(item.dealAnswer(e, tagAndIdMap, true));
            return item;
        }).collect(Collectors.toList());
    }

    @Override
    public void onException(Exception exception, AnalysisContext context) throws Exception {
        Throwable rootCause = ExceptionUtil.getRootCause(exception);
        log.error("读取excel出错！", rootCause);
        int rowIndex = context.readRowHolder().getRowIndex() + 1;
        throw new ValidateException("excel解析出错，第" + rowIndex + "行：" + exception.getMessage());
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext analysisContext) {
        List<String> mobiles = allList.stream().map(e -> e.getUser().getMobile()).filter(StringUtils::isNotBlank).distinct().collect(Collectors.toList());
        if (mobiles.size() != allList.size()) {
            throw new ValidateException("导入失败，表格中有重复的手机号/身份证！");
        }
        Map<String, XhyUser> userMap = userService.getByMobiles(shId, mobiles);
        Map<Long, ZpExpertInfo> expertInfoMap = expertCoreService.getExpertMapByUserIds(userMap.values().stream().map(XhyUser::getId).collect(Collectors.toList()));
        // 用户是否存在系统中
        List<UserFormDto> updateUsers = allList.stream().filter(e -> userMap.containsKey(e.getUser().getMobile())).map(e -> {
            XhyUser exist = userMap.get(e.getUser().getMobile());
            e.getUser().setUserId(exist.getId());
            return e.getUser();
        }).collect(Collectors.toList());
        List<String> addExpertNos = new ArrayList<>();
        Map<String, Long> updateExpertNos = new HashMap<>();
        // 系统不存在该用户 那么就是添加新用户 添加新用户和专家信息
        List<UserFormDto> addUsers = allList.stream().filter(e -> !userMap.containsKey(e.getUser().getMobile())).map(e -> {
            e.getUser().setUserId(SequenceUtils.getLongSequence());
            return e.getUser();
        }).collect(Collectors.toList());
        List<ExpertFormDto> updateExpertInfos = allList.stream().filter(e -> expertInfoMap.containsKey(e.getUser().getUserId())).map(e -> {
            ZpExpertInfo expertInfo = expertInfoMap.get(e.getUser().getUserId());
            e.getExpert().setExpertId(expertInfo.getId());
            if (CommonUtil.isNotBlank(e.getExpert().getExpertNo())) {
                updateExpertNos.put(e.getExpert().getExpertNo(), expertInfo.getId());
            }
            return e.getExpert();
        }).collect(Collectors.toList());
        List<ExpertFormDto> addExpertInfos = allList.stream().filter(e -> !expertInfoMap.containsKey(e.getUser().getUserId())).map(e -> {
            e.getExpert().setExpertId(SequenceUtils.getLongSequence());
            e.getExpert().setUserId(e.getUser().getUserId());
            if (CommonUtil.isNotBlank(e.getExpert().getExpertNo())) {
                addExpertNos.add(e.getExpert().getExpertNo());
            }
            return e.getExpert();
        }).collect(Collectors.toList());
        StringBuilder result = new StringBuilder();
        if (CollUtil.isNotEmpty(addExpertNos)) {
            List<ZpExpertInfo> addExists = expertCoreService.findByExpertNos(shId, addExpertNos);
            if (CollUtil.isNotEmpty(addExists)) {
                result.append(addExists.stream().map(ZpExpertInfo::getExpertNo).collect(Collectors.joining(",")));
            }
        }
        if (CollUtil.isNotEmpty(updateExpertNos)) {
            List<ZpExpertInfo> updateExists = expertCoreService.findByExpertNos(shId, ListUtil.toList(updateExpertNos.keySet()));
            updateExists = updateExists.stream().filter(e -> !e.getId().equals(updateExpertNos.get(e.getExpertNo()))).collect(Collectors.toList());
            if (CollUtil.isNotEmpty(updateExists)) {
                result.append(updateExists.stream().map(ZpExpertInfo::getExpertNo).collect(Collectors.joining(",")));
            }
        }
        if (CommonUtil.isNotBlank(result.toString())) {
            throw new ValidateException("下列专家编号已存在：{}", result);
        }
        // 添加相关信息
        expertFormService.batchInsert(addExpertInfos, shId);
        expertFormService.batchUpdate(updateExpertInfos, shId);
        userService.batchUpdate(shId, updateUsers);
        userService.batchInsert(shId, addUsers);
        addExpertInfos.addAll(updateExpertInfos);
        // 逐行收尾：打专家分类标签，并按这一行填的专家类型回写主体↔类型归属（默认专家类型不建归属，
        // 与审核入库、手工添加保持同一口径）；归属由归属服务按 (协会, 主体, 类型) 幂等保证，重复导入不会多出重复行
        for (UserExpertDto item : allList) {
            expertTagService.processExpertTagItems(item.getExpert().getExpertId(), shId, item.getExpert().getClassificationIdList());
            Long actorTypeId = item.getActorTypeId();
            if (actorTypeId != null && !ExpertApplyTypeService.DEFAULT_ACTOR_TYPE_ID.equals(actorTypeId)) {
                actorTypeRefService.upsert(shId, SUBJECT_TYPE_PERSON, item.getUser().getUserId(), actorTypeId);
            }
        }
        // 插入导入的有效数据数量
        errorInfo.add("导入有效数据量: " + addExpertInfos.size() + "条!");
    }
}
