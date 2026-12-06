package com.shy.db.eleInvoice.dto.pst;

import java.util.ArrayList;
import java.util.List;

/**
 * 省份/城市枚举
 * 
 * @author system
 */
public enum TaxBureauRegionEnum {

    GUIZHOU("guizhou", "贵州"),

    FUJIAN("fujian", "福建"),

    BEIJING("beijing", "北京"),

    GANSU("gansu", "甘肃"),

    ZHEJIANG("zhejiang", "浙江"),

    YUNNAN("yunnan", "云南"),

    HAINAN("hainan", "海南"),

    SICHUAN("sichuan", "四川"),

    NINGXIA("ningxia", "宁夏"),

    JILIN("jilin", "吉林"),

    LIAONING("liaoning", "辽宁"),

    QINGHAI("qinghai", "青海"),

    SHAANXI("shaanxi", "陕西"),

    JIANGSU("jiangsu", "江苏"),

    SHANXI("shanxi", "山西"),

    CHONGQING("chongqing", "重庆"),

    JIANGXI("jiangxi", "江西"),

    SHANDONG("shandong", "山东"),

    GUANGDONG("guangdong", "广东"),

    HUNAN("hunan", "湖南"),

    ANHUI("anhui", "安徽"),

    QINGDAO("qingdao", "青岛"),

    XIAMEN("xiamen", "厦门"),

    DALIAN("dalian", "大连"),

    NINGBO("ningbo", "宁波"),

    SHENZHEN("shenzhen", "深圳"),

    NEIMENG("neimeng", "内蒙"),

    SHANGHAI("shanghai", "上海"),

    XINJIANG("xinjiang", "新疆"),

    XIZANG("xizang", "西藏"),

    HENAN("henan", "河南"),

    GUANGXI("guangxi", "广西"),

    HEBEI("hebei", "河北"),

    HEILONGJIANG("heilongjiang", "黑龙江"),

    HUBEI("hubei", "湖北"),

    TIANJIN("tianjin", "天津");

    private final String code;

    private final String name;

    TaxBureauRegionEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    /**
     * 根据 code 获取枚举
     * 
     * @param code 编码
     * @return 枚举值，未找到返回 null
     */
    public static TaxBureauRegionEnum getByCode(String code) {
        if (code == null || code.isEmpty()) {
            return null;
        }
        for (TaxBureauRegionEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }

    /**
     * 根据 name 获取枚举
     * 
     * @param name 名称
     * @return 枚举值，未找到返回 null
     */
    public static TaxBureauRegionEnum getByName(String name) {
        if (name == null || name.isEmpty()) {
            return null;
        }
        for (TaxBureauRegionEnum value : values()) {
            if (value.getName().equals(name)) {
                return value;
            }
        }
        return null;
    }

    /**
     * 获取所有 code 列表
     * 
     * @return code 列表
     */
    public static List<String> getAllCodes() {
        List<String> codeList = new ArrayList<>();
        for (TaxBureauRegionEnum value : values()) {
            codeList.add(value.getCode());
        }
        return codeList;
    }

    /**
     * 获取所有 name 列表
     * 
     * @return name 列表
     */
    public static List<String> getAllNames() {
        List<String> nameList = new ArrayList<>();
        for (TaxBureauRegionEnum value : values()) {
            nameList.add(value.getName());
        }
        return nameList;
    }

    /**
     * 根据 code 获取 name
     * 
     * @param code 编码
     * @return 名称，未找到返回 null
     */
    public static String getNameByCode(String code) {
        TaxBureauRegionEnum enumValue = getByCode(code);
        return enumValue != null ? enumValue.getName() : null;
    }

    /**
     * 根据 name 获取 code
     * 
     * @param name 名称
     * @return 编码，未找到返回 null
     */
    public static String getCodeByName(String name) {
        TaxBureauRegionEnum enumValue = getByName(name);
        return enumValue != null ? enumValue.getCode() : null;
    }
}

