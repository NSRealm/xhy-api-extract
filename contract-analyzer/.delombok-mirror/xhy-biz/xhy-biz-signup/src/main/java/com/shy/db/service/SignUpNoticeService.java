package com.shy.db.service;

import com.shy.db.dto.ActivityMemberNoticeQueryDto;
import com.shy.db.dto.ActivitySignUpNoticeQueryDto;
import com.shy.db.vo.ReceiptSendUserVO;

import java.util.List;
import java.util.Map;

/**
 * 报名通知子服务：报名通知对象组装（待通知人员列表）。
 * 从 SignUpUserService 拆出。
 */
public interface SignUpNoticeService {

    Map<String, Object> getUserListToNotice(ActivitySignUpNoticeQueryDto query);

    List<ReceiptSendUserVO> getResourceUsersToNotice(Integer shId, Integer resourceId, Integer activityId);

    List<Long> getUserIdsByResourceId(Integer shId, Integer activityId, Integer resourceId);

    Map<String, Object> getActivityMemberListForNotice(ActivityMemberNoticeQueryDto query);
}
