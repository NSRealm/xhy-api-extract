package com.shy.db.notice.handler;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import com.shy.common.util.OptimizedCombinationPermutationGenerator;
import com.shy.db.notice.NoticeHandler;
import com.shy.db.notice.NoticeParam;
import org.springframework.context.ApplicationContext;
import javax.annotation.Resource;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description
 * @createTime 2023年10月17日 11:25:00
 */
@Component
public class CompositeNoticeHandler implements ApplicationListener<ContextRefreshedEvent>, NoticeHandler {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(CompositeNoticeHandler.class);
    @Resource
    private ApplicationContext applicationContext;
    private Map<String, List<NoticeHandler>> listMap = null;

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        // 只处理本 Bean 所在上下文的事件：子上下文（Feign 等）也会触发刷新，此时主上下文可能仍在初始化，
        // getBeansOfType 会拿到不全的 Bean 快照；刷新后收集可保证集合完整（xhy Bean 循环依赖治理 #4049）
        if (event.getApplicationContext() != applicationContext) {
            return;
        }
        Map<String, NoticeHandler> map = applicationContext.getBeansOfType(NoticeHandler.class);
        Map<Integer, NoticeHandler> handlerMap = map.values().stream().collect(Collectors.toMap(NoticeHandler::sortOrder, e -> e));
        List<List<Integer>> allOrders = OptimizedCombinationPermutationGenerator.getAllCombinationsWithPermutations(new int[] {1, 2, 3, 4});
        listMap = allOrders.stream().collect(Collectors.toMap(e -> e.stream().map(String::valueOf).collect(Collectors.joining()), e -> e.stream().map(handlerMap::get).collect(Collectors.toList())));
    }

    @Override
    public Integer notice(NoticeParam param) {
        List<NoticeHandler> noticeHandlers = listMap.get(param.getChamber().getNoticeOrder());
        for (NoticeHandler handler : noticeHandlers) {
            Integer res;
            try {
                res = handler.notice(param);
            } catch (Exception e) {
                log.error(e.getMessage());
                res = -1;
            }
            if (res > 0) {
                return res;
            }
        }
        return -1;
    }

    @Override
    public Integer sortOrder() {
        return 0;
    }
}
