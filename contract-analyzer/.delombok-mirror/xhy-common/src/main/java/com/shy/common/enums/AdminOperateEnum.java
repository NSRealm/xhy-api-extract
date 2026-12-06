package com.shy.common.enums;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/1/9
 */
public enum AdminOperateEnum {
    ADD_MEMBER("添加会员", 1), DELETE_MEMBER("删除会员", 1), DELETE_PERSON("删除用户", 1), DELETE_COMPANY("删除单位", 1), DEPART_MEMBER("会员退会", 1), BATCH_DEPART_MEMBER("会员批量退会", 1), PROMOTE_MEMBER("恢复会员", 1), OFFER_DEPART("任职离任", 1), AUDIT_CHAMBER_APPLY("入会审核", 2), AUDIT_SUPPLY_DEMAND("供求审核", 5), EDIT_MEMBER_FEE("编辑会费缴纳", 6), EDIT_NEWS("编辑新闻", 7), PUBLISH_NEWS("发布新闻", 7), DELETE_NEWS("删除新闻", 7), AUDIT_NEWS("审核新闻", 7), EDIT_ALBUM("编辑相册", 8), PUBLISH_ALBUM("发布相册", 8), DELETE_ALBUM("删除相册", 8), EDIT_ACTIVITY("编辑活动", 9), PUBLISH_ACTIVITY("发布活动", 9), DELETE_ACTIVITY("删除活动", 9), ADD_ACTIVITY_DONATE("新增活动捐款", 10), EDIT_ACTIVITY_DONATE("编辑活动捐款", 10), DELETE_ACTIVITY_DONATE("删除活动捐款", 10), EXPORT_USER_LIST("会员列表导出", 11), EXPORT_OFFER_LIST("任职列表导出", 11), EXPORT_ACTIVITY_USER("报名列表导出", 11), EXPORT_ACTIVITY_AUDIT("报名审核导出", 11), IMPORT_SIGN_FIELD_INFO("导入报名信息", 11), MP_SYNC("公众号同步或预览", 12), SMS_SEND("群发短信", 13), EDIT_PROCESS_NODE("修改流程节点", 16), /**
     * 对公转账审核（含到账确认、驳回等，具体由方法参数区分）
     */
    OFFLINE_PAY_AUDIT("对公转账审核", 17), SERVICE_ORDER_REFUND("退款", 18), SERVICE_ORDER_REFUSE_REFUND("拒绝退款", 18), SERVICE_ORDER_INVOICE("开票", 18), SERVICE_ORDER_UPDATE_INVOICE("修改开票信息", 18), SERVICE_ORDER_NO_INVOICE("无需开票", 18), SERVICE_ORDER_RED_PUNCH("冲红", 18), SERVICE_ORDER_PART_REFUND("报名部分退款", 18), /**
     * 订单相关管理动作：删除订单、取消报名（会连带删除未支付订单）、管理员代支付、改价，与上面的服务订单共用「订单」分类
     */
    DELETE_PAY_NOTIFY("删除订单", 18), CANCEL_SIGN_UP("取消报名", 18), PAY_BY_ADMIN("管理员代支付", 18), MODIFY_ORDER_FEE("改价", 18);
    private final String desc;
    private final Integer type;

    AdminOperateEnum(String desc, Integer type) {
        this.desc = desc;
        this.type = type;
    }

    public String getDesc() {
        return this.desc;
    }

    public Integer getType() {
        return this.type;
    }
}
