package com.shy.db.bo;

import java.util.ArrayList;
import java.util.List;

/**
 * 劳务代开发放 Excel 导入结果
 */
public class LaborAgencyImportResult {
    private int success;
    private int fail;
    private List<String> errors = new ArrayList<>();

    public LaborAgencyImportResult() {
    }

    public int getSuccess() {
        return this.success;
    }

    public int getFail() {
        return this.fail;
    }

    public List<String> getErrors() {
        return this.errors;
    }

    public void setSuccess(final int success) {
        this.success = success;
    }

    public void setFail(final int fail) {
        this.fail = fail;
    }

    public void setErrors(final List<String> errors) {
        this.errors = errors;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof LaborAgencyImportResult)) return false;
        final LaborAgencyImportResult other = (LaborAgencyImportResult) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.getSuccess() != other.getSuccess()) return false;
        if (this.getFail() != other.getFail()) return false;
        final Object this$errors = this.getErrors();
        final Object other$errors = other.getErrors();
        if (this$errors == null ? other$errors != null : !this$errors.equals(other$errors)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof LaborAgencyImportResult;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + this.getSuccess();
        result = result * PRIME + this.getFail();
        final Object $errors = this.getErrors();
        result = result * PRIME + ($errors == null ? 43 : $errors.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "LaborAgencyImportResult(success=" + this.getSuccess() + ", fail=" + this.getFail() + ", errors=" + this.getErrors() + ")";
    }
}
