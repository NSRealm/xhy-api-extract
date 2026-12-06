package com.info.dao;

import cn.hutool.core.date.DateTime;
import com.info.entity.bo.XhyWxMpNewsSyncBo;
import com.info.entity.common.XhyBaseDao;
import com.info.entity.common.XhyPage;
import com.info.entity.po.XhyWxMpNewsSync;

import java.util.Date;
import java.util.List;

/**
 * @author 
 * @since 2025-04-27
 */
public interface XhyWxMpNewsSyncDao extends XhyBaseDao<XhyWxMpNewsSync, XhyWxMpNewsSyncBo> {

    XhyPage<XhyWxMpNewsSyncBo> getMpNewsSyncRecords(Integer shId, Integer page, Integer size);

    List<XhyWxMpNewsSyncBo> getFixedMpNewsSyncRecords(Date now, DateTime endTime);

    void updateMassSyncResult(String appId, Long msgId, String status);
}
