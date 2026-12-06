package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.DesensitizedUtil;
import com.github.pagehelper.PageHelper;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.PageFieldBo;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.vo.OfferListItem;
import com.shy.common.vo.SearchFieldVo;
import com.shy.db.bo.OfferSearchBo;
import com.shy.db.dao.XhyMemberOfferMapper;
import com.shy.db.entity.XhyAdmin;
import com.shy.db.entity.XhyFormAnswer;
import com.shy.db.entity.XhyFormField;
import com.shy.db.entity.XhyGlobalFormConfig;
import com.shy.db.entity.XhyMemberOffer;
import com.shy.db.service.AdminService;
import com.shy.db.service.ChamberConfigService;
import com.shy.db.service.FormService;
import com.shy.db.service.MemberOfferSearchService;
import com.shy.db.util.MemberBranchScopeGuard;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import static com.shy.common.enums.StaticFieldPool.ID_CARD;
import static com.shy.common.enums.StaticFieldPool.MOBILE;

@Service
public class MemberOfferSearchServiceImpl implements MemberOfferSearchService {

    @Autowired
    private XhyMemberOfferMapper memberOfferMapper;
    @Autowired
    private AdminService adminService;
    @Autowired
    private FormService formService;
    @Autowired
    private ChamberConfigService chamberConfigService;
    @Autowired
    private MemberBranchScopeGuard branchScopeGuard;

    @Override
    public List<OfferListItem> getOfferListItems(OfferSearchBo memberSearchBo, Long userId) {
        Integer shId = memberSearchBo.getShId();
        // 分会管理员只能看本机构：未传机构按本机构，传了别的机构直接无访问权限（不再静默改成本机构）
        memberSearchBo.setBranchId(branchScopeGuard.scopeBranch(memberSearchBo.getBranchId()));
        memberSearchBo.checkSortField();
        // 动态字段先换算成任职、用户或单位 ID，避免预查询占用列表的 PageHelper 分页。
        if (!applySearchConditions(memberSearchBo)) {
            return Collections.emptyList();
        }
        if (memberSearchBo.getPage() != null && memberSearchBo.getSize() != null) {
            PageHelper.startPage(memberSearchBo.getPage(), memberSearchBo.getSize());
        }
        List<OfferListItem> itemList = memberOfferMapper.getMemberOffersByCondition(memberSearchBo, null, true);
        setMemberFieldAnswer(shId, itemList);
        return itemList;
    }

    @Override
    public List<OfferListItem> getOfferListItemsForPc(OfferSearchBo searchBo) {
        searchBo.checkSortField();
        if (searchBo.getPage() != null && searchBo.getSize() != null) {
            PageHelper.startPage(searchBo.getPage(), searchBo.getSize());
        }
        List<OfferListItem> itemList = memberOfferMapper.getMemberOffersByCondition(searchBo, null, true);
        setMemberFieldAnswer(searchBo.getShId(), itemList);
        return itemList;
    }

    /**
     * 将动态表单搜索条件转换为任职列表 Mapper 可直接使用的 ID 条件。
     */
    private boolean applySearchConditions(OfferSearchBo searchBo) {
        List<SearchFieldVo> conditions = searchBo.getSearchCondition();
        if (CollUtil.isEmpty(conditions)) {
            return true;
        }

        // 缓存中可能保留空搜索项，空项不应改变原列表结果。
        conditions.removeIf(condition -> !condition.hasSearchValue()
                && StringUtils.isBlank(condition.getStartTime())
                && StringUtils.isBlank(condition.getEndTime()));
        if (CollUtil.isEmpty(conditions)) {
            return true;
        }

        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(searchBo.getShId());
        Map<Long, List<SearchFieldVo>> groupConditions = groupSearchConditions(
                conditions, formConfig, searchBo.getShId());
        return !groupConditions.isEmpty()
                && applyGroupedSearchConditions(searchBo, formConfig, groupConditions);
    }

