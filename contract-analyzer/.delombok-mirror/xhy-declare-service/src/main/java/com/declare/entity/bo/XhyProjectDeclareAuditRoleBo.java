package com.declare.entity.bo;

import com.declare.entity.po.XhyProjectDeclareAuditRole;
import com.shy.common.util.SequenceUtils;
import java.util.Date;

/**
 * 项目申报评审角色权限业务对象
 */
public class XhyProjectDeclareAuditRoleBo extends XhyProjectDeclareAuditRole {
    /**
     * 创建
     */
    public void create() {
        Long id = SequenceUtils.getLongSequence();
        Date now = new Date();
        this.setId(id);
        this.setCreateTime(now);
        this.setUpdateTime(now);
        this.setDeleted(Boolean.FALSE);
    }

    /**
     * 更新
     */
    public void update() {
        this.setUpdateTime(new Date());
    }

    public XhyProjectDeclareAuditRoleBo() {
    }

    @Override
    public String toString() {
        return "XhyProjectDeclareAuditRoleBo()";
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyProjectDeclareAuditRoleBo)) return false;
        final XhyProjectDeclareAuditRoleBo other = (XhyProjectDeclareAuditRoleBo) o;
        if (!other.canEqual((Object) this)) return false;
        if (!super.equals(o)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyProjectDeclareAuditRoleBo;
    }

    @Override
    public int hashCode() {
        final int result = super.hashCode();
        return result;
    }
}
