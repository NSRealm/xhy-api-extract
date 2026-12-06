package com.shy.db.context;

import com.shy.common.enums.SubjectSearchEnum;
import com.shy.common.exception.BizException;
import com.shy.db.spi.handler.SubjectSearchHandler;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 主体搜索处理器上下文：按主体类型取 {@link SubjectSearchHandler}。
 * <p>
 * 改为「容器刷新完成后收集」而不是构造期注入 {@code Map<String, SubjectSearchHandler>}：
 * 各处理器依赖本域业务 Service，而这些 Service 会经权限/会员等链路回到依赖本上下文的 Service，
 * 构造期注入会形成 Bean 环；处理器依旧是启动即建的单例，运行期行为不变
 * （xhy Bean 循环依赖治理 #4049）。
 */
@Component
@Order()
public class SubjectSearchContext implements ApplicationListener<ContextRefreshedEvent> {

    /** 按主体类型 key 索引的搜索处理器（容器刷新完成后填充） */
    private final Map<String, SubjectSearchHandler> map = new ConcurrentHashMap<>();

    @Resource
    private ApplicationContext applicationContext;

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        // 只处理本 Bean 所在上下文的事件：子上下文（Feign 等）也会触发刷新，此时主上下文可能仍在初始化，
        // getBeansOfType 会拿到不全的 Bean 快照
        if (event.getApplicationContext() != applicationContext) {
            return;
        }
        // 每次刷新都重建，保证与容器内实际处理器一致（幂等）
        map.clear();
        map.putAll(applicationContext.getBeansOfType(SubjectSearchHandler.class));
    }

    public SubjectSearchHandler getSubjectSearchHandler(SubjectSearchEnum subjectType) {
        if (!map.containsKey(subjectType.getKey())) {
            throw new BizException("不支持搜索该类型");
        }
        return map.get(subjectType.getKey());
    }
}
