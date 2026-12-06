package com.shy.db.support;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.shy.db.pay.util.InvoiceNameUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 活动设置平台默认值，创建活动不选模板和空模板初始值都读这里，改默认只动这一处。
 */
public final class ActivitySettingDefaults {

    /** 审核非会员 */
    public static final int NEED_AUDIT = 1;

    public static final int BELONG_HQ = 1;

    public static final int BELONG_BRANCH = 2;

    /** 开票：全部可开票 */
    public static final int CAN_INVOICE_ALL = 2;

    /**
     * 支付快照允许落库的字段。含实体列和套用时要用的 wxPay；不含 id/shId 等行身份字段。
     */
    private static final List<String> PAY_SET_KEYS = Arrays.asList(
            "payAccountId", "wxPay", "canInvoice", "offlinePay", "livePay",
            "enableSpecialTicket", "allowDeferPay", "invoiceName", "companyDiscount",
            "companyDiscountCompanies", "offlineAccountId", "p2pOnly", "ticketMust",
            "b2bPayOnly", "payInstruction", "payFinishedPopupTip", "payTicketMust",
            "applyForInvoice", "displayedAsTicket"
    );

    private static final List<String> PASS_CARD_KEYS = Arrays.asList("themeColor", "showJob", "showExpireTime");

    private ActivitySettingDefaults() {
    }

    public static JSONObject buildSettings() {
        JSONObject settings = new JSONObject(true);
        settings.put("needAudit", NEED_AUDIT);
        settings.put("canCancel", false);
        settings.put("canMultiRegister", true);
        settings.put("canImportRegister", true);
        settings.put("multiRegisterLimit", null);
        // 本人报名默认开启：多数活动由本人报名，避免创建后再手动打开
        settings.put("canSelfRegister", true);
        settings.put("canCompanyRegister", false);
        settings.put("companyAuditRequired", false);
        settings.put("canCodeBuy", false);
        settings.put("liveAudit", false);
        settings.put("needRegistration", 1);
        settings.put("needSign", 1);
        settings.put("signType", 1);
        settings.put("payAfterAudit", false);
        settings.put("openDiscount", true);
        // 任职折扣为新增能力，平台默认关闭：存量活动/模板不受影响，需显式开启
        settings.put("offerDiscount", false);
        settings.put("groupDiscountEnable", false);
        settings.put("groupDiscountNum", 3);
        settings.put("groupDiscount", 10);
        settings.put("groupPreferType", 1);
        settings.put("publicStatus", true);
        settings.put("registrationNum", null);
        settings.put("showUserNum", true);
        settings.put("pointRuleId", null);
        settings.put("note", "");
        settings.put("disclaimer", "");
        settings.put("registrationNotice", "");
        settings.put("cancelNotice", "");
        settings.put("blacklistTag", null);
        settings.put("signWithCode", false);
        settings.put("handSigned", 0);
        settings.put("gps", 0);
        settings.put("checkOutGps", 0);
        settings.put("checkRange", 100);
        settings.put("checkRepeat", true);
        // 签到打卡为新增能力，平台默认关闭：存量活动/模板不受影响，需显式开启
        settings.put("checkIn", false);
        settings.put("needSignCredit", false);
        settings.put("certAwardCondition", 1);
        settings.put("relateType", 1);
        settings.put("signUpCardConfig", buildPassCard());
        settings.put("showAgenda", true);
        settings.put("searchRegisterEnable", false);
        settings.put("forbidComment", 1);
        settings.put("showRegisters", false);
        settings.put("showRegistersType", false);
        settings.put("allowDonate", 0);
        settings.put("memberServiceId", null);
        settings.put("memberServiceBtnText", "");
        settings.put("expertShow", false);
        settings.put("feeRemark", "");
        // 报名缴费时段（每天 HH:mm）：默认不限制，只有显式配置才落快照
        settings.put("regPayStartTime", null);
        settings.put("regPayEndTime", null);
        settings.put("paySet", buildPaySet());
        return settings;
    }

    public static JSONObject buildPaySet() {
        JSONObject paySet = new JSONObject(true);
        // -1 表示尚未绑定微信商户；创建时若协会已开通商户会改成具体账户 id
        paySet.put("payAccountId", -1);
        paySet.put("wxPay", true);
        paySet.put("canInvoice", CAN_INVOICE_ALL);
        paySet.put("offlinePay", true);
        paySet.put("livePay", false);
        paySet.put("enableSpecialTicket", false);
        paySet.put("allowDeferPay", false);
        paySet.put("invoiceName", "");
        paySet.put("companyDiscount", null);
        paySet.put("companyDiscountCompanies", "");
        return paySet;
    }

    public static JSONObject buildPassCard() {
        JSONObject card = new JSONObject(true);
        card.put("themeColor", "");
        card.put("showJob", true);
        card.put("showExpireTime", false);
        return card;
    }

    /**
     * 用入参覆盖平台默认：只认默认里有的顶层 key，paySet/通行证再按白名单叠，避免把无关字段写进快照。
     */
    public static void overlaySettings(JSONObject base, JSONObject incoming) {
        if (base == null || incoming == null) {
            return;
        }
        for (String key : new ArrayList<>(base.keySet())) {
            if (!incoming.containsKey(key)) {
                continue;
            }
            if ("paySet".equals(key)) {
                overlayPaySet(base.getJSONObject("paySet"), asJsonObject(incoming.get("paySet")));
            } else if ("signUpCardConfig".equals(key)) {
                overlayPassCard(base.getJSONObject("signUpCardConfig"), asJsonObject(incoming.get("signUpCardConfig")));
            } else {
                base.put(key, incoming.get(key));
            }
        }
    }

    /** 旧快照缺新支付字段时保留平台默认，再叠快照里的白名单字段 */
    public static void overlayPaySet(JSONObject target, JSONObject snapshot) {
        if (target == null || snapshot == null) {
            return;
        }
        for (String key : PAY_SET_KEYS) {
            if (!snapshot.containsKey(key)) {
                continue;
            }
            if ("invoiceName".equals(key)) {
                // tags 可能存成数组；统一走 InvoiceNameUtils，避免套用活动时丢掉
                target.put(key, InvoiceNameUtils.normalizeInvoiceName(snapshot.get(key)));
                continue;
            }
            target.put(key, snapshot.get(key));
        }
    }

    private static void overlayPassCard(JSONObject target, JSONObject snapshot) {
        if (target == null || snapshot == null) {
            return;
        }
        for (String key : PASS_CARD_KEYS) {
            if (snapshot.containsKey(key)) {
                target.put(key, snapshot.get(key));
            }
        }
    }

    private static JSONObject asJsonObject(Object value) {
        if (value instanceof JSONObject) {
            return (JSONObject) value;
        }
        // Jackson 把 Fastjson JSONObject 当 Map 反序列化时，嵌套 paySet 经常是 LinkedHashMap
        if (value instanceof Map) {
            Object json = JSON.toJSON(value);
            return json instanceof JSONObject ? (JSONObject) json : null;
        }
        if (value instanceof String) {
            return JSON.parseObject((String) value);
        }
        return null;
    }
}
