package com.declare.entity.vo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 申报字段映射可选项
 */
public class DeclareFieldMappingOptionsVo implements Serializable {
    private Integer pageFlag;
    private String currentProperty;
    private Long currentRefId;
    private List<BizProperty> bizProperties = new ArrayList<>();
    private String poolGroupName;
    private List<PoolField> poolFields = new ArrayList<>();


    public static class BizProperty implements Serializable {
        private String value;
        private String label;

        public BizProperty() {
        }

        public String getValue() {
            return this.value;
        }

        public String getLabel() {
            return this.label;
        }

        public void setValue(final String value) {
            this.value = value;
        }

        public void setLabel(final String label) {
            this.label = label;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof DeclareFieldMappingOptionsVo.BizProperty)) return false;
            final DeclareFieldMappingOptionsVo.BizProperty other = (DeclareFieldMappingOptionsVo.BizProperty) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$value = this.getValue();
            final Object other$value = other.getValue();
            if (this$value == null ? other$value != null : !this$value.equals(other$value)) return false;
            final Object this$label = this.getLabel();
            final Object other$label = other.getLabel();
            if (this$label == null ? other$label != null : !this$label.equals(other$label)) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof DeclareFieldMappingOptionsVo.BizProperty;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $value = this.getValue();
            result = result * PRIME + ($value == null ? 43 : $value.hashCode());
            final Object $label = this.getLabel();
            result = result * PRIME + ($label == null ? 43 : $label.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "DeclareFieldMappingOptionsVo.BizProperty(value=" + this.getValue() + ", label=" + this.getLabel() + ")";
        }
    }


    public static class PoolField implements Serializable {
        private Long id;
        private String fieldName;
        private String fieldProperty;

        public PoolField() {
        }

        public Long getId() {
            return this.id;
        }

        public String getFieldName() {
            return this.fieldName;
        }

        public String getFieldProperty() {
            return this.fieldProperty;
        }

        public void setId(final Long id) {
            this.id = id;
        }

        public void setFieldName(final String fieldName) {
            this.fieldName = fieldName;
        }

        public void setFieldProperty(final String fieldProperty) {
            this.fieldProperty = fieldProperty;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof DeclareFieldMappingOptionsVo.PoolField)) return false;
            final DeclareFieldMappingOptionsVo.PoolField other = (DeclareFieldMappingOptionsVo.PoolField) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$id = this.getId();
            final Object other$id = other.getId();
            if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
            final Object this$fieldName = this.getFieldName();
            final Object other$fieldName = other.getFieldName();
            if (this$fieldName == null ? other$fieldName != null : !this$fieldName.equals(other$fieldName)) return false;
            final Object this$fieldProperty = this.getFieldProperty();
            final Object other$fieldProperty = other.getFieldProperty();
            if (this$fieldProperty == null ? other$fieldProperty != null : !this$fieldProperty.equals(other$fieldProperty)) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof DeclareFieldMappingOptionsVo.PoolField;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $id = this.getId();
            result = result * PRIME + ($id == null ? 43 : $id.hashCode());
            final Object $fieldName = this.getFieldName();
            result = result * PRIME + ($fieldName == null ? 43 : $fieldName.hashCode());
            final Object $fieldProperty = this.getFieldProperty();
            result = result * PRIME + ($fieldProperty == null ? 43 : $fieldProperty.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "DeclareFieldMappingOptionsVo.PoolField(id=" + this.getId() + ", fieldName=" + this.getFieldName() + ", fieldProperty=" + this.getFieldProperty() + ")";
        }
    }

    public DeclareFieldMappingOptionsVo() {
    }

    public Integer getPageFlag() {
        return this.pageFlag;
    }

    public String getCurrentProperty() {
        return this.currentProperty;
    }

    public Long getCurrentRefId() {
        return this.currentRefId;
    }

    public List<BizProperty> getBizProperties() {
        return this.bizProperties;
    }

    public String getPoolGroupName() {
        return this.poolGroupName;
    }

    public List<PoolField> getPoolFields() {
        return this.poolFields;
    }

    public void setPageFlag(final Integer pageFlag) {
        this.pageFlag = pageFlag;
    }

    public void setCurrentProperty(final String currentProperty) {
        this.currentProperty = currentProperty;
    }

    public void setCurrentRefId(final Long currentRefId) {
        this.currentRefId = currentRefId;
    }

    public void setBizProperties(final List<BizProperty> bizProperties) {
        this.bizProperties = bizProperties;
    }

    public void setPoolGroupName(final String poolGroupName) {
        this.poolGroupName = poolGroupName;
    }

    public void setPoolFields(final List<PoolField> poolFields) {
        this.poolFields = poolFields;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DeclareFieldMappingOptionsVo)) return false;
        final DeclareFieldMappingOptionsVo other = (DeclareFieldMappingOptionsVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$pageFlag = this.getPageFlag();
        final Object other$pageFlag = other.getPageFlag();
        if (this$pageFlag == null ? other$pageFlag != null : !this$pageFlag.equals(other$pageFlag)) return false;
        final Object this$currentRefId = this.getCurrentRefId();
        final Object other$currentRefId = other.getCurrentRefId();
        if (this$currentRefId == null ? other$currentRefId != null : !this$currentRefId.equals(other$currentRefId)) return false;
        final Object this$currentProperty = this.getCurrentProperty();
        final Object other$currentProperty = other.getCurrentProperty();
        if (this$currentProperty == null ? other$currentProperty != null : !this$currentProperty.equals(other$currentProperty)) return false;
        final Object this$bizProperties = this.getBizProperties();
        final Object other$bizProperties = other.getBizProperties();
        if (this$bizProperties == null ? other$bizProperties != null : !this$bizProperties.equals(other$bizProperties)) return false;
        final Object this$poolGroupName = this.getPoolGroupName();
        final Object other$poolGroupName = other.getPoolGroupName();
        if (this$poolGroupName == null ? other$poolGroupName != null : !this$poolGroupName.equals(other$poolGroupName)) return false;
        final Object this$poolFields = this.getPoolFields();
        final Object other$poolFields = other.getPoolFields();
        if (this$poolFields == null ? other$poolFields != null : !this$poolFields.equals(other$poolFields)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DeclareFieldMappingOptionsVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $pageFlag = this.getPageFlag();
        result = result * PRIME + ($pageFlag == null ? 43 : $pageFlag.hashCode());
        final Object $currentRefId = this.getCurrentRefId();
        result = result * PRIME + ($currentRefId == null ? 43 : $currentRefId.hashCode());
        final Object $currentProperty = this.getCurrentProperty();
        result = result * PRIME + ($currentProperty == null ? 43 : $currentProperty.hashCode());
        final Object $bizProperties = this.getBizProperties();
        result = result * PRIME + ($bizProperties == null ? 43 : $bizProperties.hashCode());
        final Object $poolGroupName = this.getPoolGroupName();
        result = result * PRIME + ($poolGroupName == null ? 43 : $poolGroupName.hashCode());
        final Object $poolFields = this.getPoolFields();
        result = result * PRIME + ($poolFields == null ? 43 : $poolFields.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DeclareFieldMappingOptionsVo(pageFlag=" + this.getPageFlag() + ", currentProperty=" + this.getCurrentProperty() + ", currentRefId=" + this.getCurrentRefId() + ", bizProperties=" + this.getBizProperties() + ", poolGroupName=" + this.getPoolGroupName() + ", poolFields=" + this.getPoolFields() + ")";
    }
}
