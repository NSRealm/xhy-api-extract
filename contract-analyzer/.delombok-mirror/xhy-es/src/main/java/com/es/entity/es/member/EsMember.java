package com.es.entity.es.member;

import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;
import java.util.List;

/**
 * ES会员实体类
 * 用于会员搜索功能
 */
@Document(indexName = "#{@esAttribute.memberIndex}")
public class EsMember {
    /**
     * 会员ID
     */
    @Field(type = FieldType.Long)
    private Long id;
    /**
     * shId
     */
    @Field(type = FieldType.Integer)
    private Integer shId;
    /**
     * 动态表单字段（用于高亮显示）
     */
    @Field(type = FieldType.Nested)
    private List<EsMemberField> formFields;


    public static class EsMemberBuilder {
        private Long id;
        private Integer shId;
        private List<EsMemberField> formFields;

        EsMemberBuilder() {
        }

        /**
         * 会员ID
         * @return {@code this}.
         */
        public EsMember.EsMemberBuilder id(final Long id) {
            this.id = id;
            return this;
        }

        /**
         * shId
         * @return {@code this}.
         */
        public EsMember.EsMemberBuilder shId(final Integer shId) {
            this.shId = shId;
            return this;
        }

        /**
         * 动态表单字段（用于高亮显示）
         * @return {@code this}.
         */
        public EsMember.EsMemberBuilder formFields(final List<EsMemberField> formFields) {
            this.formFields = formFields;
            return this;
        }

        public EsMember build() {
            return new EsMember(this.id, this.shId, this.formFields);
        }

        @Override
        public String toString() {
            return "EsMember.EsMemberBuilder(id=" + this.id + ", shId=" + this.shId + ", formFields=" + this.formFields + ")";
        }
    }

    public static EsMember.EsMemberBuilder builder() {
        return new EsMember.EsMemberBuilder();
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
    public List<EsMemberField> getFormFields() {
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
    public void setFormFields(final List<EsMemberField> formFields) {
        this.formFields = formFields;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof EsMember)) return false;
        final EsMember other = (EsMember) o;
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
        return other instanceof EsMember;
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
        return "EsMember(id=" + this.getId() + ", shId=" + this.getShId() + ", formFields=" + this.getFormFields() + ")";
    }

    public EsMember(final Long id, final Integer shId, final List<EsMemberField> formFields) {
        this.id = id;
        this.shId = shId;
        this.formFields = formFields;
    }

    public EsMember() {
    }
}
