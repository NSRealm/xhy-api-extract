package com.shy.common.util;

import java.util.HashMap;
import java.util.Map;

public class ResponseUtil {
    public static Object ok() {
        Map<String, Object> obj = new HashMap<>(2);
        obj.put("errno", 0);
        obj.put("errmsg", "成功");
        return obj;
    }

    public static Object ok(Object data) {
        Map<String, Object> obj = new HashMap<>(4);
        obj.put("errno", 0);
        obj.put("errmsg", "成功");
        obj.put("data", data);
        return obj;
    }

    public static Object functionLevelUp() {
        Map<String, Object> obj = new HashMap<>(4);
        obj.put("errno", 555);
        obj.put("errmsg", "功能升级改造中，敬请期待！");
        return obj;
    }

    public static Object ok(String errmsg, Object data) {
        Map<String, Object> obj = new HashMap<>(4);
        obj.put("errno", 0);
        obj.put("errmsg", errmsg);
        obj.put("data", data);
        return obj;
    }

    public static Object fail() {
        Map<String, Object> obj = new HashMap<>(2);
        obj.put("errno", -1);
        obj.put("errmsg", "错误");
        return obj;
    }

    public static Object fail(int errno, String errmsg) {
        Map<String, Object> obj = new HashMap<>(2);
        obj.put("errno", errno);
        obj.put("errmsg", errmsg);
        return obj;
    }

    public static Object fail(int errno, String errmsg, Long traceId) {
        Map<String, Object> obj = new HashMap<>(2);
        obj.put("errno", errno);
        obj.put("errmsg", errmsg + "【traceId:" + traceId + "】");
        return obj;
    }

    public static Object fail(int errno, Object data) {
        Map<String, Object> obj = new HashMap<>(2);
        obj.put("errno", errno);
        obj.put("data", data);
        return obj;
    }

    /**
     * 401 token 失效  556 身份有变更 426 没有权限访问
     */
    public static Object unauthorized(String msg, Long traceId) {
        return fail(401, msg, traceId);
    }

    /**
     * 401 token 失效  556 身份有变更 426 没有权限访问
     */
    public static Object unauthorized(String msg) {
        return fail(401, msg);
    }

    public static Object unauthorized() {
        return fail(401, "登录过期！");
    }

    public static Object badArgument() {
        return fail(443, "参数不对");
    }

    public static Object badRequest() {
        return fail(423, "请求错误");
    }

    public static Object badArgumentValue() {
        return fail(445, "参数值不对");
    }

    public static Object badArgumentValue(long traceId) {
        return fail(445, "参数值不对", traceId);
    }

    public static Object noResource() {
        return fail(426, "无访问权限！");
    }

    public static Object unSupport() {
        return fail(533, "暂不支持！");
    }

    public static Object levelUp() {
        return fail(509, "请升级小程序版本！");
    }

}

