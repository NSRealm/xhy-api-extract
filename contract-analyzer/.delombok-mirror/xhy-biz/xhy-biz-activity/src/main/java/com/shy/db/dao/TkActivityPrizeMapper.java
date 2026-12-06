package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.TkActivityPrize;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface TkActivityPrizeMapper extends CustomerMapper<TkActivityPrize> {

    Integer selectBatchLotteryById(@Param("shId") Integer shId, @Param("id") Integer id);

    void updateSortOder(@Param("shId") Integer shId, @Param("activityId") Integer activityId, @Param("sortOrder") Integer sortOrder, @Param("order") Integer order);

    void setWorthNull(@Param("id") Integer id);

    //    TkActivityPrize getUpOrDownLine(@Param("shId")Integer shId, @Param("activityId")Integer activityId, @Param("sortOrder")Integer sortOrder, @Param("upDown")Integer upDown);
}