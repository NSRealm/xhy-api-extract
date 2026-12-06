package com.shy.db.service;

import com.shy.db.entity.XhyNoJobLevelConfig;

import java.util.List;

/**
 * @author : zhaoli
 * @version : 1.0
 * @apiNote :
 */
public interface XhyNoConfigService {

    XhyNoJobLevelConfig findByJobLevelId(Integer shId, Integer certNoId, Integer jobLevelId);

    XhyNoJobLevelConfig findByTagId(Integer shId, Integer certNoId, Long tagId);

    List<XhyNoJobLevelConfig> findByNoId(Integer shId, Integer certNoId);

    void batchUpdateSelective(List<XhyNoJobLevelConfig> increaseConfigList);

    void deleteByNoId(Integer shId, Integer certNoId);

    void batchInsertSelective(List<XhyNoJobLevelConfig> notHasIdList);

    List<XhyNoJobLevelConfig> getNoJobLevelListByIds(Integer shId, List<Integer> ids);

    void updateById(XhyNoJobLevelConfig theNoJobLevelConfig);

    /**
     * 按 (协会, 规则, 分支机构) 读取分支计数行（任职编号「递增-按分支机构」用）
     */
    XhyNoJobLevelConfig selectByBranchId(Integer shId, Integer noId, Integer branchId);

    /**
     * 按 (协会, 规则, 分支机构) **加锁**读取分支计数行（首次建行的间隙锁串行化用）
     */
    XhyNoJobLevelConfig lockByBranchId(Integer shId, Integer noId, Integer branchId);

    /**
     * 新增分支计数行
     */
    void insertBranchConfig(XhyNoJobLevelConfig branchConfig);
}

