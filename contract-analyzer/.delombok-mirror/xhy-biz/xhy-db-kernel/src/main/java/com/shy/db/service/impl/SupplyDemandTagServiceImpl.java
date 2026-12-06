package com.shy.db.service.impl;

import com.shy.common.util.CommonUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.ZpSupplyDemandTagMapper;
import com.shy.db.entity.ZpSupplyDemandTag;
import com.shy.db.service.SupplyDemandTagService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SupplyDemandTagServiceImpl implements SupplyDemandTagService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SupplyDemandTagServiceImpl.class);
    @Autowired
    private ZpSupplyDemandTagMapper demandTagMapper;

    @Override
    public void processTagItems(Long id, Integer shId, String classificationIds) {
        Map<String, String> tagMap = demandTagMapper.getTagBySupplyId(id);
        List<Integer> oldIds = tagMap != null ? CommonUtil.getIdList(tagMap.get("tagId"), ",") : new ArrayList<>();
        List<Integer> newIds = CommonUtil.getIdList(classificationIds, ",");
        List<ZpSupplyDemandTag> adds = newIds.stream().filter(e -> !oldIds.contains(e)).map(e -> {
            ZpSupplyDemandTag tag = new ZpSupplyDemandTag();
            tag.setShId(shId);
            tag.setSupplyDemandId(id);
            tag.setSupplyTagId(e);
            tag.setId(SequenceUtils.getLongSequence());
            return tag;
        }).collect(Collectors.toList());
        if (!adds.isEmpty()) {
            demandTagMapper.batchInsertSelectiveWithoutGeneratedKeys(adds);
        }
        List<Integer> deleteIds = oldIds.stream().filter(e -> !newIds.contains(e)).collect(Collectors.toList());
        if (!deleteIds.isEmpty()) {
            deleteTagByTagIds(deleteIds, id);
        }
    }

    /**
     * 根据商会id 和 供需id 获取供需分类表的记录
     *
     * @param shId 商会id
     * @param supplyDemandId   供需 id
     * @return 供需分类表的记录
     */
    @Override
    public List<ZpSupplyDemandTag> getBySupplyDemandId(Integer shId, Long supplyDemandId) {
        return demandTagMapper.getBySupplyDemandIdWithTagName(shId, supplyDemandId);
    }

    @Override
    public List<ZpSupplyDemandTag> getSdTagsByTagId(Integer shId, Integer tagId) {
        ZPExample tagExample = new ZPExample(ZpSupplyDemandTag.class);
        tagExample.or().andEqualTo("shId", shId).andEqualTo("supplyTagId", tagId).andEqualTo("deleted", 0);
        tagExample.selectProperties("supplyDemandId");
        return demandTagMapper.selectByExample(tagExample);
    }

    @Override
    public void addSdTags(String supplyTagIds, Long sdId, Integer shId) {
        List<Integer> ids = CommonUtil.getIdList(supplyTagIds, ",");
        List<ZpSupplyDemandTag> tagList = ids.stream().map(e -> {
            ZpSupplyDemandTag tag = new ZpSupplyDemandTag();
            tag.setId(SequenceUtils.getLongSequence());
            tag.setSupplyTagId(e);
            tag.setSupplyDemandId(sdId);
            tag.setShId(shId);
            return tag;
        }).collect(Collectors.toList());
        if (!tagList.isEmpty()) {
            demandTagMapper.batchInsertSelectiveWithoutGeneratedKeys(tagList);
        }
    }

    private void deleteTagByTagIds(List<Integer> deleteIds, Long id) {
        ZPExample example = new ZPExample(ZpSupplyDemandTag.class);
        ZpSupplyDemandTag zpSupplyDemandTag = new ZpSupplyDemandTag();
        zpSupplyDemandTag.setDeleted(1);
        example.or().andIn("supplyTagId", deleteIds).andEqualTo("supplyDemandId", id);
        demandTagMapper.updateByExampleSelective(zpSupplyDemandTag, example);
    }

    @Override
    public void deleteAllTagById(Long id) {
        ZPExample example = new ZPExample(ZpSupplyDemandTag.class);
        ZpSupplyDemandTag zpSupplyDemandTag = new ZpSupplyDemandTag();
        zpSupplyDemandTag.setDeleted(1);
        example.or().andEqualTo("supplyDemandId", id);
        demandTagMapper.updateByExampleSelective(zpSupplyDemandTag, example);
    }
}
