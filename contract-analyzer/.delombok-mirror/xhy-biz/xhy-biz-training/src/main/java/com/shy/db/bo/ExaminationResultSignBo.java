package com.shy.db.bo;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

public class ExaminationResultSignBo {
    @NotNull
    private Long resultId;
    @NotBlank
    @Size(max = 500)
    private String signPic;

    public ExaminationResultSignBo() {
    }

    public Long getResultId() {
        return this.resultId;
    }

    public String getSignPic() {
        return this.signPic;
    }

    public void setResultId(final Long resultId) {
        this.resultId = resultId;
    }

    public void setSignPic(final String signPic) {
        this.signPic = signPic;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ExaminationResultSignBo)) return false;
        final ExaminationResultSignBo other = (ExaminationResultSignBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$resultId = this.getResultId();
        final Object other$resultId = other.getResultId();
        if (this$resultId == null ? other$resultId != null : !this$resultId.equals(other$resultId)) return false;
        final Object this$signPic = this.getSignPic();
        final Object other$signPic = other.getSignPic();
        if (this$signPic == null ? other$signPic != null : !this$signPic.equals(other$signPic)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ExaminationResultSignBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $resultId = this.getResultId();
        result = result * PRIME + ($resultId == null ? 43 : $resultId.hashCode());
        final Object $signPic = this.getSignPic();
        result = result * PRIME + ($signPic == null ? 43 : $signPic.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ExaminationResultSignBo(resultId=" + this.getResultId() + ", signPic=" + this.getSignPic() + ")";
    }
}
