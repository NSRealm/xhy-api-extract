package com.info.dao;

import com.info.entity.bo.XhyWebModuleBo;
import com.info.entity.common.XhyBaseDao;
import com.info.entity.po.XhyWebModule;

import java.util.List;

/**
 * @author 
 * @since 2025-05-07
 */
public interface XhyWebModuleDao extends XhyBaseDao<XhyWebModule, XhyWebModuleBo> {

    List<XhyWebModuleBo> getModules(Integer shId, Integer siteId, Boolean online, Integer parentId);

    /**
     * 按多个父模块一次查出子模块，避免按容器循环查库。
     */
    List<XhyWebModuleBo> getModulesByParentIds(Integer shId, Integer siteId, List<Integer> parentIds);

    long getModuleCount(Integer shId, Integer parentId, Integer siteId);

    void updateSortByDelete(Integer shId, Integer sortOrder, Integer parentId, Integer siteId);
}
