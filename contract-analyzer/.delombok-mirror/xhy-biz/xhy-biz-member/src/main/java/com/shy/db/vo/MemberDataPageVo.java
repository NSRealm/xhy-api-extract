package com.shy.db.vo;

import com.shy.common.dto.SimpleFormAnswer;
import java.io.Serializable;
import java.util.List;

/**
 * 会员数据分页出参（open/ai/stat/memberData）。
 * <p>
 * 一行 = 一个会员：几个关键 id + **该会员在会员表单上的全部字段答案**（脱敏后）。
 * 服务端**不做**分组/汇总/口径计算 —— 清洗与分析全部由外部 agent 工具执行（需求方口径，设计说明书 §6 v2）。
 */
public class MemberDataPageVo implements Serializable {
    /**
     * 命中总数（不含分页）
     */
    private Integer total = 0;
    private Integer page = 1;
    private Integer size = 0;
    /**
     * 数据版本：用于 agent 侧**客户端缓存**的有效性校验 ——
     * 由会员表（max id/行数/max update_time）与会员表单答案表 max(update_time) 组成；
     * 下次分析前先调 `open/ai/stat/dataVersion` 比对，一致即可直接用本地缓存、无需重拉。
     */
    private String dataVersion;
    private List<Row> rows;
    private static final long serialVersionUID = 1L;


    /**
     * 单个会员一行
     */
    public static class Row implements Serializable {
        private Long memberId;
        private Long userId;
        private Long companyId;
        /**
         * 被脱敏/隐藏的字段名列表（agent 据此说明"哪些字段已做脱敏"，避免复述敏感信息）。
         * 由 `FieldValueMasker.strategyOf` 的**字段级**策略得出，与答案里实际处理过的字段一致。
         */
        private List<String> maskedFields;
        /**
         * 会员表单答案：**复用 `SimpleFormAnswer`**（页 → 字段 → 答案项，与控制台表单展示同构）。
         * 取数复用既有批量链路 `MemberFormService#fillMemberListFieldAnswers`；
         * 脱敏在组装时以**严格模式**统一执行（`FieldValueMasker`：字段级策略 + 幂等 + 格式归一）。
         */
        private SimpleFormAnswer formAnswer;
        private static final long serialVersionUID = 1L;

        public Row() {
        }

        public Long getMemberId() {
            return this.memberId;
        }

        public Long getUserId() {
            return this.userId;
        }

        public Long getCompanyId() {
            return this.companyId;
        }

        public List<String> getMaskedFields() {
            return this.maskedFields;
        }

        public SimpleFormAnswer getFormAnswer() {
            return this.formAnswer;
        }

        public void setMemberId(final Long memberId) {
            this.memberId = memberId;
        }

        public void setUserId(final Long userId) {
            this.userId = userId;
        }

        public void setCompanyId(final Long companyId) {
            this.companyId = companyId;
        }

        public void setMaskedFields(final List<String> maskedFields) {
            this.maskedFields = maskedFields;
        }

