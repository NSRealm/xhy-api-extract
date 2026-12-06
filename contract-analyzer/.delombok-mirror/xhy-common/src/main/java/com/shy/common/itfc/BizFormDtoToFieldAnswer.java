package com.shy.common.itfc;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.ReflectUtil;
import com.shy.common.annotation.BizField;
import com.shy.common.annotation.Ignore;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.common.enums.GenderEnum;
import com.shy.common.enums.StaticFieldPool;
import com.shy.common.util.DateUtils;
import com.shy.common.util.FunctionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import static com.shy.common.enums.StaticFieldPool.PROPERTY_ID_MAP;

/**
 * 将业务表单实体对象转换成表单字段答案数组
 * @author lxl
 */
public interface BizFormDtoToFieldAnswer {

    Logger logger = LoggerFactory.getLogger(BizFormDtoToFieldAnswer.class);

    /**
     * 获取当前对象的表单答案列表。
     * @return 表单答案列表
     */
    List<FormFieldBo> getFormAnswers();

    /**
     * 获取当前对象是否需要在答案中合并属性值。
     * @return 获取当前对象是否需要在答案中合并属性值
     */
    default Boolean needAssemblePropertyAnswerMap(){
        return false;
    }

    /**
     * 根据是否为会员相关表单，组装并返回表单答案的映射集合
     * 此方法主要用于处理表单数据，通过反射机制获取当前对象的字段信息，并结合表单答案数据，
     * 生成一个映射集合，其中键为表单字段ID，值为该字段的答案列表
     *
     * @return 返回一个Map，其中包含表单字段ID与答案列表的映射
     */
    default Map<String, List<FormAnswerItem>> assembleAnswerMap(){
        // 通过反射获取当前类的所有字段
        Class<? extends BizFormDtoToFieldAnswer> clazz = this.getClass();
        Field[] fields = ReflectUtil.getFields(clazz);

        // 获取表单答案列表
        List<FormFieldBo> formAnswers = getFormAnswers();
        // 创建一个映射集合，用于存放表单字段ID与答案列表的对应关系
        Map<String, List<FormAnswerItem>> answerMap = new HashMap<>();
        if (formAnswers != null) {
            formAnswers.forEach(e -> {
                if (CollUtil.isNotEmpty(e.getAnswerItems()) && FormFieldTypeEnum.DATE.getCode().equals(e.getParamType())) {
                    e.getAnswerItems().forEach(a -> a.setAnswer(a.getAnswer().replace('/', '-')));
                }
            });
            // 根据是否为会员相关表单，将表单答案流转换为字段ID与答案列表的映射，并合并到answerMap中
            Map<String, List<FormAnswerItem>> fieldAnswerMap = formAnswers.stream().collect(Collectors
                    .toMap(FormFieldBo::getAnswerMapKey, FormFieldBo::getAnswerItems, (a, b) -> a));
            answerMap.putAll(fieldAnswerMap);
        }
        //如果不需要合并实体类中的属性值，直接返回answerMap
        if (!needAssemblePropertyAnswerMap()) {
            return answerMap;
        }

        // 获取实体对象中的所有属性，并转换为表单字段和答案的集合
        Map<String, List<FormAnswerItem>> propertyValueMap = Arrays.stream(fields)
                // 过滤掉带有Ignore注解的字段或带有BizField注解的字段
                .filter(e -> !e.isAnnotationPresent(Ignore.class) && !e.isAnnotationPresent(BizField.class))
                .map(e -> {
                    // 设置字段可访问
                    e.setAccessible(true);
                    try {
                        Object val = e.get(this); // 获取字段值
                        // 如果字段值为空，则跳过当前字段
                        if (val == null) {
                            return null;
                        }
                        // 如果属性ID映射中不存在当前字段名，则记录错误并跳过
                        if (PROPERTY_ID_MAP.get(e.getName()) == null) {
                            return null;
                        }
                        FormFieldBo formFieldBo = new FormFieldBo();
                        formFieldBo.setFieldProperty(e.getName()); // 设置字段名称
                        formFieldBo.setId(PROPERTY_ID_MAP.get(e.getName())); // 设置字段ID
                        //如果表单答案中存在当前字段ID的答案项，则跳过
                        if (answerMap.containsKey(formFieldBo.getId().toString())) {
                            return null;
                        }
                        List<FormAnswerItem> answerItems = new ArrayList<>(); // 答案项列表
                        // 根据字段类型处理字段值
                        if (e.getType().equals(Date.class)) {
                            // 处理日期类型字段
                            String ans = DateUtils.formatDate(((Date) val), "yyyy-MM-dd");
                            FormAnswerItem item = new FormAnswerItem();
                            item.setAnswer(ans);
                            answerItems.add(item);
                        } else if (e.getType().equals(LocalDate.class)) {
                            // 处理LocalDate类型字段
                            String ans = LocalDateTimeUtil.format(((LocalDate) val), "yyyy-MM-dd");
                            FormAnswerItem item = new FormAnswerItem();
                            item.setAnswer(ans);
                            answerItems.add(item);
                        } else {
                            // 处理其他基本类型字段
                            FormAnswerItem item = new FormAnswerItem();
                            // 对特定字段名进行特殊值转换
                            if (StaticFieldPool.GENDER.getFieldProperty().equals(e.getName())) {
                                item.setAnswer(GenderEnum.getByGender(val.toString()));
                                item.setBizValue(val.toString());
                            } else {
                                item.setAnswer(val.toString());
                            }
                            answerItems.add(item);
                        }
                        formFieldBo.setAnswerItems(answerItems); // 设置答案项列表
                        return formFieldBo;
                    } catch (IllegalAccessException ex) {
                        logger.error(ex.getMessage());
                    }
                    return null;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(e -> e.getId().toString(), FormFieldBo::getAnswerItems, (a, b) -> a));
        // 将实体对象的属性值映射合并到答案映射中
        answerMap.putAll(propertyValueMap);
        return answerMap;
    }

    /**
     * 将业务表单DTO转换为字段答案映射。
     * 此方法通过反射获取类的所有字段，根据字段类型和注解处理字段值，将其转换为表单字段和答案的集合。
     * 忽略带有Ignore注解的字段，处理日期类型、列表类型和其他基本类型字段。
     * 对于特定的字段名，如GENDER、MEMBER_TYPE、SHOW_TYPE，进行特殊的值转换。
     * 当字段值为列表时，列表中的每个元素都被转换为一个答案项。
     *
     * @return 字段ID到答案项列表的映射，映射中的每个字段对应于一个表单字段及其答案项列表。
     */
    default Map<String,List<FormAnswerItem>> bizFormDtoToFieldAnswer(){
        // 通过反射获取当前类的所有字段
        Field[] fields = ReflectUtil.getFields(this.getClass());

        // 将字段数组转换为流
        return Arrays.stream(fields)
                // 过滤掉带有Ignore注解的字段
                .filter(e -> !e.isAnnotationPresent(Ignore.class))
                .map(e -> {
                    // 设置字段可访问
                    e.setAccessible(true);
                    try {
                        Object val = e.get(this); // 获取字段值
                        // 如果字段值为空，则跳过当前字段
                        if (val == null) {
                            return null;
                        }
                        // 如果属性ID映射中不存在当前字段名，则记录错误并跳过
                        if (PROPERTY_ID_MAP.get(e.getName()) == null) {
                            return null;
                        }
                        FormFieldBo formFieldBo = new FormFieldBo();
                        formFieldBo.setFieldProperty(e.getName()); // 设置字段名称
                        formFieldBo.setId(PROPERTY_ID_MAP.get(e.getName())); // 设置字段ID
                        List<FormAnswerItem> answerItems = new ArrayList<>(); // 答案项列表
                        // 根据字段类型处理字段值
                        if (e.getType().equals(Date.class)) {
                            // 处理日期类型字段
                            String ans = DateUtils.formatDate(((Date) val), "yyyy-MM-dd");
                            FormAnswerItem item = new FormAnswerItem();
                            item.setAnswer(ans);
                            answerItems.add(item);
                        } else if (e.getType().equals(List.class)) {
                            // 处理列表类型字段
                            for (Object obj : ((List<?>) val)) {
                                FormAnswerItem item = new FormAnswerItem();
                                item.setBizValue(obj == null ? null : obj.toString());
                                answerItems.add(item);
                            }
                        } else if (e.getType().equals(LocalDate.class)) {
                            // 处理LocalDate类型字段
                            String ans = LocalDateTimeUtil.format(((LocalDate) val), "yyyy-MM-dd");
                            FormAnswerItem item = new FormAnswerItem();
                            item.setAnswer(ans);
                            answerItems.add(item);
                        } else {
                            // 处理其他基本类型字段
                            FormAnswerItem item = new FormAnswerItem();
                            // 对特定字段名进行特殊值转换
                            if (StaticFieldPool.GENDER.getFieldProperty().equals(e.getName())) {
                                item.setAnswer(GenderEnum.getByGender(val.toString()));
                                item.setBizValue(val.toString());
                            } else if (StaticFieldPool.COMMITTEES.getFieldProperty().equals(e.getName())) {
                                for (String branchId : val.toString().split(",")) {
                                    item = new FormAnswerItem();
                                    item.setBizValue(branchId);
                                    answerItems.add(item);
                                }
                            } else if (!e.isAnnotationPresent(BizField.class)) {
                                item.setAnswer(val.toString());
                            } else {
                                item.setBizValue(val.toString());
                            }
                            answerItems.add(item);
                        }
                        formFieldBo.setAnswerItems(answerItems); // 设置答案项列表
                        return formFieldBo;
                    } catch (IllegalAccessException ex) {
                        logger.error(ex.getMessage());
                    }
                    return null;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(e -> e.getId().toString(), FormFieldBo::getAnswerItems, (a, b) -> a));
    }


    /**
     * 根据表单答案填充实体类的属性值。
     * 该方法通过反射获取当前类的所有字段，并根据表单答案的属性和值来设置字段的值。
     * 支持的字段类型包括Date、List、LocalDate以及基本数据类型和其包装类。
     * 对于标注了Ignore注解的字段，不会进行填充。
     */
    default void fillPropertyValues(){
        // 获取当前类的所有字段
        Field[] fields = ReflectUtil.getFields(this.getClass());
        // 获取表单答案
        List<FormFieldBo> formAnswers = getFormAnswers();
        // 如果表单答案为空，则直接返回
        if (CollUtil.isEmpty(formAnswers)) {
            return;
        }
        // 过滤并映射表单答案，按字段属性分组
        Map<String, List<FormAnswerItem>> propertyMap = formAnswers.stream().filter(e -> StringUtils.isNotBlank(e.getFieldProperty()))
                .collect(Collectors.toMap(FormFieldBo::getFieldProperty, FormFieldBo::getAnswerItems, FunctionUtils.mapMergeThrow("字段重复")));
        // 遍历所有字段，对非忽略注解的字段进行值设置
        Arrays.stream(fields).filter(e -> !e.isAnnotationPresent(Ignore.class)).forEach(e -> {
            // 设置字段可访问
            e.setAccessible(true);
            // 根据字段名获取对应的表单答案项
            List<FormAnswerItem> items = propertyMap.get(e.getName());
            try {
                // 如果有答案项，则根据字段类型设置字段值
                if (CollUtil.isNotEmpty(items)) {
                    if (e.getType().equals(Date.class)) {
                        // 对于Date类型，解析答案并设置
                        String answer = items.get(0).getAnswer();
                        Date ans = DateUtils.parseDate(answer);
                        e.set(this, ans);
                    } else if (e.getType().equals(List.class)) {
                        // 对于List类型，解析答案项并转换为Integer列表设置
                        List<Integer> ans = items.stream().map(FormAnswerItem::getBizValue).filter(StringUtils::isNotBlank).map(Integer::parseInt)
                                .collect(Collectors.toList());
                        e.set(this, ans);
                    } else if (e.getType().equals(LocalDate.class)) {
                        // 对于LocalDate类型，解析答案设置
                        String answer = items.get(0).getAnswer();
                        LocalDate localDate;
                        try {
                            localDate = LocalDateTimeUtil.parseDate(answer, "yyyy-MM-dd");
                        }catch (Exception ignore){
                            localDate = LocalDateTimeUtil.parseDate(answer, "yyyy/MM/dd");
                        }
                        e.set(this, localDate);
                    } else {
                        // 对于其他类型，根据字段名和答案进行特殊处理或直接设置答案
                        String answer = items.get(0).getAnswer();
                        String bizValue = items.get(0).getBizValue();
                        if (StaticFieldPool.GENDER.getFieldProperty().equals(e.getName())) {
                            // 对于gender字段，通过答案获取对应的枚举值设置
                            e.set(this, GenderEnum.getByDesc(answer));
                        } else if (!e.isAnnotationPresent(BizField.class)) {
                            // 如果字段没有标注BizField注解，直接设置答案
                            e.set(this, answer);
                        } else {
                            // 如果字段标注了BizField注解，根据类型转换bizValue后设置
                            bizValue = bizValue == null ? answer : bizValue;
                            if (StringUtils.isBlank(bizValue)) {
                                return;
                            }
                            if (bizValue.matches("^\\d+$")) {
                                if (e.getType().equals(Integer.class)) {
                                    e.set(this, Integer.parseInt(bizValue));
                                } else if (e.getType().equals(Long.class)) {
                                    e.set(this, Long.parseLong(bizValue));
                                } else if (e.getType().equals(String.class)) {
                                    e.set(this, bizValue);
                                }
                            } else {
                                e.set(this, bizValue);
                            }
                        }
                    }
                }
            } catch (Exception ex) {
                // 记录字段访问异常
                logger.error("{}字段映射失败：{},错误信息：{}", this.getClass().getName(), items, ex.getMessage());
            }
        });
    }

}
