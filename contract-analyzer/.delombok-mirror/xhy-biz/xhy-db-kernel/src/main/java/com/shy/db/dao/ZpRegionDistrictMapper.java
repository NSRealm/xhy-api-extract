package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpRegionDistrict;
import com.shy.common.entity.RegionInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ZpRegionDistrictMapper extends CustomerMapper<ZpRegionDistrict> {

    List<String> getCities(@Param("shId") Integer shId, @Param("branchId") Integer branchId, @Param("codeLike") String codeLike);

    List<RegionInfo> getDistricts(@Param("shId") Integer shId, @Param("branchId") Integer branchId, @Param("codeLike") String codeLike);

    List<String> getCitiesForRegion(@Param("shId") Integer shId, @Param("branchId") Integer branchId, @Param("codeLike") String codeLike);

    List<RegionInfo> getDistrictsForRegion(@Param("shId") Integer shId, @Param("branchId") Integer branchId, @Param("codeLike") String codeLike);

}