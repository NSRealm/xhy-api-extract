package com.shy.db.service;

import com.shy.db.entity.XhyGlobalProcessConfig;

/**
 * 全局流程配置只读
 */
public interface ProcessConfigReadService {

    XhyGlobalProcessConfig getProcessConfig(Integer shId);
}
