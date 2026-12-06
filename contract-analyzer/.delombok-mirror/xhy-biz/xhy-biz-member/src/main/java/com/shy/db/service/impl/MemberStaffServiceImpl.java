package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.process.ProcessUserBo;
import com.shy.common.vo.MemberListItem;
import com.shy.db.bo.JobNameFormatUtil;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyUser;
import com.shy.db.entity.ZpLogin;
import com.shy.db.enums.UserTypeEnum;
import com.shy.db.process.pipeline.ProcessApplicationService;
import com.shy.db.service.*;
import com.shy.db.vo.MemberWithUserVo;
import com.shy.db.vo.StaffVo;
import com.shy.db.vo.UserManageVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class MemberStaffServiceImpl implements MemberStaffService {

    @Autowired
    private MemberQueryService memberQueryService;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private LoginService loginService;
    @Autowired
    private CompanyQueryService companyQueryService;
    @Autowired
    private UserService userService;
    @Autowired
    private ProcessApplicationService processApplicationService;
    @Autowired
    private MemberBranchQueryService memberBranchQueryService;

    @Override
    public Map<String, Object> getSettleUserList(Integer shId, Integer branchId, Integer page, Integer limit,
                                                 String keyword, String field) {
        PageHelper.startPage(page, limit);
        List<MemberWithUserVo> members = memberQueryService.getSettleUserList(shId, branchId, keyword, field);
        if (members.isEmpty()) {
            return null;
        }
        List<Long> memberIds = members.stream().map(MemberWithUserVo::getMemberId).collect(Collectors.toList());
        List<Long> userIds = members.stream().map(MemberWithUserVo::getUserId).collect(Collectors.toList());
        List<XhyUser> userList = memberUserService.getByMemberIds(memberIds, UserTypeEnum.CONTACT_PERSON.getUserType());
        Map<Long, List<XhyUser>> userMap = userList.stream().collect(Collectors.groupingBy(XhyUser::getMemberId));
        Map<Long, ZpLogin> loginMap = loginService.getByUserIds(shId, userIds);
        members.forEach(e -> {
            e.setUsers(userMap.get(e.getMemberId()));
            e.setLogin(loginMap.containsKey(e.getUserId()));
        });
        Map<String, Object> map = new HashMap<>(2);
        map.put("list", members);
        map.put("count", ((int) PageInfo.of(members).getTotal()));
        return map;
    }

    @Override
    public Map<String, Object> staffList(Integer shId, Long companyId, String keyword, Integer pageNum, Integer pageSize) {
        if (companyQueryService.findById(companyId) == null) {
            return new HashMap<>(0);
        }
        PageHelper.startPage(pageNum, pageSize);
        List<XhyUser> users = userService.getCompanyUser(shId, companyId, keyword);
        if (users.isEmpty()) {
            return null;
        }
        List<UserManageVo> userManageVoList = users.stream().map(e -> {
            UserManageVo userManageVo = new UserManageVo();
            BeanUtils.copyProperties(e, userManageVo);
            userManageVo.setCompanyId(companyId);
            userManageVo.setUserId(e.getId());
            return userManageVo;
        }).collect(Collectors.toList());
        memberUserService.buildPersonalIdentity(userManageVoList, shId, true);
        Map<String, Object> map = new HashMap<>(2);
        map.put("list", userManageVoList);
        map.put("total", ((int) PageInfo.of(users).getTotal()));
        return map;
    }

    @Override
    public Map<String, Object> personalMembers(Integer shId, Long companyId, String keyword, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        List<StaffVo> staffVoList = memberQueryService.getPersonalMembersByCompanyId(shId, companyId, keyword);
        if (CollUtil.isNotEmpty(staffVoList)) {
            // 任职信息按当前页会员 ID 批量补齐，避免列表渲染时循环查库。
            List<Long> memberIds = staffVoList.stream().map(StaffVo::getMemberId).filter(Objects::nonNull).collect(Collectors.toList());
            Map<Long, List<MemberListItem>> offerMap = getOfferByLinkIds(shId, memberIds);
            staffVoList.forEach(e -> e.setOffers(offerMap.getOrDefault(e.getMemberId(), Collections.emptyList())));
        }
        Map<String, Object> map = new HashMap<>();
        map.put("list", staffVoList);
        map.put("total", ((int) PageInfo.of(staffVoList).getTotal()));
        return map;
    }

    @Override
    public Map<String, Object> staffListWithApplyInfo(Integer shId, Long companyId, String keyword, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        List<StaffVo> staffVoList = memberQueryService.getStaffListWithApplyInfo(shId, companyId, keyword);
        List<Long> processIds = staffVoList.stream().map(StaffVo::getProcessId).filter(Objects::nonNull).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(processIds)) {
            Map<Long, ProcessUserBo> processUserBoMap = processApplicationService.getCurOperateUserInfoBatch(shId, processIds);
            staffVoList.forEach(e -> {
                if (e.getProcessId() != null) {
                    e.setProcessUserBo(processUserBoMap.get(e.getProcessId()));
                }
            });
        }
        staffVoList.forEach(e -> e.setJobName(UserTypeEnum.getDescByUserType(e.getUserType())));
        Map<String, Object> map = new HashMap<>();
        map.put("list", staffVoList);
        map.put("total", ((int) PageInfo.of(staffVoList).getTotal()));
        return map;
    }

    @Override
    public Map<String, Object> getOfferListByLinkId(Long memberId, Integer page, Integer size, Integer shId) {
        XhyMember member = memberQueryService.getByIdAndShId(memberId, shId);
        if (member == null || member.getMemberType() == 1) {
            return null;
        }
        PageHelper.startPage(page, size);
        List<MemberListItem> memberOffers = memberQueryService.getMemberOffers(member.getShId(), memberId);
        JobNameFormatUtil.fillOfferInfoWithBranch(memberOffers,
                memberBranchQueryService.getBranchMap(member.getShId(), true));
        Map<String, Object> map = new HashMap<>();
        map.put("list", memberOffers);
        map.put("total", ((int) PageInfo.of(memberOffers).getTotal()));
        return map;
    }

    @Override
    public Map<Long, List<MemberListItem>> getOfferByLinkIds(Integer shId, List<Long> memberIds) {
        List<MemberListItem> offerInfos = memberQueryService.getMemberOffersByMemberIds(shId, memberIds);
        JobNameFormatUtil.fillOfferInfoWithBranch(offerInfos, memberBranchQueryService.getBranchMap(shId, true));
        return offerInfos.stream()
                .collect(Collectors.groupingBy(MemberListItem::getLinkId));
    }

    @Override
    public XhyMember getMemberInfoWithStaff(Integer shId, Long userId, Long memberId) {
        if (memberId != null && memberId > 0) {
            return memberQueryService.getMemberById(memberId);
        }
        XhyUser user = userService.getById(userId);
        if (user.getCompanyId() == null || user.getCompanyId() == 0) {
            return null;
        }
        return memberQueryService.getByCompanyId(user.getCompanyId());
    }
}
