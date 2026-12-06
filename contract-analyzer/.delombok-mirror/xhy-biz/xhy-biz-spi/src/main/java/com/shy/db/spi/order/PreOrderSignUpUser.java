package com.shy.db.spi.order;

import com.shy.db.dto.MultiFeeDto;
import java.math.BigDecimal;
import java.util.List;

/**
 * 预下单报名人投影 DTO（跨域 SPI 契约）：
 * 小程序预下单请求体（MinaPreOrderDto）中报名人信息的字段子集，覆盖报名费用计算链路实际用到的字段，
 * 使支付核心不反向依赖 signup 域实体 XhySignUpUser；由装配层在调用报名域费用服务前转换为实体。
 *
 * @author lxl
 */
public class PreOrderSignUpUser {
    /**
     * 报名人用户 id
     */
    private Long userId;
    /**
     * 报名人手机号（会员价识别用）
     */
    private String mobile;
    /**
     * 报名人身份证号（会员价识别兜底用）
     */
    private String idCard;
    /**
     * 报名人单位名称（单位会员折扣匹配用）
     */
    private String companyName;
    /**
     * 代金券 id（费用计算时扣减）
     */
    private Long voucherId;
    /**
     * 单人实付金额（费用计算后回填）
     */
    private BigDecimal cost;
    /**
     * 折扣（费用计算后回填）
     */
    private Double discount;
    /**
     * 是否会员 1-是 0-否（费用计算后回填）
     */
    private Integer isMember;
    /**
     * 所选票种明细
     */
    private List<MultiFeeDto> multiFees;

    public PreOrderSignUpUser() {
    }

    /**
     * 报名人用户 id
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 报名人手机号（会员价识别用）
     */
    public String getMobile() {
        return this.mobile;
    }

    /**
     * 报名人身份证号（会员价识别兜底用）
     */
    public String getIdCard() {
        return this.idCard;
    }

    /**
     * 报名人单位名称（单位会员折扣匹配用）
     */
    public String getCompanyName() {
        return this.companyName;
    }

    /**
     * 代金券 id（费用计算时扣减）
     */
    public Long getVoucherId() {
        return this.voucherId;
    }

    /**
     * 单人实付金额（费用计算后回填）
     */
    public BigDecimal getCost() {
        return this.cost;
    }

    /**
     * 折扣（费用计算后回填）
     */
    public Double getDiscount() {
        return this.discount;
    }

    /**
     * 是否会员 1-是 0-否（费用计算后回填）
     */
    public Integer getIsMember() {
        return this.isMember;
    }

    /**
     * 所选票种明细
     */
    public List<MultiFeeDto> getMultiFees() {
        return this.multiFees;
    }

    /**
     * 报名人用户 id
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 报名人手机号（会员价识别用）
     */
    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    /**
     * 报名人身份证号（会员价识别兜底用）
     */
    public void setIdCard(final String idCard) {
        this.idCard = idCard;
    }

    /**
     * 报名人单位名称（单位会员折扣匹配用）
     */
    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    /**
     * 代金券 id（费用计算时扣减）
     */
    public void setVoucherId(final Long voucherId) {
        this.voucherId = voucherId;
    }

    /**
     * 单人实付金额（费用计算后回填）
     */
    public void setCost(final BigDecimal cost) {
        this.cost = cost;
    }

    /**
     * 折扣（费用计算后回填）
     */
    public void setDiscount(final Double discount) {
        this.discount = discount;
    }

    /**
     * 是否会员 1-是 0-否（费用计算后回填）
     */
    public void setIsMember(final Integer isMember) {
        this.isMember = isMember;
    }

    /**
     * 所选票种明细
     */
    public void setMultiFees(final List<MultiFeeDto> multiFees) {
        this.multiFees = multiFees;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof PreOrderSignUpUser)) return false;
        final PreOrderSignUpUser other = (PreOrderSignUpUser) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$voucherId = this.getVoucherId();
        final Object other$voucherId = other.getVoucherId();
        if (this$voucherId == null ? other$voucherId != null : !this$voucherId.equals(other$voucherId)) return false;
        final Object this$discount = this.getDiscount();
        final Object other$discount = other.getDiscount();
        if (this$discount == null ? other$discount != null : !this$discount.equals(other$discount)) return false;
        final Object this$isMember = this.getIsMember();
        final Object other$isMember = other.getIsMember();
        if (this$isMember == null ? other$isMember != null : !this$isMember.equals(other$isMember)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$idCard = this.getIdCard();
        final Object other$idCard = other.getIdCard();
        if (this$idCard == null ? other$idCard != null : !this$idCard.equals(other$idCard)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$cost = this.getCost();
        final Object other$cost = other.getCost();
        if (this$cost == null ? other$cost != null : !this$cost.equals(other$cost)) return false;
        final Object this$multiFees = this.getMultiFees();
        final Object other$multiFees = other.getMultiFees();
        if (this$multiFees == null ? other$multiFees != null : !this$multiFees.equals(other$multiFees)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof PreOrderSignUpUser;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $voucherId = this.getVoucherId();
        result = result * PRIME + ($voucherId == null ? 43 : $voucherId.hashCode());
        final Object $discount = this.getDiscount();
        result = result * PRIME + ($discount == null ? 43 : $discount.hashCode());
        final Object $isMember = this.getIsMember();
        result = result * PRIME + ($isMember == null ? 43 : $isMember.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $idCard = this.getIdCard();
        result = result * PRIME + ($idCard == null ? 43 : $idCard.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $cost = this.getCost();
        result = result * PRIME + ($cost == null ? 43 : $cost.hashCode());
        final Object $multiFees = this.getMultiFees();
        result = result * PRIME + ($multiFees == null ? 43 : $multiFees.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "PreOrderSignUpUser(userId=" + this.getUserId() + ", mobile=" + this.getMobile() + ", idCard=" + this.getIdCard() + ", companyName=" + this.getCompanyName() + ", voucherId=" + this.getVoucherId() + ", cost=" + this.getCost() + ", discount=" + this.getDiscount() + ", isMember=" + this.getIsMember() + ", multiFees=" + this.getMultiFees() + ")";
    }
}
