package com.shy.third.fddprint.service;

public interface RequestService {

    /**
     * 峰达达openapi
     * 绑定好打印机后，调用接口将会打印出bizData的数据
     *
     * @param bizData 需要打印的数据
     * @param url     请求地址
     * @return 相应数据
     */
    String sendHttpRequest(Integer shId, String url, String bizData);
}
