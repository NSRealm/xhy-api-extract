package com.shy.db.process.pipeline;

/**
 * Pipeline 执行阶段。Handler 通过 {@code ctx.getPhase()} 判断当前是审批还是进入。
 *
 * @author lxl
 * @since 2026-06-17
 */
public enum Phase {
    /** 用户审批：需校验权限，读取 auditDto 中的审批参数 */
    AUDIT,
    /** 节点进入：不校验权限，处理自动跳过 / 设置操作人 / 等待 */
    ENTRY;
}
