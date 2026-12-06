package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyCertClassificationField;
import org.apache.ibatis.annotations.Mapper;

/**
 * 证书分类级字段显示配置 Mapper（基础 CRUD 由 tk-MyBatis 提供，无自定义 SQL）
 */
@Mapper
public interface XhyCertClassificationFieldMapper extends CustomerMapper<XhyCertClassificationField> {
}
