package com.shy.db.service;

import com.shy.common.bo.UserBo;
import com.shy.common.enums.SmsSendSourceEnum;
import com.shy.common.enums.SystemMessageTypeEnum;
import com.shy.db.entity.TkSubscribeTemplate;
import com.shy.db.entity.XhyUser;
import com.shy.db.entity.XhyUserMessage;
import com.shy.db.entity.ZpReceiptMessage;
import com.shy.db.enums.ReceiptSendTypeEnum;
import com.shy.db.notice.NoticeResult;
import com.shy.db.notice.VarReplaceBo;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/11
 */
public interface SubscribeTemplateService {

    CompletableFuture<NoticeResult> push(Integer shId, Long userId, Long linkId, SystemMessageTypeEnum messageType, VarReplaceBo varReplaceBo, ReceiptSendTypeEnum sendType);

    CompletableFuture<NoticeResult> push(Integer shId, Long userId, Long linkId, SystemMessageTypeEnum messageType,
                                         VarReplaceBo varReplaceBo, ReceiptSendTypeEnum sendType, SmsSendSourceEnum source);

    List<TkSubscribeTemplate> getByShId(Integer shId);

    void submit(List<TkSubscribeTemplate> templates);

    TkSubscribeTemplate getTemplateIdByScenarioId(Integer shId, Integer scenarioId);

    void batchPush(Integer shId, Integer messageType, List<XhyUserMessage> messages, Integer sendType);

    void batchPush(Integer shId, Integer messageType, List<XhyUserMessage> messageList, Integer id, Map<Long, XhyUser> userMap);

    void batchPush(Integer shId, Integer messageType, List<XhyUserMessage> messageList, Integer sendType,
                   Map<Long, XhyUser> userMap, ZpReceiptMessage receiptMessage);

    void batchPush(Integer shId, Integer messageType, List<XhyUserMessage> messageList, Integer sendType,
                   Map<Long, XhyUser> userMap, ZpReceiptMessage receiptMessage, SmsSendSourceEnum source);
}
