package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.TkPayMch;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TkPayMchMapper extends CustomerMapper<TkPayMch> {

}