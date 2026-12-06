package com.info.dao;

import com.info.entity.bo.XhyWebFootBo;
import com.info.entity.common.XhyBaseDao;
import com.info.entity.po.XhyWebFoot;

/**
 * @author
 * @since 2025-05-07
 */
public interface XhyWebFootDao extends XhyBaseDao<XhyWebFoot, XhyWebFootBo> {

    XhyWebFootBo getFootSetting(Integer shId, Integer siteId);

    /**
     * 根据id更新 支持空值
     * @param foot
     * @return
     */
    boolean updateByIdWithNull(XhyWebFootBo foot);

}
