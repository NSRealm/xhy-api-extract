package com.shy.db.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * 跟进记录导入信息
 * @author ：ZhaoYuhao
 * @date   ：2025/11/3 12:01
 */
public class MemberFollowImportInfo implements Serializable {
    /**
     * 基本信息
     */
    @ExcelProperty("跟进对象类型")
    private String type;
    @ExcelProperty("跟进对象名称")
    private String name;
    @ExcelProperty("手机号码（跟进对象为个人时必填）")
    private String mobile;
    @ExcelProperty("跟进时间")
    private String followTime;
    @ExcelProperty("跟进类型")
    private String followType;
    @ExcelProperty("跟进内容")
    private String content;
    /**
     * 表单信息 <字段名称（表头），内容>
     */
    private Map<String, String> formAnswerMap = new HashMap<>();
    private static Map<String, Field> propertyFieldMap = new HashMap<>();

    static {
        for (Field field : MemberFollowImportInfo.class.getDeclaredFields()) {
            ExcelProperty annotation = field.getAnnotation(ExcelProperty.class);
            if (annotation != null && annotation.value() != null) {
                field.setAccessible(true);
                propertyFieldMap.put(annotation.value()[0], field);
            }
        }
    }

    /**
     * 根据字段名称设置value
     */
    public void setField(String property, String value) {
        try {
            Field field = propertyFieldMap.get(property);
            if (field != null && value != null) {
                field.set(this, value);
            }
        } catch (Exception ignore) {
        }
    }

    /**
     * 添加表单字段
     */
    public void addFormField(String property, String value) {
        formAnswerMap.put(property, value);
    }

    public MemberFollowImportInfo() {
    }

    /**
     * 基本信息
     */
    public String getType() {
        return this.type;
    }

    public String getName() {
        return this.name;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getFollowTime() {
        return this.followTime;
    }

    public String getFollowType() {
        return this.followType;
    }

    public String getContent() {
        return this.content;
    }

    /**
     * 表单信息 <字段名称（表头），内容>
     */
    public Map<String, String> getFormAnswerMap() {
        return this.formAnswerMap;
    }

    /**
     * 基本信息
     */
    public void setType(final String type) {
        this.type = type;
    }

    public void setName(final String name) {
        this.name = name;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setFollowTime(final String followTime) {
        this.followTime = followTime;
    }

    public void setFollowType(final String followType) {
        this.followType = followType;
    }

    public void setContent(final String content) {
        this.content = content;
    }

    /**
     * 表单信息 <字段名称（表头），内容>
     */
    public void setFormAnswerMap(final Map<String, String> formAnswerMap) {
        this.formAnswerMap = formAnswerMap;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberFollowImportInfo)) return false;
        final MemberFollowImportInfo other = (MemberFollowImportInfo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$name = this.getName();
        final Object other$name = other.getName();
        if (this$name == null ? other$name != null : !this$name.equals(other$name)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$followTime = this.getFollowTime();
        final Object other$followTime = other.getFollowTime();
        if (this$followTime == null ? other$followTime != null : !this$followTime.equals(other$followTime)) return false;
        final Object this$followType = this.getFollowType();
        final Object other$followType = other.getFollowType();
        if (this$followType == null ? other$followType != null : !this$followType.equals(other$followType)) return false;
        final Object this$content = this.getContent();
        final Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        final Object this$formAnswerMap = this.getFormAnswerMap();
        final Object other$formAnswerMap = other.getFormAnswerMap();
        if (this$formAnswerMap == null ? other$formAnswerMap != null : !this$formAnswerMap.equals(other$formAnswerMap)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberFollowImportInfo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $name = this.getName();
        result = result * PRIME + ($name == null ? 43 : $name.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $followTime = this.getFollowTime();
        result = result * PRIME + ($followTime == null ? 43 : $followTime.hashCode());
        final Object $followType = this.getFollowType();
        result = result * PRIME + ($followType == null ? 43 : $followType.hashCode());
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        final Object $formAnswerMap = this.getFormAnswerMap();
        result = result * PRIME + ($formAnswerMap == null ? 43 : $formAnswerMap.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberFollowImportInfo(type=" + this.getType() + ", name=" + this.getName() + ", mobile=" + this.getMobile() + ", followTime=" + this.getFollowTime() + ", followType=" + this.getFollowType() + ", content=" + this.getContent() + ", formAnswerMap=" + this.getFormAnswerMap() + ")";
    }
}
