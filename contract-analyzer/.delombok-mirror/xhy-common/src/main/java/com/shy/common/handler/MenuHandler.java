package com.shy.common.handler;

import me.chanjar.weixin.common.session.WxSessionManager;
import me.chanjar.weixin.mp.api.WxMpMessageHandler;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.message.WxMpXmlMessage;
import me.chanjar.weixin.mp.bean.message.WxMpXmlOutMessage;
import org.springframework.stereotype.Component;

import java.util.Map;

import static me.chanjar.weixin.common.api.WxConsts.EventType;

/**
 * @author Binary Wang(https://github.com/binarywang)
 */
@Component
public class MenuHandler implements WxMpMessageHandler {

    public static final String COMPANY_INTRODUCTION = "company_introduction";

    @Override
    public WxMpXmlOutMessage handle(WxMpXmlMessage wxMessage,
                                    Map<String, Object> context, WxMpService weixinService,
                                    WxSessionManager sessionManager) {
        if (EventType.VIEW.equals(wxMessage.getEvent())) {
            return null;
        }
        String content = null;
        if (COMPANY_INTRODUCTION.equals(wxMessage.getEventKey())) {
            content = "公司介绍：\n" +
                    "2019年7月 在武汉光谷成立； \n" +
                    "公司取名“武汉治平科技有限公司”，取自中国传统哲学“修身齐家治国平天下”，表达美好的创业初心和宏大的事业格局。\n" +
                    "企业文化：激情、智慧、务实、善良；\n" +
                    "定位： 社团组织管理的SaaS服务商；\n" +
                    "使命： 推进社团组织数字化建设。\n" +
                    " \n" +
                    "旗下产品包括“商会易”、“协会易”";
        }

        return WxMpXmlOutMessage.TEXT().content(content)
                .fromUser(wxMessage.getToUser()).toUser(wxMessage.getFromUser())
                .build();
    }

}
