package com.shy.db.enums;

/**
 * @author lxl
 * @date 2022/3/24
 * @desc
 */
public enum InvoiceStatusEnum {
    RED_PUNCH_ING(-4, "冲红中"), RED_PUNCH(-3, "已冲红"), FAIL(-2, "开票失败"), NO_NEED(-1, "无需开票"), TODO(0, "待开票"), FINISHED(1, "已开发票"), INVOICING(2, "开票中");
    private final int invoiceStatus;
    private final String name;

    InvoiceStatusEnum(int invoiceStatus, String name) {
        this.invoiceStatus = invoiceStatus;
        this.name = name;
    }

    /**
     * 按票况码取中文描述。
     * <p>
     * **形参用 {@code Integer} 而非 {@code int}**：第三方（数电/税务）在开票失败等场景可能只回失败原因、
     * **不回票况码**，此时业务侧拿到的是 null。若形参是原始类型 int，传 null 会在**调用点**触发自动拆箱
     * NullPointerException（线上实测：{@code PayNotifyServiceImpl:1301}「确认开票」失败分支必现）。
     * 这里显式判定 null，返回"未知状态"，避免把空状态误描述成"无需开票"，也避免调用方被拆箱打挂。
     */
    public static String getDescByStatus(Integer status) {
        if (status == null) {
            // 状态缺失（第三方未返回票况码）：给中性文案，不能沿用下面的 NO_NEED 兜底（那会误导成"无需开票"）
            return "未知状态";
        }
        for (InvoiceStatusEnum value : values()) {
            if (value.invoiceStatus == status) {
                return value.name;
            }
        }
        return NO_NEED.name;
    }

    public int getInvoiceStatus() {
        return this.invoiceStatus;
    }

    public String getName() {
        return this.name;
    }
}
