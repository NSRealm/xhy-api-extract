package com.shy.common.config;

import com.shy.common.event.InvokeAsync;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.ApplicationEventMulticaster;
import org.springframework.context.event.SimpleApplicationEventMulticaster;
import org.springframework.core.ResolvableType;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import java.util.concurrent.Executor;

/**
 * @author lxl
 * @Description 自定义spring事件监听传播类配置
 */
@Configuration
public class EventConfig {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(EventConfig.class);

    /**
     * 事件多播器绑定通知池（显式按 bean 名注入）。
     * 加 @Qualifier 的原因：后续按业务拆池（通知 / 导出·生图 / ES / 日志）后，
     * 按类型注入 ThreadPoolTaskExecutor 会出现多个候选而启动失败；这里固定用 taskExecutor，
     * 保证"提交后发通知"的事件始终落在通知池，不被重活任务挤占。
     */
    @Bean
    public ApplicationEventMulticaster applicationEventMulticaster(@Qualifier("taskExecutor") ThreadPoolTaskExecutor executor) {
        SimpleApplicationEventMulticaster multicaster = new SimpleApplicationEventMulticaster() {
            @Override
            public void multicastEvent(ApplicationEvent event, ResolvableType eventType) {
                ResolvableType type = (eventType != null ? eventType : ResolvableType.forInstance(event));
                Executor executor = getTaskExecutor();
                //实现标识接口InvokeAsync的事件将使用异步方式执行事件监听
                boolean invokeAsync = event instanceof InvokeAsync;
                for (ApplicationListener<?> listener : getApplicationListeners(event, type)) {
                    if (executor != null && invokeAsync) {
                        executor.execute(() -> invokeListener(listener, event));
                    } else {
                        invokeListener(listener, event);
                    }
                }
            }
        };
        multicaster.setTaskExecutor(executor);
        return multicaster;
    }
}
