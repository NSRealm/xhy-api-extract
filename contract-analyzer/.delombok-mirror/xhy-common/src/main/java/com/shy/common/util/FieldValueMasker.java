package com.shy.common.util;

import cn.hutool.core.util.StrUtil;
import com.shy.common.bo.StatRange;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.common.enums.StaticFieldPool;

import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 字段值脱敏（**AI/机器人等对外出口的统一实现**）。
 * <p>
 * 设计原则（按实测缺陷修正，2026-09-30）：
 * <ol>
 *   <li><b>字段级判定优先</b>：先按字段（属性/字段名/字段类型）决定**整字段策略**，该字段所有答案项统一应用；
 *       值内容判断只作兜底 —— 否则会出现"同一字段 1/6 漏网"（逐值碰运气）。</li>
 *   <li><b>幂等</b>：同一值被处理多次不得变形（已是掩码形状/「已隐藏」直接返回原值）。</li>
 *   <li><b>退化即隐藏</b>：解析失败或无法判定时返回「已隐藏」，**绝不保留原值片段**（曾出现生日解析失败退化成保留前 4 位＝年份泄漏）。</li>
 *   <li><b>格式归一</b>：同一策略固定形状，与长度无关（避免同类数据并存 <code>****</code> 与 <code>5486****1334</code>）。</li>
 *   <li><b>地址按长度截断</b>：中文地址没有分隔符，按"前 8 字 + ***"截到区/县级。</li>
 * </ol>
 * 仅用于对外出口；console 后台仍按协会配置（{@code checkListCoverMobile}）执行，不受本类影响。
 */
public final class FieldValueMasker {

    /** 整值隐藏的统一文案 */
    public static final String HIDDEN = "已隐藏";

    /** 证件类 */
    private static final List<String> DOC_KEYWORDS = Arrays.asList(
            "身份证", "证件", "证号", "执照", "统一社会信用代码", "信用代码");
    /** 联系方式类（含座机/固话/传真 —— 「电话」必须在内，否则单位电话会漏） */
    private static final List<String> CONTACT_KEYWORDS = Arrays.asList(
            "手机", "电话", "固话", "座机", "传真", "联系方式", "联系号码", "联系电话");
    /** 即时通讯/社交类 */
    private static final List<String> IM_KEYWORDS = Arrays.asList("微信", "wechat", "weixin", "qq", "钉钉", "企业微信");
    /** 地址类 */
    private static final List<String> ADDRESS_KEYWORDS = Arrays.asList(
            "地址", "住所", "住址", "所在地", "门牌", "住地");
    /** 生日/出生日期类 */
    private static final List<String> BIRTH_KEYWORDS = Arrays.asList("生日", "出生", "birthday", "birth");
    /** 邮箱类 */
    private static final List<String> EMAIL_KEYWORDS = Arrays.asList("邮箱", "email", "mail", "e-mail");
    /** 邮编类 */
    private static final List<String> ZIP_KEYWORDS = Arrays.asList("邮编", "邮政编码", "zip");
    /** 银行/账户类 */
    private static final List<String> BANK_KEYWORDS = Arrays.asList(
            "银行卡", "银行账号", "账号", "卡号", "账户", "开户行");

    /** 免检白名单：这些字段即使值像身份证/手机号也不做**内容识别**（防误伤编号类字段） */
    private static final List<String> CONTENT_FREE_KEYWORDS = Arrays.asList(
            "编号", "单号", "序号", "数量", "金额", "年份", "占比", "名称", "等级", "职级", "人数", "排序", "比例");

    private static final Pattern MOBILE = Pattern.compile("^1[3-9]\\d{9}$");
    private static final Pattern ID_CARD = Pattern.compile("^\\d{17}[\\dXx]$");
    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern BANK_CARD = Pattern.compile("^\\d{16,19}$");
    /** 已派生的年龄段形状（幂等识别用，如 "1岁~30岁" / "60岁以上"） */
    private static final Pattern AGE_BAND = Pattern.compile("^\\d+岁(~\\d+岁|以上|\\+)$");
    /** 地址前缀：逐级匹配 省/自治区 → 市/自治州/地区 → 区/县/旗，截到区县级即止 */
    private static final Pattern ADDRESS_PREFIX = Pattern.compile(
            "^(?:[^省市区县]{0,8}(?:省|自治区|特别行政区))?(?:[^市区县]{0,10}(?:市|自治州|地区|盟))?(?:[^区县]{0,12}(?:区|县|旗))?");

    private FieldValueMasker() {
    }

