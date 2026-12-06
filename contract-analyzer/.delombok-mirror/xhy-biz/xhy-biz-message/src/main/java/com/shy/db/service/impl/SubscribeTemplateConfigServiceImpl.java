package com.shy.db.service.impl;

import com.shy.db.dao.TkSubscribeTemplateMapper;
import com.shy.db.entity.TkSubscribeTemplate;
import com.shy.db.enums.SubscribeTemplateEnum;
import com.shy.db.service.SubscribeTemplateConfigService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SubscribeTemplateConfigServiceImpl implements SubscribeTemplateConfigService {

    @Autowired
    private TkSubscribeTemplateMapper templateMapper;

    @Override
    public TkSubscribeTemplate getTemplateIdByScenarioId(Integer shId, Integer scenarioId) {
        Example example = new Example(TkSubscribeTemplate.class);
        example.createCriteria()
                .andEqualTo("shId", shId)
                .andEqualTo("scenarioId", scenarioId)
                .andEqualTo("deleted", 0);
        return templateMapper.selectOneByExample(example);
    }

    @Override
    public List<TkSubscribeTemplate> getByShId(Integer shId) {
        List<TkSubscribeTemplate> templateList = getSubscribeTemplatesByShId(shId);
        Map<Integer, TkSubscribeTemplate> templateMap = templateList.stream()
                .collect(Collectors.toMap(TkSubscribeTemplate::getScenarioId, e -> e));
        if (templateList.isEmpty() || SubscribeTemplateEnum.values().length != templateMap.size()) {
            for (SubscribeTemplateEnum value : SubscribeTemplateEnum.values()) {
                if (!templateMap.containsKey(value.getScenarioId())) {
                    TkSubscribeTemplate subscribeTemplate = new TkSubscribeTemplate();
                    subscribeTemplate.setShId(shId);
                    subscribeTemplate.setDeleted(0);
                    BeanUtils.copyProperties(value, subscribeTemplate);
                    templateList.add(subscribeTemplate);
                }
            }
        }
        return templateList;
    }

    @Override
    public void submit(List<TkSubscribeTemplate> templates) {
        Integer shId = templates.get(0).getShId();
        List<TkSubscribeTemplate> existTemps = getSubscribeTemplatesByShId(shId);
        if (existTemps.isEmpty()) {
            for (TkSubscribeTemplate template : templates) {
                template.setCreateTime(new Date());
                template.setUpdateTime(new Date());
            }
            templateMapper.batchInsertSelective(templates);
            return;
        }
        Map<Integer, String> tempIdMap = templates.stream()
                .collect(Collectors.toMap(TkSubscribeTemplate::getScenarioId, TkSubscribeTemplate::getTemplateId));
        for (TkSubscribeTemplate subscribeTemplate : existTemps) {
            subscribeTemplate.setTemplateId(tempIdMap.get(subscribeTemplate.getScenarioId()));
        }
        templateMapper.batchUpdateSelective(existTemps);
        if (tempIdMap.size() != existTemps.size()) {
            Map<Integer, TkSubscribeTemplate> existMap = existTemps.stream()
                    .collect(Collectors.toMap(TkSubscribeTemplate::getScenarioId, e -> e));
            for (TkSubscribeTemplate template : templates) {
                if (!existMap.containsKey(template.getScenarioId())) {
                    SubscribeTemplateEnum templateEnum = SubscribeTemplateEnum.getTemplateByScenarioId(template.getScenarioId());
                    if (templateEnum == null) {
                        continue;
                    }
                    TkSubscribeTemplate subscribeTemplate = new TkSubscribeTemplate();
                    subscribeTemplate.setShId(shId);
                    subscribeTemplate.setDeleted(0);
                    subscribeTemplate.setTemplateId(tempIdMap.get(template.getScenarioId()));
                    BeanUtils.copyProperties(templateEnum, subscribeTemplate);
                    templateMapper.insertSelective(subscribeTemplate);
                }
            }
        }
    }

    private List<TkSubscribeTemplate> getSubscribeTemplatesByShId(Integer shId) {
        TkSubscribeTemplate record = new TkSubscribeTemplate();
        record.setShId(shId);
        record.setDeleted(0);
        return templateMapper.select(record);
    }
}
