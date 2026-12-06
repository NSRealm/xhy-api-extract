package com.shy.db.service;

/**
 * 企业微信机器人消息推送
 *
 * @author jwb
 * @date 2023-02-01 14:57
 */
public interface QyWxBotMessageService {

    String sendText(String content);

    String sendMarkdown(String content);
}
