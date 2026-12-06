package com.shy.db.process.pipeline;

import com.shy.db.process.pipeline.spi.FeeCheckSpi;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * FeeCheckSpi 注册中心。
 * <p>
 * 改为「容器刷新完成后收集」而不是构造期注入 {@code List<FeeCheckSpi>}：缴费判断策略依赖各业务域 Service，
 * 而这些 Service 正是流程的调用方（依赖 ProcessApplicationService），构造期注入会形成 Bean 环；
 * 策略依旧是启动即建的单例，运行期行为不变（xhy Bean 循环依赖治理 #4049）。
 *
 * @author lxl
 * @since 2026-06-16
 */
@Component
public class FeeCheckRegistry implements ApplicationListener<ContextRefreshedEvent> {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(FeeCheckRegistry.class);
    /**
     * 按流程类型索引的缴费判断策略（容器刷新完成后填充）
     */
    private final Map<Integer, FeeCheckSpi> map = new ConcurrentHashMap<>();
    @Resource
    private ApplicationContext applicationContext;

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        // 只处理本 Bean 所在上下文的事件：子上下文（Feign 等）也会触发刷新，此时主上下文可能仍在初始化，
        // getBeansOfType 会拿到不全的 Bean 快照（日志里见过 0→1→10→14 逐步增长）
        if (event.getApplicationContext() != applicationContext) {
            return;
        }
        // 每次刷新都重建，保证与容器内实际策略一致（幂等）
        map.clear();
        for (FeeCheckSpi spi : applicationContext.getBeansOfType(FeeCheckSpi.class).values()) {
            map.put(spi.processType(), spi);
        }
        log.info("FeeCheckRegistry 初始化完成，共注册 {} 个缴费判断策略", map.size());
    }

    public FeeCheckSpi get(int processType) {
        return map.get(processType);
    }
}
