package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyCompany;
import org.apache.ibatis.annotations.Mapper;

/**
 * 单位池基础 CRUD（无会籍/组织扩展 SQL）。
 */
@Mapper
public interface XhyCompanyPoolMapper extends CustomerMapper<XhyCompany> {
}
