package com.shy.db.thirdparty.spi;

import com.alibaba.fastjson.JSON;
import com.shy.common.wechat.XhyWxOpenService;
import com.shy.db.spi.wx.WxTemplateSendSpi;
import me.chanjar.weixin.mp.api.WxMpTemplateMsgService;
import me.chanjar.weixin.mp.bean.template.WxMpTemplateMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class WxTemplateSendSpiImpl implements WxTemplateSendSpi {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(WxTemplateSendSpiImpl.class);
    @Autowired
    private XhyWxOpenService xhyWxOpenService;

    @Override
    public Integer sendSingleTmpMsg(String mpAppId, String mpOpenId, String msg, String mpTemplateId) {
        if (mpTemplateId == null) {
            return -2;
        }
        WxMpTemplateMsgService templateMsgService = xhyWxOpenService.getWxOpenComponentService().getWxMpServiceByAppid(mpAppId).getTemplateMsgService();
        WxMpTemplateMessage message = JSON.parseObject(msg, WxMpTemplateMessage.class);
        message.setToUser(mpOpenId);
        message.setTemplateId(mpTemplateId);
        try {
            templateMsgService.sendTemplateMsg(message);
            return 2;
        } catch (Exception e) {
            log.error("模板消息发送失败：{}", e.getMessage());
            return -2;
        }
    }
}
