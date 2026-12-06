package com.shy.db.spi.cert;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 学时证书申请解析结果：所选学时的合计、学时年度与学时类型。
 * 由 member 域一次查询得出，cert 域直接复用写入证书字段，避免重复查库与重复校验。
 */
public class CertClassHourApplyBo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 本次所选学时合计
     */
    private BigDecimal totalClassHours;

    /**
     * 学时年度（同一张证书内唯一且非空）
     */
    private Integer classHourYear;

    /**
     * 学时类型值：2继续教育
     */
    private Integer classHourType;

    /**
     * 学时类型名称，用于证书「学时类型」字段回显
     */
    private String classHourTypeName;

    public BigDecimal getTotalClassHours() {
        return totalClassHours;
    }

    public void setTotalClassHours(BigDecimal totalClassHours) {
        this.totalClassHours = totalClassHours;
    }

    public Integer getClassHourYear() {
        return classHourYear;
    }

    public void setClassHourYear(Integer classHourYear) {
        this.classHourYear = classHourYear;
    }

    public Integer getClassHourType() {
        return classHourType;
    }

    public void setClassHourType(Integer classHourType) {
        this.classHourType = classHourType;
    }

    public String getClassHourTypeName() {
        return classHourTypeName;
    }

    public void setClassHourTypeName(String classHourTypeName) {
        this.classHourTypeName = classHourTypeName;
    }
}
