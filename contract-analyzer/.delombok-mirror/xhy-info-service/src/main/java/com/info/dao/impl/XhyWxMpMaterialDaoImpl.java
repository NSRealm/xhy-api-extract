package com.info.dao.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.info.dao.XhyWxMpMaterialDao;
import com.info.entity.bo.XhyWxMpMaterialBo;
import com.info.entity.common.XhyBaseDaoImpl;
import com.info.entity.common.XhyPage;
import com.info.entity.po.XhyWxMpMaterial;
import com.info.mapper.XhyWxMpMaterialMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;


/**
 * @author 
 * @since 2025-04-25
 */
@Service
public class XhyWxMpMaterialDaoImpl extends XhyBaseDaoImpl<XhyWxMpMaterialMapper, XhyWxMpMaterial, XhyWxMpMaterialBo> implements XhyWxMpMaterialDao {

    @Override
    public XhyWxMpMaterialBo getNewsByMediaId(String mediaId) {
        LambdaQueryWrapper<XhyWxMpMaterial> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyWxMpMaterial::getMediaId, mediaId);
        return this.selectLimitOne(wrapper);
    }

    @Override
    public XhyPage<XhyWxMpMaterialBo> getMaterials(String appId, Integer type, Boolean hasSync, String title, Integer page, Integer size, List<String> appIds) {
        LambdaQueryWrapper<XhyWxMpMaterial> wrapper = new LambdaQueryWrapper<>();
        if (type == 4) {
            wrapper.in(XhyWxMpMaterial::getType, Arrays.asList(4, 5));
        } else {
            wrapper.eq(XhyWxMpMaterial::getType, type);
        }
        if (hasSync != null) {
            wrapper.eq(XhyWxMpMaterial::getHasSync, hasSync);
        }
        if (CollUtil.isNotEmpty(appIds)) {
            wrapper.in(XhyWxMpMaterial::getAppId, appIds);
        }
        if (StringUtils.isNotBlank(appId)) {
            wrapper.eq(XhyWxMpMaterial::getAppId, appId);
        }
        if (StringUtils.isNotBlank(title)) {
            wrapper.like(XhyWxMpMaterial::getTitle, title);
        }
        wrapper.orderByDesc(XhyWxMpMaterial::getCreateTime);
        return this.selectPage(page, size, wrapper);
    }

    @Override
    public long getSyncMaterialCount(String appId) {
        LambdaQueryWrapper<XhyWxMpMaterial> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyWxMpMaterial::getAppId, appId).eq(XhyWxMpMaterial::getHasSync, 1);
        return this.count(wrapper);
    }

    @Override
    public List<XhyWxMpMaterialBo> getMaterialByIds(List<Long> mIds) {
        LambdaQueryWrapper<XhyWxMpMaterial> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(XhyWxMpMaterial::getId, mIds);
        return this.selectList(wrapper);
    }

    @Override
    public List<XhyWxMpMaterialBo> getMaterialsByAppIdAndType(String appId, int type) {
        LambdaQueryWrapper<XhyWxMpMaterial> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyWxMpMaterial::getAppId, appId).eq(XhyWxMpMaterial::getType, type);
        return this.selectList(wrapper);
    }

    @Override
    public XhyPage<XhyWxMpMaterialBo> getPublishList(String appId, String title, Integer page, Integer size) {
        LambdaQueryWrapper<XhyWxMpMaterial> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyWxMpMaterial::getAppId, appId).eq(XhyWxMpMaterial::getType, 5);
        if (StringUtils.isNotBlank(title)) {
            wrapper.like(XhyWxMpMaterial::getTitle, title);
        }
        return this.selectPage(page, size, wrapper);
    }

    @Override
    public long getExistMediaByAppIdAndType(String appId, int type, int materialCount) {
        LambdaQueryWrapper<XhyWxMpMaterial> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyWxMpMaterial::getAppId, appId).eq(XhyWxMpMaterial::getType, type);
        long count = this.count(wrapper);
        return count >= materialCount ? 0 : count;
    }

    @Override
    public List<XhyWxMpMaterialBo> getMaterialsByAppId(String appId) {
        LambdaQueryWrapper<XhyWxMpMaterial> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyWxMpMaterial::getAppId, appId);
        return this.selectList(wrapper);
    }
}
