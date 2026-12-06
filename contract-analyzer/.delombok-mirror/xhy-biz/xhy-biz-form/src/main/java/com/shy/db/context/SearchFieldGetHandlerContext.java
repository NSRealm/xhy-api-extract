package com.shy.db.context;

import com.shy.common.bo.FieldSearchConditionBo;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.exception.BizException;
import com.shy.db.spi.handler.SearchFieldGetHandler;
import com.shy.common.vo.SearchFieldVo;


import org.springframework.context.ApplicationContext;
import javax.annotation.Resource;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.ApplicationListener;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @Description 获取动态表头的表单字段
 * @createTime 2026年05月12日 15:35:00
 */
@Component
public class SearchFieldGetHandlerContext implements ApplicationListener<ContextRefreshedEvent> {

    @Resource
    private ApplicationContext applicationContext;

    private Map<SubjectEnum, SearchFieldGetHandler> handlerMap;

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        // 只处理本 Bean 所在上下文的事件：子上下文（Feign 等）也会触发刷新，此时主上下文可能仍在初始化，
        // getBeansOfType 会拿到不全的 Bean 快照；刷新后收集可保证集合完整（xhy Bean 循环依赖治理 #4049）
        if (event.getApplicationContext() != applicationContext) {
            return;
        }
        Map<String, SearchFieldGetHandler> beans = applicationContext.getBeansOfType(SearchFieldGetHandler.class);
        handlerMap = new HashMap<>();
        for (Map.Entry<String, SearchFieldGetHandler> entry : beans.entrySet()) {
            SearchFieldGetHandler handler = entry.getValue();
            for (SubjectEnum subjectEnum : handler.subjectTypes()) {
                handlerMap.put(subjectEnum, handler);
            }
        }
    }

    public List<SearchFieldVo> getSearchFields(Integer shId, Integer subjectType, Long subjectId) {
        SubjectEnum subjectEnum = SubjectEnum.getByType(subjectType);
        if (!handlerMap.containsKey(subjectEnum)) {
            throw new BizException("不支持该列表类型");
        }

        return handlerMap.get(subjectEnum).getSearchField(shId,subjectId,subjectType);
    }

    public List<FieldSearchConditionBo> getConditions(Integer shId, Integer subjectType, Long subjectId, List<FieldSearchConditionBo> conditionList) {
        SubjectEnum subjectEnum = SubjectEnum.getByType(subjectType);
        if (!handlerMap.containsKey(subjectEnum)) {
            throw new BizException("不支持该列表类型");
        }

        return handlerMap.get(subjectEnum).getConditions(shId, subjectId, conditionList);
    }

    public List<Object> getEnableSearchList(Integer shId, Integer subjectType, List<Long> subjectIds) {
        SubjectEnum subjectEnum = SubjectEnum.getByType(subjectType);
        if (!handlerMap.containsKey(subjectEnum)) {
            throw new BizException("不支持该列表类型");
        }

        return handlerMap.get(subjectEnum).getEnableSearchList(shId, subjectIds);
    }
}
