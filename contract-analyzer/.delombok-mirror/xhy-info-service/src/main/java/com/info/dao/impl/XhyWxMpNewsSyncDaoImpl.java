package com.info.dao.impl;

import cn.hutool.core.date.DateTime;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.info.dao.XhyWxMpNewsSyncDao;
import com.info.entity.bo.XhyWxMpNewsSyncBo;
import com.info.entity.common.XhyBaseDaoImpl;
import com.info.entity.common.XhyPage;
import com.info.entity.po.XhyWxMpNewsSync;
import com.info.mapper.XhyWxMpNewsSyncMapper;
import me.chanjar.weixin.common.api.WxConsts;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;


/**
 * @author 
 * @since 2025-04-27
 */
@Service
public class XhyWxMpNewsSyncDaoImpl extends XhyBaseDaoImpl<XhyWxMpNewsSyncMapper, XhyWxMpNewsSync, XhyWxMpNewsSyncBo> implements XhyWxMpNewsSyncDao {

    @Resource
    private XhyWxMpNewsSyncMapper wxMpNewsSyncMapper;

    @Override
    public XhyPage<XhyWxMpNewsSyncBo> getMpNewsSyncRecords(Integer shId, Integer page, Integer size) {
        return wxMpNewsSyncMapper.getMpNewsSyncRecords(new XhyPage<>(page, size), shId);
    }

    @Override
    public List<XhyWxMpNewsSyncBo> getFixedMpNewsSyncRecords(Date now, DateTime endTime) {
        LambdaQueryWrapper<XhyWxMpNewsSync> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyWxMpNewsSync::getResult, -2).between(XhyWxMpNewsSync::getSendTime, now, endTime);
        return this.selectList(wrapper);
    }

    @Override
    public void updateMassSyncResult(String appId, Long msgId, String status) {
        LambdaQueryWrapper<XhyWxMpNewsSync> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyWxMpNewsSync::getAppId, appId).eq(XhyWxMpNewsSync::getMsgId, msgId);

        XhyWxMpNewsSync record = new XhyWxMpNewsSync();
        if (WxConsts.MassMsgStatus.SEND_SUCCESS.equals(status)) {
            record.setResult(1);
        } else {
            record.setResult(-1);
            record.setCause(WxConsts.MassMsgStatus.STATUS_DESC.get(status));
        }
        this.update(record, wrapper);
    }
}
