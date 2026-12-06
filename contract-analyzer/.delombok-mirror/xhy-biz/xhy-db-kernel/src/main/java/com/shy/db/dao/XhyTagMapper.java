package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyTag;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface XhyTagMapper extends CustomerMapper<XhyTag> {
}
