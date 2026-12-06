package com.shy.db.service.impl;

import com.shy.common.exception.BizException;
import com.shy.db.service.MemberCompanyService;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.client.EsClient;
import com.shy.common.dto.MemberSearchResult;
import com.shy.common.entity.RegionInfo;
import com.shy.common.entity.RegionSelection;
import com.shy.common.util.RegionCache;
import com.shy.common.vo.*;
import com.shy.db.bo.CompanyMapSearchBo;
import com.shy.db.bo.MemberMapSearchBo;
import com.shy.db.bo.MemberSearchBo;
import com.shy.db.bo.PcMemberSearchBo;
import com.shy.db.dao.XhyMemberMapper;
import com.shy.db.dao.ZpUserModifyLogMapper;
import com.shy.db.dto.RawInternationalCodeCountDto;
import com.shy.db.entity.*;
import com.shy.db.enums.MemberTypeEnum;
import com.shy.db.service.*;
import com.shy.db.util.ZPExample;
import com.shy.db.bo.MemberCertBo;
import com.shy.db.vo.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.shy.db.service.MemberUserService;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 会员搜索与名录查询实现。
 */
@Service
public class MemberSearchServiceImpl implements MemberSearchService {

    @Autowired
    private XhyMemberMapper memberMapper;
    @Autowired
    private MemberUserService MemberUserService;
    @Autowired
    private CompanyService companyService;
    @Autowired
    private MemberCompanyService MemberCompanyService;

    @Autowired
    private ZpUserModifyLogMapper modifyLogMapper;
    @Autowired
    private AdminService adminService;
    @Autowired
    private ChamberConfigService chamberConfigService;
    @Autowired
    private ChamberBranchService chamberBranchService;
    @Autowired
    private UserIndustryService userIndustryService;
    @Autowired
    private PractitionerQueryService practitionerQueryService;
    @Autowired
    private TagService tagService;
    @Autowired
    private FormService formService;
    @Autowired
    private MemberFormService memberFormService;
    @Autowired
    private UserService userService;
    @Autowired
    private JobService jobService;
    @Autowired
    private DynamicFieldShowService dynamicFieldShowService;
    @Autowired
    private MemberCertService memberCertService;
    @Autowired
    private RegionService regionService;
    @Autowired
    private EsClient esClient;

    @Override
    public Map<String, Object> searchMembers(MemberSearchBo memberSearchBo, Long userId) {
        return searchMembers(memberSearchBo, userId, null, null);
    }

    @Override
    public Map<String, Object> searchMembers(MemberSearchBo memberSearchBo, Long userId, Integer adminBranch) {
        return searchMembers(memberSearchBo, userId, adminBranch, null);
    }

    @Override
    public Map<String, Object> searchMembers(MemberSearchBo memberSearchBo, Long userId, Integer adminBranch, Integer adminLevel) {
        Integer shId = memberSearchBo.getShId();

        List<MemberListItem> memberList = getMembersByCondition(memberSearchBo, userId, adminBranch, adminLevel);

        fillMemberTags(shId, memberList);

        Map<String, Object> map = new HashMap<>(4);
        map.put("list", memberList);
        map.put("count", ((int) PageInfo.of(memberList).getTotal()));

        return setNoticeTime(shId, map, memberList);
    }

    @Override
    public List<MemberListItem> getMembersByCondition(MemberSearchBo memberSearchBo, Long userId) {
        return getMembersByCondition(memberSearchBo, userId, null, null);
    }

    @Override
    public List<MemberListItem> getMembersByCondition(MemberSearchBo memberSearchBo, Long userId, Integer currentAdminBranch) {
        return getMembersByCondition(memberSearchBo, userId, currentAdminBranch, null);
    }

    @Override
    public List<MemberListItem> getMembersByCondition(MemberSearchBo memberSearchBo, Long userId, Integer currentAdminBranch, Integer currentAdminLevel) {
        // 列表/详情默认要展示动态表单答案，保持原行为
        return getMembersByCondition(memberSearchBo, userId, currentAdminBranch, currentAdminLevel, true);
    }

