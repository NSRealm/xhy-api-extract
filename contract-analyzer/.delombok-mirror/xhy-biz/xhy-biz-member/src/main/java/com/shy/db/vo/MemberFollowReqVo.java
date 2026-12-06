package com.shy.db.vo;

import com.shy.common.dto.TenantShIdBody;
import com.shy.common.util.Valid;
import com.shy.db.entity.XhyFormAnswer;
import io.swagger.v3.oas.annotations.media.Schema;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 根据会员创建根据记录Req
 * @author ：ZhaoYuhao
 * @date   ：2025/3/14 16:07
 */
public class MemberFollowReqVo implements Serializable, TenantShIdBody {
    @Schema(description = "协会id")
    private Integer shId;
    @Schema(description = "会员id列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(groups = Valid.Create.class, message = "memberId can\'t be null!")
    private List<Long> memberIds;
    @Schema(description = "跟进记录表单类型id", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(groups = Valid.Create.class, message = "typeId can\'t be null!")
    private Long typeId;
    @Schema(description = "发布时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(groups = Valid.Create.class, message = "publishTime can\'t be null!")
    private Date publishTime;
    @Schema(description = "动态表单内容", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(groups = Valid.Create.class, message = "answers can\'t be null!")
    private XhyFormAnswer answers;

    public MemberFollowReqVo() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public List<Long> getMemberIds() {
        return this.memberIds;
    }

    public Long getTypeId() {
        return this.typeId;
    }

    public Date getPublishTime() {
        return this.publishTime;
    }

    public XhyFormAnswer getAnswers() {
        return this.answers;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setMemberIds(final List<Long> memberIds) {
        this.memberIds = memberIds;
    }

    public void setTypeId(final Long typeId) {
        this.typeId = typeId;
    }

    public void setPublishTime(final Date publishTime) {
        this.publishTime = publishTime;
    }

    public void setAnswers(final XhyFormAnswer answers) {
        this.answers = answers;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberFollowReqVo)) return false;
        final MemberFollowReqVo other = (MemberFollowReqVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$typeId = this.getTypeId();
        final Object other$typeId = other.getTypeId();
        if (this$typeId == null ? other$typeId != null : !this$typeId.equals(other$typeId)) return false;
        final Object this$memberIds = this.getMemberIds();
        final Object other$memberIds = other.getMemberIds();
        if (this$memberIds == null ? other$memberIds != null : !this$memberIds.equals(other$memberIds)) return false;
        final Object this$publishTime = this.getPublishTime();
        final Object other$publishTime = other.getPublishTime();
        if (this$publishTime == null ? other$publishTime != null : !this$publishTime.equals(other$publishTime)) return false;
        final Object this$answers = this.getAnswers();
        final Object other$answers = other.getAnswers();
        if (this$answers == null ? other$answers != null : !this$answers.equals(other$answers)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberFollowReqVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $typeId = this.getTypeId();
        result = result * PRIME + ($typeId == null ? 43 : $typeId.hashCode());
        final Object $memberIds = this.getMemberIds();
        result = result * PRIME + ($memberIds == null ? 43 : $memberIds.hashCode());
        final Object $publishTime = this.getPublishTime();
        result = result * PRIME + ($publishTime == null ? 43 : $publishTime.hashCode());
        final Object $answers = this.getAnswers();
        result = result * PRIME + ($answers == null ? 43 : $answers.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberFollowReqVo(shId=" + this.getShId() + ", memberIds=" + this.getMemberIds() + ", typeId=" + this.getTypeId() + ", publishTime=" + this.getPublishTime() + ", answers=" + this.getAnswers() + ")";
    }
}
