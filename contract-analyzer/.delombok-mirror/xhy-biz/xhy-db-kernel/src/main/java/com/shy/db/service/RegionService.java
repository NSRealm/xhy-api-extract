package com.shy.db.service;

import com.shy.common.entity.RegionSelection;
import com.shy.common.entity.RegionInfo;

import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/12/1
 */
public interface RegionService {

    List<RegionInfo> getList();

    List<RegionInfo> getCities(Integer shId, Integer branchId, String codeLike);

    List<RegionInfo> getDistricts(Integer shId, Integer branchId, String codeLike);

    List<RegionInfo> getCitiesForRegion(Integer shId, Integer branchId, String codeLike);

    List<RegionInfo> getDistrictsForRegion(Integer shId, Integer branchId, String codeLike);

    Map<String, Map<Integer, String>> getWxRegions();

    List<RegionInfo> getRegionListByCode(List<String> regionCodes);

    /**
     * 获取所有国际电话区号相关信息
     */
    List<RegionSelection> getAllAreaCode();

    List<RegionInfo> getNativeProvinces(Integer shId, Integer branchId, List<Integer> notShownJobIds);

    List<RegionInfo> getRegionList(String regionCode);

    List<RegionInfo> getChildren(Integer parentId);

    List<RegionInfo> getProvinceList(Integer shId, Integer branchId, Integer regionId, List<Integer> notShownJobIds);
}
