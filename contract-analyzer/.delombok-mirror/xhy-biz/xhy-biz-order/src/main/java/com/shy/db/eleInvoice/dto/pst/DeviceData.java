package com.shy.db.eleInvoice.dto.pst;

import java.util.Date;

public class DeviceData {
    private String id;
    private String createUser;
    private String createDept;
    private Date createTime;
    private String updateUser;
    private Date updateTime;
    private int status;
    private int isDeleted;
    private String tenantId;
    private String taxNo;
    private String taxName;
    private String appid;
    private String sbbh;
    private String plx;
    private String kpfs;
    private String devId;
    private String dpAppid;
    private String dpAppsecret;
    private String dpSignature;
    private int isuse;
    private String serip;
    private String serport;
    private String printName;
    private int isInit;
    private String fplxdms;
    private String alias;
    private String companyDetailId;
    private String pgType;
    private String bsryxm;
    private String dlfs;

    public DeviceData() {
    }

    public String getId() {
        return this.id;
    }

    public String getCreateUser() {
        return this.createUser;
    }

    public String getCreateDept() {
        return this.createDept;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public String getUpdateUser() {
        return this.updateUser;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public int getStatus() {
        return this.status;
    }

    public int getIsDeleted() {
        return this.isDeleted;
    }

    public String getTenantId() {
        return this.tenantId;
    }

    public String getTaxNo() {
        return this.taxNo;
    }

    public String getTaxName() {
        return this.taxName;
    }

    public String getAppid() {
        return this.appid;
    }

    public String getSbbh() {
        return this.sbbh;
    }

    public String getPlx() {
        return this.plx;
    }

    public String getKpfs() {
        return this.kpfs;
    }

    public String getDevId() {
        return this.devId;
    }

    public String getDpAppid() {
        return this.dpAppid;
    }

    public String getDpAppsecret() {
        return this.dpAppsecret;
    }

    public String getDpSignature() {
        return this.dpSignature;
    }

    public int getIsuse() {
        return this.isuse;
    }

    public String getSerip() {
        return this.serip;
    }

    public String getSerport() {
        return this.serport;
    }

    public String getPrintName() {
        return this.printName;
    }

    public int getIsInit() {
        return this.isInit;
    }

    public String getFplxdms() {
        return this.fplxdms;
    }

    public String getAlias() {
        return this.alias;
    }

    public String getCompanyDetailId() {
        return this.companyDetailId;
    }

    public String getPgType() {
        return this.pgType;
    }

    public String getBsryxm() {
        return this.bsryxm;
    }

    public String getDlfs() {
        return this.dlfs;
    }

    public void setId(final String id) {
        this.id = id;
    }

    public void setCreateUser(final String createUser) {
        this.createUser = createUser;
    }

    public void setCreateDept(final String createDept) {
        this.createDept = createDept;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateUser(final String updateUser) {
        this.updateUser = updateUser;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setStatus(final int status) {
        this.status = status;
    }

    public void setIsDeleted(final int isDeleted) {
        this.isDeleted = isDeleted;
    }

    public void setTenantId(final String tenantId) {
        this.tenantId = tenantId;
    }

    public void setTaxNo(final String taxNo) {
        this.taxNo = taxNo;
    }

    public void setTaxName(final String taxName) {
        this.taxName = taxName;
    }

    public void setAppid(final String appid) {
        this.appid = appid;
    }

    public void setSbbh(final String sbbh) {
        this.sbbh = sbbh;
    }

    public void setPlx(final String plx) {
        this.plx = plx;
    }

    public void setKpfs(final String kpfs) {
        this.kpfs = kpfs;
    }

    public void setDevId(final String devId) {
        this.devId = devId;
    }

    public void setDpAppid(final String dpAppid) {
        this.dpAppid = dpAppid;
    }

    public void setDpAppsecret(final String dpAppsecret) {
        this.dpAppsecret = dpAppsecret;
    }

    public void setDpSignature(final String dpSignature) {
        this.dpSignature = dpSignature;
    }

    public void setIsuse(final int isuse) {
        this.isuse = isuse;
    }

    public void setSerip(final String serip) {
        this.serip = serip;
    }

    public void setSerport(final String serport) {
        this.serport = serport;
    }

    public void setPrintName(final String printName) {
        this.printName = printName;
    }

    public void setIsInit(final int isInit) {
        this.isInit = isInit;
    }

    public void setFplxdms(final String fplxdms) {
        this.fplxdms = fplxdms;
    }

    public void setAlias(final String alias) {
        this.alias = alias;
    }

    public void setCompanyDetailId(final String companyDetailId) {
        this.companyDetailId = companyDetailId;
    }

    public void setPgType(final String pgType) {
        this.pgType = pgType;
    }

    public void setBsryxm(final String bsryxm) {
        this.bsryxm = bsryxm;
    }

    public void setDlfs(final String dlfs) {
        this.dlfs = dlfs;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DeviceData)) return false;
        final DeviceData other = (DeviceData) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.getStatus() != other.getStatus()) return false;
        if (this.getIsDeleted() != other.getIsDeleted()) return false;
        if (this.getIsuse() != other.getIsuse()) return false;
        if (this.getIsInit() != other.getIsInit()) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$createUser = this.getCreateUser();
        final Object other$createUser = other.getCreateUser();
        if (this$createUser == null ? other$createUser != null : !this$createUser.equals(other$createUser)) return false;
        final Object this$createDept = this.getCreateDept();
        final Object other$createDept = other.getCreateDept();
        if (this$createDept == null ? other$createDept != null : !this$createDept.equals(other$createDept)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateUser = this.getUpdateUser();
        final Object other$updateUser = other.getUpdateUser();
        if (this$updateUser == null ? other$updateUser != null : !this$updateUser.equals(other$updateUser)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$tenantId = this.getTenantId();
        final Object other$tenantId = other.getTenantId();
        if (this$tenantId == null ? other$tenantId != null : !this$tenantId.equals(other$tenantId)) return false;
        final Object this$taxNo = this.getTaxNo();
        final Object other$taxNo = other.getTaxNo();
        if (this$taxNo == null ? other$taxNo != null : !this$taxNo.equals(other$taxNo)) return false;
        final Object this$taxName = this.getTaxName();
        final Object other$taxName = other.getTaxName();
        if (this$taxName == null ? other$taxName != null : !this$taxName.equals(other$taxName)) return false;
        final Object this$appid = this.getAppid();
        final Object other$appid = other.getAppid();
        if (this$appid == null ? other$appid != null : !this$appid.equals(other$appid)) return false;
        final Object this$sbbh = this.getSbbh();
        final Object other$sbbh = other.getSbbh();
        if (this$sbbh == null ? other$sbbh != null : !this$sbbh.equals(other$sbbh)) return false;
        final Object this$plx = this.getPlx();
        final Object other$plx = other.getPlx();
        if (this$plx == null ? other$plx != null : !this$plx.equals(other$plx)) return false;
        final Object this$kpfs = this.getKpfs();
        final Object other$kpfs = other.getKpfs();
        if (this$kpfs == null ? other$kpfs != null : !this$kpfs.equals(other$kpfs)) return false;
        final Object this$devId = this.getDevId();
        final Object other$devId = other.getDevId();
        if (this$devId == null ? other$devId != null : !this$devId.equals(other$devId)) return false;
        final Object this$dpAppid = this.getDpAppid();
        final Object other$dpAppid = other.getDpAppid();
        if (this$dpAppid == null ? other$dpAppid != null : !this$dpAppid.equals(other$dpAppid)) return false;
        final Object this$dpAppsecret = this.getDpAppsecret();
        final Object other$dpAppsecret = other.getDpAppsecret();
        if (this$dpAppsecret == null ? other$dpAppsecret != null : !this$dpAppsecret.equals(other$dpAppsecret)) return false;
        final Object this$dpSignature = this.getDpSignature();
        final Object other$dpSignature = other.getDpSignature();
        if (this$dpSignature == null ? other$dpSignature != null : !this$dpSignature.equals(other$dpSignature)) return false;
        final Object this$serip = this.getSerip();
        final Object other$serip = other.getSerip();
        if (this$serip == null ? other$serip != null : !this$serip.equals(other$serip)) return false;
        final Object this$serport = this.getSerport();
        final Object other$serport = other.getSerport();
        if (this$serport == null ? other$serport != null : !this$serport.equals(other$serport)) return false;
        final Object this$printName = this.getPrintName();
        final Object other$printName = other.getPrintName();
        if (this$printName == null ? other$printName != null : !this$printName.equals(other$printName)) return false;
        final Object this$fplxdms = this.getFplxdms();
        final Object other$fplxdms = other.getFplxdms();
        if (this$fplxdms == null ? other$fplxdms != null : !this$fplxdms.equals(other$fplxdms)) return false;
        final Object this$alias = this.getAlias();
        final Object other$alias = other.getAlias();
        if (this$alias == null ? other$alias != null : !this$alias.equals(other$alias)) return false;
        final Object this$companyDetailId = this.getCompanyDetailId();
        final Object other$companyDetailId = other.getCompanyDetailId();
        if (this$companyDetailId == null ? other$companyDetailId != null : !this$companyDetailId.equals(other$companyDetailId)) return false;
        final Object this$pgType = this.getPgType();
        final Object other$pgType = other.getPgType();
        if (this$pgType == null ? other$pgType != null : !this$pgType.equals(other$pgType)) return false;
        final Object this$bsryxm = this.getBsryxm();
        final Object other$bsryxm = other.getBsryxm();
        if (this$bsryxm == null ? other$bsryxm != null : !this$bsryxm.equals(other$bsryxm)) return false;
        final Object this$dlfs = this.getDlfs();
        final Object other$dlfs = other.getDlfs();
        if (this$dlfs == null ? other$dlfs != null : !this$dlfs.equals(other$dlfs)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DeviceData;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + this.getStatus();
        result = result * PRIME + this.getIsDeleted();
        result = result * PRIME + this.getIsuse();
        result = result * PRIME + this.getIsInit();
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $createUser = this.getCreateUser();
        result = result * PRIME + ($createUser == null ? 43 : $createUser.hashCode());
        final Object $createDept = this.getCreateDept();
        result = result * PRIME + ($createDept == null ? 43 : $createDept.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateUser = this.getUpdateUser();
        result = result * PRIME + ($updateUser == null ? 43 : $updateUser.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $tenantId = this.getTenantId();
        result = result * PRIME + ($tenantId == null ? 43 : $tenantId.hashCode());
        final Object $taxNo = this.getTaxNo();
        result = result * PRIME + ($taxNo == null ? 43 : $taxNo.hashCode());
        final Object $taxName = this.getTaxName();
        result = result * PRIME + ($taxName == null ? 43 : $taxName.hashCode());
        final Object $appid = this.getAppid();
        result = result * PRIME + ($appid == null ? 43 : $appid.hashCode());
        final Object $sbbh = this.getSbbh();
        result = result * PRIME + ($sbbh == null ? 43 : $sbbh.hashCode());
        final Object $plx = this.getPlx();
        result = result * PRIME + ($plx == null ? 43 : $plx.hashCode());
        final Object $kpfs = this.getKpfs();
        result = result * PRIME + ($kpfs == null ? 43 : $kpfs.hashCode());
        final Object $devId = this.getDevId();
        result = result * PRIME + ($devId == null ? 43 : $devId.hashCode());
        final Object $dpAppid = this.getDpAppid();
        result = result * PRIME + ($dpAppid == null ? 43 : $dpAppid.hashCode());
        final Object $dpAppsecret = this.getDpAppsecret();
        result = result * PRIME + ($dpAppsecret == null ? 43 : $dpAppsecret.hashCode());
        final Object $dpSignature = this.getDpSignature();
        result = result * PRIME + ($dpSignature == null ? 43 : $dpSignature.hashCode());
        final Object $serip = this.getSerip();
        result = result * PRIME + ($serip == null ? 43 : $serip.hashCode());
        final Object $serport = this.getSerport();
        result = result * PRIME + ($serport == null ? 43 : $serport.hashCode());
        final Object $printName = this.getPrintName();
        result = result * PRIME + ($printName == null ? 43 : $printName.hashCode());
        final Object $fplxdms = this.getFplxdms();
        result = result * PRIME + ($fplxdms == null ? 43 : $fplxdms.hashCode());
        final Object $alias = this.getAlias();
        result = result * PRIME + ($alias == null ? 43 : $alias.hashCode());
        final Object $companyDetailId = this.getCompanyDetailId();
        result = result * PRIME + ($companyDetailId == null ? 43 : $companyDetailId.hashCode());
        final Object $pgType = this.getPgType();
        result = result * PRIME + ($pgType == null ? 43 : $pgType.hashCode());
        final Object $bsryxm = this.getBsryxm();
        result = result * PRIME + ($bsryxm == null ? 43 : $bsryxm.hashCode());
        final Object $dlfs = this.getDlfs();
        result = result * PRIME + ($dlfs == null ? 43 : $dlfs.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DeviceData(id=" + this.getId() + ", createUser=" + this.getCreateUser() + ", createDept=" + this.getCreateDept() + ", createTime=" + this.getCreateTime() + ", updateUser=" + this.getUpdateUser() + ", updateTime=" + this.getUpdateTime() + ", status=" + this.getStatus() + ", isDeleted=" + this.getIsDeleted() + ", tenantId=" + this.getTenantId() + ", taxNo=" + this.getTaxNo() + ", taxName=" + this.getTaxName() + ", appid=" + this.getAppid() + ", sbbh=" + this.getSbbh() + ", plx=" + this.getPlx() + ", kpfs=" + this.getKpfs() + ", devId=" + this.getDevId() + ", dpAppid=" + this.getDpAppid() + ", dpAppsecret=" + this.getDpAppsecret() + ", dpSignature=" + this.getDpSignature() + ", isuse=" + this.getIsuse() + ", serip=" + this.getSerip() + ", serport=" + this.getSerport() + ", printName=" + this.getPrintName() + ", isInit=" + this.getIsInit() + ", fplxdms=" + this.getFplxdms() + ", alias=" + this.getAlias() + ", companyDetailId=" + this.getCompanyDetailId() + ", pgType=" + this.getPgType() + ", bsryxm=" + this.getBsryxm() + ", dlfs=" + this.getDlfs() + ")";
    }
}
