package com.shy.common.util;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.entity.RegionInfo;
import com.shy.common.entity.RegionSelection;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description 区域缓存数据
 * @createTime 2025年05月13日 11:32:00
 */
public class RegionCache {
    public static final Map<String, RegionInfo> DISTRICT_MAP = new HashMap<>();
    public static final Map<String, RegionInfo> CITY_MAP = new HashMap<>();
    public static final Map<String, RegionInfo> PROVINCE_MAP = new HashMap<>();
    public static final List<RegionInfo> REGION_TREE = new ArrayList<>();
    public static final Map<String, RegionInfo> REGION_NAME_TREE_MAP = new HashMap<>();
    public static final List<RegionSelection> REGION_SELECTIONS = new ArrayList<>();
    public static final Map<Integer, String> CODE_NAME_MAP = new HashMap<>();
    public static final Map<String, Map<String, Map<String, String>>> DISTRICT_NAME_CODE_MAP = new HashMap<>();
    public static final Map<String, Map<String, String>> CITY_NAME_CODE_MAP = new HashMap<>();
    public static final Map<String, String> PROVINCE_NAME_CODE_MAP = new HashMap<>();

    public static String getFullRegionName(String regionCode) {
        if (StringUtils.isBlank(regionCode)) {
            return null;
        }
        RegionInfo district = DISTRICT_MAP.get(regionCode);
        if (district == null) {
            RegionInfo regionCity = CITY_MAP.get(regionCode);
            if (regionCity == null) {
                RegionInfo province = PROVINCE_MAP.get(regionCode);
                if (province == null) {
                    return "";
                }
                return province.getRegionName();
            }
            return CODE_NAME_MAP.get(regionCity.getPId()) + "," + regionCity.getRegionName();
        }
        RegionInfo city = CITY_MAP.get(district.getPId().toString());
        return CODE_NAME_MAP.get(city.getPId()) + "," + CODE_NAME_MAP.get(city.getId()) + "," + district.getRegionName();
    }

    public static String getRegionSelectionCode(String label) {
        return REGION_SELECTIONS.stream().filter(e -> Objects.equals(label, e.getLabel())).map(RegionSelection::getCodeValue).findFirst().orElse(null);
    }

    public static String getCodeByFullName(String nativePlace) {
        if (CommonUtil.isBlank(nativePlace)) {
            return "";
        }
        nativePlace = nativePlace.replaceAll("，", ",").replaceAll("/", ",");
        String[] arr = nativePlace.split(",");
        if (arr.length == 1) {
            return PROVINCE_NAME_CODE_MAP.getOrDefault(arr[0], "");
        }
        if (arr.length == 2) {
            return CITY_NAME_CODE_MAP.getOrDefault(arr[0], Collections.emptyMap()).getOrDefault(arr[1], "");
        }
        return DISTRICT_NAME_CODE_MAP.getOrDefault(arr[0], Collections.emptyMap()).getOrDefault(arr[1], Collections.emptyMap()).getOrDefault(arr[2], "");
    }

    /**
     * 根据 xx省,xx市,xx区 获取最后一级区域信息
     * @param nativePlace
     * @return
     */
    public static RegionInfo getRegionInfoByFullName(String nativePlace) {
        if (CommonUtil.isBlank(nativePlace)) {
            return null;
        }
        nativePlace = nativePlace.replaceAll("，", ",").replaceAll("/", ",");
        String[] arr = nativePlace.split(",");
        RegionInfo regionInfo = REGION_NAME_TREE_MAP.get(arr[0]);
        for (int i = 1; i < arr.length && regionInfo != null && regionInfo.getChildrenNameMap() != null; i++) {
            regionInfo = regionInfo.getChildrenNameMap().get(arr[i]);
        }
        return regionInfo;
    }

    public static List<RegionInfo> getProvinces() {
        return PROVINCE_MAP.values().stream().sorted(Comparator.comparing(RegionInfo::getRegionCode)).map(e -> {
            RegionInfo region = new RegionInfo();
            BeanUtils.copyProperties(e, region);
            return region;
        }).collect(Collectors.toList());
    }

    public static List<RegionInfo> getCities() {
        return CITY_MAP.values().stream().sorted(Comparator.comparing(RegionInfo::getRegionCode)).map(e -> {
            RegionInfo region = new RegionInfo();
            BeanUtils.copyProperties(e, region);
            return region;
        }).collect(Collectors.toList());
    }

    public static List<RegionInfo> getDistricts() {
        return DISTRICT_MAP.values().stream().sorted(Comparator.comparing(RegionInfo::getRegionCode)).map(e -> {
            RegionInfo region = new RegionInfo();
            BeanUtils.copyProperties(e, region);
            return region;
        }).collect(Collectors.toList());
    }

    public static String getDistrictsByCodeLike(Integer code) {
        if (code == null || code == 0) {
            return null;
        }
        String regionCode;
        if (code % 10000 == 0) {
            regionCode = code / 10000 + "%";
        } else if (code % 100 == 0) {
            regionCode = code / 100 + "%";
        } else {
            regionCode = code.toString();
        }
        return regionCode;
    }

    public RegionCache() {
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof RegionCache)) return false;
        final RegionCache other = (RegionCache) o;
        if (!other.canEqual((Object) this)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof RegionCache;
    }

    @Override
    public int hashCode() {
        final int result = 1;
        return result;
    }

    @Override
    public String toString() {
        return "RegionCache()";
    }
}
