package com.shy.db.dao;

import com.shy.db.bo.StatisticsReportTime;
import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpStatisticsReportTemporary;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @author jwb
 */
@Mapper
public interface ZpStatisticsReportTemporaryMapper extends CustomerMapper<ZpStatisticsReportTemporary> {


    int updateCountByShIdAndCount(@Param("shId") Integer shId, @Param("type") Integer type,
                                  @Param("count") Integer count, @Param("date") String date);

    StatisticsReportTime getReportTime(@Param("shId") Integer shId);
}