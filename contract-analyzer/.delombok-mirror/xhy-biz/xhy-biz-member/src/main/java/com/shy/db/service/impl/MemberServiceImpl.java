package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.*;
import com.shy.common.dto.MemberFormInfo;
import com.shy.common.dto.MemberFullInfoDto;
import com.shy.common.dto.SingleFieldAnswer;
import com.shy.common.dto.bizForm.MemberFormDto;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.common.entity.RegionInfo;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.exception.NoAuthorityException;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.CallerStackUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.common.util.TokenUtils;
import com.shy.common.vo.*;
import com.shy.db.bo.CompanyMapSearchBo;
import com.shy.db.bo.MemberMapSearchBo;
import com.shy.db.bo.MemberSearchBo;
import com.shy.db.bo.PcMemberSearchBo;
import com.shy.db.dto.*;
import com.shy.db.entity.*;
import com.shy.db.enums.MemberTypeEnum;
import com.shy.db.service.*;
import com.shy.db.service.support.MemberDisplayNameSupport;
import com.shy.db.service.support.MemberIdentitySupport;
import com.shy.db.vo.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/10
 */
@Service
public class MemberServiceImpl implements MemberService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MemberServiceImpl.class);
    @Autowired
    private MemberQueryService memberQueryService;
    @Autowired
    private MemberSortService memberSortService;
    @Autowired
    private MemberRoleService memberRoleService;
    @Autowired
    private MemberFeeService memberFeeService;
    @Autowired
    private MemberFormService memberFormService;
    @Autowired
    private MemberFormInfoService memberFormInfoService;
    @Autowired
    private MemberWriteService memberWriteService;
    @Autowired
    private CompanyQueryService companyQueryService;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private UserService userService;
    @Autowired
    private AdminService adminService;
    @Autowired
    private CompanyService companyService;
    @Autowired
    private MemberSyncService memberSyncService;
    @Autowired
    private UserArchivesService archivesService;
    @Autowired
    private LoginService loginService;
    @Autowired
    private ChamberConfigService chamberConfigService;
    @Autowired
    private RegionService regionService;
    @Autowired
    private TokenUtils tokenUtils;
    @Autowired
    private FormService formService;
    @Autowired
    private CertTemplateService certTemplateService;
    @Autowired
    private MemberEligibilityService memberEligibilityService;
    @Autowired
    private MemberSearchService memberSearchService;
    @Autowired
    private MemberTransferService memberTransferService;
    @Autowired
    private MemberStatService memberStatService;
    @Autowired
    private MemberNoGenerateService memberNoGenerateService;
    @Autowired
    private MemberExportService memberExportService;
    @Autowired
    private MemberExpireQueryService memberExpireQueryService;
    @Autowired
    private MemberCardService memberCardService;
    @Autowired
    private MemberMcIdSyncService memberMcIdSyncService;
    @Autowired
    private MemberStaffService memberStaffService;
    @Autowired
    private MemberDisplayNameSupport memberDisplayNameSupport;
    @Autowired
    private MemberIdentitySupport memberIdentitySupport;

    @Override
    public BigDecimal getTotalFeeByMemberIds(List<Long> memberIds) {
        return memberFeeService.getTotalFeeByMemberIds(memberIds);
    }

    @Override
    public BigDecimal getMembershipFeeByMemberId(XhyMember member) {
        return memberFeeService.getMembershipFeeByMemberId(member);
    }

    @Override
    public BigDecimal getMembershipFeeByMemberId(XhyMember member, TKJob job) {
        return memberFeeService.getMembershipFeeByMemberId(member, job);
    }

    @Override
    public BigDecimal getMembershipFeeByMemberApply(XhyMemberApply memberApply, TKJob job) {
        return memberFeeService.getMembershipFeeByMemberApply(memberApply, job);
    }

    @Override
    public BigDecimal getMembershipPayFeeByMember(XhyMember member, TKJob job, Integer payYear, boolean jobChanged) {
        return memberFeeService.getMembershipPayFeeByMember(member, job, payYear, jobChanged);
    }

    @Override
    public BigDecimal getMembershipPayFeeByMember(XhyMember member, TKJob job, Integer payYear, boolean jobChanged, XhyGlobalConfig chamberSetting) {
        return memberFeeService.getMembershipPayFeeByMember(member, job, payYear, jobChanged, chamberSetting);
    }

    @Override
    public BigDecimal getMembershipPayFeeByApply(XhyMemberApply memberApply, TKJob job, Integer payYear) {
        return memberFeeService.getMembershipPayFeeByApply(memberApply, job, payYear);
    }

    @Override
    public BigDecimal getMembershipPayFeeByApply(XhyMemberApply memberApply, TKJob job, Integer payYear, XhyGlobalConfig chamberSetting) {
        return memberFeeService.getMembershipPayFeeByApply(memberApply, job, payYear, chamberSetting);
    }

    @Override
    public void deleteMember(Integer shId, Long memberId) {
        memberWriteService.deleteMember(shId, memberId);
    }

    @Override
    public void setMemberSort(XhyMember member, List<Integer> jobIds, Integer oldJob) {
        memberSortService.setMemberSort(member, jobIds, oldJob);
    }

    @Override
    public XhyMember getByCompanyId(Long companyId) {
        return memberQueryService.getByCompanyId(companyId);
    }

    @Override
    public XhyMember getByCompanyId(Long companyId, Integer branchId) {
        return memberQueryService.getByCompanyId(companyId, branchId);
    }

    @Override
    public List<XhyMember> getByCompanyId(Integer shId, Long companyId) {
        return memberQueryService.getByCompanyId(shId, companyId);
    }

    @Override
    public Map<String, Object> getSettleUserList(Integer shId, Integer branchId, Integer page, Integer limit, String keyword, String field) {
        return memberStaffService.getSettleUserList(shId, branchId, page, limit, keyword, field);
    }

    @Override
    public XhyMember getExistByJobId(Integer shId, Integer jobId) {
        return memberQueryService.getExistByJobId(shId, jobId);
    }

    @Override
    public XhyMember getExistByShIdAndBranchId(Integer shId, Integer branchId) {
        return memberQueryService.getExistByShIdAndBranchId(shId, branchId);
    }

    @Override
    public void sortByName(Integer shId, Integer jobId, Integer branchId) {
        memberSortService.sortByName(shId, jobId, branchId);
    }

    @Override
    public void reSort(Integer shId, Integer jobId, Integer branchId) {
        memberSortService.reSort(shId, jobId, branchId);
    }

    @Override
    public List<Integer> getBranchIdsByShId(Integer shId, Boolean isOffer) {
        return memberQueryService.getBranchIdsByShId(shId, isOffer);
    }

    @Override
    public Long getMemberIdByCompanyName(Integer shId, String companyName) {
        return memberQueryService.getMemberIdByCompanyName(shId, companyName);
    }

    @Override
    public Map<Integer, List<XhyUser>> getUsersByJobIds(Integer shId, List<Integer> jobIds) {
        List<XhyMember> memberList = getByJobIds(shId, jobIds);
        Map<Integer, List<XhyMember>> memberJobMap = memberList.stream().collect(Collectors.groupingBy(XhyMember::getJobId));
        //根据会员查找负责人和联系人
        List<Long> memberIds = memberJobMap.values().stream().flatMap(Collection::stream).map(XhyMember::getId).collect(Collectors.toList());
        if (memberIds.isEmpty()) {
            return new HashMap<>();
        }
        List<XhyUser> userList = memberUserService.getByMemberIds(memberIds);
        //分组
        Map<Long, List<XhyUser>> listMap = userList.stream().collect(Collectors.groupingBy(XhyUser::getMemberId));
        //组装返回数据
        return memberJobMap.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue().stream().map(u -> {
            XhyUser user = null;
            List<XhyUser> memberUsers = listMap.get(u.getId());
            if (memberUsers != null) {
                user = memberUsers.stream().filter(m -> m.getUserType() == 3 && StringUtils.isNotBlank(m.getMobile())).findAny().orElse(null);
                if (user == null) {
                    user = memberUsers.stream().filter(m -> m.getUserType() == 1 && StringUtils.isNotBlank(m.getMobile())).findAny().orElse(null);
                }
            }
            return user;
        }).filter(Objects::nonNull).collect(Collectors.toList())));
    }

    @Override
    public Long addContact(UserFormDto contact, boolean needCheck) {
        return memberWriteService.addContact(contact, needCheck);
    }

    @Override
    public void updateSort(Integer shId, Long memberId, Integer sortOrder) {
        memberSortService.updateSort(shId, memberId, sortOrder);
    }

    @Override
    public List<MemberExpireInfo> getExpiredMembers(Integer shId, Integer branchId, String jobDesc, String regionCode) {
        return memberQueryService.getExpiredMembers(shId, branchId, new Date(), null, true, null, jobDesc, regionCode, null);
    }

    @Override
    public List<SimpleMemberInfoDto> getAllMember(Integer shId, Integer branchId, Integer memberType) {
        branchId = chamberConfigService.getBranchIdNeed2Null(shId, branchId);
        return memberQueryService.getAllMember(shId, branchId, memberType);
    }

    @Override
    public List<SimpleMemberInfoDto> getImportCandidates(Integer shId, Integer memberType, List<String> tags) {
        return memberQueryService.getImportCandidates(shId, memberType, tags);
    }

    @Override
    public void batchInsert(Integer shId, List<XhyMember> addMembers) {
        memberWriteService.batchInsert(shId, addMembers);
    }

    @Override
    public void updateSortByAdd(Integer shId, int sort, Integer branchId, int count) {
        memberSortService.updateSortByAdd(shId, sort, branchId, count);
    }

    @Override
    public boolean getIsMember(Long userId, boolean judgePrice) {
        return memberEligibilityService.getIsMember(userId, judgePrice);
    }

    @Override
    public boolean getIsMember(UserFormDto userFormDto) {
        return memberEligibilityService.getIsMember(userFormDto);
    }

    @Override
    public Map<Long, Boolean> getIsMember(Integer shId, List<UserFormDto> userFormDtos) {
        return memberEligibilityService.getIsMember(shId, userFormDtos);
    }

    @Override
    public boolean getIsMemberByCompanyName(Integer shId, String companyName, Long userId) {
        return memberEligibilityService.getIsMemberByCompanyName(shId, companyName, userId);
    }

    @Override
    public List<RegionStatVo> memberRegionStat(Integer shId, String regionCode) {
        return memberStatService.memberRegionStat(shId, regionCode);
    }

    @Override
    public void batchGenMemberNo(Integer shId, List<Long> memberIds, String lockKey) {
        memberNoGenerateService.batchGenMemberNo(shId, memberIds, lockKey);
    }

    @Override
    public void updateBizFieldAnswer(SingleFieldAnswer fieldAnswer, boolean isUserEdit) {
        memberFormService.updateBizFieldAnswer(fieldAnswer, isUserEdit);
    }

    @Override
    public void updateBizFieldAnswer(SingleFieldAnswer fieldAnswer, boolean isUserEdit, Integer shId) {
        memberFormService.updateBizFieldAnswer(fieldAnswer, isUserEdit, shId);
    }

    @Override
    public void updateCustomFee(Integer shId, Long memberId, BigDecimal customFee, String customFeePriceConfig) {
        memberFeeService.updateCustomFee(shId, memberId, customFee, customFeePriceConfig);
    }

    @Override
    public void deleteContact(Integer shId, Long memberId, Long userId, boolean needCheck) {
        memberWriteService.deleteContact(shId, memberId, userId, needCheck);
    }

    @Override
    public List<UserFormDto> getContacts(Integer shId, Long memberId) {
        List<XhyUser> userList = memberUserService.getByMemberIdAndUserType(memberId, 3);
        if (userList.isEmpty()) {
            return new ArrayList<>(0);
        }
        //联系人字段仅用于展示，答案存储在个人表单中
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        List<Long> userIds = userList.stream().map(XhyUser::getId).collect(Collectors.toList());
        BizFormRecordIdComposite idComposite = BizFormRecordIdComposite.builder().formId(formConfig.getCompanyMemberForm()).shId(shId).recordId(memberId).contactIds(userIds).pageFlag(SubjectEnum.CONTACT_FIELD_FORM).onlyShow(true).build();
        List<FormPageBo> formPageBoList = formService.getBizFormAnswers(idComposite);
        Map<Long, List<FormFieldBo>> ansMap = formPageBoList.get(0).getPageFieldAnswers().stream().collect(Collectors.toMap(PageFieldBo::getRecordId, PageFieldBo::getFields));
        return userList.stream().filter(e -> ansMap.containsKey(e.getId())).map(e -> {
            UserFormDto userFormDto = new UserFormDto();
            userFormDto.setUserId(e.getId());
            userFormDto.setContactTagId(e.getContactTagId());
            userFormDto.setFormAnswers(ansMap.get(e.getId()));
            return userFormDto;
        }).collect(Collectors.toList());
    }

    @Override
    public Long getMemberIdByUserId(Long userId) {
        return memberUserService.getMemberIdByUserId(userId);
    }

    @Override
    public Map<String, XhyMember> getIsMemberByCompanyNames(Integer shId, List<String> companyNames) {
        return memberEligibilityService.getIsMemberByCompanyNames(shId, companyNames);
    }

    @Override
    public List<XhyMember> getByShIdAndBranchId(Integer shId, Integer branchId, Integer jobId) {
        return memberQueryService.getByShIdAndBranchId(shId, branchId, jobId);
    }

    @Override
    public XhyMember getMemberByMcId(Long mcId, Integer shId) {
        return memberQueryService.getMemberByMcId(mcId, shId);
    }

    @Override
    public int getExpiredCount(Integer shId, boolean expired, Long userId) {
        return getExpiredCount(shId, expired, userId, null);
    }

    @Override
    public int getExpiredCount(Integer shId, boolean expired, Long userId, Integer branchId) {
        XhyAdmin admin = adminService.getByUserId(userId);
        // 管理员id
        Long adminId = null;
        //如果开启了管理员只看自己管理的会员
        XhyGlobalConfig chamberSetting = chamberConfigService.getGlobalConfig(shId);
        if (chamberSetting.getJustLookFollow() && admin.getIsAdmin() == 1) {
            adminId = admin.getUserId();
        }
        // 如果传了 branchId，使用传入的分会；否则用管理员自身的分会
        Integer adminBranch = branchId != null ? chamberConfigService.getBranchIdNeed2Null(shId, branchId) : admin.getAdminBranch();
        return memberExpireQueryService.getExpiredCount(shId, expired, adminBranch, adminId);
    }

    @Override
    public Map<String, Object> memberShipStatusList(Integer shId, Boolean payed, String year, Integer page, Integer size, String keyword, Integer branchId, Integer jobId) {
        return memberFeeService.memberShipStatusList(shId, payed, year, page, size, keyword, branchId, jobId);
    }

    @Override
    public Map<String, Object> statMemberFee(Integer shId, String year, Integer branchId, Integer jobId) {
        return memberFeeService.statMemberFee(shId, year, branchId, jobId);
    }

    /**
     * 根据companyIds查询单位会员欠费信息，不考虑一人一费的情况
     *
     * @return 返回欠费的companyId列表
     */
    @Override
    public List<Long> getOweFeeMembersByCompanyIds(Integer shId, List<Long> companyIds) {
        return memberFeeService.getOweFeeMembersByCompanyIds(shId, companyIds);
    }

    @Override
    public List<Long> getOweFeeMembersByUserIds(Integer shId, List<Long> userIds) {
        return memberFeeService.getOweFeeMembersByUserIds(shId, userIds);
    }

    @Override
    public boolean checkOweFee(Integer shId, Long userId, Long companyId) {
        return memberFeeService.checkOweFee(shId, userId, companyId);
    }

    @Override
    public boolean existMemberByCompanyIdAndBranchId(Integer shId, Integer branchId, Long companyId) {
        return memberQueryService.existMemberByCompanyIdAndBranchId(shId, branchId, companyId);
    }

    @Override
    public boolean existPersonMember(Integer shId, Long userId, Integer branchId) {
        return memberQueryService.existPersonMember(shId, userId, branchId);
    }

    @Override
    public Object getMemberCountByCache(Integer shId) {
        return memberStatService.getMemberCountByCache(shId);
    }

    @Override
    public Map<Long, List<XhyMember>> getByCompanyIds(Integer shId, List<Long> companyIds) {
        return memberQueryService.getByCompanyIds(shId, companyIds);
    }

    @Override
    public HashMap<String, Object> batchTransferMember(Integer shId, Integer branchId, List<Long> memberIds, List<Integer> jobIds, Integer transferType, List<Long> offerIds) {
        return memberTransferService.batchTransferMember(shId, branchId, memberIds, jobIds, transferType, offerIds);
    }

    @Override
    public String getMemberSubject(Long memberId) {
        return memberDisplayNameSupport.resolveDisplayName(memberId);
    }

    @Override
    public List<MemberExpireInfo> getMembersByCompanyNameOrUsername(Integer shId, String keyword) {
        PageHelper.startPage(1, 20);
        return memberQueryService.getMembersByCompanyNameOrUsername(shId, keyword);
    }

    @Override
    public String exportMemberFeeExpireRecord(Integer shId, Date expireTime, Long adminId, String keyword, Boolean expired, HttpServletRequest request, List<Long> memberIds, Integer jobId) {
        return memberExportService.exportMemberFeeExpireRecord(shId, expireTime, adminId, keyword, expired, request, memberIds, jobId);
    }

    @Override
    public Boolean checkMobileIsMember(Integer shId, String mobile) {
        return memberEligibilityService.checkMobileIsMember(shId, mobile);
    }

    @Override
    public Boolean checkUserInMembers(Long userId, List<Long> memberIds) {
        return memberEligibilityService.checkUserInMembers(userId, memberIds);
    }

    @Override
    public XhyMember checkCompanyIsMember(Integer shId, String companyName, Boolean checkExpired) {
        return memberEligibilityService.checkCompanyIsMember(shId, companyName, checkExpired);
    }

    @Override
    public Map<String, Object> searchMembers(MemberSearchBo memberSearchBo, Long userId) {
        return memberSearchService.searchMembers(memberSearchBo, userId);
    }

    @Override
    public Map<String, Object> searchMembers(MemberSearchBo memberSearchBo, Long userId, Integer adminBranch) {
        return memberSearchService.searchMembers(memberSearchBo, userId, adminBranch);
    }

    @Override
    public Map<String, Object> searchMembers(MemberSearchBo memberSearchBo, Long userId, Integer adminBranch, Integer adminLevel) {
        return memberSearchService.searchMembers(memberSearchBo, userId, adminBranch, adminLevel);
    }

    @Override
    public List<MemberJobCountVo> countMembersByJob(MemberSearchBo memberSearchBo, Long userId, Integer adminBranch, Integer adminLevel) {
        return memberSearchService.countMembersByJob(memberSearchBo, userId, adminBranch, adminLevel);
    }

    @Override
    public List<XhyMember> findAllMembers(Integer shId, String startTime, String endTime) {
        return memberSearchService.findAllMembers(shId, startTime, endTime);
    }

    @Override
    public Map<String, String> showMemberInfo(Integer shId, String keyword, Integer type, Integer branchId) {
        return memberSearchService.showMemberInfo(shId, keyword, type, branchId);
    }

    @Override
    public List<XhyMember> getByMemberIds(List<Long> memberIds) {
        return memberQueryService.getByMemberIds(memberIds);
    }

    @Override
    public Boolean checkUserIdIsMember(Integer shId, Long userId) {
        return memberEligibilityService.checkUserIdIsMember(shId, userId);
    }

    @Override
    public List<CompanyMemberSignUpInfo> getCompanyMembers(Integer shId, Integer branchId) {
        return memberQueryService.getCompanyMembers(shId, branchId);
    }

    @Override
    public List<PersonalMemberSignUpInfo> getPersonalMembers(Integer shId, Integer branchId) {
        return memberQueryService.getPersonalMembers(shId, branchId);
    }

    @Override
    public MemberCardInfoVo getMemberCardInfo(Integer shId, Long memberId) {
        return memberCardService.getMemberCardInfo(shId, memberId);
    }

    /**
     * 会员搜索（限制只返回表头展示的字段）
     *
     * @return
     */
    @Override
    public Map<String, Object> searchMemberSimpleInfo(Integer shId, String keyword, Integer searchType, Integer page, Integer size, Integer listType, Integer subType) {
        return memberSearchService.searchMemberSimpleInfo(shId, keyword, searchType, page, size, listType, subType);
    }

    @Override
    public MemberInfoVo searchMemberDetail(Integer shId, Long memberId) {
        return memberSearchService.searchMemberDetail(shId, memberId);
    }

    @Override
    public Integer statMemberData(Integer shId, String startDate, String endDate) {
        return memberStatService.statMemberData(shId, startDate, endDate);
    }

    @Override
    public List<Map<String, Object>> statMemberDataList(Integer shId, Date startDate, Date endDate, List<String> datas) {
        return memberStatService.statMemberDataList(shId, startDate, endDate, datas);
    }

    @Override
    public Map<Long, Map<Long, List<List<FormFieldBo>>>> memberAllFields(Integer shId, Long memberId, boolean onlyShow) {
        return memberFormService.memberAllFields(shId, memberId, onlyShow);
    }

    @Override
    public void updateMemberInfo(MemberFullInfoDto memberFullInfoDto, String opName) {
        memberWriteService.updateMemberInfo(memberFullInfoDto, opName);
    }

    @Override
    public void judgeMemberNoWithMemberId(Integer shId, String memberNo, Long memberId, Integer branchId) {
        memberWriteService.judgeMemberNoWithMemberId(shId, memberNo, memberId, branchId);
    }

    @Override
    public void updateWithFields(Integer shId, MemberFormDto memberForm) {
        memberFormService.updateWithFields(shId, memberForm);
    }

    @Override
    public Long createMember(MemberFullInfoDto memberFullInfoDto) {
        return memberWriteService.createMember(memberFullInfoDto);
    }

    @Override
    public void changeDelegate(Integer shId, Long memberId, String mobile) {
        memberWriteService.changeDelegate(shId, memberId, mobile);
    }

    @Override
    public void updateNote(Integer shId, Long memberId, String note) {
        memberWriteService.updateNote(shId, memberId, note);
    }

    @Override
    public List<XhyMember> findWithOutMemberNo(Integer shId, List<Long> memberIds) {
        return memberNoGenerateService.findWithOutMemberNo(shId, memberIds);
    }

    @Override
    public MemberFormInfo memberFormInfo(Integer shId, Long memberId) {
        return memberFormInfoService.buildMemberFormInfo(shId, memberId, memberIdentitySupport::resolveIdentities);
    }

    @Override
    public CertWithFields permitListWithMemberInfo(Integer shId, Integer certId, Long memberId, Long offerId) {
        boolean hasOffer = offerId != null && offerId > 0;
        boolean hasMember = memberId != null && memberId > 0;
        if (hasOffer && hasMember) {
            throw new ValidateException("memberId 与 offerId 不能同时传入");
        }
        if (!hasOffer && !hasMember) {
            throw new ValidateException("请传入 memberId 或 offerId");
        }
        MemberFormInfo memberInfo = hasOffer ? memberFormInfoService.buildOfferFormInfo(shId, offerId) : memberFormInfo(shId, memberId);
        return certTemplateService.fillPermitFromMemberForm(certId, shId, memberInfo);
    }

    @Override
    public String genUserCardInfoQrCode(Integer shId, Long memberId, Integer cardType) {
        return memberCardService.genUserCardInfoQrCode(shId, memberId, cardType);
    }

    @Override
    public String genMemberCardQrCode(Integer shId, Long userId, Long companyId, Integer cardType) {
        return memberCardService.genMemberCardQrCode(shId, userId, companyId, cardType);
    }

    @Override
    public String genUserCardInfoQrCodeByOffer(Integer shId, Long offerId) {
        return memberCardService.genUserCardInfoQrCodeByOffer(shId, offerId);
    }

    @Override
    public String genUserCardInfoQrCode(Integer shId, Long memberCertId) {
        return memberCardService.genUserCardInfoQrCode(shId, memberCertId);
    }

    @Override
    public List<FormPageBo> getMemberPagesWithAnswer(Integer shId, Long memberId) {
        XhyMember member = getMemberById(memberId);
        AssertUtils.error(member == null, "未找到会员信息！");
        return memberFormService.getMemberPagesWithAnswer(shId, memberId, member.getMemberType());
    }

    @Override
    public XhyMember getByCompanyUser(Integer shId, Long userId) {
        return memberQueryService.getByCompanyUser(shId, userId);
    }

    @Override
    public Integer needImprove(Integer shId, Long memberId) {
        //老版本小程序任职的id当成了memberId，这里先兼容一下
        XhyMember xhyMember = getMemberById(memberId);
        if (xhyMember == null || xhyMember.getDeleted()) {
            return 0;
        }
        MemberFormInfo member = memberFormInfo(shId, memberId);
        AssertUtils.error(member == null, "未找到会员信息！");
        return memberFormInfoService.checkNeedImprove(member);
    }

    @Override
    public List<FormFieldBo> getStatFields(Integer shId, Integer memberType) {
        return memberFormService.getStatFields(shId, memberType);
    }

    @Override
    public List<FieldStatVo> fieldStat(Integer shId, Integer memberType, Long fieldId, Integer branchId) {
        return memberFormService.fieldStat(shId, memberType, fieldId, branchId);
    }

    @Override
    public List<FormPageBo> delegateFields(Integer shId, Long memberId) {
        return memberFormService.delegateFields(shId, memberId);
    }

    @Override
    public List<FormPageBo> contactFields(Integer shId, Long memberId) {
        return memberFormService.contactFields(shId, memberId);
    }

    @Override
    public List<XhyMember> getByMemberNos(Integer shId, Integer branchId, List<String> memberNos) {
        if (CollUtil.isEmpty(memberNos)) {
            return new ArrayList<>(0);
        }
        branchId = chamberConfigService.getBranchIdNeed2Null(shId, branchId);
        return memberQueryService.getByMemberNos(shId, branchId, memberNos);
    }

    @Override
    public List<MemberStatVo> getBranchMemberCountByCache(Integer shId) {
        return memberStatService.getBranchMemberCountByCache(shId);
    }

    @Override
    public List<MemberStatVo> getMemberJobStatByCache(Integer shId, Integer memberJobStatType) {
        return memberStatService.getMemberJobStatByCache(shId, memberJobStatType);
    }

    @Override
    public List<MemberStatVo> getMemberAgeStatByCache(Integer shId) {
        return memberStatService.getMemberAgeStatByCache(shId);
    }

    @Override
    public MemberOverviewVo getMemberOverviewVo(Integer shId) {
        return memberStatService.getMemberOverviewVo(shId);
    }

    @Override
    public List<MembershipStatVo> getMembershipStatByCache(Integer shId) {
        return memberStatService.getMembershipStatByCache(shId);
    }

    @Override
    public int countMembersByCondition(Integer shId, Date startTime, Date endTime) {
        return memberStatService.countMembersByCondition(shId, startTime, endTime);
    }

    @Override
    public void dealMemberSort(List<XhyMember> addMembers, Integer shId, Integer branchId, int jobType) {
        memberSortService.dealMemberSort(addMembers, shId, branchId, jobType);
    }

    @Override
    public void dealMemberLogin(Integer shId, List<XhyMemberUser> memberUsers) {
        Map<Long, Long> userMemberMap = memberUsers.stream().collect(Collectors.toMap(XhyMemberUser::getUserId, XhyMemberUser::getMemberId, (a, b) -> a));
        //更新登录记录的memberId
        Map<Long, ZpLogin> loginMap = loginService.getByUserIds(shId, new ArrayList<>(userMemberMap.keySet()));
        loginMap.forEach((key, value) -> {
            if (value.getMemberId() == 0) {
                value.setMemberId(userMemberMap.get(key));
            }
        });
        // 批量更新登录记录：会员导入一次可能涉及上千个用户，按批切分避免单条多语句 UPDATE 过大
        List<ZpLogin> updateLogins = new ArrayList<>(loginMap.values());
        for (List<ZpLogin> loginBatch : Lists.partition(updateLogins, CallerStackUtil.DEFAULT_WRITE_BATCH_SIZE)) {
            loginService.batchUpdate(loginBatch);
        }
    }

    @Override
    public void clearMemberCountCache(Integer shId) {
        memberWriteService.clearMemberCountCache(shId);
    }

    @Override
    public Boolean memberNotExpired(List<XhyMember> memberInfos) {
        return memberQueryService.memberNotExpired(memberInfos);
    }

    @Override
    public XhyMember getNotExpiredMemberId(List<XhyMember> memberInfos) {
        return memberQueryService.getNotExpiredMemberId(memberInfos);
    }

    @Override
    public void setMemberJob(XhyMember member, List<TKJob> jobList, Map<Integer, String> branchMap) {
        memberSortService.setMemberJob(member, jobList, branchMap);
    }

    @Override
    public List<XhyMember> getByJobIds(Integer shId, List<Integer> jobIds) {
        return memberQueryService.getByJobIds(shId, jobIds);
    }

    @Override
    public void userDepartAndBranch(TkUserDepart departUser) {
        memberWriteService.userDepartAndBranch(departUser);
    }

    @Override
    public void batchDepart(List<TkUserDepart> departUserList) {
        memberWriteService.batchDepart(departUserList);
    }

    @Override
    public Map<String, Object> getUserArchivesList(Integer shId, Long memberId, Integer page, Integer rows) {
        PageHelper.startPage(page, rows);
        List<TkUserArchives> list = archivesService.selectList(shId, memberId);
        Map<String, Object> map = new HashMap<>();
        map.put("count", ((int) PageInfo.of(list).getTotal()));
        map.put("list", list);
        return map;
    }

    @Override
    public int addUserArchives(TkUserArchives record) {
        record.setId(SequenceUtils.getLongSequence());
        record.setDeleted(0);
        return archivesService.insert(record);
    }

    @Override
    public int updateUserArchives(TkUserArchives userArchives) {
        return archivesService.update(userArchives);
    }

    @Override
    public int deleteUserArchives(Integer shId, Long id) {
        TkUserArchives userArchives = new TkUserArchives();
        userArchives.setId(id);
        userArchives.setShId(shId);
        userArchives.setDeleted(1);
        return archivesService.update(userArchives);
    }

    @Override
    public List<ZpUserListForMap> getUserWithBranchForMap(MemberMapSearchBo searchBo) {
        return memberSearchService.getUserWithBranchForMap(searchBo);
    }

    @Override
    public List<CompanyListForMap> getCompanyListForMap(CompanyMapSearchBo searchBo) {
        return memberSearchService.getCompanyListForMap(searchBo);
    }

    @Override
    public List<InternationalMemberCountVo> countCompanyMemberByInternationalCode(Integer shId) {
        return memberSearchService.countCompanyMemberByInternationalCode(shId);
    }

    @Override
    public Map<String, Object> getInternationalMemberListForPc(Integer shId, String internationalCode, Integer page, Integer size) {
        return memberSearchService.getInternationalMemberListForPc(shId, internationalCode, page, size);
    }

    @Override
    public List<HonestyMember> getListByShIdAndPartake(Integer shId, Boolean partake, String key, String... props) {
        String username = null;
        String mobile = null;
        if (StringUtils.isNotBlank(key)) {
            if (key.matches("\\d+")) {
                mobile = key;
            } else {
                username = key;
            }
        }
        return memberQueryService.getListByShIdAndPartake(shId, partake, mobile, username);
    }

    @Override
    public int getMemberCount(Integer shId, Boolean partake) {
        return memberQueryService.countActiveMembers(shId);
    }

    @Override
    public void batchUpdateSelective(List<XhyMember> updates) {
        memberWriteService.batchUpdateSelective(updates);
    }

    @Override
    public List<XhyMember> getByJobNameLikeBranch(Integer shId, String branchName) {
        return memberQueryService.getByJobNameLikeBranch(shId, branchName);
    }

    @Override
    public String exportMemberInfo(Integer shId, Long memberId) {
        return memberExportService.exportMemberInfo(shId, memberId);
    }

    @Override
    public List<ZpMemberSession> getCurrentMembers(Integer shId) {
        return memberQueryService.getCurrentMembers(shId);
    }

    @Override
    public void updateExpireTime(Integer shId, List<Long> memberIds, Date expireTime) {
        memberFeeService.updateExpireTime(shId, memberIds, expireTime);
    }

    @Override
    public List<XhyMember> getByIds(List<Long> memberIds) {
        return memberQueryService.getByIds(memberIds);
    }

    @Override
    public List<XhyMember> getByUserIds(List<Long> userIds) {
        return memberQueryService.getByUserIds(userIds);
    }

    @Override
    public XhyMember getMemberById(Long memberId) {
        return memberQueryService.getMemberById(memberId);
    }

    @Override
    public void updateById(XhyMember member) {
        memberWriteService.updateById(member);
    }

    @Override
    public void updateShowType(Integer shId, Long memberId, Integer showType) {
        memberWriteService.updateShowType(shId, memberId, showType);
    }

    @Override
    public List<ZpMyJobList> selectJobList(Long memberId, Integer shId) {
        return memberQueryService.selectJobList(memberId, shId);
    }

    @Override
    public ZpMyJobMemShipList getJobMembership(Long memberId, Integer shId) {
        return memberFeeService.buildJobMembershipDetail(memberId, shId);
    }

    @Override
    public DefaultMemberFeePayYearsVo getDefaultMemberFeePayYears(Long memberId, Integer shId) {
        return memberFeeService.getDefaultMemberFeePayYears(memberId, shId);
    }

    @Override
    public List<ZpPhoneList> getPhoneListByOrg(Integer shId, Integer branchId, String username, Integer jobId, List<Integer> notShownJobId, Integer orgId, String memberRegions, String nativeCodes, String nativeRegionCode, Integer sort, List<Long> companyIds, Integer companyRegion) {
        return memberQueryService.getPhoneListByOrg(shId, branchId, username, jobId, notShownJobId, orgId, memberRegions, nativeCodes, nativeRegionCode, sort, companyIds, companyRegion);
    }

    @Override
    public void allocateAdmin(Integer shId, List<Long> memberIds, Long adminId) {
        memberWriteService.allocateAdmin(shId, memberIds, adminId);
    }

    @Override
    public Map<String, Object> getExpiredMembers(Integer shId, Date expireTime, String keyword, Integer page, Integer size, Boolean expired, Long adminId, Date expireSoonEndTime, Date overdueStartTime, Integer jobId, HttpServletRequest request) {
        XhyPrincipal principal = tokenUtils.getPrincipal(request);
        Integer branchId = chamberConfigService.getBranchIdNeed2Null(shId, principal.getAdminBranch());
        String regionCode = adminService.getAdminRegion(shId, principal.getUserId());
        XhyGlobalConfig chamberSetting = chamberConfigService.getGlobalConfig(shId);
        if (chamberSetting.getJustLookFollow() && principal.getIsAdmin() == 1) {
            adminId = principal.getUserId();
        }
        PageHelper.startPage(page, size);
        List<MemberExpireInfo> members = memberExpireQueryService.queryExpiredMembers(shId, branchId, expireTime, keyword, expired, adminId, regionCode, jobId);
        memberExpireQueryService.enrichExpireList(shId, members);
        Map<String, Object> map = new HashMap<>(2);
        map.put("list", members);
        map.put("total", ((int) PageInfo.of(members).getTotal()));
        map.put("expireCount", memberExpireQueryService.getExpiredCount(shId, true, branchId, adminId, null, overdueStartTime, jobId));
        // 角标计数与当前 Tab 无关，由前端按天数选择器传入边界
        map.put("expireSoonCount", memberExpireQueryService.getExpiredCount(shId, false, branchId, adminId, expireSoonEndTime, null, jobId));
        return map;
    }

    @Override
    public void recoverMember(Integer departId, Integer shId) {
        memberWriteService.recoverMember(departId, shId);
    }

    @Override
    public List<ZpUserListForMap> getCompanyMap(Integer shId, String keyword, String regionCode) {
        return memberQueryService.getCompanyMap(shId, keyword, regionCode);
    }

    @Override
    public CommitteeMemberDetailVo getCommitteeMemberDetail(Long memberId, Long userId, Integer shId) {
        CommitteeMemberDetailVo detail = new CommitteeMemberDetailVo();
        XhyUser user = userService.getByIdAndShId(userId, shId);
        AssertUtils.error(user == null, "用户不存在！");
        BeanUtils.copyProperties(user, detail);
        XhyMember member = memberQueryService.getByIdAndShId(memberId, shId);
        AssertUtils.error(member == null, "会员不存在！");
        BeanUtils.copyProperties(member, detail);
        if (member.getMemberType() == MemberTypeEnum.COMPANY.getMemberType()) {
            XhyCompany company = companyService.findById(member.getCompanyId(), true);
            BeanUtils.copyProperties(company, detail);
        }
        return detail;
    }

    @Override
    public String exportMemberInfo(MemberSearchBo params, String exportType, ExportTaskBo task) {
        return memberExportService.exportMemberInfo(params, exportType, task);
    }

    @Override
    public void exportAllMemberInfo(Integer shId, Date startTime, Date endTime, Long taskId, String saveKey, Long adminId) {
        memberExportService.exportAllMemberInfo(shId, startTime, endTime, taskId, saveKey, adminId);
    }

    /**
     * 根据member_id查询单位负责人信息，之后根据负责人的单位名称查询相同单位名称的member_user
     *
     * @param shId      商会id
     * @param companyId 单位负责人的companyId
     * @param keyword
     * @param pageNum   页码
     * @param pageSize  一页数据量
     * @return 相同单位的 member_user
     */
    @Override
    public Map<String, Object> staffList(Integer shId, Long companyId, String keyword, Integer pageNum, Integer pageSize) {
        return memberStaffService.staffList(shId, companyId, keyword, pageNum, pageSize);
    }

    @Override
    public Date getJobExpireTime(Date startTime, Integer payYear, TKJob job) {
        return memberFeeService.getJobExpireTime(startTime, payYear, job);
    }

    @Override
    public Date getJobExpireTime(Date startTime, Integer payYear, XhyGlobalConfig chamberSetting, TKJob job) {
        return memberFeeService.getJobExpireTime(startTime, payYear, chamberSetting, job);
    }

    @Override
    public void updateMemberPayedToAndExpireTime(Long memberId, Date endTime, Date effectiveTime) {
        memberFeeService.updateMemberPayedToAndExpireTime(memberId, endTime, effectiveTime);
    }

    @Override
    public ZpRole getRoleByMemberId(Long memberId, Integer shId) {
        return memberRoleService.getRoleByMemberId(memberId, shId);
    }

    @Override
    public void updatePayedTo(Integer shId, Long memberId, Date payedTo) {
        memberFeeService.updatePayedTo(shId, memberId, payedTo);
    }

    @Override
    public void batchUpdatePayedTo(Integer shId, List<Long> memberIds, Date payedTo) {
        memberFeeService.batchUpdatePayedTo(shId, memberIds, payedTo);
    }

    @Override
    public void updateMemberBranchId(Long memberId, Integer branchId) {
        memberFeeService.updateMemberBranchId(memberId, branchId);
    }

    @Override
    public List<RegionInfo> getMemberRegions(Integer shId, Boolean needPerson) {
        List<String> regionCodes = memberQueryService.getDistinctMemberRegionCodes(shId, Boolean.TRUE.equals(needPerson));
        return regionService.getRegionListByCode(regionCodes);
    }

    @Override
    public Map<String, Object> getMemberListForPc(Integer shId, PcMemberSearchBo searchBo) {
        return memberSearchService.getMemberListForPc(shId, searchBo);
    }

    @Override
    public List<FormFieldBo> getMemberDetailForPc(Integer shId, Long recordId, Integer type, Long memberId) {
        return memberSearchService.getMemberDetailForPc(shId, recordId, type, memberId);
    }

    /**
     * 根据类型对会员计数 <shId, <memberType, memberCount>>
     *
     * @return
     */
    @Override
    public Map<Integer, Map<Integer, Integer>> countMemberByType(List<Integer> shIds) {
        return memberQueryService.countMemberByType(shIds);
    }

    @Override
    public Boolean checkUserIdIsCompanyMember(Integer shId, Long userId) {
        return memberEligibilityService.checkUserIdIsCompanyMember(shId, userId);
    }

    @Override
    public void updateMcId(Integer shId, List<ZpMemberCert> mcs, MemberTypeEnum memberTypeEnum) {
        memberMcIdSyncService.updateMcId(shId, mcs, memberTypeEnum);
    }

    @Override
    public Map<String, Object> personalMembers(Integer shId, Long companyId, String keyword, Integer page, Integer size) {
        return memberStaffService.personalMembers(shId, companyId, keyword, page, size);
    }

    @Override
    public Map<String, Object> staffListWithApplyInfo(Integer shId, Long companyId, String keyword, Integer page, Integer size) {
        return memberStaffService.staffListWithApplyInfo(shId, companyId, keyword, page, size);
    }

    @Override
    public Map<String, Object> getOfferListByLinkId(Long memberId, Integer page, Integer size, Integer shId) {
        return memberStaffService.getOfferListByLinkId(memberId, page, size, shId);
    }

    @Override
    public Map<Long, List<MemberListItem>> getOfferByLinkIds(Integer shId, List<Long> memberIds) {
        return memberStaffService.getOfferByLinkIds(shId, memberIds);
    }

    @Override
    public XhyMember getMemberInfoWithStaff(Integer shId, Long userId, Long memberId) {
        return memberStaffService.getMemberInfoWithStaff(shId, userId, memberId);
    }

    /**
     * 根据职务统计会费缴纳
     *
     * @return
     */
    @Override
    public List<MemberShipJobStatDto> statMemberFeeByJob(Integer shId, Integer branchId, String year, Integer jobId) {
        return memberFeeService.statMemberFeeByJob(shId, branchId, year, jobId);
    }

    @Override
    public List<MemberListItem> findNeedSyncEs(Integer shId, Integer memberType) {
        return memberSyncService.findNeedSyncEs(shId, memberType);
    }

    @Override
    public void updateEsSync(Integer shId, List<Long> ids) {
        memberSyncService.markEsSynced(shId, ids);
    }

    @Override
    public List<FormFieldBo> getMemberFields(Integer shId, Integer memberType) {
        List<PageFieldBo> memberPageFields = formService.getMemberPageFields(shId, memberType);
        return memberPageFields.stream().flatMap(e -> e.getFields().stream()).collect(Collectors.toList());
    }

    @Override
    public void batchGenerateMemberRegion(Integer shId) {
        memberSyncService.batchGenerateMemberRegion(shId);
    }

    @Override
    public List<SearchResultVO> searchEs(Integer shId, String keyword) {
        return memberSearchService.searchEs(shId, keyword);
    }

    @Override
    public List<XhyMember> getByBranchId(Integer shId, Integer branchId) {
        return memberQueryService.getByBranchId(shId, branchId);
    }

    /**
     * 根据单位名称集合 获取会员信息
     */
    @Override
    public Map<String, MemberListItem> getMemberMapByCompanyNames(Integer shId, List<String> companyNames) {
        return memberSearchService.getMemberMapByCompanyNames(shId, companyNames);
    }

    /**
     * 根据用户手机号集合 获取会员信息
     */
    @Override
    public Map<String, MemberListItem> getMemberMapByUserMobiles(Integer shId, List<String> mobiles) {
        return memberSearchService.getMemberMapByUserMobiles(shId, mobiles);
    }

    @Override
    public void deleteByIds(List<Long> deleteMemberIds) {
        memberWriteService.deleteByIds(deleteMemberIds);
    }

    @Override
    public List<XhyUser> searchMemberUser(Integer shId, String keyword) {
        return memberSearchService.searchMemberUser(shId, keyword);
    }

    @Override
    public List<XhyUser> getCertReceiverList(Long companyId, Integer shId) {
        XhyCompany company = companyQueryService.findByIdAndShId(companyId, shId);
        if (company == null) {
            throw new NoAuthorityException();
        }
        XhyMember member = getByCompanyId(companyId);
        if (member == null) {
            return null;
        }
        List<XhyUser> userList = memberUserService.getByMemberIdAndUserType(member.getId(), null);
        if (company.getAdminId() > 0) {
            Set<Long> userIds = userList.stream().map(XhyUser::getId).collect(Collectors.toSet());
            //管理员在user列表直接返回
            if (userIds.contains(company.getAdminId())) {
                return userList;
            }
            XhyUser user = userService.getById(company.getAdminId());
            if (user != null) {
                userList.add(user);
            }
        }
        return userList;
    }

    @Override
    public void updatePrincipal(Integer shId, Long userId, Long memberId) {
        Long companyId = 0L;
        if (memberId != null && memberId > 0) {
            XhyMember member = getMemberById(memberId);
            companyId = member.getCompanyId();
        }
        tokenUtils.updatePrincipal(userId, memberId, companyId);
    }
}
