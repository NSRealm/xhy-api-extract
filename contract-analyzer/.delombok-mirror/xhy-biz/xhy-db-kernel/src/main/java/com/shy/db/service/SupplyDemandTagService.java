package com.shy.db.service;

import com.shy.db.entity.ZpSupplyDemandTag;

import java.util.List;

public interface SupplyDemandTagService {

    void deleteAllTagById(Long id);

    void processTagItems(Long id, Integer shId, String ids);

    List<ZpSupplyDemandTag> getBySupplyDemandId(Integer shId, Long id);

    List<ZpSupplyDemandTag> getSdTagsByTagId(Integer shId, Integer tagId);

    void addSdTags(String supplyTagIds, Long sdId, Integer shId);
}
