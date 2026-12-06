package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyWorksCommission;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

@Mapper
public interface XhyWorksCommissionMapper extends CustomerMapper<XhyWorksCommission> {

    Long getNextIdByCreateTime(@Param("questionnaireId") Integer questionnaireId, @Param("createTime") Date createTime);

    Long getPreIdByCreateTime(@Param("questionnaireId") Integer questionnaireId, @Param("createTime") Date createTime);

    List<XhyWorksCommission> getListOrderByLikes(@Param("shId") Integer shId, @Param("questionnaireId") Integer questionnaireId, @Param("type") Integer type);
}
