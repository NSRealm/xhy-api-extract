package com.shy.common.dto;

import java.util.Map;

/**
 * @author lxl
 * @Description
 * @createTime 2025年05月16日 18:12:00
 */
public class ImportExpertJson {
    private Integer shId;
    private Map<String, Object> formAnswerJson;

    public ImportExpertJson() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Map<String, Object> getFormAnswerJson() {
        return this.formAnswerJson;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setFormAnswerJson(final Map<String, Object> formAnswerJson) {
        this.formAnswerJson = formAnswerJson;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ImportExpertJson)) return false;
        final ImportExpertJson other = (ImportExpertJson) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$formAnswerJson = this.getFormAnswerJson();
        final Object other$formAnswerJson = other.getFormAnswerJson();
        if (this$formAnswerJson == null ? other$formAnswerJson != null : !this$formAnswerJson.equals(other$formAnswerJson)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ImportExpertJson;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $formAnswerJson = this.getFormAnswerJson();
        result = result * PRIME + ($formAnswerJson == null ? 43 : $formAnswerJson.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ImportExpertJson(shId=" + this.getShId() + ", formAnswerJson=" + this.getFormAnswerJson() + ")";
    }
}
