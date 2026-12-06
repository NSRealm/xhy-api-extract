package com.shy.db.process.pipeline;

import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.db.spi.process.ProcessCallbackSpi;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ProcessCallbackSpi 注册中心：按 processType 查找回调实现。
 * <p>
 * 改为「容器刷新完成后收集」而不是构造期注入 {@code List<ProcessCallbackSpi>}：回调实现在各业务域，
 * 其依赖的业务 Service 正是流程的调用方（依赖 ProcessApplicationService），构造期注入会形成 Bean 环；
 * 回调依旧是启动即建的单例，运行期行为不变（xhy Bean 循环依赖治理 #4049）。
 *
 * @author lxl
 * @since 2026-06-15
 */
@Component
public class ProcessCallbackRegistry implements ApplicationListener<ContextRefreshedEvent> {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ProcessCallbackRegistry.class);
    /**
     * 按流程类型索引的回调（容器刷新完成后填充）
     */
    private final Map<Integer, ProcessCallbackSpi> map = new ConcurrentHashMap<>();
    @Resource
    private ApplicationContext applicationContext;

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        // 只处理本 Bean 所在上下文的事件：子上下文（Feign 等）也会触发刷新，此时主上下文可能仍在初始化，
        // getBeansOfType 会拿到不全的 Bean 快照（日志里见过 0→1→10→14 逐步增长）
        if (event.getApplicationContext() != applicationContext) {
            return;
        }
        // 每次刷新都重建，保证与容器内实际回调一致（幂等）
        map.clear();
        for (ProcessCallbackSpi cb : applicationContext.getBeansOfType(ProcessCallbackSpi.class).values()) {
            ProcessCallbackSpi existing = map.put(cb.processType(), cb);
            if (existing != null) {
                log.warn("ProcessCallbackSpi 重复注册 type={}: {} 被 {} 覆盖", cb.processType(), existing.getClass().getSimpleName(), cb.getClass().getSimpleName());
            }
        }
        log.info("ProcessCallbackRegistry 初始化完成，共注册 {} 个回调", map.size());
    }

    public ProcessCallbackSpi get(int processType) {
        return map.getOrDefault(processType, ProcessTypeEnum.OA_APPLY::getType);
    }
}
