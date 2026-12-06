package com.declare.entity.bo;

import org.springframework.stereotype.Component;
import com.declare.entity.po.XhyProjectDeclareRecordUser;

/**
 * @author
 * @since 2024-02-22
 */
public class XhyProjectDeclareRecordUserBo extends XhyProjectDeclareRecordUser {
    public String uniqueKey() {
        return null2Empty(getUsername()) + null2Empty(getMobile());
    }

    private String null2Empty(String username) {
        return username == null ? "" : username;
    }

    public XhyProjectDeclareRecordUserBo() {
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyProjectDeclareRecordUserBo)) return false;
        final XhyProjectDeclareRecordUserBo other = (XhyProjectDeclareRecordUserBo) o;
        if (!other.canEqual((Object) this)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyProjectDeclareRecordUserBo;
    }

    @Override
    public int hashCode() {
        final int result = 1;
        return result;
    }

    @Override
    public String toString() {
        return "XhyProjectDeclareRecordUserBo()";
    }
}
