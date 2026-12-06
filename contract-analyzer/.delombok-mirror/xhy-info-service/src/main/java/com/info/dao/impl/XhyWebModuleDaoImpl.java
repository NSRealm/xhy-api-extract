package com.info.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.info.dao.XhyWebModuleDao;
import com.info.entity.bo.XhyWebModuleBo;
import com.info.entity.common.XhyBaseDaoImpl;
import com.info.entity.po.XhyWebModule;
import com.info.mapper.XhyWebModuleMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;


/**
 * @author 
 * @since 2025-05-07
 */
@Service
public class XhyWebModuleDaoImpl extends XhyBaseDaoImpl<XhyWebModuleMapper, XhyWebModule, XhyWebModuleBo> implements XhyWebModuleDao {

    @Resource
    private XhyWebModuleMapper webModuleMapper;

    @Override
    public List<XhyWebModuleBo> getModules(Integer shId, Integer siteId, Boolean online, Integer parentId) {
        LambdaQueryWrapper<XhyWebModule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyWebModule::getShId, shId).eq(XhyWebModule::getParentId, parentId);
        if (online != null) {
            wrapper.eq(XhyWebModule::getOnline, online);
        }
        if (siteId != null) {
            wrapper.eq(XhyWebModule::getSiteId, siteId);
        }
        wrapper.orderByAsc(XhyWebModule::getSortOrder);
        return this.selectList(wrapper);
    }

    @Override
    public List<XhyWebModuleBo> getModulesByParentIds(Integer shId, Integer siteId, List<Integer> parentIds) {
        if (parentIds == null || parentIds.isEmpty()) {
            return Collections.emptyList();
        }
        LambdaQueryWrapper<XhyWebModule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyWebModule::getShId, shId).in(XhyWebModule::getParentId, parentIds);
        if (siteId != null) {
            wrapper.eq(XhyWebModule::getSiteId, siteId);
        }
        wrapper.orderByAsc(XhyWebModule::getParentId).orderByAsc(XhyWebModule::getSortOrder);
        return this.selectList(wrapper);
    }

    @Override
    public long getModuleCount(Integer shId, Integer parentId, Integer siteId) {
        LambdaQueryWrapper<XhyWebModule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyWebModule::getShId, shId).eq(XhyWebModule::getParentId, parentId).eq(XhyWebModule::getSiteId, siteId);
        return this.count(wrapper);
    }

    @Override
    public void updateSortByDelete(Integer shId, Integer sortOrder, Integer parentId, Integer siteId) {
        webModuleMapper.updateSortByDelete(shId, sortOrder, parentId, siteId);
    }
}
