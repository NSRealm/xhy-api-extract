package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyCheckRecord;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface XhyCheckRecordMapper extends CustomerMapper<XhyCheckRecord> {
}
