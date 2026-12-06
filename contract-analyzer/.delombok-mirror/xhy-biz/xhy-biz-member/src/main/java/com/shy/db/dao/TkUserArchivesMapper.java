package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.TkUserArchives;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TkUserArchivesMapper extends CustomerMapper<TkUserArchives> {
}