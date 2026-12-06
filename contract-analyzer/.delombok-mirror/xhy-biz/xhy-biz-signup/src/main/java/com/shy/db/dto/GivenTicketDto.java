package com.shy.db.dto;

import com.shy.common.dto.TenantShIdBody;
import com.shy.db.bo.ActivityTicketGivenBo;
import java.util.List;

/**
 * @author lxl
 * @Description 赠票数据传输类
 * @createTime 2023年03月27日 18:11:00
 */
public class GivenTicketDto implements TenantShIdBody {
    private List<ActivityTicketGivenBo> ticketGivenBos;
    private Integer shId;
    private Long suId;
    private Long feeId;
    private List<Long> userIds;
    private Integer codeNum;
    private String remark;
    private List<MultiFeeDto> fees;

    public GivenTicketDto() {
    }

    public List<ActivityTicketGivenBo> getTicketGivenBos() {
        return this.ticketGivenBos;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getSuId() {
        return this.suId;
    }

    public Long getFeeId() {
        return this.feeId;
    }

    public List<Long> getUserIds() {
        return this.userIds;
    }

    public Integer getCodeNum() {
        return this.codeNum;
    }

    public String getRemark() {
        return this.remark;
    }

    public List<MultiFeeDto> getFees() {
        return this.fees;
    }

    public void setTicketGivenBos(final List<ActivityTicketGivenBo> ticketGivenBos) {
        this.ticketGivenBos = ticketGivenBos;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setSuId(final Long suId) {
        this.suId = suId;
    }

    public void setFeeId(final Long feeId) {
        this.feeId = feeId;
    }

    public void setUserIds(final List<Long> userIds) {
        this.userIds = userIds;
    }

    public void setCodeNum(final Integer codeNum) {
        this.codeNum = codeNum;
    }

    public void setRemark(final String remark) {
        this.remark = remark;
    }

    public void setFees(final List<MultiFeeDto> fees) {
        this.fees = fees;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof GivenTicketDto)) return false;
        final GivenTicketDto other = (GivenTicketDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$suId = this.getSuId();
        final Object other$suId = other.getSuId();
        if (this$suId == null ? other$suId != null : !this$suId.equals(other$suId)) return false;
        final Object this$feeId = this.getFeeId();
        final Object other$feeId = other.getFeeId();
        if (this$feeId == null ? other$feeId != null : !this$feeId.equals(other$feeId)) return false;
        final Object this$codeNum = this.getCodeNum();
        final Object other$codeNum = other.getCodeNum();
        if (this$codeNum == null ? other$codeNum != null : !this$codeNum.equals(other$codeNum)) return false;
        final Object this$ticketGivenBos = this.getTicketGivenBos();
        final Object other$ticketGivenBos = other.getTicketGivenBos();
        if (this$ticketGivenBos == null ? other$ticketGivenBos != null : !this$ticketGivenBos.equals(other$ticketGivenBos)) return false;
        final Object this$userIds = this.getUserIds();
        final Object other$userIds = other.getUserIds();
        if (this$userIds == null ? other$userIds != null : !this$userIds.equals(other$userIds)) return false;
        final Object this$remark = this.getRemark();
        final Object other$remark = other.getRemark();
        if (this$remark == null ? other$remark != null : !this$remark.equals(other$remark)) return false;
        final Object this$fees = this.getFees();
        final Object other$fees = other.getFees();
        if (this$fees == null ? other$fees != null : !this$fees.equals(other$fees)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof GivenTicketDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $suId = this.getSuId();
        result = result * PRIME + ($suId == null ? 43 : $suId.hashCode());
        final Object $feeId = this.getFeeId();
        result = result * PRIME + ($feeId == null ? 43 : $feeId.hashCode());
        final Object $codeNum = this.getCodeNum();
        result = result * PRIME + ($codeNum == null ? 43 : $codeNum.hashCode());
        final Object $ticketGivenBos = this.getTicketGivenBos();
        result = result * PRIME + ($ticketGivenBos == null ? 43 : $ticketGivenBos.hashCode());
        final Object $userIds = this.getUserIds();
        result = result * PRIME + ($userIds == null ? 43 : $userIds.hashCode());
        final Object $remark = this.getRemark();
        result = result * PRIME + ($remark == null ? 43 : $remark.hashCode());
        final Object $fees = this.getFees();
        result = result * PRIME + ($fees == null ? 43 : $fees.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "GivenTicketDto(ticketGivenBos=" + this.getTicketGivenBos() + ", shId=" + this.getShId() + ", suId=" + this.getSuId() + ", feeId=" + this.getFeeId() + ", userIds=" + this.getUserIds() + ", codeNum=" + this.getCodeNum() + ", remark=" + this.getRemark() + ", fees=" + this.getFees() + ")";
    }
}
