package com.shy.db.service;

import com.shy.db.entity.ZpChamberAudit;

/**
 * 入驻审核通知服务
 */
public interface SettleNotificationService {

    /**
     * 发送入驻申请通知给管理员
     */
    void sendSettleToAdmin(ZpChamberAudit audit);

    /**
     * 发送入驻审核结果通知给用户
     */
    void sendSettleResultToUser(Long userId, ZpChamberAudit audit);
}
