package com.shy.third.fddprint.dto;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * @author timel
 * @date 2023/4/21
 */
public class PrintReq implements Serializable {
    private static final long serialVersionUID = -6788751421562935068L;
    private String printerId;

    private String shareCode;

    private List<PrintDataDto> printData;

    /**
     * 透传参数，返回的时候会返回
     */
    private Map<String, String> extra;
    public PrintReq(){}

    public PrintReq(String printerId, String shareCode) {
        this.printerId = printerId;
        this.shareCode = shareCode;
    }

    public String getPrinterId() {
        return printerId;
    }

    public void setPrinterId(String printerId) {
        this.printerId = printerId;
    }

    public String getShareCode() {
        return shareCode;
    }

    public void setShareCode(String shareCode) {
        this.shareCode = shareCode;
    }

    public List<PrintDataDto> getPrintData() {
        return printData;
    }

    public void setPrintData(List<PrintDataDto> printData) {
        this.printData = printData;
    }

    public Map<String, String> getExtra() {
        return extra;
    }

    public void setExtra(Map<String, String> extra) {
        this.extra = extra;
    }
}
