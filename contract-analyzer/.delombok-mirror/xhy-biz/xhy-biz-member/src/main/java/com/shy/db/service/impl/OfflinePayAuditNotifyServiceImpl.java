package com.shy.db.service.impl;

import com.shy.common.enums.SystemMessageTypeEnum;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.db.entity.XhyAdmin;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyUserMessage;
import com.shy.db.service.AdminService;
import com.shy.db.service.MemberQueryService;
import com.shy.db.service.MessageService;
import com.shy.db.service.OfflinePayAuditNotifyService;
import com.shy.db.service.SubscribeTemplateService;
import com.shy.db.spi.order.OfflinePayAuditNotifySpi;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * 对公转账审核通知实现（member 域）：
 * 原 PayNotifyServiceImpl#sendSmsForOfflineAudit 上提至此；同时实现 OfflinePayAuditNotifySpi，
 * 供支付核心（AbstractPayHandler）经 SPI 触发，避免 order 反向依赖 member 服务。
 */
@Service
public class OfflinePayAuditNotifyServiceImpl implements OfflinePayAuditNotifyService, OfflinePayAuditNotifySpi {

    // 本类是对 order 支付核心的 SPI 适配层（见类注释），只读会员走 mapper 支撑的 MemberQueryService，
    // 不注入聚合 MemberService：否则会把会员域整张图谱（含 MemberFeeService）拉进 order 的创建路径，
    // 与"业务域直调 order"的边闭合成环（#4049 环3）
    @Resource
    private MemberQueryService memberQueryService;

    @Resource
    private AdminService adminService;

    @Resource
    private SubscribeTemplateService subscribeTemplateService;

    @Resource
    private MessageService messageService;

    @Override
    public void notifyOfflinePayAudit(Integer shId, Long memberId) {
        // 会员存在时按所属分会通知，否则通知总会管理员（与原逻辑一致）
        Integer branchId = 0;
        if (memberId != null && memberId > 0) {
            XhyMember member = memberQueryService.getMemberById(memberId);
            branchId = member.getBranchId();
        }
        List<XhyAdmin> adminUsers = adminService.findAdminByBranch(shId, Collections.singletonList(branchId));
        List<Integer> receiveSmsValues = CommonUtil.getListByOffset(4, 16);
        List<XhyUserMessage> inboxMessages = new ArrayList<>();
        List<Long> noticeUserIds = new ArrayList<>();
        Date now = new Date();
        // 后台收件不受外部通知开关限制；开启者沿用推送落库，关闭者仅保存消息，避免重复收件。
        for (XhyAdmin admin : adminUsers) {
            if (receiveSmsValues.contains(admin.getReceiveSms())) {
                noticeUserIds.add(admin.getUserId());
                continue;
            }
            XhyUserMessage message = new XhyUserMessage();
            message.setId(SequenceUtils.getLongSequence());
            message.setShId(shId);
            message.setUserId(admin.getUserId());
            message.setType(SystemMessageTypeEnum.OFFLINE_PAY_AUDIT.getType());
            message.setTitle(SystemMessageTypeEnum.OFFLINE_PAY_AUDIT.getSmsContent());
            message.setSubStatus(0);
            message.setReadStatus(0);
            message.setDeleted(false);
            message.setCreateTime(now);
            message.setUpdateTime(now);
            inboxMessages.add(message);
        }
        messageService.batchInsert(inboxMessages);
        for (Long userId : noticeUserIds) {
            subscribeTemplateService.push(shId, userId, null, SystemMessageTypeEnum.OFFLINE_PAY_AUDIT, null, null);
        }
    }
}
