package com.shy.db.spi.chamber;

import com.shy.common.bo.ChamberBo;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 商会配置只读 SPI。
 */
public interface ChamberReadSpi {

    ChamberBo getById(Integer shId);

    /**
     * 批量按 shId 获取商会信息（订单列表销售人展示等场景）。
     */
    default Map<Integer, ChamberBo> getByIds(List<Integer> shIds) {
        return Collections.emptyMap();
    }
}
