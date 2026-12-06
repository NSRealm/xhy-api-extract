package com.shy.common.export.excel.exp;

import com.shy.common.bo.PageFieldBo;
import java.util.List;

/**
 * 静态导出数据，即导出的表头是固定的
 * @author lxl
 */
public class FixedSheetData {
    private List<?> data;
    private String sheetName;
    private Class<?> clazz;
    private List<List<String>> headers;
    private List<PageFieldBo> fields;

    public FixedSheetData() {
    }

    public List<?> getData() {
        return this.data;
    }

    public String getSheetName() {
        return this.sheetName;
    }

    public Class<?> getClazz() {
        return this.clazz;
    }

    public List<List<String>> getHeaders() {
        return this.headers;
    }

    public List<PageFieldBo> getFields() {
        return this.fields;
    }

    public void setData(final List<?> data) {
        this.data = data;
    }

    public void setSheetName(final String sheetName) {
        this.sheetName = sheetName;
    }

    public void setClazz(final Class<?> clazz) {
        this.clazz = clazz;
    }

    public void setHeaders(final List<List<String>> headers) {
        this.headers = headers;
    }

    public void setFields(final List<PageFieldBo> fields) {
        this.fields = fields;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof FixedSheetData)) return false;
        final FixedSheetData other = (FixedSheetData) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$data = this.getData();
        final Object other$data = other.getData();
        if (this$data == null ? other$data != null : !this$data.equals(other$data)) return false;
        final Object this$sheetName = this.getSheetName();
        final Object other$sheetName = other.getSheetName();
        if (this$sheetName == null ? other$sheetName != null : !this$sheetName.equals(other$sheetName)) return false;
        final Object this$clazz = this.getClazz();
        final Object other$clazz = other.getClazz();
        if (this$clazz == null ? other$clazz != null : !this$clazz.equals(other$clazz)) return false;
        final Object this$headers = this.getHeaders();
        final Object other$headers = other.getHeaders();
        if (this$headers == null ? other$headers != null : !this$headers.equals(other$headers)) return false;
        final Object this$fields = this.getFields();
        final Object other$fields = other.getFields();
        if (this$fields == null ? other$fields != null : !this$fields.equals(other$fields)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof FixedSheetData;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $data = this.getData();
        result = result * PRIME + ($data == null ? 43 : $data.hashCode());
        final Object $sheetName = this.getSheetName();
        result = result * PRIME + ($sheetName == null ? 43 : $sheetName.hashCode());
        final Object $clazz = this.getClazz();
        result = result * PRIME + ($clazz == null ? 43 : $clazz.hashCode());
        final Object $headers = this.getHeaders();
        result = result * PRIME + ($headers == null ? 43 : $headers.hashCode());
        final Object $fields = this.getFields();
        result = result * PRIME + ($fields == null ? 43 : $fields.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "FixedSheetData(data=" + this.getData() + ", sheetName=" + this.getSheetName() + ", clazz=" + this.getClazz() + ", headers=" + this.getHeaders() + ", fields=" + this.getFields() + ")";
    }
}
