package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyAdminUserRole;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface XhyAdminUserRoleMapper extends CustomerMapper<XhyAdminUserRole> {
}