package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.shy.db.entity.*;
import com.shy.common.enums.EmployeeResourceEnum;
import com.shy.db.enums.RoleLevelEnum;
import com.shy.db.service.*;
import org.springframework.stereotype.Service;
import com.shy.db.service.MemberUserService;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserPermissionServiceImpl implements UserPermissionService {

    private final MemberUserService memberUserService;

    private final XhyCompanyEmployeePermissionService companyEmployeePermissionService;

    private final ExpertService expertService;

    private final JobService jobService;

    public UserPermissionServiceImpl(MemberUserService memberUserService,
                                     XhyCompanyEmployeePermissionService companyEmployeePermissionService,
                                     ExpertService expertService,
                                     JobService jobService) {
        this.companyEmployeePermissionService = companyEmployeePermissionService;
        this.memberUserService = memberUserService;
        this.expertService = expertService;
        this.jobService = jobService;
    }

    @Override
    public Integer getRoleCodeByResourceId(Integer shId, Long userId, Integer resourceId) {
        if (userId == null || userId == 0L) {
            return RoleLevelEnum.VISITOR.getRoleCode();
        }
        XhyUser user = memberUserService.getByIdWithMemberInfo(userId);
        if (user == null || user.getDeleted() == null || user.getDeleted()) {
            return RoleLevelEnum.VISITOR.getRoleCode();
        }
        if (!user.getShId().equals(shId)) {
            return RoleLevelEnum.VISITOR.getRoleCode();
        }

        //先取会员的权限
        if (CollUtil.isNotEmpty(user.getMemberInfos())) {
            List<Integer> jobIds = user.getMemberInfos().stream().map(XhyMember::getJobId).collect(Collectors.toList());
            TKJob maxJob = jobService.getMaxJob(jobIds);
            if (maxJob != null) {
                return maxJob.getRoleCode();
            }
        }

        //再取任职的权限
        if (CollUtil.isNotEmpty(user.getOffers())) {
            List<Integer> jobIds = user.getOffers().stream()
                    .map(XhyMemberOffer::getJobId).collect(Collectors.toList());
            TKJob maxJob = jobService.getMaxJob(jobIds);
            if (maxJob != null) {
                return maxJob.getRoleCode();
            }
        }

        //再取单位的权限
        Integer roleCode = RoleLevelEnum.GUEST.getRoleCode();
        // 有单位 返回会员单位的角色
        if (user.getCompanyId() != null && user.getCompanyId() != 0L) {
            roleCode = companyEmployeePermissionService.getRoleCodeByResourceId(userId, resourceId);
        }

        // 到这里如果还是访客的角色 并且当前是文件库的资源 则去寻找专家身份 =》 role 则变成 会员
        if (Objects.equals(roleCode, RoleLevelEnum.GUEST.getRoleCode())
                && Objects.equals(resourceId, EmployeeResourceEnum.SPECIAL_FILE_ACCESS.getResourceId())) {
            ZpExpertInfo expertInfo = expertService.getByUserId(userId);
            roleCode = (expertInfo == null ? RoleLevelEnum.GUEST.getRoleCode() : RoleLevelEnum.MEMBER.getRoleCode());
        }

        return roleCode;
    }

}
