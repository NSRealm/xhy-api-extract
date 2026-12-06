package com.shy.third.fddprint.dto;

/**
 * 验证码请求
 * @author timel
 * @date 2023/4/21
 */
public class CaptchaReq {
    private String printerId;
    public CaptchaReq() {

    }
    public CaptchaReq(String printerId) {
        this.printerId = printerId;
    }

    public String getPrinterId() {
        return printerId;
    }

    public void setPrinterId(String printerId) {
        this.printerId = printerId;
    }
}
