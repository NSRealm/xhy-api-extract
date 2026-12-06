package com.shy.db.spi;

import com.shy.common.enums.SystemMessageTypeEnum;

/**
 * 论坛回帖场景下的订阅消息通知（由聚合层实现，避免论坛域直接依赖消息模板、短链等实现类型）。
 */
public interface ForumReplyNoticeSpi {

    /**
     * 发送论坛回帖相关订阅通知（微信渠道），与原先 {@code SubscribeTemplateService#push} 行为一致。
     *
     * @param shId           协会 ID
     * @param recipientUserId 接收人用户 ID
     * @param topicId        跳转关联的主题帖 ID
     * @param messageType    系统消息类型
     * @param title          写入变量替换对象的标题片段（如书名号内摘要）
     */
    void pushForumReplyWxNotice(Integer shId, Long recipientUserId, Long topicId,
                                SystemMessageTypeEnum messageType, String title);
}
