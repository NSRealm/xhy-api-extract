package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyFormPage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface XhyFormPageMapper extends CustomerMapper<XhyFormPage> {
    Integer getPageMaxSort(@Param("shId") Integer shId, @Param("formId") Long formId);

    void clearNodeId(@Param("id") Long id);
}