    @Override
    public List<MemberListItem> getMembersByCondition(MemberSearchBo memberSearchBo, Long userId, Integer currentAdminBranch,
                                                      Integer currentAdminLevel, boolean fillAnswers) {
        Integer shId = memberSearchBo.getShId();
        MemberSearchFilter filter = buildSearchFilter(memberSearchBo, userId, currentAdminBranch, currentAdminLevel);
        // 预查询（行业/标签/表单池/从业类型）已判定无命中，不必再查大表
        if (filter.empty) {
            return new ArrayList<>(0);
        }

        if (memberSearchBo.getPage() != null && memberSearchBo.getSize() != null) {
            PageHelper.startPage(memberSearchBo.getPage(), memberSearchBo.getSize());
        }

        List<MemberListItem> list = memberMapper.getMembersByCondition(memberSearchBo, filter.companyIds, filter.memberRegions,
                filter.currentAdmin, filter.nativeRegions, filter.memberIds, filter.userIds, filter.isCommittee, filter.certId,
                filter.independentBranch);

        if (memberSearchBo.isOfferList()) {
            memberSearchBo.setMemberType(4);
        }
        // 只要 id 的调用方（如按筛选条件导出）不需要列表展示用的表单答案，跳过这段重装配
        if (fillAnswers) {
            memberFormService.fillMemberListFieldAnswers(shId, list, memberSearchBo.getMemberType(), true);
        }

        return list;
    }

    @Override
    public List<MemberJobCountVo> countMembersByJob(MemberSearchBo memberSearchBo, Long userId, Integer currentAdminBranch, Integer currentAdminLevel) {
        MemberSearchFilter filter = buildSearchFilter(memberSearchBo, userId, currentAdminBranch, currentAdminLevel);
        if (filter.empty) {
            return new ArrayList<>(0);
        }
        // 人数统计刻意不带 jobId：点了左侧某个等级后，各等级人数不应跟着变（否则其它等级会变成 0）
        return memberMapper.countMembersByJob(memberSearchBo, filter.companyIds, filter.memberRegions,
                filter.currentAdmin, filter.nativeRegions, filter.memberIds, filter.userIds, filter.certId);
    }

