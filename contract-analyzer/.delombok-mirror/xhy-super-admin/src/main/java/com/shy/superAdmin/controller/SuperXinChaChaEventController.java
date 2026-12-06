package com.shy.superAdmin.controller;

import com.shy.superAdmin.service.XinChaChaEventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import javax.annotation.Resource;

/**
 * 信查查事件订阅回调（无登录鉴权，靠 HMAC 验签）。
 */
@RestController
@RequestMapping("/superAdmin/xinchacha")
@Tag(name = "信查查事件订阅回调")
public class SuperXinChaChaEventController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SuperXinChaChaEventController.class);
    @Resource
    private XinChaChaEventService xinChaChaEventService;

    @PostMapping(value = "/eventCallback", produces = MediaType.TEXT_PLAIN_VALUE)
    @Operation(summary = "信查查事件推送回调")
    public String eventCallback(@RequestHeader(value = "X-OpenApi-Event-Id", required = false) String eventId, @RequestHeader(value = "X-OpenApi-Event-Type", required = false) String eventType, @RequestHeader(value = "X-OpenApi-Timestamp", required = false) String timestamp, @RequestHeader(value = "X-OpenApi-Nonce", required = false) String nonce, @RequestHeader(value = "X-OpenApi-Signature", required = false) String signature, @RequestBody(required = false) String body) {
        log.info("信查查事件回调 eventType={} eventId={} body={}", eventType, eventId, body);
        boolean ok = xinChaChaEventService.handleCallback(eventId, eventType, timestamp, nonce, signature, body);
        return ok ? "true" : "false";
    }

    @PostMapping(value = "/autoUpdateCallback", produces = MediaType.TEXT_PLAIN_VALUE)
    @Operation(summary = "信查查自动更新回调")
    public String autoUpdateCallback(@RequestBody(required = false) String body) {
        log.info("信查查自动更新回调 body={}", body);
        boolean ok = xinChaChaEventService.handleAutoUpdate(body);
        return ok ? "true" : "false";
    }
}
