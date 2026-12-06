package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.shy.db.dao.ZpExpertInfoMapper;
import com.shy.db.entity.ZpExpertInfo;
import com.shy.db.service.ExpertQueryService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ExpertQueryServiceImpl implements ExpertQueryService {

    /** 与 {@code ExpertStatusEnum.NORMAL} 一致 */
    private static final int EXPERT_STATUS_NORMAL = 0;

    @Autowired
    private ZpExpertInfoMapper expertInfoMapper;

    @Override
    public Map<Long, ZpExpertInfo> getExpertMapByUserIds(List<Long> userIds) {
        if (CollUtil.isEmpty(userIds)) {
            return new HashMap<>(0);
        }
        ZPExample example = new ZPExample(ZpExpertInfo.class);
        example.or().andIn("userId", userIds).andEqualTo("deleted", 0).andEqualTo("status", EXPERT_STATUS_NORMAL);
        return expertInfoMapper.selectByExample(example).stream()
                .collect(Collectors.toMap(ZpExpertInfo::getUserId, e -> e, (a, b) -> a));
    }

    @Override
    public Map<Long, ZpExpertInfo> getExpertInfoMapByIds(List<Long> expertIds) {
        if (CollUtil.isEmpty(expertIds)) {
            return new HashMap<>(0);
        }
        // 条件与 ExpertCoreService#getExpertInfoMapByIds 逐字一致（原实现未带 shId/deleted 过滤，此处保持不改变行为）
        ZPExample example = new ZPExample(ZpExpertInfo.class);
        example.or().andIn("id", expertIds);
        return expertInfoMapper.selectByExample(example).stream()
                .collect(Collectors.toMap(ZpExpertInfo::getId, e -> e));
    }
}
