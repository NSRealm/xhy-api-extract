package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.TkOrganizationJob;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TkOrganizationJobMapper extends CustomerMapper<TkOrganizationJob> {
}