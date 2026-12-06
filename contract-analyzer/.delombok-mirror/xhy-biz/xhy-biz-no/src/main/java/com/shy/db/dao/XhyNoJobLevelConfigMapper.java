package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyNoJobLevelConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface XhyNoJobLevelConfigMapper extends CustomerMapper<XhyNoJobLevelConfig> {

    /**
     * 按 (协会, 规则, 分支机构) 读取分支计数行
     */
    XhyNoJobLevelConfig selectByBranchId(@Param("shId") Integer shId, @Param("noId") Integer noId,
                                         @Param("branchId") Integer branchId);

    /**
     * 按 (协会, 规则, 分支机构) **加锁**读取分支计数行：行不存在时锁住索引间隙，
     * 让并发的"首次建行"串行化（本表没有唯一键，靠这个保证 (no_id, branch_id) 唯一）
     */
    XhyNoJobLevelConfig lockByBranchId(@Param("shId") Integer shId, @Param("noId") Integer noId,
                                       @Param("branchId") Integer branchId);

    /**
     * 分支计数行原子自增（并发取号用）
     */
    int incrBranchCurrentValue(@Param("shId") Integer shId, @Param("noId") Integer noId,
                               @Param("branchId") Integer branchId, @Param("inc") int inc);

    /**
     * 职级维度计数行原子自增（会员编号「递增-会员职级」用；带最大值上限，超上限时影响 0 行、不消耗号）
     */
    int incrJobLevelCurrentValue(@Param("shId") Integer shId, @Param("noId") Integer noId,
                                 @Param("jobLevelId") Integer jobLevelId, @Param("inc") int inc);

    /**
     * 分类维度计数行原子自增（会员编号「递增-分类」用；带最大值上限，超上限时影响 0 行、不消耗号）
     */
    int incrTagCurrentValue(@Param("shId") Integer shId, @Param("noId") Integer noId,
                            @Param("tagId") Long tagId, @Param("inc") int inc);
}