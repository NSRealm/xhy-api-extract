package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpMemberServiceType;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ZpMemberServiceTypeMapper extends CustomerMapper<ZpMemberServiceType> {
}
