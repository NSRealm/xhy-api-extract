package com.shy.db.service;

import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.db.entity.ZpChamberResourceDemand;
import com.shy.db.entity.ZpChamberResourceSupply;

import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/4/6
 */
public interface ChamberResourceService {

    List<ZpChamberResourceDemand> getList(Integer shId, Integer page, Integer size);

    ZpChamberResourceDemand getDemandDetail(Integer id, Integer shId);

    void createDemand(ZpChamberResourceDemand demand);

    void updateDemand(ZpChamberResourceDemand demand);

    void supplyHelp(Integer id, Integer shId, XhyPrincipal principal);

    List<ZpChamberResourceSupply> getSupplyList(Integer id, Integer page, Integer size);

    void closeDemand(Integer id, Integer shId);

    void acceptHelp(Integer supplyId, Integer demandId, Boolean accept);

}
