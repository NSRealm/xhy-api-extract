package com.shy.db.service.impl;

import com.shy.db.dao.ZpActivityOrganizersConfigMapper;
import com.shy.db.entity.ZpActivityOrganizersConfig;
import com.shy.db.service.ActivityOrganizersConfigService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class ActivityOrganizersConfigServiceImpl implements ActivityOrganizersConfigService {
    @Autowired
    private ZpActivityOrganizersConfigMapper organizersConfigMapper;

    @Override
    public void logicDeleteByActivityId(Integer shId, Integer activityId) {
        ZPExample example = new ZPExample(ZpActivityOrganizersConfig.class);
        example.or().andEqualTo("shId", shId).andEqualTo("activityId", activityId).andEqualTo("deleted", 0);
        List<ZpActivityOrganizersConfig> organizersConfigs = organizersConfigMapper.selectByExample(example);
        organizersConfigs.forEach(e -> organizersConfigMapper.logicDeleteById(e.getId()));
    }

    @Override
    public void batchInsert(List<ZpActivityOrganizersConfig> organizersConfigs) {
        Date date = new Date();
        List<ZpActivityOrganizersConfig> configs = organizersConfigs.stream().filter(e -> e.getOrganizersName() != null).collect(Collectors.toList());
        configs.forEach(e -> {
            e.setCreateTime(date);
            e.setUpdateTime(date);
            e.setDeleted((short) 0);
        });
        organizersConfigMapper.batchInsertSelective(configs);
    }

    @Override
    public List<ZpActivityOrganizersConfig> getAllByActivityId(Integer shId, Integer activityId) {
        ZPExample example = new ZPExample(ZpActivityOrganizersConfig.class);
        example.or().andEqualTo("shId", shId).andEqualTo("activityId", activityId).andEqualTo("deleted", 0);
        List<ZpActivityOrganizersConfig> organizersConfigs = organizersConfigMapper.selectByExample(example);
        return organizersConfigs.stream()
                .filter(e -> e.getSortOrder() != null && e.getOrganizersName() != null && e.getType() != null)
                .sorted(Comparator
                        .comparing(ZpActivityOrganizersConfig::getType)
                        .thenComparing(ZpActivityOrganizersConfig::getSortOrder))
                .collect(Collectors.toList());
    }

    @Override
    public void batchUpdate(Integer shId, Integer activityId, List<ZpActivityOrganizersConfig> organizersConfigs) {
        List<ZpActivityOrganizersConfig> configs = getAllByActivityId(shId, activityId);
        List<Integer> oldIds = configs.stream().map(ZpActivityOrganizersConfig::getId).collect(Collectors.toList());
        List<Integer> newIds = organizersConfigs.stream().filter(Objects::nonNull).map(ZpActivityOrganizersConfig::getId).collect(Collectors.toList());
        oldIds.forEach(e -> {
            if (!newIds.contains(e)) {
                organizersConfigMapper.logicDeleteById(e);
            }
        });
        Date date = new Date();
        for (ZpActivityOrganizersConfig organizersConfig : organizersConfigs) {
            if (organizersConfig.getId() != null) {
                if (organizersConfig.getOrganizersName() == null) {
                    organizersConfigMapper.logicDeleteById(organizersConfig.getId());
                }
                organizersConfig.setUpdateTime(date);
                organizersConfigMapper.updateByPrimaryKeySelective(organizersConfig);
            } else {
                if (organizersConfig.getOrganizersName() != null) {
                    organizersConfig.setCreateTime(date);
                    organizersConfig.setUpdateTime(date);
                    organizersConfig.setDeleted((short) 0);
                    organizersConfigMapper.insertSelective(organizersConfig);
                }
            }
        }
    }

    @Override
    public void removeByActivityId(Integer shId, Integer activityId) {
        List<ZpActivityOrganizersConfig> configs = getAllByActivityId(shId, activityId);
        if (configs != null && configs.size() > 0) {
            for (ZpActivityOrganizersConfig config : configs) {
                organizersConfigMapper.logicDeleteById(config.getId());
            }
        }
    }
}
