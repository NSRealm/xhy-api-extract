package com.shy.common.entity;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * @author lxl
 * @Description 表单参数限制
 * @createTime 2023年04月28日 09:25:00
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class FormParamLimit {
    public FormParamLimit(Integer dataSourceType) {
        this.dataSourceType = dataSourceType;
    }

    /**
     * 图片上传字段水印配置
     */
    private Boolean openWatermark;
    private String watermark;
    private String watermarkType;
    /**
     * 文件上传格式
     */
    private String alloweUploadFileType;
    /**
     * 文件大小 图片 10-50M 文件 50-200M 视频 200-1000M
     */
    private Double fileSize;
    /**
     * 文件大小 图片 10-50M 文件 50-200M 视频 200-1000M
     */
    private Double minFileSize;
    /**
     * 文件数量 0-9
     */
    private Integer fileNum;
    /**
     * 输入数字类型
     */
    private String numberType;
    /**
     * 图片上传比例限制
     */
    private String imgScale;
    /**
     * 图片上传来源
     */
    private String imgSource;
    /**
     * 小数点位数
     */
    private Integer decimalLength;
    /**
     * 数字输入框步进值
     */
    private Double stepValue;
    /**
     * 最小文件数量
     */
    private Integer minFileNum;
    /**
     * 是否允许上传压缩
     */
    private Boolean allowZip;
    /**
     * 是否上传模板
     */
    private Boolean allowDownloadTemplate;
    /**
     * 输入框限定长度 0 - 128 || 或数据库标准
     */
    private Integer limitLength;
    /**
     * 输入框限定长度 0 - 128 || 或数据库标准
     */
    private Double minLimitLength;
    /**
     * 输入框限定长度 0 - 128 || 或数据库标准
     */
    private Double maxLimitLength;
    /**
     * 最小选择数量
     */
    private Integer selectLimitMin;
    /**
     * 最大选择数量
     */
    private Integer selectLimitMax;
    /**
     * 最大值
     */
    private Integer maxValue;
    /**
     * 最小值
     */
    private Integer minValue;
    /**
     * 自定义数据源类型
     */
    private Integer dataSourceType;
    /**
     * 是否可提交多份，仅当字段类型为子表单时使用
     */
    private Boolean multiAble;
    /**
     * 子表单提交份数限制，1-100，替代 multiAble
     */
    private Integer submitLimit;
    /**
     * 子表单是否按表格展示（行 = 一份，列 = 字段），默认 false；
     * 仅当子表单可提交多份时才生效，由 console 字段配置「表格展示」开关写入
     */
    private Boolean tableShow;
    /**
     * 选项是否可以选中后输入数量
     */
    private Boolean selectWithNum;
    /**
     * 日期选择区间
     */
    private String dateStartTime;
    /**
     * 日期选择区间
     */
    private String dateEndTime;
    /**
     * 省市区限制
     */
    private String regionLimit;
    /**
     * 省市区级层
     */
    private String regionSize;
    /**
     * 日期级层 day month year
     */
    private String dateSize;
    /**
     * 统计类型字段计算方式：sum-求和 avg-求平均（与 statFormula 二选一，statFormula 优先）
     */
    private String statMethod;
    /**
     * 统计类型字段自定义计算公式，占位符 [fieldId]；配置后优先于 statMethod
     */
    private String statFormula;
    /**
     * 自动计算字段公式，占位符 [fieldId] 引用统计字段当前值；
     * sum/avg/max/min([fieldId]) 引用全表聚合，支持 + - * / 及括号。
     */
    private String autoCalcFormula;
    /**
     * 子表单内「数字输入框」字段的权重（0～100，表示百分比），未设置时为 null
     */
    private Integer weightPercent;
    /**
     * 复选框展示方式
     */
    private String selectMoreShowType;
    /**
     * 日期星期限制 表示可选择星期几
     */
    private String weekLimit;
    /**
     * 日期字段是否允许选择「至今」；开启后勾选写入 9998 年段约定值，展示为「至今」
     */
    private Boolean allowPresent;
    /**
     * 模板签署字段的承诺书模板地址（COS），由字段配置上传 HTML 后写入
     */
    private String signTemplateUrl;
    /**
     * 打分字段：最终得分下限
     */
    private Double scoreMin;
    /**
     * 打分字段：最终得分上限
     */
    private Double scoreMax;


    public static class FormParamLimitBuilder {
        private Boolean openWatermark;
        private String watermark;
        private String watermarkType;
        private String alloweUploadFileType;
        private Double fileSize;
        private Double minFileSize;
        private Integer fileNum;
        private String numberType;
        private String imgScale;
        private String imgSource;
        private Integer decimalLength;
        private Double stepValue;
        private Integer minFileNum;
        private Boolean allowZip;
        private Boolean allowDownloadTemplate;
        private Integer limitLength;
        private Double minLimitLength;
        private Double maxLimitLength;
        private Integer selectLimitMin;
        private Integer selectLimitMax;
        private Integer maxValue;
        private Integer minValue;
        private Integer dataSourceType;
        private Boolean multiAble;
        private Integer submitLimit;
        private Boolean tableShow;
        private Boolean selectWithNum;
        private String dateStartTime;
        private String dateEndTime;
        private String regionLimit;
        private String regionSize;
        private String dateSize;
        private String statMethod;
        private String statFormula;
        private String autoCalcFormula;
        private Integer weightPercent;
        private String selectMoreShowType;
        private String weekLimit;
        private Boolean allowPresent;
        private String signTemplateUrl;
        private Double scoreMin;
        private Double scoreMax;

        FormParamLimitBuilder() {
        }

        /**
         * 图片上传字段水印配置
         * @return {@code this}.
         */
        public FormParamLimit.FormParamLimitBuilder openWatermark(final Boolean openWatermark) {
            this.openWatermark = openWatermark;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public FormParamLimit.FormParamLimitBuilder watermark(final String watermark) {
            this.watermark = watermark;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public FormParamLimit.FormParamLimitBuilder watermarkType(final String watermarkType) {
            this.watermarkType = watermarkType;
            return this;
        }

        /**
         * 文件上传格式
         * @return {@code this}.
         */
        public FormParamLimit.FormParamLimitBuilder alloweUploadFileType(final String alloweUploadFileType) {
            this.alloweUploadFileType = alloweUploadFileType;
            return this;
        }

        /**
         * 文件大小 图片 10-50M 文件 50-200M 视频 200-1000M
         * @return {@code this}.
         */
        public FormParamLimit.FormParamLimitBuilder fileSize(final Double fileSize) {
            this.fileSize = fileSize;
            return this;
        }

        /**
         * 文件大小 图片 10-50M 文件 50-200M 视频 200-1000M
         * @return {@code this}.
         */
        public FormParamLimit.FormParamLimitBuilder minFileSize(final Double minFileSize) {
            this.minFileSize = minFileSize;
            return this;
        }

        /**
         * 文件数量 0-9
         * @return {@code this}.
         */
        public FormParamLimit.FormParamLimitBuilder fileNum(final Integer fileNum) {
            this.fileNum = fileNum;
            return this;
        }

        /**
         * 输入数字类型
         * @return {@code this}.
         */
        public FormParamLimit.FormParamLimitBuilder numberType(final String numberType) {
            this.numberType = numberType;
            return this;
        }

        /**
         * 图片上传比例限制
         * @return {@code this}.
         */
        public FormParamLimit.FormParamLimitBuilder imgScale(final String imgScale) {
            this.imgScale = imgScale;
            return this;
        }

        /**
         * 图片上传来源
         * @return {@code this}.
         */
        public FormParamLimit.FormParamLimitBuilder imgSource(final String imgSource) {
            this.imgSource = imgSource;
            return this;
        }

        /**
         * 小数点位数
         * @return {@code this}.
         */
        public FormParamLimit.FormParamLimitBuilder decimalLength(final Integer decimalLength) {
            this.decimalLength = decimalLength;
            return this;
        }

        /**
         * 数字输入框步进值
         * @return {@code this}.
         */
        public FormParamLimit.FormParamLimitBuilder stepValue(final Double stepValue) {
            this.stepValue = stepValue;
            return this;
        }

        /**
         * 最小文件数量
         * @return {@code this}.
         */
        public FormParamLimit.FormParamLimitBuilder minFileNum(final Integer minFileNum) {
            this.minFileNum = minFileNum;
            return this;
        }

        /**
         * 是否允许上传压缩
         * @return {@code this}.
         */
        public FormParamLimit.FormParamLimitBuilder allowZip(final Boolean allowZip) {
            this.allowZip = allowZip;
            return this;
        }

        /**
         * 是否上传模板
         * @return {@code this}.
         */
        public FormParamLimit.FormParamLimitBuilder allowDownloadTemplate(final Boolean allowDownloadTemplate) {
            this.allowDownloadTemplate = allowDownloadTemplate;
            return this;
        }

        /**
         * 输入框限定长度 0 - 128 || 或数据库标准
         * @return {@code this}.
         */
        public FormParamLimit.FormParamLimitBuilder limitLength(final Integer limitLength) {
            this.limitLength = limitLength;
            return this;
        }

        /**
         * 输入框限定长度 0 - 128 || 或数据库标准
         * @return {@code this}.
         */
        public FormParamLimit.FormParamLimitBuilder minLimitLength(final Double minLimitLength) {
            this.minLimitLength = minLimitLength;
            return this;
        }

        /**
         * 输入框限定长度 0 - 128 || 或数据库标准
         * @return {@code this}.
         */
        public FormParamLimit.FormParamLimitBuilder maxLimitLength(final Double maxLimitLength) {
            this.maxLimitLength = maxLimitLength;
            return this;
        }

        /**
         * 最小选择数量
         * @return {@code this}.
         */
        public FormParamLimit.FormParamLimitBuilder selectLimitMin(final Integer selectLimitMin) {
            this.selectLimitMin = selectLimitMin;
            return this;
        }

        /**
         * 最大选择数量
         * @return {@code this}.
         */
        public FormParamLimit.FormParamLimitBuilder selectLimitMax(final Integer selectLimitMax) {
            this.selectLimitMax = selectLimitMax;
            return this;
        }

        /**
         * 最大值
         * @return {@code this}.
         */
        public FormParamLimit.FormParamLimitBuilder maxValue(final Integer maxValue) {
            this.maxValue = maxValue;
            return this;
        }

        /**
         * 最小值
         * @return {@code this}.
         */
        public FormParamLimit.FormParamLimitBuilder minValue(final Integer minValue) {
            this.minValue = minValue;
            return this;
        }

        /**
         * 自定义数据源类型
         * @return {@code this}.
         */
        public FormParamLimit.FormParamLimitBuilder dataSourceType(final Integer dataSourceType) {
            this.dataSourceType = dataSourceType;
            return this;
        }

        /**
         * 是否可提交多份，仅当字段类型为子表单时使用
         * @return {@code this}.
         */
        public FormParamLimit.FormParamLimitBuilder multiAble(final Boolean multiAble) {
            this.multiAble = multiAble;
            return this;
        }

        /**
         * 子表单提交份数限制，1-100，替代 multiAble
         * @return {@code this}.
         */
        public FormParamLimit.FormParamLimitBuilder submitLimit(final Integer submitLimit) {
            this.submitLimit = submitLimit;
            return this;
        }

        /**
         * 子表单是否按表格展示（行 = 一份，列 = 字段），默认 false；
         * 仅当子表单可提交多份时才生效，由 console 字段配置「表格展示」开关写入
         * @return {@code this}.
         */
        public FormParamLimit.FormParamLimitBuilder tableShow(final Boolean tableShow) {
            this.tableShow = tableShow;
            return this;
        }

        /**
         * 选项是否可以选中后输入数量
         * @return {@code this}.
         */
        public FormParamLimit.FormParamLimitBuilder selectWithNum(final Boolean selectWithNum) {
            this.selectWithNum = selectWithNum;
            return this;
        }

        /**
         * 日期选择区间
         * @return {@code this}.
         */
        public FormParamLimit.FormParamLimitBuilder dateStartTime(final String dateStartTime) {
            this.dateStartTime = dateStartTime;
            return this;
        }

        /**
         * 日期选择区间
         * @return {@code this}.
         */
        public FormParamLimit.FormParamLimitBuilder dateEndTime(final String dateEndTime) {
            this.dateEndTime = dateEndTime;
            return this;
        }

        /**
         * 省市区限制
         * @return {@code this}.
         */
        public FormParamLimit.FormParamLimitBuilder regionLimit(final String regionLimit) {
            this.regionLimit = regionLimit;
            return this;
        }

        /**
         * 省市区级层
         * @return {@code this}.
         */
        public FormParamLimit.FormParamLimitBuilder regionSize(final String regionSize) {
            this.regionSize = regionSize;
            return this;
        }

        /**
         * 日期级层 day month year
         * @return {@code this}.
         */
        public FormParamLimit.FormParamLimitBuilder dateSize(final String dateSize) {
            this.dateSize = dateSize;
            return this;
        }

        /**
         * 统计类型字段计算方式：sum-求和 avg-求平均（与 statFormula 二选一，statFormula 优先）
         * @return {@code this}.
         */
        public FormParamLimit.FormParamLimitBuilder statMethod(final String statMethod) {
            this.statMethod = statMethod;
            return this;
        }

        /**
         * 统计类型字段自定义计算公式，占位符 [fieldId]；配置后优先于 statMethod
         * @return {@code this}.
         */
        public FormParamLimit.FormParamLimitBuilder statFormula(final String statFormula) {
            this.statFormula = statFormula;
            return this;
        }

        /**
         * 自动计算字段公式，占位符 [fieldId] 引用统计字段当前值；
         * sum/avg/max/min([fieldId]) 引用全表聚合，支持 + - * / 及括号。
         * @return {@code this}.
         */
        public FormParamLimit.FormParamLimitBuilder autoCalcFormula(final String autoCalcFormula) {
            this.autoCalcFormula = autoCalcFormula;
            return this;
        }

        /**
         * 子表单内「数字输入框」字段的权重（0～100，表示百分比），未设置时为 null
         * @return {@code this}.
         */
        public FormParamLimit.FormParamLimitBuilder weightPercent(final Integer weightPercent) {
            this.weightPercent = weightPercent;
            return this;
        }

        /**
         * 复选框展示方式
         * @return {@code this}.
         */
        public FormParamLimit.FormParamLimitBuilder selectMoreShowType(final String selectMoreShowType) {
            this.selectMoreShowType = selectMoreShowType;
            return this;
        }

        /**
         * 日期星期限制 表示可选择星期几
         * @return {@code this}.
         */
        public FormParamLimit.FormParamLimitBuilder weekLimit(final String weekLimit) {
            this.weekLimit = weekLimit;
            return this;
        }

        /**
         * 日期字段是否允许选择「至今」；开启后勾选写入 9998 年段约定值，展示为「至今」
         * @return {@code this}.
         */
        public FormParamLimit.FormParamLimitBuilder allowPresent(final Boolean allowPresent) {
            this.allowPresent = allowPresent;
            return this;
        }

        /**
         * 模板签署字段的承诺书模板地址（COS），由字段配置上传 HTML 后写入
         * @return {@code this}.
         */
        public FormParamLimit.FormParamLimitBuilder signTemplateUrl(final String signTemplateUrl) {
            this.signTemplateUrl = signTemplateUrl;
            return this;
        }

        /**
         * 打分字段：最终得分下限
         * @return {@code this}.
         */
        public FormParamLimit.FormParamLimitBuilder scoreMin(final Double scoreMin) {
            this.scoreMin = scoreMin;
            return this;
        }

        /**
         * 打分字段：最终得分上限
         * @return {@code this}.
         */
        public FormParamLimit.FormParamLimitBuilder scoreMax(final Double scoreMax) {
            this.scoreMax = scoreMax;
            return this;
        }

        public FormParamLimit build() {
            return new FormParamLimit(this.openWatermark, this.watermark, this.watermarkType, this.alloweUploadFileType, this.fileSize, this.minFileSize, this.fileNum, this.numberType, this.imgScale, this.imgSource, this.decimalLength, this.stepValue, this.minFileNum, this.allowZip, this.allowDownloadTemplate, this.limitLength, this.minLimitLength, this.maxLimitLength, this.selectLimitMin, this.selectLimitMax, this.maxValue, this.minValue, this.dataSourceType, this.multiAble, this.submitLimit, this.tableShow, this.selectWithNum, this.dateStartTime, this.dateEndTime, this.regionLimit, this.regionSize, this.dateSize, this.statMethod, this.statFormula, this.autoCalcFormula, this.weightPercent, this.selectMoreShowType, this.weekLimit, this.allowPresent, this.signTemplateUrl, this.scoreMin, this.scoreMax);
        }

        @Override
        public String toString() {
            return "FormParamLimit.FormParamLimitBuilder(openWatermark=" + this.openWatermark + ", watermark=" + this.watermark + ", watermarkType=" + this.watermarkType + ", alloweUploadFileType=" + this.alloweUploadFileType + ", fileSize=" + this.fileSize + ", minFileSize=" + this.minFileSize + ", fileNum=" + this.fileNum + ", numberType=" + this.numberType + ", imgScale=" + this.imgScale + ", imgSource=" + this.imgSource + ", decimalLength=" + this.decimalLength + ", stepValue=" + this.stepValue + ", minFileNum=" + this.minFileNum + ", allowZip=" + this.allowZip + ", allowDownloadTemplate=" + this.allowDownloadTemplate + ", limitLength=" + this.limitLength + ", minLimitLength=" + this.minLimitLength + ", maxLimitLength=" + this.maxLimitLength + ", selectLimitMin=" + this.selectLimitMin + ", selectLimitMax=" + this.selectLimitMax + ", maxValue=" + this.maxValue + ", minValue=" + this.minValue + ", dataSourceType=" + this.dataSourceType + ", multiAble=" + this.multiAble + ", submitLimit=" + this.submitLimit + ", tableShow=" + this.tableShow + ", selectWithNum=" + this.selectWithNum + ", dateStartTime=" + this.dateStartTime + ", dateEndTime=" + this.dateEndTime + ", regionLimit=" + this.regionLimit + ", regionSize=" + this.regionSize + ", dateSize=" + this.dateSize + ", statMethod=" + this.statMethod + ", statFormula=" + this.statFormula + ", autoCalcFormula=" + this.autoCalcFormula + ", weightPercent=" + this.weightPercent + ", selectMoreShowType=" + this.selectMoreShowType + ", weekLimit=" + this.weekLimit + ", allowPresent=" + this.allowPresent + ", signTemplateUrl=" + this.signTemplateUrl + ", scoreMin=" + this.scoreMin + ", scoreMax=" + this.scoreMax + ")";
        }
    }

    public static FormParamLimit.FormParamLimitBuilder builder() {
        return new FormParamLimit.FormParamLimitBuilder();
    }

    /**
     * 图片上传字段水印配置
     */
    public Boolean getOpenWatermark() {
        return this.openWatermark;
    }

    public String getWatermark() {
        return this.watermark;
    }

    public String getWatermarkType() {
        return this.watermarkType;
    }

    /**
     * 文件上传格式
     */
    public String getAlloweUploadFileType() {
        return this.alloweUploadFileType;
    }

    /**
     * 文件大小 图片 10-50M 文件 50-200M 视频 200-1000M
     */
    public Double getFileSize() {
        return this.fileSize;
    }

    /**
     * 文件大小 图片 10-50M 文件 50-200M 视频 200-1000M
     */
    public Double getMinFileSize() {
        return this.minFileSize;
    }

    /**
     * 文件数量 0-9
     */
    public Integer getFileNum() {
        return this.fileNum;
    }

    /**
     * 输入数字类型
     */
    public String getNumberType() {
        return this.numberType;
    }

    /**
     * 图片上传比例限制
     */
    public String getImgScale() {
        return this.imgScale;
    }

    /**
     * 图片上传来源
     */
    public String getImgSource() {
        return this.imgSource;
    }

    /**
     * 小数点位数
     */
    public Integer getDecimalLength() {
        return this.decimalLength;
    }

    /**
     * 数字输入框步进值
     */
    public Double getStepValue() {
        return this.stepValue;
    }

    /**
     * 最小文件数量
     */
    public Integer getMinFileNum() {
        return this.minFileNum;
    }

    /**
     * 是否允许上传压缩
     */
    public Boolean getAllowZip() {
        return this.allowZip;
    }

    /**
     * 是否上传模板
     */
    public Boolean getAllowDownloadTemplate() {
        return this.allowDownloadTemplate;
    }

    /**
     * 输入框限定长度 0 - 128 || 或数据库标准
     */
    public Integer getLimitLength() {
        return this.limitLength;
    }

    /**
     * 输入框限定长度 0 - 128 || 或数据库标准
     */
    public Double getMinLimitLength() {
        return this.minLimitLength;
    }

    /**
     * 输入框限定长度 0 - 128 || 或数据库标准
     */
    public Double getMaxLimitLength() {
        return this.maxLimitLength;
    }

    /**
     * 最小选择数量
     */
    public Integer getSelectLimitMin() {
        return this.selectLimitMin;
    }

    /**
     * 最大选择数量
     */
    public Integer getSelectLimitMax() {
        return this.selectLimitMax;
    }

    /**
     * 最大值
     */
    public Integer getMaxValue() {
        return this.maxValue;
    }

    /**
     * 最小值
     */
    public Integer getMinValue() {
        return this.minValue;
    }

    /**
     * 自定义数据源类型
     */
    public Integer getDataSourceType() {
        return this.dataSourceType;
    }

    /**
     * 是否可提交多份，仅当字段类型为子表单时使用
     */
    public Boolean getMultiAble() {
        return this.multiAble;
    }

    /**
     * 子表单提交份数限制，1-100，替代 multiAble
     */
    public Integer getSubmitLimit() {
        return this.submitLimit;
    }

    /**
     * 子表单是否按表格展示（行 = 一份，列 = 字段），默认 false；
     * 仅当子表单可提交多份时才生效，由 console 字段配置「表格展示」开关写入
     */
    public Boolean getTableShow() {
        return this.tableShow;
    }

    /**
     * 选项是否可以选中后输入数量
     */
    public Boolean getSelectWithNum() {
        return this.selectWithNum;
    }

    /**
     * 日期选择区间
     */
    public String getDateStartTime() {
        return this.dateStartTime;
    }

    /**
     * 日期选择区间
     */
    public String getDateEndTime() {
        return this.dateEndTime;
    }

    /**
     * 省市区限制
     */
    public String getRegionLimit() {
        return this.regionLimit;
    }

    /**
     * 省市区级层
     */
    public String getRegionSize() {
        return this.regionSize;
    }

    /**
     * 日期级层 day month year
     */
    public String getDateSize() {
        return this.dateSize;
    }

    /**
     * 统计类型字段计算方式：sum-求和 avg-求平均（与 statFormula 二选一，statFormula 优先）
     */
    public String getStatMethod() {
        return this.statMethod;
    }

    /**
     * 统计类型字段自定义计算公式，占位符 [fieldId]；配置后优先于 statMethod
     */
    public String getStatFormula() {
        return this.statFormula;
    }

    /**
     * 自动计算字段公式，占位符 [fieldId] 引用统计字段当前值；
     * sum/avg/max/min([fieldId]) 引用全表聚合，支持 + - * / 及括号。
     */
    public String getAutoCalcFormula() {
        return this.autoCalcFormula;
    }

    /**
     * 子表单内「数字输入框」字段的权重（0～100，表示百分比），未设置时为 null
     */
    public Integer getWeightPercent() {
        return this.weightPercent;
    }

    /**
     * 复选框展示方式
     */
    public String getSelectMoreShowType() {
        return this.selectMoreShowType;
    }

    /**
     * 日期星期限制 表示可选择星期几
     */
    public String getWeekLimit() {
        return this.weekLimit;
    }

    /**
     * 日期字段是否允许选择「至今」；开启后勾选写入 9998 年段约定值，展示为「至今」
     */
    public Boolean getAllowPresent() {
        return this.allowPresent;
    }

    /**
     * 模板签署字段的承诺书模板地址（COS），由字段配置上传 HTML 后写入
     */
    public String getSignTemplateUrl() {
        return this.signTemplateUrl;
    }

    /**
     * 打分字段：最终得分下限
     */
    public Double getScoreMin() {
        return this.scoreMin;
    }

    /**
     * 打分字段：最终得分上限
     */
    public Double getScoreMax() {
        return this.scoreMax;
    }

    /**
     * 图片上传字段水印配置
     */
    public void setOpenWatermark(final Boolean openWatermark) {
        this.openWatermark = openWatermark;
    }

    public void setWatermark(final String watermark) {
        this.watermark = watermark;
    }

    public void setWatermarkType(final String watermarkType) {
        this.watermarkType = watermarkType;
    }

    /**
     * 文件上传格式
     */
    public void setAlloweUploadFileType(final String alloweUploadFileType) {
        this.alloweUploadFileType = alloweUploadFileType;
    }

    /**
     * 文件大小 图片 10-50M 文件 50-200M 视频 200-1000M
     */
    public void setFileSize(final Double fileSize) {
        this.fileSize = fileSize;
    }

    /**
     * 文件大小 图片 10-50M 文件 50-200M 视频 200-1000M
     */
    public void setMinFileSize(final Double minFileSize) {
        this.minFileSize = minFileSize;
    }

    /**
     * 文件数量 0-9
     */
    public void setFileNum(final Integer fileNum) {
        this.fileNum = fileNum;
    }

    /**
     * 输入数字类型
     */
    public void setNumberType(final String numberType) {
        this.numberType = numberType;
    }

    /**
     * 图片上传比例限制
     */
    public void setImgScale(final String imgScale) {
        this.imgScale = imgScale;
    }

    /**
     * 图片上传来源
     */
    public void setImgSource(final String imgSource) {
        this.imgSource = imgSource;
    }

    /**
     * 小数点位数
     */
    public void setDecimalLength(final Integer decimalLength) {
        this.decimalLength = decimalLength;
    }

    /**
     * 数字输入框步进值
     */
    public void setStepValue(final Double stepValue) {
        this.stepValue = stepValue;
    }

    /**
     * 最小文件数量
     */
    public void setMinFileNum(final Integer minFileNum) {
        this.minFileNum = minFileNum;
    }

    /**
     * 是否允许上传压缩
     */
    public void setAllowZip(final Boolean allowZip) {
        this.allowZip = allowZip;
    }

    /**
     * 是否上传模板
     */
    public void setAllowDownloadTemplate(final Boolean allowDownloadTemplate) {
        this.allowDownloadTemplate = allowDownloadTemplate;
    }

    /**
     * 输入框限定长度 0 - 128 || 或数据库标准
     */
    public void setLimitLength(final Integer limitLength) {
        this.limitLength = limitLength;
    }

    /**
     * 输入框限定长度 0 - 128 || 或数据库标准
     */
    public void setMinLimitLength(final Double minLimitLength) {
        this.minLimitLength = minLimitLength;
    }

    /**
     * 输入框限定长度 0 - 128 || 或数据库标准
     */
    public void setMaxLimitLength(final Double maxLimitLength) {
        this.maxLimitLength = maxLimitLength;
    }

    /**
     * 最小选择数量
     */
    public void setSelectLimitMin(final Integer selectLimitMin) {
        this.selectLimitMin = selectLimitMin;
    }

    /**
     * 最大选择数量
     */
    public void setSelectLimitMax(final Integer selectLimitMax) {
        this.selectLimitMax = selectLimitMax;
    }

    /**
     * 最大值
     */
    public void setMaxValue(final Integer maxValue) {
        this.maxValue = maxValue;
    }

    /**
     * 最小值
     */
    public void setMinValue(final Integer minValue) {
        this.minValue = minValue;
    }

    /**
     * 自定义数据源类型
     */
    public void setDataSourceType(final Integer dataSourceType) {
        this.dataSourceType = dataSourceType;
    }

    /**
     * 是否可提交多份，仅当字段类型为子表单时使用
     */
    public void setMultiAble(final Boolean multiAble) {
        this.multiAble = multiAble;
    }

    /**
     * 子表单提交份数限制，1-100，替代 multiAble
     */
    public void setSubmitLimit(final Integer submitLimit) {
        this.submitLimit = submitLimit;
    }

    /**
     * 子表单是否按表格展示（行 = 一份，列 = 字段），默认 false；
     * 仅当子表单可提交多份时才生效，由 console 字段配置「表格展示」开关写入
     */
    public void setTableShow(final Boolean tableShow) {
        this.tableShow = tableShow;
    }

    /**
     * 选项是否可以选中后输入数量
     */
    public void setSelectWithNum(final Boolean selectWithNum) {
        this.selectWithNum = selectWithNum;
    }

    /**
     * 日期选择区间
     */
    public void setDateStartTime(final String dateStartTime) {
        this.dateStartTime = dateStartTime;
    }

    /**
     * 日期选择区间
     */
    public void setDateEndTime(final String dateEndTime) {
        this.dateEndTime = dateEndTime;
    }

    /**
     * 省市区限制
     */
    public void setRegionLimit(final String regionLimit) {
        this.regionLimit = regionLimit;
    }

    /**
     * 省市区级层
     */
    public void setRegionSize(final String regionSize) {
        this.regionSize = regionSize;
    }

    /**
     * 日期级层 day month year
     */
    public void setDateSize(final String dateSize) {
        this.dateSize = dateSize;
    }

    /**
     * 统计类型字段计算方式：sum-求和 avg-求平均（与 statFormula 二选一，statFormula 优先）
     */
    public void setStatMethod(final String statMethod) {
        this.statMethod = statMethod;
    }

    /**
     * 统计类型字段自定义计算公式，占位符 [fieldId]；配置后优先于 statMethod
     */
    public void setStatFormula(final String statFormula) {
        this.statFormula = statFormula;
    }

    /**
     * 自动计算字段公式，占位符 [fieldId] 引用统计字段当前值；
     * sum/avg/max/min([fieldId]) 引用全表聚合，支持 + - * / 及括号。
     */
    public void setAutoCalcFormula(final String autoCalcFormula) {
        this.autoCalcFormula = autoCalcFormula;
    }

    /**
     * 子表单内「数字输入框」字段的权重（0～100，表示百分比），未设置时为 null
     */
    public void setWeightPercent(final Integer weightPercent) {
        this.weightPercent = weightPercent;
    }

    /**
     * 复选框展示方式
     */
    public void setSelectMoreShowType(final String selectMoreShowType) {
        this.selectMoreShowType = selectMoreShowType;
    }

    /**
     * 日期星期限制 表示可选择星期几
     */
    public void setWeekLimit(final String weekLimit) {
        this.weekLimit = weekLimit;
    }

    /**
     * 日期字段是否允许选择「至今」；开启后勾选写入 9998 年段约定值，展示为「至今」
     */
    public void setAllowPresent(final Boolean allowPresent) {
        this.allowPresent = allowPresent;
    }

    /**
     * 模板签署字段的承诺书模板地址（COS），由字段配置上传 HTML 后写入
     */
    public void setSignTemplateUrl(final String signTemplateUrl) {
        this.signTemplateUrl = signTemplateUrl;
    }

    /**
     * 打分字段：最终得分下限
     */
    public void setScoreMin(final Double scoreMin) {
        this.scoreMin = scoreMin;
    }

    /**
     * 打分字段：最终得分上限
     */
    public void setScoreMax(final Double scoreMax) {
        this.scoreMax = scoreMax;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof FormParamLimit)) return false;
        final FormParamLimit other = (FormParamLimit) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$openWatermark = this.getOpenWatermark();
        final Object other$openWatermark = other.getOpenWatermark();
        if (this$openWatermark == null ? other$openWatermark != null : !this$openWatermark.equals(other$openWatermark)) return false;
        final Object this$fileSize = this.getFileSize();
        final Object other$fileSize = other.getFileSize();
        if (this$fileSize == null ? other$fileSize != null : !this$fileSize.equals(other$fileSize)) return false;
        final Object this$minFileSize = this.getMinFileSize();
        final Object other$minFileSize = other.getMinFileSize();
        if (this$minFileSize == null ? other$minFileSize != null : !this$minFileSize.equals(other$minFileSize)) return false;
        final Object this$fileNum = this.getFileNum();
        final Object other$fileNum = other.getFileNum();
        if (this$fileNum == null ? other$fileNum != null : !this$fileNum.equals(other$fileNum)) return false;
        final Object this$decimalLength = this.getDecimalLength();
        final Object other$decimalLength = other.getDecimalLength();
        if (this$decimalLength == null ? other$decimalLength != null : !this$decimalLength.equals(other$decimalLength)) return false;
        final Object this$stepValue = this.getStepValue();
        final Object other$stepValue = other.getStepValue();
        if (this$stepValue == null ? other$stepValue != null : !this$stepValue.equals(other$stepValue)) return false;
        final Object this$minFileNum = this.getMinFileNum();
        final Object other$minFileNum = other.getMinFileNum();
        if (this$minFileNum == null ? other$minFileNum != null : !this$minFileNum.equals(other$minFileNum)) return false;
        final Object this$allowZip = this.getAllowZip();
        final Object other$allowZip = other.getAllowZip();
        if (this$allowZip == null ? other$allowZip != null : !this$allowZip.equals(other$allowZip)) return false;
        final Object this$allowDownloadTemplate = this.getAllowDownloadTemplate();
        final Object other$allowDownloadTemplate = other.getAllowDownloadTemplate();
        if (this$allowDownloadTemplate == null ? other$allowDownloadTemplate != null : !this$allowDownloadTemplate.equals(other$allowDownloadTemplate)) return false;
        final Object this$limitLength = this.getLimitLength();
        final Object other$limitLength = other.getLimitLength();
        if (this$limitLength == null ? other$limitLength != null : !this$limitLength.equals(other$limitLength)) return false;
        final Object this$minLimitLength = this.getMinLimitLength();
        final Object other$minLimitLength = other.getMinLimitLength();
        if (this$minLimitLength == null ? other$minLimitLength != null : !this$minLimitLength.equals(other$minLimitLength)) return false;
        final Object this$maxLimitLength = this.getMaxLimitLength();
        final Object other$maxLimitLength = other.getMaxLimitLength();
        if (this$maxLimitLength == null ? other$maxLimitLength != null : !this$maxLimitLength.equals(other$maxLimitLength)) return false;
        final Object this$selectLimitMin = this.getSelectLimitMin();
        final Object other$selectLimitMin = other.getSelectLimitMin();
        if (this$selectLimitMin == null ? other$selectLimitMin != null : !this$selectLimitMin.equals(other$selectLimitMin)) return false;
        final Object this$selectLimitMax = this.getSelectLimitMax();
        final Object other$selectLimitMax = other.getSelectLimitMax();
        if (this$selectLimitMax == null ? other$selectLimitMax != null : !this$selectLimitMax.equals(other$selectLimitMax)) return false;
        final Object this$maxValue = this.getMaxValue();
        final Object other$maxValue = other.getMaxValue();
        if (this$maxValue == null ? other$maxValue != null : !this$maxValue.equals(other$maxValue)) return false;
        final Object this$minValue = this.getMinValue();
        final Object other$minValue = other.getMinValue();
        if (this$minValue == null ? other$minValue != null : !this$minValue.equals(other$minValue)) return false;
        final Object this$dataSourceType = this.getDataSourceType();
        final Object other$dataSourceType = other.getDataSourceType();
        if (this$dataSourceType == null ? other$dataSourceType != null : !this$dataSourceType.equals(other$dataSourceType)) return false;
        final Object this$multiAble = this.getMultiAble();
        final Object other$multiAble = other.getMultiAble();
        if (this$multiAble == null ? other$multiAble != null : !this$multiAble.equals(other$multiAble)) return false;
        final Object this$submitLimit = this.getSubmitLimit();
        final Object other$submitLimit = other.getSubmitLimit();
        if (this$submitLimit == null ? other$submitLimit != null : !this$submitLimit.equals(other$submitLimit)) return false;
        final Object this$tableShow = this.getTableShow();
        final Object other$tableShow = other.getTableShow();
        if (this$tableShow == null ? other$tableShow != null : !this$tableShow.equals(other$tableShow)) return false;
        final Object this$selectWithNum = this.getSelectWithNum();
        final Object other$selectWithNum = other.getSelectWithNum();
        if (this$selectWithNum == null ? other$selectWithNum != null : !this$selectWithNum.equals(other$selectWithNum)) return false;
        final Object this$weightPercent = this.getWeightPercent();
        final Object other$weightPercent = other.getWeightPercent();
        if (this$weightPercent == null ? other$weightPercent != null : !this$weightPercent.equals(other$weightPercent)) return false;
        final Object this$allowPresent = this.getAllowPresent();
        final Object other$allowPresent = other.getAllowPresent();
        if (this$allowPresent == null ? other$allowPresent != null : !this$allowPresent.equals(other$allowPresent)) return false;
        final Object this$scoreMin = this.getScoreMin();
        final Object other$scoreMin = other.getScoreMin();
        if (this$scoreMin == null ? other$scoreMin != null : !this$scoreMin.equals(other$scoreMin)) return false;
        final Object this$scoreMax = this.getScoreMax();
        final Object other$scoreMax = other.getScoreMax();
        if (this$scoreMax == null ? other$scoreMax != null : !this$scoreMax.equals(other$scoreMax)) return false;
        final Object this$watermark = this.getWatermark();
        final Object other$watermark = other.getWatermark();
        if (this$watermark == null ? other$watermark != null : !this$watermark.equals(other$watermark)) return false;
        final Object this$watermarkType = this.getWatermarkType();
        final Object other$watermarkType = other.getWatermarkType();
        if (this$watermarkType == null ? other$watermarkType != null : !this$watermarkType.equals(other$watermarkType)) return false;
        final Object this$alloweUploadFileType = this.getAlloweUploadFileType();
        final Object other$alloweUploadFileType = other.getAlloweUploadFileType();
        if (this$alloweUploadFileType == null ? other$alloweUploadFileType != null : !this$alloweUploadFileType.equals(other$alloweUploadFileType)) return false;
        final Object this$numberType = this.getNumberType();
        final Object other$numberType = other.getNumberType();
        if (this$numberType == null ? other$numberType != null : !this$numberType.equals(other$numberType)) return false;
        final Object this$imgScale = this.getImgScale();
        final Object other$imgScale = other.getImgScale();
        if (this$imgScale == null ? other$imgScale != null : !this$imgScale.equals(other$imgScale)) return false;
        final Object this$imgSource = this.getImgSource();
        final Object other$imgSource = other.getImgSource();
        if (this$imgSource == null ? other$imgSource != null : !this$imgSource.equals(other$imgSource)) return false;
        final Object this$dateStartTime = this.getDateStartTime();
        final Object other$dateStartTime = other.getDateStartTime();
        if (this$dateStartTime == null ? other$dateStartTime != null : !this$dateStartTime.equals(other$dateStartTime)) return false;
        final Object this$dateEndTime = this.getDateEndTime();
        final Object other$dateEndTime = other.getDateEndTime();
        if (this$dateEndTime == null ? other$dateEndTime != null : !this$dateEndTime.equals(other$dateEndTime)) return false;
        final Object this$regionLimit = this.getRegionLimit();
        final Object other$regionLimit = other.getRegionLimit();
        if (this$regionLimit == null ? other$regionLimit != null : !this$regionLimit.equals(other$regionLimit)) return false;
        final Object this$regionSize = this.getRegionSize();
        final Object other$regionSize = other.getRegionSize();
        if (this$regionSize == null ? other$regionSize != null : !this$regionSize.equals(other$regionSize)) return false;
        final Object this$dateSize = this.getDateSize();
        final Object other$dateSize = other.getDateSize();
        if (this$dateSize == null ? other$dateSize != null : !this$dateSize.equals(other$dateSize)) return false;
        final Object this$statMethod = this.getStatMethod();
        final Object other$statMethod = other.getStatMethod();
        if (this$statMethod == null ? other$statMethod != null : !this$statMethod.equals(other$statMethod)) return false;
        final Object this$statFormula = this.getStatFormula();
        final Object other$statFormula = other.getStatFormula();
        if (this$statFormula == null ? other$statFormula != null : !this$statFormula.equals(other$statFormula)) return false;
        final Object this$autoCalcFormula = this.getAutoCalcFormula();
        final Object other$autoCalcFormula = other.getAutoCalcFormula();
        if (this$autoCalcFormula == null ? other$autoCalcFormula != null : !this$autoCalcFormula.equals(other$autoCalcFormula)) return false;
        final Object this$selectMoreShowType = this.getSelectMoreShowType();
        final Object other$selectMoreShowType = other.getSelectMoreShowType();
        if (this$selectMoreShowType == null ? other$selectMoreShowType != null : !this$selectMoreShowType.equals(other$selectMoreShowType)) return false;
        final Object this$weekLimit = this.getWeekLimit();
        final Object other$weekLimit = other.getWeekLimit();
        if (this$weekLimit == null ? other$weekLimit != null : !this$weekLimit.equals(other$weekLimit)) return false;
        final Object this$signTemplateUrl = this.getSignTemplateUrl();
        final Object other$signTemplateUrl = other.getSignTemplateUrl();
        if (this$signTemplateUrl == null ? other$signTemplateUrl != null : !this$signTemplateUrl.equals(other$signTemplateUrl)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof FormParamLimit;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $openWatermark = this.getOpenWatermark();
        result = result * PRIME + ($openWatermark == null ? 43 : $openWatermark.hashCode());
        final Object $fileSize = this.getFileSize();
        result = result * PRIME + ($fileSize == null ? 43 : $fileSize.hashCode());
        final Object $minFileSize = this.getMinFileSize();
        result = result * PRIME + ($minFileSize == null ? 43 : $minFileSize.hashCode());
        final Object $fileNum = this.getFileNum();
        result = result * PRIME + ($fileNum == null ? 43 : $fileNum.hashCode());
        final Object $decimalLength = this.getDecimalLength();
        result = result * PRIME + ($decimalLength == null ? 43 : $decimalLength.hashCode());
        final Object $stepValue = this.getStepValue();
        result = result * PRIME + ($stepValue == null ? 43 : $stepValue.hashCode());
        final Object $minFileNum = this.getMinFileNum();
        result = result * PRIME + ($minFileNum == null ? 43 : $minFileNum.hashCode());
        final Object $allowZip = this.getAllowZip();
        result = result * PRIME + ($allowZip == null ? 43 : $allowZip.hashCode());
        final Object $allowDownloadTemplate = this.getAllowDownloadTemplate();
        result = result * PRIME + ($allowDownloadTemplate == null ? 43 : $allowDownloadTemplate.hashCode());
        final Object $limitLength = this.getLimitLength();
        result = result * PRIME + ($limitLength == null ? 43 : $limitLength.hashCode());
        final Object $minLimitLength = this.getMinLimitLength();
        result = result * PRIME + ($minLimitLength == null ? 43 : $minLimitLength.hashCode());
        final Object $maxLimitLength = this.getMaxLimitLength();
        result = result * PRIME + ($maxLimitLength == null ? 43 : $maxLimitLength.hashCode());
        final Object $selectLimitMin = this.getSelectLimitMin();
        result = result * PRIME + ($selectLimitMin == null ? 43 : $selectLimitMin.hashCode());
        final Object $selectLimitMax = this.getSelectLimitMax();
        result = result * PRIME + ($selectLimitMax == null ? 43 : $selectLimitMax.hashCode());
        final Object $maxValue = this.getMaxValue();
        result = result * PRIME + ($maxValue == null ? 43 : $maxValue.hashCode());
        final Object $minValue = this.getMinValue();
        result = result * PRIME + ($minValue == null ? 43 : $minValue.hashCode());
        final Object $dataSourceType = this.getDataSourceType();
        result = result * PRIME + ($dataSourceType == null ? 43 : $dataSourceType.hashCode());
        final Object $multiAble = this.getMultiAble();
        result = result * PRIME + ($multiAble == null ? 43 : $multiAble.hashCode());
        final Object $submitLimit = this.getSubmitLimit();
        result = result * PRIME + ($submitLimit == null ? 43 : $submitLimit.hashCode());
        final Object $tableShow = this.getTableShow();
        result = result * PRIME + ($tableShow == null ? 43 : $tableShow.hashCode());
        final Object $selectWithNum = this.getSelectWithNum();
        result = result * PRIME + ($selectWithNum == null ? 43 : $selectWithNum.hashCode());
        final Object $weightPercent = this.getWeightPercent();
        result = result * PRIME + ($weightPercent == null ? 43 : $weightPercent.hashCode());
        final Object $allowPresent = this.getAllowPresent();
        result = result * PRIME + ($allowPresent == null ? 43 : $allowPresent.hashCode());
        final Object $scoreMin = this.getScoreMin();
        result = result * PRIME + ($scoreMin == null ? 43 : $scoreMin.hashCode());
        final Object $scoreMax = this.getScoreMax();
        result = result * PRIME + ($scoreMax == null ? 43 : $scoreMax.hashCode());
        final Object $watermark = this.getWatermark();
        result = result * PRIME + ($watermark == null ? 43 : $watermark.hashCode());
        final Object $watermarkType = this.getWatermarkType();
        result = result * PRIME + ($watermarkType == null ? 43 : $watermarkType.hashCode());
        final Object $alloweUploadFileType = this.getAlloweUploadFileType();
        result = result * PRIME + ($alloweUploadFileType == null ? 43 : $alloweUploadFileType.hashCode());
        final Object $numberType = this.getNumberType();
        result = result * PRIME + ($numberType == null ? 43 : $numberType.hashCode());
        final Object $imgScale = this.getImgScale();
        result = result * PRIME + ($imgScale == null ? 43 : $imgScale.hashCode());
        final Object $imgSource = this.getImgSource();
        result = result * PRIME + ($imgSource == null ? 43 : $imgSource.hashCode());
        final Object $dateStartTime = this.getDateStartTime();
        result = result * PRIME + ($dateStartTime == null ? 43 : $dateStartTime.hashCode());
        final Object $dateEndTime = this.getDateEndTime();
        result = result * PRIME + ($dateEndTime == null ? 43 : $dateEndTime.hashCode());
        final Object $regionLimit = this.getRegionLimit();
        result = result * PRIME + ($regionLimit == null ? 43 : $regionLimit.hashCode());
        final Object $regionSize = this.getRegionSize();
        result = result * PRIME + ($regionSize == null ? 43 : $regionSize.hashCode());
        final Object $dateSize = this.getDateSize();
        result = result * PRIME + ($dateSize == null ? 43 : $dateSize.hashCode());
        final Object $statMethod = this.getStatMethod();
        result = result * PRIME + ($statMethod == null ? 43 : $statMethod.hashCode());
        final Object $statFormula = this.getStatFormula();
        result = result * PRIME + ($statFormula == null ? 43 : $statFormula.hashCode());
        final Object $autoCalcFormula = this.getAutoCalcFormula();
        result = result * PRIME + ($autoCalcFormula == null ? 43 : $autoCalcFormula.hashCode());
        final Object $selectMoreShowType = this.getSelectMoreShowType();
        result = result * PRIME + ($selectMoreShowType == null ? 43 : $selectMoreShowType.hashCode());
        final Object $weekLimit = this.getWeekLimit();
        result = result * PRIME + ($weekLimit == null ? 43 : $weekLimit.hashCode());
        final Object $signTemplateUrl = this.getSignTemplateUrl();
        result = result * PRIME + ($signTemplateUrl == null ? 43 : $signTemplateUrl.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "FormParamLimit(openWatermark=" + this.getOpenWatermark() + ", watermark=" + this.getWatermark() + ", watermarkType=" + this.getWatermarkType() + ", alloweUploadFileType=" + this.getAlloweUploadFileType() + ", fileSize=" + this.getFileSize() + ", minFileSize=" + this.getMinFileSize() + ", fileNum=" + this.getFileNum() + ", numberType=" + this.getNumberType() + ", imgScale=" + this.getImgScale() + ", imgSource=" + this.getImgSource() + ", decimalLength=" + this.getDecimalLength() + ", stepValue=" + this.getStepValue() + ", minFileNum=" + this.getMinFileNum() + ", allowZip=" + this.getAllowZip() + ", allowDownloadTemplate=" + this.getAllowDownloadTemplate() + ", limitLength=" + this.getLimitLength() + ", minLimitLength=" + this.getMinLimitLength() + ", maxLimitLength=" + this.getMaxLimitLength() + ", selectLimitMin=" + this.getSelectLimitMin() + ", selectLimitMax=" + this.getSelectLimitMax() + ", maxValue=" + this.getMaxValue() + ", minValue=" + this.getMinValue() + ", dataSourceType=" + this.getDataSourceType() + ", multiAble=" + this.getMultiAble() + ", submitLimit=" + this.getSubmitLimit() + ", tableShow=" + this.getTableShow() + ", selectWithNum=" + this.getSelectWithNum() + ", dateStartTime=" + this.getDateStartTime() + ", dateEndTime=" + this.getDateEndTime() + ", regionLimit=" + this.getRegionLimit() + ", regionSize=" + this.getRegionSize() + ", dateSize=" + this.getDateSize() + ", statMethod=" + this.getStatMethod() + ", statFormula=" + this.getStatFormula() + ", autoCalcFormula=" + this.getAutoCalcFormula() + ", weightPercent=" + this.getWeightPercent() + ", selectMoreShowType=" + this.getSelectMoreShowType() + ", weekLimit=" + this.getWeekLimit() + ", allowPresent=" + this.getAllowPresent() + ", signTemplateUrl=" + this.getSignTemplateUrl() + ", scoreMin=" + this.getScoreMin() + ", scoreMax=" + this.getScoreMax() + ")";
    }

    public FormParamLimit(final Boolean openWatermark, final String watermark, final String watermarkType, final String alloweUploadFileType, final Double fileSize, final Double minFileSize, final Integer fileNum, final String numberType, final String imgScale, final String imgSource, final Integer decimalLength, final Double stepValue, final Integer minFileNum, final Boolean allowZip, final Boolean allowDownloadTemplate, final Integer limitLength, final Double minLimitLength, final Double maxLimitLength, final Integer selectLimitMin, final Integer selectLimitMax, final Integer maxValue, final Integer minValue, final Integer dataSourceType, final Boolean multiAble, final Integer submitLimit, final Boolean tableShow, final Boolean selectWithNum, final String dateStartTime, final String dateEndTime, final String regionLimit, final String regionSize, final String dateSize, final String statMethod, final String statFormula, final String autoCalcFormula, final Integer weightPercent, final String selectMoreShowType, final String weekLimit, final Boolean allowPresent, final String signTemplateUrl, final Double scoreMin, final Double scoreMax) {
        this.openWatermark = openWatermark;
        this.watermark = watermark;
        this.watermarkType = watermarkType;
        this.alloweUploadFileType = alloweUploadFileType;
        this.fileSize = fileSize;
        this.minFileSize = minFileSize;
        this.fileNum = fileNum;
        this.numberType = numberType;
        this.imgScale = imgScale;
        this.imgSource = imgSource;
        this.decimalLength = decimalLength;
        this.stepValue = stepValue;
        this.minFileNum = minFileNum;
        this.allowZip = allowZip;
        this.allowDownloadTemplate = allowDownloadTemplate;
        this.limitLength = limitLength;
        this.minLimitLength = minLimitLength;
        this.maxLimitLength = maxLimitLength;
        this.selectLimitMin = selectLimitMin;
        this.selectLimitMax = selectLimitMax;
        this.maxValue = maxValue;
        this.minValue = minValue;
        this.dataSourceType = dataSourceType;
        this.multiAble = multiAble;
        this.submitLimit = submitLimit;
        this.tableShow = tableShow;
        this.selectWithNum = selectWithNum;
        this.dateStartTime = dateStartTime;
        this.dateEndTime = dateEndTime;
        this.regionLimit = regionLimit;
        this.regionSize = regionSize;
        this.dateSize = dateSize;
        this.statMethod = statMethod;
        this.statFormula = statFormula;
        this.autoCalcFormula = autoCalcFormula;
        this.weightPercent = weightPercent;
        this.selectMoreShowType = selectMoreShowType;
        this.weekLimit = weekLimit;
        this.allowPresent = allowPresent;
        this.signTemplateUrl = signTemplateUrl;
        this.scoreMin = scoreMin;
        this.scoreMax = scoreMax;
    }

    public FormParamLimit() {
    }
}
