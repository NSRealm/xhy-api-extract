package com.shy.db.eleInvoice.util;

/**
 * 开票文本清洗。
 * <p>
 * 税局/第三方开票接口不接受票面单行文本（抬头、税号、地址、电话、开户行及账号、开票人/收款人/复核人、
 * 商品名称/规格/单位等）里带换行符。用户从别处（聊天记录、营业执照、合同）粘贴发票信息时极易把换行
 * 一起带进来，接口会整张驳回，而页面上看不出来（换行不可见）。所以提交开票前统一清洗一遍。
 * <p>
 * 例外：备注是多行文本，业务上要求按行展示，不能用本工具删除换行，只做首尾空白清理。
 */
public final class InvoiceTextUtils {

    private InvoiceTextUtils() {
    }

    /**
     * 去掉字符串里的换行符（\r、\n）并去掉首尾空白，null 原样返回。
     * <p>
     * 直接删除而不是替换成空格：抬头/单位名称中间多一个空格就是另一个名称，税号、账号更是不能有空格。
     */
    public static String stripLineBreak(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }
        return value.replace("\r", "").replace("\n", "").trim();
    }
}
