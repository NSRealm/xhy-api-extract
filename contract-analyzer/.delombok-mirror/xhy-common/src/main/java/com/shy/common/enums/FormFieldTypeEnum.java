package com.shy.common.enums;

import javax.validation.constraints.NotBlank;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

public enum FormFieldTypeEnum {
    INPUT(1, "input", "单个填空", 2), RADIO(2, "radio", "单项选择", 0), IMG_UPLOAD(3, "imgUpload", "图片上传", 3), FILE_UPLOAD(4, "fileUpload", "文件上传", 6), SELECT(5, "select", "下拉单选", 1), SELECT_MORE(6, "selectMore", "多项选择", 0), DATE(7, "date", "时间选择器", 4), REGION(8, "region", "省市区选择", 0), ADDRESS(9, "address", "详细地址", 0), MULTI_UPLOAD(10, "multiUpload", "多图上传", 3), INPUT_MORE(11, "inputMore", "多个填空", 0), VIDEO(12, "video", "视频上传", 0), INPUT_NUM(13, "inputNum", "数字输入框", 0), MULTI_FILE_UPLOAD(14, "multiFileUpload", "多文件上传", 0), TEXT_AREA(15, "textarea", "文本域", 0), FULL_INPUT(16, "fullInput", "富文本", 0), SELECT_WITH_DATA_SOURCE(17, "selectWithDataSource", "从数据源中选择", 0), SELECT_MORE_TILE(18, "selectMoreTile", "复选框", 0), LOCATION(19, "location", "收集定位", 0), SUB_FORM(21, "subForm", "子表单", 0), HAND_SIGN(22, "handSign", "手签", 0), DISPLAY_FILE(23, "displayFile", "示例文件", 0), DELIMITER(24, "delimiter", "分隔符", 0), STATISTICS(25, "statistics", "统计", 0), SECONDARY_LINKAGE(26, "secondaryLinkage", "二级联动", 0), /**
     * 打分表单子表单：自动计算（引用其他表单字段，由服务端计算；前端不落本地公式）
     */
    AUTO_CALC(27, "autoCalc", "自动计算", 0), /**
     * 模板签署：渲染承诺书模板 → 手写签名 → 服务端合成 PDF，答案存合成文件地址
     */
    TEMPLATE_SIGN(28, "templateSign", "模板签署", 0);
    private final Integer index;
    private final String code;
    private final String desc;
    /**
     * 证书字段类型值 0代表缺失
     */
    private final Integer certFieldType;

    FormFieldTypeEnum(Integer index, String code, String desc, Integer certFieldType) {
        this.index = index;
        this.code = code;
        this.desc = desc;
        this.certFieldType = certFieldType;
    }

    public static boolean canSearch(String code) {
        return INPUT.code.equals(code) || SELECT.code.equals(code) || INPUT_NUM.code.equals(code) || REGION.code.equals(code) || RADIO.code.equals(code) || TEXT_AREA.code.equals(code) || SELECT_MORE_TILE.code.equals(code) || SELECT_MORE.code.equals(code) || DATE.code.equals(code) || SELECT_WITH_DATA_SOURCE.code.equals(code);
    }

    public static boolean canSort(String code) {
        return INPUT_NUM.code.equals(code);
    }

    public static boolean canVague(String code) {
        return INPUT.code.equals(code) || TEXT_AREA.code.equals(code) || REGION.code.equals(code);
    }

    public static Integer getCertFieldType(String code) {
        for (FormFieldTypeEnum item : FormFieldTypeEnum.values()) {
            if (item.code.equals(code)) {
                return item.certFieldType;
            }
        }
        return null;
    }

    public static boolean checkType(String paramType) {
        Set<String> allType = Arrays.stream(values()).map(FormFieldTypeEnum::getCode).collect(Collectors.toSet());
        return allType.contains(paramType);
    }

    public static boolean hasOption(String code) {
        switch (code) {
        case "radio": 
        case "inputMore": 
        case "select": 
        case "selectMoreTile": 
        case "selectWithScore": 
        case "selectMoreWithScore": 
        case "selectMore": 
            return true;
        }
        return false;
    }

    public static boolean multiSelect(String code) {
        switch (code) {
        case "selectMoreTile": 
        case "selectMoreWithScore": 
        case "selectMore": 
            return true;
        }
        return false;
    }

    public static FormFieldTypeEnum getByCode(String code) {
        for (FormFieldTypeEnum item : FormFieldTypeEnum.values()) {
            if (item.code.equalsIgnoreCase(code)) {
                return item;
            }
        }
        return null;
    }

    public static FormFieldTypeEnum getByIndex(Integer idx) {
        for (FormFieldTypeEnum item : FormFieldTypeEnum.values()) {
            if (item.index.equals(idx)) {
                return item;
            }
        }
        return INPUT;
    }

    public static FormFieldTypeEnum getByDesc(String desc) {
        for (FormFieldTypeEnum item : FormFieldTypeEnum.values()) {
            if (item.desc.equals(desc)) {
                return item;
            }
        }
        return INPUT;
    }

    public static boolean needHyperlink(String paramType) {
        if (paramType == null) {
            return false;
        }
        return paramType.equals(MULTI_UPLOAD.code) || paramType.equals(IMG_UPLOAD.code) || paramType.equals(MULTI_FILE_UPLOAD.code) || paramType.equals(FILE_UPLOAD.code) || paramType.equals(VIDEO.code) || paramType.equals(TEMPLATE_SIGN.code);
    }

    public static boolean supportJump(String paramType) {
        return RADIO.code.equals(paramType) || SELECT.getCode().equals(paramType) || SELECT_MORE.getCode().equals(paramType) || SELECT_MORE_TILE.getCode().equals(paramType);
    }

    /**
     * 是否可打印的字段
     */
    public static boolean canPrint(String code) {
        return INPUT.code.equals(code) || RADIO.code.equals(code) || SELECT.code.equals(code) || SELECT_MORE.code.equals(code) || DATE.code.equals(code) || REGION.code.equals(code) || ADDRESS.code.equals(code) || INPUT_MORE.code.equals(code) || INPUT_NUM.code.equals(code) || TEXT_AREA.code.equals(code) || SELECT_WITH_DATA_SOURCE.code.equals(code) || SELECT_MORE_TILE.code.equals(code) || LOCATION.code.equals(code);
    }

    public Integer getIndex() {
        return this.index;
    }

    public String getCode() {
        return this.code;
    }

    public String getDesc() {
        return this.desc;
    }

    /**
     * 证书字段类型值 0代表缺失
     */
    public Integer getCertFieldType() {
        return this.certFieldType;
    }
}
