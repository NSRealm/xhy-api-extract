package com.shy.db.service;

import com.shy.db.entity.ZpActivityOrganizersConfig;

import java.util.List;

public interface ActivityOrganizersConfigService {
    void logicDeleteByActivityId(Integer shId, Integer activityId);

    void batchInsert(List<ZpActivityOrganizersConfig> organizersConfigs);

    List<ZpActivityOrganizersConfig> getAllByActivityId(Integer shId, Integer activityId);

    void batchUpdate(Integer shId, Integer activityId, List<ZpActivityOrganizersConfig> organizersConfigs);

    void removeByActivityId(Integer shId, Integer id);
}
