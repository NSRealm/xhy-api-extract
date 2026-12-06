package com.shy.common.util;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import com.shy.common.prop.CosConfig;
import com.tencentcloudapi.common.Credential;
import com.tencentcloudapi.common.exception.TencentCloudSDKException;
import com.tencentcloudapi.common.profile.ClientProfile;
import com.tencentcloudapi.common.profile.HttpProfile;
import com.tencentcloudapi.monitor.v20180724.MonitorClient;
import com.tencentcloudapi.monitor.v20180724.models.GetMonitorDataRequest;
import com.tencentcloudapi.monitor.v20180724.models.GetMonitorDataResponse;
import com.tencentcloudapi.teo.v20220901.TeoClient;
import com.tencentcloudapi.teo.v20220901.models.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.Date;

/**
 * 用户网络流量工具类
 *
 * @author jwb
 * @date 2022/7/12 14:12
 */
@Component
public class CdnFlowStatUtil {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(CdnFlowStatUtil.class);
    @Autowired
    private CosConfig cosConfig;

    public static void main(String[] args) {
        System.out.println(DateUtil.format(new Date(), DatePattern.UTC_PATTERN));
        System.out.println(COSClientUtils.getFileSizeShow(14423060L));
        System.out.println(COSClientUtils.getFileSizeShow(3423271367133L));
        System.out.println(COSClientUtils.getFileSizeShow(65185842642L));
        System.out.println(COSClientUtils.getFileSizeShow(480942420325L));
        System.out.println(COSClientUtils.getFileSizeShow(117013925569L));
        System.out.println(COSClientUtils.getFileSizeShow(915395L));
    }

    public DescribeZonesResponse getZoneList() throws TencentCloudSDKException {
        TeoClient teoClient = getTeoClient();
        DescribeZonesRequest request = new DescribeZonesRequest();
        return teoClient.DescribeZones(request);
    }

    public DescribeTopL7AnalysisDataResponse listTopData4Eo(Date statTime, String zoneId) {
        // 实例化一个请求对象,每个接口都会对应一个request对象
        DescribeTopL7AnalysisDataRequest request = new DescribeTopL7AnalysisDataRequest();
        request.setStartTime(DateUtil.format(DateUtil.beginOfDay(statTime), DatePattern.UTC_PATTERN));
        request.setEndTime(DateUtil.format(DateUtil.endOfDay(statTime), DatePattern.UTC_PATTERN));
        request.setMetricName("l7Flow_outFlux_url");
        request.setLimit(1000L);
        request.setZoneIds(new String[] {zoneId});
        try {
            TeoClient client = getTeoClient();
            return client.DescribeTopL7AnalysisData(request);
        } catch (TencentCloudSDKException e) {
            log.error(e.getMessage(), e);
        }
        return null;
    }

    private TeoClient getTeoClient() {
        // 实例化一个认证对象，入参需要传入腾讯云账户secretId，secretKey,此处还需注意密钥对的保密
        // 密钥可前往https://console.cloud.tencent.com/cam/capi网站进行获取
        Credential cred = new Credential(cosConfig.getSecretId(), cosConfig.getSecretKey());
        // 实例化一个http选项，可选的，没有特殊需求可以跳过
        HttpProfile httpProfile = new HttpProfile();
        httpProfile.setEndpoint("teo.tencentcloudapi.com");
        // 实例化一个client选项，可选的，没有特殊需求可以跳过
        ClientProfile clientProfile = new ClientProfile();
        clientProfile.setHttpProfile(httpProfile);
        // 实例化要请求产品的client对象,clientProfile是可选的
        return new TeoClient(cred, "", clientProfile);
    }

    public GetMonitorDataResponse getMonitorData(GetMonitorDataRequest request) {
        try {
            // 实例化一个认证对象，入参需要传入腾讯云账户secretId，secretKey,此处还需注意密钥对的保密
            // 密钥可前往https://console.cloud.tencent.com/cam/capi网站进行获取
            Credential cred = new Credential(cosConfig.getSecretId(), cosConfig.getSecretKey());
            // 实例化一个http选项，可选的，没有特殊需求可以跳过
            HttpProfile httpProfile = new HttpProfile();
            httpProfile.setEndpoint("monitor.tencentcloudapi.com");
            // 实例化一个client选项，可选的，没有特殊需求可以跳过
            ClientProfile clientProfile = new ClientProfile();
            clientProfile.setHttpProfile(httpProfile);
            // 实例化要请求产品的client对象,clientProfile是可选的
            MonitorClient client = new MonitorClient(cred, "ap-shanghai", clientProfile);
            // 实例化一个请求对象,每个接口都会对应一个request对象
            // 返回的resp是一个GetMonitorDataResponse的实例，与请求对象对应
            GetMonitorDataResponse resp = client.GetMonitorData(request);
            String respStr = DescribeBillingDataResponse.toJsonString(resp);
            // 输出json格式的字符串回包
            log.info(respStr);
            return resp;
        } catch (TencentCloudSDKException e) {
            log.error(e.getMessage(), e);
        }
        return null;
    }

    public DescribeBillingDataResponse getDescribeBillingData(Date statTime) throws TencentCloudSDKException {
        TeoClient teoClient = getTeoClient();
        // 实例化一个请求对象,每个接口都会对应一个request对象
        DescribeBillingDataRequest request = new DescribeBillingDataRequest();
        request.setStartTime(DateUtil.format(DateUtil.beginOfDay(statTime), DatePattern.UTC_PATTERN));
        request.setEndTime(DateUtil.format(DateUtil.endOfDay(statTime), DatePattern.UTC_PATTERN));
        String[] zoneIds1 = {"*"};
        request.setZoneIds(zoneIds1);
        request.setMetricName("acc_flux");
        request.setInterval("day");
        // 返回的resp是一个DescribeBillingDataResponse的实例，与请求对象对应
        return teoClient.DescribeBillingData(request);
    }
}
