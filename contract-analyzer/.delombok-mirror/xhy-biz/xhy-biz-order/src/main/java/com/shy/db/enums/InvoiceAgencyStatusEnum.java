package com.shy.db.enums;

import org.apache.commons.lang3.StringUtils;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * 劳务代开（电子税务局）申请单状态，与 xhy_invoice_agency.invoice_status 取值一致。
 * <p>
 * {@link #taxDm} 为接口字段 dksqztDm（代开申请状态代码），无对应码的本端状态为 null。
 *
 * @author lxl
 */
public enum InvoiceAgencyStatusEnum {
    UNHANDLED(0, "未处理", null), DRAFT(1, "拟稿中", "01"), WAIT_AUTHORIZE(3, "待授权", "03"), WAIT_REVIEW(4, "待审核", "04"), REVIEW_REJECTED(5, "审核驳回", "05"), WAIT_PAY(6, "待支付", "06"), WAIT_INVOICE(7, "待开票", "07"), INVOICED(8, "已开票", "08"), VOIDED(9, "已作废", "09"), RED_FLUSHED(10, "已红冲", "10"), IMPORTING(11, "导入中", "11"), PROCESSING(12, "处理中", "12"), SUBMIT_FAILED(13, "提交失败", "F2"), REVIEW_APPROVED(14, "审核通过", "A5"), NEED_CORRECT(15, "需补正", "B5");
    private final int code;
    private final String desc;
    /**
     * 电子税务局代开申请状态代码 dksqztDm
     */
    private final String taxDm;
    private static final Map<String, InvoiceAgencyStatusEnum> BY_TAX_DM;

    static {
        Map<String, InvoiceAgencyStatusEnum> map = new HashMap<>();
        for (InvoiceAgencyStatusEnum e : values()) {
            if (StringUtils.isNotBlank(e.taxDm)) {
                map.put(e.taxDm, e);
            }
        }
        BY_TAX_DM = Collections.unmodifiableMap(map);
    }

    InvoiceAgencyStatusEnum(int code, String desc, String taxDm) {
        this.code = code;
        this.desc = desc;
        this.taxDm = taxDm;
    }

    /**
     * 根据税务局返回的 dksqztDm 解析状态；空串或未知代码返回 null。
     */
    public static InvoiceAgencyStatusEnum fromTaxDm(String dksqztDm) {
        if (StringUtils.isBlank(dksqztDm)) {
            return null;
        }
        return BY_TAX_DM.get(dksqztDm.trim());
    }

    public static String getDescByCode(Integer code) {
        if (code == null) {
            return "";
        }
        for (InvoiceAgencyStatusEnum e : values()) {
            if (e.code == code) {
                return e.desc;
            }
        }
        return String.valueOf(code);
    }

    public int getCode() {
        return this.code;
    }

    public String getDesc() {
        return this.desc;
    }

    /**
     * 电子税务局代开申请状态代码 dksqztDm
     */
    public String getTaxDm() {
        return this.taxDm;
    }
}
