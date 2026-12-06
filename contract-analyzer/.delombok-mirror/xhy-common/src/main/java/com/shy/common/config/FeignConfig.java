package com.shy.common.config;

import feign.Client;
import feign.codec.Decoder;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
public class FeignConfig {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(FeignConfig.class);

    @Bean
    @Profile("dev")
    public Client feignClient() {
        return new Client.Default(null, null);
    }
}
