package com.shy.db.service.impl;

import cn.hutool.core.date.DateUtil;
import com.shy.common.bo.StatRange;
import com.shy.common.entity.RegionInfo;
import com.shy.common.enums.Constants;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.DateUtils;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.RegionCache;
import com.shy.common.vo.MemberOverviewVo;
import com.shy.common.vo.MemberStatVo;
import com.shy.common.vo.MembershipStatVo;
import com.shy.common.vo.RegionStatVo;
import com.shy.db.bo.MemberSearchBo;
import com.shy.db.dao.XhyMemberMapper;
import com.shy.db.dao.ZpRoleMapper;
import com.shy.db.entity.*;
import com.shy.db.enums.MemberTypeEnum;
import com.shy.db.service.ChamberConfigService;
import com.shy.db.service.ChamberService;
import com.shy.db.service.MemberStatService;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tk.mybatis.mapper.entity.Example.Criteria;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 会员统计与 dashboard 缓存数据实现。
 */
@Service
public class MemberStatServiceImpl implements MemberStatService {

    @Autowired
    private XhyMemberMapper memberMapper;
    @Autowired
    private ChamberService chamberService;
    @Autowired
    private ChamberConfigService chamberConfigService;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private ZpRoleMapper roleMapper;

    @Override
    public List<RegionStatVo> memberRegionStat(Integer shId, String regionCode) {
        String districts = null;
        if (StringUtils.isNotBlank(regionCode)) {
            districts = RegionCache.getDistrictsByCodeLike(Integer.parseInt(regionCode));
        }

        ZPExample example = new ZPExample(XhyMember.class);
        Criteria criteria = example.or().andEqualTo("shId", shId)
                .andEqualTo("deleted", 0).andNotEqualTo("memberRegionCode", "");
        if (districts != null) {
            criteria.andLike("memberRegionCode", districts);
        }
        List<XhyMember> members = memberMapper.selectByExample(example);

        Map<Integer, List<RegionInfo>> districtMap = members.stream().map(e -> RegionCache.DISTRICT_MAP.get(e.getMemberRegionCode()))
                .filter(Objects::nonNull).collect(Collectors.groupingBy(RegionInfo::getId));

        if (StringUtils.isBlank(regionCode)) {
            Map<Integer, Long> provinceMap = countProvinceFromMemberRegionCodes(
                    members.stream().map(XhyMember::getMemberRegionCode).collect(Collectors.toList())
            );
            return RegionCache.PROVINCE_MAP.values().stream().map(e -> {
                RegionStatVo regionStatVo = new RegionStatVo();
                regionStatVo.setName(e.getRegionName());
                regionStatVo.setLat(e.getLat());
                regionStatVo.setLng(e.getLng());
                regionStatVo.setCount(provinceMap.getOrDefault(e.getId(), 0L).intValue());
                regionStatVo.setPId(0);
                return regionStatVo;
            }).collect(Collectors.toList());
        }

        List<String> specialProvince = Arrays.asList("110000", "120000", "310000", "500000");
        if (regionCode.endsWith("0000") && !specialProvince.contains(regionCode)) {
            Map<Integer, Long> ccMap = members.stream().map(e -> RegionCache.CITY_MAP.get(e.getMemberRegionCode()))
                    .filter(Objects::nonNull).collect(Collectors.groupingBy(RegionInfo::getId, Collectors.counting()));
            members.removeIf(e -> RegionCache.CITY_MAP.containsKey(e.getMemberRegionCode()));

            Map<Integer, Long> dcMap = members.stream().map(e -> RegionCache.DISTRICT_MAP.get(e.getMemberRegionCode()))
                    .filter(Objects::nonNull).collect(Collectors.groupingBy(RegionInfo::getPId, Collectors.counting()));

            HashSet<Integer> codes = new HashSet<>(dcMap.keySet());
            codes.addAll(ccMap.keySet());

            return codes.stream().map(e -> {
                RegionStatVo regionStatVo = new RegionStatVo();
                RegionInfo city = RegionCache.CITY_MAP.get(e.toString());
                regionStatVo.setName(city.getRegionName());
                regionStatVo.setLat(city.getLat());
                regionStatVo.setLng(city.getLng());
                regionStatVo.setCount(ccMap.getOrDefault(e, 0L).intValue() + dcMap.getOrDefault(e, 0L).intValue());
                regionStatVo.setPId(city.getPId());
                return regionStatVo;
            }).collect(Collectors.toList());
        }
        return districtMap.entrySet().stream().map(e -> {
            RegionStatVo regionStatVo = new RegionStatVo();
            RegionInfo district = RegionCache.DISTRICT_MAP.get(e.getKey().toString());
            regionStatVo.setName(district.getRegionName());
            regionStatVo.setLat(district.getLat());
            regionStatVo.setLng(district.getLng());
            regionStatVo.setCount(e.getValue().size());
            regionStatVo.setPId(district.getPId());
            return regionStatVo;
        }).collect(Collectors.toList());
    }

