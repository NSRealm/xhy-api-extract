package com.shy.common.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.io.*;
import java.net.URL;
import java.net.URLConnection;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * @author jwb
 */
@Component
public class BaiduUrlSubmit {

    private static final String URL = "http://data.zz.baidu.com/urls";

    private static final Logger logger = LoggerFactory.getLogger(BaiduUrlSubmit.class);

    @Value("${baidu.url.submit.token:XSol9LHp81OARwId}")
    private String token;

    @Async
    public CompletableFuture<String> post(String site, List<String> urlList) {
        StringBuilder result = new StringBuilder();
        PrintWriter out = null;
        BufferedReader in = null;
        InputStreamReader isr = null;
        InputStream is = null;
        try {
            String urlsStr = urlsArrToString(urlList);
            String reqUrl = URL + "?site=" + site + "&token=" + token;
            logger.info("BaiduUrlSubmit reqUrl:" + reqUrl);
            logger.info("BaiduUrlSubmit urlsStr:" + urlsStr);
            //建立URL之间的连接
            URLConnection conn = new URL(reqUrl).openConnection();
            //设置通用的请求属性
            conn.setRequestProperty("User-Agent", "curl/7.12.1");
            conn.setRequestProperty("Host", "data.zz.baidu.com");
            conn.setRequestProperty("Content-Type", "text/plain");
            conn.setRequestProperty("Content-Length", urlsStr.length() + "");

            //发送POST请求必须设置如下两行
            conn.setDoInput(true);
            conn.setDoOutput(true);

            //获取conn对应的输出流
            out = new PrintWriter(conn.getOutputStream());
            out.print(urlsStr);
            //进行输出流的缓冲
            out.flush();
            //通过BufferedReader输入流来读取Url的响应
            is = conn.getInputStream();
            isr = new InputStreamReader(is);
            in = new BufferedReader(isr);
            String line;
            while ((line = in.readLine()) != null) {
                result.append(line);
            }
            logger.info("BaiduUrlSubmit result:" + result);
        } catch (Exception e) {
            logger.error("发送post请求出现异常！", e);
        } finally {
            try {
                if (in != null) {
                    in.close();
                }
                if (isr != null) {
                    isr.close();
                }
                if (is != null) {
                    is.close();
                }
                if (out != null) {
                    out.close();
                }
            } catch (IOException ex) {
                logger.error("BaiduUrlSubmit error:", ex);
            }
        }
        return CompletableFuture.completedFuture(result.toString());
    }

    /**
     * Array转String
     *
     * @param urlList urlList
     * @return String
     */
    private static String urlsArrToString(List<String> urlList) {
        StringBuilder tempResult = new StringBuilder();
        for (int i = 0; i < urlList.size(); i++) {
            if (i == urlList.size() - 1) {
                tempResult.append(urlList.get(i));
            } else {
                tempResult.append(urlList.get(i)).append("\n");
            }
        }
        return tempResult.toString().trim();
    }
}

