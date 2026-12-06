package com.shy.common.boot;

import java.lang.management.ManagementFactory;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.metrics.buffering.BufferingApplicationStartup;
import org.springframework.boot.context.metrics.buffering.StartupTimeline;
import org.springframework.core.metrics.StartupStep;

/**
 * 启动耗时诊断：把 {@link BufferingApplicationStartup} 采集到的启动步骤按耗时排序后打进日志，
 * 用于回答"启动慢在哪一环"——最慢的 Bean 实例化（{@code spring.beans.instantiate}）、上下文刷新等
 * 大阶段窗口，以及 Spring 步骤窗口与 JVM 运行时长之差（类加载、Nacos bootstrap 拉配置等框架外时间）。
 * <p>
 * <b>默认关闭</b>：不显式打开开关时既不采集也不打印（{@link #createIfEnabled()} 返回 {@code null}，
 * Spring Boot 走原生行为），避免给日常启动增加开销与日志噪音。排查时在启动参数上加：
 * <pre>
 *   java -Dxhy.startup.timeline=true -Dxhy.startup.timeline.top=15 -jar xhy.jar ...
 * </pre>
 * 注意：Spring Boot 2.7 的 {@link BufferingApplicationStartup} 没有 dump 到文件的方法（更高版本才有），
 * 所以这里自行遍历 {@link StartupTimeline} 打印。
 */
public final class StartupTimelineReporter {

    private static final Logger log = LoggerFactory.getLogger(StartupTimelineReporter.class);

    /** 开关：{@code -Dxhy.startup.timeline=true} 打开，默认关 */
    public static final String ENABLED_PROPERTY = "xhy.startup.timeline";
    /** 打印条数：{@code -Dxhy.startup.timeline.top=15}，默认 15 */
    public static final String TOP_PROPERTY = "xhy.startup.timeline.top";
    /**
     * 子步骤明细：{@code -Dxhy.startup.timeline.detail=webserver}（步骤名包含）
     * 或 {@code =129}（步骤号）或 {@code =writeDataSource}（标签值包含，如 beanName）。
     * 用于回答"某个步骤窗口里的时间到底花在哪些子步骤上"，不配置则不打印。
     */
    public static final String DETAIL_PROPERTY = "xhy.startup.timeline.detail";
    /** 明细展开深度：{@code -Dxhy.startup.timeline.detail.depth=2}（根 + 1 层子步骤），默认 2 */
    public static final String DETAIL_DEPTH_PROPERTY = "xhy.startup.timeline.detail.depth";

    /** Bean 实例化步骤名（spring-beans 中 AbstractBeanFactory 埋点，带 beanName/beanType 标签） */
    private static final String BEAN_INSTANTIATE_STEP = "spring.beans.instantiate";
    private static final int DEFAULT_TOP = 15;
    private static final int DEFAULT_DETAIL_DEPTH = 2;
    /** 明细里每个节点最多展开的子步骤数（按累计耗时取前 N），防止父步骤子节点过多刷屏 */
    private static final int MAX_CHILDREN_PER_NODE = 15;
    /** 缓冲容量：按步骤数上限估算，xhy 单次启动步骤量在千级以内，4096 足够且内存占用可忽略 */
    private static final int CAPACITY = 4096;

    private StartupTimelineReporter() {
    }

    /**
     * 按开关创建采集器：关闭时返回 {@code null}，调用方据此决定是否挂到 SpringApplication 上。
     */
    public static BufferingApplicationStartup createIfEnabled() {
        if (!isEnabled()) {
            return null;
        }
        log.info("启动耗时诊断已开启（-D{}=true）：本次启动将采集启动步骤，并在启动完成后打印最慢的 {} 项；"
                + "排查结束后请去掉该启动参数", ENABLED_PROPERTY, topN());
        return new BufferingApplicationStartup(CAPACITY);
    }

    public static boolean isEnabled() {
        return Boolean.parseBoolean(System.getProperty(ENABLED_PROPERTY, "false"));
    }

    /**
     * 启动完成后打印时间轴：Top-N 最慢的 Bean 实例化 + Top-N 最慢的其它步骤。
     *
     * @param startup {@link #createIfEnabled()} 的返回值；为 {@code null}（开关未开）时直接返回
     */
    public static void report(BufferingApplicationStartup startup) {
        if (startup == null) {
            return;
        }
        // 诊断代码本身绝不能影响应用启动：任何异常只记日志
        try {
            doReport(startup);
        } catch (Exception e) {
            log.warn("启动耗时诊断打印失败（不影响应用启动）", e);
        }
    }

