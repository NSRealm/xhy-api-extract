package com.shy.db.service.impl;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.util.TokenUtils;
import com.shy.db.dao.XhyMemberMapper;
import com.shy.db.entity.XhyGlobalConfig;
import com.shy.db.entity.XhyUser;
import com.shy.db.entity.ZpMemberFollowUp;
import com.shy.db.service.*;
import com.shy.db.vo.MemberExpireInfo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.shy.db.service.MemberUserService;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class MemberExpireQueryServiceImpl implements MemberExpireQueryService {

    @Autowired
    private XhyMemberMapper memberMapper;
    @Autowired
    private MemberUserService MemberUserService;

    @Autowired
    private AdminService adminService;
    @Autowired
    private ChamberConfigService chamberConfigService;
    @Autowired
    private TokenUtils tokenUtils;
    @Autowired
    private UserService userService;
    @Autowired
    private MemberFollowService memberFollowService;

    @Override
    public List<MemberExpireInfo> getMemberExpireList(Integer shId, Date expireTime, Long adminId, String keyword,
                                                      Boolean expired, HttpServletRequest request, List<Long> memberIds,
                                                      Integer jobId) {
        XhyPrincipal principal = tokenUtils.getPrincipal(request);
        Integer branchId = chamberConfigService.getBranchIdNeed2Null(shId, principal.getAdminBranch());
        String regionCode = adminService.getAdminRegion(shId, principal.getUserId());
        XhyGlobalConfig chamberSetting = chamberConfigService.getGlobalConfig(shId);
        if (chamberSetting.getJustLookFollow() && principal.getIsAdmin() == 1) {
            adminId = principal.getUserId();
        }
        keyword = wrapKeyword(keyword);
        expireTime = resolveExpireTime(expireTime, expired);
        List<MemberExpireInfo> members = memberMapper.getExpiredMembers(shId, branchId, expireTime, keyword, expired,
                adminId, null, regionCode, jobId);
        enrichExpireList(shId, members);
        if (memberIds != null && !memberIds.isEmpty()) {
            members.removeIf(e -> !memberIds.contains(e.getMemberId()));
        }
        return members;
    }

    @Override
    public List<MemberExpireInfo> queryExpiredMembers(Integer shId, Integer branchId, Date expireTime, String keyword,
                                                    Boolean expired, Long adminId, String regionCode, Integer jobId) {
        keyword = wrapKeyword(keyword);
        expireTime = resolveExpireTime(expireTime, expired);
        return memberMapper.getExpiredMembers(shId, branchId, expireTime, keyword, expired, adminId, null, regionCode, jobId);
    }

    @Override
    public void enrichExpireList(Integer shId, List<MemberExpireInfo> members) {
        setAdminName(members);
        setFollowTime(shId, members);
        MemberUserService.disposeJobName(shId, members);
    }

    @Override
    public int getExpiredCount(Integer shId, boolean expired, Integer adminBranch, Long adminId) {
        return getExpiredCount(shId, expired, adminBranch, adminId, null, null, null);
    }

    @Override
    public int getExpiredCount(Integer shId, boolean expired, Integer adminBranch, Long adminId, Date expireEndTime,
                               Date overdueStartTime, Integer jobId) {
        DateTime expireUpperBound = !expired
                ? (expireEndTime != null ? DateUtil.date(expireEndTime) : DateUtil.nextMonth())
                : null;
        return memberMapper.getExpiredCount(shId, expired, expireUpperBound, overdueStartTime, adminBranch, adminId, jobId);
    }

    private String wrapKeyword(String keyword) {
        if (StringUtils.isNotBlank(keyword)) {
            return "%" + keyword + "%";
        }
        return keyword;
    }

    private Date resolveExpireTime(Date expireTime, Boolean expired) {
        if (expired == null) {
            return expireTime;
        }
        if (Boolean.TRUE.equals(expired)) {
            // 逾期：expireTime 为区间下界（逾期 N 天内）；null 表示全部逾期
            return expireTime;
        }
        // 即将到期：前端未传时默认一个月
        return expireTime != null ? expireTime : DateUtil.offsetMonth(new Date(), 1);
    }

    private void setAdminName(List<MemberExpireInfo> members) {
        List<Long> adminIds = members.stream().map(MemberExpireInfo::getAdminId).filter(Objects::nonNull)
                .collect(Collectors.toList());
        if (!adminIds.isEmpty()) {
            Map<Long, XhyUser> userMap = MemberUserService.getByIds(adminIds);
            members.forEach(e -> {
                e.setAdminName(userMap.getOrDefault(e.getAdminId(), new XhyUser()).getUsername());
                if (StringUtils.isBlank(e.getAdminName())) {
                    e.setAdminName("未分配");
                }
            });
        }
    }

    private void setFollowTime(Integer shId, List<MemberExpireInfo> members) {
        List<Long> memberIds = members.stream().map(MemberExpireInfo::getMemberId).filter(Objects::nonNull)
                .collect(Collectors.toList());
        if (!memberIds.isEmpty()) {
            Map<Long, ZpMemberFollowUp> followUpMap = memberFollowService.getByMemberIds(shId, memberIds);
            if (followUpMap != null && !followUpMap.isEmpty()) {
                members.forEach(e -> {
                    if (followUpMap.containsKey(e.getMemberId())) {
                        e.setFollowTime(followUpMap.get(e.getMemberId()).getCreateTime());
                    }
                });
            }
        }
    }
}
