package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpHonestyAssessResult;
import com.shy.db.vo.HonestyScore;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author jwb
 */
@Mapper
public interface ZpHonestyAssessResultMapper extends CustomerMapper<ZpHonestyAssessResult> {

    List<HonestyScore> getScoreByShId(@Param("shId") Integer shId);
}