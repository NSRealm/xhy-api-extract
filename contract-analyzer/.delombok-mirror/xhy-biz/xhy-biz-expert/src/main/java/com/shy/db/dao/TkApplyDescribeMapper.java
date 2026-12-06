package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.TkApplyDescribe;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author jwb
 */
@Mapper
public interface TkApplyDescribeMapper extends CustomerMapper<TkApplyDescribe> {
}