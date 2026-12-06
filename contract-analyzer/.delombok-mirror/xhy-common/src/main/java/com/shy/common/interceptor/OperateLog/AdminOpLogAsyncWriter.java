package com.shy.common.interceptor.OperateLog;

import com.shy.common.client.ChamberClient;
import com.shy.common.itfc.AdminOpLogWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * 操作日志异步写入。
 *
 * <p>操作日志属于旁路数据，不应占用业务线程；这里使用独立的 logTaskExecutor，
 * 队列满或写入失败时只记录日志，不影响管理端的业务结果。</p>
 */
@Component
public class AdminOpLogAsyncWriter {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AdminOpLogAsyncWriter.class);
    @Autowired
    private ChamberClient chamberClient;
    /**
     * 本地写入扩展：xhy-api 注入了实现，其他服务没有实现，回落为 Feign
     */
    @Autowired(required = false)
    private AdminOpLogWriter adminOpLogWriter;

    @Async("logTaskExecutor")
    public void write(String username, String opContent, Integer shId, int type, String ipAddress) {
        try {
            if (adminOpLogWriter != null) {
                adminOpLogWriter.insert(username, opContent, shId, type, ipAddress);
            } else {
                chamberClient.insertLog(username, opContent, shId, type, ipAddress);
            }
        } catch (Exception e) {
            log.error("操作日志异步写入失败, shId={}", shId, e);
        }
    }
}