    @Override
    public Object getMemberCountByCache(Integer shId) {
        String key = Constants.MEMBER_COUNT + shId;
        if (redisUtil.hasKey(key)) {
            return redisUtil.get(key);
        }
        List<Map<Integer, Integer>> memberCount = memberMapper.getMemberCount(shId);
        redisUtil.set(key, memberCount, 5 * 60);
        return memberCount;
    }

    @Override
    public Integer statMemberData(Integer shId, String startDate, String endDate) {
        return memberMapper.statMemberData(shId, startDate, endDate);
    }

    @Override
    public List<Map<String, Object>> statMemberDataList(Integer shId, Date startDate, Date endDate, List<String> datas) {
        List<Map<String, Object>> result = new ArrayList<>();
        List<Map<String, Object>> statMemberList = memberMapper.statMemberDataList(shId, DateUtils.formatDate(startDate, "yyyy-MM-dd"), DateUtils.formatDate(endDate, "yyyy-MM-dd"));
        Map<String, Object> memberMap = new HashMap<>();
        if (CommonUtil.collectionIsNotNull(statMemberList)) {
            for (Map<String, Object> map : statMemberList) {
                memberMap.put(map.get("statDate") + "_" + map.get("roleCode"), map.get("memberNum"));
            }
        }
        List<ZpRole> roles = getRolesByShId(shId);
        datas.add("统计日期");
        for (ZpRole role : roles) {
            if (!"用户".equals(role.getRoleName()) && !"访客".equals(role.getRoleName())) {
                datas.add(role.getRoleName());
            }
        }
        datas.add("总数");
        for (int i = 0; i < 30; i++) {
            String statDate = DateUtils.formatDate(DateUtils.addDay(startDate, i));
            LinkedHashMap<String, Object> map = new LinkedHashMap<>();
            map.put("统计日期", statDate);
            int totalNum = 0;
            for (ZpRole role : roles) {
                if (!"用户".equals(role.getRoleName()) && !"访客".equals(role.getRoleName())) {
                    Integer memberNum = Integer.parseInt(memberMap.getOrDefault(statDate + "_" + role.getRoleCode(), 0).toString());
                    totalNum += memberNum;
                    map.put(role.getRoleName(), memberNum);
                }
            }
            map.put("总数", totalNum);
            result.add(map);
        }
        return result;
    }

    @Override
    public List<MemberStatVo> getBranchMemberCountByCache(Integer shId) {
        List<MemberStatVo> memberCount = memberMapper.getBranchMemberCount(shId);
        XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
        if (globalConfig.getDashboardConfig() != null) {
            globalConfig.getDashboardConfig().resetData(memberCount);
        }
        return memberCount;
    }

    @Override
    public List<MemberStatVo> getMemberJobStatByCache(Integer shId, Integer memberJobStatType) {
        List<MemberStatVo> memberCount = memberMapper.getMemberJobStat(shId, memberJobStatType);
        XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
        if (globalConfig.getDashboardConfig() != null) {
            globalConfig.getDashboardConfig().resetData(memberCount);
        }
        return memberCount;
    }

