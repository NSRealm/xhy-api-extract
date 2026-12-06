package com.shy.db.eleInvoice.dto;

import cn.hutool.core.exceptions.ValidateException;

import java.util.ArrayList;
import java.util.List;

public enum InvoiceTypeEnum {

    ZZSZY(1, "004", "增值税专用发票", ""),
    ZZSPT(1, "007", "增值税普通发票", ""),
    ZZSDZ(1, "026", "增值税电子发票", ""),
    ZZSDZZY(1, "028", "增值税电子专用发票", ""),
    SD(2, "81", "数电票（增值税专用发票）", "bs"),
    SDZY(2, "82", "数电票（普通发票）", "pc");

    private final Integer type;
    private final String invoiceTypeNo;
    private final String invoiceLine;
    private final String invoiceTypeName;

    InvoiceTypeEnum(Integer type, String invoiceTypeNo, String invoiceTypeName, String invoiceLine) {
        this.type = type;
        this.invoiceTypeNo = invoiceTypeNo;
        this.invoiceTypeName = invoiceTypeName;
        this.invoiceLine = invoiceLine;
    }

    public static String getNNType(String invoiceType) {
        for (InvoiceTypeEnum value : values()) {
            if (value.invoiceTypeNo.equals(invoiceType)) {
                return value.invoiceLine;
            }
        }
        throw new ValidateException("不支持的发票种类！");
    }

    public static String getInvoiceType(Boolean specialTicket) {
        InvoiceTypeEnum invoiceTypeEnum = specialTicket != null && specialTicket ? SD : SDZY;
        return invoiceTypeEnum.invoiceTypeNo;
    }

    public Integer getType() {
        return type;
    }

    public String getInvoiceTypeNo() {
        return invoiceTypeNo;
    }

    public String getInvoiceTypeName() {
        return invoiceTypeName;
    }

    public static List<InvoiceTypeDto> getInvoiceByType(Integer type) {
        List<InvoiceTypeDto> list = new ArrayList<>();
        for (InvoiceTypeEnum value : values()) {
            InvoiceTypeDto invoiceTypeDto = new InvoiceTypeDto();
            if (value.type.equals(type)) {
                invoiceTypeDto.setInvoiceTypeNo(value.getInvoiceTypeNo());
                invoiceTypeDto.setInvoiceTypeName(value.getInvoiceTypeName());
                list.add(invoiceTypeDto);
            }
        }
        return list;
    }
}
