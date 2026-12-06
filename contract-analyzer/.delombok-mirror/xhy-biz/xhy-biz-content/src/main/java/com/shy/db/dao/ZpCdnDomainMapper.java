package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpCdnDomain;
import org.apache.ibatis.annotations.Mapper;


@Mapper
public interface ZpCdnDomainMapper extends CustomerMapper<ZpCdnDomain> {
}