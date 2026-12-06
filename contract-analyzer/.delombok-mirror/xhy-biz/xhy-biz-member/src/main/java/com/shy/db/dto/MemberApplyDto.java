package com.shy.db.dto;

import com.shy.common.bo.FormFieldBo;
import com.shy.db.entity.XhyMemberApply;
import com.shy.common.vo.AnswerVo;
import org.springframework.validation.annotation.Validated;
import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author lxl
 * @Description 入会申请dto
 * @createTime 2024年01月24日 17:45:00
 */
public class MemberApplyDto {
    @Valid
    private XhyMemberApply memberApply;
    @NotEmpty(message = "提交表单不能为空")
    private List<FormFieldBo> formAnswers;
    @NotNull(message = "userId不能为空")
    private Long userId;
    private Long shareUser;

    public MemberApplyDto() {
    }

    public XhyMemberApply getMemberApply() {
        return this.memberApply;
    }

    public List<FormFieldBo> getFormAnswers() {
        return this.formAnswers;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Long getShareUser() {
        return this.shareUser;
    }

    public void setMemberApply(final XhyMemberApply memberApply) {
        this.memberApply = memberApply;
    }

    public void setFormAnswers(final List<FormFieldBo> formAnswers) {
        this.formAnswers = formAnswers;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setShareUser(final Long shareUser) {
        this.shareUser = shareUser;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberApplyDto)) return false;
        final MemberApplyDto other = (MemberApplyDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$shareUser = this.getShareUser();
        final Object other$shareUser = other.getShareUser();
        if (this$shareUser == null ? other$shareUser != null : !this$shareUser.equals(other$shareUser)) return false;
        final Object this$memberApply = this.getMemberApply();
        final Object other$memberApply = other.getMemberApply();
        if (this$memberApply == null ? other$memberApply != null : !this$memberApply.equals(other$memberApply)) return false;
        final Object this$formAnswers = this.getFormAnswers();
        final Object other$formAnswers = other.getFormAnswers();
        if (this$formAnswers == null ? other$formAnswers != null : !this$formAnswers.equals(other$formAnswers)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberApplyDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $shareUser = this.getShareUser();
        result = result * PRIME + ($shareUser == null ? 43 : $shareUser.hashCode());
        final Object $memberApply = this.getMemberApply();
        result = result * PRIME + ($memberApply == null ? 43 : $memberApply.hashCode());
        final Object $formAnswers = this.getFormAnswers();
        result = result * PRIME + ($formAnswers == null ? 43 : $formAnswers.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberApplyDto(memberApply=" + this.getMemberApply() + ", formAnswers=" + this.getFormAnswers() + ", userId=" + this.getUserId() + ", shareUser=" + this.getShareUser() + ")";
    }
}
