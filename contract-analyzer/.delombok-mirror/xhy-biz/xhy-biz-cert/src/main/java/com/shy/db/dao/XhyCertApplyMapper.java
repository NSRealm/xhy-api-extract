package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyCertApply;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface XhyCertApplyMapper extends CustomerMapper<XhyCertApply> {
    List<XhyCertApply> getApplyRecordsByShId(@Param("shId") Integer shId);

    List<XhyCertApply> getApplyRecordsByMcId(@Param("shId") Integer shId, @Param("userId") Long userId, @Param("mcId") Long mcId);
}
