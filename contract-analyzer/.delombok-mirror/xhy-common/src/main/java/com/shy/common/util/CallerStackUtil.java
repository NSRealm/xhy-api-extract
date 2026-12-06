package com.shy.common.util;

import org.slf4j.Logger;

import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * 调用栈工具：将当前线程的调用栈中「业务类调用链」抽取为可读字符串，用于告警日志定位调用来源。
 *
 * <p>典型场景：超大 IN 列表/慢查询预警时，记录是谁在哪个方法塞了大量数据，避免靠猜。
 *
 * @since 2026-08-27
 */
public final class CallerStackUtil {

    /**
     * 默认分批大小：单批 IN 数量上限。超过 MySQL range_optimizer_max_mem_size（默认 8MB）时
     * 优化器会放弃主键 range 扫描退化为全表扫，故批量查询按此大小分批查后合并。
     * 取 1000：既足够大以减少往返（1.5 万 id 约 15 批），又远低于 8MB 阈值稳走索引。
     */
    public static final int DEFAULT_BATCH_SIZE = 1000;

    /**
     * 默认告警阈值：单次传入超过该数量时打印 warn（附来源调用栈），用于暴露超大 IN/批量问题。
     */
    public static final int DEFAULT_WARN_THRESHOLD = 1000;

    /**
     * 默认写入分批大小：批量 insert/update 按此切分。
     * 批量写由 CustomerInsertProvider/CustomerUpdateProvider 以分号拼成单条多语句 SQL，
     * 整份数据一次提交会生成数 MB 的语句（JSON 大字段尤其容易撞 max_allowed_packet），
     * 且失败时整条语句的 undo/binlog 压力都在一个事务里；取 500 让单条语句稳定在 1MB 以内。
     */
    public static final int DEFAULT_WRITE_BATCH_SIZE = 500;

    private CallerStackUtil() {
    }

    /**
     * 抽取调用链字符串（从调用方开始向调用方上游回溯）。
     *
     * @param maxDepth      最多取多少层（含调用方，建议 6-10）
     * @param packagePrefix 只保留类名以该前缀开头的栈帧（如 "com.shy"，传 null 表示不过滤）
     * @param excludes      需要跳过的类名（通常传工具自身类与直接调用类，避免把日志点自己打进去）
     * @return 形如 {@code com.foo.Service#method(123) <- com.bar.Controller#do(56)} 的调用链；无匹配时为空串
     */
    public static String callerChain(int maxDepth, String packagePrefix, String... excludes) {
        return Arrays.stream(Thread.currentThread().getStackTrace())
                .filter(e -> {
                    String cn = e.getClassName();
                    if (excludes != null && excludes.length > 0) {
                        for (String ex : excludes) {
                            if (cn.equals(ex)) {
                                return false;
                            }
                        }
                    }
                    return packagePrefix == null || cn.startsWith(packagePrefix);
                })
                .limit(maxDepth)
                .map(e -> e.getClassName() + "#" + e.getMethodName() + "(" + e.getLineNumber() + ")")
                .collect(Collectors.joining(" <- "));
    }

    /**
     * 便捷方法：定死只取本工程类（{@code com.shy} 前缀）的调用链，默认 8 层。
     * 业务告警「定位来源」场景直接调这个，不必传包名前缀。
     *
     * @param excludes 需要跳过的类名（通常传工具自身类与直接调用类）
     * @return com.shy 前缀的调用链字符串
     */
    public static String shyCallerChain(String... excludes) {
        return callerChain(8, "com.shy", excludes);
    }

    /**
     * 超阈值告警：当 {@code size > threshold} 时打印 warn 日志并带上调用来源（com.shy 前缀调用链）。
     * 用于「超大 IN 列表 / 超大批量操作」这类应该被发现的问题，避免靠猜调用方。
     *
     * @param log       调用方 logger（工具不持有 logger，避免日志归属混乱）
     * @param method    当前查询/操作名（进日志标题）
     * @param size      本次传入的数量
     * @param threshold 告警阈值
     * @param excludes  需跳过的类名（通常传工具自身类与调用方类的 name）
     */
    public static void warnIfOversize(Logger log, String method, int size, int threshold, String... excludes) {
        if (size > threshold) {
            String caller = shyCallerChain(excludes);
            log.warn("[{}] 超大列表 {} 个（超过阈值 {}），来源调用栈: {}", method, size, threshold, caller);
        }
    }

    /**
     * 超阈值告警（默认阈值 {@link #DEFAULT_WARN_THRESHOLD}）。
     */
    public static void warnIfOversize(Logger log, String method, int size, String... excludes) {
        warnIfOversize(log, method, size, DEFAULT_WARN_THRESHOLD, excludes);
    }
}
