package com.shy.common.util;

import com.shy.common.enums.DesensitizationTypeEnum;

import java.util.ArrayList;
import java.util.List;

/**
 * @author lxl
 * @Description 数据加敏开关上下文持有类
 * @createTime 2023年05月29日 12:02:00
 */
public class DesensitizationContextHolder {

    /**
     * 是否启用
     */
    private static final ThreadLocal<Boolean> NEED_DESENSITIZATION = new ThreadLocal<>();

    /**
     * 跳过的数据加敏类型
     */
    private static final ThreadLocal<List<DesensitizationTypeEnum>> SKIP_DESENSITIZATION_TYPE = new ThreadLocal<>();

    public static Boolean get() {
        return NEED_DESENSITIZATION.get() != null && NEED_DESENSITIZATION.get();
    }

    public static void set(Boolean val) {
        NEED_DESENSITIZATION.set(val);
    }

    public static void remove() {
        NEED_DESENSITIZATION.remove();
        SKIP_DESENSITIZATION_TYPE.remove();
    }

    public static void addSkipType(DesensitizationTypeEnum type) {
        if(type == null){
            return;
        }
        List<DesensitizationTypeEnum> list = SKIP_DESENSITIZATION_TYPE.get();
        if(list == null) {
            list = new ArrayList<>();
        }else if(list.contains(type)) {
            return;
        }
        list.add(type);
        SKIP_DESENSITIZATION_TYPE.set(list);
    }

    public static boolean isSkipType(DesensitizationTypeEnum type) {
        if(type == null){
            return false;
        }
        List<DesensitizationTypeEnum> list = SKIP_DESENSITIZATION_TYPE.get();
        return list != null && list.contains(type);
    }

}
