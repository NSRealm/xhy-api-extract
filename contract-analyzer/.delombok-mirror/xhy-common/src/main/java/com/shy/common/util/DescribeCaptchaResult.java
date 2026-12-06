package com.shy.common.util;

import cn.hutool.core.exceptions.ValidateException;
import com.tencentcloudapi.captcha.v20190722.CaptchaClient;
import com.tencentcloudapi.captcha.v20190722.models.DescribeCaptchaMiniResultRequest;
import com.tencentcloudapi.captcha.v20190722.models.DescribeCaptchaMiniResultResponse;
import com.tencentcloudapi.captcha.v20190722.models.DescribeCaptchaResultRequest;
import com.tencentcloudapi.captcha.v20190722.models.DescribeCaptchaResultResponse;
import com.tencentcloudapi.common.Credential;
import com.tencentcloudapi.common.exception.TencentCloudSDKException;
import com.tencentcloudapi.common.profile.ClientProfile;
import com.tencentcloudapi.common.profile.HttpProfile;
import com.tencentcloudapi.cvm.v20170312.models.DescribeInstancesResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @author jwb
 * @date 2021/9/23 10:15
 */
@Component
public class DescribeCaptchaResult {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(DescribeCaptchaResult.class);
    @Value("${tc.capi.secretId:123}")
    private String secretId;
    @Value("${tc.capi.secretKey:123}")
    private String secretKey;
    @Value("${tc.captcha.appId:123}")
    private Long appId;
    @Value("${tc.captcha.secretKey:123}")
    private String appSecretKey;
    @Value("${tc.captcha.appIdSa:123}")
    private Long appIdSa;
    @Value("${tc.captcha.secretKeySa:123}")
    private String appSecretKeySa;
    @Value("${tc.captcha.appIdPc:123}")
    private Long appIdPc;
    @Value("${tc.captcha.appSecretKeyPc:123}")
    private String appSecretKeyPc;
    @Value("${tc.captcha.appIdMnp:191317334}")
    private Long appIdMnp;
    @Value("${tc.captcha.appSecretKeyMnp:123}")
    private String appSecretKeyMnp;

    /**
     * console(简称Cs)专用
     */
    public boolean checkTicket4Cs(String ticket, String randStr, String userIp) {
        return checkTicketLogic(ticket, randStr, userIp, appId, appSecretKey);
    }

    /**
     * superAdmin(简称Sa)专用
     */
    public boolean checkTicket4Sa(String ticket, String randStr, String userIp) {
        return checkTicketLogic(ticket, randStr, userIp, appIdSa, appSecretKeySa);
    }

    /**
     * mms官网登录 专用
     */
    private boolean checkTicket4Pc(String tcTicket, String tcRandStr, String userIp) {
        return checkTicketLogic(tcTicket, tcRandStr, userIp, appIdPc, appSecretKeyPc);
    }

    /**
     * 小程序登录 专用
     */
    private boolean checkTicket4Mnp(String tcTicket, String userIp) {
        return checkTicketMnp(tcTicket, userIp, appIdMnp, appSecretKeyMnp);
    }

    private boolean checkTicketLogic(String ticket, String randStr, String userIp, Long appId, String appSecretKey) {
        try {
            // 实例化一个认证对象，入参需要传入腾讯云账户secretId，secretKey,此处还需注意密钥对的保密
            // 密钥可前往https://console.cloud.tencent.com/cam/capi网站进行获取
            Credential cred = new Credential(secretId, secretKey);
            // 实例化一个http选项，可选的，没有特殊需求可以跳过
            HttpProfile httpProfile = new HttpProfile();
            httpProfile.setEndpoint("captcha.tencentcloudapi.com");
            // 实例化一个client选项，可选的，没有特殊需求可以跳过
            ClientProfile clientProfile = new ClientProfile();
            clientProfile.setHttpProfile(httpProfile);
            // 实例化要请求产品的client对象,clientProfile是可选的
            CaptchaClient client = new CaptchaClient(cred, "", clientProfile);
            // 实例化一个请求对象,每个接口都会对应一个request对象
            DescribeCaptchaResultRequest req = new DescribeCaptchaResultRequest();
            req.setCaptchaType(9L);
            req.setCaptchaAppId(appId);
            req.setAppSecretKey(appSecretKey);
            req.setTicket(ticket);
            req.setRandstr(randStr);
            req.setUserIp(userIp);
            // 返回的resp是一个DescribeCaptchaResultResponse的实例，与请求对象对应
            DescribeCaptchaResultResponse resp = client.DescribeCaptchaResult(req);
            if (resp != null) {
                log.info("checkTicket:{}", DescribeInstancesResponse.toJsonString(resp));
            }
            if (resp != null && resp.getCaptchaCode() == 1L) {
                return false;
            }
        } catch (TencentCloudSDKException e) {
            log.error(e.toString());
        }
        return true;
    }

    private boolean checkTicketMnp(String ticket, String userIp, Long appId, String appSecretKey) {
        try {
            // 实例化一个认证对象，入参需要传入腾讯云账户secretId，secretKey,此处还需注意密钥对的保密
            // 密钥可前往https://console.cloud.tencent.com/cam/capi网站进行获取
            Credential cred = new Credential(secretId, secretKey);
            // 实例化一个http选项，可选的，没有特殊需求可以跳过
            HttpProfile httpProfile = new HttpProfile();
            httpProfile.setEndpoint("captcha.tencentcloudapi.com");
            // 实例化一个client选项，可选的，没有特殊需求可以跳过
            ClientProfile clientProfile = new ClientProfile();
            clientProfile.setHttpProfile(httpProfile);
            // 实例化要请求产品的client对象,clientProfile是可选的
            CaptchaClient client = new CaptchaClient(cred, "", clientProfile);
            // 实例化一个请求对象,每个接口都会对应一个request对象
            DescribeCaptchaMiniResultRequest req = new DescribeCaptchaMiniResultRequest();
            req.setCaptchaType(9L);
            req.setCaptchaAppId(appId);
            req.setAppSecretKey(appSecretKey);
            req.setTicket(ticket);
            req.setUserIp(userIp);
            // 返回的resp是一个DescribeCaptchaResultResponse的实例，与请求对象对应
            DescribeCaptchaMiniResultResponse resp = client.DescribeCaptchaMiniResult(req);
            if (resp != null) {
                log.info("checkTicket:{}", DescribeInstancesResponse.toJsonString(resp));
            }
            if (resp != null && resp.getCaptchaCode() == 1L) {
                return false;
            }
        } catch (TencentCloudSDKException e) {
            log.error(e.toString());
        }
        return true;
    }

    public void checkSlid(String tcTicket, String tcRandStr, int term) {
        //校验滑动验证
        if (CommonUtil.isBlank(tcTicket)) {
            throw new ValidateException("请刷新页面后重试!");
        }
        String userIp = IpUtil.getClientIp();
        if (checkTicket(tcTicket, tcRandStr, userIp, term)) {
            throw new ValidateException("滑动验证失败,请重新点击滑块验证!");
        }
    }

    private boolean checkTicket(String tcTicket, String tcRandStr, String userIp, int term) {
        if (term == 1) {
            return checkTicket4Cs(tcTicket, tcRandStr, userIp);
        } else if (term == 2) {
            return checkTicket4Sa(tcTicket, tcRandStr, userIp);
        } else if (term == 3) {
            return checkTicket4Mnp(tcTicket, userIp);
        }
        return checkTicket4Pc(tcTicket, tcRandStr, userIp);
    }
}
