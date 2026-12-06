package com.shy.db.service;

import com.shy.common.vo.MemberOverviewVo;
import com.shy.common.vo.MemberStatVo;
import com.shy.common.vo.MembershipStatVo;
import com.shy.common.vo.RegionStatVo;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 会员统计与 dashboard 缓存数据。
 */
public interface MemberStatService {

    List<RegionStatVo> memberRegionStat(Integer shId, String regionCode);

    Object getMemberCountByCache(Integer shId);

    Integer statMemberData(Integer shId, String startDate, String endDate);

    List<Map<String, Object>> statMemberDataList(Integer shId, Date startDate, Date endDate, List<String> datas);

    List<MemberStatVo> getBranchMemberCountByCache(Integer shId);

    List<MemberStatVo> getMemberJobStatByCache(Integer shId, Integer memberJobStatType);

    List<MemberStatVo> getMemberAgeStatByCache(Integer shId);

    MemberOverviewVo getMemberOverviewVo(Integer shId);

    List<MembershipStatVo> getMembershipStatByCache(Integer shId);

    int countMembersByCondition(Integer shId, Date startTime, Date endTime);
}
