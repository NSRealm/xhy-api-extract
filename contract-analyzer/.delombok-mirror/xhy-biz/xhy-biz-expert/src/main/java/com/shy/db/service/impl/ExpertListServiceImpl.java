package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.DesensitizedUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.bo.ExpertSearchBo;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.vo.ExpertSimpleInfo;
import com.shy.common.vo.SearchFieldVo;
import com.shy.db.bo.ExpertFilterIdsBo;
import com.shy.db.bo.PcExpertSearchBo;
import com.shy.db.dao.ZpExpertInfoMapper;
import com.shy.db.entity.XhyExpertApplyType;
import com.shy.db.entity.XhyFormField;
import com.shy.db.entity.XhyGlobalConfig;
import com.shy.db.entity.XhyGlobalFormConfig;
import com.shy.db.entity.XhyUser;
import com.shy.db.entity.ZpExpertInfo;
import com.shy.db.service.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ExpertListServiceImpl implements ExpertListService {

    @Autowired
    private ZpExpertInfoMapper expertInfoMapper;
    @Autowired
    private FormService formService;
    @Autowired
    private AdminService adminService;
    @Autowired
    private ChamberConfigService chamberConfigService;
    @Autowired
    private DynamicFieldShowService dynamicFieldShowService;
    @Autowired
    private UserService userService;
    @Autowired
    private ActorTypeRefService actorTypeRefService;
    @Autowired
    private ExpertApplyTypeService expertApplyTypeService;

    /**
     * 主体类型：1 人员 2 单位（对应 {@code xhy_actor_type.subject_type}）
     */
    private static final Integer SUBJECT_TYPE_PERSON = 1;

    @Override
    public Map<String, Object> getList(Integer shId, String keyword, Integer tagId, Integer page, Integer size) {
        if (StringUtils.isNotBlank(keyword)) {
            keyword = "%" + keyword + "%";
        }
        PageHelper.startPage(page, size);
        List<ExpertSimpleInfo> list = expertInfoMapper.getList(shId, keyword, tagId, null, null, null, null, null, null, null);

        list.forEach(e -> e.setAge(e.getBirthday() == null || e.getBirthday().isAfter(LocalDate.now()) ? -1 :
                LocalDateTimeUtil.betweenPeriod(e.getBirthday(), LocalDate.now()).getYears()));
        Map<String, Object> map = new HashMap<>(2);
        map.put("list", list);
        map.put("total", ((int) PageInfo.of(list).getTotal()));
        return map;
    }

    @Override
    public Map<String, Object> getListWithFields(ExpertSearchBo expertSearchBo, Long userId) {
        List<ExpertSimpleInfo> list = getExpertsByCondition(expertSearchBo, userId);

        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(expertSearchBo.getShId());
        formService.setListColumnFormAnswers(expertSearchBo.getShId(), formConfig.getExpertForm(), list, false);
        fillTypeColumnAnswers(expertSearchBo.getShId(), formConfig, expertSearchBo.getActorTypeId(), list);

        checkListCover(expertSearchBo.getShId(), list);
        fillExpertTypes(expertSearchBo.getShId(), list);

        Map<String, Object> map = new HashMap<>(2);
        map.put("list", list);
        map.put("total", ((int) PageInfo.of(list).getTotal()));
        return map;
    }

    @Override
    public List<ExpertSimpleInfo> getExpertsByCondition(ExpertSearchBo expertSearchBo, Long userId) {
        String keyword = expertSearchBo.getKeyword();
        List<Integer> tagIds = expertSearchBo.getTagIds();
        if (CollUtil.isEmpty(tagIds) && expertSearchBo.getTagId() != null) {
            tagIds = Collections.singletonList(expertSearchBo.getTagId());
        }
        Integer shId = expertSearchBo.getShId();
        Integer page = expertSearchBo.getPage();
        Integer size = expertSearchBo.getSize();
        Integer status = expertSearchBo.getStatus();
        String adminRegion = adminService.getAdminRegion(shId, userId);

        return getExpertsByCondition(expertSearchBo.getSearchCondition(), shId, keyword, page, size, tagIds, adminRegion, status,
                expertSearchBo.getNeedPage(), expertSearchBo.getActorTypeId());
    }

    @Override
    public Map<String, Object> getExpertListForPc(Integer shId, PcExpertSearchBo expertSearchBo) {
        List<ExpertSimpleInfo> simpleInfos = getExpertsByCondition(expertSearchBo.getSearchCondition(), shId, null,
                expertSearchBo.getPage(), expertSearchBo.getSize(), null, null, null, true, null);

        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        formService.setListColumnFormAnswers(shId, formConfig.getExpertForm(), simpleInfos, false);

        simpleInfos.forEach(e -> {
            e.setUsername(null);
            e.setMobile(null);
        });

        dynamicFieldShowService.filterNotShowFieldAndCoverAnswer(shId, formConfig.getExpertForm(), 2, simpleInfos);

        Map<String, Object> map = new HashMap<>(2);
        map.put("list", simpleInfos);
        map.put("total", ((int) PageInfo.of(simpleInfos).getTotal()));
        return map;
    }

    @Override
    public ExpertSimpleInfo expertDetailForPc(Integer shId, Long expertId) {
        ZpExpertInfo expertInfo = expertInfoMapper.selectByPrimaryKey(expertId);
        ExpertSimpleInfo expertSimpleInfo = new ExpertSimpleInfo();
        BeanUtils.copyProperties(expertInfo, expertSimpleInfo);

        XhyUser user = userService.getById(expertInfo.getUserId());
        expertSimpleInfo.setIdPhoto(user.getIdPhoto());

        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        formService.setListColumnFormAnswers(shId, formConfig.getExpertForm(), Collections.singletonList(expertSimpleInfo), false);

        dynamicFieldShowService.filterNotShowFieldAndCoverAnswer(shId, formConfig.getExpertForm(), 1, Collections.singletonList(expertSimpleInfo));

        return expertSimpleInfo;
    }

    @Override
    public List<ExpertSimpleInfo> getExpertsByShId(Integer shId, String keyword) {
        keyword = "%" + keyword + "%";
        return expertInfoMapper.getExpertsByShId(shId, keyword);
    }

    private List<ExpertSimpleInfo> getExpertsByCondition(List<SearchFieldVo> searchCondition, Integer shId, String keyword,
                                                         Integer page, Integer size, List<Integer> tagIds, String adminRegion,
                                                         Integer status, Boolean needPage, Long actorTypeId) {
        // 表单搜索条件 + 专家类型归属统一解析成 id 集合（导出复用同一套口径，见 buildExport）
        ExpertFilterIdsBo filterIds = resolveFilterIds(shId, searchCondition, actorTypeId);
        if (filterIds.isEmpty()) {
            return new ArrayList<>(0);
        }

        if (StringUtils.isNotBlank(keyword)) {
            keyword = "%" + keyword + "%";
        }
        if (needPage) {
            PageHelper.startPage(page, size);
        }

        return expertInfoMapper.getList(shId, keyword, null, tagIds, null, filterIds.getExpertIds(), filterIds.getUserIds(),
                filterIds.getExcludeUserIds(), adminRegion, status);
    }

    @Override
    public ExpertFilterIdsBo resolveFilterIds(Integer shId, List<SearchFieldVo> searchCondition, Long actorTypeId) {
        ExpertFilterIdsBo filterIds = new ExpertFilterIdsBo();
        List<Long> expertIds = null;
        List<Long> userIds = null;
        if (CollUtil.isNotEmpty(searchCondition)) {
            XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
            List<Long> fieldIds = searchCondition.stream().map(SearchFieldVo::getFieldId).collect(Collectors.toList());
            Map<Long, XhyFormField> fieldMap = formService.getFieldByIds(fieldIds);
            // 专家类型资料表单里的字段：答案存在专家表单或属人池里，要改判到答案所在的表单（见 resolveSearchFormId）
            Set<Long> typeFormIds = listExpertTypeFormIds(shId);
            searchCondition.forEach(e -> {
                XhyFormField formField = fieldMap.getOrDefault(e.getFieldId(), new XhyFormField());
                e.setFormId(resolveSearchFormId(formConfig, formField, typeFormIds));
            });

            Map<Long, List<SearchFieldVo>> groupConditions = searchCondition.stream()
                    .collect(Collectors.groupingBy(SearchFieldVo::getFormId));
            for (Map.Entry<Long, List<SearchFieldVo>> entry : groupConditions.entrySet()) {
                Long formId = entry.getKey();
                List<Long> recordIds;
                try {
                    recordIds = formService.searchRecord(shId, formId, entry.getValue(), true);
                } catch (Exception e) {
                    filterIds.setEmpty(true);
                    return filterIds;
                }
                if (formId.equals(formConfig.getUserPool())) {
                    userIds = userIds == null ? recordIds : new ArrayList<>(CollUtil.intersection(userIds, recordIds));
                    if (userIds.isEmpty()) {
                        filterIds.setEmpty(true);
                        return filterIds;
                    }
                }
                if (formId.equals(formConfig.getExpertForm())) {
                    expertIds = expertIds == null ? recordIds : new ArrayList<>(CollUtil.intersection(expertIds, recordIds));
                    if (expertIds.isEmpty()) {
                        filterIds.setEmpty(true);
                        return filterIds;
                    }
                }
            }
            if (expertIds != null && expertIds.isEmpty()) {
                filterIds.setEmpty(true);
                return filterIds;
            }
            if (userIds != null && userIds.isEmpty()) {
                filterIds.setEmpty(true);
                return filterIds;
            }
        }

        // 按专家类型筛：类型以「主体↔类型」归属为准（不带审核状态）——只申请入库、没有从业记录的专家也要能查出来，
        // 所以不能用从业口径的"已审核"查询。求出的 userIds 与其它条件求交，且必须在 PageHelper.startPage 之前算完，
        // 否则这次预查会把分页参数消费掉。
        List<Long> excludeUserIds = null;
        if (actorTypeId != null) {
            if (ExpertApplyTypeService.DEFAULT_ACTOR_TYPE_ID.equals(actorTypeId)) {
                // 默认专家类型不建归属行，它的口径是"没有被归到其它启用中的专家类型"的人：
                // 存量专家与走默认专家表单入库的人都在这个 tab 里。不能退化成"不筛选"，
                // 否则选了某个类型的专家会同时出现在默认 tab 里；被停用的类型不再排除，其专家回到这里。
                excludeUserIds = expertApplyTypeService.listTypedSubjectIds(shId);
            } else {
                List<Long> typeUserIds = actorTypeRefService.listSubjectIdsByType(shId, SUBJECT_TYPE_PERSON, actorTypeId);
                userIds = userIds == null ? typeUserIds : new ArrayList<>(CollUtil.intersection(userIds, typeUserIds));
                if (userIds.isEmpty()) {
                    filterIds.setEmpty(true);
                    return filterIds;
                }
            }
        }

        filterIds.setExpertIds(expertIds);
        filterIds.setUserIds(userIds);
        filterIds.setExcludeUserIds(excludeUserIds);
        return filterIds;
    }

    /**
     * 给列表里的专家补上所属专家类型。
     * <p>
     * 按"类型 → 该类型下的主体集合"反查，而不是逐个专家查归属：专家类型是配置数据（每协会个位数），
     * 这样不会在循环里查库。
     */
    private void fillExpertTypes(Integer shId, List<ExpertSimpleInfo> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        // 专家类型是配置数据；停用的类型仍要显示已有专家的类型名，不能只取启用中的
        List<XhyExpertApplyType> types = expertApplyTypeService.getList(shId, null);
        if (CollUtil.isEmpty(types)) {
            return;
        }
        Map<Long, List<ExpertSimpleInfo.ExpertTypeItem>> typeMap = new HashMap<>();
        for (XhyExpertApplyType type : types) {
            List<Long> subjectIds = actorTypeRefService.listSubjectIdsByType(shId, SUBJECT_TYPE_PERSON, type.getActorTypeId());
            if (CollUtil.isEmpty(subjectIds)) {
                continue;
            }
            for (Long subjectId : subjectIds) {
                ExpertSimpleInfo.ExpertTypeItem item = new ExpertSimpleInfo.ExpertTypeItem();
                item.setActorTypeId(type.getActorTypeId());
                item.setTypeName(type.getTypeName());
                typeMap.computeIfAbsent(subjectId, key -> new ArrayList<>()).add(item);
            }
        }
        list.forEach(e -> e.setExpertTypes(typeMap.getOrDefault(e.getUserId(), new ArrayList<>(0))));
    }

    /**
     * 专家库列表按当前 tab 的专家类型补列取值。
     * <p>
     * 类型 tab 的列池里，「个人信息」页用的是该人员类型表单的字段（见 {@code ExpertListColumnFormHandler}，
     * 与详情页同一套整页替换），主表单那一次填充只按专家表单自己的字段表取数，所以这里补两类：
     * <ul>
     *   <li>与属人池同 key 的字段（{@code ref_id > 0}）：值存在属人池的答案行里，按 {@code ref_id} 命中；</li>
     *   <li>类型专属字段（{@code ref_id} 为空）：答案不落任何资料池、也不在主表单字段表里，按存储 key 从
     *       专家答案行（原始 map）里取。</li>
     * </ul>
     */
    private void fillTypeColumnAnswers(Integer shId, XhyGlobalFormConfig formConfig, Long actorTypeId, List<ExpertSimpleInfo> list) {
        Long typeFormId = expertApplyTypeService.getTypeFormId(shId, actorTypeId);
        if (typeFormId == null || CollUtil.isEmpty(list)) {
            return;
        }
        List<XhyFormField> typeFields = formService.getFields(shId, typeFormId, false);
        if (CollUtil.isEmpty(typeFields)) {
            return;
        }
        // 属人池那一份（兜底）：与 setListColumnFormAnswers 内部同一套取数方式，按 refId 命中
        List<Long> userIds = list.stream().map(ExpertSimpleInfo::getUserId).filter(Objects::nonNull)
                .distinct().collect(Collectors.toList());
        Map<Long, Map<Long, List<FormAnswerItem>>> poolAnswers = userIds.isEmpty() ? new HashMap<>(0)
                : formService.getFieldAnswers(shId, formConfig.getUserPool(), userIds);

        // 原始答案行：行上的 answer 是按存储 key 索引的原始 map，类型专属字段直接按 key 取
        List<Long> expertIds = list.stream().map(ExpertSimpleInfo::getId).collect(Collectors.toList());
        Map<Long, Map<String, List<FormAnswerItem>>> storedAnswers = new HashMap<>();
        formService.getAnsByRecordIds(shId, formConfig.getExpertForm(), expertIds).stream()
                .filter(e -> e.getAnswer() != null)
                .forEach(e -> {
                    Map<String, List<FormAnswerItem>> row = storedAnswers.computeIfAbsent(e.getRecordId(), key -> new HashMap<>());
                    e.getAnswer().forEach(row::putIfAbsent);
                });

        list.forEach(item -> {
            Map<Long, List<FormAnswerItem>> pool = poolAnswers.getOrDefault(item.getUserId(), Collections.emptyMap());
            Map<String, List<FormAnswerItem>> stored = storedAnswers.getOrDefault(item.getId(), Collections.emptyMap());
            typeFields.forEach(field -> {
                List<FormAnswerItem> items = field.getRefId() != null && field.getRefId() > 0
                        ? pool.get(field.getRefId())
                        : stored.get(field.getAnswerMapKey());
                if (CollUtil.isNotEmpty(items)) {
                    item.getFieldAnswers().put(field.getId(), items);
                }
            });
        });
    }

    /**
     * 该协会专家类型所关联的人员类型表单 id（含停用类型 —— 停用类型的 tab 仍可查看/搜索）——
     * 用于判断一个搜索字段是不是"类型资料表单里的字段"
     */
    private Set<Long> listExpertTypeFormIds(Integer shId) {
        return expertApplyTypeService.getList(shId, null).stream()
                .map(e -> expertApplyTypeService.getTypeFormId(shId, e.getActorTypeId()))
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    /**
     * 搜索字段该落到哪张表单上查答案。
     * <p>
     * 人员类型表单里的字段，答案并不存在那张表单的答案行上：与属人池同 key 的字段值在属人池、
     * 类型专属字段的答案落在专家表单的个人信息页那一行 —— 按字段自己的归属表单去查会一条都查不到。
     */
    private Long resolveSearchFormId(XhyGlobalFormConfig formConfig, XhyFormField field, Set<Long> typeFormIds) {
        if (field.getFormId() == null || !typeFormIds.contains(field.getFormId())) {
            return field.getFormId();
        }
        return field.getRefId() != null && field.getRefId() > 0 ? formConfig.getUserPool() : formConfig.getExpertForm();
    }

    private void checkListCover(Integer shId, List<ExpertSimpleInfo> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        XhyGlobalConfig chamberSetting = chamberConfigService.getGlobalConfig(shId);
        if (chamberSetting == null) {
            return;
        }
        if (Objects.equals(chamberSetting.getListCoverMobile(), true)) {
            for (ExpertSimpleInfo record : list) {
                if (record != null && record.getMobile() != null) {
                    record.setMobile(DesensitizedUtil.mobilePhone(record.getMobile()));
                }
            }
        }
    }
}
