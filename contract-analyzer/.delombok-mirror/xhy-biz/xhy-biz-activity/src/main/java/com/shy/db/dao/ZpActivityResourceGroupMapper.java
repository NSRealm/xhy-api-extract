package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpActivityResourceGroup;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @author jwb
 */
@Mapper
public interface ZpActivityResourceGroupMapper extends CustomerMapper<ZpActivityResourceGroup> {

    Integer getMaxSort(@Param("activityId") Integer activityId, @Param("resourceId") Integer resourceId);

    void updateTableOrder(@Param("activityId") Integer activityId, @Param("sortOrder") Integer sortOrder,
                          @Param("resourceId") Integer resourceId);

    int getSeatNumByActivityId(@Param("activityId") Integer activityId, @Param("resourceId") Integer resourceId);

    void updateSortByActivityId(@Param("activityId") Integer activityId, @Param("sortOrder") Integer sortOrder, @Param("resourceId") Integer resourceId);

}