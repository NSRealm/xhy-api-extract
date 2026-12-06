package com.shy.common.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import org.jetbrains.annotations.NotNull;
import org.springframework.util.StreamUtils;
import org.springframework.web.util.ContentCachingRequestWrapper;

import javax.servlet.ReadListener;
import javax.servlet.ServletInputStream;
import javax.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.reflect.Array;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * HttpServletRequest 包装器：
 * 1) 缓存请求体内容，支持重复读取
 * 2) 提供 JSON 解析便捷方法
 */
public class CachedJsonRequestWrapper extends ContentCachingRequestWrapper {

	private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

	private byte[] cachedBody;

	public CachedJsonRequestWrapper(HttpServletRequest request) throws IOException {
		// 读取并缓存请求体（同时触发父类缓存）
		super(request);
		//是json请求才提前读取流
		if (isJsonRequest()) {
			this.cachedBody = StreamUtils.copyToByteArray(request.getInputStream());
		}
	}

	@NotNull
	@Override
	public ServletInputStream getInputStream() {
		final ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(getBodyBytes());
		return new ServletInputStream() {
			@Override
			public boolean isFinished() {
				return byteArrayInputStream.available() == 0;
			}

			@Override
			public boolean isReady() {
				return true;
			}

			@Override
			public void setReadListener(ReadListener readListener) {
			}

			@Override
			public int read() {
				return byteArrayInputStream.read();
			}
		};
	}

	@NotNull
	@Override
	public BufferedReader getReader() {
		return new BufferedReader(new InputStreamReader(getInputStream(), getCharset()));
	}

	public boolean isJsonRequest() {
		String contentType = getContentType();
		return contentType != null && contentType.toLowerCase().contains("application/json");
	}

	public Charset getCharset() {
		String encoding = getCharacterEncoding();
		return Charset.forName(encoding);
	}

	public byte[] getBodyBytes() {
		if (this.cachedBody == null || this.cachedBody.length == 0) {
			byte[] fromParent = super.getContentAsByteArray();
			this.cachedBody = fromParent.length > 0 ? fromParent : new byte[0];
		}
		return this.cachedBody;
	}

	@NotNull
	@Override
	public Map<String, String[]> getParameterMap() {
		Map<String, String[]> original = super.getParameterMap();
		byte[] bodyBytes = getBodyBytes();
		if (bodyBytes == null || bodyBytes.length == 0) {
			return original;
		}
		String body = new String(bodyBytes, getCharset() != null ? getCharset() : StandardCharsets.UTF_8);
		if (body.isEmpty()) {
			return original;
		}
		try {
			// 检测 JSON 类型
			JsonNode jsonNode = OBJECT_MAPPER.readTree(body);
			if (jsonNode.isObject()) {
				// JSON 对象处理
				Map<String, Object> jsonMap = OBJECT_MAPPER.convertValue(jsonNode, new TypeReference<Map<String, Object>>() {});
				if (jsonMap == null || jsonMap.isEmpty()) {
					return original;
				}
				Map<String, String[]> merged = new LinkedHashMap<>();
				if (!original.isEmpty()) {
					merged.putAll(original);
				}
				for (Map.Entry<String, Object> entry : jsonMap.entrySet()) {
					merged.put(entry.getKey(), toStringArray(entry.getValue()));
				}
				return merged;
			} else if (jsonNode.isArray()) {
				// JSON 数组处理
				Map<String, String[]> merged = new LinkedHashMap<>();
				ArrayNode arrayNode = (ArrayNode) jsonNode;
				for (int i = 0; i < arrayNode.size(); i++) {
					merged.put(String.valueOf(i), toStringArray(arrayNode.get(i)));
				}
				merged.putAll(original);
				return merged;
			} else {
				// 其他类型（如字符串、数字等）- 不进行参数合并
				return original;
			}
		} catch (Exception ex) {
			// JSON 解析失败，返回原始参数
			return original;
		}
	}

	private String[] toStringArray(Object value) {
		if (value == null) {
			return new String[] { null };
		}
		if (value instanceof Collection) {
            if (((Collection<?>) value).isEmpty()) {
                return new String[] { null };
            }
		}
		if (value.getClass().isArray()) {
			int len = Array.getLength(value);
			if (len == 0) {
				return new String[] { null };
			}
		}
		return new String[] { stringify(value) };
	}

	private String stringify(Object obj) {
		if (obj == null) {
			return null;
		}
		if (obj instanceof Map || obj instanceof List) {
			try {
				return OBJECT_MAPPER.writeValueAsString(obj);
			} catch (Exception ignore) {
				return String.valueOf(obj);
			}
		}
		return String.valueOf(obj);
	}

}