        public void setFormAnswer(final SimpleFormAnswer formAnswer) {
            this.formAnswer = formAnswer;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof MemberDataPageVo.Row)) return false;
            final MemberDataPageVo.Row other = (MemberDataPageVo.Row) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$memberId = this.getMemberId();
            final Object other$memberId = other.getMemberId();
            if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
            final Object this$userId = this.getUserId();
            final Object other$userId = other.getUserId();
            if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
            final Object this$companyId = this.getCompanyId();
            final Object other$companyId = other.getCompanyId();
            if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
            final Object this$maskedFields = this.getMaskedFields();
            final Object other$maskedFields = other.getMaskedFields();
            if (this$maskedFields == null ? other$maskedFields != null : !this$maskedFields.equals(other$maskedFields)) return false;
            final Object this$formAnswer = this.getFormAnswer();
            final Object other$formAnswer = other.getFormAnswer();
            if (this$formAnswer == null ? other$formAnswer != null : !this$formAnswer.equals(other$formAnswer)) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof MemberDataPageVo.Row;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $memberId = this.getMemberId();
            result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
            final Object $userId = this.getUserId();
            result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
            final Object $companyId = this.getCompanyId();
            result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
            final Object $maskedFields = this.getMaskedFields();
            result = result * PRIME + ($maskedFields == null ? 43 : $maskedFields.hashCode());
            final Object $formAnswer = this.getFormAnswer();
            result = result * PRIME + ($formAnswer == null ? 43 : $formAnswer.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "MemberDataPageVo.Row(memberId=" + this.getMemberId() + ", userId=" + this.getUserId() + ", companyId=" + this.getCompanyId() + ", maskedFields=" + this.getMaskedFields() + ", formAnswer=" + this.getFormAnswer() + ")";
        }
    }

    public MemberDataPageVo() {
    }

    /**
     * 命中总数（不含分页）
     */
    public Integer getTotal() {
        return this.total;
    }

    public Integer getPage() {
        return this.page;
    }

    public Integer getSize() {
        return this.size;
    }

    /**
     * 数据版本：用于 agent 侧**客户端缓存**的有效性校验 ——
     * 由会员表（max id/行数/max update_time）与会员表单答案表 max(update_time) 组成；
     * 下次分析前先调 `open/ai/stat/dataVersion` 比对，一致即可直接用本地缓存、无需重拉。
     */
    public String getDataVersion() {
        return this.dataVersion;
    }

    public List<Row> getRows() {
        return this.rows;
    }

    /**
     * 命中总数（不含分页）
     */
    public void setTotal(final Integer total) {
        this.total = total;
    }

    public void setPage(final Integer page) {
        this.page = page;
    }

    public void setSize(final Integer size) {
        this.size = size;
    }

    /**
     * 数据版本：用于 agent 侧**客户端缓存**的有效性校验 ——
     * 由会员表（max id/行数/max update_time）与会员表单答案表 max(update_time) 组成；
     * 下次分析前先调 `open/ai/stat/dataVersion` 比对，一致即可直接用本地缓存、无需重拉。
     */
    public void setDataVersion(final String dataVersion) {
        this.dataVersion = dataVersion;
    }

    public void setRows(final List<Row> rows) {
        this.rows = rows;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberDataPageVo)) return false;
        final MemberDataPageVo other = (MemberDataPageVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$total = this.getTotal();
        final Object other$total = other.getTotal();
        if (this$total == null ? other$total != null : !this$total.equals(other$total)) return false;
        final Object this$page = this.getPage();
        final Object other$page = other.getPage();
        if (this$page == null ? other$page != null : !this$page.equals(other$page)) return false;
        final Object this$size = this.getSize();
        final Object other$size = other.getSize();
        if (this$size == null ? other$size != null : !this$size.equals(other$size)) return false;
        final Object this$dataVersion = this.getDataVersion();
        final Object other$dataVersion = other.getDataVersion();
        if (this$dataVersion == null ? other$dataVersion != null : !this$dataVersion.equals(other$dataVersion)) return false;
        final Object this$rows = this.getRows();
        final Object other$rows = other.getRows();
        if (this$rows == null ? other$rows != null : !this$rows.equals(other$rows)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberDataPageVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $total = this.getTotal();
        result = result * PRIME + ($total == null ? 43 : $total.hashCode());
        final Object $page = this.getPage();
        result = result * PRIME + ($page == null ? 43 : $page.hashCode());
        final Object $size = this.getSize();
        result = result * PRIME + ($size == null ? 43 : $size.hashCode());
        final Object $dataVersion = this.getDataVersion();
        result = result * PRIME + ($dataVersion == null ? 43 : $dataVersion.hashCode());
        final Object $rows = this.getRows();
        result = result * PRIME + ($rows == null ? 43 : $rows.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberDataPageVo(total=" + this.getTotal() + ", page=" + this.getPage() + ", size=" + this.getSize() + ", dataVersion=" + this.getDataVersion() + ", rows=" + this.getRows() + ")";
    }
}
