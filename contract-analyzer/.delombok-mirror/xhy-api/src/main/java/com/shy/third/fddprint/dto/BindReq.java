package com.shy.third.fddprint.dto;

/**
 * @author timel
 * @date 2023/4/21
 */
public class BindReq {
    private String printerId;

    private String captcha;
    public BindReq() {
    }

    public BindReq(String printerId, String captcha) {
        this.printerId = printerId;
        this.captcha = captcha;
    }

    public String getPrinterId() {
        return printerId;
    }

    public void setPrinterId(String printerId) {
        this.printerId = printerId;
    }

    public String getCaptcha() {
        return captcha;
    }

    public void setCaptcha(String captcha) {
        this.captcha = captcha;
    }
}
