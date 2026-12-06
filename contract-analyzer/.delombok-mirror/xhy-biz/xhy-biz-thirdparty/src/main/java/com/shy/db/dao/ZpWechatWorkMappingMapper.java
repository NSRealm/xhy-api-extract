package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpWechatWorkMapping;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ZpWechatWorkMappingMapper extends CustomerMapper<ZpWechatWorkMapping> {

    List<ZpWechatWorkMapping> findNoMapping(@Param("shId") Integer shId);
}