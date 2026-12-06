package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.TkUserWxacode;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TkUserWxacodeMapper extends CustomerMapper<TkUserWxacode> {
}