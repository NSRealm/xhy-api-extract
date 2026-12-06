package com.shy.db.spi.wx;

import java.util.List;
import java.util.Map;

/**
 * 微信开放平台读取 SPI（消息发送场景最小能力集）。
 */
public interface WxOpenReadSpi {

    /**
    * 按租户与类型获取公众号 appId。
    */
    String getMpAppIdByShId(Integer shId, int type);

    /**
    * 通过 unionId 获取对应公众号 openId。
    */
    String getMpOpenIdByUnionId(String unionId, String appId);

    /**
    * 批量获取用户对应的公众号 openId。
    */
    Map<Long, String> getMpOpenIdByUserIds(Integer shId, List<Long> userIds, String appId);

    /**
    * 按公众号 appId 与模板短名称获取模板 ID。
    */
    String getMpTemplateId(String appId, String templateTitle);
}
