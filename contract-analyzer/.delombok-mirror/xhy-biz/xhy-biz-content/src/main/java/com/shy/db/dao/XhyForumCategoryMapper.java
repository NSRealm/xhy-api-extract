package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyForumCategory;
import org.apache.ibatis.annotations.Mapper;

/**
 * 板块分类数据访问接口
 * 提供板块分类的增删改查操作
 *
 * @author shy
 * @since 2024-04-29
 */
@Mapper
public interface XhyForumCategoryMapper extends CustomerMapper<XhyForumCategory> {
}
