package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpCompanyContent;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ZpCompanyContentMapper extends CustomerMapper<ZpCompanyContent> {
}
