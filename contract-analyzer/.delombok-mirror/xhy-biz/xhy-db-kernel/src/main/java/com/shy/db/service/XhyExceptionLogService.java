package com.shy.db.service;

import com.shy.db.entity.XhyExceptionLog;

/**
 * 异常日志服务接口
 */
public interface XhyExceptionLogService {
    
    /**
     * 记录异常日志
     *
     * @param exceptionLog 异常日志信息
     * @return 是否记录成功
     */
    Long saveExceptionLog(XhyExceptionLog exceptionLog);

    /**
     * 根据 traceId 查询异常日志
     *
     * @param id 异常日志 id
     * @return 异常日志
     */
    XhyExceptionLog getById(Long id);
} 
