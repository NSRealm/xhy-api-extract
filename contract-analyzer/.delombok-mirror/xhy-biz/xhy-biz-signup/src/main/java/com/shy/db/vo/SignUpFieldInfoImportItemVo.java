package com.shy.db.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;

/**
 * 报名信息导入-单字段变更明细（预检与导入结果共用）。
 *
 * @author lxl
 */
@Schema(description = "报名信息导入-字段变更明细")
public class SignUpFieldInfoImportItemVo implements Serializable {
    /**
     * 字段 id（内部写库用，不返回前端）
     */
    @JsonIgnore
    private Long fieldId;
    /**
     * 原答案所在表单页 id（内部写库用，保证批量更新命中同一条答案记录）
     */
    @JsonIgnore
    private Long pageId;
    /**
     * 原答案页内下标（内部写库用）
     */
    @JsonIgnore
    private Integer idx;
    @Schema(description = "字段名")
    private String fieldName;
    @Schema(description = "原值（多选项用逗号分隔）")
    private String oldValue;
    @Schema(description = "本次导入的新值")
    private String newValue;
    @Schema(description = "是否发生值变化（true 表示会写入/已写入）")
    private Boolean changed;
    @Schema(description = "是否因「已有值且未勾选覆盖」被跳过")
    private Boolean skipped;
    private static final long serialVersionUID = 1L;

    public SignUpFieldInfoImportItemVo() {
    }

    /**
     * 字段 id（内部写库用，不返回前端）
     */
    public Long getFieldId() {
        return this.fieldId;
    }

    /**
     * 原答案所在表单页 id（内部写库用，保证批量更新命中同一条答案记录）
     */
    public Long getPageId() {
        return this.pageId;
    }

    /**
     * 原答案页内下标（内部写库用）
     */
    public Integer getIdx() {
        return this.idx;
    }

    public String getFieldName() {
        return this.fieldName;
    }

    public String getOldValue() {
        return this.oldValue;
    }

    public String getNewValue() {
        return this.newValue;
    }

    public Boolean getChanged() {
        return this.changed;
    }

    public Boolean getSkipped() {
        return this.skipped;
    }

    /**
     * 字段 id（内部写库用，不返回前端）
     */
    @JsonIgnore
    public void setFieldId(final Long fieldId) {
        this.fieldId = fieldId;
    }

    /**
     * 原答案所在表单页 id（内部写库用，保证批量更新命中同一条答案记录）
     */
    @JsonIgnore
    public void setPageId(final Long pageId) {
        this.pageId = pageId;
    }

    /**
     * 原答案页内下标（内部写库用）
     */
    @JsonIgnore
    public void setIdx(final Integer idx) {
        this.idx = idx;
    }

    public void setFieldName(final String fieldName) {
        this.fieldName = fieldName;
    }

    public void setOldValue(final String oldValue) {
        this.oldValue = oldValue;
    }

    public void setNewValue(final String newValue) {
        this.newValue = newValue;
    }

    public void setChanged(final Boolean changed) {
        this.changed = changed;
    }

    public void setSkipped(final Boolean skipped) {
        this.skipped = skipped;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SignUpFieldInfoImportItemVo)) return false;
        final SignUpFieldInfoImportItemVo other = (SignUpFieldInfoImportItemVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$fieldId = this.getFieldId();
        final Object other$fieldId = other.getFieldId();
        if (this$fieldId == null ? other$fieldId != null : !this$fieldId.equals(other$fieldId)) return false;
        final Object this$pageId = this.getPageId();
        final Object other$pageId = other.getPageId();
        if (this$pageId == null ? other$pageId != null : !this$pageId.equals(other$pageId)) return false;
        final Object this$idx = this.getIdx();
        final Object other$idx = other.getIdx();
        if (this$idx == null ? other$idx != null : !this$idx.equals(other$idx)) return false;
        final Object this$changed = this.getChanged();
        final Object other$changed = other.getChanged();
        if (this$changed == null ? other$changed != null : !this$changed.equals(other$changed)) return false;
        final Object this$skipped = this.getSkipped();
        final Object other$skipped = other.getSkipped();
        if (this$skipped == null ? other$skipped != null : !this$skipped.equals(other$skipped)) return false;
        final Object this$fieldName = this.getFieldName();
        final Object other$fieldName = other.getFieldName();
        if (this$fieldName == null ? other$fieldName != null : !this$fieldName.equals(other$fieldName)) return false;
        final Object this$oldValue = this.getOldValue();
        final Object other$oldValue = other.getOldValue();
        if (this$oldValue == null ? other$oldValue != null : !this$oldValue.equals(other$oldValue)) return false;
        final Object this$newValue = this.getNewValue();
        final Object other$newValue = other.getNewValue();
        if (this$newValue == null ? other$newValue != null : !this$newValue.equals(other$newValue)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SignUpFieldInfoImportItemVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $fieldId = this.getFieldId();
        result = result * PRIME + ($fieldId == null ? 43 : $fieldId.hashCode());
        final Object $pageId = this.getPageId();
        result = result * PRIME + ($pageId == null ? 43 : $pageId.hashCode());
        final Object $idx = this.getIdx();
        result = result * PRIME + ($idx == null ? 43 : $idx.hashCode());
        final Object $changed = this.getChanged();
        result = result * PRIME + ($changed == null ? 43 : $changed.hashCode());
        final Object $skipped = this.getSkipped();
        result = result * PRIME + ($skipped == null ? 43 : $skipped.hashCode());
        final Object $fieldName = this.getFieldName();
        result = result * PRIME + ($fieldName == null ? 43 : $fieldName.hashCode());
        final Object $oldValue = this.getOldValue();
        result = result * PRIME + ($oldValue == null ? 43 : $oldValue.hashCode());
        final Object $newValue = this.getNewValue();
        result = result * PRIME + ($newValue == null ? 43 : $newValue.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SignUpFieldInfoImportItemVo(fieldId=" + this.getFieldId() + ", pageId=" + this.getPageId() + ", idx=" + this.getIdx() + ", fieldName=" + this.getFieldName() + ", oldValue=" + this.getOldValue() + ", newValue=" + this.getNewValue() + ", changed=" + this.getChanged() + ", skipped=" + this.getSkipped() + ")";
    }
}
