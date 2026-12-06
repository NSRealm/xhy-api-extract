package com.info.service;

import cn.hutool.core.date.DateTime;
import com.info.entity.bo.XhyWxMpNewsSyncBo;
import com.info.entity.common.XhyPage;
import com.shy.common.dto.WxArticleInfoDto;
import com.shy.common.dto.WxSendSubDto;
import me.chanjar.weixin.mp.api.WxMpService;

import java.util.Date;
import java.util.List;

/**
 * @author jwb
 * @date 2022/1/13 10:06 上午
 */
public interface WxMpNewsService {
    void sendWxMpNews(Integer shId, WxMpService mpService, List<WxArticleInfoDto> articleInfoList, String openId, Integer articleType,
                      Integer preview, Boolean saveMt, String mpThumb, int syncId, String picCrop11, String picCrop2351);

    List<XhyWxMpNewsSyncBo> getFixedMpNewsSyncRecords(Date now, DateTime endTime);

    XhyWxMpNewsSyncBo getSyncRecordById(Integer id);

    void syncCancel(Integer shId, Integer syncId);

    int insertSyncRecord(WxSendSubDto wxSendSubDto);

    XhyPage<XhyWxMpNewsSyncBo> getMpNewsSyncRecords(Integer shId, Integer page, Integer size);
}
