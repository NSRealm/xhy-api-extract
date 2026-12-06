package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpChamberAccountInfo;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ZpChamberAccountInfoMapper extends CustomerMapper<ZpChamberAccountInfo> {
}