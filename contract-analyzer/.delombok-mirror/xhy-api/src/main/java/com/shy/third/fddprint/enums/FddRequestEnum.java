package com.shy.third.fddprint.enums;

/**
 * 请求发送的数据使用通用的数据格式：
 * {
 * "bizData":业务数据,
 * "nonce":随机码,
 * "appId":对接应用的appId,
 * "timestamp":当前时间戳
 * }
 * 其中，除了bizData其他数据相对固定，bizData根据请求的接口不同，传递不同的数据，详细参数见下方注释
 * 注意：bizData应该转为json字符串
 * 绑定完打印机后，调用打印接口，打印机将会根据不同情况打印出不同样式的bizData数据
 */
public enum FddRequestEnum {
    /**
     * bizData参数：
     * {
     * "printerId":打印机imei号
     * }
     */
    CAPTCHA("/mk/api/print/captcha", "云打印验证码"),
    /**
     * bizData参数：
     * {
     * "printerId":打印机imei号,
     * "captcha":验证码
     * }
     * 返回数据：分享码code
     */
    BIND("/mk/api/printer/bind", "云打印机绑定"),
    /**
     * 打印分为模板打印，tspl打印和图片打印
     * 三种打印方式请求参数只有微小的差别
     * bizData参数：
     * {
     * "printerId":打印机imei号,
     * "shareCode":分享码,
     * "printData":[printData对象]
     * }
     * printData对象：
     * {
     * "wayBillPrinterData":打印数据json字符串,
     * "templateId":打印模板id（仅模板打印需要该参数）,
     * "printType":打印方式（不填或填写template为模板打印，填写tspl为tspl打印，填写image为图片打印）,
     * "id":任务id，用于对接应用的打印和平台打印进行关联
     * }
     */
    PRINT("/mk/api/print", "云打印"),
    /**
     * bizData:
     * {
     * "printerId":打印机imei号,
     * "shareCode":分享码
     * }
     * 返回值：-1/0/1/2 未知/未找到打印机/不在线/在线
     */
    STATUS_QUERY("/mk/api/print/status/query", "云打印机状态查询"),

    /**
     * 参数和返回值见STATUS_QUERY，与之不同的是传参和返回值都变成了对象数组
     */
    STATUS_BATCH_QUERY("/mk/api/print/status/batchQuery", "云打印机状态查询");

    private final String api;

    private final String description;

    FddRequestEnum(String api, String description) {
        this.api = api;
        this.description = description;
    }

    public String getApi() {
        return api;
    }

    public String getDescription() {
        return description;
    }
}