    /**
     * 组装"会员列表"与"等级人数统计"共用的查询条件。
     *
     * <p>两条查询必须走同一套预查询（分会归属、管理员可见范围、管理区域、行业/标签/表单池、从业类型、证书），
     * 否则列表与左侧人数徽标会出现口径漂移。任一步预查询命中为空时置 {@code empty}，调用方直接返回空结果，
     * 避免把"必然查不到"的条件带进大表扫描。</p>
     */
    private MemberSearchFilter buildSearchFilter(MemberSearchBo memberSearchBo, Long userId, Integer currentAdminBranch, Integer currentAdminLevel) {
        MemberSearchFilter filter = new MemberSearchFilter();
        Integer shId = memberSearchBo.getShId();
        //获取当前登录信息,判断当前登录人员是否是分会管理员
        XhyAdmin admin = adminService.getByUserId(userId);
        int adminBranch = currentAdminBranch == null ? admin.getAdminBranch() : currentAdminBranch;
        int adminLevel = currentAdminLevel == null ? admin.getIsAdmin() : currentAdminLevel;
        //如果是分支机构的管理员，查询必须带着对应的branchId
        if (adminBranch > 0) {
            memberSearchBo.setBranchId(adminBranch);
        }
        /** 管理员只看自己的会员 */
        XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
        if (globalConfig.getJustLookFollow() && adminLevel == 1) {
            filter.currentAdmin = admin.getId();
        }
        // 独立运营开关与上面的管理员判据用同一次配置查询取：必须在 startPage 之前完成，
        // 否则这条查询会消费掉 PageHelper 的 ThreadLocal，列表分页会退化成全量。
        // 配置缺失按开启处理，避免误把正常协会降级成代管口径；未开启时等级只有总会一套、没有组内序号可维护。
        filter.independentBranch = globalConfig == null || !Boolean.FALSE.equals(globalConfig.getIndependentBranch());

        String memberRegions = RegionCache.getDistrictsByCodeLike(memberSearchBo.getMemberRegionCode());
        //如果管理员限定了区域，按限定的管理区域来
        String adminRegion = adminService.getAdminRegion(shId, userId, adminBranch);
        if (adminRegion != null) {
            memberRegions = adminRegion;
        }
        filter.memberRegions = memberRegions;

        //判断当前所选的分支机构是不是专委会，如果是需要带出专委会任职关联的会员等级
        filter.isCommittee = chamberBranchService.getIsCommittee(memberSearchBo.getBranchId());

        memberSearchBo.checkSortField();

        filter.nativeRegions = RegionCache.getDistrictsByCodeLike(memberSearchBo.getNativeCode());

        List<Long> companyIds = null;
        if (CollUtil.isNotEmpty(memberSearchBo.getIndustryIds())) {
            companyIds = userIndustryService.getCompanyIdsByIndustryIds(shId, memberSearchBo.getIndustryIds());
            if (companyIds.isEmpty()) {
                filter.empty = true;
                return filter;
            }
        }
        List<Long> memberIds = null;
        if (CollUtil.isNotEmpty(memberSearchBo.getTagIds())) {
            memberIds = tagService.getSubjectIdsByTagIds(shId, memberSearchBo.getTagIds(), 1);
            if (memberIds.isEmpty()) {
                filter.empty = true;
                return filter;
            }
        }
        List<Long> userIds = null;
        if (CollUtil.isNotEmpty(memberSearchBo.getSearchCondition())) {
            XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
            List<Long> fieldIds = memberSearchBo.getSearchCondition().stream().map(SearchFieldVo::getFieldId).collect(Collectors.toList());
            Map<Long, XhyFormField> fieldMap = formService.getFieldByIds(fieldIds);
            memberSearchBo.getSearchCondition().forEach(e -> {
                XhyFormField formField = fieldMap.getOrDefault(e.getFieldId(),new XhyFormField());
                e.setFormId(formField.getFormId());
            });
            Map<Long, List<SearchFieldVo>> groupConditions = memberSearchBo.getSearchCondition().stream()
                    .collect(Collectors.groupingBy(SearchFieldVo::getFormId));
            for (Map.Entry<Long, List<SearchFieldVo>> entry : groupConditions.entrySet()) {
                Long formId = entry.getKey();
                List<Long> recordIds;
                try {
                    recordIds = formService.searchRecord(shId, formId, entry.getValue(), true);
                } catch (Exception e) {
                    filter.empty = true;
                    return filter;
                }
                if (formId.equals(formConfig.getMemberPool())) {
                    memberIds = memberIds == null ? recordIds : new ArrayList<>(CollUtil.intersection(memberIds, recordIds));
                    if (memberIds.isEmpty() ) {
                        filter.empty = true;
                        return filter;
                    }
                }
                if (formId.equals(formConfig.getCompanyPool())) {
                    companyIds = companyIds == null ? recordIds : new ArrayList<>(CollUtil.intersection(companyIds, recordIds));
                    if (companyIds.isEmpty() ) {
                        filter.empty = true;
                        return filter;
                    }
                }
                if (formId.equals(formConfig.getUserPool())) {
                    userIds = recordIds;
                }
            }
        }
        //如果有选定会员，则只搜索选定会员
        if (CollUtil.isNotEmpty(memberSearchBo.getSelectedMemberIds())) {
            memberIds = memberSearchBo.getSelectedMemberIds();
        }

        // 从业类型筛选：预查已审核从业主体id（个人=userId、单位=companyId），与已有表单池/行业条件求交集
        if (memberSearchBo.getPractitionerTypeId() != null) {
            List<Long> practitionerUserIds = practitionerQueryService.getApprovedSubjectIds(shId, memberSearchBo.getPractitionerTypeId(), 1);
            if (practitionerUserIds.isEmpty()) {
                filter.empty = true;
                return filter;
            }
            userIds = userIds == null ? practitionerUserIds : new ArrayList<>(CollUtil.intersection(userIds, practitionerUserIds));
            if (userIds.isEmpty()) {
                filter.empty = true;
                return filter;
            }
        }
        if (memberSearchBo.getPractitionerCompanyTypeId() != null) {
            List<Long> practitionerCompanyIds = practitionerQueryService.getApprovedSubjectIds(shId, memberSearchBo.getPractitionerCompanyTypeId(), 2);
            if (practitionerCompanyIds.isEmpty()) {
                filter.empty = true;
                return filter;
            }
            companyIds = companyIds == null ? practitionerCompanyIds : new ArrayList<>(CollUtil.intersection(companyIds, practitionerCompanyIds));
            if (companyIds.isEmpty()) {
                filter.empty = true;
                return filter;
            }
        }

        // 「是否持证」要先解析默认证书：这段会查库，必须放在 PageHelper.startPage 之前，
        // 否则它会把分页参数消费掉，后面的主查询变成不带 LIMIT 的全量查询；缺模板时给出明确提示
        if (memberSearchBo.getHasCert() != null) {
            DefaultCertVo defaultCert = memberCertService.getDefaultCert(shId);
            Integer certId = memberSearchBo.getMemberType() == 1 ? defaultCert.getDefaultPersonalCert() : defaultCert.getDefaultCompanyCert();
            if (certId == null) {
                throw new ValidateException("请先前往证书管理模块设置会员证书模板！");
            }
            filter.certId = certId;
        }

        filter.companyIds = companyIds;
        filter.memberIds = memberIds;
        filter.userIds = userIds;
        return filter;
    }

