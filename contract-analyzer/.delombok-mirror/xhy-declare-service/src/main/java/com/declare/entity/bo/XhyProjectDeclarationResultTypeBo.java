package com.declare.entity.bo;

import com.declare.entity.po.XhyProjectDeclarationResultType;
import com.shy.common.util.SequenceUtils;
import org.springframework.stereotype.Component;
import java.util.Date;

/**
 * <p>
 * 项目申报-评选结果类型表
 * </p>
 *
 * @author
 * @since 2024-02-01
 */
public class XhyProjectDeclarationResultTypeBo extends XhyProjectDeclarationResultType {
    /**
     * 创建
     */
    public void create() {
        Long id = SequenceUtils.getLongSequence();
        Date now = new Date();
        this.setId(id);
        this.setCreateTime(now);
        this.setUpdateTime(now);
    }

    /**
     * 编辑
     */
    public void update() {
        this.setUpdateTime(new Date());
    }

    public XhyProjectDeclarationResultTypeBo() {
    }

    @Override
    public String toString() {
        return "XhyProjectDeclarationResultTypeBo()";
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyProjectDeclarationResultTypeBo)) return false;
        final XhyProjectDeclarationResultTypeBo other = (XhyProjectDeclarationResultTypeBo) o;
        if (!other.canEqual((Object) this)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyProjectDeclarationResultTypeBo;
    }

    @Override
    public int hashCode() {
        final int result = 1;
        return result;
    }
}
