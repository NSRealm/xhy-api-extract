package com.shy.db.spi.wx;

/**
 * 微信服务号模板消息发送 SPI。
 */
public interface WxTemplateSendSpi {

    /**
     * 发送单条服务号模板消息。
     *
     * @param mpAppId      服务号 appId
     * @param mpOpenId     服务号 openId
     * @param msg          模板消息 JSON（WxMpTemplateMessage）
     * @param mpTemplateId 模板 id
     * @return 2 发送成功；-2 发送失败
     */
    Integer sendSingleTmpMsg(String mpAppId, String mpOpenId, String msg, String mpTemplateId);
}
