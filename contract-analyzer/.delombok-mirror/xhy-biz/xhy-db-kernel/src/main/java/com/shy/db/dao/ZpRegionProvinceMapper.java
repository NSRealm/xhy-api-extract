package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpRegionProvince;
import com.shy.common.entity.RegionInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ZpRegionProvinceMapper extends CustomerMapper<ZpRegionProvince> {

    List<RegionInfo> getProvinceList(@Param("shId") Integer shId,
                                     @Param("branchId") Integer branchId,
                                     @Param("regionId") Integer regionId,
                                     @Param("notShownJobIds") List<Integer> notShownJobIds);

    List<RegionInfo> getNativeProvinces(@Param("shId") Integer shId, @Param("branchId") Integer branchId,
                                        @Param("notShownJobIds") List<Integer> notShownJobIds);
}