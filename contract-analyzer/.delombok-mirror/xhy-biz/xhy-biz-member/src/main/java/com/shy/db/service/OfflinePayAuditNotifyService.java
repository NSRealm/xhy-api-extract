package com.shy.db.service;

/**
 * 对公转账审核通知接口（member 域）：原 PayNotifyServiceImpl#sendSmsForOfflineAudit 上提至此，
 * 通知商会（或会员所属分会）管理员审核对公转账。
 *
 * @author lxl
 */
public interface OfflinePayAuditNotifyService {

    /**
     * 通知管理员审核对公转账（memberId 为空时通知总会管理员）。
     */
    void notifyOfflinePayAudit(Integer shId, Long memberId);
}
