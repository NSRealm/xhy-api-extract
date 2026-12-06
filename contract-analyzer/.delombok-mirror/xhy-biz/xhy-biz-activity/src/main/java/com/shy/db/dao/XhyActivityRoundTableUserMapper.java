package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyActivityRoundTableUser;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface XhyActivityRoundTableUserMapper extends CustomerMapper<XhyActivityRoundTableUser> {
}