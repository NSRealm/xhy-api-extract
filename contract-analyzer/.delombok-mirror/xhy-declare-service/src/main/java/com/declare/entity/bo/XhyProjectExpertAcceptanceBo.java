package com.declare.entity.bo;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import org.springframework.stereotype.Component;
import com.declare.entity.po.XhyProjectExpertAcceptance;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author
 * @since 2025-09-11
 */
public class XhyProjectExpertAcceptanceBo extends XhyProjectExpertAcceptance {
    @NotEmpty(message = "fields can\'t be null")
    private List<FormFieldBo> fields;
    private String username;

    public XhyProjectExpertAcceptanceBo() {
    }

    public List<FormFieldBo> getFields() {
        return this.fields;
    }

    public String getUsername() {
        return this.username;
    }

    public void setFields(final List<FormFieldBo> fields) {
        this.fields = fields;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyProjectExpertAcceptanceBo)) return false;
        final XhyProjectExpertAcceptanceBo other = (XhyProjectExpertAcceptanceBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$fields = this.getFields();
        final Object other$fields = other.getFields();
        if (this$fields == null ? other$fields != null : !this$fields.equals(other$fields)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyProjectExpertAcceptanceBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $fields = this.getFields();
        result = result * PRIME + ($fields == null ? 43 : $fields.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyProjectExpertAcceptanceBo(fields=" + this.getFields() + ", username=" + this.getUsername() + ")";
    }
}
