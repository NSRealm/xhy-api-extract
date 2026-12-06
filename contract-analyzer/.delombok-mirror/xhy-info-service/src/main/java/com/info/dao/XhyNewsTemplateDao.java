package com.info.dao;

import com.info.entity.bo.XhyNewsTemplateBo;
import com.info.entity.common.XhyBaseDao;
import com.info.entity.common.XhyPage;
import com.info.entity.po.XhyNewsTemplate;

/**
 * @author 
 * @since 2025-05-09
 */
public interface XhyNewsTemplateDao extends XhyBaseDao<XhyNewsTemplate, XhyNewsTemplateBo> {

    XhyPage<XhyNewsTemplateBo> findPage(Integer shId, Integer type, Integer useType, Integer isCustom, Integer page, Integer size);
}
