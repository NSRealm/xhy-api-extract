package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyStage;
import org.apache.ibatis.annotations.Mapper;

/**
 * 阶段定义（xhy_stage）：增删改查走 tk-MyBatis 通用方法，无自定义 SQL。
 */
@Mapper
public interface XhyStageMapper extends CustomerMapper<XhyStage> {
}
