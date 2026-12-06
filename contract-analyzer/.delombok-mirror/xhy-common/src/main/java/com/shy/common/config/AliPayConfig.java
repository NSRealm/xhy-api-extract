package com.shy.common.config;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.CertAlipayRequest;
import com.alipay.api.DefaultAlipayClient;
import com.shy.common.enums.Constants;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.io.IOException;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/9/12
 */
@Configuration
public class AliPayConfig {
    @Value("${aliPay.appId}")
    private String appId;
    @Value("${aliPay.merchantPrivateKey}")
    private String merchantPrivateKey;
    @Value("${aliPay.merchantCertPath:D:\\opt\\cert\\aliPay/appCertPublicKey_2021001193655822.crt}")
    private String merchantCertPath;
    @Value("${aliPay.aliPayCertPath:D:\\opt\\cert\\aliPay/alipayCertPublicKey_RSA2.crt}")
    private String aliPayCertPath;
    @Value("${aliPay.aliPayRootCertPath:D:\\opt\\cert\\aliPay/alipayRootCert.crt}")
    private String aliPayRootCertPath;
    @Value("${aliPay.notifyUrl}")
    private String notifyUrl;
    @Value("${aliPay.returnUrl}")
    private String returnUrl;

    @Bean
    public AlipayClient config() throws AlipayApiException, IOException {
        return new DefaultAlipayClient(getClientParams());
    }

    private CertAlipayRequest getClientParams() {
        setDevPath();
        CertAlipayRequest certParams = new CertAlipayRequest();
        certParams.setServerUrl("https://openapi.alipay.com/gateway.do");
        //请更换为您的AppId
        certParams.setAppId(appId);
        //请更换为您的PKCS8格式的应用私钥
        certParams.setPrivateKey(merchantPrivateKey);
        //请更换为您使用的字符集编码，推荐采用utf-8
        certParams.setCharset("utf-8");
        certParams.setFormat("json");
        certParams.setSignType("RSA2");
        //请更换为您的应用公钥证书文件路径
        certParams.setCertPath((merchantCertPath));
        //请更换您的支付宝公钥证书文件路径
        certParams.setAlipayPublicCertPath((aliPayCertPath));
        //更换为支付宝根证书文件路径
        certParams.setRootCertPath((aliPayRootCertPath));
        return certParams;
    }

    private void setDevPath() {
        if (Constants.isDev()) {
            merchantCertPath = "D:\\opt\\cert\\aliPay/appCertPublicKey_2021001193655822.crt";
            aliPayCertPath = "D:\\opt\\cert\\aliPay/alipayCertPublicKey_RSA2.crt";
            aliPayRootCertPath = "D:\\opt\\cert\\aliPay/alipayRootCert.crt";
        }
    }

    public String getAppId() {
        return this.appId;
    }

    public String getMerchantPrivateKey() {
        return this.merchantPrivateKey;
    }

    public String getMerchantCertPath() {
        return this.merchantCertPath;
    }

    public String getAliPayCertPath() {
        return this.aliPayCertPath;
    }

    public String getAliPayRootCertPath() {
        return this.aliPayRootCertPath;
    }

    public String getNotifyUrl() {
        return this.notifyUrl;
    }

    public String getReturnUrl() {
        return this.returnUrl;
    }
}
