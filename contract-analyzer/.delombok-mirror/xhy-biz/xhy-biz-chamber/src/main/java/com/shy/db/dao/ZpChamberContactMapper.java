package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpChamberContact;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ZpChamberContactMapper extends CustomerMapper<ZpChamberContact> {
}