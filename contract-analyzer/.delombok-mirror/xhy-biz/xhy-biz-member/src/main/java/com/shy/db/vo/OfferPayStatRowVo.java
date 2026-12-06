package com.shy.db.vo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Map;

/**
 * 任职缴费统计单行（task4160）：一条在任任职 + 本届各年会费 + 本届合计。
 *
 * <p>金额为 0 的年份不出现在 {@code payAmounts} 里；{@code totalAmount} 为 0 时置 null，
 * 前端统一按「—」展示（非会员会籍整行同样为空）。</p>
 *
 * @author chengzhihui
 * @date 2026/11/26
 */
public class OfferPayStatRowVo implements Serializable {
    /**
     * 任职 id
     */
    private Long offerId;
    /**
     * 任职人员 userId
     */
    private Long userId;
    /**
     * 任职关联的会籍 id；空或 -1 表示非会员任职
     */
    private Long memberId;
    /**
     * 会籍类型：1 个人会员 / 2 单位会员；非会员为 null
     */
    private Integer memberType;
    /**
     * 姓名
     */
    private String username;
    /**
     * 手机号（控制台脱敏由 @DesensitizationData 负责）
     */
    private String mobile;
    /**
     * 任职职务
     */
    private String jobName;
    /**
     * 就职单位名称
     */
    private String companyName;
    /**
     * 年份 → 该年会费（只放有金额的年份）
     */
    private Map<String, BigDecimal> payAmounts;
    /**
     * 本届合计；0 或非会员为 null
     */
    private BigDecimal totalAmount;
    private static final long serialVersionUID = 1L;

    public OfferPayStatRowVo() {
    }

    /**
     * 任职 id
     */
    public Long getOfferId() {
        return this.offerId;
    }

    /**
     * 任职人员 userId
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 任职关联的会籍 id；空或 -1 表示非会员任职
     */
    public Long getMemberId() {
        return this.memberId;
    }

    /**
     * 会籍类型：1 个人会员 / 2 单位会员；非会员为 null
     */
    public Integer getMemberType() {
        return this.memberType;
    }

    /**
     * 姓名
     */
    public String getUsername() {
        return this.username;
    }

    /**
     * 手机号（控制台脱敏由 @DesensitizationData 负责）
     */
    public String getMobile() {
        return this.mobile;
    }

    /**
     * 任职职务
     */
    public String getJobName() {
        return this.jobName;
    }

    /**
     * 就职单位名称
     */
    public String getCompanyName() {
        return this.companyName;
    }

    /**
     * 年份 → 该年会费（只放有金额的年份）
     */
    public Map<String, BigDecimal> getPayAmounts() {
        return this.payAmounts;
    }

    /**
     * 本届合计；0 或非会员为 null
     */
    public BigDecimal getTotalAmount() {
        return this.totalAmount;
    }

    /**
     * 任职 id
     */
    public void setOfferId(final Long offerId) {
        this.offerId = offerId;
    }

    /**
     * 任职人员 userId
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 任职关联的会籍 id；空或 -1 表示非会员任职
     */
    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    /**
     * 会籍类型：1 个人会员 / 2 单位会员；非会员为 null
     */
    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    /**
     * 姓名
     */
    public void setUsername(final String username) {
        this.username = username;
    }

    /**
     * 手机号（控制台脱敏由 @DesensitizationData 负责）
     */
    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    /**
     * 任职职务
     */
    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    /**
     * 就职单位名称
     */
    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    /**
     * 年份 → 该年会费（只放有金额的年份）
     */
    public void setPayAmounts(final Map<String, BigDecimal> payAmounts) {
        this.payAmounts = payAmounts;
    }

    /**
     * 本届合计；0 或非会员为 null
     */
    public void setTotalAmount(final BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof OfferPayStatRowVo)) return false;
        final OfferPayStatRowVo other = (OfferPayStatRowVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$offerId = this.getOfferId();
        final Object other$offerId = other.getOfferId();
        if (this$offerId == null ? other$offerId != null : !this$offerId.equals(other$offerId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$payAmounts = this.getPayAmounts();
        final Object other$payAmounts = other.getPayAmounts();
        if (this$payAmounts == null ? other$payAmounts != null : !this$payAmounts.equals(other$payAmounts)) return false;
        final Object this$totalAmount = this.getTotalAmount();
        final Object other$totalAmount = other.getTotalAmount();
        if (this$totalAmount == null ? other$totalAmount != null : !this$totalAmount.equals(other$totalAmount)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof OfferPayStatRowVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $offerId = this.getOfferId();
        result = result * PRIME + ($offerId == null ? 43 : $offerId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $payAmounts = this.getPayAmounts();
        result = result * PRIME + ($payAmounts == null ? 43 : $payAmounts.hashCode());
        final Object $totalAmount = this.getTotalAmount();
        result = result * PRIME + ($totalAmount == null ? 43 : $totalAmount.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "OfferPayStatRowVo(offerId=" + this.getOfferId() + ", userId=" + this.getUserId() + ", memberId=" + this.getMemberId() + ", memberType=" + this.getMemberType() + ", username=" + this.getUsername() + ", mobile=" + this.getMobile() + ", jobName=" + this.getJobName() + ", companyName=" + this.getCompanyName() + ", payAmounts=" + this.getPayAmounts() + ", totalAmount=" + this.getTotalAmount() + ")";
    }
}
