package com.shy.db.service;

import com.shy.db.entity.XhyMemberApply;

/**
 * 入会申请相关消息/短信通知
 */
public interface MemberApplyNotifyService {

    void sendApplyAuditToUser(XhyMemberApply apply, Integer type, String reason);

    void sendApplySmsToAdmin(Integer shId, String applySubject, Integer applyJob, Integer branchId);
}
