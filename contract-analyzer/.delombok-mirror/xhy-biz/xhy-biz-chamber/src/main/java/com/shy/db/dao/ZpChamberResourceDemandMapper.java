package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpChamberResourceDemand;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author jwb
 */
@Mapper
public interface ZpChamberResourceDemandMapper extends CustomerMapper<ZpChamberResourceDemand> {
}