package com.shy.db.notice;

import com.shy.common.enums.Constants;
import com.shy.common.enums.SystemMessageTypeEnum;
import org.apache.commons.lang3.StringUtils;

/**
 * @author lxl
 * @Description 通知处理器
 * @createTime 2023年10月17日 12:21:00
 */
public interface NoticeHandler {

    /**
     * 发送通知
     * @return 通知发送的最终状态 -2 订阅消息发送失败 -1 短信发送失败 1 订阅消息发送成功 2 模板消息通知成功 3 短信通知成功
     */
    Integer notice(NoticeParam param);

    /**
     * 序列号
     * @return 序列号
     */
    Integer sortOrder();

    default String genSendContent(NoticeParam param){
        SystemMessageTypeEnum messageType = param.getMessageType();
        if (messageType == null) {
            return null;
        }
        VarReplaceBo varReplaceBo = param.getVarReplaceBo();
        if (StringUtils.isBlank(varReplaceBo.getContent())) {
            varReplaceBo.setContent(messageType.getSmsContent());
        }
        String content = varReplaceBo.formatContent();
        if (StringUtils.isBlank(content)) {
            content = "您有新消息，请点击链接：" + varReplaceBo.getLink() + " ，进入小程序查看处理";
        }
        //如果存在自定义前缀签名则去除后缀签名
        return Constants.SMS_SIGN.equals(param.getChamber().getSmsSign()) ? content + " <" + param.getChamber().getName() + ">" : content;
    }
}
