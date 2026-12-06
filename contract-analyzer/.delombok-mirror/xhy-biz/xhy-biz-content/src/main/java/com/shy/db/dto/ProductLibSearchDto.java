package com.shy.db.dto;

import java.io.Serializable;
import java.util.List;

/**
 * 产品库列表查询条件（后台列表与官网名录共用）。
 */
public class ProductLibSearchDto implements Serializable {
    private Integer shId;
    private Integer page = 1;
    private Integer size = 10;
    /**
     * 审核状态：-1驳回 0待审核 1通过；null 表示不限
     */
    private Integer auditStatus;
    /**
     * 是否上线；null 表示不限
     */
    private Boolean online;
    /**
     * 关键词：匹配产品名称或单位名称
     */
    private String keyword;
    /**
     * 维度筛选（官网筛选区/后台筛选），每个字段只支持单选一个选项
     */
    private List<Condition> conditions;
    /**
     * 官网排序：top 置顶优先（默认）、latest 最新发布、hot 最多浏览
     */
    private String sort;
    private static final long serialVersionUID = 1L;


    public static class Condition implements Serializable {
        /**
         * 产品表单里的字段id
         */
        private Long fieldId;
        /**
         * 选中的选项id（选项类字段）
         */
        private String optionId;
        /**
         * 文本关键词（文本类字段）
         */
        private String keyword;
        /**
         * 是否模糊匹配，选项类字段固定精准
         */
        private Boolean canVague;
        private static final long serialVersionUID = 1L;

        public Condition() {
        }

        public Long getFieldId() {
            return this.fieldId;
        }

        public String getOptionId() {
            return this.optionId;
        }

        public String getKeyword() {
            return this.keyword;
        }

        public Boolean getCanVague() {
            return this.canVague;
        }

        public void setFieldId(final Long fieldId) {
            this.fieldId = fieldId;
        }

        public void setOptionId(final String optionId) {
            this.optionId = optionId;
        }

        public void setKeyword(final String keyword) {
            this.keyword = keyword;
        }

        public void setCanVague(final Boolean canVague) {
            this.canVague = canVague;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof ProductLibSearchDto.Condition)) return false;
            final ProductLibSearchDto.Condition other = (ProductLibSearchDto.Condition) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$fieldId = this.getFieldId();
            final Object other$fieldId = other.getFieldId();
            if (this$fieldId == null ? other$fieldId != null : !this$fieldId.equals(other$fieldId)) return false;
            final Object this$canVague = this.getCanVague();
            final Object other$canVague = other.getCanVague();
            if (this$canVague == null ? other$canVague != null : !this$canVague.equals(other$canVague)) return false;
            final Object this$optionId = this.getOptionId();
            final Object other$optionId = other.getOptionId();
            if (this$optionId == null ? other$optionId != null : !this$optionId.equals(other$optionId)) return false;
            final Object this$keyword = this.getKeyword();
            final Object other$keyword = other.getKeyword();
            if (this$keyword == null ? other$keyword != null : !this$keyword.equals(other$keyword)) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof ProductLibSearchDto.Condition;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $fieldId = this.getFieldId();
            result = result * PRIME + ($fieldId == null ? 43 : $fieldId.hashCode());
            final Object $canVague = this.getCanVague();
            result = result * PRIME + ($canVague == null ? 43 : $canVague.hashCode());
            final Object $optionId = this.getOptionId();
            result = result * PRIME + ($optionId == null ? 43 : $optionId.hashCode());
            final Object $keyword = this.getKeyword();
            result = result * PRIME + ($keyword == null ? 43 : $keyword.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "ProductLibSearchDto.Condition(fieldId=" + this.getFieldId() + ", optionId=" + this.getOptionId() + ", keyword=" + this.getKeyword() + ", canVague=" + this.getCanVague() + ")";
        }
    }

    public ProductLibSearchDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getPage() {
        return this.page;
    }

    public Integer getSize() {
        return this.size;
    }

    /**
     * 审核状态：-1驳回 0待审核 1通过；null 表示不限
     */
    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    /**
     * 是否上线；null 表示不限
     */
    public Boolean getOnline() {
        return this.online;
    }

    /**
     * 关键词：匹配产品名称或单位名称
     */
    public String getKeyword() {
        return this.keyword;
    }

    /**
     * 维度筛选（官网筛选区/后台筛选），每个字段只支持单选一个选项
     */
    public List<Condition> getConditions() {
        return this.conditions;
    }

    /**
     * 官网排序：top 置顶优先（默认）、latest 最新发布、hot 最多浏览
     */
    public String getSort() {
        return this.sort;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setPage(final Integer page) {
        this.page = page;
    }

    public void setSize(final Integer size) {
        this.size = size;
    }

    /**
     * 审核状态：-1驳回 0待审核 1通过；null 表示不限
     */
    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    /**
     * 是否上线；null 表示不限
     */
    public void setOnline(final Boolean online) {
        this.online = online;
    }

    /**
     * 关键词：匹配产品名称或单位名称
     */
    public void setKeyword(final String keyword) {
        this.keyword = keyword;
    }

    /**
     * 维度筛选（官网筛选区/后台筛选），每个字段只支持单选一个选项
     */
    public void setConditions(final List<Condition> conditions) {
        this.conditions = conditions;
    }

    /**
     * 官网排序：top 置顶优先（默认）、latest 最新发布、hot 最多浏览
     */
    public void setSort(final String sort) {
        this.sort = sort;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProductLibSearchDto)) return false;
        final ProductLibSearchDto other = (ProductLibSearchDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$page = this.getPage();
        final Object other$page = other.getPage();
        if (this$page == null ? other$page != null : !this$page.equals(other$page)) return false;
        final Object this$size = this.getSize();
        final Object other$size = other.getSize();
        if (this$size == null ? other$size != null : !this$size.equals(other$size)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$online = this.getOnline();
        final Object other$online = other.getOnline();
        if (this$online == null ? other$online != null : !this$online.equals(other$online)) return false;
        final Object this$keyword = this.getKeyword();
        final Object other$keyword = other.getKeyword();
        if (this$keyword == null ? other$keyword != null : !this$keyword.equals(other$keyword)) return false;
        final Object this$conditions = this.getConditions();
        final Object other$conditions = other.getConditions();
        if (this$conditions == null ? other$conditions != null : !this$conditions.equals(other$conditions)) return false;
        final Object this$sort = this.getSort();
        final Object other$sort = other.getSort();
        if (this$sort == null ? other$sort != null : !this$sort.equals(other$sort)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProductLibSearchDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $page = this.getPage();
        result = result * PRIME + ($page == null ? 43 : $page.hashCode());
        final Object $size = this.getSize();
        result = result * PRIME + ($size == null ? 43 : $size.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $online = this.getOnline();
        result = result * PRIME + ($online == null ? 43 : $online.hashCode());
        final Object $keyword = this.getKeyword();
        result = result * PRIME + ($keyword == null ? 43 : $keyword.hashCode());
        final Object $conditions = this.getConditions();
        result = result * PRIME + ($conditions == null ? 43 : $conditions.hashCode());
        final Object $sort = this.getSort();
        result = result * PRIME + ($sort == null ? 43 : $sort.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProductLibSearchDto(shId=" + this.getShId() + ", page=" + this.getPage() + ", size=" + this.getSize() + ", auditStatus=" + this.getAuditStatus() + ", online=" + this.getOnline() + ", keyword=" + this.getKeyword() + ", conditions=" + this.getConditions() + ", sort=" + this.getSort() + ")";
    }
}
