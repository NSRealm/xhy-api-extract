package com.shy.db.enums;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author liujinhua
 * @date 2022/12/14 10:27:03
 */
public enum MemberSessionFixedFields {
    USERNAME("username", "姓名"), MOBILE("mobile", "手机号"), COMPANY_NAME("companyName", "单位名称"), COMPANY_JOB("companyJob", "单位职务"), JOB_NAME("jobName", "会员等级"), JOB_SORT("jobSort", "会员排序"), SESSION_NUM("sessionNum", "届数"), MEMBER_TYPE("memberType", "会员类型"), START_TIME("startTime", "开始时间"), END_TIME("endTime", "结束时间"), NOTE("note", "备注");
    private String field;
    private String attribute;

    MemberSessionFixedFields(String field, String attribute) {
        this.field = field;
        this.attribute = attribute;
    }

    public static List<String> allAttributes() {
        List<String> list = new ArrayList<>();
        MemberSessionFixedFields[] values = values();
        for (MemberSessionFixedFields value : values) {
            String attribute = value.getAttribute();
            if (!attribute.isEmpty()) {
                list.add(attribute);
            }
        }
        return list;
    }

    public static String getFieldByAttribute(String attribute) {
        for (MemberSessionFixedFields value : values()) {
            if (value.getAttribute().equals(attribute)) {
                return value.getField();
            }
        }
        return null;
    }

    public static String getAttributeByField(String field) {
        for (MemberSessionFixedFields value : values()) {
            if (value.getField().equals(field)) {
                return value.getAttribute();
            }
        }
        return null;
    }

    public static List<String> getAllAttributes() {
        List<String> list = new ArrayList<>();
        for (MemberSessionFixedFields value : values()) {
            list.add(value.getAttribute());
        }
        return list;
    }

    public static Map<String, String> getAllFields() {
        Map<String, String> map = new HashMap<>();
        for (MemberSessionFixedFields value : values()) {
            map.put(value.attribute, value.getField());
        }
        return map;
    }

    public String getField() {
        return this.field;
    }

    public String getAttribute() {
        return this.attribute;
    }
}
