package com.shy.db.vo;

import java.util.ArrayList;
import java.util.List;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * AI 智能体会籍状态视图：一次回答「我是不是会员」所需的全部数据。
 */
public class MemberAgentStatusVo {
    @Schema(description = "该用户名下的会籍记录列表（含已过期，多条会籍全部返回）；无会籍为空数组")
    private List<MemberAgentVo> personal = new ArrayList<>();
    /**
     * 在任任职（{@code xhy_member_offer.offer_status=1}）。
     * <p>
     * 任职是"我的身份"的一部分（小程序「我的」页把会籍职务与任职职务合并展示），因此随会员信息一起下发，
     * 不单独开接口；**与会籍是两回事**——非会员同样可以有任职，智能体不得把任职答成会员。
     */
    @Schema(description = "该用户的在任任职（只含 offer_status=1）；无在任职务为空数组")
    private List<MemberOfferAgentVo> offers = new ArrayList<>();
    @Schema(description = "用户所属单位的会籍；单位不是会员或查不到单位时为 null")
    private MemberAgentVo company;
    @Schema(description = "单位定位来源：memberRecord=按本人名下未过期的单位会籍记录（优先级最高） " + "companyId=按用户所属单位id定位 companyName=按用户单位名定位 none=未定位到单位")
    private String companySource;
    /**
     * 当前登录身份对应的会籍 id（`zp_login.member_id`；当前身份不是会籍或未绑定时为 null）。
     * <p>
     * 智能体据此判断"哪张会籍卡是当前身份"——会费页按当前身份缴费（mychamber 读全局 sysUserInfo.memberId，
     * 不接受指定会籍参数），因此只有当前身份的会籍卡才允许挂「缴纳会费」按钮。
     */
    @Schema(description = "当前登录身份的会籍 id（zp_login.member_id），非会籍身份时为 null")
    private Long currentMemberId;

    public MemberAgentStatusVo() {
    }

    public List<MemberAgentVo> getPersonal() {
        return this.personal;
    }

    /**
     * 在任任职（{@code xhy_member_offer.offer_status=1}）。
     * <p>
     * 任职是"我的身份"的一部分（小程序「我的」页把会籍职务与任职职务合并展示），因此随会员信息一起下发，
     * 不单独开接口；**与会籍是两回事**——非会员同样可以有任职，智能体不得把任职答成会员。
     */
    public List<MemberOfferAgentVo> getOffers() {
        return this.offers;
    }

    public MemberAgentVo getCompany() {
        return this.company;
    }

    public String getCompanySource() {
        return this.companySource;
    }

    /**
     * 当前登录身份对应的会籍 id（`zp_login.member_id`；当前身份不是会籍或未绑定时为 null）。
     * <p>
     * 智能体据此判断"哪张会籍卡是当前身份"——会费页按当前身份缴费（mychamber 读全局 sysUserInfo.memberId，
     * 不接受指定会籍参数），因此只有当前身份的会籍卡才允许挂「缴纳会费」按钮。
     */
    public Long getCurrentMemberId() {
        return this.currentMemberId;
    }

    public void setPersonal(final List<MemberAgentVo> personal) {
        this.personal = personal;
    }

    /**
     * 在任任职（{@code xhy_member_offer.offer_status=1}）。
     * <p>
     * 任职是"我的身份"的一部分（小程序「我的」页把会籍职务与任职职务合并展示），因此随会员信息一起下发，
     * 不单独开接口；**与会籍是两回事**——非会员同样可以有任职，智能体不得把任职答成会员。
     */
    public void setOffers(final List<MemberOfferAgentVo> offers) {
        this.offers = offers;
    }

    public void setCompany(final MemberAgentVo company) {
        this.company = company;
    }

    public void setCompanySource(final String companySource) {
        this.companySource = companySource;
    }

    /**
     * 当前登录身份对应的会籍 id（`zp_login.member_id`；当前身份不是会籍或未绑定时为 null）。
     * <p>
     * 智能体据此判断"哪张会籍卡是当前身份"——会费页按当前身份缴费（mychamber 读全局 sysUserInfo.memberId，
     * 不接受指定会籍参数），因此只有当前身份的会籍卡才允许挂「缴纳会费」按钮。
     */
    public void setCurrentMemberId(final Long currentMemberId) {
        this.currentMemberId = currentMemberId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberAgentStatusVo)) return false;
        final MemberAgentStatusVo other = (MemberAgentStatusVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$currentMemberId = this.getCurrentMemberId();
        final Object other$currentMemberId = other.getCurrentMemberId();
        if (this$currentMemberId == null ? other$currentMemberId != null : !this$currentMemberId.equals(other$currentMemberId)) return false;
        final Object this$personal = this.getPersonal();
        final Object other$personal = other.getPersonal();
        if (this$personal == null ? other$personal != null : !this$personal.equals(other$personal)) return false;
        final Object this$offers = this.getOffers();
        final Object other$offers = other.getOffers();
        if (this$offers == null ? other$offers != null : !this$offers.equals(other$offers)) return false;
        final Object this$company = this.getCompany();
        final Object other$company = other.getCompany();
        if (this$company == null ? other$company != null : !this$company.equals(other$company)) return false;
        final Object this$companySource = this.getCompanySource();
        final Object other$companySource = other.getCompanySource();
        if (this$companySource == null ? other$companySource != null : !this$companySource.equals(other$companySource)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberAgentStatusVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $currentMemberId = this.getCurrentMemberId();
        result = result * PRIME + ($currentMemberId == null ? 43 : $currentMemberId.hashCode());
        final Object $personal = this.getPersonal();
        result = result * PRIME + ($personal == null ? 43 : $personal.hashCode());
        final Object $offers = this.getOffers();
        result = result * PRIME + ($offers == null ? 43 : $offers.hashCode());
        final Object $company = this.getCompany();
        result = result * PRIME + ($company == null ? 43 : $company.hashCode());
        final Object $companySource = this.getCompanySource();
        result = result * PRIME + ($companySource == null ? 43 : $companySource.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberAgentStatusVo(personal=" + this.getPersonal() + ", offers=" + this.getOffers() + ", company=" + this.getCompany() + ", companySource=" + this.getCompanySource() + ", currentMemberId=" + this.getCurrentMemberId() + ")";
    }
}
