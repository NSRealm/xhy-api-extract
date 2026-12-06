package com.shy.db.notice.handler;

import com.alibaba.fastjson.JSON;
import com.shy.common.bo.ChamberBo;
import com.shy.common.enums.SystemMessageTypeEnum;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.DateUtils;
import com.shy.common.util.WxQrCodeUtil;
import com.shy.db.bo.ZpSubscribeTemplateDate;
import com.shy.db.bo.ZpSubscribeWxMessage;
import com.shy.db.entity.TkSubscribeTemplate;
import com.shy.db.enums.ReceiptSendTypeEnum;
import com.shy.db.notice.NoticeHandler;
import com.shy.db.notice.NoticeParam;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import java.util.HashMap;
import java.util.Map;

/**
 * @author lxl
 * @Description 订阅消息通知
 * @createTime 2023年10月17日 14:09:00
 */
@Component
public class SubscribeNoticeHandler implements NoticeHandler {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SubscribeNoticeHandler.class);
    @Autowired
    private WxQrCodeUtil wxQrCodeUtil;
    @Autowired
    private RestTemplate restTemplate;

    @Override
    public Integer notice(NoticeParam param) {
        //纯短信通知 不走订阅消息
        if (param.getSendType().equals(ReceiptSendTypeEnum.SMS.getId())) {
            return -2;
        }
        ChamberBo chamber = param.getChamber();
        String openId = param.getOpenId();
        TkSubscribeTemplate subscribeTemplate = param.getSubscribeTemplate();
        SystemMessageTypeEnum messageType = param.getMessageType();
        // 拼接推送的模版
        String url = "https://api.weixin.qq.com/cgi-bin/message/subscribe/send?access_token=" + wxQrCodeUtil.getAccessToken(chamber.getAppid(), chamber.getSecret());
        String chamberName = StringUtils.isNotBlank(chamber.getShortName()) ? chamber.getShortName() : chamber.getName();
        String body = "";
        if (StringUtils.isNotBlank(openId)) {
            if (null == subscribeTemplate) {
                log.info("未配置订阅消息模板，shId:{}", chamber.getId());
            } else {
                Map<String, ZpSubscribeTemplateDate> map = getDateMap(chamberName, messageType.getTag(), param);
                ZpSubscribeWxMessage wxMssVo = new ZpSubscribeWxMessage();
                wxMssVo.setTouser(openId);
                wxMssVo.setTemplate_id(subscribeTemplate.getTemplateId());
                wxMssVo.setPage(subscribeTemplate.getPage());
                wxMssVo.setData(map);
                ResponseEntity<String> responseEntity = restTemplate.postForEntity(url, wxMssVo, String.class);
                body = responseEntity.getBody();
                log.info("============openId:{}, 订阅消息发送结果：{}", openId, body);
            }
        }
        return StringUtils.isNoneBlank(body) && "0".equals(JSON.parseObject(body).getString("errcode")) ? 1 : -2;
    }

    private Map<String, ZpSubscribeTemplateDate> getDateMap(String chamberName, String messageType, NoticeParam param) {
        String content = genSendContent(param);
        Map<String, ZpSubscribeTemplateDate> map = new HashMap<>();
        map.put("name1", new ZpSubscribeTemplateDate(chamberName));
        map.put("thing16", new ZpSubscribeTemplateDate(chamberName));
        map.put("time3", new ZpSubscribeTemplateDate(DateUtils.getDateTime()));
        if (CommonUtil.isBlank(content)) {
            content = "您有一条新消息，请登录小程序查看！";
        }
        map.put("thing2", new ZpSubscribeTemplateDate(truncateString(content, 20)));
        map.put("phrase8", new ZpSubscribeTemplateDate(messageType));
        return map;
    }

    /**
     * 截断字符串，如果字符串长度超过maxLength，则用...替代多余的字符
     * @param str 原始字符串
     * @param maxLength 最大长度
     * @return 处理后的字符串
     */
    public String truncateString(String str, int maxLength) {
        if (str == null) {
            return null;
        }
        if (str.length() <= maxLength) {
            return str;
        }
        return str.substring(0, maxLength - 3) + "...";
    }

    @Override
    public Integer sortOrder() {
        return 2;
    }
}