    private static void doReport(BufferingApplicationStartup startup) {
        List<StartupTimeline.TimelineEvent> events = startup.getBufferedTimeline().getEvents();
        if (events.isEmpty()) {
            log.warn("启动耗时诊断：未采集到任何启动步骤");
            return;
        }
        long windowMs = windowMillis(events);
        // JVM 启动至今 vs Spring 步骤窗口：差值即框架外时间（类加载、Nacos bootstrap 拉取配置等）
        long jvmUptimeMs = ManagementFactory.getRuntimeMXBean().getUptime();
        log.info("启动耗时诊断：步骤 {} 个；Spring 步骤窗口 {} ms；JVM 启动至今 {} ms（差值＝类加载/bootstrap 配置等框架外时间）",
                events.size(), windowMs, jvmUptimeMs);

        // 两个小节共用同一个 topN（只解析一次配置，避免非法值时重复告警）
        int topN = topN();
        Map<Long, List<StartupTimeline.TimelineEvent>> childrenByParent = childrenByParent(events);
        Map<Long, Long> childDurationSum = childDurationSum(childrenByParent);
        // 自耗时优先：spring.beans.instantiate 是嵌套埋点，累计耗时只会被依赖链根节点占满，看不出谁自己慢
        printTopBySelfTime("最慢的 Bean 自耗时（自耗时＝本步耗时−子步骤耗时之和）",
                filterByStepName(events, BEAN_INSTANTIATE_STEP), childDurationSum, topN);
        printTopBySelfTime("最慢的其它步骤自耗时",
                filterOther(events), childDurationSum, topN);
        // 累计耗时保留一段：用于观察"某个 Bean 拖着一整条依赖链"的情形（条数砍半，避免刷屏）
        printTopByTotal("最慢的 Bean 累计耗时（含其触发的子 Bean，用于看依赖链）",
                filterByStepName(events, BEAN_INSTANTIATE_STEP), Math.min(topN, 10));
        // 可选：把指定步骤的子步骤逐层打出来（定位"某步骤窗口里的时间花在哪"）
        printDetail(events, childrenByParent, childDurationSum, detailSpec(), detailDepth());
    }

    private static void printTopByTotal(String title, List<StartupTimeline.TimelineEvent> events, int topN) {
        if (events.isEmpty()) {
            return;
        }
        List<StartupTimeline.TimelineEvent> top = events.stream()
                .sorted(Comparator.comparingLong(
                        (StartupTimeline.TimelineEvent e) -> e.getDuration().toMillis()).reversed())
                .limit(topN)
                .collect(Collectors.toList());
        log.info("启动耗时诊断 · {}（Top {} / 共 {} 项）：", title, top.size(), events.size());
        for (int i = 0; i < top.size(); i++) {
            StartupTimeline.TimelineEvent event = top.get(i);
            log.info("  {}. {} ms  {}  {}", i + 1, event.getDuration().toMillis(),
                    event.getStartupStep().getName(), tagsOf(event.getStartupStep()));
        }
    }

    private static void printTopBySelfTime(String title, List<StartupTimeline.TimelineEvent> events,
            Map<Long, Long> childDurationSum, int topN) {
        if (events.isEmpty()) {
            return;
        }
        List<StartupTimeline.TimelineEvent> top = events.stream()
                .sorted(Comparator.comparingLong((StartupTimeline.TimelineEvent e) ->
                        selfMillis(e, childDurationSum)).reversed())
                .limit(topN)
                .collect(Collectors.toList());
        log.info("启动耗时诊断 · {}（Top {} / 共 {} 项）：", title, top.size(), events.size());
        for (int i = 0; i < top.size(); i++) {
            StartupTimeline.TimelineEvent event = top.get(i);
            StartupStep step = event.getStartupStep();
            log.info("  {}. 自 {} ms（累计 {} ms）  {}  #{} parent={}  {}", i + 1,
                    selfMillis(event, childDurationSum), event.getDuration().toMillis(),
                    step.getName(), step.getId(), step.getParentId(), tagsOf(step));
        }
    }

