package com.shy.common.bo;

import com.shy.common.process.ProcessUserBo;
import javax.persistence.Transient;

public class ProcessUserInfoBo {
    @Transient
    private Long processId;
    @Transient
    private ProcessUserBo processUserBo;

    public ProcessUserInfoBo() {
    }

    public Long getProcessId() {
        return this.processId;
    }

    public ProcessUserBo getProcessUserBo() {
        return this.processUserBo;
    }

    public void setProcessId(final Long processId) {
        this.processId = processId;
    }

    public void setProcessUserBo(final ProcessUserBo processUserBo) {
        this.processUserBo = processUserBo;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProcessUserInfoBo)) return false;
        final ProcessUserInfoBo other = (ProcessUserInfoBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$processId = this.getProcessId();
        final Object other$processId = other.getProcessId();
        if (this$processId == null ? other$processId != null : !this$processId.equals(other$processId)) return false;
        final Object this$processUserBo = this.getProcessUserBo();
        final Object other$processUserBo = other.getProcessUserBo();
        if (this$processUserBo == null ? other$processUserBo != null : !this$processUserBo.equals(other$processUserBo)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProcessUserInfoBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $processId = this.getProcessId();
        result = result * PRIME + ($processId == null ? 43 : $processId.hashCode());
        final Object $processUserBo = this.getProcessUserBo();
        result = result * PRIME + ($processUserBo == null ? 43 : $processUserBo.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProcessUserInfoBo(processId=" + this.getProcessId() + ", processUserBo=" + this.getProcessUserBo() + ")";
    }
}
