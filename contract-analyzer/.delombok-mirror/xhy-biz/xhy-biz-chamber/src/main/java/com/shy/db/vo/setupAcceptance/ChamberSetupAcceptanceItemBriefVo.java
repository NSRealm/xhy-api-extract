package com.shy.db.vo.setupAcceptance;

import java.util.Map;

public class ChamberSetupAcceptanceItemBriefVo {
    private String itemCode;
    private String itemName;
    private String categoryName;
    private String status;
    private String message;
    private Map<String, Object> detail;

    public ChamberSetupAcceptanceItemBriefVo() {
    }

    public String getItemCode() {
        return this.itemCode;
    }

    public String getItemName() {
        return this.itemName;
    }

    public String getCategoryName() {
        return this.categoryName;
    }

    public String getStatus() {
        return this.status;
    }

    public String getMessage() {
        return this.message;
    }

    public Map<String, Object> getDetail() {
        return this.detail;
    }

    public void setItemCode(final String itemCode) {
        this.itemCode = itemCode;
    }

    public void setItemName(final String itemName) {
        this.itemName = itemName;
    }

    public void setCategoryName(final String categoryName) {
        this.categoryName = categoryName;
    }

    public void setStatus(final String status) {
        this.status = status;
    }

    public void setMessage(final String message) {
        this.message = message;
    }

    public void setDetail(final Map<String, Object> detail) {
        this.detail = detail;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ChamberSetupAcceptanceItemBriefVo)) return false;
        final ChamberSetupAcceptanceItemBriefVo other = (ChamberSetupAcceptanceItemBriefVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$itemCode = this.getItemCode();
        final Object other$itemCode = other.getItemCode();
        if (this$itemCode == null ? other$itemCode != null : !this$itemCode.equals(other$itemCode)) return false;
        final Object this$itemName = this.getItemName();
        final Object other$itemName = other.getItemName();
        if (this$itemName == null ? other$itemName != null : !this$itemName.equals(other$itemName)) return false;
        final Object this$categoryName = this.getCategoryName();
        final Object other$categoryName = other.getCategoryName();
        if (this$categoryName == null ? other$categoryName != null : !this$categoryName.equals(other$categoryName)) return false;
        final Object this$status = this.getStatus();
        final Object other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
        final Object this$message = this.getMessage();
        final Object other$message = other.getMessage();
        if (this$message == null ? other$message != null : !this$message.equals(other$message)) return false;
        final Object this$detail = this.getDetail();
        final Object other$detail = other.getDetail();
        if (this$detail == null ? other$detail != null : !this$detail.equals(other$detail)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ChamberSetupAcceptanceItemBriefVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $itemCode = this.getItemCode();
        result = result * PRIME + ($itemCode == null ? 43 : $itemCode.hashCode());
        final Object $itemName = this.getItemName();
        result = result * PRIME + ($itemName == null ? 43 : $itemName.hashCode());
        final Object $categoryName = this.getCategoryName();
        result = result * PRIME + ($categoryName == null ? 43 : $categoryName.hashCode());
        final Object $status = this.getStatus();
        result = result * PRIME + ($status == null ? 43 : $status.hashCode());
        final Object $message = this.getMessage();
        result = result * PRIME + ($message == null ? 43 : $message.hashCode());
        final Object $detail = this.getDetail();
        result = result * PRIME + ($detail == null ? 43 : $detail.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ChamberSetupAcceptanceItemBriefVo(itemCode=" + this.getItemCode() + ", itemName=" + this.getItemName() + ", categoryName=" + this.getCategoryName() + ", status=" + this.getStatus() + ", message=" + this.getMessage() + ", detail=" + this.getDetail() + ")";
    }
}
