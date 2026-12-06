package com.shy.db.service.impl;

import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.TKHonestyUserTagsMapper;
import com.shy.db.dao.TKHonestyWxEvaluateMapper;
import com.shy.db.dao.TKHonestyWxTagMapper;
import com.shy.db.entity.TKHonestyUserTags;
import com.shy.db.entity.TKHonestyWxEvaluate;
import com.shy.db.entity.TKHonestyWxTag;
import com.shy.db.service.UserHonestyWxService;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.persistence.Transient;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class UserHonestyWxServiceImpl implements UserHonestyWxService {

    @Resource
    private TKHonestyWxTagMapper honestyWxTagMapper;

    @Resource
    private TKHonestyWxEvaluateMapper honestyWxEvaluateMapper;

    @Resource
    private TKHonestyUserTagsMapper honestyUserTagsMapper;

    @Override
    public List<TKHonestyWxTag> getWxHonestyTagList(Integer shId) {
        ZPExample example = new ZPExample(TKHonestyWxTag.class);
        example.or().andEqualTo("deleted", 0).andEqualTo("shId", shId);

        return honestyWxTagMapper.selectByExample(example);
    }

    @Override
    public Map<String, Object> getUserHonestyWxEvaluateList(Integer shId, Long userId) {
        Map<String, Object> map = new HashMap<>();

        ZPExample example = new ZPExample(TKHonestyWxEvaluate.class);
        example.or().andEqualTo("deleted", 0).andEqualTo("targetUid", userId).andGreaterThan("isLike", 0);
        Integer totalPoint = honestyWxEvaluateMapper.selectCountByExample(example);

        List<TKHonestyUserTags> honestyUserTagsList = getHonestyUserTagsListByUserId(shId, userId);
        // 获取默认标签
        List<TKHonestyWxTag> honestyWxTagList = getWxHonestyTagList(0);
        if (honestyWxTagList == null || honestyWxTagList.isEmpty()) {
            return null;
        }

        if (null == honestyUserTagsList || honestyUserTagsList.isEmpty()) {
            map.put("honestyTotalPoint", totalPoint);
            map.put("honestyTags", null);
            return map;
        }

        for (TKHonestyWxTag tag : honestyWxTagList) {
            if (null == tag) {
                continue;
            }
            tag.setTotal(0);

            for (TKHonestyUserTags item : honestyUserTagsList) {
                if (null == item) {
                    continue;
                }

                if (item.getTagId().equals(tag.getId())) {
                    tag.setTotal(item.getTotal());
                }
            }
        }

        map.put("honestyTotalPoint", totalPoint);
        map.put("honestyTags", honestyWxTagList);
        return map;
    }

    public List<TKHonestyUserTags> getHonestyUserTagsListByUserId(Integer shId, Long userId) {
        ZPExample example = new ZPExample(TKHonestyUserTags.class);
        example.or().andEqualTo("deleted", 0).andEqualTo("userId", userId).andEqualTo("shId", shId);
        return honestyUserTagsMapper.selectByExample(example);
    }

    @Transient
    @Override
    public int addWxUserHonestyEvaluate(TKHonestyWxEvaluate record) {
        Integer shId = record.getShId();
        Long userId = record.getTargetUid();
        record.setId(SequenceUtils.getLongSequence());
        int result = honestyWxEvaluateMapper.insertSelective(record);
        if (1 > result) {
            return 0;
        }

        String tagIds = record.getTags();
        if (StringUtils.isEmpty(tagIds)) {
            return result;
        }

        String[] arrays = tagIds.split(",");
        List<Integer> tagIdsList = new ArrayList<>(java.util.Arrays.asList(arrays)).stream().map(Integer::valueOf).collect(Collectors.toList());
        if (tagIdsList.isEmpty()) {
            return result;
        }

        // 没有记录的直接全部插入数据库
        List<TKHonestyUserTags> userTagsList = getHonestyUserTagsListByUserId(shId, userId);
        if (null == userTagsList || userTagsList.isEmpty()) {
            List<TKHonestyUserTags> userTagsListForInsert = tagIdsToUserTagList(tagIdsList, shId, userId);
            honestyUserTagsMapper.batchInsertSelectiveWithoutGeneratedKeys(userTagsListForInsert);
            return result;
        }

        // 有标签记录了直接更新
        for (TKHonestyUserTags userTag : userTagsList) {
            if (null == userTag) {
                continue;
            }

            for (Integer item : tagIdsList) {
                if (item.equals(userTag.getTagId())) {
                    userTag.setTotal(userTag.getTotal() + 1);
                }
            }
        }
        honestyUserTagsMapper.batchUpdateSelective(userTagsList);

        // 有新的tag时做插入
        List<Integer> userTagIds = userTagsList.stream().map(TKHonestyUserTags::getTagId).collect(Collectors.toList());
        List<Integer> differentTagIds = getDefferentTagIds(tagIdsList, userTagIds);
        if (null == differentTagIds || differentTagIds.isEmpty()) {
            return result;
        }

        List<TKHonestyUserTags> userTagsListForInsert = tagIdsToUserTagList(differentTagIds, shId, userId);
        honestyUserTagsMapper.batchInsertSelectiveWithoutGeneratedKeys(userTagsListForInsert);
        return result;
    }


    public List<TKHonestyUserTags> tagIdsToUserTagList(List<Integer> tagIds, Integer shId, Long userId) {
        List<TKHonestyUserTags> resultList = new ArrayList<>();
        for (Integer tagId : tagIds) {
            if (null == tagId) {
                continue;
            }
            TKHonestyUserTags userTag = new TKHonestyUserTags();
            userTag.setUserId(userId);
            userTag.setDeleted(0);
            userTag.setShId(shId);
            userTag.setTagId(tagId);
            userTag.setId(SequenceUtils.getLongSequence());
            userTag.setTotal(1);
            resultList.add(userTag);
        }

        return resultList;
    }


    public List<Integer> getDefferentTagIds(List<Integer> resourceList, List<Integer> bigList) {
        ArrayList<Integer> resultList = new ArrayList<>();

        for (Integer item : resourceList) {
            if (null == item) {
                continue;
            }
            if (!bigList.contains(item)) {
                resultList.add(item);
            }
        }

        return resultList;
    }


}
