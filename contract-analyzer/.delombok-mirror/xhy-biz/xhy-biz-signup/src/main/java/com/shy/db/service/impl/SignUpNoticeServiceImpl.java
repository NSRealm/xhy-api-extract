package com.shy.db.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.db.dao.XhySignUpUserMapper;
import com.shy.db.dto.ActivityMemberNoticeQueryDto;
import com.shy.db.dto.ActivitySignUpNoticeQueryDto;
import com.shy.db.dto.ReceiptNoticeMemberFilterDto;
import com.shy.db.entity.XhySignUpInfo;
import com.shy.db.service.MemberUserService;
import com.shy.db.service.SignUpInfoService;
import com.shy.db.service.SignUpNoticeService;
import com.shy.db.service.SignUpUserBasicService;
import com.shy.db.vo.ReceiptSendUserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 报名通知子服务实现（自 SignUpUserServiceImpl 拆出）。
 */
@Service
public class SignUpNoticeServiceImpl implements SignUpNoticeService {

    @Autowired
    private XhySignUpUserMapper signUpUserMapper;
    @Autowired
    private SignUpInfoService signUpInfoService;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private SignUpUserBasicService signUpUserBasicService;

    @Override
    public Map<String, Object> getUserListToNotice(ActivitySignUpNoticeQueryDto query) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(query.getShId(), query.getActivityId().longValue());
        PageHelper.startPage(query.getPage(), query.getSize());
        List<ReceiptSendUserVO> voList = signUpUserMapper.getUserListToNotice(query.getShId(), query.getStatus(), signUpInfo.getId(),
                query.getTagId(), query.getAgendaId());

        Map<String, Object> map = new HashMap<>();
        map.put("total", ((int) PageInfo.of(voList).getTotal()));
        map.put("list", voList);
        return map;
    }

    @Override
    public List<ReceiptSendUserVO> getResourceUsersToNotice(Integer shId, Integer resourceId, Integer activityId) {
        return signUpUserMapper.getResourceUsersToNotice(shId, resourceId, activityId);
    }

    @Override
    public List<Long> getUserIdsByResourceId(Integer shId, Integer activityId, Integer resourceId) {
        return signUpUserMapper.getUserIdsByResourceId(shId, activityId, resourceId);
    }

    @Override
    public Map<String, Object> getActivityMemberListForNotice(ActivityMemberNoticeQueryDto query) {
        ReceiptNoticeMemberFilterDto filter = memberUserService.resolveNoticeMemberFilter(query);
        if (filter == null) {
            return null;
        }
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(query.getShId(), query.getActivityId().longValue());
        Map<Long, Long> registeredUserMap = signUpUserBasicService.getRegisteredUserByIsMember(query.getShId(), signUpInfo.getId(), query.getIsMember(), null, null, null, null);
        return memberUserService.buildActivityMemberNoticeList(query, filter, registeredUserMap);
    }
}
