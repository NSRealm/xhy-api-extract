package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpChamberResourceSupply;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author jwb
 */
@Mapper
public interface ZpChamberResourceSupplyMapper extends CustomerMapper<ZpChamberResourceSupply> {
}