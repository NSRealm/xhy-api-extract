package com.shy.db.dao;

import com.shy.common.bo.FieldSearchConditionBo;
import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyFieldSearchCondition;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface XhyFieldSearchConditionMapper extends CustomerMapper<XhyFieldSearchCondition> {

    List<XhyFieldSearchCondition> getConditionsWithFieldName(@Param("shId") Integer shId, @Param("subjectId") Long subjectId, @Param("subjectType") Integer subjectType);
}
