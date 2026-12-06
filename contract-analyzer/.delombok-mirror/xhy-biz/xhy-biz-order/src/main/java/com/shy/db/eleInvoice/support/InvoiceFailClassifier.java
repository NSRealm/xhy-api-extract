package com.shy.db.eleInvoice.support;

import cn.hutool.core.util.StrUtil;
import com.shy.db.eleInvoice.dto.LoginAuthState;
import com.shy.db.eleInvoice.handler.EleInvoiceHandler;
import com.shy.db.enums.InvoiceFailStageEnum;
import com.shy.db.enums.InvoiceRetryFailTypeEnum;

import java.util.Arrays;
import java.util.List;

/**
 * 自动开票失败分类：决定"要不要自动重试、按哪种策略重试"。
 * <p>
 * 判定顺序（结构化事实优先，文案最后兜底）：
 * <ol>
 *     <li>我方抬头/税号校验、配置问题 → 不重试；</li>
 *     <li>网络超时/连接中断、等待出票超时、平台开票状态 2/4/5 → 临时异常；</li>
 *     <li>授权探测有结论 → 按探测结论（需登录/需人脸=需授权，正常=与授权无关）；</li>
 *     <li>只剩"第三方业务报错且账号正常"这类才看返回码/文案：信息类不重试，其余按临时异常。</li>
 * </ol>
 * 未知一律往"临时异常"倾斜：最多 5 次且有退避，最坏是多试几次；漏判（能开出来的却不重试）才会损失业务效果。
 */
public final class InvoiceFailClassifier {

    private InvoiceFailClassifier() {
    }

    /** 配置类关键词：未开通/配置缺失/无设备，重试也开不出来（这类是我方固定文案，识别确定） */
    private static final List<String> CONFIG_WORDS = Arrays.asList(
            "未开通自动开票", "开票配置", "未找到设备", "请先维护开票设备", "未找到开票信息");

    /**
     * 授权类关键词：**仅在授权探测取不到状态（UNKNOWN）时**兜底使用，探测有结论时不看文案。
     * 不收录"授权"这种过于宽泛的词，避免把"授权码"之类误判。
     */
    private static final List<String> AUTH_WORDS = Arrays.asList(
            "未授权", "重新登录", "登录失效", "登录已失效", "登录过期", "登录超时", "未登录",
            "人脸识别", "需要人脸", "认证失败", "令牌失效", "令牌无效", "无效的令牌",
            "token失效", "token无效", "授权失效", "unauthorized");

    /** 信息类关键词：抬头/税号/金额/税率/参数校验等，人工改完信息再开才有意义 */
    private static final List<String> INFO_WORDS = Arrays.asList(
            "抬头", "税号", "名称", "金额", "税额", "税率", "税收分类", "商品编码", "商品", "编码",
            "参数", "校验", "不符", "为空", "必填", "格式", "超过", "长度");

    /** 临时类关键词：税局/网络/限流等，等一下再试有机会成功 */
    private static final List<String> TRANSIENT_WORDS = Arrays.asList(
            "税局", "异常", "超时", "网络", "繁忙", "限流", "稍后", "系统", "连接", "通讯",
            "长时间未返回", "平台开票状态", "服务不可用", "timeout", "timed out");

    /** 我方"等待出票超时"固定文案前缀（本系统写入，非第三方原文） */
    private static final String TIMEOUT_REASON_PREFIX = "第三方长时间未返回";

    /** 我方"配置失效"固定文案前缀（本系统写入，非第三方原文） */
    private static final String CONFIG_REASON_PREFIX = "未开通自动开票";

    /**
     * 分类入口。
     *
     * @param stage     失败阶段（结构化事实）
     * @param authState 授权探测结果；null 或 UNKNOWN 表示没拿到结论
     * @param knownType 调用方已确定的失败类型（如第三方平台开票状态 2/4/5），可为 null
     * @param error     失败异常，可为 null（网络类特征从中识别）
     * @param reason    写入发票记录的可读失败原因（第三方文案只在这里兜底）
     * @return 需要自动重试的类型；返回 null 表示不重试（信息错误/配置问题）
     */
    public static InvoiceRetryFailTypeEnum classify(InvoiceFailStageEnum stage, LoginAuthState authState,
                                                    InvoiceRetryFailTypeEnum knownType, Throwable error,
                                                    String reason) {
        // 1、我方抬头税号校验未通过：数据本身不对，重试多少次都一样
        if (InvoiceFailStageEnum.HEADER == stage) {
            return null;
        }
        // 2、配置/环境问题：未开通、配置变更、无设备
        if (InvoiceFailStageEnum.CONFIG == stage || containsAny(reason, CONFIG_WORDS)) {
            return null;
        }
        // 3、网络超时/连接中断：请求可能已到达第三方，属临时问题
        if (EleInvoiceHandler.isUnknownResult(error)) {
            return InvoiceRetryFailTypeEnum.TRANSIENT;
        }
        // 4、等待第三方出票超过上限：我方计时，属临时问题
        if (InvoiceFailStageEnum.TIMEOUT == stage) {
            return InvoiceRetryFailTypeEnum.TRANSIENT;
        }
        // 5、处理器已明确失败类型（如平台开票状态 2/4/5），直接采用
        if (knownType != null) {
            return knownType;
        }
        // 6、授权探测有结论：需登录/需人脸即需授权（不按次数硬试，等恢复）
        if (authState != null && authState.isUnavailable()) {
            return InvoiceRetryFailTypeEnum.AUTH;
        }
        // 7、探不到授权态时才用文案判断授权类；探测明确正常时不看授权关键词，避免被厂商残留文案误导
        if ((authState == null || LoginAuthState.UNKNOWN == authState) && containsAny(reason, AUTH_WORDS)) {
            return InvoiceRetryFailTypeEnum.AUTH;
        }
        // 8、信息错误：人工改信息前重复提交开不出来
        if (containsAny(reason, INFO_WORDS)) {
            return null;
        }
        // 9、其余（临时类关键词/无法判定）都按临时异常，由次数上限兜底
        return InvoiceRetryFailTypeEnum.TRANSIENT;
    }

    /**
     * 批量登记时按失败原因补判失败阶段：本系统自己写入的固定文案（超时/配置）按前缀识别，
     * 不是解析第三方原文，结果确定。
     */
    public static InvoiceFailStageEnum resolveStage(String reason, InvoiceFailStageEnum defaultStage) {
        InvoiceFailStageEnum stage = defaultStage == null ? InvoiceFailStageEnum.UNKNOWN : defaultStage;
        if (StrUtil.isBlank(reason)) {
            return stage;
        }
        if (reason.startsWith(TIMEOUT_REASON_PREFIX)) {
            return InvoiceFailStageEnum.TIMEOUT;
        }
        if (reason.startsWith(CONFIG_REASON_PREFIX)) {
            return InvoiceFailStageEnum.CONFIG;
        }
        return stage;
    }

    /** 原因文案是否命中任一关键词（不区分大小写，兼容第三方英文提示） */
    private static boolean containsAny(String reason, List<String> words) {
        if (StrUtil.isBlank(reason)) {
            return false;
        }
        String lower = reason.toLowerCase();
        for (String word : words) {
            if (lower.contains(word.toLowerCase())) {
                return true;
            }
        }
        return false;
    }
}
