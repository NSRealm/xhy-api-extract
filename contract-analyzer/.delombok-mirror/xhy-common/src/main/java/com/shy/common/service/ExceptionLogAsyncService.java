package com.shy.common.service;

import com.shy.common.client.ExceptionLogClient;
import com.shy.common.itfc.ExceptionLogWriter;
import com.shy.common.dto.ExceptionLogDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * 异常日志异步服务
 * @author lxl
 */
@Service
public class ExceptionLogAsyncService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ExceptionLogAsyncService.class);
    @Autowired
    private ExceptionLogClient exceptionLogClient;
    /**
     * 本地写入扩展：xhy-api 注入了本地实现时直接落库，其他服务回落为 Feign。
     */
    @Autowired(required = false)
    private ExceptionLogWriter exceptionLogWriter;

    /**
     * 异步保存异常日志
     * @param exceptionLogDto 异常日志DTO
     */
    public Long saveExceptionLogAsync(ExceptionLogDto exceptionLogDto) {
        try {
            if (exceptionLogWriter != null) {
                return exceptionLogWriter.addExceptionLog(exceptionLogDto);
            }
            return exceptionLogClient.addExceptionLog(exceptionLogDto);
        } catch (Exception e) {
            // 异步写入失败时只记录日志，不影响主流程
            log.error("异步保存异常日志失败，traceId: {}", exceptionLogDto.getId(), e);
        }
        return null;
    }
}
