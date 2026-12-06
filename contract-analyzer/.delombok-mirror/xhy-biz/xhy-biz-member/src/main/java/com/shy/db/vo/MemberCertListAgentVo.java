package com.shy.db.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.ArrayList;
import java.util.List;

/**
 * AI 智能体会员证书列表（口径与小程序「我的证书」一致）。
 * <p>
 * 小程序把证书分成两个 tab：人员证书（{@code zp_cert.type=2}，按 userId 查）与本企业资质
 * （{@code type=1}，按当前登录会籍的 companyId 查）；两类都受"欠费不展示证书"配置影响——
 * 欠费时服务端返回空列表。这里把两类合并返回，并额外带出"是否欠费被拦截"，
 * 让智能体能引导缴费，而不是误答"您暂无证书"。
 */
public class MemberCertListAgentVo {
    @Schema(description = "有证书但被『欠费不展示证书』挡住：true 时应引导缴会费，不要说暂无证书")
    private Boolean blockedByOweFee = false;
    @Schema(description = "是否存在人员证书（对应小程序「人员证书」tab）")
    private Boolean personalCert = false;
    @Schema(description = "是否存在企业资质（对应小程序「企业资质」tab）")
    private Boolean companyCert = false;
    @Schema(description = "可展示证书总数（两类合计，用于判断是否超过展示上限）")
    private Integer total = 0;
    @Schema(description = "证书列表（两类合并，按颁发时间倒序，最多 20 条）")
    private List<MemberCertAgentItemVo> list = new ArrayList<>();

    public MemberCertListAgentVo() {
    }

    public Boolean getBlockedByOweFee() {
        return this.blockedByOweFee;
    }

    public Boolean getPersonalCert() {
        return this.personalCert;
    }

    public Boolean getCompanyCert() {
        return this.companyCert;
    }

    public Integer getTotal() {
        return this.total;
    }

    public List<MemberCertAgentItemVo> getList() {
        return this.list;
    }

    public void setBlockedByOweFee(final Boolean blockedByOweFee) {
        this.blockedByOweFee = blockedByOweFee;
    }

    public void setPersonalCert(final Boolean personalCert) {
        this.personalCert = personalCert;
    }

    public void setCompanyCert(final Boolean companyCert) {
        this.companyCert = companyCert;
    }

    public void setTotal(final Integer total) {
        this.total = total;
    }

    public void setList(final List<MemberCertAgentItemVo> list) {
        this.list = list;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberCertListAgentVo)) return false;
        final MemberCertListAgentVo other = (MemberCertListAgentVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$blockedByOweFee = this.getBlockedByOweFee();
        final Object other$blockedByOweFee = other.getBlockedByOweFee();
        if (this$blockedByOweFee == null ? other$blockedByOweFee != null : !this$blockedByOweFee.equals(other$blockedByOweFee)) return false;
        final Object this$personalCert = this.getPersonalCert();
        final Object other$personalCert = other.getPersonalCert();
        if (this$personalCert == null ? other$personalCert != null : !this$personalCert.equals(other$personalCert)) return false;
        final Object this$companyCert = this.getCompanyCert();
        final Object other$companyCert = other.getCompanyCert();
        if (this$companyCert == null ? other$companyCert != null : !this$companyCert.equals(other$companyCert)) return false;
        final Object this$total = this.getTotal();
        final Object other$total = other.getTotal();
        if (this$total == null ? other$total != null : !this$total.equals(other$total)) return false;
        final Object this$list = this.getList();
        final Object other$list = other.getList();
        if (this$list == null ? other$list != null : !this$list.equals(other$list)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberCertListAgentVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $blockedByOweFee = this.getBlockedByOweFee();
        result = result * PRIME + ($blockedByOweFee == null ? 43 : $blockedByOweFee.hashCode());
        final Object $personalCert = this.getPersonalCert();
        result = result * PRIME + ($personalCert == null ? 43 : $personalCert.hashCode());
        final Object $companyCert = this.getCompanyCert();
        result = result * PRIME + ($companyCert == null ? 43 : $companyCert.hashCode());
        final Object $total = this.getTotal();
        result = result * PRIME + ($total == null ? 43 : $total.hashCode());
        final Object $list = this.getList();
        result = result * PRIME + ($list == null ? 43 : $list.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberCertListAgentVo(blockedByOweFee=" + this.getBlockedByOweFee() + ", personalCert=" + this.getPersonalCert() + ", companyCert=" + this.getCompanyCert() + ", total=" + this.getTotal() + ", list=" + this.getList() + ")";
    }
}
