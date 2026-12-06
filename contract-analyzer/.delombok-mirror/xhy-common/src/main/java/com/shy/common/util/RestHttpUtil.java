package com.shy.common.util;

import org.springframework.http.*;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * @Author jwb
 * @Date 2021/09/22 14:15
 * 类说明：利用restTemplate进行post和get请求的工具类
 */
public class RestHttpUtil {

    private RestHttpUtil() {
    }

    public static String postForEntity(RestTemplate restTemplate, String url, Map<String, String> requestBody) {
        // headers
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.setContentType(MediaType.APPLICATION_JSON);
        // body
        HttpEntity<Map<String, String>> requestEntity = new HttpEntity<>(requestBody, requestHeaders);
        ResponseEntity<String> responseEntity = restTemplate.postForEntity(url, requestEntity, String.class);
        String responseEntityStr = responseEntity.getBody();
        return responseEntityStr;
    }

    public static Map sendPostRequest(RestTemplate restTemplate, String url, MultiValueMap<String, String> params) {
        HttpHeaders headers = new HttpHeaders();
        HttpMethod method = HttpMethod.POST;
        // 以表单的方式提交
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        //将请求头部和参数合成一个请求
        HttpEntity<MultiValueMap<String, String>> requestEntity = new HttpEntity<>(params, headers);
        //执行HTTP请求，将返回的结构使用ResultVO类格式化
        ResponseEntity<Map> responseEntity = restTemplate.exchange(url, method, requestEntity, Map.class);
        return responseEntity.getBody();
    }

    // Post表单提交
    public static String sendPostRequestForm(RestTemplate restTemplate, String url,
                                             MultiValueMap<String, Object> params) {
        HttpHeaders headers = new HttpHeaders();
        HttpMethod method = HttpMethod.POST;
        // 以表单的方式提交
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        // 将请求头部和参数合成一个请求
        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(params, headers);
        // 执行HTTP请求，将返回的结构使用ResultVO类格式化
        ResponseEntity<String> responseEntity = restTemplate.exchange(url, method, requestEntity, String.class);
        return responseEntity.getBody();
    }

    // Get提交
    public static String sendGetRequest(RestTemplate restTemplate, String url) {
        return restTemplate.getForObject(url, String.class);
    }

    // PostJson提交
    public static String sendPostRequestJson(RestTemplate restTemplate, String url, String requestBody) {
        // headers
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.setContentType(MediaType.APPLICATION_JSON);
        // body
        HttpEntity<String> requestEntity = new HttpEntity<>(requestBody, requestHeaders);
        ResponseEntity<String> responseEntity = restTemplate.postForEntity(url, requestEntity, String.class);
        return responseEntity.getBody();
    }
}
