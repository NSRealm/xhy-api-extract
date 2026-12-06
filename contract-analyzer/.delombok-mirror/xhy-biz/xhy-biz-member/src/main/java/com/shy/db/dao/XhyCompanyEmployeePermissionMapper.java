package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyCompanyEmployeePermission;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface XhyCompanyEmployeePermissionMapper extends CustomerMapper<XhyCompanyEmployeePermission> {
}