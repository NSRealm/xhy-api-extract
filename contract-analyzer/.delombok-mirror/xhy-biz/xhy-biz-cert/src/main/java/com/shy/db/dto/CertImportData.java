package com.shy.db.dto;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.db.entity.ZpMemberCert;
import java.util.List;

public class CertImportData {
    private Integer shId;
    private Integer certId;
    private Integer errorNum;
    private List<ZpMemberCert> addList;
    private List<UserFormDto> addUserList;
    private List<FormFieldBo> addResultList;
    private List<String> unknownList;
    private Boolean certNoIsHidden;

    public CertImportData() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getCertId() {
        return this.certId;
    }

    public Integer getErrorNum() {
        return this.errorNum;
    }

    public List<ZpMemberCert> getAddList() {
        return this.addList;
    }

    public List<UserFormDto> getAddUserList() {
        return this.addUserList;
    }

    public List<FormFieldBo> getAddResultList() {
        return this.addResultList;
    }

    public List<String> getUnknownList() {
        return this.unknownList;
    }

    public Boolean getCertNoIsHidden() {
        return this.certNoIsHidden;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setCertId(final Integer certId) {
        this.certId = certId;
    }

    public void setErrorNum(final Integer errorNum) {
        this.errorNum = errorNum;
    }

    public void setAddList(final List<ZpMemberCert> addList) {
        this.addList = addList;
    }

    public void setAddUserList(final List<UserFormDto> addUserList) {
        this.addUserList = addUserList;
    }

    public void setAddResultList(final List<FormFieldBo> addResultList) {
        this.addResultList = addResultList;
    }

    public void setUnknownList(final List<String> unknownList) {
        this.unknownList = unknownList;
    }

    public void setCertNoIsHidden(final Boolean certNoIsHidden) {
        this.certNoIsHidden = certNoIsHidden;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CertImportData)) return false;
        final CertImportData other = (CertImportData) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$certId = this.getCertId();
        final Object other$certId = other.getCertId();
        if (this$certId == null ? other$certId != null : !this$certId.equals(other$certId)) return false;
        final Object this$errorNum = this.getErrorNum();
        final Object other$errorNum = other.getErrorNum();
        if (this$errorNum == null ? other$errorNum != null : !this$errorNum.equals(other$errorNum)) return false;
        final Object this$certNoIsHidden = this.getCertNoIsHidden();
        final Object other$certNoIsHidden = other.getCertNoIsHidden();
        if (this$certNoIsHidden == null ? other$certNoIsHidden != null : !this$certNoIsHidden.equals(other$certNoIsHidden)) return false;
        final Object this$addList = this.getAddList();
        final Object other$addList = other.getAddList();
        if (this$addList == null ? other$addList != null : !this$addList.equals(other$addList)) return false;
        final Object this$addUserList = this.getAddUserList();
        final Object other$addUserList = other.getAddUserList();
        if (this$addUserList == null ? other$addUserList != null : !this$addUserList.equals(other$addUserList)) return false;
        final Object this$addResultList = this.getAddResultList();
        final Object other$addResultList = other.getAddResultList();
        if (this$addResultList == null ? other$addResultList != null : !this$addResultList.equals(other$addResultList)) return false;
        final Object this$unknownList = this.getUnknownList();
        final Object other$unknownList = other.getUnknownList();
        if (this$unknownList == null ? other$unknownList != null : !this$unknownList.equals(other$unknownList)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CertImportData;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $certId = this.getCertId();
        result = result * PRIME + ($certId == null ? 43 : $certId.hashCode());
        final Object $errorNum = this.getErrorNum();
        result = result * PRIME + ($errorNum == null ? 43 : $errorNum.hashCode());
        final Object $certNoIsHidden = this.getCertNoIsHidden();
        result = result * PRIME + ($certNoIsHidden == null ? 43 : $certNoIsHidden.hashCode());
        final Object $addList = this.getAddList();
        result = result * PRIME + ($addList == null ? 43 : $addList.hashCode());
        final Object $addUserList = this.getAddUserList();
        result = result * PRIME + ($addUserList == null ? 43 : $addUserList.hashCode());
        final Object $addResultList = this.getAddResultList();
        result = result * PRIME + ($addResultList == null ? 43 : $addResultList.hashCode());
        final Object $unknownList = this.getUnknownList();
        result = result * PRIME + ($unknownList == null ? 43 : $unknownList.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CertImportData(shId=" + this.getShId() + ", certId=" + this.getCertId() + ", errorNum=" + this.getErrorNum() + ", addList=" + this.getAddList() + ", addUserList=" + this.getAddUserList() + ", addResultList=" + this.getAddResultList() + ", unknownList=" + this.getUnknownList() + ", certNoIsHidden=" + this.getCertNoIsHidden() + ")";
    }
}
