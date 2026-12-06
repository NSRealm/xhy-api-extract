package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyTagGroup;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface XhyTagGroupMapper extends CustomerMapper<XhyTagGroup> {

    Integer getMaxSort(@Param("shId") Integer shId);
}
