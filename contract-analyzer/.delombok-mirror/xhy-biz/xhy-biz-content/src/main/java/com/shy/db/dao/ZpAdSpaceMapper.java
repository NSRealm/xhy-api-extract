package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpAdSpace;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ZpAdSpaceMapper extends CustomerMapper<ZpAdSpace> {

    int getMaxSort(@Param("shId") Integer shId);

    void updateSortByAdd(@Param("shId") Integer shId, @Param("sortOrder") Integer sortOrder);
}