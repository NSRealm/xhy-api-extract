package com.shy.common.bo;

import com.shy.common.enums.SubjectEnum;
import java.util.List;

/**
 * @author lxl
 * @Description 业务字段id聚合类
 * @createTime 2025年06月19日 17:06:00
 */
public class BizFormRecordIdComposite {
    private Integer shId;
    private Long userId;
    private Long memberId;
    private Long companyId;
    private Long expertId;
    private List<Long> contactIds;
    /**
     * 表单id
     */
    private Long formId;
    /**
     * 表单答案对应记录主体的id
     */
    private Long recordId;
    /**
     * tab标识 如果传了只取对应tab的字段答案
     */
    private SubjectEnum pageFlag;
    /**
     * 是否只展示用户可见的字段
     */
    private boolean onlyShow;

    BizFormRecordIdComposite(final Integer shId, final Long userId, final Long memberId, final Long companyId, final Long expertId, final List<Long> contactIds, final Long formId, final Long recordId, final SubjectEnum pageFlag, final boolean onlyShow) {
        this.shId = shId;
        this.userId = userId;
        this.memberId = memberId;
        this.companyId = companyId;
        this.expertId = expertId;
        this.contactIds = contactIds;
        this.formId = formId;
        this.recordId = recordId;
        this.pageFlag = pageFlag;
        this.onlyShow = onlyShow;
    }


    public static class BizFormRecordIdCompositeBuilder {
        private Integer shId;
        private Long userId;
        private Long memberId;
        private Long companyId;
        private Long expertId;
        private List<Long> contactIds;
        private Long formId;
        private Long recordId;
        private SubjectEnum pageFlag;
        private boolean onlyShow;

        BizFormRecordIdCompositeBuilder() {
        }

