package com.declare.enums;

import cn.hutool.core.util.StrUtil;
import com.shy.common.enums.SubjectEnum;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author zhaoli
 * @Description 项目申报默认字段池
 * @createTime 2024年08月28日 11:04:00
 */
public enum DeclareStaticFieldPool {
    companyName("companyName", "单位名称", SubjectEnum.PROJECT_DECL_MATERIAL, 6, 29, 30, 4), username("username", "申报人姓名", SubjectEnum.PROJECT_DECL_MATERIAL, 6, 29, 30, 5), mobile("mobile", "申报人手机号", SubjectEnum.PROJECT_DECL_MATERIAL, 6, 29, 30, 5), contactName("contactName", "联系人姓名", SubjectEnum.PROJECT_DECL_MATERIAL, 6, 29, 30), contactMobile("contactMobile", "联系人手机号", SubjectEnum.PROJECT_DECL_MATERIAL, 6, 29, 30), companyContactName("companyContactName", "单位联系人", SubjectEnum.PROJECT_DECL_MATERIAL, 4), companyContactMobile("companyContactMobile", "单位联系人手机", SubjectEnum.PROJECT_DECL_MATERIAL, 4), projectName("projectName", "项目名称", SubjectEnum.PROJECT_DECL_MATERIAL, 6, 29, 30), applyDoc("applyDoc", "申请表", SubjectEnum.PROJECT_DECL_MATERIAL, 6, 29, 30), projectType("projectType", "申报类型", SubjectEnum.PROJECT_DECL_MATERIAL, 6, 29, 30), idCard("idCard", "身份证号", SubjectEnum.PROJECT_DECL_PERSON, 5);
    public static final Map<String, DeclareStaticFieldPool> PROPERTY_MAP;
    public static final Set<String> RECORD_LEVEL_PROPERTIES;

    static {
        PROPERTY_MAP = Arrays.stream(values()).collect(Collectors.toMap(DeclareStaticFieldPool::getFieldProperty, Function.identity()));
        Set<String> recordLevel = new HashSet<>();
        recordLevel.add(projectName.fieldProperty);
        recordLevel.add(projectType.fieldProperty);
        recordLevel.add(applyDoc.fieldProperty);
        recordLevel.add(contactName.fieldProperty);
        recordLevel.add(contactMobile.fieldProperty);
        RECORD_LEVEL_PROPERTIES = Collections.unmodifiableSet(recordLevel);
    }

    /**
     * 全局唯一不可重复
     */
    private final String fieldProperty;
    private final String label;
    /**
     * @see SubjectEnum
     */
    private final SubjectEnum subjectType;
    private final int[] pageFlags;

    DeclareStaticFieldPool(String fieldProperty, String label, SubjectEnum subjectType, int... pageFlags) {
        this.fieldProperty = fieldProperty;
        this.label = label;
        this.subjectType = subjectType;
        this.pageFlags = pageFlags;
    }

    public boolean matchPageFlag(Integer flag) {
        if (flag == null) {
            return true;
        }
        for (int pageFlag : pageFlags) {
            if (pageFlag == flag) {
                return true;
            }
        }
        return false;
    }

    public static List<DeclareStaticFieldPool> byPageFlag(Integer flag) {
        if (flag == null || flag < 0) {
            return Arrays.asList(values());
        }
        return Arrays.stream(values()).filter(e -> e.matchPageFlag(flag)).collect(Collectors.toList());
    }

    public boolean isRecordLevel() {
        return RECORD_LEVEL_PROPERTIES.contains(fieldProperty);
    }

    public String getColumnName() {
        return StrUtil.toSymbolCase(fieldProperty, '_');
    }

    public String getTableName() {
        if (subjectType == SubjectEnum.PROJECT_DECL_MATERIAL) {
            if (companyContactName == this || companyContactMobile == this) {
                return "xhy_project_declare_record_company";
            }
            return "xhy_project_declare_record";
        } else if (subjectType == SubjectEnum.PROJECT_DECL_PERSON) {
            return "xhy_project_declare_record_user";
        }
        return "";
    }

    /**
     * 全局唯一不可重复
     */
    public String getFieldProperty() {
        return this.fieldProperty;
    }

    public String getLabel() {
        return this.label;
    }

    /**
     * @see SubjectEnum
     */
    public SubjectEnum getSubjectType() {
        return this.subjectType;
    }

    public int[] getPageFlags() {
        return this.pageFlags;
    }
}
