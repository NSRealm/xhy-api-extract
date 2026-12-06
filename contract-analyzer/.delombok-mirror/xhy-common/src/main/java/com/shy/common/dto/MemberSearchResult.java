package com.shy.common.dto;

import com.shy.common.vo.MemberListItem;
import java.util.List;
import java.util.Map;

/**
 * 会员搜索结果DTO
 */
public class MemberSearchResult {
    /**
     * 会员列表
     */
    private List<MemberSearchResultItem> members;
    /**
     * 总记录数
     */
    private Long total;
    /**
     * 当前页码
     */
    private Integer pageNum;
    /**
     * 每页大小
     */
    private Integer pageSize;
    /**
     * 总页数
     */
    private Integer totalPages;


    public static class MemberSearchResultItem {
        /**
         * 会员ID
         */
        private Long id;
        /**
         * shId
         */
        private Integer shId;
        /**
         * 动态表单字段（用于高亮显示）
         */
        private List<FieldAnswer> formFields;

        public MemberSearchResultItem() {
        }

        /**
         * 会员ID
         */
        public Long getId() {
            return this.id;
        }

        /**
         * shId
         */
        public Integer getShId() {
            return this.shId;
        }

        /**
         * 动态表单字段（用于高亮显示）
         */
        public List<FieldAnswer> getFormFields() {
            return this.formFields;
        }

        /**
         * 会员ID
         */
        public void setId(final Long id) {
            this.id = id;
        }

        /**
         * shId
         */
        public void setShId(final Integer shId) {
            this.shId = shId;
        }

        /**
         * 动态表单字段（用于高亮显示）
         */
        public void setFormFields(final List<FieldAnswer> formFields) {
            this.formFields = formFields;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof MemberSearchResult.MemberSearchResultItem)) return false;
            final MemberSearchResult.MemberSearchResultItem other = (MemberSearchResult.MemberSearchResultItem) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$id = this.getId();
            final Object other$id = other.getId();
            if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
            final Object this$shId = this.getShId();
            final Object other$shId = other.getShId();
            if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
            final Object this$formFields = this.getFormFields();
            final Object other$formFields = other.getFormFields();
            if (this$formFields == null ? other$formFields != null : !this$formFields.equals(other$formFields)) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof MemberSearchResult.MemberSearchResultItem;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $id = this.getId();
            result = result * PRIME + ($id == null ? 43 : $id.hashCode());
            final Object $shId = this.getShId();
            result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
            final Object $formFields = this.getFormFields();
            result = result * PRIME + ($formFields == null ? 43 : $formFields.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "MemberSearchResult.MemberSearchResultItem(id=" + this.getId() + ", shId=" + this.getShId() + ", formFields=" + this.getFormFields() + ")";
        }
    }


    public static class FieldAnswer {
        /**
         * 字段名称
         */
        private String fieldName;
        /**
         * 字段值
         */
        private String value;

        public FieldAnswer() {
        }

        public String getFieldName() {
            return this.fieldName;
        }

        public String getValue() {
            return this.value;
        }

        public void setFieldName(final String fieldName) {
            this.fieldName = fieldName;
        }

        public void setValue(final String value) {
            this.value = value;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof MemberSearchResult.FieldAnswer)) return false;
            final MemberSearchResult.FieldAnswer other = (MemberSearchResult.FieldAnswer) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$fieldName = this.getFieldName();
            final Object other$fieldName = other.getFieldName();
            if (this$fieldName == null ? other$fieldName != null : !this$fieldName.equals(other$fieldName)) return false;
            final Object this$value = this.getValue();
            final Object other$value = other.getValue();
            if (this$value == null ? other$value != null : !this$value.equals(other$value)) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof MemberSearchResult.FieldAnswer;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $fieldName = this.getFieldName();
            result = result * PRIME + ($fieldName == null ? 43 : $fieldName.hashCode());
            final Object $value = this.getValue();
            result = result * PRIME + ($value == null ? 43 : $value.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "MemberSearchResult.FieldAnswer(fieldName=" + this.getFieldName() + ", value=" + this.getValue() + ")";
        }
    }

    public MemberSearchResult() {
    }

    /**
     * 会员列表
     */
    public List<MemberSearchResultItem> getMembers() {
        return this.members;
    }

    /**
     * 总记录数
     */
    public Long getTotal() {
        return this.total;
    }

    /**
     * 当前页码
     */
    public Integer getPageNum() {
        return this.pageNum;
    }

    /**
     * 每页大小
     */
    public Integer getPageSize() {
        return this.pageSize;
    }

    /**
     * 总页数
     */
    public Integer getTotalPages() {
        return this.totalPages;
    }

    /**
     * 会员列表
     */
    public void setMembers(final List<MemberSearchResultItem> members) {
        this.members = members;
    }

    /**
     * 总记录数
     */
    public void setTotal(final Long total) {
        this.total = total;
    }

    /**
     * 当前页码
     */
    public void setPageNum(final Integer pageNum) {
        this.pageNum = pageNum;
    }

    /**
     * 每页大小
     */
    public void setPageSize(final Integer pageSize) {
        this.pageSize = pageSize;
    }

    /**
     * 总页数
     */
    public void setTotalPages(final Integer totalPages) {
        this.totalPages = totalPages;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberSearchResult)) return false;
        final MemberSearchResult other = (MemberSearchResult) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$total = this.getTotal();
        final Object other$total = other.getTotal();
        if (this$total == null ? other$total != null : !this$total.equals(other$total)) return false;
        final Object this$pageNum = this.getPageNum();
        final Object other$pageNum = other.getPageNum();
        if (this$pageNum == null ? other$pageNum != null : !this$pageNum.equals(other$pageNum)) return false;
        final Object this$pageSize = this.getPageSize();
        final Object other$pageSize = other.getPageSize();
        if (this$pageSize == null ? other$pageSize != null : !this$pageSize.equals(other$pageSize)) return false;
        final Object this$totalPages = this.getTotalPages();
        final Object other$totalPages = other.getTotalPages();
        if (this$totalPages == null ? other$totalPages != null : !this$totalPages.equals(other$totalPages)) return false;
        final Object this$members = this.getMembers();
        final Object other$members = other.getMembers();
        if (this$members == null ? other$members != null : !this$members.equals(other$members)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberSearchResult;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $total = this.getTotal();
        result = result * PRIME + ($total == null ? 43 : $total.hashCode());
        final Object $pageNum = this.getPageNum();
        result = result * PRIME + ($pageNum == null ? 43 : $pageNum.hashCode());
        final Object $pageSize = this.getPageSize();
        result = result * PRIME + ($pageSize == null ? 43 : $pageSize.hashCode());
        final Object $totalPages = this.getTotalPages();
        result = result * PRIME + ($totalPages == null ? 43 : $totalPages.hashCode());
        final Object $members = this.getMembers();
        result = result * PRIME + ($members == null ? 43 : $members.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberSearchResult(members=" + this.getMembers() + ", total=" + this.getTotal() + ", pageNum=" + this.getPageNum() + ", pageSize=" + this.getPageSize() + ", totalPages=" + this.getTotalPages() + ")";
    }
}
