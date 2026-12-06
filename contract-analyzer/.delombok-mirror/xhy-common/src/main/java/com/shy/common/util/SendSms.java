package com.shy.common.util;

import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.fastjson.JSONObject;
import com.shy.common.enums.SmsTemplateEnum;
import com.shy.common.entity.ZpSmsRecordForSend;
import com.shy.common.sms.SMSResponse;
import com.shy.common.sms.SMSUtil;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SendSms {

    private static final Logger logger = LoggerFactory.getLogger(SendSms.class);

    private static final String ACCESS_KEY_ID = "REDACTED";
    private static final String ACCESS_SECRET = "REDACTED";
    private static final String SIGN_NAME = "商会易";
    public static final String SYS_DOMAIN = "dysmsapi.aliyuncs.com";

    public static SMSResponse sendSms(String phoneNumber, SmsTemplateEnum smsTemplate, ZpSmsRecordForSend sendRecord) {
        if (smsTemplate == null) {
            logger.info("短信类型错误！");
            return null;
        }

        String content = sendRecord.getContent();
        if (StringUtils.isBlank(content)) {
            throw new ValidateException("{}短信发送失败，短信内容不能为空", smsTemplate.getTypeName());
        }

        SMSResponse smsResponse = SMSUtil.sendSms(phoneNumber, content, sendRecord.getSmsSign());
        if (smsResponse != null) {
            //号码有误时尝试加上+号重新发送一次
            if ("24".equals(smsResponse.getResult())) {
                phoneNumber = "+" + phoneNumber;
                smsResponse = SMSUtil.sendSms(phoneNumber, content, sendRecord.getSmsSign());
            }
        }
        return smsResponse;
    }

}
