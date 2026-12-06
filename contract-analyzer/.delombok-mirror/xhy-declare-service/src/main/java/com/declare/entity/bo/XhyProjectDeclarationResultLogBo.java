package com.declare.entity.bo;

import com.declare.entity.po.XhyProjectDeclarationResultLog;
import com.shy.common.util.SequenceUtils;
import java.util.Date;

/**
 * 评审结果记录业务对象
 */
public class XhyProjectDeclarationResultLogBo extends XhyProjectDeclarationResultLog {
    private Long processId;
    private String resultTypeName;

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
     * 编辑
     */
    public void update() {
        this.setUpdateTime(new Date());
    }

    public XhyProjectDeclarationResultLogBo() {
    }

    public Long getProcessId() {
        return this.processId;
    }

    public String getResultTypeName() {
        return this.resultTypeName;
    }

    public void setProcessId(final Long processId) {
        this.processId = processId;
    }

    public void setResultTypeName(final String resultTypeName) {
        this.resultTypeName = resultTypeName;
    }

    @Override
    public String toString() {
        return "XhyProjectDeclarationResultLogBo(processId=" + this.getProcessId() + ", resultTypeName=" + this.getResultTypeName() + ")";
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyProjectDeclarationResultLogBo)) return false;
        final XhyProjectDeclarationResultLogBo other = (XhyProjectDeclarationResultLogBo) o;
        if (!other.canEqual((Object) this)) return false;
        if (!super.equals(o)) return false;
        final Object this$processId = this.getProcessId();
        final Object other$processId = other.getProcessId();
        if (this$processId == null ? other$processId != null : !this$processId.equals(other$processId)) return false;
        final Object this$resultTypeName = this.getResultTypeName();
        final Object other$resultTypeName = other.getResultTypeName();
        if (this$resultTypeName == null ? other$resultTypeName != null : !this$resultTypeName.equals(other$resultTypeName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyProjectDeclarationResultLogBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = super.hashCode();
        final Object $processId = this.getProcessId();
        result = result * PRIME + ($processId == null ? 43 : $processId.hashCode());
        final Object $resultTypeName = this.getResultTypeName();
        result = result * PRIME + ($resultTypeName == null ? 43 : $resultTypeName.hashCode());
        return result;
    }
}
