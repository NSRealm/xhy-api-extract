package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyListColumnConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface XhyColumnConfigMapper extends CustomerMapper<XhyListColumnConfig> {
    void recoverDefault(@Param("shId") Integer shId, @Param("subjectId") Long subjectId, @Param("subType") Integer subType, @Param("listType") Integer listType);
}
