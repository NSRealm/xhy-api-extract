package com.shy.common.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.HeaderParameter;
import org.springdoc.core.GroupedOpenApi;
import org.springdoc.core.customizers.GlobalOpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;

/**
 * Swagger3接口文档配置
 * 文档地址:<a href="http://localhost:8090/doc.html">Swagger3</a>
 * 文档地址:<a href="http://localhost:8092/doc.html">Swagger3</a>
 *
 * @author lxl
 * @date 2024/9/12
 */
@Configuration
@Profile(value = {"dev", "dep"})
public class Swagger3Config {

    /**
     * 设置基本信息
     */
    @Bean
    public OpenAPI customDocket() {
        return new OpenAPI()
                .info(new Info()
                    .title("协会易api文档")
                    .description("协会易api文档")
                    .contact(new Contact().name("协会易").url("https://www.xiehuiyi.com").email("8003@xiehuiyi.com"))
                    .version("1.0"));
    }

    @Bean
    @Order(1)
    public GlobalOpenApiCustomizer globalHeader() {
        return openApi -> openApi.getPaths().values().stream()
                .flatMap(pathItem -> pathItem.readOperations().stream())
                .forEach(operation -> operation.addParametersItem(
                        new HeaderParameter()
                                .name("SWAGGER")
                                .description("标识头，携带跳过鉴权")
                                .required(true)
                                .schema(new StringSchema()._default("access"))));
    }

    /**
     * 文档分组
     * @return
     */
    @Bean
    public GroupedOpenApi consoleOpenApi() {
        return GroupedOpenApi.builder()
                .group("管理后台api")
                .packagesToScan("com.shy.admin.controller")
                .build();
    }

    @Bean
    public GroupedOpenApi minaOpenApi() {
        return GroupedOpenApi.builder()
                .group("小程序api")
                .packagesToScan("com.shy.wx.controller")
                .build();
    }

    @Bean
    public GroupedOpenApi mmsOpenApi() {
        return GroupedOpenApi.builder()
                .group("mms")
                .packagesToScan("com.shy.mms.controller")
                .build();
    }

    @Bean
    public GroupedOpenApi minaAdminOpenApi() {
        return GroupedOpenApi.builder()
                .group("管理端小程序api")
                .packagesToScan("com.shy.minaAdmin.controller")
                .build();
    }

    @Bean
    public GroupedOpenApi superAdminOpenApi() {
        return GroupedOpenApi.builder()
                .group("超管api")
                .packagesToScan("com.shy.superAdmin.controller")
                .build();
    }

    @Bean
    public GroupedOpenApi qrOpenApi() {
        return GroupedOpenApi.builder()
                .group("登录二维码api")
                .packagesToScan("com.shy.qr.controller")
                .build();
    }

    @Bean
    public GroupedOpenApi pcWebOpenApi() {
        return GroupedOpenApi.builder()
                .group("官网api")
                .packagesToScan("com.shy.pcWeb.controller")
                .build();
    }

    @Bean
    public GroupedOpenApi esOpenApi() {
        return GroupedOpenApi.builder()
                .group("搜索api")
                .packagesToScan("com.es.controller")
                .build();
    }

    @Bean
    public GroupedOpenApi decOpenApi() {
        return GroupedOpenApi.builder()
                .group("项目申报api")
                .packagesToScan("com.declare.controller")
                .build();
    }

    @Bean
    public GroupedOpenApi infoOpenApi() {
        return GroupedOpenApi.builder()
                .group("信息发布api")
                .packagesToScan("com.info.controller")
                .build();
    }

    @Bean
    public GroupedOpenApi serverOpenApi() {
        return GroupedOpenApi.builder()
                .group("内部调用api")
                .packagesToScan("com.shy.server")
                .build();
    }

}
