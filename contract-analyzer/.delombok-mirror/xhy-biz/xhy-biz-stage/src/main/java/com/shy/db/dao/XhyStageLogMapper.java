package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyStageLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 阶段流操作留痕（xhy_stage_log）：增删改查走 tk-MyBatis 通用方法，无自定义 SQL。
 */
@Mapper
public interface XhyStageLogMapper extends CustomerMapper<XhyStageLog> {
}
