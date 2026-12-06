package com.shy.db.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 5.10.0 数据迁移：历史学员回填。写入学员表，所以放在培训模块，只给超管迁移接口使用。
 */
@Mapper
public interface TrainingHistoryBackfillMapper {

    /**
     * 5.10.0 数据迁移：培训或考试报名已成功的用户。学时合计不大于 0 的人也要入名单。
     */
    List<Long> listSuccessfulSignUserIds(@Param("shId") Integer shId);

    /**
     * 5.10.0 数据迁移：未删除学时合计大于 0 的用户。合计口径与学员重算 SQL 相同，这里只用来决定谁入名单。
     */
    List<Long> listUserIdsWithPositiveClassHours(@Param("shId") Integer shId);
}
