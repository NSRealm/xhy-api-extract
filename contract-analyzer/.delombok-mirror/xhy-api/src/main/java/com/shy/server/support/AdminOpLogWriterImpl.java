package com.shy.server.support;

import com.shy.common.itfc.AdminOpLogWriter;
import com.shy.db.service.AdminOpLogService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 操作日志本地写入实现：xhy-api 自身就持有操作日志表的写权限，
 * 直接调用本地服务，省掉一次同进程内的 Feign 往返。
 */
@Component
public class AdminOpLogWriterImpl implements AdminOpLogWriter {

    @Resource
    private AdminOpLogService adminOpLogService;

    @Override
    public void insert(String username, String desc, Integer shId, Integer type, String ipAddress) {
        adminOpLogService.insertLog(username, desc, shId, type, ipAddress);
    }
}
