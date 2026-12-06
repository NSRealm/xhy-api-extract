package com.shy.common.enums;

import java.util.ArrayList;
import java.util.List;

public enum SubjectSearchEnum {
    /**
     * 单位搜索
     */
    COMPANY_SEARCH(1, "单位搜索", "companySearchHandler"), /**
     * 供求搜索
     */
    SUPPLY_DEMAND_SEARCH(2, "供求搜索", "supplyDemandSearchHandler"), /**
     * 从业机构
     */
    PRACTITIONER_COMPANY(3, "从业机构", "practitionerCompanySearchHandler"), /**
     * 活动搜索
     */
    ACTIVITY_SEARCH(4, "活动搜索", "activitySearchHandler"), /**
     * 分类
     */
    CLASSIFICATION_SEARCH(5, "分类搜索", "classificationSearchHandler"), /**
     * 专家
     */
    EXPERT(6, "专家", "expertSearchHandler"), /**
     * 产品搜索
     */
    PRODUCT_SEARCH(7, "产品搜索", "productSearchHandler"), JOB_SEARCH(8, "职务搜索", "jobSearchHandler"), COMPANY_MEMBER(9, "单位会员", "companyMemberSearchHandler");
    private final int subjectType;
    private final String desc;
    private final String key;

    SubjectSearchEnum(int subjectType, String desc, String key) {
        this.subjectType = subjectType;
        this.desc = desc;
        this.key = key;
    }

    public static SubjectSearchEnum getInstance(int subjectType) {
        for (SubjectSearchEnum value : values()) {
            if (value.getSubjectType() == subjectType) {
                return value;
            }
        }
        return COMPANY_SEARCH;
    }

    /**
     * 获取枚举的所有type
     */
    public static List<Integer> getSearchTypeList() {
        List<Integer> typeList = new ArrayList<>();
        for (SubjectSearchEnum value : values()) {
            typeList.add(value.subjectType);
        }
        return typeList;
    }

    public int getSubjectType() {
        return this.subjectType;
    }

    public String getDesc() {
        return this.desc;
    }

    public String getKey() {
        return this.key;
    }
}
