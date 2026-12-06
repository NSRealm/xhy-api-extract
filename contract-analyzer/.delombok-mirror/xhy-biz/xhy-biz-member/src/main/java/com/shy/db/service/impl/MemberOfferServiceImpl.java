package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.extra.pinyin.PinyinUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.dto.BusinessCardConfigDto;
import com.shy.common.dto.MemberFormInfo;
import com.shy.common.dto.MemberFullInfoDto;
import com.shy.common.dto.bizForm.MemberFormDto;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.common.enums.OpEnum;
import com.shy.common.enums.StaticFieldPool;
import com.shy.common.event.MemberCertLogicDeleteEvent;
import com.shy.common.event.MemberCertOfferBatchBindEvent;
import com.shy.common.event.MemberCertOfferBindEvent;
import com.shy.common.exception.BizException;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.MobileCoverUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.common.vo.OfferListItem;
import com.shy.common.vo.SearchFieldVo;
import com.shy.db.bo.OfferSearchBo;
import com.shy.db.dao.XhyMemberMapper;
import com.shy.db.dao.XhyMemberOfferMapper;
import com.shy.db.dao.ZpMemberCertMapper;
import com.shy.db.dto.MemberOfferApplyDto;
import com.shy.db.dto.OfferBatchDepartSubmitDto;
import com.shy.db.dto.OfferDepartSubmitDto;
import com.shy.db.entity.*;
import com.shy.db.member.spi.MemberOfferApplyCommitSpi;
import com.shy.db.service.*;
import com.shy.db.spi.member.MemberOfferApplySpi;
import com.shy.db.util.MemberBranchScopeGuard;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.ZpPhoneList;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;
import java.text.Collator;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description
 * @createTime 2025年06月19日 12:05:00
 */
