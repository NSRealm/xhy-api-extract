package com.shy.common.itfc;

/**
 * 管理员操作日志写入扩展点。
 *
 * <p>操作日志表在主库中，持有本地数据源的服务（如 xhy-api）实现本接口后，
 * 可直接落库，避免在同一进程内再发一次 Feign 自调用；未实现的服务继续走 Feign。</p>
 */
public interface AdminOpLogWriter {

    void insert(String username, String desc, Integer shId, Integer type, String ipAddress);
}