    /**
     * 会员列表 / 等级人数统计共用的查询条件容器。
     */
    private static class MemberSearchFilter {
        /** 预查询已判定无命中（行业、标签、表单池、从业类型任一扫空） */
        private boolean empty;
        /** 行业或单位表单池命中的单位 id */
        private List<Long> companyIds;
        /** 标签、会员表单池或指定会员命中的会员 id */
        private List<Long> memberIds;
        /** 用户表单池或从业类型命中的用户 id */
        private List<Long> userIds;
        /** 管理区域限定后的区域编码前缀，用于 zm.region_code like */
        private String memberRegions;
        /** 籍贯区域编码前缀，用于 xu.native_code like */
        private String nativeRegions;
        /** 仅看自己名下会员时的管理员 id */
        private Long currentAdmin;
        /** 证书筛选用的证书模板 id（null 表示不按证书筛） */
        private Integer certId;
        /** 所选分支机构是否专委会（沿用原查询参数） */
        private boolean isCommittee;
        /** 是否开启独立运营分会：决定列表排序走组内序号还是入会时间；配置缺失按开启处理 */
        private boolean independentBranch;
    }

    @Override
    public void fillMemberTags(Integer shId, List<? extends MemberListItem> list) {
        List<XhyTag> tagList = tagService.getTagsByShId(shId);
        Map<Integer, String> tagMap = tagList.stream().collect(Collectors.toMap(XhyTag::getId, XhyTag::getTagName));
        List<Long> memberIds = list.stream().map(MemberListItem::getMemberId).distinct().collect(Collectors.toList());
        Map<Long, List<Integer>> listMap = tagService.getTagIdsBySubjectIds(shId, memberIds, 1);
        list.forEach(e -> {
            List<Integer> tagIds = listMap.getOrDefault(e.getMemberId(), new ArrayList<>());
            String tagName = tagIds.stream().map(t -> tagMap.getOrDefault(t, "")).collect(Collectors.joining(","));
            e.setMemberTags(tagName);
        });
    }

    @Override
    public List<XhyMember> findAllMembers(Integer shId, String startTime, String endTime) {
        return memberMapper.findAllMembers(shId, startTime, endTime);
    }

    @Override
    public Map<String, String> showMemberInfo(Integer shId, String keyword, Integer type, Integer branchId) {
        if (StringUtils.isBlank(keyword)) {
            return null;
        }
        if (type == 1) {
            return memberMapper.showUserInfo(shId, keyword);
        }
        if (branchId != null) {
            XhyCompany exist = MemberCompanyService.getExistCompanyByBranchId(shId, keyword, branchId);
            if (exist == null || exist.getMemberId() == null) {
                return null;
            }
            Map<String, String> map = new HashMap<>(4);
            map.put("memberId", String.valueOf(exist.getMemberId()));
            map.put("companyId", String.valueOf(exist.getId()));
            return map;
        }
        return memberMapper.showCompanyInfo(shId, keyword);
    }

    @Override
    public Map<String, Object> searchMemberSimpleInfo(Integer shId, String keyword, Integer searchType,
                                                      Integer page, Integer size, Integer listType, Integer subType) {
        //查询会员列表
        PageHelper.startPage(page, size);
        List<MemberListItem> list = memberMapper.searchMemberSimpleInfo(shId, keyword, searchType);
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        //获取表头配置
        List<XhyDynamicFieldShow> fieldShows = dynamicFieldShowService.getByFormIdAndLocation(shId, subType == 1 ? formConfig.getPersonalMemberForm() : formConfig.getCompanyMemberForm(), 2);
        //剔除不展示的字段
        Set<Long> fieldSet = fieldShows.stream()
                .map(XhyDynamicFieldShow::getFieldId).collect(Collectors.toSet());

        //获取表单答案
        memberFormService.fillMemberListFieldAnswers(shId, list, subType, true);

        //根据表头配置 过滤不显示的答案
        for (MemberListItem item : list) {
            List<FormFieldBo> formAnswers = item.getFormAnswers();
            formAnswers = formAnswers.stream().filter(e -> fieldSet.contains(e.getId())).collect(Collectors.toList());
            item.setFormAnswers(formAnswers);

            Map<Long, List<FormAnswerItem>> formAnswersMap = item.getFieldAnswers();
            formAnswersMap = formAnswersMap.entrySet().stream().filter(e -> fieldSet.contains(e.getKey())).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
            item.setFieldAnswers(formAnswersMap);
        }

        Map<String, Object> map = new HashMap<>();
        map.put("total", ((int) PageInfo.of(list).getTotal()));
        map.put("list", list);
        return map;
    }

