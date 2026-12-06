package com.shy.db.service.impl;

import com.google.common.collect.Lists;
import com.shy.common.entity.RegionInfo;
import com.shy.common.entity.RegionSelection;
import com.shy.common.util.RegionCache;
import com.shy.db.dao.ZpRegionCityMapper;
import com.shy.db.dao.ZpRegionDistrictMapper;
import com.shy.db.dao.ZpRegionProvinceMapper;
import com.shy.db.dao.ZpRegionSelectionMapper;
import com.shy.db.entity.ZpRegionCity;
import com.shy.db.entity.ZpRegionDistrict;
import com.shy.db.entity.ZpRegionProvince;
import com.shy.db.entity.ZpRegionSelection;
import com.shy.db.service.RegionService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.*;
import java.util.stream.Collectors;

import static com.shy.common.util.RegionCache.*;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/12/1
 */
@Service
public class RegionServiceImpl implements RegionService {

    @Autowired
    private ZpRegionCityMapper cityMapper;
    @Autowired
    private ZpRegionDistrictMapper districtMapper;
    @Autowired
    private ZpRegionProvinceMapper provinceMapper;
    @Autowired
    private ZpRegionSelectionMapper regionSelectionMapper;

    @PostConstruct
    public void initCodeNameMap() {
        List<ZpRegionProvince> provinces = provinceMapper.selectAll();
        List<ZpRegionCity> cityList = cityMapper.selectAll();
        List<ZpRegionDistrict> districts = districtMapper.selectAll();
        List<RegionInfo> province = transferProvince(provinces);
        List<RegionInfo> city = transferCity(cityList);
        List<RegionInfo> district = transferDistrict(districts);

        Map<Integer, String> pMap = province.stream().collect(Collectors.toMap(RegionInfo::getId, RegionInfo::getRegionName));
        Map<Integer, String> cMap = city.stream().collect(Collectors.toMap(RegionInfo::getId, RegionInfo::getRegionName));
        Map<String, RegionInfo> cRMap = city.stream().collect(Collectors.toMap(e -> e.getId().toString(), e -> e));
        Map<String, RegionInfo> dRMap = district.stream().collect(Collectors.toMap(e -> e.getId().toString(), e -> e));
        Map<String, RegionInfo> pRMap = province.stream().collect(Collectors.toMap(e -> e.getId().toString(), e -> e));

        Map<Integer, Map<String, String>> cityDistricts = district.stream().collect(Collectors.groupingBy(RegionInfo::getPId,
                Collectors.toMap(RegionInfo::getRegionName, e -> e.getId().toString())));
        Map<Integer, Map<String, Integer>> provinceCity = city.stream().collect(Collectors.groupingBy(RegionInfo::getPId,
                Collectors.toMap(RegionInfo::getRegionName, RegionInfo::getId)));
        Map<String, Map<String, Map<String, String>>> districtNameCodeMap = province.stream().collect(Collectors.toMap(RegionInfo::getRegionName, e -> provinceCity.get(e.getId())
                .entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, c -> cityDistricts.get(c.getValue())))));
        DISTRICT_NAME_CODE_MAP.putAll(districtNameCodeMap);
        Map<String, Map<String, String>> cityNameCodeMap = province.stream().collect(Collectors.toMap(RegionInfo::getRegionName, e -> provinceCity.get(e.getId())
                .entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, Object::toString))));
        CITY_NAME_CODE_MAP.putAll(cityNameCodeMap);
        Map<String, String> provinceNameCodeMap = province.stream().collect(Collectors.toMap(RegionInfo::getRegionName, e -> e.getId().toString()));
        PROVINCE_NAME_CODE_MAP.putAll(provinceNameCodeMap);

        CODE_NAME_MAP.putAll(pMap);
        CODE_NAME_MAP.putAll(cMap);
        DISTRICT_MAP.putAll(dRMap);
        CITY_MAP.putAll(cRMap);
        PROVINCE_MAP.putAll(pRMap);

        List<ZpRegionSelection> regionSelections = regionSelectionMapper.selectAll();
        List<RegionSelection> selectionList = regionSelections.stream().map(e -> {
            RegionSelection regionSelection = new RegionSelection();
            BeanUtils.copyProperties(e, regionSelection);
            return regionSelection;
        }).collect(Collectors.toList());
        REGION_SELECTIONS.addAll(selectionList);

        Map<Integer, List<RegionInfo>> cityMap = RegionCache.getCities().stream().collect(Collectors.groupingBy(RegionInfo::getPId));
        Map<Integer, List<RegionInfo>> districtMap = RegionCache.getDistricts().stream().collect(Collectors.groupingBy(RegionInfo::getPId));
        List<RegionInfo> regionInfos = RegionCache.getProvinces();
        for (RegionInfo provinceItem : regionInfos) {
            List<RegionInfo> cityItem = cityMap.getOrDefault(provinceItem.getId(), Lists.newArrayList());
            cityItem = cityItem.stream().sorted(Comparator.comparingInt(RegionInfo::getId)).collect(Collectors.toList());
            provinceItem.setChildrens(cityItem);
            provinceItem.setChildrenNameMap(cityItem.stream().collect(Collectors.toMap(RegionInfo::getRegionName, e->e)));
            for (RegionInfo children : cityItem) {
                List<RegionInfo> districtList = districtMap.getOrDefault(children.getRegionCode(), Lists.newArrayList());
                districtList = districtList.stream().sorted(Comparator.comparingInt(RegionInfo::getId)).collect(Collectors.toList());
                children.setChildrens(districtList);
                children.setChildrenNameMap(districtList.stream().collect(Collectors.toMap(RegionInfo::getRegionName, e->e)));
            }
        }
        regionInfos = regionInfos.stream().sorted(Comparator.comparingInt(RegionInfo::getId)).collect(Collectors.toList());
        REGION_TREE.addAll(regionInfos);

        Map<String, RegionInfo> regionNameTreeMap = regionInfos.stream().collect(Collectors.toMap(RegionInfo::getRegionName, e -> e));
        REGION_NAME_TREE_MAP.putAll(regionNameTreeMap);
    }


    @Override
    public List<RegionInfo> getList() {
        return REGION_TREE;
    }

    @Override
    public List<RegionInfo> getCities(Integer shId, Integer branchId, String codeLike) {
        List<String> nativeCodes = districtMapper.getCities(shId, branchId, codeLike);
        return getCityRegions(nativeCodes);
    }

    @Override
    public List<RegionInfo> getDistricts(Integer shId, Integer branchId, String codeLike) {
        List<RegionInfo> districts = districtMapper.getDistricts(shId, branchId, codeLike);
        return districts.stream().distinct().sorted(Comparator.comparing(RegionInfo::getRegionCode)).collect(Collectors.toList());
    }

    @Override
    public List<RegionInfo> getCitiesForRegion(Integer shId, Integer branchId, String codeLike) {
        List<String> cities = districtMapper.getCitiesForRegion(shId, branchId, codeLike);
        return getCityRegions(cities);
    }

    private List<RegionInfo> getCityRegions(List<String> cities) {
        List<RegionInfo> cityList = cities.stream().filter(DISTRICT_MAP::containsKey).map(DISTRICT_MAP::get)
                .map(e -> CITY_MAP.get(e.getPId().toString())).collect(Collectors.toList());
        List<RegionInfo> cityList2 = cities.stream().filter(CITY_MAP::containsKey)
                .map(CITY_MAP::get).collect(Collectors.toList());
        cityList2.addAll(cityList);

        return cityList2.stream().distinct()
                .sorted(Comparator.comparing(RegionInfo::getRegionCode)).collect(Collectors.toList());
    }

    @Override
    public List<RegionInfo> getDistrictsForRegion(Integer shId, Integer branchId, String codeLike) {
        List<RegionInfo> districts = districtMapper.getDistrictsForRegion(shId, branchId, codeLike);
        return districts.stream().distinct().sorted(Comparator.comparing(RegionInfo::getRegionCode)).collect(Collectors.toList());
    }

    @Override
    public Map<String, Map<Integer, String>> getWxRegions() {
        Map<String, Map<Integer, String>> all = new HashMap<>();
        all.put("province_list", PROVINCE_MAP.values().stream().collect(Collectors.toMap(RegionInfo::getId, RegionInfo::getRegionName)));
        all.put("city_list", CITY_MAP.values().stream().collect(Collectors.toMap(RegionInfo::getId, RegionInfo::getRegionName)));
        all.put("county_list", DISTRICT_MAP.values().stream().collect(Collectors.toMap(RegionInfo::getId, RegionInfo::getRegionName)));
        return all;
    }

    @Override
    public List<RegionInfo> getRegionListByCode(List<String> regionCodes) {
        List<Integer> provinces = regionCodes.stream().map(e -> {
            if (e.length() > 2) {
                return e.substring(0, 2);
            }
            return e;
        }).map(e -> Integer.parseInt(e) * 10000).distinct().collect(Collectors.toList());
        List<Integer> cities = regionCodes.stream().map(e -> {
            if (e.length() > 4) {
                return e.substring(0, 4);
            }
            return e;
        }).map(e -> Integer.parseInt(e) * 100).distinct().collect(Collectors.toList());
        List<Integer> districts = regionCodes.stream().distinct().map(Integer::parseInt).collect(Collectors.toList());
        List<RegionInfo> province = getProvince(provinces);
        List<RegionInfo> regionCities = getCities(cities);
        List<RegionInfo> regionDistricts = getDistricts(districts);

        return buildTree(province, regionCities, regionDistricts);
    }

    @Override
    public List<RegionSelection> getAllAreaCode() {
        return REGION_SELECTIONS;
    }

    //根据省份ID（代码前两位）获取省份
    public List<RegionInfo> getProvinceList(String provincePre) {
        return RegionCache.getProvinces().stream().filter(e -> provincePre == null ||
                e.getId().toString().startsWith(provincePre)).collect(Collectors.toList());
    }

    @Override
    public List<RegionInfo> getNativeProvinces(Integer shId, Integer branchId, List<Integer> notShownJobIds) {
        return provinceMapper.getNativeProvinces(shId, branchId, notShownJobIds);
    }

    private List<RegionInfo> buildTree(List<RegionInfo> province, List<RegionInfo> regionCities, List<RegionInfo> regionDistricts) {
        Map<Integer, List<RegionInfo>> disMap = regionDistricts.stream().collect(Collectors.groupingBy(RegionInfo::getPId));
        regionCities.forEach(e -> e.setChildrens(disMap.get(e.getRegionCode())));
        Map<Integer, List<RegionInfo>> cityMap = regionCities.stream().collect(Collectors.groupingBy(RegionInfo::getPId));
        province.forEach(e -> e.setChildrens(cityMap.get(e.getRegionCode())));
        return province;
    }

    private List<RegionInfo> getDistricts(List<Integer> districts) {
        return RegionCache.getDistricts().stream().filter(e -> districts.contains(e.getId())).collect(Collectors.toList());
    }

    private List<RegionInfo> getCities(List<Integer> cities) {
        return RegionCache.getCities().stream().filter(e -> cities.contains(e.getId())).collect(Collectors.toList());
    }

    private List<RegionInfo> getProvince(List<Integer> provinces) {
        return RegionCache.getProvinces().stream().filter(e -> provinces.contains(e.getId())).collect(Collectors.toList());
    }

    private List<RegionInfo> transferDistrict(List<ZpRegionDistrict> districtList) {
        return districtList.stream().map(e -> {
            RegionInfo region = new RegionInfo();
            region.setId(e.getId());
            region.setRegionCode(e.getId());
            region.setPId(e.getCityId());
            region.setGId(e.getProvinceId());
            region.setRegionName(e.getName());
            region.setLat(e.getLat());
            region.setLng(e.getLng());
            return region;
        }).sorted(Comparator.comparingInt(RegionInfo::getRegionCode)).collect(Collectors.toList());
    }

    private List<RegionInfo> transferProvince(List<ZpRegionProvince> provinces) {
        return provinces.stream().map(e -> {
            RegionInfo region = new RegionInfo();
            region.setId(e.getId());
            region.setRegionCode(e.getId());
            region.setRegionName(e.getName());
            region.setLat(e.getLat());
            region.setLng(e.getLng());
            return region;
        }).sorted(Comparator.comparingInt(RegionInfo::getRegionCode)).collect(Collectors.toList());
    }

    private List<RegionInfo> transferCity(List<ZpRegionCity> list) {
        return list.stream().map(e -> {
            RegionInfo region = new RegionInfo();
            region.setId(e.getId());
            region.setRegionCode(e.getId());
            region.setPId(e.getProvinceId());
            region.setRegionName(e.getName());
            region.setLat(e.getLat());
            region.setLng(e.getLng());
            return region;
        }).sorted(Comparator.comparingInt(RegionInfo::getRegionCode)).collect(Collectors.toList());
    }

    //根据城市ID（前四位）获取
    private List<RegionInfo> getCities(String cityPre) {
        return RegionCache.getCities().stream().filter(e -> cityPre == null ||
                e.getId().toString().startsWith(cityPre)).collect(Collectors.toList());
    }

    private List<RegionInfo> getDistricts(String districtPre) {
        return RegionCache.getDistricts().stream().filter(e -> districtPre == null
                || e.getId().toString().startsWith(districtPre)).collect(Collectors.toList());
    }

    @Override
    public List<RegionInfo> getRegionList(String regionCode) {
        // 拆分多个 regionCode
        String[] codes = regionCode.split(",");

        // 用于存储最终的结果
        List<RegionInfo> result = new ArrayList<>();

        // 过滤掉子级区域，只保留父级区域
        List<String> filteredCodes = filterParentRegionCodes(Arrays.asList(codes));

        // 用于记录已处理的省份、城市和区的 Map
        Map<String, RegionInfo> provinces = new HashMap<>();
        Map<String, RegionInfo> cities = new HashMap<>();
        Map<String, RegionInfo> processedDistricts = new HashMap<>();

        for (String regionCodes : filteredCodes) {
            String provincePre = null;
            String cityPre = null;

            // 判断 regionCode 是否是有效的 6 位编码
            if (StringUtils.isNotBlank(regionCodes) && regionCodes.length() == 6) {
                // 省前缀，取前两位
                Integer provincePreCode = Integer.parseInt(regionCodes.substring(0, 2));
                provincePre = provincePreCode == 0 ? null : String.valueOf(provincePreCode);

                // 获取市前缀，取中间两位
                cityPre = regionCodes.substring(2, 4);

                // 如果市前缀是 "00"，表示没有指定具体的市，直接按省级筛选
                if (Integer.parseInt(cityPre) == 0) {
                    cityPre = null;  // cityPre 置为 null，表示只按省级筛选
                } else {
                    cityPre = provincePre + cityPre;  // 否则按省+市筛选
                }
            }

            // 根据省、市前缀查询相关数据
            List<RegionInfo> provinceList = getProvinceList(provincePre);
            List<RegionInfo> cityList = getCities(cityPre);
            List<RegionInfo> districtList = getDistricts(cityPre);

            // 城市按省ID分组
            Map<Integer, List<RegionInfo>> cityMap = cityList
                    .stream().collect(Collectors.groupingBy(RegionInfo::getPId));

            // 区县按城市ID分组
            Map<Integer, List<RegionInfo>> districtMap = districtList
                    .stream().collect(Collectors.groupingBy(RegionInfo::getPId));

            // 组装每个省、市、区的信息
            provinceList.forEach(e -> {
                String provinceId = e.getId().toString();

                // 如果该省份已经处理过，直接获取已有的省份对象
                RegionInfo province = provinces.computeIfAbsent(provinceId, k -> {
                    RegionInfo regionSubjectVo = new RegionInfo();
                    regionSubjectVo.setRegionCode(Integer.valueOf(provinceId));
                    regionSubjectVo.setRegionName(e.getRegionName());
                    regionSubjectVo.setChildrens(new ArrayList<>());
                    return regionSubjectVo;
                });

                // 获取当前省下的所有城市
                List<RegionInfo> theCityChildren = cityMap.getOrDefault(e.getId(), new ArrayList<>());

                for (RegionInfo city : theCityChildren) {
                    String cityId = String.valueOf(city.getId());

                    // 如果该城市已经处理过，直接获取已有的城市对象
                    RegionInfo cityRegion = cities.computeIfAbsent(cityId, k -> {
                        RegionInfo region = new RegionInfo();
                        region.setRegionCode(Integer.valueOf(cityId));
                        region.setRegionName(city.getRegionName());
                        region.setChildrens(new ArrayList<>());
                        return region;
                    });

                    // 获取当前城市下的所有区县
                    List<RegionInfo> theDistrictChildren = districtMap.getOrDefault(city.getId(), new ArrayList<>());

                    for (RegionInfo district : theDistrictChildren) {
                        String districtId = String.valueOf(district.getId());

                        // 如果该区已经处理过，直接获取已有的区对象
                        RegionInfo districtRegion = processedDistricts.computeIfAbsent(districtId, k -> {
                            RegionInfo region = new RegionInfo();
                            region.setRegionCode(Integer.valueOf(districtId));
                            region.setRegionName(district.getRegionName());
                            return region;
                        });

                        // 检查区是否已经存在于城市的 childrens 列表中
                        if (!cityRegion.getChildrens().contains(districtRegion)) {
                            cityRegion.getChildrens().add(districtRegion);
                        }
                    }

                    // 检查城市是否已经存在于省份的 childrens 列表中
                    if (!province.getChildrens().contains(cityRegion)) {
                        // 将城市对象添加到省份的子列表中
                        province.getChildrens().add(cityRegion);
                    }
                }
                // 如果省份还没有添加到结果列表中，添加进去
                if (!result.contains(province)) {
                    result.add(province);
                }
            });
        }

        return result;
    }

    @Override
    public List<RegionInfo> getChildren(Integer parentId) {
        if (parentId == 0) {
            return RegionCache.getProvinces();
        }
        if (parentId % 10000 == 0) {
            return getCities(String.valueOf(parentId / 10000));
        }
        return getDistricts(String.valueOf(parentId / 100));
    }

    @Override
    public List<RegionInfo> getProvinceList(Integer shId, Integer branchId, Integer regionId, List<Integer> notShownJobIds) {
        return provinceMapper.getProvinceList(shId, branchId, regionId, notShownJobIds);
    }

    private List<String> filterParentRegionCodes(List<String> codes) {
        // 用于存储过滤后的区域代码
        List<String> filteredCodes = new ArrayList<>();

        // 遍历每个区域代码，找出父级区域
        for (String code : codes) {
            boolean isParent = true;

            // 去掉尾部的所有 "00"
            String parentCode = removeTrailingZeros(code);

            // 判断当前区域是否是其他区域的父级
            for (String otherCode : codes) {
                // 如果 otherCode 是以 parentCode 为前缀，且其他代码比当前代码更长，说明是子级
                if (!code.equals(otherCode) && otherCode.startsWith(parentCode) && otherCode.length() > parentCode.length()) {
                    isParent = false;
                    break;
                }
            }

            // 如果是父级区域，添加到结果列表
            if (isParent) {
                filteredCodes.add(code);
            }
        }

        return filteredCodes;
    }

    /**
     * 去掉尾部的所有 "00"
     */
    private String removeTrailingZeros(String code) {
        // 如果以 "00" 结尾，则去掉 "00"，并继续去掉
        while (code.endsWith("00") && code.length() > 2) {
            code = code.substring(0, code.length() - 2);
        }
        return code;
    }

}
