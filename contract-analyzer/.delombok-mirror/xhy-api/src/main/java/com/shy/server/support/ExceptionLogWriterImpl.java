package com.shy.server.support;

import cn.hutool.core.bean.BeanUtil;
import com.shy.common.dto.ExceptionLogDto;
import com.shy.common.itfc.ExceptionLogWriter;
import com.shy.db.entity.XhyExceptionLog;
import com.shy.db.service.XhyExceptionLogService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 异常日志本地写入实现：xhy-api 持有异常日志表，直接落库，省掉同进程内的 Feign 往返。
 */
@Component
public class ExceptionLogWriterImpl implements ExceptionLogWriter {

    @Resource
    private XhyExceptionLogService exceptionLogService;

    @Override
    public Long addExceptionLog(ExceptionLogDto exceptionLogDto) {
        XhyExceptionLog exceptionLog = BeanUtil.copyProperties(exceptionLogDto, XhyExceptionLog.class);
        return exceptionLogService.saveExceptionLog(exceptionLog);
    }
}
