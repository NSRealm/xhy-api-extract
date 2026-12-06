package com.shy.db.service.impl;

import com.shy.db.dao.XhyMemberMapper;
import com.shy.db.entity.TKJob;
import com.shy.db.entity.XhyMemberOffer;
import com.shy.db.entity.ZpRole;
import com.shy.db.enums.RoleLevelEnum;
import com.shy.db.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @apiNote : 会员角色服务实现
 */
@Service
public class MemberRoleServiceImpl implements MemberRoleService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MemberRoleServiceImpl.class);
    @Autowired
    private XhyMemberMapper memberMapper;
    @Autowired
    private JobService jobService;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private MemberOfferQueryService memberOfferQueryService;

    @Override
    public ZpRole getRoleByMemberId(Long memberId, Integer shId) {
        ZpRole role = memberMapper.getRoleByMemberId(shId, memberId);
        if (role == null) {
            role = new ZpRole();
            role.setMemberModel(1);
            role.setRoleCode(RoleLevelEnum.GUEST.getRoleCode());
        }
        return role;
    }

    @Override
    public Integer getRoleCode(Integer shId, Long memberId, Long userId) {
        if (memberId == null) {
            memberId = memberUserService.getMemberIdByUserId(userId);
        }
        List<XhyMemberOffer> offerList = memberOfferQueryService.getByUserId(shId, userId);
        if (offerList.isEmpty() && memberId == 0) {
            // 已登录非会员为用户(4)，未登录访客(5)走其它路径
            return RoleLevelEnum.GUEST.getRoleCode();
        }
        List<Integer> jobIds = offerList.stream().map(XhyMemberOffer::getJobId).distinct().collect(Collectors.toList());
        List<TKJob> jobList = jobService.findByIds(jobIds);
        Integer offerRole = jobList.stream().map(TKJob::getRoleCode).min(Integer::compareTo).orElse(RoleLevelEnum.VISITOR.getRoleCode());
        if (memberId == 0) {
            return offerRole;
        }
        ZpRole role = getRoleByMemberId(memberId, shId);
        return Math.min(role.getRoleCode(), offerRole);
    }
}
