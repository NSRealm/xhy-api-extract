package com.shy.common.config;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;

public class CustomLongSerializer extends JsonSerializer<Long> {
    private final JsonSerializer<Object> defaultSerializer;
    
    public CustomLongSerializer(JsonSerializer<Object> defaultSerializer) {
        this.defaultSerializer = defaultSerializer;
    }
    
    @Override
    public void serialize(Long value, JsonGenerator gen, SerializerProvider provider)
        throws IOException {
        // 如果是total字段，使用默认序列化器
        if ("total".equals(gen.getOutputContext().getCurrentName())) {
            defaultSerializer.serialize(value, gen, provider);
        } else {
            gen.writeString(value.toString());
        }
    }
}