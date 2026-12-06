package com.info.dao;

import com.info.entity.bo.XhyInfoSetBo;
import com.info.entity.common.XhyBaseDao;
import com.info.entity.common.XhyPage;
import com.info.entity.po.XhyInfoSet;

/**
 * @author 
 * @since 2025-04-09
 */
public interface XhyInfoSetDao extends XhyBaseDao<XhyInfoSet, XhyInfoSetBo> {

    XhyPage<XhyInfoSetBo> findPageByInfoId(Integer shId, Integer infoId, Integer page, Integer size, Long sortFieldId);
}
