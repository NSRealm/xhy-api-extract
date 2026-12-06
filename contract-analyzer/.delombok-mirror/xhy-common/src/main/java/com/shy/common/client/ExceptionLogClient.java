package com.shy.common.client;

import com.shy.common.dto.ExceptionLogDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 异常日志上报的 Feign 客户端。
 *
 * <p>异常上报属于旁路动作，必须快速放弃：调用方是异步线程池，
 * 若这里沿用消息推送等慢接口的超时，会把异步线程一起拖住。</p>
 */
@FeignClient(value = "xhy-api", contextId = "exceptionLogClient", path = "/server/exception")
public interface ExceptionLogClient {

    @PostMapping("addExceptionLog")
    Long addExceptionLog(@RequestBody ExceptionLogDto exceptionLogDto);
}
