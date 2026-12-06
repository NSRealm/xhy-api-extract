package com.shy.db.service;

import java.util.Map;

/**
 * 分支机构只读查询（member 域内，委托 {@link ChamberBranchService}）。
 */
public interface MemberBranchQueryService {

    Map<Integer, String> getBranchMap(Integer shId, boolean needChamberName);

    Integer getBranchType(Integer branchId);
}
