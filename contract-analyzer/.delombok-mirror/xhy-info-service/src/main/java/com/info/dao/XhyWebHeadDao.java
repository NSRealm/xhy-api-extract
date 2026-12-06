package com.info.dao;

import com.info.entity.bo.XhyWebHeadBo;
import com.info.entity.common.XhyBaseDao;
import com.info.entity.po.XhyWebHead;

/**
 * @author
 * @since 2025-05-07
 */
public interface XhyWebHeadDao extends XhyBaseDao<XhyWebHead, XhyWebHeadBo> {

    XhyWebHeadBo getHeadSetting(Integer shId, Integer siteId);

    void saveNavBars(Integer shId, String navBars, Integer siteId);

    /**
     * 根据id更新 支持空值
     * @param head
     * @return
     */
    boolean updateByIdWithNull(XhyWebHeadBo head);
}
