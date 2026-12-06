package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpMinaBoxCategory;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ZpMinaBoxCategoryMapper extends CustomerMapper<ZpMinaBoxCategory> {
}