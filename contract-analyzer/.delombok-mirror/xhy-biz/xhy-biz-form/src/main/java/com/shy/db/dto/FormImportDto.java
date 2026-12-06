package com.shy.db.dto;

import com.alibaba.excel.annotation.ExcelProperty;

/**
 * @author lxl
 * @Description
 * @createTime 2023年09月19日 11:30:00
 */
public class FormImportDto {
    @ExcelProperty("字段名称")
    private String name;
    @ExcelProperty("字段类型")
    private String paramType;
    @ExcelProperty("是否显示")
    private String onshow;
    @ExcelProperty("是否必填")
    private String required;
    @ExcelProperty("提示说明")
    private String tipMsg;
    @ExcelProperty("选项")
    private String options;
    @ExcelProperty("文件大小限制")
    private Double fileSize;
    @ExcelProperty("文件数量限制")
    private Integer fileNum;
    @ExcelProperty("文件允许压缩")
    private String allowZip;
    @ExcelProperty("文字最小长度")
    private Double minLimitLength;
    @ExcelProperty("文字最大长度")
    private Double maxLimitLength;

    public FormImportDto() {
    }

    public String getName() {
        return this.name;
    }

    public String getParamType() {
        return this.paramType;
    }

    public String getOnshow() {
        return this.onshow;
    }

    public String getRequired() {
        return this.required;
    }

    public String getTipMsg() {
        return this.tipMsg;
    }

    public String getOptions() {
        return this.options;
    }

    public Double getFileSize() {
        return this.fileSize;
    }

    public Integer getFileNum() {
        return this.fileNum;
    }

    public String getAllowZip() {
        return this.allowZip;
    }

    public Double getMinLimitLength() {
        return this.minLimitLength;
    }

    public Double getMaxLimitLength() {
        return this.maxLimitLength;
    }

    public void setName(final String name) {
        this.name = name;
    }

    public void setParamType(final String paramType) {
        this.paramType = paramType;
    }

    public void setOnshow(final String onshow) {
        this.onshow = onshow;
    }

    public void setRequired(final String required) {
        this.required = required;
    }

    public void setTipMsg(final String tipMsg) {
        this.tipMsg = tipMsg;
    }

    public void setOptions(final String options) {
        this.options = options;
    }

    public void setFileSize(final Double fileSize) {
        this.fileSize = fileSize;
    }

    public void setFileNum(final Integer fileNum) {
        this.fileNum = fileNum;
    }

    public void setAllowZip(final String allowZip) {
        this.allowZip = allowZip;
    }

    public void setMinLimitLength(final Double minLimitLength) {
        this.minLimitLength = minLimitLength;
    }

    public void setMaxLimitLength(final Double maxLimitLength) {
        this.maxLimitLength = maxLimitLength;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof FormImportDto)) return false;
        final FormImportDto other = (FormImportDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$fileSize = this.getFileSize();
        final Object other$fileSize = other.getFileSize();
        if (this$fileSize == null ? other$fileSize != null : !this$fileSize.equals(other$fileSize)) return false;
        final Object this$fileNum = this.getFileNum();
        final Object other$fileNum = other.getFileNum();
        if (this$fileNum == null ? other$fileNum != null : !this$fileNum.equals(other$fileNum)) return false;
        final Object this$minLimitLength = this.getMinLimitLength();
        final Object other$minLimitLength = other.getMinLimitLength();
        if (this$minLimitLength == null ? other$minLimitLength != null : !this$minLimitLength.equals(other$minLimitLength)) return false;
        final Object this$maxLimitLength = this.getMaxLimitLength();
        final Object other$maxLimitLength = other.getMaxLimitLength();
        if (this$maxLimitLength == null ? other$maxLimitLength != null : !this$maxLimitLength.equals(other$maxLimitLength)) return false;
        final Object this$name = this.getName();
        final Object other$name = other.getName();
        if (this$name == null ? other$name != null : !this$name.equals(other$name)) return false;
        final Object this$paramType = this.getParamType();
        final Object other$paramType = other.getParamType();
        if (this$paramType == null ? other$paramType != null : !this$paramType.equals(other$paramType)) return false;
        final Object this$onshow = this.getOnshow();
        final Object other$onshow = other.getOnshow();
        if (this$onshow == null ? other$onshow != null : !this$onshow.equals(other$onshow)) return false;
        final Object this$required = this.getRequired();
        final Object other$required = other.getRequired();
        if (this$required == null ? other$required != null : !this$required.equals(other$required)) return false;
        final Object this$tipMsg = this.getTipMsg();
        final Object other$tipMsg = other.getTipMsg();
        if (this$tipMsg == null ? other$tipMsg != null : !this$tipMsg.equals(other$tipMsg)) return false;
        final Object this$options = this.getOptions();
        final Object other$options = other.getOptions();
        if (this$options == null ? other$options != null : !this$options.equals(other$options)) return false;
        final Object this$allowZip = this.getAllowZip();
        final Object other$allowZip = other.getAllowZip();
        if (this$allowZip == null ? other$allowZip != null : !this$allowZip.equals(other$allowZip)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof FormImportDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $fileSize = this.getFileSize();
        result = result * PRIME + ($fileSize == null ? 43 : $fileSize.hashCode());
        final Object $fileNum = this.getFileNum();
        result = result * PRIME + ($fileNum == null ? 43 : $fileNum.hashCode());
        final Object $minLimitLength = this.getMinLimitLength();
        result = result * PRIME + ($minLimitLength == null ? 43 : $minLimitLength.hashCode());
        final Object $maxLimitLength = this.getMaxLimitLength();
        result = result * PRIME + ($maxLimitLength == null ? 43 : $maxLimitLength.hashCode());
        final Object $name = this.getName();
        result = result * PRIME + ($name == null ? 43 : $name.hashCode());
        final Object $paramType = this.getParamType();
        result = result * PRIME + ($paramType == null ? 43 : $paramType.hashCode());
        final Object $onshow = this.getOnshow();
        result = result * PRIME + ($onshow == null ? 43 : $onshow.hashCode());
        final Object $required = this.getRequired();
        result = result * PRIME + ($required == null ? 43 : $required.hashCode());
        final Object $tipMsg = this.getTipMsg();
        result = result * PRIME + ($tipMsg == null ? 43 : $tipMsg.hashCode());
        final Object $options = this.getOptions();
        result = result * PRIME + ($options == null ? 43 : $options.hashCode());
        final Object $allowZip = this.getAllowZip();
        result = result * PRIME + ($allowZip == null ? 43 : $allowZip.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "FormImportDto(name=" + this.getName() + ", paramType=" + this.getParamType() + ", onshow=" + this.getOnshow() + ", required=" + this.getRequired() + ", tipMsg=" + this.getTipMsg() + ", options=" + this.getOptions() + ", fileSize=" + this.getFileSize() + ", fileNum=" + this.getFileNum() + ", allowZip=" + this.getAllowZip() + ", minLimitLength=" + this.getMinLimitLength() + ", maxLimitLength=" + this.getMaxLimitLength() + ")";
    }
}
