package com.shy.db.dto;

import com.shy.common.dto.TenantShIdBody;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

public class ActivityBatchManageDto implements TenantShIdBody {
    private Integer shId;
    @NotEmpty(message = "ids不能为空")
    private List<Integer> ids;
    @NotNull(message = "independentManage不能为空")
    private Boolean independentManage;
    private List<Long> adminUserList;

    public ActivityBatchManageDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public List<Integer> getIds() {
        return this.ids;
    }

    public Boolean getIndependentManage() {
        return this.independentManage;
    }

    public List<Long> getAdminUserList() {
        return this.adminUserList;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setIds(final List<Integer> ids) {
        this.ids = ids;
    }

    public void setIndependentManage(final Boolean independentManage) {
        this.independentManage = independentManage;
    }

    public void setAdminUserList(final List<Long> adminUserList) {
        this.adminUserList = adminUserList;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivityBatchManageDto)) return false;
        final ActivityBatchManageDto other = (ActivityBatchManageDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$independentManage = this.getIndependentManage();
        final Object other$independentManage = other.getIndependentManage();
        if (this$independentManage == null ? other$independentManage != null : !this$independentManage.equals(other$independentManage)) return false;
        final Object this$ids = this.getIds();
        final Object other$ids = other.getIds();
        if (this$ids == null ? other$ids != null : !this$ids.equals(other$ids)) return false;
        final Object this$adminUserList = this.getAdminUserList();
        final Object other$adminUserList = other.getAdminUserList();
        if (this$adminUserList == null ? other$adminUserList != null : !this$adminUserList.equals(other$adminUserList)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivityBatchManageDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $independentManage = this.getIndependentManage();
        result = result * PRIME + ($independentManage == null ? 43 : $independentManage.hashCode());
        final Object $ids = this.getIds();
        result = result * PRIME + ($ids == null ? 43 : $ids.hashCode());
        final Object $adminUserList = this.getAdminUserList();
        result = result * PRIME + ($adminUserList == null ? 43 : $adminUserList.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActivityBatchManageDto(shId=" + this.getShId() + ", ids=" + this.getIds() + ", independentManage=" + this.getIndependentManage() + ", adminUserList=" + this.getAdminUserList() + ")";
    }
}
