package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_chamber_audit`")
public class ZpChamberAudit implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 商会id
     */
    @Column(name = "`sh_id`")
    private Integer shId;

    /**
     * 商会名字
     */
    @Column(name = "`chamber_name`")
    private String chamberName;

    /**
     * 商会logo
     */
    @Column(name = "`logo`")
    private String logo;

    /**
     * 商会地址
     */
    @Column(name = "`address`")
    private String address;

    /**
     * 商会登记证书
     */
    @Column(name = "`register_cert_img`")
    private String registerCertImg;

    /**
     * 会长姓名
     */
    @Column(name = "`president`")
    private String president;

    /**
     * 会长单位
     */
    @Column(name = "`president_unit`")
    private String presidentUnit;

    /**
     * 秘书姓名
     */
    @Column(name = "`secretary_name`")
    private String secretaryName;

    /**
     * 秘书职务
     */
    @Column(name = "`secretary_job`")
    private String secretaryJob;

    /**
     * 用户手机号码
     */
    @Column(name = "`secretary_mobile`")
    private String secretaryMobile;

    /**
     * 审核 -1未通过 0未审核 1审核通过
     */
    @Column(name = "`audit`")
    private Integer audit;

    @Column(name = "`create_time`")
    private Date createTime;

    @Column(name = "`create_user`")
    private String createUser;

    @Column(name = "`update_user`")
    private String updateUser;

    @Column(name = "`update_time`")
    private Date updateTime;

    /**
     * 逻辑删除
     */
    @Column(name = "`deleted`")
    private Boolean deleted;

    private static final long serialVersionUID = 1L;

    public String getCreateUser() {
        return createUser;
    }

    public void setCreateUser(String createUser) {
        this.createUser = createUser;
    }

    public String getUpdateUser() {
        return updateUser;
    }

    public void setUpdateUser(String updateUser) {
        this.updateUser = updateUser;
    }

    /**
     * @return id
     */
    public Long getId() {
        return id;
    }

    /**
     * @param id
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * 获取商会id
     *
     * @return sh_id - 商会id
     */
    public Integer getShId() {
        return shId;
    }

    /**
     * 设置商会id
     *
     * @param shId 商会id
     */
    public void setShId(Integer shId) {
        this.shId = shId;
    }

    /**
     * 获取商会名字
     *
     * @return chamber_name - 商会名字
     */
    public String getChamberName() {
        return chamberName;
    }

    /**
     * 设置商会名字
     *
     * @param chamberName 商会名字
     */
    public void setChamberName(String chamberName) {
        this.chamberName = chamberName;
    }

    /**
     * 获取商会logo
     *
     * @return logo - 商会logo
     */
    public String getLogo() {
        return logo;
    }

    /**
     * 设置商会logo
     *
     * @param logo 商会logo
     */
    public void setLogo(String logo) {
        this.logo = logo;
    }

    /**
     * 获取商会地址
     *
     * @return address - 商会地址
     */
    public String getAddress() {
        return address;
    }

    /**
     * 设置商会地址
     *
     * @param address 商会地址
     */
    public void setAddress(String address) {
        this.address = address;
    }

    /**
     * 获取商会登记证书
     *
     * @return register_cert_img - 商会登记证书
     */
    public String getRegisterCertImg() {
        return registerCertImg;
    }

    /**
     * 设置商会登记证书
     *
     * @param registerCertImg 商会登记证书
     */
    public void setRegisterCertImg(String registerCertImg) {
        this.registerCertImg = registerCertImg;
    }

    /**
     * 获取会长姓名
     *
     * @return president - 会长姓名
     */
    public String getPresident() {
        return president;
    }

    /**
     * 设置会长姓名
     *
     * @param president 会长姓名
     */
    public void setPresident(String president) {
        this.president = president;
    }

    /**
     * 获取会长单位
     *
     * @return president_unit - 会长单位
     */
    public String getPresidentUnit() {
        return presidentUnit;
    }

    /**
     * 设置会长单位
     *
     * @param presidentUnit 会长单位
     */
    public void setPresidentUnit(String presidentUnit) {
        this.presidentUnit = presidentUnit;
    }

    /**
     * 获取秘书姓名
     *
     * @return secretary_name - 秘书姓名
     */
    public String getSecretaryName() {
        return secretaryName;
    }

    /**
     * 设置秘书姓名
     *
     * @param secretaryName 秘书姓名
     */
    public void setSecretaryName(String secretaryName) {
        this.secretaryName = secretaryName;
    }

    /**
     * 获取秘书手机号
     *
     * @return secretary_job - 秘书手机号
     */
    public String getSecretaryJob() {
        return secretaryJob;
    }

    /**
     * 设置秘书手机号
     *
     * @param secretaryJob 秘书手机号
     */
    public void setSecretaryJob(String secretaryJob) {
        this.secretaryJob = secretaryJob;
    }

    /**
     * 获取用户手机号码
     *
     * @return secretary_mobile - 用户手机号码
     */
    public String getSecretaryMobile() {
        return secretaryMobile;
    }

    /**
     * 设置用户手机号码
     *
     * @param secretaryMobile 用户手机号码
     */
    public void setSecretaryMobile(String secretaryMobile) {
        this.secretaryMobile = secretaryMobile;
    }

    /**
     * 获取审核 -1未通过 0未审核 1审核通过
     *
     * @return audit - 审核 -1未通过 0未审核 1审核通过
     */
    public Integer getAudit() {
        return audit;
    }

    /**
     * 设置审核 -1未通过 0未审核 1审核通过
     *
     * @param audit 审核 -1未通过 0未审核 1审核通过
     */
    public void setAudit(Integer audit) {
        this.audit = audit;
    }

    /**
     * @return create_time
     */
    public Date getCreateTime() {
        return createTime;
    }

    /**
     * @param createTime
     */
    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    /**
     * @return update_time
     */
    public Date getUpdateTime() {
        return updateTime;
    }

    /**
     * @param updateTime
     */
    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 获取逻辑删除
     *
     * @return deleted - 逻辑删除
     */
    public Boolean getDeleted() {
        return deleted;
    }

    /**
     * 设置逻辑删除
     *
     * @param deleted 逻辑删除
     */
    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", shId=").append(shId);
        sb.append(", chamberName=").append(chamberName);
        sb.append(", logo=").append(logo);
        sb.append(", address=").append(address);
        sb.append(", registerCertImg=").append(registerCertImg);
        sb.append(", president=").append(president);
        sb.append(", presidentUnit=").append(presidentUnit);
        sb.append(", secretaryName=").append(secretaryName);
        sb.append(", secretaryJob=").append(secretaryJob);
        sb.append(", secretaryMobile=").append(secretaryMobile);
        sb.append(", audit=").append(audit);
        sb.append(", createTime=").append(createTime);
        sb.append(", updateTime=").append(updateTime);
        sb.append(", deleted=").append(deleted);
        sb.append(", serialVersionUID=").append(serialVersionUID);
        sb.append("]");
        return sb.toString();
    }

    @Override
    public boolean equals(Object that) {
        if (this == that) {
            return true;
        }
        if (that == null) {
            return false;
        }
        if (getClass() != that.getClass()) {
            return false;
        }
        ZpChamberAudit other = (ZpChamberAudit) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
                && (this.getShId() == null ? other.getShId() == null : this.getShId().equals(other.getShId()))
                && (this.getChamberName() == null ? other.getChamberName() == null : this.getChamberName().equals(other.getChamberName()))
                && (this.getLogo() == null ? other.getLogo() == null : this.getLogo().equals(other.getLogo()))
                && (this.getAddress() == null ? other.getAddress() == null : this.getAddress().equals(other.getAddress()))
                && (this.getRegisterCertImg() == null ? other.getRegisterCertImg() == null : this.getRegisterCertImg().equals(other.getRegisterCertImg()))
                && (this.getPresident() == null ? other.getPresident() == null : this.getPresident().equals(other.getPresident()))
                && (this.getPresidentUnit() == null ? other.getPresidentUnit() == null : this.getPresidentUnit().equals(other.getPresidentUnit()))
                && (this.getSecretaryName() == null ? other.getSecretaryName() == null : this.getSecretaryName().equals(other.getSecretaryName()))
                && (this.getSecretaryJob() == null ? other.getSecretaryJob() == null : this.getSecretaryJob().equals(other.getSecretaryJob()))
                && (this.getSecretaryMobile() == null ? other.getSecretaryMobile() == null : this.getSecretaryMobile().equals(other.getSecretaryMobile()))
                && (this.getAudit() == null ? other.getAudit() == null : this.getAudit().equals(other.getAudit()))
                && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()))
                && (this.getUpdateTime() == null ? other.getUpdateTime() == null : this.getUpdateTime().equals(other.getUpdateTime()))
                && (this.getDeleted() == null ? other.getDeleted() == null : this.getDeleted().equals(other.getDeleted()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getShId() == null) ? 0 : getShId().hashCode());
        result = prime * result + ((getChamberName() == null) ? 0 : getChamberName().hashCode());
        result = prime * result + ((getLogo() == null) ? 0 : getLogo().hashCode());
        result = prime * result + ((getAddress() == null) ? 0 : getAddress().hashCode());
        result = prime * result + ((getRegisterCertImg() == null) ? 0 : getRegisterCertImg().hashCode());
        result = prime * result + ((getPresident() == null) ? 0 : getPresident().hashCode());
        result = prime * result + ((getPresidentUnit() == null) ? 0 : getPresidentUnit().hashCode());
        result = prime * result + ((getSecretaryName() == null) ? 0 : getSecretaryName().hashCode());
        result = prime * result + ((getSecretaryJob() == null) ? 0 : getSecretaryJob().hashCode());
        result = prime * result + ((getSecretaryMobile() == null) ? 0 : getSecretaryMobile().hashCode());
        result = prime * result + ((getAudit() == null) ? 0 : getAudit().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        result = prime * result + ((getDeleted() == null) ? 0 : getDeleted().hashCode());
        return result;
    }
}