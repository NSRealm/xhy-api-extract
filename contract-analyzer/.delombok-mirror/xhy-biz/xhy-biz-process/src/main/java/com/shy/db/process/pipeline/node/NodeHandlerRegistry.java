package com.shy.db.process.pipeline.node;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.exception.BizException;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import com.shy.db.process.pipeline.ProcessContext;

/**
 * NodeHandler 注册中心：按节点类型查找对应的处理器。
 *
 * <p>改为「容器刷新完成后收集」而不是构造期注入 {@code List<NodeHandler>}：部分 Handler（如分支审核）依赖业务域的
 * SPI 实现，这些实现又会经业务 Service 依赖流程核心（ProcessApplicationService），构造期注入会形成 Bean 环；
 * Handler 依旧是启动即建的单例，重复 nodeType 的校验也仍在启动期执行，运行期行为不变
 * （xhy Bean 循环依赖治理 #4049）。
 *
 * <p>重复的 nodeType 会抛出异常（与旧 ProcessHandlerContext 的静默覆盖不同）。
 *
 * @author lxl
 * @since 2026-06-15
 */
@Component
public class NodeHandlerRegistry implements ApplicationListener<ContextRefreshedEvent> {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(NodeHandlerRegistry.class);
    /**
     * 按节点类型索引的 Handler（容器刷新完成后填充）
     */
    private final Map<ProcessNodeTypeEnum, NodeHandler> map = new ConcurrentHashMap<>();
    @Resource
    private ApplicationContext applicationContext;

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        // 只处理本 Bean 所在上下文的事件：子上下文（Feign 等）也会触发刷新，此时主上下文可能仍在初始化，
        // getBeansOfType 会拿到不全的 Bean 快照（日志里见过 0→1→10→14 逐步增长）
        if (event.getApplicationContext() != applicationContext) {
            return;
        }
        // 每次刷新都重建，保证与容器内实际 Handler 一致（幂等）
        map.clear();
        Map<String, NodeHandler> beans = applicationContext.getBeansOfType(NodeHandler.class);
        if (beans.isEmpty()) {
            log.error("NodeHandlerRegistry 未找到任何 NodeHandler Bean！");
            return;
        }
        for (NodeHandler handler : beans.values()) {
            ProcessNodeTypeEnum type = handler.nodeType();
            NodeHandler existing = map.put(type, handler);
            if (existing != null) {
                throw new IllegalStateException("NodeType " + type.getCode() + " 被多个 NodeHandler 注册：" + existing.getClass().getSimpleName() + " 和 " + handler.getClass().getSimpleName());
            }
        }
        log.info("NodeHandlerRegistry 初始化完成，共注册 {} 个 NodeHandler", map.size());
    }

    /**
     * 根据节点类型码查找 Handler。
     *
     * @param nodeTypeCode 节点类型的 code 值（如 "operation", "memberPay"）
     * @return 对应的 NodeHandler
     * @throws ValidateException 未找到时抛出
     */
    public NodeHandler get(String nodeTypeCode) {
        ProcessNodeTypeEnum type = ProcessNodeTypeEnum.getByCode(nodeTypeCode);
        if (type == null) {
            throw new ValidateException("未知的节点类型: " + nodeTypeCode);
        }
        NodeHandler handler = map.get(type);
        if (handler == null) {
            throw new BizException("节点类型 [" + nodeTypeCode + "] 没有对应的 NodeHandler，请联系管理员！");
        }
        return handler;
    }

    /**
     * 注册的 Handler 数量
     */
    public int size() {
        return map.size();
    }
}
