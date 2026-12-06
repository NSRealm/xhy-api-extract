package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpOpenAccount;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ZpOpenAccountMapper extends CustomerMapper<ZpOpenAccount> {
}