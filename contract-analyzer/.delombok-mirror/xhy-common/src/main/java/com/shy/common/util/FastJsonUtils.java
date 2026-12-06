package com.shy.common.util;

import com.alibaba.fastjson.JSONObject;

import java.util.List;

/**
 * @author jwb
 * @date 2021/9/27 3:32 下午
 */
public class FastJsonUtils {

    /**
     * 将对象转换成json字符串。
     *
     * @param data
     * @return
     */
    public static String objectToJson(Object data) {
        return JSONObject.toJSONString(data);
    }

    /**
     * 将json结果集转化为对象
     *
     * @param jsonData  json数据
     * @param beanClass 对象中的object类型
     * @return
     */
    public static <T> T jsonToPojo(String jsonData, Class<T> beanClass) {
        return JSONObject.parseObject(jsonData, beanClass);
    }

    /**
     * 将json数据转换成pojo对象list
     *
     * @param jsonData
     * @param beanType
     * @return
     */
    public static <T> List<T> jsonToList(String jsonData, Class<T> beanType) {
        return JSONObject.parseArray(jsonData, beanType);
    }
}
