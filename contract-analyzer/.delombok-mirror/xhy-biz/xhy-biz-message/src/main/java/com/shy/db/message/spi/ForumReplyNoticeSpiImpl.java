package com.shy.db.message.spi;

import com.shy.common.enums.SystemMessageTypeEnum;
import com.shy.db.enums.ReceiptSendTypeEnum;
import com.shy.db.notice.VarReplaceBo;
import com.shy.db.service.SubscribeTemplateService;
import com.shy.db.spi.ForumReplyNoticeSpi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 论坛回帖通知 SPI 实现，归属 message 域。
 */
@Service
public class ForumReplyNoticeSpiImpl implements ForumReplyNoticeSpi {

    @Autowired
    private SubscribeTemplateService subscribeTemplateService;

    @Override
    public void pushForumReplyWxNotice(Integer shId, Long recipientUserId, Long topicId,
                                       SystemMessageTypeEnum messageType, String title) {
        VarReplaceBo replaceBo = VarReplaceBo.builder()
                .title(title)
                .build();
        subscribeTemplateService.push(shId, recipientUserId, topicId, messageType, replaceBo, ReceiptSendTypeEnum.WX);
    }
}
