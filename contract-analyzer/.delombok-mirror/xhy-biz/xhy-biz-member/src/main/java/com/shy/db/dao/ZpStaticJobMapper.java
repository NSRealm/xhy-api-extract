package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyStaticJob;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author jwb
 */
@Mapper
public interface ZpStaticJobMapper extends CustomerMapper<XhyStaticJob> {
}