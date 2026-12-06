package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpUserLogDetail;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @author jwb
 */
@Mapper
public interface ZpUserLogDetailMapper extends CustomerMapper<ZpUserLogDetail> {
    int insertForeach(List<ZpUserLogDetail> list);
}