package com.shy.db.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.List;

/**
 * 报名信息导入-导入结果汇总。
 *
 * @author lxl
 */
@Schema(description = "报名信息导入-导入结果汇总")
public class SignUpFieldInfoImportResultVo implements Serializable {
    @Schema(description = "总行数（不含表头）")
    private Integer total;
    @Schema(description = "导入成功行数")
    private Integer success;
    @Schema(description = "导入失败行数")
    private Integer failed;
    @Schema(description = "其中值真正发生变化的行数")
    private Integer changed;
    @Schema(description = "已发送通知的用户数（按人去重）")
    private Integer notified;
    @Schema(description = "逐行结果")
    private List<SignUpFieldInfoImportVo> rows;
    private static final long serialVersionUID = 1L;

    public SignUpFieldInfoImportResultVo() {
    }

    public Integer getTotal() {
        return this.total;
    }

    public Integer getSuccess() {
        return this.success;
    }

    public Integer getFailed() {
        return this.failed;
    }

    public Integer getChanged() {
        return this.changed;
    }

    public Integer getNotified() {
        return this.notified;
    }

    public List<SignUpFieldInfoImportVo> getRows() {
        return this.rows;
    }

    public void setTotal(final Integer total) {
        this.total = total;
    }

    public void setSuccess(final Integer success) {
        this.success = success;
    }

    public void setFailed(final Integer failed) {
        this.failed = failed;
    }

    public void setChanged(final Integer changed) {
        this.changed = changed;
    }

    public void setNotified(final Integer notified) {
        this.notified = notified;
    }

    public void setRows(final List<SignUpFieldInfoImportVo> rows) {
        this.rows = rows;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SignUpFieldInfoImportResultVo)) return false;
        final SignUpFieldInfoImportResultVo other = (SignUpFieldInfoImportResultVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$total = this.getTotal();
        final Object other$total = other.getTotal();
        if (this$total == null ? other$total != null : !this$total.equals(other$total)) return false;
        final Object this$success = this.getSuccess();
        final Object other$success = other.getSuccess();
        if (this$success == null ? other$success != null : !this$success.equals(other$success)) return false;
        final Object this$failed = this.getFailed();
        final Object other$failed = other.getFailed();
        if (this$failed == null ? other$failed != null : !this$failed.equals(other$failed)) return false;
        final Object this$changed = this.getChanged();
        final Object other$changed = other.getChanged();
        if (this$changed == null ? other$changed != null : !this$changed.equals(other$changed)) return false;
        final Object this$notified = this.getNotified();
        final Object other$notified = other.getNotified();
        if (this$notified == null ? other$notified != null : !this$notified.equals(other$notified)) return false;
        final Object this$rows = this.getRows();
        final Object other$rows = other.getRows();
        if (this$rows == null ? other$rows != null : !this$rows.equals(other$rows)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SignUpFieldInfoImportResultVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $total = this.getTotal();
        result = result * PRIME + ($total == null ? 43 : $total.hashCode());
        final Object $success = this.getSuccess();
        result = result * PRIME + ($success == null ? 43 : $success.hashCode());
        final Object $failed = this.getFailed();
        result = result * PRIME + ($failed == null ? 43 : $failed.hashCode());
        final Object $changed = this.getChanged();
        result = result * PRIME + ($changed == null ? 43 : $changed.hashCode());
        final Object $notified = this.getNotified();
        result = result * PRIME + ($notified == null ? 43 : $notified.hashCode());
        final Object $rows = this.getRows();
        result = result * PRIME + ($rows == null ? 43 : $rows.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SignUpFieldInfoImportResultVo(total=" + this.getTotal() + ", success=" + this.getSuccess() + ", failed=" + this.getFailed() + ", changed=" + this.getChanged() + ", notified=" + this.getNotified() + ", rows=" + this.getRows() + ")";
    }
}
