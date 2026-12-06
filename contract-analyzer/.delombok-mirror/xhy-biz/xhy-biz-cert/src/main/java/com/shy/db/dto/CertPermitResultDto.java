package com.shy.db.dto;

import com.shy.common.bo.FormAnswerItem;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author zhaoli
 */
public class CertPermitResultDto {
    @NotNull(message = "memberCertId不能为空")
    private Long memberCertId;
    @NotNull(message = "answer不能为空")
    private List<FormAnswerItem> answer;

    public CertPermitResultDto() {
    }

    public Long getMemberCertId() {
        return this.memberCertId;
    }

    public List<FormAnswerItem> getAnswer() {
        return this.answer;
    }

    public void setMemberCertId(final Long memberCertId) {
        this.memberCertId = memberCertId;
    }

    public void setAnswer(final List<FormAnswerItem> answer) {
        this.answer = answer;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CertPermitResultDto)) return false;
        final CertPermitResultDto other = (CertPermitResultDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$memberCertId = this.getMemberCertId();
        final Object other$memberCertId = other.getMemberCertId();
        if (this$memberCertId == null ? other$memberCertId != null : !this$memberCertId.equals(other$memberCertId)) return false;
        final Object this$answer = this.getAnswer();
        final Object other$answer = other.getAnswer();
        if (this$answer == null ? other$answer != null : !this$answer.equals(other$answer)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CertPermitResultDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $memberCertId = this.getMemberCertId();
        result = result * PRIME + ($memberCertId == null ? 43 : $memberCertId.hashCode());
        final Object $answer = this.getAnswer();
        result = result * PRIME + ($answer == null ? 43 : $answer.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CertPermitResultDto(memberCertId=" + this.getMemberCertId() + ", answer=" + this.getAnswer() + ")";
    }
}
