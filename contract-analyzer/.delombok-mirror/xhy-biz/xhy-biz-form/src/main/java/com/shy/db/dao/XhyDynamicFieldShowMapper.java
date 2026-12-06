package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyDynamicFieldShow;
import org.apache.ibatis.annotations.Param;

public interface XhyDynamicFieldShowMapper extends CustomerMapper<XhyDynamicFieldShow> {
    Integer maxSortByFieldId(@Param("shId")Integer shId, @Param("formId")Long formId, @Param("location") Integer location);
}