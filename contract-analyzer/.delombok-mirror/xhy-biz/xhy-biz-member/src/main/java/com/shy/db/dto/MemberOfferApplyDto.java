package com.shy.db.dto;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.db.entity.XhyMemberApply;
import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author lxl
 * @Description 入会申请dto
 * @createTime 2024年01月24日 17:45:00
 */
public class MemberOfferApplyDto {
    @Valid
    private XhyMemberApply memberApply;
    @NotEmpty(message = "提交表单不能为空")
    private List<FormPageBo> formPages;
    @NotNull(message = "userId不能为空")
    private Long userId;
    private Long memberId;
    private Long shareUser;

    public MemberOfferApplyDto() {
    }

    public XhyMemberApply getMemberApply() {
        return this.memberApply;
    }

    public List<FormPageBo> getFormPages() {
        return this.formPages;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Long getShareUser() {
        return this.shareUser;
    }

    public void setMemberApply(final XhyMemberApply memberApply) {
        this.memberApply = memberApply;
    }

    public void setFormPages(final List<FormPageBo> formPages) {
        this.formPages = formPages;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setShareUser(final Long shareUser) {
        this.shareUser = shareUser;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberOfferApplyDto)) return false;
        final MemberOfferApplyDto other = (MemberOfferApplyDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$shareUser = this.getShareUser();
        final Object other$shareUser = other.getShareUser();
        if (this$shareUser == null ? other$shareUser != null : !this$shareUser.equals(other$shareUser)) return false;
        final Object this$memberApply = this.getMemberApply();
        final Object other$memberApply = other.getMemberApply();
        if (this$memberApply == null ? other$memberApply != null : !this$memberApply.equals(other$memberApply)) return false;
        final Object this$formPages = this.getFormPages();
        final Object other$formPages = other.getFormPages();
        if (this$formPages == null ? other$formPages != null : !this$formPages.equals(other$formPages)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberOfferApplyDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $shareUser = this.getShareUser();
        result = result * PRIME + ($shareUser == null ? 43 : $shareUser.hashCode());
        final Object $memberApply = this.getMemberApply();
        result = result * PRIME + ($memberApply == null ? 43 : $memberApply.hashCode());
        final Object $formPages = this.getFormPages();
        result = result * PRIME + ($formPages == null ? 43 : $formPages.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberOfferApplyDto(memberApply=" + this.getMemberApply() + ", formPages=" + this.getFormPages() + ", userId=" + this.getUserId() + ", memberId=" + this.getMemberId() + ", shareUser=" + this.getShareUser() + ")";
    }
}
