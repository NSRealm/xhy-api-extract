package com.shy.common.util;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ReflectUtil;
import com.google.common.reflect.TypeToken;
import com.shy.common.annotation.Ignore;
import com.shy.common.annotation.ReflectIgnore;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.enums.Constants;
import com.shy.common.enums.GenderEnum;
import com.shy.common.enums.StaticFieldPool;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.type.TypeException;
import org.apache.ibatis.type.TypeHandler;
import java.beans.BeanInfo;
import java.beans.IntrospectionException;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.lang.reflect.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author : zhaoli
 * @since : 2023/1/4
 */
public class ReflectUtils {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ReflectUtils.class);

    public static void setProps(Map<String, String> fieldValueMap, Object... instance) {
        if (CollUtil.isEmpty(fieldValueMap)) {
            return;
        }
        for (Object obj : instance) {
            Field[] fields = ReflectUtil.getFields(obj.getClass());
            for (Field field : fields) {
                if (field.isAnnotationPresent(Ignore.class)) {
                    continue;
                }
                if (!fieldValueMap.containsKey(field.getName())) {
                    continue;
                }
                field.setAccessible(true);
                String answer = fieldValueMap.get(field.getName());
                try {
                    if (StringUtils.isNotBlank(answer)) {
                        if (field.getType().equals(java.util.Date.class)) {
                            field.set(obj, DateUtil.parse(answer, Constants.STANDARD_DATE_TIME_FORMAT, "yyyy/MM/dd", Constants.STANDARD_DATE_FORMAT));
                        } else if (field.getType().equals(java.sql.Date.class)) {
                            field.set(obj, java.sql.Date.valueOf(answer));
                        } else if (field.getType().equals(Byte.class)) {
                            field.set(obj, Byte.valueOf(answer));
                        } else if (field.getType().equals(Boolean.class)) {
                            field.set(obj, Boolean.parseBoolean(answer) || "是".equals(answer));
                        } else if (StaticFieldPool.GENDER.getFieldProperty().equals(field.getName())) {
                            field.set(obj, GenderEnum.getByDesc(answer));
                        } else {
                            field.set(obj, answer);
                        }
                    } else {
                        field.set(obj, null);
                    }
                } catch (Exception e) {
                    log.error("====field:{}反射赋值失败，err:{}", field.getName(), e.getMessage());
                }
            }
        }
    }

    public static Map<String, String> getFieldValueMap(Object... instance) {
        Map<String, String> result = new HashMap<>(16);
        for (Object obj : instance) {
            if (obj == null) {
                continue;
            }
            Field[] fields = ReflectUtil.getFields(obj.getClass());
            for (Field field : fields) {
                if (field.isAnnotationPresent(ReflectIgnore.class)) {
                    continue;
                }
                field.setAccessible(true);
                try {
                    Object val = field.get(obj);
                    if (val == null) {
                        continue;
                    }
                    if (field.getType().equals(Date.class)) {
                        result.put(field.getName(), DateUtil.format((Date) val, Constants.STANDARD_DATE_FORMAT));
                    } else if (field.getType().equals(java.sql.Date.class)) {
                        java.sql.Date date = (java.sql.Date) val;
                        result.put(field.getName(), DateUtil.format(new Date(date.getTime()), Constants.STANDARD_DATE_FORMAT));
                    } else {
                        result.put(field.getName(), val.toString());
                    }
                } catch (IllegalAccessException e) {
                    log.error(e.getMessage());
                }
            }
        }
        return result;
    }

    public static void callMethod(Object target, String methodName, Object... args) {
        Method method = ReflectUtil.getMethodByNameIgnoreCase(target.getClass(), methodName);
        if (method != null) {
            try {
                method.invoke(target, args);
            } catch (IllegalAccessException | InvocationTargetException e) {
                log.error(e.getMessage(), e);
            }
        }
    }
}
