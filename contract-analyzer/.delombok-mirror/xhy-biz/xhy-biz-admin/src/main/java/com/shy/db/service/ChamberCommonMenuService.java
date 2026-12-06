package com.shy.db.service;

import com.shy.db.entity.XhyRoute;
import com.shy.db.vo.CommonMenuConfigVo;
import java.util.List;

public interface ChamberCommonMenuService {
    CommonMenuConfigVo getConfig(Integer shId);

    CommonMenuConfigVo saveConfig(Integer shId, List<Integer> routeIds);

    /** 协会清单、可用原菜单与当前身份原菜单授权的交集；分会不展示。 */
    List<CommonMenuConfigVo.Menu> getEffectiveMenus(Integer shId, List<XhyRoute> authorizedRoutes, Integer branchId);
}