    @Override
    public MemberInfoVo searchMemberDetail(Integer shId, Long memberId) {
        MemberInfoVo memberInfoVo = memberMapper.searchMemberDetail(shId, memberId);
        if(memberInfoVo!=null){
            //个人会员
            if(MemberTypeEnum.PERSONAL.getMemberType() == memberInfoVo.getMemberType()){
                //获取名片关联证书
                List<MemberCertBo> memberCerts = MemberCertBo.fromList(
                        memberCertService.getMemberCardPersonalCert(shId, memberInfoVo.getUserId()));
                memberInfoVo.setMemberCerts(memberCerts);
                //获取动态字段
                List<FormFieldBo> dynamicFields = dynamicFieldShowService.searchDynamicField(shId, memberInfoVo.getUserId(), 1, memberId);
                memberInfoVo.setDynamicFields(dynamicFields);
            }else if(MemberTypeEnum.COMPANY.getMemberType() == memberInfoVo.getMemberType()){
                //单位会员
                //获取名片关联证书
                List<MemberCertBo> memberCerts = MemberCertBo.fromList(
                        memberCertService.getMemberCardCompanyCert(shId, memberInfoVo.getCompanyId()));
                memberInfoVo.setMemberCerts(memberCerts);
                //获取动态字段
                List<FormFieldBo> dynamicFields = dynamicFieldShowService.searchDynamicField(shId, memberInfoVo.getCompanyId(), 2, memberId);
                memberInfoVo.setDynamicFields(dynamicFields);
            }
            //处理对外展示职务名称
            jobService.dealExternalJobNameForm(Collections.singletonList(memberInfoVo));
        }
        return memberInfoVo;
    }

    @Override
    public List<FormFieldBo> getMemberDetailForPc(Integer shId, Long recordId, Integer type, Long memberId) {
        if (isHiddenByOfflineBranch(shId, memberId)) {
            return Collections.emptyList();
        }
        return dynamicFieldShowService.searchDynamicField(shId, recordId, type, memberId);
    }

    private boolean isHiddenByOfflineBranch(Integer shId, Long memberId) {
        XhyMember member = memberMapper.selectByPrimaryKey(memberId);
        if (member == null || !Objects.equals(member.getShId(), shId) || Boolean.TRUE.equals(member.getDeleted())) {
            return true;
        }
        Integer branchId = member.getBranchId();
        if (branchId == null || branchId == 0) {
            return false;
        }
        TkChamberBranch branch = chamberBranchService.getById(branchId);
        return branch == null
                || !Objects.equals(branch.getShId(), shId)
                || Objects.equals(branch.getDeleted(), 1)
                || Objects.equals(branch.getUpline(), 0);
    }

    @Override
    public List<ZpUserListForMap> getUserWithBranchForMap(MemberMapSearchBo searchBo) {
        Integer shId = searchBo.getShId();

        List<Long> memberIds = null;
        if (CollUtil.isNotEmpty(searchBo.getTagIds())) {
            memberIds = tagService.getSubjectIdsByTagIds(shId, searchBo.getTagIds(), 1);
            if (memberIds.isEmpty()) {
                return new ArrayList<>(0);
            }
        }

        if(searchBo.getIndustryId() != null && CollUtil.isEmpty(searchBo.getIndustryIds())){
            searchBo.setIndustryIds(Lists.newArrayList(searchBo.getIndustryId()));
        }

        List<Long> searchCompanyIds = null;
        if (CollUtil.isNotEmpty(searchBo.getIndustryIds())) {
            searchCompanyIds = userIndustryService.getCompanyIdsByIndustryIds(shId, searchBo.getIndustryIds());
            if (searchCompanyIds.isEmpty()) {
                return new ArrayList<>(0);
            }
        }

        List<ZpUserListForMap> list = memberMapper.getUserWithBranchListForMap(searchBo, memberIds, searchCompanyIds);

        //插入党支部书记信息
        List<Long> partyUserIds = list.stream().map(ZpUserListForMap::getPartyUserId).filter(Objects::nonNull).collect(Collectors.toList());
        if(CollUtil.isNotEmpty(partyUserIds)){
            Map<Long, XhyUser> userMap = MemberUserService.getByIds(partyUserIds);
            list.forEach(e -> {
                XhyUser user = userMap.getOrDefault(e.getPartyUserId(), new XhyUser());
                e.setPartyMobile(user.getMobile());
                e.setPartyUsername(user.getUsername());
            });
        }

        //统计党员数量
        List<Long> companyIds = list.stream().map(ZpUserListForMap::getCompanyId).collect(Collectors.toList());
        if(CollUtil.isNotEmpty(companyIds)){
            List<CompanyPartyVo> statParty = MemberCompanyService.statPartyNum(shId);
            Map<Long, Integer> partyMap = statParty.stream().collect(Collectors.toMap(CompanyPartyVo::getCompanyId, CompanyPartyVo::getPartyUserNum, (a,b) -> a));
            list.forEach(e -> {
                e.setPartyUserNum(partyMap.get(e.getCompanyId()));
            });
        }
        return list;
    }

