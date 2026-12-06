package com.shy.common.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 订阅消息推送的 Feign 客户端。
 *
 * <p>推送会同步调用微信接口，属于重操作；与 ApiClient 中的毫秒级查询分开，
 * 避免为了推送把普通查询的超时一起放大。</p>
 */
@FeignClient(value = "xhy-api", contextId = "messagePushClient", path = "/server/message")
public interface MessagePushClient {

    @PostMapping("pushSubscribeTemplate")
    void pushSubscribeTemplate(@RequestParam Integer shId, @RequestParam Long userId, @RequestParam Long id,
                               @RequestParam int messageType, @RequestParam(required = false) String formatContent);

    @PostMapping("pushSubscribeTemplateBatch")
    void pushSubscribeTemplateBatch(@RequestParam Integer shId, @RequestParam List<Long> userIds,
                                    @RequestParam(required = false) Long id, @RequestParam int messageType,
                                    @RequestParam(required = false) String formatContent);
}
