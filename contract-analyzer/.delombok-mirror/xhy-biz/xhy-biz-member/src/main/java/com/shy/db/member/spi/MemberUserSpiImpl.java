package com.shy.db.member.spi;

import com.shy.common.bo.UserBo;
import com.shy.common.bo.MemberBo;
import com.shy.common.itfc.DisposeJobName;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.XhyMemberMapper;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyUser;
import com.shy.db.service.MemberCompanyService;
import com.shy.db.service.MemberUserQueryService;
import com.shy.db.service.MemberUserService;
import com.shy.db.service.UserService;
import com.shy.db.spi.member.MemberUserSpi;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class MemberUserSpiImpl implements MemberUserSpi {

    @Autowired
    private MemberUserService memberUserService;
    // 用户读（含会籍装配）走只读服务，避免本 SPI 实现反向依赖写侧服务（#4049 环1）
    @Autowired
    private MemberUserQueryService memberUserQueryService;
    @Autowired
    private UserService userService;
    @Autowired
    private MemberCompanyService memberCompanyService;
    // 会员行按 id 直查（mapper-only，与 MemberReadSpiImpl 同口径）：供下方 getCompanyIdByMemberId 用（#4049）
    @Autowired
    private XhyMemberMapper xhyMemberMapper;

    @Override
    public List<Long> getUserIdsByAdminId(Integer shId, Long adminId) {
        // 委托会员域管理员范围查询（原装配层 memberUserService.getUserIdsByAdminId 直调改经 SPI）
        return memberUserService.getUserIdsByAdminId(shId, adminId);
    }

    @Override
    public Map<Long, UserBo> getByIds(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<Long, XhyUser> users = memberUserQueryService.getByIdsWithMemberInfo(userIds);
        if (users.isEmpty()) {
            return Collections.emptyMap();
        }
        return users.values().stream()
                .filter(Objects::nonNull)
                .map(this::toBo)
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(UserBo::getId, dto -> dto, (a, b) -> a, LinkedHashMap::new));
    }

    @Override
    public UserBo getByIdWithMemberInfo(Long userId) {
        if (userId == null) {
            return null;
        }
        XhyUser user = memberUserQueryService.getByIdWithMemberInfo(userId);
        if (user == null) {
            return null;
        }
        UserBo bo = new UserBo();
        BeanUtils.copyProperties(user, bo, "memberInfos");
        List<XhyMember> memberInfos = user.getMemberInfos();
        if (memberInfos != null && !memberInfos.isEmpty()) {
            bo.setMemberInfos(memberInfos.stream().map(XhyMember::toBo).collect(Collectors.toList()));
        } else {
            bo.setMemberInfos(new ArrayList<>(0));
        }
        return bo;
    }

    @Override
    public UserBo getOneByMobile(Integer shId, String mobile) {
        return toBo(memberUserService.getOneByMobile(shId, mobile));
    }

    @Override
    public void disposeJobName(Integer shId, List<? extends DisposeJobName> list) {
        memberUserService.disposeJobName(shId, list);
    }

    @Override
    public List<Long> getCompanyIdsByUserMemberInfo(Long userId, Integer memberType) {
        if (userId == null) {
            return Collections.emptyList();
        }
        List<XhyMember> members = memberUserService.getMemberInfoByUserId(userId, memberType);
        if (members == null || members.isEmpty()) {
            return Collections.emptyList();
        }
        return members.stream()
                .map(XhyMember::getCompanyId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    @Override
    public Long resolveUserIdForCertMobile(Integer shId, String mobile, String username) {
        UserBo exist = getOneByMobile(shId, mobile);
        if (exist != null) {
            return exist.getId();
        }
        Date now = new Date();
        XhyUser user = new XhyUser();
        user.setId(SequenceUtils.getLongSequence());
        user.setShId(shId);
        user.setMobile(mobile);
        user.setUsername(username);
        user.setCreateTime(now);
        user.setUpdateTime(now);
        user.setMemberId(0L);
        userService.insertUserWithFieldAnswer(shId, user);
        return user.getId();
    }

    @Override
    public List<Long> findCompanyIdByUser(Integer shId, Long userId, Long memberId) {
        return memberCompanyService.findCompanyIdByUser(shId, userId, memberId);
    }

    @Override
    public boolean belongsToCompany(Integer shId, Long userId, Long companyId) {
        if (shId == null || userId == null || userId <= 0 || companyId == null || companyId <= 0) {
            return false;
        }
        UserBo user = getByIdWithMemberInfo(userId);
        if (user == null || Boolean.TRUE.equals(user.getDeleted()) || !Objects.equals(user.getShId(), shId)) {
            return false;
        }
        if (Objects.equals(user.getCompanyId(), companyId)) {
            return true;
        }
        List<MemberBo> memberInfos = user.getMemberInfos() == null
                ? Collections.emptyList() : user.getMemberInfos();
        if (memberInfos.stream().anyMatch(member -> member != null
                && !Boolean.TRUE.equals(member.getDeleted())
                && Objects.equals(member.getShId(), shId)
                && Objects.equals(member.getCompanyId(), companyId))) {
            return true;
        }
        List<Long> adminCompanyIds = findCompanyIdByUser(shId, userId, null);
        return adminCompanyIds != null && adminCompanyIds.contains(companyId);
    }

    @Override
    public Long getCompanyIdByMemberId(Long memberId) {
        // 与 MemberReadSpiImpl#getCompanyId 同一实现口径：按主键直查会员行取单位 id
        if (memberId == null || memberId <= 0) {
            return null;
        }
        XhyMember member = xhyMemberMapper.selectByPrimaryKey(memberId);
        return member == null ? null : member.getCompanyId();
    }

    @Override
    public List<Long> getIdsByUsername(Integer shId, String keyword) {
        if (shId == null || keyword == null || keyword.trim().isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> userIds = userService.getIdsByUsername(shId, keyword.trim());
        return userIds == null ? Collections.emptyList() : userIds;
    }

    @Override
    public List<Long> getCompanyContactUser(Integer shId, Long companyId) {
        return memberUserService.getCompanyContactUser(shId, companyId);
    }

    @Override
    public List<UserBo> getByMemberIdWithCompanyEmployee(Integer shId, Long memberId) {
        if (shId == null || memberId == null || memberId <= 0) {
            return Collections.emptyList();
        }
        // userType 传 null 表示不限定人员类型（含单位员工），与迁移前装配层调用语义一致
        List<XhyUser> users = memberUserService.getByMemberIdWithCompanyEmployee(shId, memberId, null);
        if (users == null || users.isEmpty()) {
            return Collections.emptyList();
        }
        return users.stream().map(this::toBo).collect(Collectors.toList());
    }

    private UserBo toBo(XhyUser user) {
        if (user == null) {
            return null;
        }
        UserBo bo = new UserBo();
        BeanUtils.copyProperties(user, bo);
        return bo;
    }
}
