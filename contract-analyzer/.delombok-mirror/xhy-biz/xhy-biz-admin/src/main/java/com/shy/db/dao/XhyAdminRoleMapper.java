package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyAdminRole;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface XhyAdminRoleMapper extends CustomerMapper<XhyAdminRole> {
}