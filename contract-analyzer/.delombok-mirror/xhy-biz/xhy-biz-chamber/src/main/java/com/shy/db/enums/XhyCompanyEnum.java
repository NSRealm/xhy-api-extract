package com.shy.db.enums;

/**
 * 协会易公司枚举
 */
public enum XhyCompanyEnum {
    SHANGHAI(0, "上海商协易科技有限公司"), WUHAN(-1, "武汉治平科技有限公司"), /**
     * 成都公司：开票主体 id 固定 -2（前端已按此映射，历史数据无 -2）；
     * 全称与发票/税务登记保持一致，票面销方名称以 xhy_ele_invoice_info.tax_name 为准。
     */
    CHENGDU(-2, "成都商协易科技有限公司");
    private final Integer id;
    private final String companyName;

    public static XhyCompanyEnum getById(Integer id) {
        for (XhyCompanyEnum enu : values()) {
            if (enu.getId().equals(id)) {
                return enu;
            }
        }
        return null;
    }

    public static XhyCompanyEnum getByCompanyName(String companyName) {
        for (XhyCompanyEnum enu : values()) {
            if (enu.getCompanyName().equals(companyName)) {
                return enu;
            }
        }
        return null;
    }

    public Integer getId() {
        return this.id;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    private XhyCompanyEnum(final Integer id, final String companyName) {
        this.id = id;
        this.companyName = companyName;
    }
}
