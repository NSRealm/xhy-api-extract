package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyCertAutoGenRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface XhyCertAutoGenRecordMapper extends CustomerMapper<XhyCertAutoGenRecord> {
    void incGeneratedCount(@Param("recordId") Integer recordId);
}
