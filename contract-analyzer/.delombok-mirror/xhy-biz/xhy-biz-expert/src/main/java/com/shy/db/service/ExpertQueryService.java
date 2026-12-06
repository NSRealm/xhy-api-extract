package com.shy.db.service;

import com.shy.db.entity.ZpExpertInfo;

import java.util.List;
import java.util.Map;

/**
 * 专家只读查询（member 域内，ZpExpertInfo）。
 */
public interface ExpertQueryService {

    Map<Long, ZpExpertInfo> getExpertMapByUserIds(List<Long> userIds);

    /**
     * 按专家 id 批量取专家信息（原 ExpertCoreService#getExpertInfoMapByIds 原样下沉）：
     * ExpertGuideServiceImpl 只用它做展示装配，走本只读服务可断开 ExpertGuideService ⇄ ExpertCoreService 环（#4049 环4）
     */
    Map<Long, ZpExpertInfo> getExpertInfoMapByIds(List<Long> expertIds);
}
