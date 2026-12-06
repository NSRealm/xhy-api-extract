package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpMemberSession;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ZpMemberSessionMapper extends CustomerMapper<ZpMemberSession> {
}
