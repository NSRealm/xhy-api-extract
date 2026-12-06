package com.shy.db.notice.handler;

import com.shy.common.enums.SystemMessageTypeEnum;
import com.shy.common.enums.WxMpTemplateShortIdEnum;
import com.shy.common.util.JsonUtils;
import com.shy.db.enums.ReceiptSendTypeEnum;
import com.shy.db.notice.NoticeHandler;
import com.shy.db.notice.NoticeParam;
import com.shy.db.spi.wx.WxTemplateSendSpi;
import me.chanjar.weixin.mp.bean.template.WxMpTemplateData;
import me.chanjar.weixin.mp.bean.template.WxMpTemplateMessage;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * @author lxl
 * @Description 服务号模板消息通知
 * @createTime 2023年10月17日 14:13:00
 */
@Component
public class TemplateNoticeHandler implements NoticeHandler {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(TemplateNoticeHandler.class);
    @Resource
    private WxTemplateSendSpi wxTemplateSendSpi;

    @Override
    public Integer notice(NoticeParam param) {
        //纯短信通知 不走模板消息
        if (param.getSendType().equals(ReceiptSendTypeEnum.SMS.getId())) {
            return -2;
        }
        if (StringUtils.isNotBlank(param.getMpAppId()) && StringUtils.isNotBlank(param.getMpOpenId())) {
            log.info("======开始发送服务号模板消息：{},openId:{}", param.getMpAppId(), param.getMpOpenId());
            SystemMessageTypeEnum messageType = param.getMessageType();
            String[] params = {messageType.getTag(), "您有一条新消息，点击登录小程序查看！"};
            WxMpTemplateMessage msgData = thirdMsgData(params, param.getChamber().getAppid());
            String templateId = param.getMpTemplateId();
            return wxTemplateSendSpi.sendSingleTmpMsg(param.getMpAppId(), param.getMpOpenId(), JsonUtils.objectToJson(msgData), templateId);
        }
        return -2;
    }

    private WxMpTemplateMessage thirdMsgData(String[] params, String appId) {
        WxMpTemplateMessage message = new WxMpTemplateMessage();
        message.setData(getWxMpTemplateData(params, WxMpTemplateShortIdEnum.MSG_SEND_NOTICE.getParams()));
        WxMpTemplateMessage.MiniProgram miniProgram = new WxMpTemplateMessage.MiniProgram();
        miniProgram.setAppid(appId);
        miniProgram.setPagePath(WxMpTemplateShortIdEnum.MSG_SEND_NOTICE.getPagePath());
        miniProgram.setUsePath(false);
        message.setMiniProgram(miniProgram);
        return message;
    }

    private static List<WxMpTemplateData> getWxMpTemplateData(String[] params, String params2) {
        List<WxMpTemplateData> data = new ArrayList<>();
        String[] paramNames = params2.split(",");
        if (paramNames.length != params.length) {
            return null;
        }
        for (int i = 0; i < paramNames.length; i++) {
            WxMpTemplateData templateData = new WxMpTemplateData();
            templateData.setName(paramNames[i]);
            templateData.setValue(params[i]);
            templateData.setColor("#4a4a4a");
            data.add(templateData);
        }
        return data;
    }

    @Override
    public Integer sortOrder() {
        return 1;
    }
}
