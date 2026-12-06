package com.shy.db.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.shy.common.dto.TenantShIdBody;
import com.shy.common.util.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Size;
import java.util.Date;
import java.util.List;

/**
 * 批量修改积分有效期请求参数。
 */
public class PointExpireUpdateDto implements TenantShIdBody {
    private static final int MAX_BATCH_SIZE = 500;
    private Integer shId;
    @NotEmpty(groups = Valid.Update.class, message = "积分记录不能为空")
    @Size(max = MAX_BATCH_SIZE, groups = Valid.Update.class, message = "单次最多修改500条积分记录")
    private List<Long> ids;
    /**
     * 有效期至，空表示永久有效。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date expireTime;

    public PointExpireUpdateDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public List<Long> getIds() {
        return this.ids;
    }

    /**
     * 有效期至，空表示永久有效。
     */
    public Date getExpireTime() {
        return this.expireTime;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setIds(final List<Long> ids) {
        this.ids = ids;
    }

    /**
     * 有效期至，空表示永久有效。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    public void setExpireTime(final Date expireTime) {
        this.expireTime = expireTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof PointExpireUpdateDto)) return false;
        final PointExpireUpdateDto other = (PointExpireUpdateDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$ids = this.getIds();
        final Object other$ids = other.getIds();
        if (this$ids == null ? other$ids != null : !this$ids.equals(other$ids)) return false;
        final Object this$expireTime = this.getExpireTime();
        final Object other$expireTime = other.getExpireTime();
        if (this$expireTime == null ? other$expireTime != null : !this$expireTime.equals(other$expireTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof PointExpireUpdateDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $ids = this.getIds();
        result = result * PRIME + ($ids == null ? 43 : $ids.hashCode());
        final Object $expireTime = this.getExpireTime();
        result = result * PRIME + ($expireTime == null ? 43 : $expireTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "PointExpireUpdateDto(shId=" + this.getShId() + ", ids=" + this.getIds() + ", expireTime=" + this.getExpireTime() + ")";
    }
}
