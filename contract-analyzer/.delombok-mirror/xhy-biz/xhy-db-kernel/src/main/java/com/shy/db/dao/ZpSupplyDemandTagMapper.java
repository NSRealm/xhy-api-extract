package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpSupplyDemandTag;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface ZpSupplyDemandTagMapper extends CustomerMapper<ZpSupplyDemandTag> {

    Map<String, String> getTagBySupplyId(Long supplyId);

    List<ZpSupplyDemandTag> getBySupplyDemandIdWithTagName(@Param("shId") Integer shId, @Param("supplyId") Long supplyId);
}