@Service
public class MemberOfferServiceImpl implements MemberOfferService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MemberOfferServiceImpl.class);
    @Autowired
    private FormService formService;
    @Autowired
    private XhyMemberOfferMapper memberOfferMapper;
    @Autowired
    private MemberOfferQueryService memberOfferQueryService;
    // 任职上限校验、可申请职务列表的只读实现已拆到 MemberOfferApplyQueryService（#4049 环1），
    // 供 MemberOfferApplySpiImpl 这类只读调用方直调，本类这两个方法改为转发
    @Autowired
    private MemberOfferApplyQueryService memberOfferApplyQueryService;
    @Autowired
    private MemberOfferWriteService memberOfferWriteService;
    @Autowired
    private MemberOfferSearchService memberOfferSearchService;
    @Autowired
    private MemberOfferApplySpi memberOfferApplySpi;
    @Autowired
    private MemberOfferApplyCommitSpi memberOfferApplyCommitSpi;
    @Autowired
    private MemberExportService memberExportService;
    @Autowired
    private JobService jobService;
    @Autowired
    private ChamberBranchService chamberBranchService;
    @Autowired
    private ChamberConfigService chamberConfigService;
    @Autowired
    private UserService userService;
    @Autowired
    private MemberQueryService memberQueryService;
    @Autowired
    private MemberFormInfoService memberFormInfoService;
    @Autowired
    private MemberBranchScopeGuard branchScopeGuard;
    @Autowired
    private DynamicFieldShowService dynamicFieldShowService;
    @Autowired
    private ZpMemberCertMapper memberCertMapper;
    @Autowired
    private ApplicationContext applicationContext;
    @Autowired
    private OfferNoGenerateService offerNoGenerateService;

    @Override
    public List<FormPageBo> getApplyPageFields(Integer shId, Long applyId, boolean showAllPage) {
        return memberOfferApplySpi.getApplyPageFields(shId, applyId, showAllPage);
    }

    @Override
    public Map<String, Object> getApplyAnswers(Integer shId, Long applyId) {
        return memberOfferApplySpi.getApplyAnswers(shId, applyId);
    }

    @Override
    public void saveApplyDocTemplate(Integer shId, String docTemplate) {
        memberOfferApplySpi.saveApplyDocTemplate(shId, docTemplate);
    }

    @Override
    public String getApplyDocTemplate(Integer shId) {
        return memberOfferApplySpi.getApplyDocTemplate(shId);
    }

    @Override
    public String genApplyDoc(Integer shId, List<FormPageBo> formPages, String applySubject) {
        return memberOfferApplySpi.genApplyDoc(shId, formPages, applySubject);
    }

    @Override
    public Map<String, Object> commitApply(MemberOfferApplyDto dto) {
        return memberOfferApplyCommitSpi.commitApply(dto);
    }

    @Override
    public void updateOfferLink(Integer shId, Long offerId, Long memberId) {
        XhyMemberOffer offerUser = memberOfferMapper.selectByPrimaryKeyWithTenant(offerId, shId);
        AssertUtils.error(offerUser == null, "任职信息不存在！");
        branchScopeGuard.assertBranch(offerUser.getBranchId());
        if (memberId > 0) {
            XhyMember member = memberQueryService.getByIdAndShId(memberId, shId);
            AssertUtils.error(member == null, "会员等级不存在！");
            if (member.getMemberType() == 1) {
                AssertUtils.error(!Objects.equals(offerUser.getUserId(), member.getUserId()), "当前会籍类型为个人会员，任职关联的会籍必须为本人！");
            }
        }
        XhyMemberOffer offer = new XhyMemberOffer();
        offer.setId(offerId);
        offer.setMemberId(memberId);
        offer.setUpdateTime(new Date());
        // 已按 id + shId 查回，直接按主键更新
        memberOfferMapper.updateByPrimaryKeySelective(offer);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeOfferUser(Integer shId, Long offerId, Long newUserId) {
        XhyMemberOffer offer = memberOfferMapper.selectByPrimaryKeyWithTenant(offerId, shId);
        AssertUtils.error(offer == null || Boolean.TRUE.equals(offer.getDeleted()), "任职不存在");
        branchScopeGuard.assertBranch(offer.getBranchId());
        AssertUtils.error(Objects.equals(offer.getUserId(), newUserId), "该人员已是当前任职人");
        XhyUser newUser = userService.getByIdAndShId(newUserId, shId);
        AssertUtils.error(newUser == null, "未找到新任职人员信息");
        //同分支下新用户不能已持有其它在任任职（离任 offerStatus=0 不占用）
        ZPExample existExample = new ZPExample(XhyMemberOffer.class);
        existExample.or().andEqualTo("shId", shId).andEqualTo("userId", newUserId).andEqualTo("branchId", offer.getBranchId()).andEqualTo("offerStatus", 1).andEqualTo("deleted", 0).andNotEqualTo("id", offerId);
        XhyMemberOffer exist = memberOfferMapper.selectByExampleLimitOne(existExample);
        AssertUtils.error(exist != null, "该人员在当前分支已有任职");
        XhyMember linkMember = offer.getMemberId() != null && offer.getMemberId() > 0 ? memberQueryService.getMemberById(offer.getMemberId()) : null;
        AssertUtils.error(!"单位会员".equals(offerSourceOfMember(linkMember)), "仅单位会员任职可更换任职人员");
        XhyMemberOffer update = new XhyMemberOffer();
        update.setId(offerId);
        update.setUserId(newUserId);
        update.setUpdateTime(new Date());
        memberOfferMapper.updateByPrimaryKeySelective(update);
    }

    @Override
    public void countOfferLimit(Integer shId, Long memberId) {
        // 只读校验已搬到 MemberOfferApplyQueryService（#4049 环1）：@DataSource/@Transactional 随实现走，
        // 本方法保留对外签名转发（本类内 addOfferSimple 的自调用经此转发，事务边界与拆分前一致）
        memberOfferApplyQueryService.countOfferLimit(shId, memberId);
    }

    @Override
    public Map<String, Object> searchMemberOffers(OfferSearchBo memberSearchBo, Long userId) {
        List<OfferListItem> list = getOfferListItems(memberSearchBo, userId);
        Map<String, Object> data = new HashMap<>();
        data.put("list", list);
        data.put("total", ((int) PageInfo.of(list).getTotal()));
        return data;
    }

    @Override
    public List<OfferListItem> getOfferListItems(OfferSearchBo memberSearchBo, Long userId) {
        return memberOfferSearchService.getOfferListItems(memberSearchBo, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sortByName(Integer shId, Integer jobId, Integer branchId, boolean allBranches) {
        TKJob job = jobService.findById(jobId);
        AssertUtils.error(job == null || Objects.equals(job.getDeleted(), 1), "任职职务不存在");
        AssertUtils.error(!Objects.equals(job.getShId(), shId) || !Objects.equals(job.getType(), 2), "任职职务信息有误");
        int targetBranchId = branchId == null ? 0 : branchId;
        AssertUtils.error(targetBranchId < 0, "任职机构信息有误");
        int jobBranchType = job.getBranchType() == null ? 0 : job.getBranchType();
        // 兼容旧客户端：非普通分会职务不可能属于 branchId=0，此时按全部机构处理。
        boolean sortAcrossBranches = allBranches || (targetBranchId == 0 && jobBranchType > 1);
        if (!sortAcrossBranches) {
            validateOfferSortBranch(shId, targetBranchId, jobBranchType);
        }
        ZPExample example = new ZPExample(XhyMemberOffer.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("jobId", jobId).andEqualTo("deleted", 0);
        if (!sortAcrossBranches) {
            criteria.andEqualTo("branchId", targetBranchId);
        }
        example.setOrderByClause("sort_order,id");
        List<XhyMemberOffer> offers = memberOfferMapper.selectByExample(example);
        if (CollUtil.isEmpty(offers)) {
            return;
        }
        List<Long> userIds = offers.stream().map(XhyMemberOffer::getUserId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, String> usernameMap = userIds.isEmpty() ? Collections.emptyMap() : userService.getListByIds(userIds).stream().filter(Objects::nonNull).collect(Collectors.toMap(XhyUser::getId, XhyUser::getUsername, (a, b) -> a));
        Collator collator = Collator.getInstance(Locale.CHINA);
        offers.sort((offer1, offer2) -> compareOfferByUsername(offer1, offer2, usernameMap, collator));
        int forwardCount = sortAcrossBranches ? 0 : getForwardCountByJobId(shId, jobId, targetBranchId, false);
        Date updateTime = new Date();
        List<XhyMemberOffer> updates = new ArrayList<>(offers.size());
        for (int index = 0; index < offers.size(); index++) {
            XhyMemberOffer update = new XhyMemberOffer();
            update.setId(offers.get(index).getId());
            update.setSortOrder(forwardCount + index + 1);
            update.setUpdateTime(updateTime);
            updates.add(update);
        }
        memberOfferMapper.batchUpdateSelective(updates);
    }

    private void validateOfferSortBranch(Integer shId, Integer branchId, int jobBranchType) {
        int branchType = chamberBranchService.getBranchType(0);
        if (branchId > 0) {
            TkChamberBranch branch = chamberBranchService.getById(branchId);
            AssertUtils.error(branch == null || !Objects.equals(branch.getShId(), shId) || Objects.equals(branch.getDeleted(), 1), "任职机构不存在");
            branchType = branch.getBranchType() == null ? 0 : branch.getBranchType();
        }
        AssertUtils.error(jobBranchType > 0 && jobBranchType != branchType, "任职职务与任职机构不匹配");
    }

    @Override
    public Map<String, Object> searchOfferDirectory(Integer shId, OfferSearchBo searchBo) {
        if (searchBo == null) {
            searchBo = new OfferSearchBo();
        }
        searchBo.setShId(shId);
        searchBo.setOfferStatus(1);
        searchBo.setOnlineBranchOnly(true);
        if (!applyOfferDirectorySearchCondition(shId, searchBo)) {
            return emptyOfferDirectoryResult();
        }
        List<OfferListItem> list = getOfferListItemsForPc(searchBo);
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        dynamicFieldShowService.filterNotShowFieldAndCoverAnswer(shId, formConfig.getOfferForm(), 2, list);
        Map<String, Object> data = new HashMap<>();
        data.put("list", list);
        data.put("total", PageInfo.of(list).getTotal());
        return data;
    }

    @Override
    public Map<String, Object> getBranchShowList(Integer shId, Integer branchId, Integer page, Integer size) {
        if (shId == null || shId <= 0 || branchId == null || branchId <= 0 || page == null || page < 1 || size == null || size < 1 || size > 100) {
            throw new BizException(445, "参数值不正确");
        }
        TkChamberBranch branch = chamberBranchService.getById(branchId);
        if (branch == null || !Objects.equals(branch.getShId(), shId) || !Objects.equals(branch.getDeleted(), 0) || (branch.getUpline() != null && !Objects.equals(branch.getUpline(), 1))) {
            throw new BizException(426, "无访问权限");
        }
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        // 列表仍是固定摘要，但不能绕过任职展示中已启用的姓名脱敏。
        boolean coverName = dynamicFieldShowService.getShowFields(shId, formConfig.getOfferForm(), 1).stream().anyMatch(field -> StaticFieldPool.USERNAME.getFieldProperty().equals(field.getFieldProperty()) && Boolean.TRUE.equals(field.getNeedCover()));
        PageHelper.startPage(page, size);
        List<ZpPhoneList> offers = memberOfferMapper.getPhoneList(shId, branchId, null, null);
        long total = PageInfo.of(offers).getTotal();
        // 通讯录查询只作内部数据来源，公开响应不得序列化其联系方式和角色属性。
        List<Map<String, Object>> list = new ArrayList<>(offers.size());
        for (ZpPhoneList offer : offers) {
            Map<String, Object> item = new HashMap<>();
            item.put("offerId", offer.getOfferId());
            item.put("branchId", branchId);
            item.put("username", coverName ? MobileCoverUtil.coverByProperty(StaticFieldPool.USERNAME.getFieldProperty(), offer.getUsername()) : offer.getUsername());
            item.put("jobName", offer.getJobName());
            item.put("ownAvatar", offer.getOwnAvatar());
            item.put("companyName", offer.getCompanyName());
            item.put("companyJob", offer.getCompanyJob());
            list.add(item);
        }
        Map<String, Object> data = new HashMap<>();
        data.put("list", list);
        data.put("total", total);
        return data;
    }

    @Override
    public Map<String, Object> offerDirectoryDetail(Integer shId, Long offerId) {
        if (shId == null || shId <= 0 || offerId == null || offerId <= 0) {
            throw new BizException(445, "参数值不正确");
        }
        OfferSearchBo searchBo = new OfferSearchBo();
        searchBo.setShId(shId);
        searchBo.setOfferStatus(1);
        searchBo.setIds(Collections.singletonList(offerId));
        searchBo.setOnlineBranchOnly(true);
        List<OfferListItem> list = getOfferListItemsForPc(searchBo);
        if (CollUtil.isEmpty(list)) {
            return new HashMap<>(0);
        }
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        dynamicFieldShowService.filterNotShowFieldAndCoverAnswer(shId, formConfig.getOfferForm(), 1, list);
        OfferListItem item = list.get(0);
        Map<Long, List<FormAnswerItem>> fieldAnswers = item.getFieldAnswers() == null ? Collections.emptyMap() : item.getFieldAnswers();
        List<FormFieldBo> showFields = dynamicFieldShowService.getShowFields(shId, formConfig.getOfferForm(), 1);
        List<FormFieldBo> dynamicFields = showFields.stream().peek(field -> field.setAnswerItems(fieldAnswers.get(field.getId()))).filter(field -> CollUtil.isNotEmpty(field.getAnswerItems())).collect(Collectors.toList());
        Map<String, Object> data = new HashMap<>();
        data.put("dynamicFields", dynamicFields);
        Map<String, Object> offerInfo = new HashMap<>();
        offerInfo.put("offerId", item.getOfferId());
        offerInfo.put("branchId", item.getBranchId());
        offerInfo.put("username", item.getUsername());
        offerInfo.put("ownAvatar", item.getOwnAvatar());
        offerInfo.put("companyJob", item.getCompanyJobName());
        offerInfo.put("companyName", item.getHeaderCompanyName());
        offerInfo.put("jobName", item.getOfferJobName());
        offerInfo.put("memberType", item.getHeaderMemberType());
        offerInfo.put("memberJobName", item.getMemberJobName());
        if (Objects.equals(item.getHeaderMemberType(), 2) && item.getMemberId() != null && item.getMemberId() > 0) {
            offerInfo.put("memberId", item.getMemberId());
        }
        // 固定头部仅返回风采基础资料，并沿用已配置字段的答案和脱敏。
        for (FormFieldBo field : showFields) {
            String property = field.getFieldProperty();
            if (!Arrays.asList("username", "ownAvatar", "companyJob", "companyName", "jobId").contains(property)) {
                continue;
            }
            String headerProperty = StaticFieldPool.JOB_ID.getFieldProperty().equals(property) ? "jobName" : property;
            if (StaticFieldPool.JOB_ID.getFieldProperty().equals(property) && !field.getNeedCover()) {
                continue;
            }
            if (CollUtil.isNotEmpty(field.getAnswerItems())) {
                offerInfo.put(headerProperty, field.getAnswer());
            } else if (field.getNeedCover() && offerInfo.get(headerProperty) != null) {
                offerInfo.put(headerProperty, MobileCoverUtil.coverByProperty(property, (String) offerInfo.get(headerProperty)));
            }
        }
        data.put("offerInfo", offerInfo);
        data.put("memberCerts", getOfferRelativeCerts(shId, item.getUserId(), item.getMcId()));
        return data;
    }

    private List<Map<String, Object>> getOfferRelativeCerts(Integer shId, Long userId, Long mcId) {
        if (mcId == null || mcId <= 0) {
            return Collections.emptyList();
        }
        XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
        if (globalConfig == null || globalConfig.getBusinessCardConfig() == null) {
            return Collections.emptyList();
        }
        BusinessCardConfigDto businessCardConfig = globalConfig.getBusinessCardConfig();
        List<Integer> certIds = businessCardConfig.getofferRelativeCertList();
        if (CollUtil.isEmpty(certIds)) {
            return Collections.emptyList();
        }
        ZPExample example = new ZPExample(ZpMemberCert.class);
        
        // 同一人员可有多条任职，只展示当前任职绑定的证书。
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("online", 1).andEqualTo("awardStatus", 1).andEqualTo("invalid", 0).andEqualTo("userId", userId).andEqualTo("id", mcId).andIn("certId", certIds);
        example.setOrderByClause("award_time desc,id desc");
        return memberCertMapper.selectByExample(example).stream().map(cert -> {
            Map<String, Object> item = new HashMap<>();
            item.put("id", cert.getId());
            item.put("certImg", cert.getCertImg());
            return item;
        }).collect(Collectors.toList());
    }

    private List<OfferListItem> getOfferListItemsForPc(OfferSearchBo searchBo) {
        return memberOfferSearchService.getOfferListItemsForPc(searchBo);
    }

    private boolean applyOfferDirectorySearchCondition(Integer shId, OfferSearchBo searchBo) {
        List<SearchFieldVo> conditions = searchBo.getSearchCondition();
        if (CollUtil.isEmpty(conditions)) {
            return true;
        }
        conditions.removeIf(condition -> !condition.hasSearchValue() && StringUtils.isBlank(condition.getStartTime()) && StringUtils.isBlank(condition.getEndTime()));
        if (CollUtil.isEmpty(conditions)) {
            return true;
        }
        List<Long> fieldIds = conditions.stream().map(SearchFieldVo::getFieldId).filter(Objects::nonNull).collect(Collectors.toList());
        if (CollUtil.isEmpty(fieldIds)) {
            return true;
        }
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        Map<Long, XhyFormField> fieldMap = formService.getFieldByIds(fieldIds);
        conditions.removeIf(condition -> !fieldMap.containsKey(condition.getFieldId()));
        if (CollUtil.isEmpty(conditions)) {
            return true;
        }
        for (SearchFieldVo condition : conditions) {
            XhyFormField field = fieldMap.get(condition.getFieldId());
            Long formId = field.getFormId();
            if (Objects.equals(formId, formConfig.getOfferForm())) {
                formId = formConfig.getMemberPool();
            }
            condition.setFormId(formId);
        }
        List<Long> offerIds = null;
        List<Long> userIds = null;
        List<Long> companyIds = null;
        Map<Long, List<SearchFieldVo>> groupConditions = conditions.stream().collect(Collectors.groupingBy(SearchFieldVo::getFormId));
        for (Map.Entry<Long, List<SearchFieldVo>> entry : groupConditions.entrySet()) {
            Long formId = entry.getKey();
            List<Long> recordIds;
            try {
                recordIds = formService.searchRecord(shId, formId, entry.getValue(), true);
            } catch (Exception e) {
                return false;
            }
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

    private Map<String, Object> emptyOfferDirectoryResult() {
        Map<String, Object> result = new HashMap<>(2);
        result.put("list", Collections.emptyList());
        result.put("total", 0L);
        return result;
    }

    @Override
    public MemberFormInfo offerFormInfo(Integer shId, Long offerId) {
        // 任职详情按记录归属机构收口，分会管理员不能看别的机构任职
        XhyMemberOffer offer = offerId == null ? null : memberOfferMapper.selectByPrimaryKeyWithTenant(offerId, shId);
        AssertUtils.error(offer == null, "任职信息不存在！");
        branchScopeGuard.assertBranch(offer.getBranchId());
        return memberFormInfoService.buildOfferFormInfo(shId, offerId);
    }

    @Override
    public Long addOffer(MemberFullInfoDto memberFullInfoDto) {
        UserFormDto user = memberFullInfoDto.getUser();
        MemberFormDto memberFormDto = memberFullInfoDto.getMember();
        Integer shId = memberFullInfoDto.getShId();
        List<Integer> jobIds = memberFormDto.getJobId();
        if (jobIds == null || jobIds.isEmpty()) {
            throw new BizException("请选择任职职务");
        }
        Integer branchId = memberFormDto.getBranchId();
        if (branchId == null) {
            throw new BizException("请选择所属--总会/分支机构！");
        }
        if (StringUtils.isBlank(user.getMobile())) {
            throw new ValidateException("请填写手机号！");
        }
        user.setShId(shId);
        user.getFormAnswers().forEach(e -> e.setId(e.getRefId()));
        userService.updatePersonInfo(user, OpEnum.SYSTEM_ADMIN.getCode(), false, true);
        checkExistMemberOffer(shId, user.getUserId(), branchId);
        Long offerId = SequenceUtils.getLongSequence();
        Date now = new Date();
        //写入会员信息
        XhyMemberOffer offer = new XhyMemberOffer();
        BeanUtils.copyProperties(memberFormDto, offer);
        offer.setId(offerId);
        memberFormDto.setMemberId(offerId);
        if (offer.getJoinTime() == null) {
            offer.setJoinTime(now);
        }
        offer.setCreateTime(now);
        offer.setUpdateTime(now);
        offer.setJobId(jobIds.get(0));
        offer.setUserId(user.getUserId());
        offer.setShId(shId);
        offer.setMcId(memberFormDto.getMcId());
        offer.setMemberId(memberFullInfoDto.getLinkId());
        // 生成任职编号：表单里已填则只判重，未填且配了规则才生成；未配规则不生成不报错。
        // 放在排序号变更之前：编号生成失败会阻断保存，不能留下"排序号已 +1 但任职未落库"的脏数据
        offerNoGenerateService.generateNo(shId, offer, memberFormDto.getFormAnswers());
        // 获取当前职务的任职排序
        // 统计职务顺序不高于当前职务的全部任职数
        int count = getForwardCountByJobId(offer.getShId(), offer.getJobId(), offer.getBranchId());
        //人数+1即为当前排序号
        offer.setSortOrder(count + 1);
        //维护新增排序
        memberOfferMapper.updateSortByAdd(offer.getShId(), offer.getBranchId(), offer.getSortOrder(), 1);
        memberOfferMapper.insertSelective(offer);
        memberFormDto.getFormAnswers().forEach(FormFieldBo::resetId);
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        XhyFormAnswer answer = new XhyFormAnswer();
        answer.setShId(shId);
        answer.setRecordId(offer.getId());
        answer.setAnswers(memberFormDto.getFormAnswers());
        answer.setFormId(formConfig.getMemberPool());
        formService.saveAnswers(answer, false);
        // 编号答案要和表单答案一起落库（会员编号与任职编号共用字段池字段，recordId 为 offerId）
        offerNoGenerateService.saveNoAnswer(shId, offerId, offer.getMemberNo());
        return offerId;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long quickAddOffer(Integer shId, Long memberId, Integer branchId, Integer jobId) {
        AssertUtils.error(shId == null, "协会信息不能为空");
        AssertUtils.error(memberId == null || memberId <= 0, "请选择会员");
        AssertUtils.error(branchId == null || branchId < 0, "请选择任职机构");
        AssertUtils.error(jobId == null || jobId <= 0, "请选择任职职务");
        XhyMember member = memberQueryService.getMemberById(memberId);
        AssertUtils.error(member == null || Boolean.TRUE.equals(member.getDeleted()), "会员不存在");
        AssertUtils.error(!Objects.equals(member.getShId(), shId), "会员不属于当前协会");
        AssertUtils.error(!Objects.equals(member.getMemberType(), 1), "仅个人会员可快捷添加任职");
        AssertUtils.error(member.getUserId() == null || member.getUserId() <= 0, "会员未关联用户");
        int branchType = 1;
        if (branchId > 0) {
            TkChamberBranch branch = chamberBranchService.getById(branchId);
            AssertUtils.error(branch == null || !Objects.equals(branch.getShId(), shId) || Objects.equals(branch.getDeleted(), 1), "任职机构不存在");
            AssertUtils.error(Objects.equals(branch.getBranchType(), 3), "入驻商会不可作为任职机构");
            branchType = branch.getBranchType() == null ? 1 : branch.getBranchType();
        }
        TKJob job = jobService.findById(jobId);
        AssertUtils.error(job == null || !Objects.equals(job.getShId(), shId) || Objects.equals(job.getDeleted(), 1), "任职职务不存在");
        AssertUtils.error(!Objects.equals(job.getType(), 2), "请选择任职职务");
        AssertUtils.error(Objects.equals(job.getForbidden(), 1), "任职职务已禁用");
        AssertUtils.error(job.getBranchType() != null && job.getBranchType() > 0 && !Objects.equals(job.getBranchType(), branchType), "任职职务与任职机构不匹配");
        checkExistMemberOffer(shId, member.getUserId(), branchId);
        Long offerId = SequenceUtils.getLongSequence();
        Date now = new Date();
        XhyMemberOffer offer = new XhyMemberOffer();
        offer.setId(offerId);
        offer.setShId(shId);
        offer.setUserId(member.getUserId());
        offer.setMemberId(memberId);
        offer.setBranchId(branchId);
        offer.setJobId(jobId);
        offer.setOfferStatus(1);
        offer.setJoinTime(now);
        offer.setCreateTime(now);
        offer.setUpdateTime(now);
        offer.setDeleted(false);
        int count = getForwardCountByJobId(shId, jobId, branchId);
        offer.setSortOrder(count + 1);
        memberOfferMapper.updateSortByAdd(shId, branchId, offer.getSortOrder(), 1);
        // 生成任职编号（快捷新增没有表单答案，机构/职务按实体取值）
        offerNoGenerateService.generateNo(shId, offer, null);
        memberOfferMapper.insertSelective(offer);
        syncQuickOfferFormAnswer(shId, offerId, branchId, job);
        offerNoGenerateService.saveNoAnswer(shId, offerId, offer.getMemberNo());
        return offerId;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addOfferSimple(Integer shId, Long userId, Integer branchId, Integer jobId, Long memberId) {
        AssertUtils.error(shId == null, "协会信息不能为空");
        AssertUtils.error(userId == null || userId <= 0, "请选择人员");
        AssertUtils.error(branchId == null || branchId < 0, "请选择任职机构");
        AssertUtils.error(jobId == null || jobId <= 0, "请选择任职职务");
        XhyUser user = userService.getById(userId);
        AssertUtils.error(user == null, "未找到人员信息");
        AssertUtils.error(!Objects.equals(user.getShId(), shId), "人员不属于当前协会");
        TKJob job = jobService.findById(jobId);
        AssertUtils.error(job == null || !Objects.equals(job.getShId(), shId) || Objects.equals(job.getDeleted(), 1), "任职职务不存在");
        AssertUtils.error(!Objects.equals(job.getType(), 2), "请选择任职职务");
        checkExistMemberOffer(shId, userId, branchId);
        if (memberId != null && memberId > 0) {
            countOfferLimit(shId, memberId);
        }
        Long offerId = SequenceUtils.getLongSequence();
        Date now = new Date();
        XhyMemberOffer offer = new XhyMemberOffer();
        offer.setId(offerId);
        offer.setShId(shId);
        offer.setUserId(userId);
        offer.setMemberId(memberId);
        offer.setBranchId(branchId);
        offer.setJobId(jobId);
        offer.setOfferStatus(1);
        offer.setJoinTime(now);
        offer.setCreateTime(now);
        offer.setUpdateTime(now);
        offer.setDeleted(false);
        int count = getForwardCountByJobId(shId, jobId, branchId);
        offer.setSortOrder(count + 1);
        memberOfferMapper.updateSortByAdd(shId, branchId, offer.getSortOrder(), 1);
        // 生成任职编号（转正/一键换届没有表单答案，机构/职务按实体取值）；
        // 属自动化流程：编号生成失败只记日志、不阻断转正/换届
        try {
            offerNoGenerateService.generateNo(shId, offer, null);
        } catch (Exception e) {
            log.warn("任职编号生成失败，已跳过, shId={}, offerId={}, branchId={}, jobId={}, msg={}", shId, offerId, offer.getBranchId(), offer.getJobId(), e.getMessage());
        }
        memberOfferMapper.insertSelective(offer);
        syncQuickOfferFormAnswer(shId, offerId, branchId, job);
        offerNoGenerateService.saveNoAnswer(shId, offerId, offer.getMemberNo());
        return offerId;
    }

    private void syncQuickOfferFormAnswer(Integer shId, Long offerId, Integer branchId, TKJob job) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        Map<Integer, String> branchMap = chamberBranchService.getBranchMap(shId, true);
        String branchName = StringUtils.defaultString(branchMap.get(branchId));
        FormAnswerItem branchAnswer = new FormAnswerItem(branchName, branchId.toString());
        FormAnswerItem jobAnswer = new FormAnswerItem(job.getJobName(), job.getId().toString());
        Map<String, List<FormAnswerItem>> answerMap = new HashMap<>();
        answerMap.put(StaticFieldPool.BRANCH_ID.getId().toString(), Collections.singletonList(branchAnswer));
        answerMap.put(StaticFieldPool.JOB_ID.getId().toString(), Collections.singletonList(jobAnswer));
        XhyFormAnswer formAnswer = new XhyFormAnswer();
        formAnswer.setShId(shId);
        formAnswer.setRecordId(offerId);
        formAnswer.setFormId(formConfig.getMemberPool());
        formAnswer.setAnswer(answerMap);
        formService.saveUserFieldAnswer(formAnswer);
    }

    @Override
    public List<XhyMemberOffer> getByUserId(Integer shId, Long userId) {
        return memberOfferQueryService.getByUserId(shId, userId);
    }

    @Override
    public List<XhyMemberOffer> getByMemberId(Integer shId, Long memberId) {
        return memberOfferQueryService.getByMemberId(shId, memberId);
    }

    @Override
    public List<XhyMemberOffer> getByUserIds(List<Long> userIds) {
        return memberOfferQueryService.getByUserIds(userIds);
    }

    @Override
    public List<XhyMemberOffer> listActiveOffersByShId(Integer shId) {
        ZPExample example = new ZPExample(XhyMemberOffer.class);
        example.or().andEqualTo("shId", shId).andEqualTo("offerStatus", 1).andEqualTo("deleted", 0);
        example.setOrderByClause("id asc");
        return memberOfferMapper.selectByExample(example);
    }

    @Override
    public void batchInsert(List<XhyMemberOffer> addOffers) {
        if (addOffers.isEmpty()) {
            return;
        }
        // 批量落库前统一生成任职编号（未配规则则不生成）；编号答案由各调用方随自身答案一起写入。
        // 批量入口都是自动化流程（导入/迁移）：生成失败只记日志、不阻断整批
        for (XhyMemberOffer offer : addOffers) {
            if (CommonUtil.isBlank(offer.getMemberNo())) {
                try {
                    offerNoGenerateService.generateNo(offer.getShId(), offer, null);
                } catch (Exception e) {
                    log.warn("任职编号生成失败，已跳过, shId={}, offerId={}, branchId={}, jobId={}, msg={}", offer.getShId(), offer.getId(), offer.getBranchId(), offer.getJobId(), e.getMessage());
                }
            }
        }
        memberOfferMapper.batchInsertSelectiveWithoutGeneratedKeys(addOffers);
    }

    @Override
    public void batchUpdate(List<XhyMemberOffer> updateOffers) {
        if (updateOffers.isEmpty()) {
            return;
        }
        memberOfferMapper.batchUpdateSelective(updateOffers);
    }

    @Override
    public XhyMemberOffer getById(Long offerId) {
        XhyMemberOffer offer = memberOfferMapper.selectByPrimaryKey(offerId);
        if (offer == null) {
            return null;
        }
        TKJob job = jobService.findById(offer.getJobId());
        TkChamberBranch branch = chamberBranchService.getById(offer.getBranchId());
        String branchName = branch == null ? "" : branch.getBranchName();
        offer.setJobName(branchName + job.getJobName());
        return offer;
    }

    @Override
    public List<XhyMemberOffer> getByIds(Integer shId, List<Long> offerIds) {
        return memberOfferQueryService.getByIds(shId, offerIds);
    }

    @Override
    public String exportOfferInfo(Integer shId, Long offerId) {
        return memberExportService.exportOfferInfo(shId, offerId);
    }

    @Override
    public void deleteOffer(Integer shId, Long offerId) {
        XhyMemberOffer offer = memberOfferMapper.selectByPrimaryKeyWithTenant(offerId, shId);
        AssertUtils.error(offer == null, "任职信息不存在！");
        branchScopeGuard.assertBranch(offer.getBranchId());
        // 已按 id + shId 查回，直接按主键逻辑删除
        memberOfferMapper.logicDeleteById(offerId);
    }

    @Override
    public void cleanMcId(Integer shId) {
        memberOfferWriteService.cleanMcId(shId);
    }

    @Override
    public List<ZpPhoneList> getPhoneListByOrg(Integer shId, Integer branchId, String username, Integer jobId) {
        return memberOfferMapper.getPhoneList(shId, branchId, username, jobId);
    }

    @Override
    public List<Integer> getJobIdsByShIdAndBranchId(Integer shId, Integer branchId) {
        return memberOfferQueryService.getJobsWithUsed(shId, branchId);
    }

    @Override
    public List<Integer> getBranchIdsByShId(Integer shId) {
        return memberOfferMapper.getBranchIdsByShId(shId);
    }

    @Override
    public List<Integer> getOfferDirectoryBranchIds(Integer shId) {
        return memberOfferMapper.getOfferDirectoryBranchIds(shId);
    }

    @Override
    public void updateJob(Long offerId, Integer jobId) {
        memberOfferWriteService.updateJob(offerId, jobId);
    }

    @Override
    public List<TKJob> getApplyJobList(Integer shId, Long memberId, Integer jobId, Integer branchId) {
        // 只读查询已搬到 MemberOfferApplyQueryService（#4049 环1），此处转发保持对外签名不变
        return memberOfferApplyQueryService.getApplyJobList(shId, memberId, jobId, branchId);
    }

    @Override
    public List<XhyMemberOffer> getByBranchId(Integer shId, Integer branchId) {
        return memberOfferQueryService.getByBranchId(shId, branchId);
    }

    @Override
    public void deleteByBranchId(Integer shId, Integer branchId) {
        ZPExample example = new ZPExample(XhyMemberOffer.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("branchId", branchId);
        XhyMemberOffer record = new XhyMemberOffer();
        record.setDeleted(true);
        memberOfferMapper.updateByExampleSelective(record, example);
    }

    private int getForwardCountByJobId(Integer shId, Integer jobId, Integer branchId) {
        return getForwardCountByJobId(shId, jobId, branchId, true);
    }

    private int getForwardCountByJobId(Integer shId, Integer jobId, Integer branchId, boolean containSelf) {
        TKJob job = jobService.findById(jobId);
        // 统计职务顺序不高于当前职务的任职数
        List<Integer> jobIds = jobService.getJobIdsByLessOrEqSort(shId, 0, job.getSortOrder(), job.getType(), job.getBranchType());
        if (!containSelf) {
            jobIds.removeIf(id -> Objects.equals(id, jobId));
        }
        return getCountByJobIds(shId, jobIds, branchId);
    }

    private int getCountByJobIds(Integer shId, List<Integer> jobIds, Integer branchId) {
        if (jobIds.isEmpty()) {
            return 0;
        }
        ZPExample example = new ZPExample(XhyMemberOffer.class);
        example.or().andEqualTo("shId", shId).andIn("jobId", jobIds).andEqualTo("branchId", branchId).andEqualTo("deleted", 0);
        return memberOfferMapper.selectCountByExample(example);
    }

    private int compareOfferByUsername(XhyMemberOffer offer1, XhyMemberOffer offer2, Map<Long, String> usernameMap, Collator collator) {
        String username1 = usernameMap.get(offer1.getUserId());
        String username2 = usernameMap.get(offer2.getUserId());
        if (StringUtils.isBlank(username1) && StringUtils.isBlank(username2)) {
            return Long.compare(offer1.getId(), offer2.getId());
        }
        if (StringUtils.isBlank(username1)) {
            return 1;
        }
        if (StringUtils.isBlank(username2)) {
            return -1;
        }
        String initial1 = PinyinUtil.getFirstLetter(username1.substring(0, 1), "");
        String initial2 = PinyinUtil.getFirstLetter(username2.substring(0, 1), "");
        int initialCompare = initial1.compareToIgnoreCase(initial2);
        if (initialCompare != 0) {
            return initialCompare;
        }
        int usernameCompare = collator.compare(username1, username2);
        return usernameCompare != 0 ? usernameCompare : Long.compare(offer1.getId(), offer2.getId());
    }

    private void checkExistMemberOffer(Integer shId, Long userId, Integer branchId) {
        // 仅校验在任任职；离任后 offerStatus=0 且 deleted=0，允许再次添加
        ZPExample example = new ZPExample(XhyMemberOffer.class);
        example.or().andEqualTo("shId", shId).andEqualTo("userId", userId).andEqualTo("branchId", branchId).andEqualTo("offerStatus", 1).andEqualTo("deleted", 0);
        XhyMemberOffer offer = memberOfferMapper.selectByExampleLimitOne(example);
        AssertUtils.error(offer != null, "该人员已有任职");
    }

    @Override
    public List<XhyMemberOffer> getByJobIds(Integer shId, List<Integer> jobIds) {
        if (CollUtil.isEmpty(jobIds)) {
            return Collections.emptyList();
        }
        ZPExample example = new ZPExample(XhyMemberOffer.class);
        example.or().andEqualTo("shId", shId).andIn("jobId", jobIds).andEqualTo("deleted", 0);
        example.setOrderByClause("sort_order");
        return memberOfferMapper.selectByExample(example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void depart(OfferDepartSubmitDto offerDepartSubmitDto) {
        XhyMemberOffer memberOffer = memberOfferMapper.selectByPrimaryKeyWithTenant(offerDepartSubmitDto.getOfferId(), offerDepartSubmitDto.getShId());
        AssertUtils.error(memberOffer == null, "未找到任职信息！");
        branchScopeGuard.assertBranch(memberOffer.getBranchId());
        memberOffer.setOfferStatus(0);
        memberOffer.setDepartAttachment(offerDepartSubmitDto.getAttachment());
        memberOffer.setDepartReason(offerDepartSubmitDto.getNote());
        memberOffer.setExpireTime(offerDepartSubmitDto.getDepartTime());
        memberOfferMapper.updateByPrimaryKeySelective(memberOffer);
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(memberOffer.getShId());
        formService.upsertStaticFieldAnswer(memberOffer.getShId(), formConfig.getMemberPool(), memberOffer.getId(), StaticFieldPool.EXPIRE_TIME, Collections.singletonList(new FormAnswerItem(DateUtil.formatDate(offerDepartSubmitDto.getDepartTime()))));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDepart(OfferBatchDepartSubmitDto offerBatchDepartSubmitDto) {
        List<Long> offerIds = offerBatchDepartSubmitDto.getOfferIds().stream().distinct().collect(Collectors.toList());
        AssertUtils.error(offerIds.contains(null), "任职信息有误，请刷新后重试！");
        ZPExample example = new ZPExample(XhyMemberOffer.class);
        example.and().andEqualTo("shId", offerBatchDepartSubmitDto.getShId()).andEqualTo("deleted", 0).andEqualTo("offerStatus", 1).andIn("id", offerIds);
        List<XhyMemberOffer> memberOffers = memberOfferMapper.selectByExample(example);
        AssertUtils.error(memberOffers.size() != offerIds.size(), "任职信息不存在或已离任，请刷新后重试！");
        // 批量离任按每条记录的机构收口（一次成功就全部通过，是纯内存判断）
        memberOffers.forEach(item -> branchScopeGuard.assertBranch(item.getBranchId()));
        Date departTime = offerBatchDepartSubmitDto.getDepartTime();
        Date updateTime = new Date();
        List<XhyMemberOffer> updates = memberOffers.stream().map(memberOffer -> {
            XhyMemberOffer update = new XhyMemberOffer();
            update.setId(memberOffer.getId());
            update.setOfferStatus(0);
            update.setDepartAttachment(offerBatchDepartSubmitDto.getAttachment());
            update.setDepartReason(offerBatchDepartSubmitDto.getNote());
            update.setExpireTime(departTime);
            update.setUpdateTime(updateTime);
            return update;
        }).collect(Collectors.toList());
        memberOfferMapper.batchUpdateSelective(updates);
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(offerBatchDepartSubmitDto.getShId());
        List<FormAnswerItem> expireAnswer = Collections.singletonList(new FormAnswerItem(DateUtil.formatDate(departTime)));
        for (XhyMemberOffer memberOffer : memberOffers) {
            formService.upsertStaticFieldAnswer(offerBatchDepartSubmitDto.getShId(), formConfig.getMemberPool(), memberOffer.getId(), StaticFieldPool.EXPIRE_TIME, expireAnswer);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<XhyMemberOffer> batchDepartByMemberIds(Integer shId, List<Long> memberIds, Date departTime, String note, String attachment) {
        if (shId == null || CollUtil.isEmpty(memberIds)) {
            return Collections.emptyList();
        }
        Date effectiveDepartTime = departTime == null ? new Date() : departTime;
        // 仅查在任任职：offerStatus=1 / deleted=0
        ZPExample example = new ZPExample(XhyMemberOffer.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("offerStatus", 1).andIn("memberId", memberIds);
        List<XhyMemberOffer> offers = memberOfferMapper.selectByExample(example);
        if (offers.isEmpty()) {
            return offers;
        }
        // 复用单条 depart 的语义：先持久化 offerStatus/departReason/expireTime，再同步任职表单的静态字段
        for (XhyMemberOffer offer : offers) {
            XhyMemberOffer patch = new XhyMemberOffer();
            patch.setId(offer.getId());
            patch.setOfferStatus(0);
            patch.setDepartReason(note);
            patch.setDepartAttachment(attachment);
            patch.setExpireTime(effectiveDepartTime);
            patch.setUpdateTime(new Date());
            memberOfferMapper.updateByPrimaryKeySelective(patch);
        }
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        List<FormAnswerItem> expireAnswer = Collections.singletonList(new FormAnswerItem(DateUtil.formatDate(effectiveDepartTime)));
        for (XhyMemberOffer offer : offers) {
            formService.upsertStaticFieldAnswer(shId, formConfig.getMemberPool(), offer.getId(), StaticFieldPool.EXPIRE_TIME, expireAnswer);
        }
        return offers;
    }

    /**
     * 与任职列表 SQL 一致：if(zm.member_type is null,'非会员',if(zm.member_type = 1,'个人会员','单位会员'))
     */
    private static String offerSourceOfMember(XhyMember zm) {
        if (zm == null || zm.getMemberType() == null) {
            return "非会员";
        }
        if (Objects.equals(zm.getMemberType(), 1)) {
            return "个人会员";
        }
        return "单位会员";
    }

    @EventListener(MemberCertOfferBindEvent.class)
    public void bindOfferMcId(MemberCertOfferBindEvent event) {
        XhyMemberOffer offer = getById(event.getOfferId());
        if (offer == null || !Objects.equals(offer.getShId(), event.getShId())) {
            throw new ValidateException("任职信息有误！");
        }
        if (Boolean.TRUE.equals(offer.getDeleted())) {
            throw new ValidateException("任职已删除或无效！");
        }
        Long oldMcId = offer.getMcId();
        Long newMcId = event.getMcId();
        if (oldMcId != null && oldMcId > 0 && !oldMcId.equals(newMcId)) {
            applicationContext.publishEvent(new MemberCertLogicDeleteEvent(event.getShId(), oldMcId));
        }
        XhyMemberOffer patch = new XhyMemberOffer();
        patch.setId(event.getOfferId());
        patch.setMcId(newMcId);
        patch.setUpdateTime(new Date());
        batchUpdate(Collections.singletonList(patch));
    }

    @EventListener(MemberCertOfferBatchBindEvent.class)
    public void onMemberCertOfferBatchBind(MemberCertOfferBatchBindEvent event) {
        if (CollUtil.isEmpty(event.getBinds())) {
            return;
        }
        List<XhyMemberOffer> offerList = event.getBinds().stream().map(b -> {
            XhyMemberOffer offer = new XhyMemberOffer();
            offer.setId(b.getOfferId());
            offer.setMcId(b.getMcId());
            return offer;
        }).collect(Collectors.toList());
        batchUpdate(offerList);
    }
}
