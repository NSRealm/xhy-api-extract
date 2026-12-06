package com.shy.common.util;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * H5缓存key白名单管理
 * 前端传入的key必须在白名单中才生效，否则使用默认key
 */
public class H5CacheKeyUtil {

    public static final String DEFAULT_KEY = "console_h5_url";

    private static final Set<String> ALLOWED_KEYS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "console_h5_url",
            "mina_console_h5_url",
            "article_h5_url",
            // ai-bot 助手 H5 地址，与前端 getH5UrlMixin('ai_bot_url') 对应
            "ai_bot_url"
    )));

    /**
     * 解析前端传入的缓存key
     * 传入值在白名单中则采用，否则返回默认key
     */
    public static String resolve(String key) {
        if (key != null && !key.trim().isEmpty() && ALLOWED_KEYS.contains(key.trim())) {
            return key.trim();
        }
        return DEFAULT_KEY;
    }

    private H5CacheKeyUtil() {
    }
}
