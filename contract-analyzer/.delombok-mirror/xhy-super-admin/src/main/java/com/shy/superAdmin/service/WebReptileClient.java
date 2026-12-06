package com.shy.superAdmin.service;

import com.shy.common.util.RestHttpUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * 网页爬虫java客户端
 *
 * @author jwb
 * @date 2021/9/27 3:26 下午
 */
@Service
public class WebReptileClient {

    @Autowired
    private RestTemplate restTemplate;

    @Value("${webReptile.domain:http://127.0.0.1:8111}")
    private String webReptileDomain;

    public Map parseHtml(String htmlUrl, String isGzip, String encoding) {
        String url = webReptileDomain + "/parseHtml";
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("htmlUrl", htmlUrl);
        params.add("encoding", encoding);
        params.add("isGzip", isGzip);
        return RestHttpUtil.sendPostRequest(restTemplate, url, params);
    }
}
