package com.shy.common.config;

import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.io.IoUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import feign.FeignException;
import feign.Response;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.ObjectFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.http.HttpMessageConverters;
import org.springframework.cloud.openfeign.support.HttpMessageConverterCustomizer;
import org.springframework.cloud.openfeign.support.SpringDecoder;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.Charset;

/**
 * 自定义feign解码器，提前读取服务调用返回的错误信息
 */
@Component
public class CustomFeignDecoder extends SpringDecoder {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(CustomFeignDecoder.class);

    public CustomFeignDecoder(ObjectFactory<HttpMessageConverters> messageConverters, ObjectProvider<HttpMessageConverterCustomizer> customizers) {
        super(messageConverters, customizers);
    }

    @Override
    public Object decode(Response response, Type type) throws IOException, FeignException {
        // 1. 读取响应体内容
        String body = "";
        if (response.body() != null) {
            body = IoUtil.read(response.body().asInputStream(), Charset.defaultCharset());
        }
        // 2. 检查错误信息
        if (StringUtils.isNotBlank(body) && body.trim().startsWith("{")) {
            JSONObject result = JSON.parseObject(body);
            Integer errno = result.getInteger("errno");
            if (errno != null && errno != 0) {
                throw new ValidateException(result.getString("errmsg"));
            }
        }
        // 3. 重新构建Response对象，提供新的InputStream
        Response newResponse = rebuildResponse(response, body);
        // 4. 调用父类方法进行解码
        return super.decode(newResponse, type);
    }

    /**
     * 重新构建Response对象，提供新的InputStream
     */
    private Response rebuildResponse(Response originalResponse, String body) {
        return Response.builder().status(originalResponse.status()).reason(originalResponse.reason()).headers(originalResponse.headers()).request(originalResponse.request()).body(body.getBytes(Charset.defaultCharset())).build();
    }
}
