package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpActivityLive;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ZpActivityLiveMapper extends CustomerMapper<ZpActivityLive> {
}