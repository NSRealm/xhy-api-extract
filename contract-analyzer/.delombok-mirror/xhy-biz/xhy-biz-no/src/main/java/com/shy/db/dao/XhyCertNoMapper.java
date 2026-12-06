package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyNoRule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface XhyCertNoMapper extends CustomerMapper<XhyNoRule> {

    /**
     * 编号规则当前值原子自增（并发取号用）：返回影响行数；调用方随后 selectByPrimaryKey 读回分配到的绝对值。
     */
    int incrCurrentValue(@Param("id") Integer id, @Param("inc") Integer inc);
}