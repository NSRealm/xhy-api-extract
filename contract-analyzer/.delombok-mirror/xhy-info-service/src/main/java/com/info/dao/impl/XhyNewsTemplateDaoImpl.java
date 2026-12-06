package com.info.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.info.dao.XhyNewsTemplateDao;
import com.info.entity.bo.XhyNewsTemplateBo;
import com.info.entity.common.XhyBaseDaoImpl;
import com.info.entity.common.XhyPage;
import com.info.entity.po.XhyNewsTemplate;
import com.info.mapper.XhyNewsTemplateMapper;
import org.springframework.stereotype.Service;

import java.util.Arrays;


/**
 * @author 
 * @since 2025-05-09
 */
@Service
public class XhyNewsTemplateDaoImpl extends XhyBaseDaoImpl<XhyNewsTemplateMapper, XhyNewsTemplate, XhyNewsTemplateBo> implements XhyNewsTemplateDao {

    @Override
    public XhyPage<XhyNewsTemplateBo> findPage(Integer shId, Integer type, Integer useType, Integer isCustom, Integer page, Integer size) {
        LambdaQueryWrapper<XhyNewsTemplate> wrapper = new LambdaQueryWrapper<>();
        if (type != null) {
            wrapper.eq(XhyNewsTemplate::getType, type);
        }
        if (useType != null) {
            wrapper.eq(XhyNewsTemplate::getUseType, useType);
        }
        if (isCustom != null && isCustom == 1) {
            wrapper.eq(XhyNewsTemplate::getShId, shId);
        } else {
            wrapper.in(XhyNewsTemplate::getShId, Arrays.asList(shId, 0));
        }
        wrapper.orderByDesc(XhyNewsTemplate::getShId).orderByDesc(XhyNewsTemplate::getType).orderByDesc(XhyNewsTemplate::getId);
        return this.selectPage(page, size, wrapper);
    }
}