        /**
         * @return {@code this}.
         */
        public BizFormRecordIdComposite.BizFormRecordIdCompositeBuilder shId(final Integer shId) {
            this.shId = shId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public BizFormRecordIdComposite.BizFormRecordIdCompositeBuilder userId(final Long userId) {
            this.userId = userId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public BizFormRecordIdComposite.BizFormRecordIdCompositeBuilder memberId(final Long memberId) {
            this.memberId = memberId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public BizFormRecordIdComposite.BizFormRecordIdCompositeBuilder companyId(final Long companyId) {
            this.companyId = companyId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public BizFormRecordIdComposite.BizFormRecordIdCompositeBuilder expertId(final Long expertId) {
            this.expertId = expertId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public BizFormRecordIdComposite.BizFormRecordIdCompositeBuilder contactIds(final List<Long> contactIds) {
            this.contactIds = contactIds;
            return this;
        }

        /**
         * 表单id
         * @return {@code this}.
         */
        public BizFormRecordIdComposite.BizFormRecordIdCompositeBuilder formId(final Long formId) {
            this.formId = formId;
            return this;
        }

        /**
         * 表单答案对应记录主体的id
         * @return {@code this}.
         */
        public BizFormRecordIdComposite.BizFormRecordIdCompositeBuilder recordId(final Long recordId) {
            this.recordId = recordId;
            return this;
        }

        /**
         * tab标识 如果传了只取对应tab的字段答案
         * @return {@code this}.
         */
        public BizFormRecordIdComposite.BizFormRecordIdCompositeBuilder pageFlag(final SubjectEnum pageFlag) {
            this.pageFlag = pageFlag;
            return this;
        }

        /**
         * 是否只展示用户可见的字段
         * @return {@code this}.
         */
        public BizFormRecordIdComposite.BizFormRecordIdCompositeBuilder onlyShow(final boolean onlyShow) {
            this.onlyShow = onlyShow;
            return this;
        }

        public BizFormRecordIdComposite build() {
            return new BizFormRecordIdComposite(this.shId, this.userId, this.memberId, this.companyId, this.expertId, this.contactIds, this.formId, this.recordId, this.pageFlag, this.onlyShow);
        }

        @Override
        public String toString() {
            return "BizFormRecordIdComposite.BizFormRecordIdCompositeBuilder(shId=" + this.shId + ", userId=" + this.userId + ", memberId=" + this.memberId + ", companyId=" + this.companyId + ", expertId=" + this.expertId + ", contactIds=" + this.contactIds + ", formId=" + this.formId + ", recordId=" + this.recordId + ", pageFlag=" + this.pageFlag + ", onlyShow=" + this.onlyShow + ")";
        }
    }

    public static BizFormRecordIdComposite.BizFormRecordIdCompositeBuilder builder() {
        return new BizFormRecordIdComposite.BizFormRecordIdCompositeBuilder();
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Long getCompanyId() {
        return this.companyId;
    }

    public Long getExpertId() {
        return this.expertId;
    }

    public List<Long> getContactIds() {
        return this.contactIds;
    }

    /**
     * 表单id
     */
    public Long getFormId() {
        return this.formId;
    }

    /**
     * 表单答案对应记录主体的id
     */
    public Long getRecordId() {
        return this.recordId;
    }

    /**
     * tab标识 如果传了只取对应tab的字段答案
     */
    public SubjectEnum getPageFlag() {
        return this.pageFlag;
    }

    /**
     * 是否只展示用户可见的字段
     */
    public boolean isOnlyShow() {
        return this.onlyShow;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    public void setExpertId(final Long expertId) {
        this.expertId = expertId;
    }

    public void setContactIds(final List<Long> contactIds) {
        this.contactIds = contactIds;
    }

    /**
     * 表单id
     */
    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    /**
     * 表单答案对应记录主体的id
     */
    public void setRecordId(final Long recordId) {
        this.recordId = recordId;
    }

    /**
     * tab标识 如果传了只取对应tab的字段答案
     */
    public void setPageFlag(final SubjectEnum pageFlag) {
        this.pageFlag = pageFlag;
    }

    /**
     * 是否只展示用户可见的字段
     */
    public void setOnlyShow(final boolean onlyShow) {
        this.onlyShow = onlyShow;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof BizFormRecordIdComposite)) return false;
        final BizFormRecordIdComposite other = (BizFormRecordIdComposite) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.isOnlyShow() != other.isOnlyShow()) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$expertId = this.getExpertId();
        final Object other$expertId = other.getExpertId();
        if (this$expertId == null ? other$expertId != null : !this$expertId.equals(other$expertId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$recordId = this.getRecordId();
        final Object other$recordId = other.getRecordId();
        if (this$recordId == null ? other$recordId != null : !this$recordId.equals(other$recordId)) return false;
        final Object this$contactIds = this.getContactIds();
        final Object other$contactIds = other.getContactIds();
        if (this$contactIds == null ? other$contactIds != null : !this$contactIds.equals(other$contactIds)) return false;
        final Object this$pageFlag = this.getPageFlag();
        final Object other$pageFlag = other.getPageFlag();
        if (this$pageFlag == null ? other$pageFlag != null : !this$pageFlag.equals(other$pageFlag)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof BizFormRecordIdComposite;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + (this.isOnlyShow() ? 79 : 97);
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $expertId = this.getExpertId();
        result = result * PRIME + ($expertId == null ? 43 : $expertId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $recordId = this.getRecordId();
        result = result * PRIME + ($recordId == null ? 43 : $recordId.hashCode());
        final Object $contactIds = this.getContactIds();
        result = result * PRIME + ($contactIds == null ? 43 : $contactIds.hashCode());
        final Object $pageFlag = this.getPageFlag();
        result = result * PRIME + ($pageFlag == null ? 43 : $pageFlag.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "BizFormRecordIdComposite(shId=" + this.getShId() + ", userId=" + this.getUserId() + ", memberId=" + this.getMemberId() + ", companyId=" + this.getCompanyId() + ", expertId=" + this.getExpertId() + ", contactIds=" + this.getContactIds() + ", formId=" + this.getFormId() + ", recordId=" + this.getRecordId() + ", pageFlag=" + this.getPageFlag() + ", onlyShow=" + this.isOnlyShow() + ")";
    }
}
