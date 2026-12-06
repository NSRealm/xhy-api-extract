package com.shy.db.enums;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

public enum CertMultiTypeEnum {
    /**
     * 秘书处手动选择
     */
    SELF(1, "自定义"), /**
     * 证书等级
     */
    CERT_LEVEL(2, "证书等级");
    private final Integer type;
    private final String desc;

    CertMultiTypeEnum(Integer type, String desc) {
        this.type = type;
        this.desc = desc;
    }

    public static CertMultiTypeEnum getType(Integer multiType) {
        for (CertMultiTypeEnum item : CertMultiTypeEnum.values()) {
            if (item.getType().equals(multiType)) {
                return item;
            }
        }
        return null;
    }

    public static JSONArray getAll() {
        JSONArray array = new JSONArray();
        for (CertMultiTypeEnum item : CertMultiTypeEnum.values()) {
            JSONObject obj = new JSONObject();
            obj.put("type", item.getType());
            obj.put("desc", item.getDesc());
            array.add(obj);
        }
        return array;
    }

    public Integer getType() {
        return this.type;
    }

    public String getDesc() {
        return this.desc;
    }
}
