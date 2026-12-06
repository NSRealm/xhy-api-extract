package com.shy.db.customMapper;

import tk.mybatis.mapper.annotation.RegisterMapper;
import tk.mybatis.mapper.common.Mapper;
import tk.mybatis.mapper.common.MySqlMapper;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/31
 */
@RegisterMapper
public interface CustomerMapper<T> extends Mapper<T>,
        MySqlMapper<T>, CustomerSelectMapper<T>,
        CustomerInsertMapper<T>,
        CustomerUpdateMapper<T> {

}
