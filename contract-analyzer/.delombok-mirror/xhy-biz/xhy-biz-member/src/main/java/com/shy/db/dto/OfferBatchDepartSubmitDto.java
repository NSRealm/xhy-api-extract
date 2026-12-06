package com.shy.db.dto;

import com.shy.common.dto.TenantShIdBody;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * 任职批量离任提交参数。
 */
public class OfferBatchDepartSubmitDto implements TenantShIdBody {
    @NotNull
    private Integer shId;
    @NotEmpty
    private List<Long> offerIds;
    private Date departTime;
    private String note;
    private String attachment;

    public Date getDepartTime() {
        return departTime == null ? new Date() : departTime;
    }

    public OfferBatchDepartSubmitDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public List<Long> getOfferIds() {
        return this.offerIds;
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

    public void setOfferIds(final List<Long> offerIds) {
        this.offerIds = offerIds;
    }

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
        if (!(o instanceof OfferBatchDepartSubmitDto)) return false;
        final OfferBatchDepartSubmitDto other = (OfferBatchDepartSubmitDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$offerIds = this.getOfferIds();
        final Object other$offerIds = other.getOfferIds();
        if (this$offerIds == null ? other$offerIds != null : !this$offerIds.equals(other$offerIds)) return false;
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
        return other instanceof OfferBatchDepartSubmitDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $offerIds = this.getOfferIds();
        result = result * PRIME + ($offerIds == null ? 43 : $offerIds.hashCode());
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
        return "OfferBatchDepartSubmitDto(shId=" + this.getShId() + ", offerIds=" + this.getOfferIds() + ", departTime=" + this.getDepartTime() + ", note=" + this.getNote() + ", attachment=" + this.getAttachment() + ")";
    }
}