    /** 脱敏策略（同一策略 = 同一输出形状，与长度无关） */
    public enum Strategy {
        /** 不处理 */
        NONE,
        /** 整字段隐藏（上传类字段、证件照、图片；兜底失败也用它） */
        HIDE,
        /** 证件号：前 4 + **** + 后 4 */
        DOC,
        /** 电话/手机/即时通讯：前 3 + **** + 后 2 */
        CONTACT,
        /** 邮箱：首字符 + ***@域名 */
        EMAIL,
        /** 地址：前 8 字 + *** */
        ADDRESS,
        /** 生日：派生为年龄段（沿用 StatRange.userAgeRanges 口径，unit=岁） */
        BIRTH_BAND,
        /** 邮编：前 2 + *** */
        ZIP,
        /** 银行/账号：前 4 + **** + 后 4 */
        BANK
    }

    /**
     * 字段级策略判定（**优先按字段，值只作兜底**）。
     *
     * @param fieldProperty 字段属性（常量池标识，可空）
     * @param fieldName     字段名（可空）
     * @param paramType     字段类型（上传类字段整体隐藏，见 {@link FormFieldTypeEnum#needHyperlink}）
     * @param value         任一答案项的值（仅用于"字段无法判定"时的内容兜底，可空）
     */
    public static Strategy strategyOf(String fieldProperty, String fieldName, String paramType, String value) {
        String property = StrUtil.blankToDefault(fieldProperty, "");
        String name = StrUtil.blankToDefault(fieldName, "");
        String type = StrUtil.blankToDefault(paramType, "");
        String lowProperty = property.toLowerCase();
        String lowName = name.toLowerCase();
        String text = lowProperty + " " + lowName;

        // ① 上传类字段：整字段隐藏（避免逐值判断导致同一字段部分漏网）
        if (FormFieldTypeEnum.needHyperlink(type)) {
            return Strategy.HIDE;
        }
        // ② 属性白名单（既有口径）：手机号/证件号/邮箱等按其身份归入对应策略
        if (StaticFieldPool.sensitiveField().contains(property)) {
            if (equalsAny(property, StaticFieldPool.EMAIL.getFieldProperty())) {
                return Strategy.EMAIL;
            }
            if (equalsAny(property, StaticFieldPool.ID_CARD.getFieldProperty(),
                    StaticFieldPool.CORP_ID_CARD.getFieldProperty(), StaticFieldPool.ID_PHOTO.getFieldProperty(),
                    StaticFieldPool.ID_CARD_PIC_FRONT.getFieldProperty(), StaticFieldPool.ID_CARD_PIC_BACK.getFieldProperty())) {
                return property.contains("Pic") || property.contains("Photo") ? Strategy.HIDE : Strategy.DOC;
            }
            return Strategy.CONTACT;
        }
        // ③ 生日类（先于地址/证件判定，"出生日期"含"日期"不应误入其他策略）
        if (containsAny(text, BIRTH_KEYWORDS)) {
            return Strategy.BIRTH_BAND;
        }
        // ④ 字段名关键词
        if (containsAny(text, DOC_KEYWORDS)) {
            return Strategy.DOC;
        }
        if (containsAny(text, CONTACT_KEYWORDS)) {
            return Strategy.CONTACT;
        }
        if (containsAny(text, IM_KEYWORDS)) {
            return Strategy.CONTACT;
        }
        if (containsAny(text, EMAIL_KEYWORDS)) {
            return Strategy.EMAIL;
        }
        if (containsAny(text, ZIP_KEYWORDS)) {
            return Strategy.ZIP;
        }
        if (containsAny(text, BANK_KEYWORDS)) {
            return Strategy.BANK;
        }
        if (containsAny(text, ADDRESS_KEYWORDS)) {
            return Strategy.ADDRESS;
        }
        // ⑤ 内容兜底（先过免检白名单，避免把编号/单号误判成隐私）
        if (StrUtil.isNotBlank(value) && !containsAny(text, CONTENT_FREE_KEYWORDS)) {
            if (MOBILE.matcher(value).matches()) {
                return Strategy.CONTACT;
            }
            if (ID_CARD.matcher(value).matches()) {
                return Strategy.DOC;
            }
            if (EMAIL.matcher(value).matches()) {
                return Strategy.EMAIL;
            }
            if (BANK_CARD.matcher(value).matches()) {
                return Strategy.BANK;
            }
        }
        return Strategy.NONE;
    }

