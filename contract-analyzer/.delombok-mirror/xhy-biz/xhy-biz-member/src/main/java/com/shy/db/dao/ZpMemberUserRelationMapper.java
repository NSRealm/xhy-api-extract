package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpMemberUserRelation;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ZpMemberUserRelationMapper extends CustomerMapper<ZpMemberUserRelation> {
}
