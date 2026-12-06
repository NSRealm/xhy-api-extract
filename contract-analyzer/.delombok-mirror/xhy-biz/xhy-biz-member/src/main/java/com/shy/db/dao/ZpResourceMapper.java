package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpResource;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ZpResourceMapper extends CustomerMapper<ZpResource> {
}