    /** 自耗时＝本步耗时 − 直接子步骤耗时之和；子步骤被缓冲容量丢弃时会偏大，故下限取 0 */
    private static long selfMillis(StartupTimeline.TimelineEvent event, Map<Long, Long> childDurationSum) {
        Long children = childDurationSum.get(event.getStartupStep().getId());
        return Math.max(0L, event.getDuration().toMillis() - (children == null ? 0L : children));
    }

    /**
     * 按 parentId 归集"每个步骤的直接子步骤"。
     * <p>
     * Spring 的 {@code spring.beans.instantiate} 是嵌套埋点：父 Bean 的耗时包含它触发的所有子 Bean，
     * 因此累计耗时排行会被依赖链的根节点占满（xhy 实测 Top-20 全是 11~17s 的同一链条），
     * 只有减去子步骤耗时才能看出某个 Bean 自己慢多少；明细打印也要靠它还原层级。
     */
    private static Map<Long, List<StartupTimeline.TimelineEvent>> childrenByParent(
            List<StartupTimeline.TimelineEvent> events) {
        Map<Long, List<StartupTimeline.TimelineEvent>> children = new HashMap<>(events.size());
        for (StartupTimeline.TimelineEvent event : events) {
            Long parentId = event.getStartupStep().getParentId();
            if (parentId == null) {
                continue;
            }
            children.computeIfAbsent(parentId, k -> new ArrayList<>()).add(event);
        }
        return children;
    }

    /** 每个步骤的直接子步骤耗时之和；子步骤被缓冲容量丢弃时会偏大，故调用方按 0 下限处理 */
    private static Map<Long, Long> childDurationSum(Map<Long, List<StartupTimeline.TimelineEvent>> childrenByParent) {
        Map<Long, Long> sum = new HashMap<>(childrenByParent.size());
        for (Map.Entry<Long, List<StartupTimeline.TimelineEvent>> entry : childrenByParent.entrySet()) {
            long total = 0L;
            for (StartupTimeline.TimelineEvent child : entry.getValue()) {
                total += child.getDuration().toMillis();
            }
            sum.put(entry.getKey(), total);
        }
        return sum;
    }

    /**
     * 打印指定步骤的子步骤明细（可选）：把"某步骤窗口里的时间花在哪"逐层摊开。
     * 匹配串支持三种写法：纯数字＝步骤号；含 {@code =} 或普通字符串＝步骤名/标签值包含匹配。
     */
    private static void printDetail(List<StartupTimeline.TimelineEvent> events,
            Map<Long, List<StartupTimeline.TimelineEvent>> childrenByParent,
            Map<Long, Long> childDurationSum, String spec, int maxDepth) {
        if (spec == null) {
            return;
        }
        List<StartupTimeline.TimelineEvent> roots = events.stream()
                .filter(e -> matchesDetail(e.getStartupStep(), spec))
                .collect(Collectors.toList());
        if (roots.isEmpty()) {
            log.warn("启动耗时诊断 · 子步骤明细：匹配 '{}' 未命中任何步骤（可用步骤名片段、beanName 或步骤号）", spec);
            return;
        }
        log.info("启动耗时诊断 · 子步骤明细（匹配 '{}'，命中 {} 个步骤，展开深度 {}，每个节点最多 {} 个子步骤）：",
                spec, roots.size(), maxDepth, MAX_CHILDREN_PER_NODE);
        for (StartupTimeline.TimelineEvent root : roots) {
            printDetailNode(root, childrenByParent, childDurationSum, 1, maxDepth);
        }
    }