    /**
     * 校验字段归属，并按答案实际所在的资料池分组。
     */
    private Map<Long, List<SearchFieldVo>> groupSearchConditions(List<SearchFieldVo> conditions,
                                                                 XhyGlobalFormConfig formConfig, Integer shId) {
        List<Long> fieldIds = conditions.stream()
                .map(SearchFieldVo::getFieldId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        if (CollUtil.isEmpty(fieldIds)) {
            return Collections.emptyMap();
        }

        Map<Long, XhyFormField> fieldMap = formService.getFieldByIds(fieldIds);
        // 无效字段或其它协会字段不能静默退化成全量查询，也不能参与当前协会的数据检索。
        if (conditions.stream().anyMatch(condition -> {
            XhyFormField field = fieldMap.get(condition.getFieldId());
            return field == null || !Objects.equals(field.getShId(), shId);
        })) {
            return Collections.emptyMap();
        }

        for (SearchFieldVo condition : conditions) {
            XhyFormField field = fieldMap.get(condition.getFieldId());
            Long formId = field.getFormId();
            // 任职表单的正式任职答案实际落在会员资料池，recordId 对应任职 ID。
            if (Objects.equals(formId, formConfig.getOfferForm())) {
                formId = formConfig.getMemberPool();
            }
            if (formId == null) {
                return Collections.emptyMap();
            }
            if (!Objects.equals(formId, formConfig.getMemberPool())
                    && !Objects.equals(formId, formConfig.getUserPool())
                    && !Objects.equals(formId, formConfig.getCompanyPool())) {
                return Collections.emptyMap();
            }
            condition.setFormId(formId);
        }
        return conditions.stream().collect(Collectors.groupingBy(SearchFieldVo::getFormId));
    }

    private boolean applyGroupedSearchConditions(OfferSearchBo searchBo, XhyGlobalFormConfig formConfig,
                                                  Map<Long, List<SearchFieldVo>> groupConditions) {
        List<Long> offerIds = null;
        List<Long> userIds = null;
        List<Long> companyIds = null;
        for (Map.Entry<Long, List<SearchFieldVo>> entry : groupConditions.entrySet()) {
            Long formId = entry.getKey();
            // 同一答案池内由表单服务按 AND 查询，跨池结果再交给任职 SQL 取交集。
            List<Long> recordIds = formService.searchRecord(
                    searchBo.getShId(), formId, entry.getValue(), false);

            if (Objects.equals(formId, formConfig.getMemberPool())) {
                offerIds = intersectRecordIds(offerIds, recordIds);
                if (offerIds.isEmpty()) {
                    return false;
                }
            } else if (Objects.equals(formId, formConfig.getUserPool())) {
                userIds = intersectRecordIds(userIds, recordIds);
                if (userIds.isEmpty()) {
                    return false;
                }
            } else if (Objects.equals(formId, formConfig.getCompanyPool())) {
                companyIds = intersectRecordIds(companyIds, recordIds);
                if (companyIds.isEmpty()) {
                    return false;
                }
            } else {
                return false;
            }
        }

        if (offerIds != null) {
            searchBo.setIds(offerIds);
        }
        if (userIds != null) {
            searchBo.setUserIds(userIds);
        }
        if (companyIds != null) {
            searchBo.setCompanyIds(companyIds);
        }
        return true;
    }

    private List<Long> intersectRecordIds(List<Long> currentIds, List<Long> newIds) {
        if (CollUtil.isEmpty(newIds)) {
            return Collections.emptyList();
        }
        if (currentIds == null) {
            return new ArrayList<>(newIds);
        }
        return new ArrayList<>(CollUtil.intersection(currentIds, newIds));
    }

    private void setMemberFieldAnswer(Integer shId, List<OfferListItem> list) {
        List<Long> offerIds = list.stream().map(OfferListItem::getOfferId).collect(Collectors.toList());
        List<Long> userIds = list.stream().map(OfferListItem::getUserId).filter(Objects::nonNull).collect(Collectors.toList());

        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        List<XhyFormAnswer> memberAnswers = formService.getAnsByRecordIds(shId, formConfig.getMemberPool(), offerIds);
        Map<Long, Map<String, List<FormAnswerItem>>> memberAnsMap = memberAnswers.stream().filter(e -> e.getRecordId() != null)
                .collect(Collectors.toMap(XhyFormAnswer::getRecordId, XhyFormAnswer::answerKeyItemMap, (a, b) -> a));

        List<XhyFormAnswer> userAnswers = formService.getAnsByRecordIds(shId, formConfig.getUserPool(), userIds);
        Map<Long, Map<String, List<FormAnswerItem>>> userAnsMap = userAnswers.stream().filter(e -> e.getRecordId() != null)
                .collect(Collectors.toMap(XhyFormAnswer::getRecordId, XhyFormAnswer::answerKeyItemMap, (a, b) -> a));

        List<PageFieldBo> memberPageFields = formService.getMemberPageFields(shId, 4);
        boolean coverMobile = chamberConfigService.checkListCoverMobile(shId, true);

        list.forEach(e -> {
            Map<String, List<FormAnswerItem>> ansMap = memberAnsMap.getOrDefault(e.getOfferId(), new HashMap<>(0));
            Map<String, List<FormAnswerItem>> userAns = userAnsMap.getOrDefault(e.getUserId(), new HashMap<>(0));
            ansMap.putAll(userAns);
            List<FormFieldBo> formAnswers = new ArrayList<>();
            for (PageFieldBo pageFieldBo : memberPageFields) {
                List<FormFieldBo> fieldBos = pageFieldBo.getFields().stream().map(f -> {
                    FormFieldBo formFieldBo = new FormFieldBo();
                    BeanUtils.copyProperties(f, formFieldBo);
                    formFieldBo.setAnswerItems(ansMap.get(f.getAnswerMapKey()));
                    if (coverMobile && CollUtil.isNotEmpty(formFieldBo.getAnswerItems())
                            && MOBILE.getFieldProperty().equals(f.getFieldProperty())) {
                        formFieldBo.getAnswerItems().forEach(a -> a.setAnswer(DesensitizedUtil.mobilePhone(a.getAnswer())));
                    }
                    if (coverMobile && CollUtil.isNotEmpty(formFieldBo.getAnswerItems())
                            && ID_CARD.getFieldProperty().equals(f.getFieldProperty())) {
                        formFieldBo.getAnswerItems().forEach(a -> a.setAnswer(DesensitizedUtil.idCardNum(a.getAnswer(), 3, 4)));
                    }
                    Integer flag = pageFieldBo.getFlag();
                    if (flag == null || flag == SubjectEnum.MEMBER_FIELD_FORM.getSubjectType()) {
                        formFieldBo.setRecordId(e.getMemberId());
                    } else {
                        formFieldBo.setRecordId(e.getUserId());
                    }
                    return formFieldBo;
                }).collect(Collectors.toList());
                formAnswers.addAll(fieldBos);
            }
            e.setFormAnswers(formAnswers);
            e.setFieldAnswers(formAnswers.stream().filter(f -> CollUtil.isNotEmpty(f.answerItemWithRecordId()))
                    .collect(Collectors.toMap(FormFieldBo::getId, FormFieldBo::answerItemWithRecordId,
                            (a, b) -> a)));
        });
    }
}
