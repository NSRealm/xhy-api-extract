package com.shy.db.vo;

import com.shy.db.entity.XhyFormField;
import com.shy.db.entity.XhyFormStat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * 表单统计响应vo
 * @author ：ZhaoYuhao
 * @date   ：2025/7/3 16:19
 */
public class FormStatRespVo implements Serializable {
    @Schema(description = "表单统计配置")
    private XhyFormStat formStat;
    @Schema(description = "统计数据")
    private List<Map<String, Object>> statList;
    @Schema(description = "字段信息")
    private List<XhyFormField> fields;

    public XhyFormStat getFormStat() {
        return this.formStat;
    }

    public List<Map<String, Object>> getStatList() {
        return this.statList;
    }

    public List<XhyFormField> getFields() {
        return this.fields;
    }

    public void setFormStat(final XhyFormStat formStat) {
        this.formStat = formStat;
    }

    public void setStatList(final List<Map<String, Object>> statList) {
        this.statList = statList;
    }

    public void setFields(final List<XhyFormField> fields) {
        this.fields = fields;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof FormStatRespVo)) return false;
        final FormStatRespVo other = (FormStatRespVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$formStat = this.getFormStat();
        final Object other$formStat = other.getFormStat();
        if (this$formStat == null ? other$formStat != null : !this$formStat.equals(other$formStat)) return false;
        final Object this$statList = this.getStatList();
        final Object other$statList = other.getStatList();
        if (this$statList == null ? other$statList != null : !this$statList.equals(other$statList)) return false;
        final Object this$fields = this.getFields();
        final Object other$fields = other.getFields();
        if (this$fields == null ? other$fields != null : !this$fields.equals(other$fields)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof FormStatRespVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $formStat = this.getFormStat();
        result = result * PRIME + ($formStat == null ? 43 : $formStat.hashCode());
        final Object $statList = this.getStatList();
        result = result * PRIME + ($statList == null ? 43 : $statList.hashCode());
        final Object $fields = this.getFields();
        result = result * PRIME + ($fields == null ? 43 : $fields.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "FormStatRespVo(formStat=" + this.getFormStat() + ", statList=" + this.getStatList() + ", fields=" + this.getFields() + ")";
    }

    public FormStatRespVo() {
    }

    public FormStatRespVo(final XhyFormStat formStat, final List<Map<String, Object>> statList, final List<XhyFormField> fields) {
        this.formStat = formStat;
        this.statList = statList;
        this.fields = fields;
    }
}
