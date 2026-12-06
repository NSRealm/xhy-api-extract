package com.shy.db.process.pipeline.meta;

import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ProcessMetadataProvider 注册中心。
 * <p>
 * 改为「容器刷新完成后收集」而不是构造期注入 {@code List<ProcessMetadataProvider>}：
 * 各业务域的 Provider 依赖本域 Service，而这些 Service 正是流程的调用方（依赖 ProcessApplicationService），
 * 构造期注入会让流程核心与各业务域互相等待、形成 Bean 环。
 * 收集时点仍在启动过程内（容器刷新完成回调），Provider 依旧是启动即建的单例，运行期行为不变
 * （xhy Bean 循环依赖治理 #4049）。
 *
 * @author lxl
 * @since 2026-06-16
 */
@Component
public class ProcessMetadataRegistry implements ApplicationListener<ContextRefreshedEvent> {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ProcessMetadataRegistry.class);
    /**
     * 按流程类型索引的 Provider（容器刷新完成后填充）
     */
    private final Map<Integer, ProcessMetadataProvider> map = new ConcurrentHashMap<>();
    @Resource
    private ApplicationContext applicationContext;

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        // 只处理本 Bean 所在上下文的事件：子上下文（Feign 等）也会触发刷新，此时主上下文可能仍在初始化，
        // getBeansOfType 会拿到不全的 Bean 快照（日志里见过 0→1→10→14 逐步增长）
        if (event.getApplicationContext() != applicationContext) {
            return;
        }
        // 每次刷新都重建，保证与容器内实际 Provider 一致（幂等）
        map.clear();
        for (ProcessMetadataProvider p : applicationContext.getBeansOfType(ProcessMetadataProvider.class).values()) {
            map.put(p.processType(), p);
        }
        log.info("ProcessMetadataRegistry 初始化完成，共注册 {} 个 Provider", map.size());
    }

    public ProcessMetadataProvider get(int processType) {
        return map.get(processType);
    }
}