    @Override
    public List<CompanyListForMap> getCompanyListForMap(CompanyMapSearchBo searchBo) {
        Integer shId = searchBo.getShId();

        List<Long> memberIds = null;
        if (CollUtil.isNotEmpty(searchBo.getTagIds())) {
            memberIds = tagService.getSubjectIdsByTagIds(shId, searchBo.getTagIds(), 1);
            if (memberIds.isEmpty()) {
                return new ArrayList<>(0);
            }
        }

        List<Long> searchCompanyIds = null;
        if (CollUtil.isNotEmpty(searchBo.getIndustryIds())) {
            searchCompanyIds = userIndustryService.getCompanyIdsByIndustryIds(shId, searchBo.getIndustryIds());
            if (searchCompanyIds.isEmpty()) {
                return new ArrayList<>(0);
            }
        }

        return memberMapper.getCompanyListForMap(searchBo, memberIds, searchCompanyIds);
    }

    @Override
    public List<InternationalMemberCountVo> countCompanyMemberByInternationalCode(Integer shId) {
        List<RawInternationalCodeCountDto> rawList = memberMapper.getRawInternationalCodeCount(shId);
        if (CollUtil.isEmpty(rawList)) {
            return new ArrayList<>();
        }
        List<RegionSelection> regions = regionService.getAllAreaCode();
        Map<String, String> codeToName = new HashMap<>(regions.size());
        for (RegionSelection r : regions) {
            if (StringUtils.isBlank(r.getCodeValue()) || StringUtils.isBlank(r.getLabel())) continue;
            String norm = normalizeInternationalCode(r.getCodeValue());
            if (StringUtils.isNotBlank(norm)) {
                codeToName.put(norm, r.getLabel());
            }
        }
        Map<String, InternationalMemberCountVo> resultMap = new LinkedHashMap<>();
        for (RawInternationalCodeCountDto raw : rawList) {
            if (StringUtils.isBlank(raw.getRawCode())) continue;
            String codePart = raw.getRawCode().contains(" ") ? raw.getRawCode().substring(0, raw.getRawCode().indexOf(" ")).trim() : raw.getRawCode().trim();
            String code = normalizeInternationalCode(codePart);
            if (StringUtils.isBlank(code)) continue;
            String name = codeToName.get(code);
            if (name == null) continue;
            InternationalMemberCountVo vo = new InternationalMemberCountVo();
            vo.setCode(code);
            vo.setName(name);
            vo.setCount(raw.getCnt() != null ? raw.getCnt() : 0);
            resultMap.merge(code, vo, (a, b) -> { a.setCount(a.getCount() + b.getCount()); return a; });
        }
        return new ArrayList<>(resultMap.values());
    }

    private static String normalizeInternationalCode(String code) {
        if (code == null) return "";
        String s = code.replace("+", "").replace("-", "").replace(" ", "").trim();
        if (!s.matches("[0-9]+")) return "";
        return s.replaceFirst("^0+", "").isEmpty() ? "0" : s.replaceFirst("^0+", "");
    }

    @Override
    public Map<String, Object> getInternationalMemberListForPc(Integer shId, String internationalCode, Integer page, Integer size) {
        if (StringUtils.isBlank(internationalCode)) {
            Map<String, Object> empty = new HashMap<>(2);
            empty.put("list", new ArrayList<>());
            empty.put("total", 0L);
            return empty;
        }
        String normCode = normalizeInternationalCode(internationalCode);
        // 会员名录不显示欠费会员（仅对单位会员/个人会员有效）
        boolean hideOweFee = chamberConfigService.isHideOweFee(shId);
        PageHelper.startPage(page, size);
        List<MemberListItem> members = memberMapper.getMemberListByInternationalCode(shId, normCode, 2, hideOweFee);
        PageInfo<MemberListItem> pageInfo = new PageInfo<>(members);
        Map<String, Object> result = new HashMap<>(2);
        result.put("list", members);
        result.put("total", pageInfo.getTotal());
        return result;
    }

    @Override
    public Map<String, Object> getMemberListForPc(Integer shId, PcMemberSearchBo searchBo) {
        if (searchBo.getMemberType() == null || !Arrays.asList(1, 2).contains(searchBo.getMemberType())) {
            throw new BizException("参数错误");
        }
        Map<String, Object> result = new HashMap<>();
        List<Long> memberIds = null;
        List<Long> userIds = null;
        List<Long> companyIds = null;
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);

