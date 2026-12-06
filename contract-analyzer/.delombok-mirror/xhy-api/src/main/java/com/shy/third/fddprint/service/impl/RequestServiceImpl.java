package com.shy.third.fddprint.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONUtil;
import com.shy.db.entity.XhyFddPrinter;
import com.shy.db.service.XhyFddPrinterService;
import com.shy.third.fddprint.dto.BaseApiResponse;
import com.shy.third.fddprint.dto.FddApiConfig;
import com.shy.third.fddprint.dto.OpenApiRequest;
import com.shy.third.fddprint.service.RequestService;
import com.shy.third.fddprint.util.SignUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

@Service
public class RequestServiceImpl implements RequestService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(RequestServiceImpl.class);
    private static final Map<Integer, FddApiConfig> COMMON_DATA_CACHE = new HashMap<>();
    @Autowired
    private XhyFddPrinterService fddPrinterService;
    @Value("${fdd.httpAddress}")
    private String httpAddress;

    @Override
    public String sendHttpRequest(Integer shId, String url, String bizData) {
        url = httpAddress + url;
        FddApiConfig config = getConfig(shId);
        String nonce = System.currentTimeMillis() + "";
        String sign = SignUtil.makeSign(bizData + nonce, config.getAppSecret());
        OpenApiRequest pubApiRequest = new OpenApiRequest();
        pubApiRequest.setAppId(config.getAppId());
        pubApiRequest.setBizData(bizData);
        pubApiRequest.setNonce(nonce);
        pubApiRequest.setTimestamp(nonce);
        Map<String, String> header = new HashMap<>();
        header.put("sign", sign);
        String postData = JSONUtil.toJsonStr(pubApiRequest);
        String result = HttpRequest.post(url).headerMap(header, false).body(postData).timeout(10000).execute().body();
        if (result == null) {
            throw new ValidateException("网络开小差了，请联系管理员或稍后再试");
        }
        BaseApiResponse captchaResp = JSONUtil.toBean(result, BaseApiResponse.class);
        Integer code = captchaResp.getCode();
        if (code == 200) {
            return captchaResp.getData().toString();
        } else {
            throwErrorCode(captchaResp);
        }
        return null;
    }

    private void throwErrorCode(BaseApiResponse captchaResp) {
        Integer code = captchaResp.getCode();
        if (code == 40003) {
            log.error("峰达达原始错误报文信息：{}", captchaResp.getDesc());
            throw new ValidateException("打印机离线，请打开打印机或重启打印机再试");
        } else if (code == 40004) {
            log.error("峰达达原始错误报文信息：{}", captchaResp.getDesc());
            throw new ValidateException("打印机未授权，请打开打印机或重启打印机再试");
        } else if (code == 40005) {
            log.error("峰达达原始错误报文信息：{}", captchaResp.getDesc());
            throw new ValidateException(40005, "打印机绑定断开，请重新绑定");
        } else if (code == 40006) {
            log.error("峰达达原始错误报文信息：{}", captchaResp.getDesc());
            throw new ValidateException("打印机系统错误，请等待五分钟再试");
        } else {
            log.error("峰达达原始错误报文信息：{}", captchaResp.getDesc());
            throw new ValidateException("网络开小差了，请联系管理员或稍后再试");
        }
    }

    private FddApiConfig getConfig(Integer shId) {
        FddApiConfig config = COMMON_DATA_CACHE.get(shId);
        if (config == null) {
            XhyFddPrinter fddPrinter = fddPrinterService.getByShId(shId, true);
            if (fddPrinter == null) {
                throw new ValidateException("抱歉，您还没有开通打印服务，请联系协会易工作人员进行开通使用");
            }
            FddApiConfig config1 = new FddApiConfig();
            BeanUtils.copyProperties(fddPrinter, config1);
            COMMON_DATA_CACHE.put(shId, config1);
            return config1;
        }
        return config;
    }
}
