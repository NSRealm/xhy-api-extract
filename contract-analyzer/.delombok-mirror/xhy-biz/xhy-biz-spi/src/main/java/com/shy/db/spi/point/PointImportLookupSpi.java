package com.shy.db.spi.point;

import java.util.List;
import java.util.Map;

/**
 * 积分 Excel 导入所需的会员/用户/单位匹配能力。
 */
public interface PointImportLookupSpi {

    Map<String, PointImportUserMatchBo> matchUsersByMobile(Integer shId, Integer branchId, List<String> mobiles);

    Map<String, Long> matchMemberIdByCompanyName(Integer shId, List<String> companyNames);

    Map<String, Long> getUserIdByMobile(Integer shId, List<String> mobiles);
}
