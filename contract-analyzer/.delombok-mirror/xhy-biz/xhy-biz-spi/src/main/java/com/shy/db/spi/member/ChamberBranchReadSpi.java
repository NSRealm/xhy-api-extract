package com.shy.db.spi.member;

import com.shy.common.bo.ChamberBranchBo;

import java.util.Collections;
import java.util.Map;

/**
 * 分支机构只读 SPI（实现在 xhy-db-member）。
 */
public interface ChamberBranchReadSpi {

    ChamberBranchBo getById(Integer branchId);

    String getServiceRegionCodeIfServiceCentre(Integer branchId);

    /**
     * 批量获取分会 id→名称映射（订单列表/导出回填分支名用）。
     */
    default Map<Integer, String> getBranchNameMap(Integer shId) {
        return Collections.emptyMap();
    }
}
