package com.shy.superAdmin.xinchacha.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "信查查域名验证记录")
public class XinChaChaValidationValue {
    @Schema(description = "主机记录")
    private String host;
    @Schema(description = "记录类型，TXT 或 CNAME")
    private String type;
    @Schema(description = "记录值")
    private String value;

    public XinChaChaValidationValue() {
    }

    public String getHost() {
        return this.host;
    }

    public String getType() {
        return this.type;
    }

    public String getValue() {
        return this.value;
    }

    public void setHost(final String host) {
        this.host = host;
    }

    public void setType(final String type) {
        this.type = type;
    }

    public void setValue(final String value) {
        this.value = value;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XinChaChaValidationValue)) return false;
        final XinChaChaValidationValue other = (XinChaChaValidationValue) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$host = this.getHost();
        final Object other$host = other.getHost();
        if (this$host == null ? other$host != null : !this$host.equals(other$host)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$value = this.getValue();
        final Object other$value = other.getValue();
        if (this$value == null ? other$value != null : !this$value.equals(other$value)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XinChaChaValidationValue;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $host = this.getHost();
        result = result * PRIME + ($host == null ? 43 : $host.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $value = this.getValue();
        result = result * PRIME + ($value == null ? 43 : $value.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XinChaChaValidationValue(host=" + this.getHost() + ", type=" + this.getType() + ", value=" + this.getValue() + ")";
    }
}