        if (CollUtil.isNotEmpty(searchBo.getSearchCondition())) {
            //移除空的搜索条件
            searchBo.getSearchCondition().removeIf(e -> !e.hasSearchValue());

            List<Long> fieldIds = searchBo.getSearchCondition().stream().map(SearchFieldVo::getFieldId).collect(Collectors.toList());
            Map<Long, XhyFormField> fieldMap = formService.getFieldByIds(fieldIds);
            searchBo.getSearchCondition().forEach(e -> {
                XhyFormField formField = fieldMap.getOrDefault(e.getFieldId(),new XhyFormField());
                e.setFormId(formField.getFormId());
            });
            Map<Long, List<SearchFieldVo>> groupConditions = searchBo.getSearchCondition().stream()
                    .collect(Collectors.groupingBy(SearchFieldVo::getFormId));
            for (Map.Entry<Long, List<SearchFieldVo>> entry : groupConditions.entrySet()) {
                Long formId = entry.getKey();
                List<Long> recordIds;
                try {
                    recordIds = formService.searchRecord(shId, formId, entry.getValue(), true);
                } catch (Exception e) {
                    return new HashMap<>(0);
                }
                if (formId.equals(formConfig.getMemberPool())) {
                    memberIds = memberIds == null ? recordIds : new ArrayList<>(CollUtil.intersection(memberIds, recordIds));
                    if (memberIds.isEmpty() ) {
                        return new HashMap<>(0);
                    }
                }
                if (formId.equals(formConfig.getCompanyPool())) {
                    companyIds = companyIds == null ? recordIds : new ArrayList<>(CollUtil.intersection(companyIds, recordIds));
                    if (companyIds.isEmpty() ) {
                        return new HashMap<>(0);
                    }
                }
                if (formId.equals(formConfig.getUserPool())) {
                    userIds = userIds == null ? recordIds : new ArrayList<>(CollUtil.intersection(userIds, recordIds));
                }
            }
        }
        //如果传了regionCode，说明是地图展示，需要在搜索中加入区域条件 0 为全国
        String regionCode = null;
        if (StringUtils.isNotBlank(searchBo.getRegionCode()) && !"0".equals(searchBo.getRegionCode())) {
            regionCode = RegionCache.getDistrictsByCodeLike(Integer.parseInt(searchBo.getRegionCode()));
        }
        XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
        List<Integer> notShownJobIds = jobService.filterNotDisplayMember(shId, 0);

        // 会员标签：单标签优先于分组；与已有 memberIds（表单条件）求交集
        List<Integer> filterTagIds = null;
        if (searchBo.getMemberTagId() != null) {
            filterTagIds = Collections.singletonList(searchBo.getMemberTagId());
        } else if (searchBo.getMemberTagGroupId() != null) {
            List<XhyTag> groupTags = tagService.listTagsByGroupId(shId, searchBo.getMemberTagGroupId());
            if (CollUtil.isEmpty(groupTags)) {
                return emptyPcMemberListResult();
            }
            filterTagIds = groupTags.stream().map(XhyTag::getId).collect(Collectors.toList());
        }
        if (filterTagIds != null) {
            List<Long> tagMemberIds = tagService.getSubjectIdsByTagIds(shId, filterTagIds, 1).stream()
                    .distinct().collect(Collectors.toList());
            if (CollUtil.isEmpty(tagMemberIds)) {
                return emptyPcMemberListResult();
            }
            memberIds = memberIds == null ? tagMemberIds : new ArrayList<>(CollUtil.intersection(memberIds, tagMemberIds));
            if (memberIds.isEmpty()) {
                return emptyPcMemberListResult();
            }
        }

        // 会员名录不显示欠费会员（仅对单位会员/个人会员有效）
        // 注意：isHideOweFee 内部会执行 phoneListConfig 查询，必须放在 PageHelper.startPage 之前，
        // 否则该查询会消费掉分页参数，导致名录列表分页失效（每页都返回全量数据）
        boolean hideOweFee = chamberConfigService.isHideOweFee(shId);
        PageHelper.startPage(searchBo.getPage(), searchBo.getSize());
        List<MemberListItem> members = memberMapper.getMemberListForPc(shId, memberIds, userIds, companyIds, searchBo.getMemberType(),
                regionCode, globalConfig.getIndependentBranch(), searchBo.getIndustryId(), notShownJobIds, hideOweFee);
        //处理对外展示的职务名称
        jobService.dealExternalJobName(members);

        if ("0".equals(searchBo.getRegionCode())) {
            return regionMapData(members);
        }

        memberFormService.fillMemberListFieldAnswers(shId, members, searchBo.getMemberType(), null);

        Long formId = searchBo.getMemberType() == 1 ? formConfig.getPersonalMemberForm() : formConfig.getCompanyMemberForm();
        dynamicFieldShowService.filterNotShowFieldAndCoverAnswer(shId, formId, 2, members);

        //处理动态表单里会员职务字段
        jobService.dealExternalJobNameForm(members);

