package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpShFlowStatis;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface ZpShFlowStatisMapper extends CustomerMapper<ZpShFlowStatis> {

    @Select("SELECT COALESCE(sum(used_flow),0) originalValue FROM zp_sh_flow_statis WHERE sh_id = #{shId} AND statis_time LIKE #{statisTime}")
    Long getShFlowStatisByShId(Integer shId, String statisTime);

    @Select("SELECT EXISTS (SELECT * FROM zp_sh_flow_statis WHERE statis_time = #{statisTime}) isExists")
    Boolean whetherTheFlowOfTheDayIsSynchronized(String statisTime);

    @Select("SELECT COALESCE(sum(used_flow),0) originalValue FROM zp_sh_flow_statis WHERE sh_id = -1 AND statis_time LIKE #{statisTime}")
    Long getUsedCdnFlowSum(String statisTime);

    Float getFlowDifferenceRatio(String startTime);

    List<String> getSynchronizedDate(List<String> dateList);

    List<String> getDepSynchronizedDate(List<String> dateList);

    List<Map<String, Object>> statShFlowsByShId(@Param("shId") Integer shId, @Param("startTime") String startTime, @Param("endTime") String endTime);
}