package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyPointRule;
import org.apache.ibatis.annotations.Param;

public interface XhyPointRuleMapper extends CustomerMapper<XhyPointRule> {
    void cleanScoreLimit(@Param("id") Integer id);
}