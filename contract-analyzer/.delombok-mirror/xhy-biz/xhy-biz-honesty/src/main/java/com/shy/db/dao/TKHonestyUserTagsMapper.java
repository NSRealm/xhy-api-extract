package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.TKHonestyUserTags;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TKHonestyUserTagsMapper extends CustomerMapper<TKHonestyUserTags> {
}