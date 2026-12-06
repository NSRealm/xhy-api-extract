package com.shy.db.vo;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * AI 智能体会籍视图：一条会籍记录（个人会员 / 单位会员）。
 * <p>
 * 仅暴露用户可见口径字段：团体会员（memberType=3，预留未启用）与会员任职（memberType=4，属任职信息）
 * 都不属于会籍，不进入本视图。
 */
public class MemberAgentVo {
    @Schema(description = "会员记录id")
    private Long memberId;
    @Schema(description = "该会籍挂的会员证书id（xhy_member.mc_id，即 zp_member_cert.id）；无证书时为空——" + "卡片「查看会员证书」按它跳证书详情页（页面必须带此 id，否则白屏）")
    private Long mcId;
    @Schema(description = "会员类型：1个人会员 2单位会员")
    private Integer memberType;
    @Schema(description = "会员类型文案（个人会员/单位会员）")
    private String memberTypeText;
    @Schema(description = "会员编号，未设置为空")
    private String memberNo;
    @Schema(description = "会员等级（如副理事长/常务理事/会员），未设置为空")
    private String jobName;
    @Schema(description = "有效期至（yyyy-MM-dd）；为空表示未设置有效期，按长期有效处理")
    private String expireTime;
    @Schema(description = "是否已过期（有效期未设置时为 false）")
    private Boolean expired;
    @Schema(description = "单位id（仅单位会籍场景有值）")
    private Long companyId;
    @Schema(description = "单位名称（仅单位会籍场景有值；查不到该单位时为空）")
    private String companyName;
    @Schema(description = "该单位是否为会员单位（仅单位会籍场景有值）")
    private Boolean isMember;

    public MemberAgentVo() {
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Long getMcId() {
        return this.mcId;
    }

    public Integer getMemberType() {
        return this.memberType;
    }

    public String getMemberTypeText() {
        return this.memberTypeText;
    }

    public String getMemberNo() {
        return this.memberNo;
    }

    public String getJobName() {
        return this.jobName;
    }

    public String getExpireTime() {
        return this.expireTime;
    }

    public Boolean getExpired() {
        return this.expired;
    }

    public Long getCompanyId() {
        return this.companyId;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public Boolean getIsMember() {
        return this.isMember;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setMcId(final Long mcId) {
        this.mcId = mcId;
    }

    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    public void setMemberTypeText(final String memberTypeText) {
        this.memberTypeText = memberTypeText;
    }

    public void setMemberNo(final String memberNo) {
        this.memberNo = memberNo;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setExpireTime(final String expireTime) {
        this.expireTime = expireTime;
    }

    public void setExpired(final Boolean expired) {
        this.expired = expired;
    }

    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setIsMember(final Boolean isMember) {
        this.isMember = isMember;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberAgentVo)) return false;
        final MemberAgentVo other = (MemberAgentVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$mcId = this.getMcId();
        final Object other$mcId = other.getMcId();
        if (this$mcId == null ? other$mcId != null : !this$mcId.equals(other$mcId)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$expired = this.getExpired();
        final Object other$expired = other.getExpired();
        if (this$expired == null ? other$expired != null : !this$expired.equals(other$expired)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$isMember = this.getIsMember();
        final Object other$isMember = other.getIsMember();
        if (this$isMember == null ? other$isMember != null : !this$isMember.equals(other$isMember)) return false;
        final Object this$memberTypeText = this.getMemberTypeText();
        final Object other$memberTypeText = other.getMemberTypeText();
        if (this$memberTypeText == null ? other$memberTypeText != null : !this$memberTypeText.equals(other$memberTypeText)) return false;
        final Object this$memberNo = this.getMemberNo();
        final Object other$memberNo = other.getMemberNo();
        if (this$memberNo == null ? other$memberNo != null : !this$memberNo.equals(other$memberNo)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$expireTime = this.getExpireTime();
        final Object other$expireTime = other.getExpireTime();
        if (this$expireTime == null ? other$expireTime != null : !this$expireTime.equals(other$expireTime)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberAgentVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $mcId = this.getMcId();
        result = result * PRIME + ($mcId == null ? 43 : $mcId.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $expired = this.getExpired();
        result = result * PRIME + ($expired == null ? 43 : $expired.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $isMember = this.getIsMember();
        result = result * PRIME + ($isMember == null ? 43 : $isMember.hashCode());
        final Object $memberTypeText = this.getMemberTypeText();
        result = result * PRIME + ($memberTypeText == null ? 43 : $memberTypeText.hashCode());
        final Object $memberNo = this.getMemberNo();
        result = result * PRIME + ($memberNo == null ? 43 : $memberNo.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $expireTime = this.getExpireTime();
        result = result * PRIME + ($expireTime == null ? 43 : $expireTime.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberAgentVo(memberId=" + this.getMemberId() + ", mcId=" + this.getMcId() + ", memberType=" + this.getMemberType() + ", memberTypeText=" + this.getMemberTypeText() + ", memberNo=" + this.getMemberNo() + ", jobName=" + this.getJobName() + ", expireTime=" + this.getExpireTime() + ", expired=" + this.getExpired() + ", companyId=" + this.getCompanyId() + ", companyName=" + this.getCompanyName() + ", isMember=" + this.getIsMember() + ")";
    }
}
