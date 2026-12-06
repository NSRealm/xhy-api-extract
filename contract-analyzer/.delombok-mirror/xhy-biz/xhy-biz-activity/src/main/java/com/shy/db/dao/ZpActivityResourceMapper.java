package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpActivityResource;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ZpActivityResourceMapper extends CustomerMapper<ZpActivityResource> {
}