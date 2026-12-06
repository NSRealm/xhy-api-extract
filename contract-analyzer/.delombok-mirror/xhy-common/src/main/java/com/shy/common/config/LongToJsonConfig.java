package com.shy.common.config;

import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.NumberUtil;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.databind.ser.std.NumberSerializers;
import com.shy.common.util.DateUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.Date;

/**
 * @author lxl
 */
@Configuration
public class LongToJsonConfig {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(LongToJsonConfig.class);

    @Bean
    public Jackson2ObjectMapperBuilderCustomizer customConverters() {
        return jacksonObjectMapperBuilder -> {
            SimpleModule simpleModule = new SimpleModule();
            NumberSerializers.LongSerializer longSerializer = new NumberSerializers.LongSerializer(Long.class);
            simpleModule.addSerializer(Long.class, new CustomLongSerializer(longSerializer));
            simpleModule.addSerializer(Long.TYPE, new CustomLongSerializer(longSerializer));
            jacksonObjectMapperBuilder.deserializerByType(Boolean.class, new JsonDeserializer<Boolean>() {
                @Override
                public Boolean deserialize(JsonParser jsonParser, DeserializationContext deserializationContext) throws IOException {
                    if (StringUtils.isBlank(jsonParser.getText())) {
                        return null;
                    }
                    return "1".equals(jsonParser.getText()) || "true".equals(jsonParser.getText());
                }
            }).modules(simpleModule);
            
            //处理时间戳 过滤只传年份的情况
            jacksonObjectMapperBuilder.deserializerByType(Date.class, new JsonDeserializer<Date>() {
                @Override
                public Date deserialize(JsonParser jsonParser, DeserializationContext context) throws IOException {
                    String text = jsonParser.getText();
                    Date parse = null;
                    try {
                        if (NumberUtil.isNumber(text) && Long.parseLong(text) > 9999) {
                            parse = new Date(Long.parseLong(text));
                        } else {
                            parse = DateUtils.parseDate(text);
                        }
                    } catch (Exception ignored) {
                    }
                    return parse;
                }
            }).dateFormat(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")).modules(simpleModule);
            jacksonObjectMapperBuilder.deserializerByType(LocalDate.class, new JsonDeserializer<LocalDate>() {
                @Override
                public LocalDate deserialize(JsonParser jsonParser, DeserializationContext context) throws IOException {
                    String text = jsonParser.getText();
                    if (StringUtils.isBlank(text)) {
                        return null;
                    }
                    LocalDate parse;
                    try {
                        parse = LocalDateTimeUtil.parseDate(text, "yyyy-MM-dd HH:mm:ss");
                    } catch (Exception ignored) {
                        try {
                            parse = LocalDateTimeUtil.parseDate(text, "yyyy-MM-dd");
                        } catch (Exception e) {
                            parse = null;
                            log.error("日期格式化异常,text:{}", text, e);
                        }
                    }
                    return parse;
                }
            }).dateFormat(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")).modules(simpleModule);
            simpleModule.addSerializer(LocalDate.class, new JsonSerializer<LocalDate>() {
                @Override
                public void serialize(LocalDate value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
                    String text = null;
                    if (value != null) {
                        text = LocalDateTimeUtil.format(value, "yyyy-MM-dd");
                    }
                    gen.writeString(text);
                }
            });
            simpleModule.addSerializer(Double.class, new JsonSerializer<Double>() {
                @Override
                public void serialize(Double value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
                    if (value != null) {
                        // 使用 BigDecimal 进行精确的四舍五入，避免精度丢失
                        BigDecimal decimal = BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP);
                        gen.writeNumber(decimal.doubleValue());
                    }
                }
            });
        };
    }
}