    private static void printDetailNode(StartupTimeline.TimelineEvent event,
            Map<Long, List<StartupTimeline.TimelineEvent>> childrenByParent,
            Map<Long, Long> childDurationSum, int depth, int maxDepth) {
        StartupStep step = event.getStartupStep();
        StringBuilder indent = new StringBuilder();
        for (int i = 1; i < depth; i++) {
            indent.append("  ");
        }
        log.info("{}· 自 {} ms（累计 {} ms）  {}  #{}  {}", indent, selfMillis(event, childDurationSum),
                event.getDuration().toMillis(), step.getName(), step.getId(), tagsOf(step));
        if (depth >= maxDepth) {
            return;
        }
        List<StartupTimeline.TimelineEvent> children = childrenByParent.get(step.getId());
        if (children == null || children.isEmpty()) {
            return;
        }
        // 子步骤按累计耗时倒序，只展开前 N 个（其余省略并提示），避免父步骤子节点过多刷屏
        List<StartupTimeline.TimelineEvent> sorted = children.stream()
                .sorted(Comparator.comparingLong(
                        (StartupTimeline.TimelineEvent e) -> e.getDuration().toMillis()).reversed())
                .limit(MAX_CHILDREN_PER_NODE)
                .collect(Collectors.toList());
        if (children.size() > sorted.size()) {
            log.info("{}  … 其余 {} 个子步骤已省略", indent, children.size() - sorted.size());
        }
        for (StartupTimeline.TimelineEvent child : sorted) {
            printDetailNode(child, childrenByParent, childDurationSum, depth + 1, maxDepth);
        }
    }

    /** 匹配串：纯数字按步骤号匹配；否则步骤名包含 或 任一标签值包含 */
    private static boolean matchesDetail(StartupStep step, String spec) {
        if (spec.matches("\\d+")) {
            return step.getId() == Long.parseLong(spec);
        }
        if (step.getName() != null && step.getName().contains(spec)) {
            return true;
        }
        for (StartupStep.Tag tag : step.getTags()) {
            if (tag.getValue() != null && tag.getValue().contains(spec)) {
                return true;
            }
        }
        return false;
    }

    private static String detailSpec() {
        String raw = System.getProperty(DETAIL_PROPERTY);
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }
        return raw.trim();
    }

    private static int detailDepth() {
        String raw = System.getProperty(DETAIL_DEPTH_PROPERTY);
        if (raw == null || raw.trim().isEmpty()) {
            return DEFAULT_DETAIL_DEPTH;
        }
        try {
            int depth = Integer.parseInt(raw.trim());
            return depth > 0 ? depth : DEFAULT_DETAIL_DEPTH;
        } catch (NumberFormatException e) {
            log.warn("启动耗时诊断：{} 不是合法数字（{}），按默认 {} 处理", DETAIL_DEPTH_PROPERTY, raw, DEFAULT_DETAIL_DEPTH);
            return DEFAULT_DETAIL_DEPTH;
        }
    }

    /** 采集窗口＝最早步骤开始 → 最晚步骤结束；两者任一取不到时返回 0，避免打印出无意义的负数 */
    private static long windowMillis(List<StartupTimeline.TimelineEvent> events) {
        Instant min = null;
        Instant max = null;
        for (StartupTimeline.TimelineEvent event : events) {
            Instant start = event.getStartTime();
            Instant end = event.getEndTime();
            if (start != null && (min == null || start.isBefore(min))) {
                min = start;
            }
            if (end != null && (max == null || end.isAfter(max))) {
                max = end;
            }
        }
        if (min == null || max == null) {
            return 0L;
        }
        return Duration.between(min, max).toMillis();
    }

    private static List<StartupTimeline.TimelineEvent> filterByStepName(
            List<StartupTimeline.TimelineEvent> events, String stepName) {
        return events.stream()
                .filter(e -> stepName.equals(e.getStartupStep().getName()))
                .collect(Collectors.toList());
    }

    private static List<StartupTimeline.TimelineEvent> filterOther(List<StartupTimeline.TimelineEvent> events) {
        return events.stream()
                .filter(e -> !BEAN_INSTANTIATE_STEP.equals(e.getStartupStep().getName()))
                .collect(Collectors.toList());
    }

    private static String tagsOf(StartupStep step) {
        StringBuilder sb = new StringBuilder();
        for (StartupStep.Tag tag : step.getTags()) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(tag.getKey()).append('=').append(tag.getValue());
        }
        return sb.toString();
    }

    private static int topN() {
        String raw = System.getProperty(TOP_PROPERTY);
        if (raw == null || raw.trim().isEmpty()) {
            return DEFAULT_TOP;
        }
        try {
            int top = Integer.parseInt(raw.trim());
            return top > 0 ? top : DEFAULT_TOP;
        } catch (NumberFormatException e) {
            log.warn("启动耗时诊断：{} 不是合法数字（{}），按默认 {} 处理", TOP_PROPERTY, raw, DEFAULT_TOP);
            return DEFAULT_TOP;
        }
    }
}
