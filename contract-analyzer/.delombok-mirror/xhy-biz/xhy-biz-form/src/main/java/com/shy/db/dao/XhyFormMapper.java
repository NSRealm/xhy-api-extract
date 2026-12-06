package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyForm;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface XhyFormMapper extends CustomerMapper<XhyForm> {
}
