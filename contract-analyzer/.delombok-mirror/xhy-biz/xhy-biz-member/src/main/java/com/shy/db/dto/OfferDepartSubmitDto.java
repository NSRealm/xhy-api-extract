package com.shy.db.dto;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * 任职离任提交参数（写入离任记录并逻辑删除任职）
 */
public class OfferDepartSubmitDto {
    private Integer shId;
    @NotNull
    private Long offerId;
    /**
     * 未传则服务端取当前时间
     */
    private Date departTime;
    private String note;
    private String attachment;

    public Date getDepartTime() {
        return departTime == null ? new Date() : departTime;
    }

    public OfferDepartSubmitDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getOfferId() {
        return this.offerId;
    }

    public String getNote() {
        return this.note;
    }

    public String getAttachment() {
        return this.attachment;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setOfferId(final Long offerId) {
        this.offerId = offerId;
    }

    /**
     * 未传则服务端取当前时间
     */
    public void setDepartTime(final Date departTime) {
        this.departTime = departTime;
    }

    public void setNote(final String note) {
        this.note = note;
    }

    public void setAttachment(final String attachment) {
        this.attachment = attachment;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof OfferDepartSubmitDto)) return false;
        final OfferDepartSubmitDto other = (OfferDepartSubmitDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$offerId = this.getOfferId();
        final Object other$offerId = other.getOfferId();
        if (this$offerId == null ? other$offerId != null : !this$offerId.equals(other$offerId)) return false;
        final Object this$departTime = this.getDepartTime();
        final Object other$departTime = other.getDepartTime();
        if (this$departTime == null ? other$departTime != null : !this$departTime.equals(other$departTime)) return false;
        final Object this$note = this.getNote();
        final Object other$note = other.getNote();
        if (this$note == null ? other$note != null : !this$note.equals(other$note)) return false;
        final Object this$attachment = this.getAttachment();
        final Object other$attachment = other.getAttachment();
        if (this$attachment == null ? other$attachment != null : !this$attachment.equals(other$attachment)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof OfferDepartSubmitDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $offerId = this.getOfferId();
        result = result * PRIME + ($offerId == null ? 43 : $offerId.hashCode());
        final Object $departTime = this.getDepartTime();
        result = result * PRIME + ($departTime == null ? 43 : $departTime.hashCode());
        final Object $note = this.getNote();
        result = result * PRIME + ($note == null ? 43 : $note.hashCode());
        final Object $attachment = this.getAttachment();
        result = result * PRIME + ($attachment == null ? 43 : $attachment.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "OfferDepartSubmitDto(shId=" + this.getShId() + ", offerId=" + this.getOfferId() + ", departTime=" + this.getDepartTime() + ", note=" + this.getNote() + ", attachment=" + this.getAttachment() + ")";
    }
}
