package com.shy.db.vo;

import java.util.List;

/**
 * 印章列表（接口 5 出参）。
 * <p>
 * {@code syncError=true} 表示爱签不可用：此时不返回可能过期的本地副本（爱签查不到就报错，R8 口径）。
 */
public class AsignSealListVo {
    private List<AsignSealVo> list;
    private Boolean syncError;
    /**
     * 爱签不可用时的原因（前端提示「检查爱签授权」）
     */
    private String syncErrorMessage;

    public AsignSealListVo() {
    }

    public List<AsignSealVo> getList() {
        return this.list;
    }

    public Boolean getSyncError() {
        return this.syncError;
    }

    /**
     * 爱签不可用时的原因（前端提示「检查爱签授权」）
     */
    public String getSyncErrorMessage() {
        return this.syncErrorMessage;
    }

    public void setList(final List<AsignSealVo> list) {
        this.list = list;
    }

    public void setSyncError(final Boolean syncError) {
        this.syncError = syncError;
    }

    /**
     * 爱签不可用时的原因（前端提示「检查爱签授权」）
     */
    public void setSyncErrorMessage(final String syncErrorMessage) {
        this.syncErrorMessage = syncErrorMessage;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof AsignSealListVo)) return false;
        final AsignSealListVo other = (AsignSealListVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$syncError = this.getSyncError();
        final Object other$syncError = other.getSyncError();
        if (this$syncError == null ? other$syncError != null : !this$syncError.equals(other$syncError)) return false;
        final Object this$list = this.getList();
        final Object other$list = other.getList();
        if (this$list == null ? other$list != null : !this$list.equals(other$list)) return false;
        final Object this$syncErrorMessage = this.getSyncErrorMessage();
        final Object other$syncErrorMessage = other.getSyncErrorMessage();
        if (this$syncErrorMessage == null ? other$syncErrorMessage != null : !this$syncErrorMessage.equals(other$syncErrorMessage)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof AsignSealListVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $syncError = this.getSyncError();
        result = result * PRIME + ($syncError == null ? 43 : $syncError.hashCode());
        final Object $list = this.getList();
        result = result * PRIME + ($list == null ? 43 : $list.hashCode());
        final Object $syncErrorMessage = this.getSyncErrorMessage();
        result = result * PRIME + ($syncErrorMessage == null ? 43 : $syncErrorMessage.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "AsignSealListVo(list=" + this.getList() + ", syncError=" + this.getSyncError() + ", syncErrorMessage=" + this.getSyncErrorMessage() + ")";
    }
}
