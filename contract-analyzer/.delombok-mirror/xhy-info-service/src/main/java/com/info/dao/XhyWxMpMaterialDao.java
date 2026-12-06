package com.info.dao;

import com.info.entity.bo.XhyWxMpMaterialBo;
import com.info.entity.common.XhyBaseDao;
import com.info.entity.common.XhyPage;
import com.info.entity.po.XhyWxMpMaterial;

import java.util.List;

/**
 * @author 
 * @since 2025-04-25
 */
public interface XhyWxMpMaterialDao extends XhyBaseDao<XhyWxMpMaterial, XhyWxMpMaterialBo> {

    XhyWxMpMaterialBo getNewsByMediaId(String mediaId);

    XhyPage<XhyWxMpMaterialBo> getMaterials(String appId, Integer type, Boolean hasSync, String title, Integer page, Integer size, List<String> appIds);

    long getSyncMaterialCount(String appId);

    List<XhyWxMpMaterialBo> getMaterialByIds(List<Long> mIds);

    List<XhyWxMpMaterialBo> getMaterialsByAppIdAndType(String appId, int type);

    XhyPage<XhyWxMpMaterialBo> getPublishList(String appId, String title, Integer page, Integer size);

    long getExistMediaByAppIdAndType(String appId, int type, int materialCount);

    List<XhyWxMpMaterialBo> getMaterialsByAppId(String appId);
}
