package com.shy.db.service.impl;

import com.shy.db.service.QyWxBotMessageService;
import org.apache.http.HttpStatus;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.io.IOException;

/**
 * 企业微信机器人消息推送
 *
 * @author jwb
 * @date 2023-02-01 14:57
 */
@Service
public class QyWxBotMessageServiceImpl implements QyWxBotMessageService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(QyWxBotMessageServiceImpl.class);
    @Value("${qyWXBotUrl:https://qyapi.weixin.qq.com/cgi-bin/webhook/send?key=281c307c-34de-469d-81ac-6f8dff6a2267}")
    private String url;

    /**
     * 发送普通文本消息
     *
     * @param content 文本内容
     */
    @Override
    public String sendText(String content) {
        content = "{\n" + "   \"msgtype\": \"text\",\n" + "   \"text\": {\n" + "    \"content\": \"" + content + "\",\n" + "    \"mentioned_list\":[\"wangqing\",\"@all\"],\n" + "  }\n" + "}";
        return send(content);
    }

    /**
     * 发送markdown消息
     *
     * @param content markdown消息内容
     */
    @Override
    public String sendMarkdown(String content) {
        content = "{\n" + "   \"msgtype\": \"markdown\",\n" + "   \"markdown\": {\n" + "    \"content\": \"" + content + "\",\n" + "    \"mentioned_list\":[\"wangqing\",\"@all\"],\n" + "  }\n" + "}";
        return send(content);
    }

    private String send(String textMsg) {
        CloseableHttpClient httpClient = null;
        CloseableHttpResponse response = null;
        try {
            httpClient = HttpClients.createDefault();//实例化对象
            HttpPost httpPost = new HttpPost(url);//url地址
            httpPost.addHeader("Content-Type", "application/json; charset=utf-8");//发送消息的格式;
            StringEntity se = new StringEntity(textMsg, "utf-8");//编码转换
            httpPost.setEntity(se);
            response = httpClient.execute(httpPost);
            //发送成功接收返回值
            if (response.getStatusLine().getStatusCode() == HttpStatus.SC_OK) {
                String result = EntityUtils.toString(response.getEntity(), "utf-8");
                log.info("发送微信机器人消息成功 " + result);
                return result;
            } else {
                log.error("发送微信机器人消息失败");
            }
        } catch (IOException e) {
            log.error(e.getMessage(), e);
        } finally {
            // 关闭
            if (httpClient != null) {
                try {
                    httpClient.close();
                } catch (IOException e) {
                    log.error(e.getMessage(), e);
                }
            }
            if (response != null) {
                try {
                    response.close();
                } catch (IOException e) {
                    log.error(e.getMessage(), e);
                }
            }
        }
        log.error("发送微信机器人消息失败");
        return null;
    }
}
