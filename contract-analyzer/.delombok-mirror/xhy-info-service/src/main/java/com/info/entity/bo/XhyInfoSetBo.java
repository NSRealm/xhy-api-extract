package com.info.entity.bo;

import com.info.bo.InfoSetVo;
import com.info.entity.po.XhyInfoSet;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Map;

/**
 * @author 
 * @since 2025-04-09
 */
@Component
public class XhyInfoSetBo extends XhyInfoSet {
    private List<InfoSetVo> result;

    public XhyInfoSetBo() {
    }

    public List<InfoSetVo> getResult() {
        return this.result;
    }

    public void setResult(final List<InfoSetVo> result) {
        this.result = result;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyInfoSetBo)) return false;
        final XhyInfoSetBo other = (XhyInfoSetBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$result = this.getResult();
        final Object other$result = other.getResult();
        if (this$result == null ? other$result != null : !this$result.equals(other$result)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyInfoSetBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $result = this.getResult();
        result = result * PRIME + ($result == null ? 43 : $result.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyInfoSetBo(result=" + this.getResult() + ")";
    }
}
