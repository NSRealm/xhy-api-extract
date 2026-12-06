package com.info.dao;

import com.info.entity.bo.XhyWxMpMenuBo;
import com.info.entity.common.XhyBaseDao;
import com.info.entity.po.XhyWxMpMenu;

import java.util.List;

/**
 * @author 
 * @since 2025-06-19
 */
public interface XhyWxMpMenuDao extends XhyBaseDao<XhyWxMpMenu, XhyWxMpMenuBo> {

    List<XhyWxMpMenuBo> findByMpAppId(String mpAppId);

    void deleteMenuByMpAppId(String mpAppId);

    XhyWxMpMenu getMenuByKey(String eventKey);
}
