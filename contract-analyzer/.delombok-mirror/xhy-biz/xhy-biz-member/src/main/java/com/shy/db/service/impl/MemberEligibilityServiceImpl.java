package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.common.enums.ResourceEnum;
import com.shy.common.util.CommonUtil;
import com.shy.db.dao.XhyMemberMapper;
import com.shy.db.entity.*;
import com.shy.common.enums.EmployeeResourceEnum;
import com.shy.db.enums.RoleLevelEnum;
import com.shy.db.service.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.shy.db.service.MemberUserService;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class MemberEligibilityServiceImpl implements MemberEligibilityService {

    @Autowired
    private UserService userService;
    @Autowired
    private MemberUserService MemberUserService;
    @Autowired
    private ExpertQueryService expertQueryService;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private MemberQueryService memberQueryService;
    @Autowired
    private MemberCompanyQueryService companyQueryService;
    @Autowired
    private XhyCompanyEmployeePermissionService companyEmployeePermissionService;
    @Autowired
    private XhyMemberMapper memberMapper;

    @Override
    public boolean canPayCompanyMemberFee(Integer shId, XhyUser user, XhyMember companyMember, boolean companyAuthorized) {
        if (user == null || companyMember == null || !Objects.equals(shId, user.getShId())
                || !Objects.equals(shId, companyMember.getShId()) || !Boolean.FALSE.equals(companyMember.getDeleted())) {
            return false;
        }
        if (companyAuthorized) {
            return true;
        }
        XhyCompanyEmployeePermission permission = companyEmployeePermissionService.getPermissionConfig(
                shId, Boolean.TRUE.equals(user.getAuthStatus()));
        if (permission == null || !Boolean.FALSE.equals(permission.getAllowCompanyMemberFeePayment())) {
            return true;
        }
        // 其他单位的代表/联络人身份只能保留入口，不能授权当前工作单位的默认代缴。
        if (user.getMemberInfos().stream().anyMatch(member -> Objects.equals(shId, member.getShId())
                && Boolean.FALSE.equals(member.getDeleted()) && Integer.valueOf(2).equals(member.getMemberType())
                && Objects.equals(companyMember.getId(), member.getId()))) {
            return true;
        }
        // 已解析的管理单位可能只是多个管理单位之一，按目标单位核对管理员，不能取第一条关系代替。
        XhyCompany company = companyQueryService.findById(companyMember.getCompanyId());
        return company != null && Objects.equals(shId, company.getShId()) && Boolean.FALSE.equals(company.getDeleted())
                && Objects.equals(user.getId(), company.getAdminId());
    }

    @Override
    public boolean canShowMemberFeeEntry(Integer shId, XhyUser user, boolean hasAuthorizedFeeIdentity) {
        if (user == null || !Objects.equals(shId, user.getShId()) || Boolean.TRUE.equals(user.getDeleted())
                || hasAuthorizedFeeIdentity || user.getCompanyId() == null || user.getCompanyId() <= 0) {
            return true;
        }
        // 会籍列表也包含联络人：本人个人会籍必须核对代表人，单位代表/联络人保留原缴费入口。
        // 欠费或过期不影响续费资格，不能使用“当前未过期会员”字段判定。
        if (user.getMemberInfos().stream().anyMatch(member -> Objects.equals(shId, member.getShId())
                && Boolean.FALSE.equals(member.getDeleted())
                && (Integer.valueOf(2).equals(member.getMemberType())
                || (Integer.valueOf(1).equals(member.getMemberType())
                && Objects.equals(user.getId(), member.getUserId()))))) {
            return true;
        }
        XhyCompanyEmployeePermission permission = companyEmployeePermissionService.getPermissionConfig(
                shId, Boolean.TRUE.equals(user.getAuthStatus()));
        if (permission == null || !Boolean.FALSE.equals(permission.getAllowCompanyMemberFeePayment())) {
            return true;
        }
        return memberQueryService.getByCompanyId(shId, user.getCompanyId()).stream()
                .noneMatch(member -> Integer.valueOf(2).equals(member.getMemberType()));
    }

    @Override
    public boolean getIsMember(Long userId, boolean judgePrice) {
        XhyUser user = MemberUserService.getByIdWithMemberInfo(userId);
        if (CollUtil.isEmpty(user.getMemberInfos()) && CollUtil.isNotEmpty(user.getOffers())) {
            return offerLinkedMemberExpired(user.getOffers(), judgePrice);
        }
        ZpExpertInfo expertInfo = expertQueryService.getExpertMapByUserIds(Collections.singletonList(userId)).get(userId);
        if (expertInfo != null) {
            return true;
        }
        if (user.getMemberInfos().isEmpty()) {
            return getIsMemberByCompanyName(user.getShId(), user.getCompanyName(), user.getId());
        }
        return memberQueryService.memberNotExpired(user.getMemberInfos())
                || getIsMemberByCompanyName(user.getShId(), user.getCompanyName(), user.getId());
    }

    @Override
    public boolean getIsMember(UserFormDto userFormDto) {
        XhyUser user = MemberUserService.getByIdWithMemberInfo(userFormDto.getUserId());
        if (CollUtil.isEmpty(user.getMemberInfos()) && CollUtil.isNotEmpty(user.getOffers())) {
            return offerLinkedMemberExpired(user.getOffers(), true);
        }
        ZpExpertInfo expertInfo = expertQueryService.getExpertMapByUserIds(
                Collections.singletonList(userFormDto.getUserId())).get(userFormDto.getUserId());
        if (expertInfo != null) {
            return true;
        }
        if (user.getMemberInfos().isEmpty()) {
            return getIsMemberByCompanyName(user.getShId(), userFormDto.getCompanyName(), user.getId());
        }
        return memberQueryService.memberNotExpired(user.getMemberInfos())
                || getIsMemberByCompanyName(user.getShId(), userFormDto.getCompanyName(), user.getId());
    }

    @Override
    public Map<Long, Boolean> getIsMember(Integer shId, List<UserFormDto> userFormDtos) {
        Map<Long, Boolean> result = new HashMap<>();
        List<Long> userIds = userFormDtos.stream().map(UserFormDto::getUserId).distinct().collect(Collectors.toList());

        Map<Long, ZpExpertInfo> expertMap = expertQueryService.getExpertMapByUserIds(userIds);
        expertMap.keySet().forEach(e -> result.put(e, true));

        userIds = userIds.stream().filter(e -> !result.containsKey(e)).collect(Collectors.toList());

        if (CollUtil.isNotEmpty(userIds)) {
            Map<Long, List<XhyMember>> userMap = memberUserService.getMemberInfoByUserIds(userIds);
            userMap.keySet().forEach(e -> {
                if (userMap.containsKey(e) && memberQueryService.memberNotExpired(userMap.get(e))) {
                    result.put(e, true);
                }
            });

            userIds = userIds.stream().filter(e -> !result.containsKey(e) || !result.get(e)).collect(Collectors.toList());

            if (CollUtil.isNotEmpty(userIds)) {
                List<Long> finalUserIds = userIds;
                List<UserFormDto> dtoList = userFormDtos.stream()
                        .filter(e -> CommonUtil.isNotBlank(e.getCompanyName()) && finalUserIds.contains(e.getUserId()))
                        .collect(Collectors.toList());
                List<String> companyNames = dtoList.stream().map(UserFormDto::getCompanyName).distinct().collect(Collectors.toList());
                Map<String, XhyMember> companyNameMap = getIsMemberByCompanyNames(shId, companyNames);
                dtoList.forEach(e -> result.put(e.getUserId(), companyNameMap.get(e.getCompanyName()) != null));
            }
        }

        return result;
    }

    @Override
    public boolean getIsMemberByCompanyName(Integer shId, String companyName, Long userId) {
        //先判断单位员工认证的状态
        XhyUser user = userService.getById(userId);
        if(user == null || user.getAuthStatus() == null){
            return false;
        }
        Boolean hasAuthority = companyEmployeePermissionService.hasEmployeeResourceAuth(shId,
                user.getAuthStatus(), EmployeeResourceEnum.ENJOY_MEMBER_PRICE.getResourceId());
        if (!hasAuthority) {
            return false;
        }
        if (StringUtils.isBlank(companyName)) {
            return false;
        }
        XhyCompany company = companyQueryService.getExistCompanyMemberByCompanyName(shId, companyName);
        if (company == null) {
            return false;
        }
        List<XhyMember> members = memberQueryService.getByCompanyIds(shId, null, Collections.singletonList(company.getId()));
        return memberQueryService.memberNotExpired(members);
    }

    @Override
    public Map<String, XhyMember> getIsMemberByCompanyNames(Integer shId, List<String> companyNames) {
        companyNames = companyNames.stream().distinct().collect(Collectors.toList());
        Map<String, XhyMember> result = new HashMap<>();

        if (CollUtil.isEmpty(companyNames)) {
            return result;
        }

        Boolean hasAuthority = companyEmployeePermissionService.hasEmployeeResourceAuth(shId,
                false, EmployeeResourceEnum.ENJOY_MEMBER_PRICE.getResourceId());
        if (!hasAuthority) {
            return result;
        }

        List<XhyCompany> companys = companyQueryService.getExistCompanyMemberByCompanyNames(shId, companyNames);
        if (CollUtil.isEmpty(companys)) {
            return result;
        }

        Map<String, Long> companyMap = companys.stream()
                .collect(Collectors.toMap(XhyCompany::getCompanyName, XhyCompany::getId, (a, b) -> a));
        List<Long> memberIds = companys.stream().map(XhyCompany::getMemberId).collect(Collectors.toList());
        List<XhyMember> members = memberQueryService.getByIds(memberIds);
        Map<Long, XhyMember> companyMemberMap = members.stream()
                .collect(Collectors.toMap(XhyMember::getCompanyId, e -> e, (a, b) -> a));
        companyNames.forEach(e -> {
            if (companyMap.containsKey(e)) {
                XhyMember member = companyMemberMap.get(companyMap.get(e));
                if (member != null && memberQueryService.isNotExpired(member.toBo())) {
                    result.put(e, member);
                }
            }
        });
        return result;
    }

    @Override
    public Boolean checkMobileIsMember(Integer shId, String mobile) {
        XhyUser user = MemberUserService.getOneByMobile(shId, mobile);
        if (user == null) {
            return false;
        }
        if (CollUtil.isNotEmpty(user.getMemberInfos())) {
            return true;
        }
        return companyEmployeePermissionService.getRoleCodeByResourceId(user.getShId(), user.getCompanyId(),
                user.getAuthStatus(), ResourceEnum.MEMBER.getResourceId()) < RoleLevelEnum.GUEST.getRoleCode();
    }

    @Override
    public Boolean checkUserInMembers(Long userId, List<Long> memberIds) {
        int count = memberMapper.checkUserInMembers(userId, memberIds);
        if (count > 0) {
            return true;
        }
        List<XhyMember> memberList = memberQueryService.getByIds(memberIds);
        XhyMember member = memberList.stream().filter(e -> Objects.equals(userId, e.getUserId()))
                .findAny().orElse(null);
        if (member != null) {
            return true;
        }
        XhyUser user = userService.getById(userId);
        Integer roleCode = companyEmployeePermissionService.getRoleCodeByResourceId(user.getShId(), user.getCompanyId(),
                user.getAuthStatus(), ResourceEnum.MEMBER.getResourceId());
        if (roleCode > RoleLevelEnum.MEMBER.getRoleCode()) {
            return false;
        }
        member = memberQueryService.getByCompanyId(user.getCompanyId());
        return memberIds.contains(member.getId());
    }

    @Override
    public XhyMember checkCompanyIsMember(Integer shId, String companyName, Boolean checkExpired) {
        return memberMapper.checkCompanyIsMember(shId, companyName, checkExpired);
    }

    @Override
    public Boolean checkUserIdIsMember(Integer shId, Long userId) {
        List<XhyMember> memberList = memberUserService.getMemberInfoByUserId(userId, null);
        if (CollUtil.isNotEmpty(memberList)) {
            return true;
        }
        XhyUser user = userService.getById(userId);
        return companyEmployeePermissionService.getRoleCodeByResourceId(user.getShId(), user.getCompanyId(),
                user.getAuthStatus(), ResourceEnum.MEMBER.getResourceId()) < RoleLevelEnum.GUEST.getRoleCode();
    }

    @Override
    public Boolean checkUserIdIsCompanyMember(Integer shId, Long userId) {
        List<XhyMember> memberList = memberUserService.getMemberInfoByUserId(userId, null);
        XhyMember member = memberList.stream().filter(e -> e.getMemberType() == 2).findAny().orElse(null);
        if (member != null) {
            return true;
        }
        XhyCompany company = companyQueryService.getByAdminId(shId, userId);
        if (company != null) {
            return memberQueryService.getByCompanyId(company.getId()) != null;
        }
        return false;
    }

    private boolean offerLinkedMemberExpired(List<XhyMemberOffer> offerInfos, boolean judgePrice) {
        List<Long> memberIds = offerInfos.stream().map(XhyMemberOffer::getMemberId)
                .distinct().filter(e -> e > 0).collect(Collectors.toList());
        if (CollUtil.isEmpty(memberIds)) {
            return !judgePrice;
        }
        List<XhyMember> memberList = memberQueryService.getByMemberIds(memberIds);
        return memberQueryService.memberNotExpired(memberList);
    }
}
