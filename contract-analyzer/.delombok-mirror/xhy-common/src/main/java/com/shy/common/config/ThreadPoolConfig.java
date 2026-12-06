package com.shy.common.config;

import cn.hutool.core.thread.NamedThreadFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskDecorator;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 全站异步执行器：按任务性质拆成 5 个池，避免"一个池被重活占满 → 全站请求无响应"。
 *
 * <p>拆池口径（2026-09-24 线上"异步线程池被占满导致全站请求无响应"后落地）：</p>
 * <table border="1">
 *   <caption>池划分</caption>
 *   <tr><th>bean 名</th><th>承载任务</th><th>默认尺寸（core/max/queue）</th></tr>
 *   <tr><td>{@code taskExecutor}（默认池）</td><td>事件监听（@Async AFTER_COMMIT）、单条通知 push、积分/归档等轻量单条写</td><td>8 / 28 / 500</td></tr>
 *   <tr><td>{@code noticeTaskExecutor}</td><td>批量通知推送（{@code batchPush}：一个任务串行发一批消息，纯 I/O、单任务十几秒到几十秒）</td><td>8 / 16 / 200</td></tr>
 *   <tr><td>{@code heavyTaskExecutor}</td><td>导出、生图、PDF 水印、微信素材同步、统计报表、批量外部调用</td><td>2 / 3 / 80</td></tr>
 *   <tr><td>{@code esSyncExecutor}</td><td>ES 批量同步</td><td>2 / 4 / 200</td></tr>
 *   <tr><td>{@code logTaskExecutor}</td><td>用户操作日志（可容忍延迟/丢失）</td><td>2 / 4 / 200</td></tr>
 * </table>
 *
 * <p><b>尺寸语义（容易误解，务必按这条理解）</b>：线程数先涨到 {@code core}，之后新任务<b>进队列</b>；
 * 只有队列也满了才会继续涨到 {@code max}，再满才拒绝。所以"同时跑几个"实际由 {@code core} 决定，
 * {@code max} 只在队列压满时兜底——想让某池"最多只跑 N 个"，应把 {@code core} 设为 N。</p>
 *
 * <p><b>判定规则</b>：默认留在 {@code taskExecutor}（容量大、不易被拒）；明确"重"的任务——吃 CPU/内存
 * （POI、PDF、图片处理）——用 {@code @Async("heavyTaskExecutor")}；<b>纯 I/O 的批量外部调用</b>
 * （一次任务串行发一批通知/消息，单任务十几秒以上）用 {@code @Async("noticeTaskExecutor")}，
 * 既不要占默认池的短任务线程，也不要抬高 heavy 池的 CPU 并发。
 * 业务关键的单条写<b>不要</b>放进小池，否则队列满时会直接快速失败（TaskRejectedException）。</p>
 *
 * <p><b>观测能力（5 个池共用，由 {@link #buildExecutor} 统一装配）</b>：</p>
 * <ul>
 *   <li><b>慢任务自动打栈</b>：任务开始执行即登记，超过阈值（默认 2 分钟）仍未结束，由看门狗线程自动
 *       打印该任务的线程栈、线程状态与<b>提交方调用栈</b>，日志里直接给出"谁把线程占住了"，
 *       不必等到重启后才发现现场已丢失（上次就是因为重启没有 jstack 可取）；</li>
 *   <li><b>可观测的拒绝策略</b>：行为与 Spring 默认 {@code AbortPolicy} 完全一致（队列满即快速失败，
 *       不阻塞调用线程、不静默丢弃），但先把池的实时状态（池名/活跃数/队列/已完成数）写进 ERROR 日志；</li>
 *   <li><b>池状态周期输出</b>：队列有积压或有活跃任务时输出一行池状态，队列积压超阈值升为 WARN；</li>
 *   <li>尺寸与队列容量逐池可配（默认值见上表），调参不必改代码；Micrometer 会为每个池自动产出
 *       {@code executor.*} 指标（tag {@code name=<bean 名>}），可作为告警依据。</li>
 * </ul>
 *
 * <p><b>注意</b>：{@code @Async} 未指定执行器时按 <b>bean 名 taskExecutor</b> 解析，故默认池必须保留该名字；
 * {@link EventConfig} 也按 {@code @Qualifier("taskExecutor")} 显式绑定默认池，保证"提交后发通知"不被重活挤占。</p>
 *
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/5/31
 */
@Configuration
public class ThreadPoolConfig {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ThreadPoolConfig.class);
    /**
     * 异步池核心线程数（默认与历史一致 8）。注意：队列未满前线程数不会超过该值，max 形同虚设
     */
    @Value("${shy.async.core-pool-size:8}")
    private int corePoolSize;
    /**
     * 异步池最大线程数（默认与历史一致 28）
     */
    @Value("${shy.async.max-pool-size:28}")
    private int maxPoolSize;
    /**
     * 异步池队列容量（默认与历史一致 500；队列满即快速失败，不再排队）
     */
    @Value("${shy.async.queue-capacity:500}")
    private int queueCapacity;
    /**
     * 重活池核心线程数（默认 2）：导出/生图/PDF 等吃 CPU，并发压小以免拖慢全站
     */
    @Value("${shy.async.heavy.core-pool-size:2}")
    private int heavyCorePoolSize;
    /**
     * 重活池最大线程数（默认 6）
     */
    @Value("${shy.async.heavy.max-pool-size:6}")
    private int heavyMaxPoolSize;
    /**
     * 重活池队列容量（默认 80）：吸收偶发突发，满了快速失败并打现场，避免无限堆积
     */
    @Value("${shy.async.heavy.queue-capacity:80}")
    private int heavyQueueCapacity;
    /**
     * ES 同步池核心线程数（默认 2）
     */
    @Value("${shy.async.es.core-pool-size:2}")
    private int esCorePoolSize;
    /**
     * ES 同步池最大线程数（默认 4）
     */
    @Value("${shy.async.es.max-pool-size:4}")
    private int esMaxPoolSize;
    /**
     * ES 同步池队列容量（默认 200）
     */
    @Value("${shy.async.es.queue-capacity:200}")
    private int esQueueCapacity;
    /**
     * 用户日志池核心线程数（默认 2）
     */
    @Value("${shy.async.log.core-pool-size:2}")
    private int logCorePoolSize;
    /**
     * 用户日志池最大线程数（默认 4）
     */
    @Value("${shy.async.log.max-pool-size:4}")
    private int logMaxPoolSize;
    /**
     * 用户日志池队列容量（默认 200）：日志量大且可容忍延迟，队列给大以吸收峰值
     */
    @Value("${shy.async.log.queue-capacity:200}")
    private int logQueueCapacity;
    /**
     * 批量通知池核心线程数（默认 8）：通知是纯 I/O 阻塞（每条一次微信/短信接口），并发受外部接口侧约束而非 CPU
     */
    @Value("${shy.async.notice.core-pool-size:8}")
    private int noticeCorePoolSize;
    /**
     * 批量通知池最大线程数（默认 16）：只在队列压满时兜底，避免故障时无界扩张
     */
    @Value("${shy.async.notice.max-pool-size:16}")
    private int noticeMaxPoolSize;
    /**
     * 批量通知池队列容量（默认 200）：批量化后一次批量只产生「人数/批大小」个任务，200 足够吸收多场并发
     */
    @Value("${shy.async.notice.queue-capacity:200}")
    private int noticeQueueCapacity;
    /**
     * 单任务执行超过该毫秒数仍未结束，即自动打印线程栈（默认 120000 = 2 分钟）
     */
    @Value("${shy.async.stack-trace-threshold-ms:120000}")
    private long stackTraceThresholdMs;
    /**
     * 看门狗巡检间隔毫秒（默认 30000 = 30 秒）
     */
    @Value("${shy.async.watchdog-interval-ms:30000}")
    private long watchdogIntervalMs;
    /**
     * 队列积压告警比例（默认 0.5，即队列用到一半即升为 WARN）
     */
    @Value("${shy.async.queue-warn-ratio:0.5}")
    private double queueWarnRatio;

    /**
     * 默认池：通知推送 / 事件监听 / 轻量单条写（{@code @Async} 未指定执行器时按 bean 名 taskExecutor 落到这里）
     */
    @Bean("taskExecutor")
    public ThreadPoolTaskExecutor threadPoolTaskExecutor() {
        return buildExecutor("async-task-thread", corePoolSize, maxPoolSize, queueCapacity);
    }

    /**
     * 重活池：导出、生图、PDF/水印、微信素材同步、统计报表、批量外部调用。
     * 并发刻意压小（默认 core=2 / max=3 / queue=80）：这类任务吃 CPU/内存，并发大了会把整个 JVM 拖慢（上次故障的放大器）。
     * 注意"同时跑几个"由 core 决定（默认 2），max=3 只在队列压满 80 时兜底。
     */
    @Bean("heavyTaskExecutor")
    public ThreadPoolTaskExecutor heavyTaskExecutor() {
        return buildExecutor("heavy-task-thread", heavyCorePoolSize, heavyMaxPoolSize, heavyQueueCapacity);
    }

    /**
     * ES 同步池：批量索引写入，与业务通知隔离，避免索引重建/全量同步把通知线程吃光
     */
    @Bean("esSyncExecutor")
    public ThreadPoolTaskExecutor esSyncExecutor() {
        return buildExecutor("es-sync-thread", esCorePoolSize, esMaxPoolSize, esQueueCapacity);
    }

    /**
     * 用户日志池（低优）：量大但单条轻、业务可容忍延迟/丢失，队列 200 用于吸收峰值
     */
    @Bean("logTaskExecutor")
    public ThreadPoolTaskExecutor logTaskExecutor() {
        return buildExecutor("log-task-thread", logCorePoolSize, logMaxPoolSize, logQueueCapacity);
    }

    /**
     * 批量通知池：{@code batchPush} 专用（一个任务串行发一批消息，单任务十几秒到几十秒）。
     * <p>
     * 独立成池的原因：它和默认池里的短任务（发码、单条短信，几十毫秒~3s）混跑会造成队头阻塞——
     * 几个批量通知就能把默认池 8 个线程全占住，短任务只能排队；而放进 heavy 池又会抬高 CPU 密集任务
     * （导出/PDF/生图）的并发，同样不行。这里是纯 I/O，可以给足并发（默认 core 8）。
     */
    @Bean("noticeTaskExecutor")
    public ThreadPoolTaskExecutor noticeTaskExecutor() {
        return buildExecutor("notice-task-thread", noticeCorePoolSize, noticeMaxPoolSize, noticeQueueCapacity);
    }

    /**
     * 构建带观测能力的异步池（拆池时新增池复用本方法，只需换线程名前缀与尺寸）。
     * 观测部分全部是旁路：装饰器只在任务前后登记/注销并记录耗时，异常一律在内部消化，不影响任务本身。
     */
    private ThreadPoolTaskExecutor buildExecutor(String threadNamePrefix, int core, int max, int queue) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(core);
        executor.setMaxPoolSize(max);
        executor.setQueueCapacity(queue);
        executor.setAllowCoreThreadTimeOut(true);
        executor.setThreadFactory(new NamedThreadFactory(threadNamePrefix, false));
        // 慢任务观测：任务开始/结束登记，结束后超过阈值补一行实际耗时
        executor.setTaskDecorator(new SlowTaskStackTracer(threadNamePrefix, stackTraceThresholdMs));
        // 队列满时的可观测快速失败（与 Spring 默认 AbortPolicy 行为一致，仅多一条现场日志）
        executor.setRejectedExecutionHandler(new ObservableAbortPolicy(threadNamePrefix));
        executor.initialize();
        // 看门狗：负责"超时任务自动打栈"与"池状态周期输出"；守护线程，JVM 退出即结束
        AsyncPoolWatchdog.start(watchdogIntervalMs, stackTraceThresholdMs, queueWarnRatio);
        AsyncPoolWatchdog.register(threadNamePrefix, executor);
        log.info("异步线程池初始化完成：pool={}, core={}, max={}, queue={}, 慢任务打栈阈值={}ms", threadNamePrefix, core, max, queue, stackTraceThresholdMs);
        return executor;
    }


    /**
     * 正在执行的异步任务信息：用于超时打栈时说明"这是谁提交的任务、从什么时候开始跑的"。
     */
    private static final class RunningTask {
        /**
         * 所属池线程名前缀，多池时用于区分
         */
        private final String poolName;
        /**
         * 任务开始执行的时间戳（毫秒）
         */
        private final long startMs;
        /**
         * 提交方调用栈摘要（业务帧），直接回答"谁提交的"
         */
        private final String submitter;
        /**
         * 是否已经打过栈：同一个卡住的任务只告警一次，避免刷屏把其它线索冲掉
         */
        private final AtomicBoolean warned = new AtomicBoolean(false);

        private RunningTask(String poolName, String submitter) {
            this.poolName = poolName;
            this.startMs = System.currentTimeMillis();
            this.submitter = submitter;
        }

        private String getPoolName() {
            return poolName;
        }

        private long getStartMs() {
            return startMs;
        }

        private String getSubmitter() {
            return submitter;
        }

        private AtomicBoolean getWarned() {
            return warned;
        }
    }


    /**
     * 慢任务观测装饰器。
     *
     * <p>{@link ThreadPoolTaskExecutor} 是在<b>提交线程</b>上调用 {@code decorate} 的，因此这里能抓到提交方调用栈，
     * 日志里会直接出现"哪个业务方法把任务丢进池子"，不必事后翻代码反推。</p>
     */
    private static final class SlowTaskStackTracer implements TaskDecorator {
        /**
         * 提交方调用栈最多保留帧数（够定位业务入口即可，避免日志过长）
         */
        private static final int MAX_SUBMITTER_FRAMES = 6;
        private final String poolName;
        private final long thresholdMs;

        private SlowTaskStackTracer(String poolName, long thresholdMs) {
            this.poolName = poolName;
            this.thresholdMs = thresholdMs;
        }

        @Override
        public Runnable decorate(Runnable runnable) {
            RunningTask task = new RunningTask(poolName, submitterDigest());
            long startMs = task.getStartMs();
            return new Runnable() {
                @Override
                public void run() {
                    AsyncPoolWatchdog.taskStarted(task);
                    try {
                        runnable.run();
                    } finally {
                        // 必须在 finally 注销：线程会被复用，残留登记会让看门狗把空闲线程误报成慢任务
                        AsyncPoolWatchdog.taskFinished(Thread.currentThread());
                        long cost = System.currentTimeMillis() - startMs;
                        if (cost >= thresholdMs) {
                            // 与看门狗的"超时打栈"配对：这里给出最终耗时，便于确认到底跑了多久
                            log.warn("异步任务执行完成但耗时过长：{}ms（阈值 {}ms）, pool={}, 提交方={}", cost, thresholdMs, poolName, task.getSubmitter());
                        }
                    }
                }
                /** 任务对象的可读描述：被拒绝的日志里就不用再面对 lambda 哈希，直接能看到提交方 */
                @Override
                public String toString() {
                    return "AsyncTask[pool=" + task.getPoolName() + ", 提交方=" + task.getSubmitter() + "]";
                }
            };
        }

        /**
         * 取提交线程的业务调用栈摘要，过滤 JDK / Spring / 本包等框架帧，只留业务帧。
         */
        private static String submitterDigest() {
            StackTraceElement[] stack = Thread.currentThread().getStackTrace();
            StringBuilder digest = new StringBuilder();
            int count = 0;
            for (StackTraceElement element : stack) {
                if (isFrameworkFrame(element.getClassName())) {
                    continue;
                }
                if (count++ > 0) {
                    digest.append(" <- ");
                }
                digest.append(element.getClassName()).append('#').append(element.getMethodName()).append(':').append(element.getLineNumber());
                if (count >= MAX_SUBMITTER_FRAMES) {
                    break;
                }
            }
            return digest.length() == 0 ? "未知" : digest.toString();
        }

        private static boolean isFrameworkFrame(String className) {
            return className.startsWith("java.") || className.startsWith("javax.") || className.startsWith("jdk.") || className.startsWith("sun.") || className.startsWith("com.sun.") || className.startsWith("org.springframework.") || className.startsWith("com.shy.common.config.");
        }
    }


    /**
     * 可观测的拒绝策略。
     *
     * <p>行为与 Spring 默认 {@code AbortPolicy} 一致：<b>快速失败</b>，不阻塞提交线程、不静默丢弃任务。
     * 这里特意不换成 {@code CallerRunsPolicy}（会让请求线程亲自去跑重活），也不做静默丢弃
     * （丢弃会让 {@code @Async} 返回的 {@code CompletableFuture} 永不完成，调用方 {@code .get()} 反而永久挂住）。
     * 区别只在于：先把池的现场写进日志，事后能判断"当时到底是满了，还是卡住了"。</p>
     */
    private static final class ObservableAbortPolicy implements RejectedExecutionHandler {
        private final String poolName;

        private ObservableAbortPolicy(String poolName) {
            this.poolName = poolName;
        }

        @Override
        public void rejectedExecution(Runnable r, ThreadPoolExecutor e) {
            log.error("异步任务被拒绝（队列已满）：pool={}, poolSize={}, active={}, queue={}/{}, completed={}, task={}", poolName, e.getPoolSize(), e.getActiveCount(), e.getQueue().size(), e.getQueue().size() + e.getQueue().remainingCapacity(), e.getCompletedTaskCount(), r);
            // 抛出后由 ThreadPoolTaskExecutor 包装为 TaskRejectedException，与改造前行为保持一致
            throw new RejectedExecutionException("异步线程池已满，任务被拒绝：pool=" + poolName);
        }
    }


    /**
     * 异步池看门狗：单线程守护线程，按固定间隔做两件事 ——
     * ① 把"已运行超过阈值仍未结束"的任务连同其线程栈打出来（排查线程池被占满的关键证据）；
     * ② 输出各池的活跃/排队/已完成数量，队列积压超过阈值时升为 WARN。
     *
     * <p>只读不写、不改任务状态，任何异常都在内部兜底，绝不影响业务线程。</p>
     */
    private static final class AsyncPoolWatchdog {
        /** 正在执行的任务：线程 -> 任务信息（一个线程同一时刻只跑一个任务，可直接 put/remove） */
        private static final Map<Thread, RunningTask> RUNNING_TASKS = new ConcurrentHashMap<>();
        /** 需要巡检的池：线程名前缀 -> 执行器 */
        private static final Map<String, ThreadPoolTaskExecutor> POOLS = new ConcurrentHashMap<>();
        /** 保证看门狗只启动一次（多池场景下 buildExecutor 会被调用多次） */
        private static final AtomicBoolean STARTED = new AtomicBoolean(false);

        private AsyncPoolWatchdog() {
        }

        private static void start(long intervalMs, long thresholdMs, double queueWarnRatio) {
            if (!STARTED.compareAndSet(false, true)) {
                return;
            }
            // 守护线程、单线程：巡检只读状态与打日志，不占用业务资源
            ScheduledExecutorService watchdog = Executors.newSingleThreadScheduledExecutor(r -> {
                Thread thread = new Thread(r, "async-pool-watchdog");
                thread.setDaemon(true);
                return thread;
            });
            watchdog.scheduleWithFixedDelay(() -> {
                try {
                    warnSlowTasks(thresholdMs);
                    logPoolState(queueWarnRatio);
                } catch (Throwable e) {
                    // 观测逻辑自身的问题不允许影响业务，仅记录
                    log.warn("异步池巡检异常：{}", e.getMessage(), e);
                }
            }, intervalMs, intervalMs, TimeUnit.MILLISECONDS);
        }

        private static void register(String poolName, ThreadPoolTaskExecutor executor) {
            POOLS.put(poolName, executor);
        }

        /** 任务开始执行：登记线程与任务信息（以执行开始时间为准，排队等待时间不计入） */
        private static void taskStarted(RunningTask task) {
            RUNNING_TASKS.put(Thread.currentThread(), task);
        }

        /** 任务结束：注销登记 */
        private static void taskFinished(Thread thread) {
            RUNNING_TASKS.remove(thread);
        }

        private static void warnSlowTasks(long thresholdMs) {
            long now = System.currentTimeMillis();
            // 一次性取全 JVM 线程栈，避免逐个 Thread.getStackTrace 造成额外停顿
            Map<Thread, StackTraceElement[]> allStacks = Thread.getAllStackTraces();
            RUNNING_TASKS.forEach((thread, task) -> {
                long cost = now - task.getStartMs();
                if (cost < thresholdMs || !task.getWarned().compareAndSet(false, true)) {
                    return;
                }
                log.error("异步任务执行超过 {}ms（已 {}ms）仍未结束，自动打印现场：pool={}, thread={}, 线程状态={}, 提交方={}\n{}", thresholdMs, cost, task.getPoolName(), thread.getName(), thread.getState(), task.getSubmitter(), formatStack(allStacks.get(thread)));
            });
        }

        private static void logPoolState(double queueWarnRatio) {
            POOLS.forEach((poolName, executor) -> {
                ThreadPoolExecutor pool;
                try {
                    pool = executor.getThreadPoolExecutor();
                } catch (IllegalStateException e) {
                    // 池已关闭（应用停止中），不再输出
                    return;
                }
                int active = pool.getActiveCount();
                int queued = pool.getQueue().size();
                if (active == 0 && queued == 0) {
                    // 完全空闲时不输出，避免把日志刷成噪音
                    return;
                }
                int capacity = queued + pool.getQueue().remainingCapacity();
                String message = "异步池状态：pool={}, poolSize={}, active={}, queue={}/{}, completed={}, 全池运行中任务数={}";
                Object[] args = {poolName, pool.getPoolSize(), active, queued, capacity, pool.getCompletedTaskCount(), RUNNING_TASKS.size()};
                if (queued >= Math.max(1, (long) (capacity * queueWarnRatio))) {
                    log.warn(message, args);
                } else {
                    log.info(message, args);
                }
            });
        }

        private static String formatStack(StackTraceElement[] stack) {
            if (stack == null || stack.length == 0) {
                return "\t（未取到线程栈，可能任务刚好结束）";
            }
            StringBuilder sb = new StringBuilder();
            for (StackTraceElement element : stack) {
                sb.append("\tat ").append(element).append('\n');
            }
            return sb.toString();
        }
    }
}