    @Override
    public List<MemberStatVo> getMemberAgeStatByCache(Integer shId) {
        ZPExample example = new ZPExample(XhyMember.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0)
                .andEqualTo("branchId", 0);
        List<XhyMember> members = memberMapper.selectByExample(example);

        List<StatRange> ranges = StatRange.memberAgeRanges();

        Map<StatRange, Map<Integer, Integer>> rangeCounts = new HashMap<>();
        ranges.forEach(e -> rangeCounts.put(e, new HashMap<>()));
        for (XhyMember member : members) {
            for (StatRange range : ranges) {
                if (range.isInRange(member.getMemberAge())) {
                    Map<Integer, Integer> memberTypeCount = rangeCounts.get(range);
                    memberTypeCount.put(member.getMemberType(), memberTypeCount.getOrDefault(member.getMemberType(), 0) + 1);
                    rangeCounts.put(range, memberTypeCount);
                    break;
                }
            }
        }
        String unit = "年";
        List<MemberStatVo> statVoList = rangeCounts.entrySet().stream().sorted(Map.Entry.comparingByKey()).map(e -> {
            MemberStatVo statVo = new MemberStatVo();
            statVo.setName(e.getKey().getRangeName(unit));
            statVo.setPersonalMemberCount(e.getValue().getOrDefault(MemberTypeEnum.PERSONAL.getMemberType(), 0));
            statVo.setCompanyMemberCount(e.getValue().getOrDefault(MemberTypeEnum.COMPANY.getMemberType(), 0));
            return statVo;
        }).collect(Collectors.toList());

        XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
        if (globalConfig.getDashboardConfig() != null) {
            globalConfig.getDashboardConfig().resetData(statVoList);
        }
        return statVoList;
    }

    @Override
    public MemberOverviewVo getMemberOverviewVo(Integer shId) {
        TkChamber chamber = chamberService.findById(shId);
        if (chamber == null) {
            return null;
        }
        XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);

        MemberOverviewVo memberOverviewVo = memberMapper.getMemberCountWithMemberType(shId);
        if (globalConfig.getDashboardConfig() != null) {
            globalConfig.getDashboardConfig().resetData(memberOverviewVo);
        }

        MemberOverviewVo memberExpireInfo = memberMapper.statAllMemberShip(shId, String.valueOf(DateUtil.year(new Date())), 0, null);
        memberOverviewVo.setTotalFee(memberExpireInfo.getTotalFee());
        memberOverviewVo.setHasPayedFee(memberExpireInfo.getHasPayedFee());
        memberOverviewVo.setNoPayedFee(memberExpireInfo.getNoPayedFee());
        memberOverviewVo.setChamberName(chamber.getName());
        return memberOverviewVo;
    }

    @Override
    public List<MembershipStatVo> getMembershipStatByCache(Integer shId) {
        return memberMapper.statMemberShipByJob(shId, String.valueOf(DateUtil.year(new Date())), 0);
    }

    @Override
    public int countMembersByCondition(Integer shId, Date startTime, Date endTime) {
        MemberSearchBo searchBo = new MemberSearchBo();
        searchBo.setShId(shId);
        searchBo.setStartTime(startTime);
        searchBo.setEndTime(endTime);
        return memberMapper.countMembersByCondition(searchBo);
    }

    private List<ZpRole> getRolesByShId(Integer shId) {
        ZPExample example = new ZPExample(ZpRole.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", false);
        example.setOrderByClause(" sort_order ");
        return roleMapper.selectByExample(example);
    }

    private Map<Integer, Long> countProvinceFromMemberRegionCodes(List<String> regionCodes) {
        return regionCodes.stream().map(this::resolveProvinceIdByRegionCode)
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
    }

    private Integer resolveProvinceIdByRegionCode(String regionCode) {
        if (StringUtils.isBlank(regionCode)) {
            return null;
        }
        RegionInfo district = RegionCache.DISTRICT_MAP.get(regionCode);
        if (district != null) {
            return district.getGId();
        }
        RegionInfo city = RegionCache.CITY_MAP.get(regionCode);
        if (city != null) {
            return city.getPId();
        }
        RegionInfo province = RegionCache.PROVINCE_MAP.get(regionCode);
        if (province != null) {
            return province.getId();
        }
        return null;
    }
}
