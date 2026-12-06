package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.TkSubscribeTemplate;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TkSubscribeTemplateMapper extends CustomerMapper<TkSubscribeTemplate> {
}