package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpHonestyAssessIndicator;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;

/**
 * @author jwb
 */
@Mapper
public interface ZpHonestyAssessIndicatorMapper extends CustomerMapper<ZpHonestyAssessIndicator> {

    BigDecimal getTotalWeight(@Param("shId") Integer shId);
}