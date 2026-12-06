package com.shy.third.fddprint.service;

import java.io.IOException;

/**
 * 峰达达打印服务
 */
public interface PrintService {

    void print(Integer shId, String data);

    void printImage(Integer shId, String imgPath) throws IOException;

    String bindPrinter(Integer shId, String captcha);

    String getCaptcha(Integer shId);

    Boolean hasBind(Integer shId);
}
