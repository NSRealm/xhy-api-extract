package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyPointRelation;
import org.apache.ibatis.annotations.Param;

public interface XhyPointRelationMapper extends CustomerMapper<XhyPointRelation> {
    void clearPointRelation(@Param("subjectId") Long subjectId, @Param("type") Integer type);
}