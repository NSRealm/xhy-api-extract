package com.shy.db.dto;

import com.shy.common.dto.TenantShIdBody;
import com.shy.db.bo.VoucherInfoBo;
import io.swagger.v3.oas.annotations.media.Schema;
import javax.validation.Valid;
import java.io.Serializable;
import java.util.List;

@Schema(description = "赠送代金券dto")
public class VoucherGivenDto implements Serializable, TenantShIdBody {
    /**
     * 优惠券信息
     */
    @Valid
    @Schema(description = "代金券信息")
    private VoucherInfoBo voucherInfo;
    /**
     * 协会id，由管理端登录上下文覆盖，不信任请求体传值
     */
    @Schema(description = "协会ID（服务端覆盖）")
    private Integer shId;
    /**
     * 批量赠送的职务集合
     */
    @Valid
    @Schema(description = "批量赠送的职务id集合，根据职务批量赠送接口必传")
    private List<VoucherGivenJobDto> givenJobs;
    /**
     * 持有主体类型：0-单位，1-个人。不传按个人处理。
     */
    @Schema(description = "持有主体类型：0-单位，1-个人，默认个人")
    private Integer ownerType;
    /**
     * 批量赠送的用户id集合
     */
    @Schema(description = "赠送的用户id集合，发给个人时必传")
    private List<Long> givenUserIds;
    /**
     * 赠送的单位id集合
     */
    @Schema(description = "赠送的单位id集合，发给单位时必传")
    private List<Long> givenCompanyIds;
    private static final long serialVersionUID = 1L;

    public VoucherGivenDto() {
    }

    /**
     * 优惠券信息
     */
    public VoucherInfoBo getVoucherInfo() {
        return this.voucherInfo;
    }

    /**
     * 协会id，由管理端登录上下文覆盖，不信任请求体传值
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 批量赠送的职务集合
     */
    public List<VoucherGivenJobDto> getGivenJobs() {
        return this.givenJobs;
    }

    /**
     * 持有主体类型：0-单位，1-个人。不传按个人处理。
     */
    public Integer getOwnerType() {
        return this.ownerType;
    }

    /**
     * 批量赠送的用户id集合
     */
    public List<Long> getGivenUserIds() {
        return this.givenUserIds;
    }

    /**
     * 赠送的单位id集合
     */
    public List<Long> getGivenCompanyIds() {
        return this.givenCompanyIds;
    }

    /**
     * 优惠券信息
     */
    public void setVoucherInfo(final VoucherInfoBo voucherInfo) {
        this.voucherInfo = voucherInfo;
    }

    /**
     * 协会id，由管理端登录上下文覆盖，不信任请求体传值
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 批量赠送的职务集合
     */
    public void setGivenJobs(final List<VoucherGivenJobDto> givenJobs) {
        this.givenJobs = givenJobs;
    }

    /**
     * 持有主体类型：0-单位，1-个人。不传按个人处理。
     */
    public void setOwnerType(final Integer ownerType) {
        this.ownerType = ownerType;
    }

    /**
     * 批量赠送的用户id集合
     */
    public void setGivenUserIds(final List<Long> givenUserIds) {
        this.givenUserIds = givenUserIds;
    }

    /**
     * 赠送的单位id集合
     */
    public void setGivenCompanyIds(final List<Long> givenCompanyIds) {
        this.givenCompanyIds = givenCompanyIds;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof VoucherGivenDto)) return false;
        final VoucherGivenDto other = (VoucherGivenDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$ownerType = this.getOwnerType();
        final Object other$ownerType = other.getOwnerType();
        if (this$ownerType == null ? other$ownerType != null : !this$ownerType.equals(other$ownerType)) return false;
        final Object this$voucherInfo = this.getVoucherInfo();
        final Object other$voucherInfo = other.getVoucherInfo();
        if (this$voucherInfo == null ? other$voucherInfo != null : !this$voucherInfo.equals(other$voucherInfo)) return false;
        final Object this$givenJobs = this.getGivenJobs();
        final Object other$givenJobs = other.getGivenJobs();
        if (this$givenJobs == null ? other$givenJobs != null : !this$givenJobs.equals(other$givenJobs)) return false;
        final Object this$givenUserIds = this.getGivenUserIds();
        final Object other$givenUserIds = other.getGivenUserIds();
        if (this$givenUserIds == null ? other$givenUserIds != null : !this$givenUserIds.equals(other$givenUserIds)) return false;
        final Object this$givenCompanyIds = this.getGivenCompanyIds();
        final Object other$givenCompanyIds = other.getGivenCompanyIds();
        if (this$givenCompanyIds == null ? other$givenCompanyIds != null : !this$givenCompanyIds.equals(other$givenCompanyIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof VoucherGivenDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $ownerType = this.getOwnerType();
        result = result * PRIME + ($ownerType == null ? 43 : $ownerType.hashCode());
        final Object $voucherInfo = this.getVoucherInfo();
        result = result * PRIME + ($voucherInfo == null ? 43 : $voucherInfo.hashCode());
        final Object $givenJobs = this.getGivenJobs();
        result = result * PRIME + ($givenJobs == null ? 43 : $givenJobs.hashCode());
        final Object $givenUserIds = this.getGivenUserIds();
        result = result * PRIME + ($givenUserIds == null ? 43 : $givenUserIds.hashCode());
        final Object $givenCompanyIds = this.getGivenCompanyIds();
        result = result * PRIME + ($givenCompanyIds == null ? 43 : $givenCompanyIds.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "VoucherGivenDto(voucherInfo=" + this.getVoucherInfo() + ", shId=" + this.getShId() + ", givenJobs=" + this.getGivenJobs() + ", ownerType=" + this.getOwnerType() + ", givenUserIds=" + this.getGivenUserIds() + ", givenCompanyIds=" + this.getGivenCompanyIds() + ")";
    }
}
