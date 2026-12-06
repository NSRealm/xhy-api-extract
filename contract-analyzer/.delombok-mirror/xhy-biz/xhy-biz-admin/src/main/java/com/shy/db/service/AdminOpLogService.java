package com.shy.db.service;

import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/1/9
 */
public interface AdminOpLogService {

    void insertLog(String username, String desc, Integer shId, Integer type, String ipAddress);

    Map<String, Object> getOpLogs(Integer shId, Integer type, Integer page, Integer size);
}
