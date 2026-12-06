package com.shy.db.service.impl;

import com.shy.common.enums.SystemMessageTypeEnum;
import com.shy.common.event.MemberCertAuditPointEvent;
import com.shy.common.event.MemberCertBatchNoticeEvent;
import com.shy.common.event.MemberCertWxNotifyEvent;
import com.shy.common.enums.UserPointEnum;
import com.shy.common.enums.SystemMessageTypeEnum;
import com.shy.db.dto.ReceiptUserDto;
import com.shy.db.entity.XhyUserMessage;
import com.shy.db.entity.ZpMemberCert;
import com.shy.db.entity.ZpReceiptMessage;
import com.shy.db.enums.ReceiptSendTypeEnum;
import com.shy.db.notice.VarReplaceBo;
import com.shy.db.service.MemberCertService;
import com.shy.db.service.ReceiptMessageService;
import com.shy.db.service.SubscribeTemplateService;
import com.shy.db.service.UserPointAutoGrantService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class MemberCertSideEffectListener {

    @Resource
    private SubscribeTemplateService subscribeTemplateService;
    @Resource
    private UserPointAutoGrantService userPointAutoGrantService;

    @Resource
    private MemberCertService memberCertService;
    @Resource
    private ReceiptMessageService receiptMessageService;

    @EventListener(MemberCertWxNotifyEvent.class)
    public void onWxNotify(MemberCertWxNotifyEvent event) {
        if (event.getUserId() == null || event.getUserId() == 0) {
            return;
        }
        VarReplaceBo varReplaceBo = event.getRejectReason() == null ? null
                : VarReplaceBo.builder().reason(event.getRejectReason()).build();
        subscribeTemplateService.push(event.getShId(), event.getUserId(), event.getLinkId(),
                event.getMessageType(), varReplaceBo, null);
    }

    @EventListener(MemberCertAuditPointEvent.class)
    public void onAuditPoint(MemberCertAuditPointEvent event) {
        userPointAutoGrantService.addUserPoint(event.getShId(), null, event.getUserId(),
                event.getCertId(), UserPointEnum.CERT_COMMIT);
    }

    @EventListener(MemberCertBatchNoticeEvent.class)
    public void onBatchNotice(MemberCertBatchNoticeEvent event) {
        Integer shId = event.getShId();
        List<Long> ids = event.getMemberCertIds();
        if (shId == null || ids == null || ids.isEmpty()) {
            return;
        }
        List<ZpMemberCert> memberCerts = memberCertService.getByMemberCertIds(shId, ids);
        if (memberCerts == null || memberCerts.isEmpty()) {
            return;
        }
        List<ReceiptUserDto> receiptUserList = new ArrayList<>();
        for (ZpMemberCert memberCert : memberCerts) {
            if (memberCert.getUserId() == null || memberCert.getUserId() == 0) {
                continue;
            }
            ReceiptUserDto receiptUser = new ReceiptUserDto();
            receiptUser.setMemberId(0L);
            receiptUser.setUserIds(Collections.singletonList(memberCert.getUserId()));
            receiptUserList.add(receiptUser);
        }
        if (receiptUserList.isEmpty()) {
            return;
        }
        SystemMessageTypeEnum memberCertNotice = SystemMessageTypeEnum.MEMBER_CERT_NOTICE;
        ZpReceiptMessage message = new ZpReceiptMessage();
        message.setShId(shId);
        message.setSendType(1);
        message.setType(memberCertNotice.getType());
        message.setTitle(memberCertNotice.getTitle());
        message.setReceiptUserList(receiptUserList);
        message.setSendTime(new Date());
        receiptMessageService.insert(message);

        List<XhyUserMessage> messageList = memberCerts.stream()
                .filter(e -> e.getUserId() != null && e.getUserId() > 0)
                .map(e -> {
                    XhyUserMessage addMessage = new XhyUserMessage();
                    addMessage.setReceiptId(message.getId());
                    addMessage.setType(memberCertNotice.getType());
                    addMessage.setShId(shId);
                    addMessage.setLinkId(e.getId());
                    addMessage.setTitle(memberCertNotice.getTitle());
                    addMessage.setUserId(e.getUserId());
                    return addMessage;
                }).collect(Collectors.toList());
        subscribeTemplateService.batchPush(message.getShId(), message.getType(), messageList, ReceiptSendTypeEnum.ALL.getId());
    }
}