    /**
     * 按策略处理单个值（幂等：已脱敏的形状原样返回；解析失败 → 「已隐藏」，绝不保留原值片段）。
     */
    public static String apply(Strategy strategy, String value) {
        if (strategy == null || strategy == Strategy.NONE || StrUtil.isBlank(value)) {
            return value;
        }
        // 幂等保护：已隐藏、已带掩码星号、或已是**派生形状**（年龄段）的值不再处理
        // —— 防止同一字段在多个池/多页重复处理时把形状二次破坏（曾出现 1岁~30岁 → 1岁~3**）
        if (HIDDEN.equals(value) || value.indexOf('*') >= 0 || AGE_BAND.matcher(value.trim()).matches()) {
            return value;
        }
        switch (strategy) {
            case HIDE:
                return HIDDEN;
            case DOC:
            case BANK:
                return keepEdge(value, 4, 4);
            case CONTACT:
                // 微信号/QQ 可能是字母数字串：长度足够时同样保留首尾，短值退化为隐藏
                return value.length() >= 6 ? keepEdge(value, 3, 2) : HIDDEN;
            case EMAIL:
                return maskEmail(value);
            case ADDRESS:
                return maskAddress(value);
            case ZIP:
                return value.length() >= 4 ? keepEdge(value, 2, 0) : HIDDEN;
            case BIRTH_BAND:
                return ageBand(value);
            default:
                return value;
        }
    }

    /**
     * 一步处理（策略判定 + 应用）；调用方拿到的是**字段级**结果，建议同字段所有答案项复用同一策略。
     */
    public static String mask(String fieldProperty, String fieldName, String paramType, String value) {
        return apply(strategyOf(fieldProperty, fieldName, paramType, value), value);
    }

    /** 是否为"已处理"（供调用方收集 maskedFields） */
    public static boolean isMaskedStrategy(Strategy strategy) {
        return strategy != null && strategy != Strategy.NONE;
    }

    // ==================== 私有规则 ====================

    /** 固定形状：前 head 位 + 固定 4 个星号 + 后 tail 位（与长度无关，长度不足则整值隐藏） */
    private static String keepEdge(String value, int head, int tail) {
        if (value.length() <= head + tail) {
            return HIDDEN;
        }
        return value.substring(0, head) + "****"
                + (tail > 0 ? value.substring(value.length() - tail) : "");
    }

    /** 邮箱：首字符 + ***@域名；无法识别域名时整值隐藏 */
    private static String maskEmail(String value) {
        int at = value.indexOf('@');
        if (at <= 0) {
            return HIDDEN;
        }
        return value.substring(0, 1) + "***" + value.substring(at);
    }

    /**
     * 地址：**按行政区层级截断到区/县级**（省→市→区/县逐级匹配），匹配不到再退回"前 8 字"；
     * 中文地址没有分隔符，按分隔符切分会原样返回（实测缺陷）。
     */
    private static String maskAddress(String value) {
        String compact = value.trim();
        java.util.regex.Matcher matcher = ADDRESS_PREFIX.matcher(compact);
        if (matcher.find()) {
            String prefix = matcher.group();
            // 至少要截掉后面那部分，否则等于没脱敏
            if (StrUtil.isNotBlank(prefix) && prefix.length() >= 2 && prefix.length() < compact.length()) {
                return prefix + "***";
            }
        }
        if (compact.length() <= 8) {
            return HIDDEN;
        }
        return compact.substring(0, 8) + "***";
    }

    /** 生日 → 年龄段（沿用 StatRange.userAgeRanges，unit=岁）；解析失败整值隐藏（**不保留年份**） */
    private static String ageBand(String value) {
        Integer age = ageOf(value);
        if (age == null) {
            return HIDDEN;
        }
        List<StatRange> ranges = StatRange.userAgeRanges();
        for (StatRange range : ranges) {
            if (range.isInRange(age)) {
                return range.getRangeName("岁");
            }
        }
        // 既有桶的最小下界是 1（第一桶 1~30），不足 1 岁（今年出生等）会落不进任何桶 ——
        // 这里归入第一桶而不是整条隐藏（比既有 ageStat 的"丢弃"更完整，属对外出口的刻意从严例外）
        StatRange first = ranges.get(0);
        if (age < first.getLowerBound()) {
            return first.getRangeName("岁");
        }
        return age > 0 ? age + "岁" : HIDDEN;
    }

    /** 用 hutool 宽松解析日期（支持 yyyy-MM-dd / yyyy/M/d / yyyy.M.d / yyyy年M月d日 / 带时间后缀） */
    private static Integer ageOf(String value) {
        if (StrUtil.isBlank(value)) {
            return null;
        }
        try {
            java.util.Date date = cn.hutool.core.date.DateUtil.parse(value.trim());
            if (date == null) {
                return null;
            }
            LocalDate birth = java.time.Instant.ofEpochMilli(date.getTime())
                    .atZone(ZoneId.systemDefault()).toLocalDate();
            return Period.between(birth, LocalDate.now(ZoneId.systemDefault())).getYears();
        } catch (Exception e) {
            return null;
        }
    }

    private static boolean containsAny(String text, List<String> keywords) {
        for (String keyword : keywords) {
            if (text.contains(keyword.toLowerCase())) {
                return true;
            }
        }
        return false;
    }

    private static boolean equalsAny(String value, String... candidates) {
        for (String candidate : candidates) {
            if (candidate != null && candidate.equals(value)) {
                return true;
            }
        }
        return false;
    }
}
