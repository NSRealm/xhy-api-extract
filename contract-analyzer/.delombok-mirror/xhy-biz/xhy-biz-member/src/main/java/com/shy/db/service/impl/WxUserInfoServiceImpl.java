package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.google.common.collect.Lists;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.bizForm.CompanyFormDto;
import com.shy.common.dto.bizForm.MemberFormDto;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.common.util.RegionCache;
import com.shy.db.bo.JobNameFormatUtil;
import com.shy.db.bo.MemberCertBo;
import com.shy.db.entity.*;
import com.shy.common.enums.EmployeeResourceEnum;
import com.shy.db.enums.MemberTypeEnum;
import com.shy.db.enums.RoleLevelEnum;
import com.shy.db.service.*;
import com.shy.db.vo.ZpCompanyForMemberCard;
import com.shy.db.vo.ZpMyJobList;
import com.shy.common.entity.RegionInfo;
import org.apache.commons.lang3.StringUtils;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.shy.db.service.MemberUserService;
import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/11/16
 */
@Service
public class WxUserInfoServiceImpl implements WxUserInfoService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(WxUserInfoServiceImpl.class);
    @Autowired
    private MemberService memberService;
    @Autowired
    private MemberRoleService memberRoleService;
    @Autowired
    private MemberUserService MemberUserService;
    @Autowired
    private UserService userService;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private CompanyService companyService;
    @Autowired
    private ChamberConfigService chamberConfigService;
    @Autowired
    private RegionService regionService;
    @Autowired
    private UserIndustryService userIndustryService;
    @Autowired
    private UserWxAcodeService userWxAcodeService;
    @Autowired
    private MemberCertService memberCertService;
    @Autowired
    private XhyCompanyEmployeePermissionService companyEmployeePermissionService;
    @Resource
    private DynamicFieldShowService dynamicFieldShowService;
    @Autowired
    private FormService formService;
    @Autowired
    private ExpertService expertService;
    @Autowired
    private JobService jobService;
    @Autowired
    private ChamberBranchService chamberBranchService;

    /**
     * 获取个人名片信息
     * 身份标签 jobName 按优先级从上往下：
     * 1.用户为会员 显示会员职务
     * 2.用户有任职 显示任职职务
     * 3.用户为专家 显示"专家"两个字
     */
    @Override
    public ZpCompanyForMemberCard getUserInfoForMemberCard(Long userId, Integer shId, Long memberId) {
        ZpCompanyForMemberCard memberCardInfo = new ZpCompanyForMemberCard();
        XhyMember member = null;
        Integer userType = null;
        boolean specifiedIdentity = memberId != null && memberId != 0L;
        // 1. 查询用户信息 和会员信息
        XhyUser user = MemberUserService.getByIdWithMemberInfo(userId);
        if (user == null) {
            throw new ValidateException("未找到用户信息！");
        }
        user.setMemberInfos(visibleMembers(user.getMemberInfos(), shId));
        List<XhyMemberOffer> offerInfos = visibleOfferInfos(user.getOffers(), shId);
        // 2. 若用户存在关联的会员身份
        if (!CollUtil.isEmpty(user.getMemberInfos())) {
            Map<Long, XhyMember> memberMap = user.getMemberInfos().stream().collect(Collectors.toMap(XhyMember::getId, e -> e, (a, b) -> a));
            // 指定了memberId
            if (specifiedIdentity && memberMap.containsKey(memberId)) {
                member = memberMap.get(memberId);
            }
            if (member == null && !specifiedIdentity) {
                //未指定 默认设置上第一个会员
                member = user.getMemberInfos().get(0);
            }
        }
        // 3. 非会员 该用户没有会员身份 但是有绑定的单位
        if (member == null && user.getCompanyId() != null && user.getCompanyId() != 0L) {
            Boolean hasAuthority = companyEmployeePermissionService.hasEmployeeResourceAuth(user.getShId(), user.getAuthStatus(), EmployeeResourceEnum.BUSINESS_CARD_ACCESS.getResourceId());
            if (hasAuthority) {
                // 员工有名片权限就查询对应会员单位的会员信息
                member = getVisibleCompanyMember(shId, user.getCompanyId());
                // 单位员工
                userType = 4;
            }
        }
        // 4. 根据会员确认身份类型
        if (member != null && userType == null) {
            //查询负责人 映射 没找到就设置成 联系人
            userType = !Objects.equals(userId, member.getUserId()) ? 3 : 1;
        }
        memberCardInfo.setUserType(userType);
        // 5. 构造响应数据
        BeanUtils.copyProperties(user, memberCardInfo);
        String code = userWxAcodeService.getUserWxacode(shId, userId);
        memberCardInfo.setUserWxacode(code);
        //获取动态字段
        Long visibleMemberId = getVisibleMemberId(member, memberId, specifiedIdentity);
        List<FormFieldBo> dynamicFields = dynamicFieldShowService.searchDynamicField(shId, user.getId(), 1, visibleMemberId);
        memberCardInfo.setDynamicFields(dynamicFields);
        //获取个人名片关联证书
        List<MemberCertBo> memberCerts = MemberCertBo.fromList(memberCertService.getMemberCardPersonalCert(shId, userId));
        memberCardInfo.setMemberCerts(memberCerts);
        //获取单位名称
        if (user.getCompanyId() != null && user.getCompanyId() > 0L) {
            XhyCompany company = companyService.findById(user.getCompanyId(), false);
            if (company != null && StringUtils.isNotBlank(company.getCompanyName())) {
                memberCardInfo.setCompanyId(company.getId());
                memberCardInfo.setWorkPlace(company.getWorkPlace());
                memberCardInfo.setCompanyName(company.getCompanyName());
            }
        }
        //非会员 尝试取专家信息为身份标签
        if (member == null) {
            ZpExpertInfo expertInfo = expertService.getByUserId(userId);
            if (expertInfo != null) {
                memberCardInfo.setJobName("专家");
            }
        }
        String allOfferJobName = offerInfos.stream().map(XhyMemberOffer::getJobName).map(String::trim).filter(StringUtils::isNotBlank).distinct().collect(Collectors.joining(JobNameFormatUtil.SPLIT));
        memberCardInfo.setOfferJobName(allOfferJobName);
        // 6. 处理会员相关数据
        if (member != null) {
            BeanUtils.copyProperties(member, memberCardInfo);
            memberCardInfo.setMemberId(member.getId());
            //职务
            List<ZpMyJobList> jobList = memberService.selectJobList(member.getId(), shId);
            memberCardInfo.setJoblist(jobList);
            //身份标签
            String jobName = jobService.dealExternalJobName(member.getId());
            memberCardInfo.setJobName(JobNameFormatUtil.reviseJobName(jobName, 1));
            memberCardInfo.setMemberJobName(JobNameFormatUtil.reviseJobName(jobName, 1));
            //单位 如与个人信息的单位不一致 以会员信息的单位为准
            XhyCompany company = companyService.findById(member.getCompanyId(), true);
            if (null == company || company.getDeleted()) {
                memberCardInfo.setCompanyId(0L);
            } else {
                memberCardInfo.setCompanyId(company.getId());
                memberCardInfo.setWorkPlace(company.getWorkPlace());
                memberCardInfo.setCompanyName(company.getCompanyName());
            }
            // 名片动态表单中的职务字段（jobId）对外展示与顶部身份职务一致
            jobService.dealExternalJobNameForm(Collections.singletonList(memberCardInfo));
        }
        memberCardInfo.setUserId(user.getId());
        long mcId = getMcId(member);
        memberCardInfo.setMcId(mcId);
        return memberCardInfo;
    }

    private long getMcId(XhyMember member) {
        if (member == null) {
            return 0;
        }
        long mcId = member.getMemberType().equals(MemberTypeEnum.PERSONAL.getMemberType()) ? member.getMcId() : 0;
        if (mcId > 0) {
            ZpMemberCert memberCert = memberCertService.getMemberCertByMcId(mcId);
            if (memberCert != null && memberCert.getAwardStatus() == 1 && memberCert.getAuditStatus() == 1 && !Boolean.TRUE.equals(memberCert.getDeleted())) {
                mcId = memberCert.getId();
            } else {
                mcId = 0;
            }
        }
        return mcId;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateMemberCard(UserFormDto user, CompanyFormDto company, MemberFormDto memberFormDto, Integer shId) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        if (company.getCompanyId() > 0) {
            XhyCompany exist = companyService.findById(company.getCompanyId(), false);
            company.setCompanyName(exist.getCompanyName());
            company.setWorkPlace(null);
            XhyCompany xhyCompany = new XhyCompany();
            BeanUtils.copyProperties(company, xhyCompany);
            xhyCompany.setId(company.getCompanyId());
            companyService.update(xhyCompany);
            XhyFormAnswer formAnswer = new XhyFormAnswer();
            formAnswer.setShId(shId);
            formAnswer.setRecordId(xhyCompany.getId());
            formAnswer.setFormId(formConfig.getCompanyPool());
            formAnswer.setAnswer(company.assembleAnswerMap());
            formService.saveUserFieldAnswer(formAnswer);
        }
        if (memberFormDto.getMemberId() > 0) {
            memberService.updateWithFields(shId, memberFormDto);
        }
        user.setNativeCode(null);
        XhyUser xhyUser = new XhyUser();
        BeanUtils.copyProperties(user, xhyUser);
        xhyUser.setId(user.getUserId());
        userService.checkMobileWithId(shId, user.getMobile(), user.getUserId());
        userService.updateById(xhyUser);
        XhyFormAnswer formAnswer = new XhyFormAnswer();
        formAnswer.setShId(shId);
        formAnswer.setRecordId(user.getUserId());
        formAnswer.setFormId(formConfig.getUserPool());
        formAnswer.setAnswer(user.assembleAnswerMap());
        formService.saveUserFieldAnswer(formAnswer);
        return 1;
    }

    @Override
    public List<RegionInfo> getRegionList(Integer shId, Integer branchId, boolean console) {
        XhyPhoneListConfig config = chamberConfigService.getPhotoListConfig(shId);
        if (config == null) {
            return null;
        }
        if (config.getRegionLevel() == null) {
            config.setRegionLevel((byte) 1);
        }
        if (config.getRegionLevel() == 3) {
            // 省份 返回省份列表
            return getProvinceList(shId, branchId);
        }
        if (StringUtils.isBlank(config.getRegionCode())) {
            return Lists.newArrayList();
        } else {
            int regionId = Integer.parseInt(config.getRegionCode());
            String codeLike = RegionCache.getDistrictsByCodeLike(regionId);
            if (config.getRegionLevel() == 1) {
                // 地级市 返回某个省下面的城市列表
                return regionService.getCitiesForRegion(shId, branchId, codeLike);
            } else {
                // 县市区 返回某个城市下面的区列表
                return regionService.getDistrictsForRegion(shId, branchId, codeLike);
            }
        }
    }

    @Override
    public List<RegionInfo> getNativeList(Integer shId, Integer branchId, boolean console) {
        XhyPhoneListConfig config = chamberConfigService.getPhotoListConfig(shId);
        if (config == null) {
            return null;
        }
        if (config.getNativeLevel() == null) {
            config.setNativeLevel((byte) 1);
        }
        if (config.getNativeLevel() == 3) {
            List<Integer> notShownJobIds = jobService.filterNotDisplayMember(shId, branchId);
            return regionService.getNativeProvinces(shId, branchId, notShownJobIds);
        } else {
            if (StringUtils.isBlank(config.getNativeCode())) {
                return Lists.newArrayList();
            } else {
                int regionId = Integer.parseInt(config.getNativeCode());
                String codeLike = RegionCache.getDistrictsByCodeLike(regionId);
                if (config.getNativeLevel() == 1) {
                    return regionService.getCities(shId, branchId, codeLike);
                } else {
                    return regionService.getDistricts(shId, branchId, codeLike);
                }
            }
        }
    }

    @Override
    public Map<String, Map<Integer, String>> getAllRegion() {
        return regionService.getWxRegions();
    }

    @Override
    public List<RegionInfo> getSubRegionList(Integer shId, Integer branchId, Integer regionCode) {
        String codeLike = RegionCache.getDistrictsByCodeLike(regionCode);
        return regionService.getDistricts(shId, branchId, codeLike);
    }

    @Override
    public List<RegionInfo> companyRegions(Integer shId, Boolean needPerson) {
        List<String> regionCodes = companyService.getRegionCodes(shId, needPerson);
        if (regionCodes.isEmpty()) {
            return new ArrayList<>();
        }
        return regionService.getRegionListByCode(regionCodes);
    }

    @Override
    public Map<String, Object> getCompanyCardInfo(Integer shId, Long memberId) {
        XhyMember member = memberService.getMemberById(memberId);
        if (!isVisibleMember(member, shId)) {
            throw new ValidateException("未找到会员信息！");
        }
        return getCompanyCardByMember(shId, member);
    }

    @Override
    public Map<String, Object> getCompanyCardByUser(Integer shId, Long userId) {
        XhyUser user = userService.getById(userId);
        if (user == null) {
            throw new ValidateException("未找到个人信息！");
        }
        return getCompanyCardByCompanyId(shId, user.getCompanyId());
    }

    @Override
    public Map<String, Object> getCompanyCardByCompanyId(Integer shId, Long companyId) {
        XhyCompany company = companyService.findById(companyId, true);
        if (company == null || !isVisibleCompany(shId, companyId)) {
            throw new ValidateException("未找到单位信息！");
        }
        XhyMember member = getVisibleCompanyMember(shId, companyId);
        return buildCompanyCardInfo(shId, member, company);
    }

    private Map<String, Object> getCompanyCardByMember(Integer shId, XhyMember member) {
        if (member.getCompanyId() == null || member.getCompanyId() == 0) {
            throw new ValidateException("未找到单位信息！");
        }
        XhyCompany company = companyService.findById(member.getCompanyId(), true);
        if (company == null || !isVisibleCompany(shId, member.getCompanyId())) {
            throw new ValidateException("未找到单位信息！");
        }
        return buildCompanyCardInfo(shId, member, company);
    }

    private Map<String, Object> buildCompanyCardInfo(Integer shId, XhyMember member, XhyCompany company) {
        Map<String, Object> map = new HashMap<>(4);
        List<XhyUser> userList = null;
        Integer roleCode = RoleLevelEnum.GUEST.getRoleCode();
        if (member != null) {
            String jobName = JobNameFormatUtil.reviseJobName(member.getJobName(), 2);
            member.setJobName(jobName);
            userList = memberUserService.getByMemberIdAndUserType(member.getId(), null);
            // 设置联系人分类名称
            memberUserService.setContactTagName(shId, userList);
            roleCode = memberRoleService.getRoleByMemberId(member.getId(), member.getShId()).getRoleCode();
        }
        // 追加已认证的单位员工
        List<XhyUser> companyEmployeeList = userService.getCompanyEmployeeList(shId, company.getId(), true);
        companyEmployeeList.forEach(e -> e.setUserType(4));
        if (userList != null) {
            // 过滤掉已经有的 会员用户id
            List<Long> filterUserIds = userList.stream().map(XhyUser::getId).collect(Collectors.toList());
            companyEmployeeList.removeIf(e -> filterUserIds.contains(e.getId()));
            userList.addAll(companyEmployeeList);
        } else {
            userList = companyEmployeeList;
        }
        //获取动态字段
        List<FormFieldBo> dynamicFields = dynamicFieldShowService.searchDynamicField(shId, company.getId(), 2, member == null ? null : member.getId());
        //获取单位名片关联证书
        List<MemberCertBo> memberCerts = MemberCertBo.fromList(memberCertService.getMemberCardCompanyCert(shId, company.getId()));
        map.put("memberCerts", memberCerts);
        map.put("company", company);
        map.put("jobName", member == null ? null : jobService.dealExternalJobName(member.getId()));
        map.put("industryTag", userIndustryService.getTagNamesByMemberId(shId, company.getId()));
        map.put("mobilePrivate", 2);
        map.put("dynamicFields", dynamicFields);
        map.put("userList", userList);
        map.put("roleCode", roleCode);
        map.put("mcId", getMcId(member));
        return map;
    }

    private Long getVisibleMemberId(XhyMember member, Long requestMemberId, boolean specifiedIdentity) {
        if (!specifiedIdentity) {
            return requestMemberId;
        }
        return member == null ? null : member.getId();
    }

    private List<XhyMember> visibleMembers(List<XhyMember> members, Integer shId) {
        if (CollUtil.isEmpty(members)) {
            return new ArrayList<>();
        }
        return members.stream().filter(member -> isVisibleMember(member, shId)).collect(Collectors.toList());
    }

    private List<XhyMemberOffer> visibleOfferInfos(List<XhyMemberOffer> offerInfos, Integer shId) {
        return offerInfos.stream().filter(Objects::nonNull).filter(offer -> isVisibleOffer(offer, shId)).collect(Collectors.toList());
    }

    private XhyMember getVisibleCompanyMember(Integer shId, Long companyId) {
        if (companyId == null || companyId == 0L) {
            return null;
        }
        return memberService.getByCompanyId(shId, companyId).stream().filter(member -> Objects.equals(member.getMemberType(), MemberTypeEnum.COMPANY.getMemberType())).filter(member -> isVisibleMember(member, shId)).findFirst().orElse(null);
    }

    private boolean isVisibleCompany(Integer shId, Long companyId) {
        List<XhyMember> allCompanyMembers = memberService.getByCompanyId(shId, companyId);
        if (allCompanyMembers == null || allCompanyMembers.isEmpty()) {
            return true;
        }
        List<XhyMember> companyMembers = allCompanyMembers.stream().filter(member -> Objects.equals(member.getMemberType(), MemberTypeEnum.COMPANY.getMemberType())).collect(Collectors.toList());
        if (companyMembers.isEmpty()) {
            return true;
        }
        return companyMembers.stream().anyMatch(member -> isVisibleMember(member, shId));
    }

    private boolean isVisibleMember(XhyMember member, Integer shId) {
        return member != null && Objects.equals(member.getShId(), shId) && !Boolean.TRUE.equals(member.getDeleted()) && isOnlineBranch(shId, member.getBranchId());
    }

    private boolean isVisibleOffer(XhyMemberOffer offer, Integer shId) {
        return offer != null && Objects.equals(offer.getShId(), shId) && !Boolean.TRUE.equals(offer.getDeleted()) && isOnlineBranch(shId, offer.getBranchId());
    }

    private boolean isOnlineBranch(Integer shId, Integer branchId) {
        if (branchId == null || branchId == 0) {
            return true;
        }
        TkChamberBranch branch = chamberBranchService.getById(branchId);
        return branch != null && Objects.equals(branch.getShId(), shId) && !Objects.equals(branch.getDeleted(), 1) && !Objects.equals(branch.getUpline(), 0);
    }

    @Override
    public List<RegionInfo> getProvinceList(Integer shId, Integer branchId) {
        // 获取其他标签的 省份列表
        XhyPhoneListConfig chamberSetting = chamberConfigService.getPhotoListConfig(shId);
        if (chamberSetting == null) {
            throw new ValidateException("协会数据错误！");
        }
        String regionCode = chamberSetting.getRegionCode();
        //通过jobName过滤出不展示的职务的jobId
        List<Integer> notShownJobIds = jobService.filterNotDisplayMember(shId, branchId);
        if (StringUtils.isBlank(regionCode)) {
            return regionService.getProvinceList(shId, branchId, null, notShownJobIds);
        }
        Integer regionId = Integer.parseInt(regionCode);
        // 地级市 其他里面要放 省份列表 （除开该省）
        if (chamberSetting.getRegionLevel() == 1) {
            return regionService.getProvinceList(shId, branchId, regionId, notShownJobIds);
        }
        // 县市区 其他里面要放 省份列表 （除开省级直辖市的省)
        Map<Integer, Integer> cityMapProvince = new HashMap<>(4);
        cityMapProvince.put(110100, 110000);
        cityMapProvince.put(120100, 120000);
        cityMapProvince.put(310100, 310000);
        cityMapProvince.put(500100, 500000);
        regionId = cityMapProvince.get(regionId);
        return regionService.getProvinceList(shId, branchId, regionId, notShownJobIds);
    }
}
