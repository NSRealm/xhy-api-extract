package com.shy.db.pay.parser;

import com.shy.common.util.JsonUtils;
import com.shy.db.pay.bo.PayNotifyRequestBo;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * @author lxl
 * @Description 微信支付回调请求解析器
 * @createTime 2023年12月06日 10:25:00
 */
public interface PayNotifyRequestParser {

    PayNotifyRequestBo parse(HttpServletRequest request) throws IOException;

    PayNotifyRequestBo parseRefund(HttpServletRequest request, String mchKey) throws IOException;

    default Map<String, String> getRequestData(HttpServletRequest request) {
        Map<String, String> data = new HashMap<>();
        // 获取查询参数
        request.getParameterMap().forEach((key, values) -> {
            if (values.length == 1) {
                data.put(key, values[0]);
            } else {
                data.put(key, JsonUtils.objectToJson(values));
            }
        });
        return data;
    }
}
