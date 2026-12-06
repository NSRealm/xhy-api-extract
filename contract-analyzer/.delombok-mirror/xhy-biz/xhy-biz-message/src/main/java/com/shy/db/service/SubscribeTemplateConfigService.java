package com.shy.db.service;

import com.shy.db.entity.TkSubscribeTemplate;

import java.util.List;

/**
 * 订阅模板配置域服务（message 域）。
 */
public interface SubscribeTemplateConfigService {

    TkSubscribeTemplate getTemplateIdByScenarioId(Integer shId, Integer scenarioId);

    List<TkSubscribeTemplate> getByShId(Integer shId);

    void submit(List<TkSubscribeTemplate> templates);
}
