package com.shy.db.pay.util;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.util.AssertUtils;
import com.shy.db.entity.XhyFormAnswer;
import com.shy.db.entity.ZpInvoiceRecord;
import com.shy.db.entity.ZpPayInvoiceSetting;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 开票项目名称：库字段 invoice_name 用英文逗号分隔多个选项。
 */
public final class InvoiceNameUtils {

    private static final String GOODS_NAME_FIELD = "goodsName";

    private InvoiceNameUtils() {
    }

    public static List<String> splitInvoiceNames(String invoiceName) {
        if (StringUtils.isBlank(invoiceName)) {
            return Collections.emptyList();
        }
        return Arrays.stream(invoiceName.split(","))
                .map(String::trim)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
    }

    public static String normalizeInvoiceName(String invoiceName) {
        List<String> names = splitInvoiceNames(invoiceName);
        return names.isEmpty() ? "" : String.join(",", names);
    }

    /**
     * 模板快照里的开票名称可能是数组（tags）或字符串。先拼成逗号串再走去空去重，避免套用活动时类型对不上丢掉。
     */
    public static String normalizeInvoiceName(Object value) {
        if (value == null) {
            return "";
        }
        if (value instanceof Collection) {
            List<String> names = new ArrayList<>();
            for (Object item : (Collection<?>) value) {
                if (item == null) {
                    continue;
                }
                String name = String.valueOf(item).trim();
                if (!name.isEmpty()) {
                    names.add(name);
                }
            }
            return normalizeInvoiceName(String.join(",", names));
        }
        return normalizeInvoiceName(String.valueOf(value));
    }

    /**
     * C 端返回：invoiceName 取第一个（兼容老小程序），invoiceNameList 带完整选项。
     */
    public static void fillClientInvoiceNames(ZpPayInvoiceSetting setting) {
        if (setting == null) {
            return;
        }
        List<String> names = splitInvoiceNames(setting.getInvoiceName());
        setting.setInvoiceNameList(names);
        setting.setInvoiceName(names.isEmpty() ? setting.getInvoiceName() : names.get(0));
    }

    /**
     * 将配置的开票项目名称落到发票记录。
     * 仅一项：直接使用；多项：优先用用户选择，未传则取第一项兼容老小程序。
     */
    public static void applyInvoiceNameToRecord(ZpInvoiceRecord record, ZpPayInvoiceSetting setting) {
        if (record == null || setting == null || StringUtils.isBlank(setting.getInvoiceName())) {
            return;
        }
        List<String> names = splitInvoiceNames(setting.getInvoiceName());
        if (names.isEmpty()) {
            return;
        }
        String selected = extractGoodsName(record.getInvoiceHeaderAnswer());
        String goodsName = names.get(0);
        if (names.size() > 1 && StringUtils.isNotBlank(selected)) {
            AssertUtils.error(!names.contains(selected), "开票项目名称不正确");
            goodsName = selected;
        }
        record.setGoodsName(goodsName);
        removeGoodsNameAnswer(record.getInvoiceHeaderAnswer());
    }

    private static String extractGoodsName(XhyFormAnswer headerAnswer) {
        if (headerAnswer == null || headerAnswer.getAnswers() == null) {
            return "";
        }
        return headerAnswer.getAnswers().stream()
                .filter(e -> GOODS_NAME_FIELD.equals(e.getFieldProperty()))
                .map(FormFieldBo::getAnswer)
                .filter(StringUtils::isNotBlank)
                .findFirst()
                .orElse("");
    }

    private static void removeGoodsNameAnswer(XhyFormAnswer headerAnswer) {
        if (headerAnswer == null || headerAnswer.getAnswers() == null) {
            return;
        }
        headerAnswer.getAnswers().removeIf(e -> GOODS_NAME_FIELD.equals(e.getFieldProperty()));
    }
}
