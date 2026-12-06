package com.shy.common.util;

import cn.hutool.core.collection.CollUtil;
import com.google.common.collect.Lists;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

/**
 * 分批执行工具：把大集合拆成若干小批，每批执行一次函数，结果合并返回。
 *
 * <p>典型场景：大批量 id 查询（`getByIds`）、大批量写入——单次超长 IN 会触发
 * MySQL range_optimizer_max_mem_size 上限而退化为全表扫，按批执行可稳走索引。
 * 批大小默认 {@link CallerStackUtil#DEFAULT_BATCH_SIZE}；集合超过
 * {@link CallerStackUtil#DEFAULT_WARN_THRESHOLD} 时会自动打 warn（附来源调用栈）。
 *
 * @since 2026-08-27
 */
public final class BatchExecutor {

    private BatchExecutor() {
    }

    /**
     * 分批处理并合并为 List。
     *
     * @param source 源集合（可为空）
     * @param fn     每批处理函数，入参为当前批，返回该批结果集合（可为 null，跳过）
     */
    public static <T, R> List<R> batch(Collection<T> source, Function<List<T>, Collection<R>> fn) {
        return batch(null, source, CallerStackUtil.DEFAULT_BATCH_SIZE, fn);
    }

    /**
     * 分批处理并合并为 List。
     *
     * @param log       可选 logger（用于超大集合告警；传 null 则不告警）
     * @param source    源集合
     * @param batchSize 批大小
     * @param fn        每批处理函数
     */
    public static <T, R> List<R> batch(Logger log, Collection<T> source, int batchSize,
                                        Function<List<T>, Collection<R>> fn) {
        Set<T> unique = dedupe(source);
        if (unique.isEmpty()) {
            return new ArrayList<>(0);
        }
        warnIfOversize(log, "batch", unique.size());
        List<R> result = new ArrayList<>();
        for (List<T> batch : Lists.partition(new ArrayList<>(unique), batchSize)) {
            Collection<R> r = fn.apply(batch);
            if (r != null) {
                result.addAll(r);
            }
        }
        return result;
    }

    /**
     * 分批处理并合并为 Map（保留插入顺序，后批覆盖前批同 key）。
     */
    public static <T, K, V> Map<K, V> batchMap(Collection<T> source, Function<List<T>, Map<K, V>> fn) {
        return batchMap(null, source, CallerStackUtil.DEFAULT_BATCH_SIZE, fn);
    }

    /**
     * 分批处理并合并为 Map。
     */
    public static <T, K, V> Map<K, V> batchMap(Logger log, Collection<T> source, int batchSize,
                                               Function<List<T>, Map<K, V>> fn) {
        Set<T> unique = dedupe(source);
        if (unique.isEmpty()) {
            return new LinkedHashMap<>(0);
        }
        warnIfOversize(log, "batchMap", unique.size());
        Map<K, V> result = new LinkedHashMap<>();
        for (List<T> batch : Lists.partition(new ArrayList<>(unique), batchSize)) {
            Map<K, V> m = fn.apply(batch);
            if (m != null) {
                m.forEach(result::putIfAbsent);
            }
        }
        return result;
    }

    /**
     * 保序去重：用 LinkedHashSet 保留首次出现顺序、去掉重复元素（id/手机号等批量键基本都该去重）。
     */
    private static <T> Set<T> dedupe(Collection<T> source) {
        return source == null ? new LinkedHashSet<>(0) : new LinkedHashSet<>(source);
    }

    private static void warnIfOversize(Logger log, String method, int size) {
        if (log != null) {
            CallerStackUtil.warnIfOversize(log, method, size, BatchExecutor.class.getName());
        }
    }
}
