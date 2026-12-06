package com.shy.db.pay.context;

import com.shy.common.util.JsonUtils;
import com.shy.db.pay.bo.PayNotifyRequestBo;
import com.shy.db.pay.event.PayNotifyEvent;
import com.shy.db.pay.parser.PayNotifyRequestParser;
import org.springframework.context.ApplicationContext;
import javax.annotation.Resource;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.*;

/**
 * @author lxl
 * @Description 支付回调请求解析器链
 * @createTime 2023年12月06日 10:25:00
 */
@Component
public class PayNotifyRequestParserChain implements ApplicationListener<ContextRefreshedEvent> {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(PayNotifyRequestParserChain.class);
    private List<PayNotifyRequestParser> parsers;
    @Resource
    private ApplicationContext applicationContext;

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        // 只处理本 Bean 所在上下文的事件：子上下文（Feign 等）也会触发刷新，此时主上下文可能仍在初始化，
        // getBeansOfType 会拿到不全的 Bean 快照；刷新后收集可保证集合完整（xhy Bean 循环依赖治理 #4049）
        if (event.getApplicationContext() != applicationContext) {
            return;
        }
        Map<String, PayNotifyRequestParser> requestParserMap = applicationContext.getBeansOfType(PayNotifyRequestParser.class);
        this.parsers = new ArrayList<>(requestParserMap.values());
    }

    public PayNotifyRequestBo parse(HttpServletRequest request, PayNotifyEvent event) throws IOException {
        Map<String, String> requestParams = this.parsers.get(0).getRequestData(request);
        log.info("======支付回调参数：{}", requestParams);
        event.setRawBody(JsonUtils.objectToJson(requestParams));
        for (PayNotifyRequestParser parser : this.parsers) {
            PayNotifyRequestBo requestBo = null;
            try {
                requestBo = parser.parse(request);
            } catch (Exception e) {
                log.info("尝试解析回调参数失败：{}", parser.getClass().getSimpleName(), e);
            }
            if (requestBo != null) {
                return requestBo;
            }
        }
        return null;
    }

    public PayNotifyRequestBo parseRefund(HttpServletRequest request, String mchKey) throws IOException {
        Map<String, String> requestParams = this.parsers.get(0).getRequestData(request);
        log.info("======退款回调参数：{}", requestParams);
        for (PayNotifyRequestParser parser : this.parsers) {
            PayNotifyRequestBo requestBo = null;
            try {
                requestBo = parser.parseRefund(request, mchKey);
            } catch (Exception e) {
                log.info("退款尝试解析回调参数失败：{}", parser.getClass().getSimpleName(), e);
            }
            if (requestBo != null) {
                return requestBo;
            }
        }
        return null;
    }
}
