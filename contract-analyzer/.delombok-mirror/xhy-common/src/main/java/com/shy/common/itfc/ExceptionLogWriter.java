package com.shy.common.itfc;

import com.shy.common.dto.ExceptionLogDto;

/**
 * 异常日志写入扩展点。
 *
 * <p>异常日志表在主库中，持有本地数据源的服务（如 xhy-api）实现后可直接落库，
 * 避免同一进程内再发一次 Feign 自调用。</p>
 */
public interface ExceptionLogWriter {

    Long addExceptionLog(ExceptionLogDto exceptionLogDto);
}
