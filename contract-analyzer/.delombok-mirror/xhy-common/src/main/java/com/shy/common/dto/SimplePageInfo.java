package com.shy.common.dto;

import java.util.List;

/**
 * @author lxl
 * @Description 表单页信息
 * @createTime 2026年03月31日 18:14:00
 */
public class SimplePageInfo {
    /**
     * tab名称
     */
    private String pageName;
    /**
     * 打分表单的单项得分上限
     */
    private Double scoreLimit;
    /**
     * 是否允许提交多份
     */
    private Boolean multiAble;
    /**
     * 字段列表
     */
    private List<SimpleFieldInfo> fieldInfos;

    public SimplePageInfo() {
    }

    /**
     * tab名称
     */
    public String getPageName() {
        return this.pageName;
    }

    /**
     * 打分表单的单项得分上限
     */
    public Double getScoreLimit() {
        return this.scoreLimit;
    }

    /**
     * 是否允许提交多份
     */
    public Boolean getMultiAble() {
        return this.multiAble;
    }

    /**
     * 字段列表
     */
    public List<SimpleFieldInfo> getFieldInfos() {
        return this.fieldInfos;
    }

    /**
     * tab名称
     */
    public void setPageName(final String pageName) {
        this.pageName = pageName;
    }

    /**
     * 打分表单的单项得分上限
     */
    public void setScoreLimit(final Double scoreLimit) {
        this.scoreLimit = scoreLimit;
    }

    /**
     * 是否允许提交多份
     */
    public void setMultiAble(final Boolean multiAble) {
        this.multiAble = multiAble;
    }

    /**
     * 字段列表
     */
    public void setFieldInfos(final List<SimpleFieldInfo> fieldInfos) {
        this.fieldInfos = fieldInfos;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SimplePageInfo)) return false;
        final SimplePageInfo other = (SimplePageInfo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$scoreLimit = this.getScoreLimit();
        final Object other$scoreLimit = other.getScoreLimit();
        if (this$scoreLimit == null ? other$scoreLimit != null : !this$scoreLimit.equals(other$scoreLimit)) return false;
        final Object this$multiAble = this.getMultiAble();
        final Object other$multiAble = other.getMultiAble();
        if (this$multiAble == null ? other$multiAble != null : !this$multiAble.equals(other$multiAble)) return false;
        final Object this$pageName = this.getPageName();
        final Object other$pageName = other.getPageName();
        if (this$pageName == null ? other$pageName != null : !this$pageName.equals(other$pageName)) return false;
        final Object this$fieldInfos = this.getFieldInfos();
        final Object other$fieldInfos = other.getFieldInfos();
        if (this$fieldInfos == null ? other$fieldInfos != null : !this$fieldInfos.equals(other$fieldInfos)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SimplePageInfo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $scoreLimit = this.getScoreLimit();
        result = result * PRIME + ($scoreLimit == null ? 43 : $scoreLimit.hashCode());
        final Object $multiAble = this.getMultiAble();
        result = result * PRIME + ($multiAble == null ? 43 : $multiAble.hashCode());
        final Object $pageName = this.getPageName();
        result = result * PRIME + ($pageName == null ? 43 : $pageName.hashCode());
        final Object $fieldInfos = this.getFieldInfos();
        result = result * PRIME + ($fieldInfos == null ? 43 : $fieldInfos.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SimplePageInfo(pageName=" + this.getPageName() + ", scoreLimit=" + this.getScoreLimit() + ", multiAble=" + this.getMultiAble() + ", fieldInfos=" + this.getFieldInfos() + ")";
    }
}
