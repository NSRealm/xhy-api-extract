package com.shy.common.util;

import cn.hutool.core.util.DesensitizedUtil;
import com.shy.common.enums.StaticFieldPool;
import org.apache.commons.lang3.StringUtils;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/9/10
 */
public class MobileCoverUtil {

    public static String cover(String mobile) {
//        CharSequence hide = PhoneUtil.hideBetween(mobile);
//        return hide == null ? null : hide.toString();
        return mobile;
    }

    public static String coverMobile(String mobile) {
        return DesensitizedUtil.mobilePhone(mobile);
    }

    /**
     * 座机/单位电话/传真脱敏（**长度无关**：保留前 3 位 + 后 2 位）。
     * 为什么单独一个方法：{@link #coverMobile} 只按 11 位手机号处理，座机（如 02158881234）会原样返回 ——
     * 这正是"手机号已打码、单位电话没打码"的漏点（2026-09-30 实测）。
     */
    public static String coverPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return phone;
        }
        String value = phone.trim();
        if (value.length() <= 5) {
            return value.replaceAll(".", "*");
        }
        return value.substring(0, 3) + "****" + value.substring(value.length() - 2);
    }


    public static String coverIdCard(String idCard) {
        return DesensitizedUtil.idCardNum(idCard, 3, 4);
    }

    /**
     * 邮箱脱敏
     *
     * @param email 邮箱地址
     * @return 脱敏后的邮箱地址
     */
    public static String coverEmail(String email) {
        return DesensitizedUtil.email(email);
    }

    public static String coverByProperty(String property, String value) {
        if (StaticFieldPool.USERNAME.getFieldProperty().equals(property)) {
            return DesensitizedUtil.chineseName(value);
        }
        if (StaticFieldPool.ID_CARD.getFieldProperty().equals(property)) {
            return coverIdCard(value);
        }
        if (StaticFieldPool.EMAIL.getFieldProperty().equals(property)) {
            return coverEmail(value);
        }
        // 座机/单位电话/传真：用长度无关的掩码（手机号仍走 coverMobile，保持既有形状不变）
        if (StaticFieldPool.TELEPHONE.getFieldProperty().equals(property)
                || StaticFieldPool.COMPANY_PHONE.getFieldProperty().equals(property)
                || StaticFieldPool.FAX.getFieldProperty().equals(property)) {
            return coverPhone(value);
        }
        return coverMobile(value);
    }

    /**
     * 通用文本脱敏：用于证书编号这类没有固定属性口径的字段。
     * 短值整体打星，长值保留首尾各 3 位，避免把可枚举的编号完整暴露在公开页面。
     */
    public static String coverText(String value) {
        if (StringUtils.isBlank(value)) {
            return value;
        }
        String trimmed = value.trim();
        if (trimmed.length() <= 6) {
            return trimmed.replaceAll(".", "*");
        }
        return trimmed.substring(0, 3) + "****" + trimmed.substring(trimmed.length() - 3);
    }

    /**
     * 按字段属性选脱敏口径：姓名/手机/证件号/邮箱/电话走既有规则，其余（证书编号等）走通用文本脱敏。
     * 不能直接用 {@link #coverByProperty}：它的兜底是手机号规则，对非手机号的长文本等于没打码。
     */
    public static String coverByPropertyOrText(String property, String value) {
        String prop = StringUtils.defaultString(property);
        if (StaticFieldPool.CORP_ID_CARD.getFieldProperty().equals(prop)) {
            return coverIdCard(value);
        }
        if (StaticFieldPool.USERNAME.getFieldProperty().equals(prop)
                || StaticFieldPool.ID_CARD.getFieldProperty().equals(prop)
                || StaticFieldPool.EMAIL.getFieldProperty().equals(prop)
                || StaticFieldPool.TELEPHONE.getFieldProperty().equals(prop)
                || StaticFieldPool.COMPANY_PHONE.getFieldProperty().equals(prop)
                || StaticFieldPool.FAX.getFieldProperty().equals(prop)
                || StaticFieldPool.MOBILE.getFieldProperty().equals(prop)
                || StaticFieldPool.CORP_MOBILE.getFieldProperty().equals(prop)
                || StaticFieldPool.REFERENCE_MOBILE.getFieldProperty().equals(prop)) {
            return coverByProperty(prop, value);
        }
        return coverText(value);
    }


}