        PageInfo<MemberListItem> pageInfo = new PageInfo<>(members);
        result.put("list", members);
        result.put("total", pageInfo.getTotal());
        return result;
    }

    /** PC 会员名录接口空列表返回，结构与非空一致 */
    private static Map<String, Object> emptyPcMemberListResult() {
        Map<String, Object> empty = new HashMap<>(2);
        empty.put("list", Collections.emptyList());
        empty.put("total", 0L);
        return empty;
    }

    private Map<String, Object> regionMapData(List<MemberListItem> members) {
        Map<Integer, Long> provinceMap = countProvinceFromMemberRegionCodes(
                members.stream().map(MemberListItem::getRegionCode).collect(Collectors.toList())
        );
        List<RegionStatVo> regionStatVos = RegionCache.PROVINCE_MAP.values().stream().map(e -> {
            RegionStatVo regionStatVo = new RegionStatVo();
            regionStatVo.setName(e.getRegionName());
            regionStatVo.setLat(e.getLat());
            regionStatVo.setRegionCode(e.getId());
            regionStatVo.setLng(e.getLng());
            regionStatVo.setCount(provinceMap.getOrDefault(e.getId(), 0L).intValue());
            regionStatVo.setPId(0);
            return regionStatVo;
        }).collect(Collectors.toList());
        Map<String, Object> result = new HashMap<>();

        result.put("list", regionStatVos);
        result.put("total", regionStatVos.size());
        return result;
    }

    private Map<Integer, Long> countProvinceFromMemberRegionCodes(List<String> regionCodes) {
        return regionCodes.stream().map(this::resolveProvinceIdByRegionCode)
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
    }

    private Integer resolveProvinceIdByRegionCode(String regionCode) {
        if (StringUtils.isBlank(regionCode)) {
            return null;
        }
        RegionInfo district = RegionCache.DISTRICT_MAP.get(regionCode);
        if (district != null) {
            return district.getGId();
        }
        RegionInfo city = RegionCache.CITY_MAP.get(regionCode);
        if (city != null) {
            return city.getPId();
        }
        RegionInfo province = RegionCache.PROVINCE_MAP.get(regionCode);
        if (province != null) {
            return province.getId();
        }
        return null;
    }

    @Override
    public List<SearchResultVO> searchEs(Integer shId, String keyword) {
        MemberSearchResult memberSearchResult = esClient.searchMember(shId, keyword);
        List<Long> memberIds = memberSearchResult.getMembers().stream().map(MemberSearchResult.MemberSearchResultItem::getId).collect(Collectors.toList());
        if (memberIds.isEmpty()) {
            return new ArrayList<>(0);
        }
        List<MemberListItem> memberName = memberMapper.getMemberName(memberIds);
        Map<Long, String> map = memberName.stream().collect(Collectors
                .toMap(MemberListItem::getMemberId, e -> e.getMemberName() + "(" + e.getJobName() + ")"));

        return memberSearchResult.getMembers().stream().map(e -> {
            SearchResultVO searchResultVO = new SearchResultVO();
            searchResultVO.setMemberId(e.getId());
            searchResultVO.setTitle(map.get(e.getId()));
            searchResultVO.setResultType(9);
            searchResultVO.setHitAnswers(e.getFormFields());
            return searchResultVO;
        }).collect(Collectors.toList());
    }

    @Override
    public Map<String, MemberListItem> getMemberMapByCompanyNames(Integer shId, List<String> companyNames){
        return memberMapper.getMembersByCompanyNames(shId, companyNames)
                .stream().collect(Collectors.toMap(MemberListItem::getCompanyName, e->e, (a, b)->a));
    }

    @Override
    public Map<String, MemberListItem> getMemberMapByUserMobiles(Integer shId, List<String> mobiles){
        return memberMapper.getMembersByUserMobiles(shId, mobiles)
                .stream().collect(Collectors.toMap(MemberListItem::getMobile, e->e, (a, b)->a));
    }

    @Override
    public List<XhyUser> searchMemberUser(Integer shId, String keyword) {
        return memberMapper.searchMemberUser(shId, keyword);
    }

    private Map<String, Object> setNoticeTime(Integer shId, Map<String, Object> map, List<MemberListItem> userList) {
        if (!userList.isEmpty()) {
            Set<Long> modifyUnRead = getModifyUnRead(shId, userList);
            userList.forEach(e -> {
                e.setModifyRead(modifyUnRead.contains(e.getMemberId()));
            });
        }
        return map;
    }

    private Set<Long> getModifyUnRead(Integer shId, List<MemberListItem> userList) {
        List<Long> memberIds = userList.stream().map(MemberListItem::getMemberId).distinct().collect(Collectors.toList());
        ZPExample example = new ZPExample(ZpUserModifyLog.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0)
                .andIn("subjectId", memberIds)
                .andEqualTo("type", 1)
                .andEqualTo("readStatus", 0);
        return modifyLogMapper.selectByExample(example).stream().map(ZpUserModifyLog::getSubjectId).collect(Collectors.toSet());
    }
}
