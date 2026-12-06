package com.shy.db.vo;

import java.util.HashMap;
import java.util.Map;

/**
 * OA 待办列表一次查出的申请主题、模板名称（key 均为 applyId / subjectId）。
 */
public class OaTodoListMeta {
    private Map<Long, String> applySubjectMap = new HashMap<>();
    private Map<Long, String> templateTitleMap = new HashMap<>();

    public OaTodoListMeta() {
    }

    public Map<Long, String> getApplySubjectMap() {
        return this.applySubjectMap;
    }

    public Map<Long, String> getTemplateTitleMap() {
        return this.templateTitleMap;
    }

    public void setApplySubjectMap(final Map<Long, String> applySubjectMap) {
        this.applySubjectMap = applySubjectMap;
    }

    public void setTemplateTitleMap(final Map<Long, String> templateTitleMap) {
        this.templateTitleMap = templateTitleMap;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof OaTodoListMeta)) return false;
        final OaTodoListMeta other = (OaTodoListMeta) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$applySubjectMap = this.getApplySubjectMap();
        final Object other$applySubjectMap = other.getApplySubjectMap();
        if (this$applySubjectMap == null ? other$applySubjectMap != null : !this$applySubjectMap.equals(other$applySubjectMap)) return false;
        final Object this$templateTitleMap = this.getTemplateTitleMap();
        final Object other$templateTitleMap = other.getTemplateTitleMap();
        if (this$templateTitleMap == null ? other$templateTitleMap != null : !this$templateTitleMap.equals(other$templateTitleMap)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof OaTodoListMeta;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $applySubjectMap = this.getApplySubjectMap();
        result = result * PRIME + ($applySubjectMap == null ? 43 : $applySubjectMap.hashCode());
        final Object $templateTitleMap = this.getTemplateTitleMap();
        result = result * PRIME + ($templateTitleMap == null ? 43 : $templateTitleMap.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "OaTodoListMeta(applySubjectMap=" + this.getApplySubjectMap() + ", templateTitleMap=" + this.getTemplateTitleMap() + ")";
    }
}
