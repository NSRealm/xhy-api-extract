package com.info.dao;

import com.info.entity.bo.XhyWebGlobalBo;
import com.info.entity.common.XhyBaseDao;
import com.info.entity.po.XhyWebGlobal;

/**
 * @author
 * @since 2025-05-07
 */
public interface XhyWebGlobalDao extends XhyBaseDao<XhyWebGlobal, XhyWebGlobalBo> {

    XhyWebGlobalBo getGlobalSetting(Integer shId, Integer siteId);

    /**
     * 更新网站配置 支持空值更新
     * @param global
     * @return
     */
    boolean updateByIdWithNull(XhyWebGlobalBo global);

}
