package com.info.dao;

import com.info.entity.bo.XhyInfoQueryBo;
import com.info.entity.common.XhyBaseDao;
import com.info.entity.common.XhyPage;
import com.info.entity.po.XhyInfoQuery;

/**
 * @author 
 * @since 2025-04-09
 */
public interface XhyInfoQueryDao extends XhyBaseDao<XhyInfoQuery, XhyInfoQueryBo> {

    XhyPage<XhyInfoQueryBo> getListByShId(Integer shId, Integer page, Integer size);

    XhyInfoQueryBo getExistTitle(Integer shId, String title, Integer id);
}
