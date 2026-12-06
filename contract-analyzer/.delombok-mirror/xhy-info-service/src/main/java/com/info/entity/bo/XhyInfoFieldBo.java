package com.info.entity.bo;

import com.info.entity.po.XhyInfoField;
import com.info.entity.po.XhyInfoFieldOptions;
import org.springframework.stereotype.Component;
import java.util.List;

/**
 * @author 
 * @since 2025-04-09
 */
@Component
public class XhyInfoFieldBo extends XhyInfoField {
    private List<XhyInfoFieldOptions> options;

    public XhyInfoFieldBo() {
    }

    public List<XhyInfoFieldOptions> getOptions() {
        return this.options;
    }

    public void setOptions(final List<XhyInfoFieldOptions> options) {
        this.options = options;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyInfoFieldBo)) return false;
        final XhyInfoFieldBo other = (XhyInfoFieldBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$options = this.getOptions();
        final Object other$options = other.getOptions();
        if (this$options == null ? other$options != null : !this$options.equals(other$options)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyInfoFieldBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $options = this.getOptions();
        result = result * PRIME + ($options == null ? 43 : $options.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyInfoFieldBo(options=" + this.getOptions() + ")";
    }
}
