package com.shy.common.export.factory;

import com.shy.common.export.strategy.ExportTaskStrategy;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 导出任务策略工厂。
 * <p>
 * 改为「容器刷新完成后从上下文收集策略」而不是构造期注入 {@code List<ExportTaskStrategy>}：
 * 各策略分布在各业务域、依赖本域 Service，而部分 Service 会经任务/导出链路反向依赖本工厂，
 * 构造期注入会形成 Bean 环；策略依旧是启动即建的单例，运行期行为不变
 * （xhy Bean 循环依赖治理 #4049）。
 */
@Component
public class ExportTaskStrategyFactory implements ApplicationListener<ContextRefreshedEvent> {

    /** 已注册的导出策略（容器刷新完成后填充） */
    private final List<ExportTaskStrategy> strategies = new ArrayList<>();

    /** 按任务类型索引的策略（容器刷新完成后填充） */
    private final Map<String, ExportTaskStrategy> strategyMap = new ConcurrentHashMap<>();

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
        strategies.clear();
        strategyMap.clear();
        strategies.addAll(applicationContext.getBeansOfType(ExportTaskStrategy.class).values());
        for (ExportTaskStrategy strategy : strategies) {
            strategyMap.put(strategy.getTaskType(), strategy);
        }
    }

    /**
     * 根据任务类型获取策略
     *
     * @param taskType 任务类型
     * @return 策略实例
     */
    public ExportTaskStrategy getStrategy(String taskType) {
        ExportTaskStrategy strategy = strategyMap.get(taskType);
        if (strategy == null) {
            // 尝试通过 supports 方法查找
            for (ExportTaskStrategy s : strategies) {
                if (s.supports(taskType)) {
                    return s;
                }
            }
        }
        return strategy;
    }

    /**
     * 检查是否支持指定的任务类型
     *
     * @param taskType 任务类型
     * @return true支持，false不支持
     */
    public boolean supports(String taskType) {
        return getStrategy(taskType) != null;
    }
}