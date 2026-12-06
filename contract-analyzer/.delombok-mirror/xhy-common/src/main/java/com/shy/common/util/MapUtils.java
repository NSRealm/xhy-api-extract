package com.shy.common.util;

import com.alibaba.fastjson.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class MapUtils {

    public static <V> Map<Long, V> jsonToLongMap(JSONObject source, Class<V> type) {
        Map<Long, V> result = new HashMap<>();
        for (String key : source.keySet()) {
            result.put(Long.parseLong(key), source.getObject(key, type));
        }
        return result;
    }

    public static <V> Map<String, V> jsonToStringMap(JSONObject source, Class<V> type) {
        Map<String, V> result = new HashMap<>();
        for (String key : source.keySet()) {
            result.put(key, source.getObject(key, type));
        }
        return result;
    }

}