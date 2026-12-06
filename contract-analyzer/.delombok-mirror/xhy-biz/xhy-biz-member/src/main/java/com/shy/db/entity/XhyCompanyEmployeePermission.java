package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Table(name = "`xhy_company_employee_permission`")
public class XhyCompanyEmployeePermission implements Serializable {

    /**
     * 主键
     */
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * 商会id
     */
    @Column(name = "`sh_id`")
    private Integer shId;

    /**
     * 0 非认证员工 1 认证员工
     */
    @Column(name = "`type`")
    private Integer type;

    /**
     * 给于全部会员权限
     */
    @Column(name = "`member_permission`")
    private Boolean memberPermission;

    /**
     * 是否继承享受活动会员价
     */
    @Column(name = "`enjoy_member_price`")
    private Boolean enjoyMemberPrice;

    /**
     * 单位会员员工申请个人会员是否享受折扣
     */
    @Column(name = "`enjoy_employee_discount`")
    private Boolean enjoyEmployeeDiscount;

    /**
     * 普通员工是否可为单位缴纳会费，独立于会员权益和员工会费折扣
     * 请求省略时保留 null，由读取方解释为允许，避免旧客户端覆盖已关闭的配置。
     */
    @Column(name = "`allow_company_member_fee_payment`")
    private Boolean allowCompanyMemberFeePayment;

    /**
     * 单位会员员工申请个人会员的折扣
     */
    @Column(name = "`employee_discount`")
    private BigDecimal employeeDiscount;

    /**
     * 是否继承查看文件库
     */
    @Column(name = "`special_file_access`")
    private Boolean specialFileAccess;

    /**
     * 是否继承查看通讯录
     */
    @Column(name = "`address_book_access`")
    private Boolean addressBookAccess;

    /**
     * 是否继承查看名片
     */
    @Column(name = "`business_card_access`")
    private Boolean businessCardAccess;

    /**
     * 是否继承查看供应
     */
    @Column(name = "`supply_access`")
    private Boolean supplyAccess;

    /**
     * 是否继承查看需求
     */
    @Column(name = "`demand_access`")
    private Boolean demandAccess;

    /**
     * 是否继承查看电子会刊
     */
    @Column(name = "`periodical_access`")
    private Boolean periodicalAccess;

    /**
     * 是否继承查看需求
     */
    @Column(name = "`enjoy_member_discount_price`")
    private Boolean enjoyMemberDiscountPrice;

    /**
     * 创建时间
     */
    @Column(name = "`create_time`")
    private Date createTime;

    /**
     * 更新时间
     */
    @Column(name = "`update_time`")
    private Date updateTime;

    /**
     * 逻辑删除
     */
    @Column(name = "`deleted`")
    private Boolean deleted;

    private static final long serialVersionUID = 1L;

    public Boolean getMemberPermission() {
        return memberPermission;
    }

    public void setMemberPermission(Boolean memberPermission) {
        this.memberPermission = memberPermission;
    }

    /**
     * 获取主键
     *
     * @return id - 主键
     */
    public Integer getId() {
        return id;
    }

    /**
     * 设置主键
     *
     * @param id 主键
     */
    public void setId(Integer id) {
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
     * 获取0 非认证员工 1 认证员工
     *
     * @return type - 0 非认证员工 1 认证员工
     */
    public Integer getType() {
        return type;
    }

    /**
     * 设置0 非认证员工 1 认证员工
     *
     * @param type 0 非认证员工 1 认证员工
     */
    public void setType(Integer type) {
        this.type = type;
    }

    /**
     * 获取是否继承享受活动会员价
     *
     * @return enjoy_member_price - 是否继承享受活动会员价
     */
    public Boolean getEnjoyMemberPrice() {
        return enjoyMemberPrice;
    }

    /**
     * 设置是否继承享受活动会员价
     *
     * @param enjoyMemberPrice 是否继承享受活动会员价
     */
    public void setEnjoyMemberPrice(Boolean enjoyMemberPrice) {
        this.enjoyMemberPrice = enjoyMemberPrice;
    }

    /**
     * 获取是否继承查看文件库
     *
     * @return special_file_access - 是否继承查看文件库
     */
    public Boolean getSpecialFileAccess() {
        return specialFileAccess;
    }

    /**
     * 设置是否继承查看文件库
     *
     * @param specialFileAccess 是否继承查看文件库
     */
    public void setSpecialFileAccess(Boolean specialFileAccess) {
        this.specialFileAccess = specialFileAccess;
    }

    /**
     * 获取是否继承查看通讯录
     *
     * @return address_book_access - 是否继承查看通讯录
     */
    public Boolean getAddressBookAccess() {
        return addressBookAccess;
    }

    /**
     * 设置是否继承查看通讯录
     *
     * @param addressBookAccess 是否继承查看通讯录
     */
    public void setAddressBookAccess(Boolean addressBookAccess) {
        this.addressBookAccess = addressBookAccess;
    }

    /**
     * 获取是否继承查看名片
     *
     * @return business_card_access - 是否继承查看名片
     */
    public Boolean getBusinessCardAccess() {
        return businessCardAccess;
    }

    /**
     * 设置是否继承查看名片
     *
     * @param businessCardAccess 是否继承查看名片
     */
    public void setBusinessCardAccess(Boolean businessCardAccess) {
        this.businessCardAccess = businessCardAccess;
    }

    /**
     * 获取是否继承查看供应
     *
     * @return supply_access - 是否继承查看供应
     */
    public Boolean getSupplyAccess() {
        return supplyAccess;
    }

    /**
     * 设置是否继承查看供应
     *
     * @param supplyAccess 是否继承查看供应
     */
    public void setSupplyAccess(Boolean supplyAccess) {
        this.supplyAccess = supplyAccess;
    }

    /**
     * 获取是否继承查看需求
     *
     * @return demand_access - 是否继承查看需求
     */
    public Boolean getDemandAccess() {
        return demandAccess;
    }

    /**
     * 设置是否继承查看需求
     *
     * @param demandAccess 是否继承查看需求
     */
    public void setDemandAccess(Boolean demandAccess) {
        this.demandAccess = demandAccess;
    }

    public Boolean getEnjoyMemberDiscountPrice() {
        return enjoyMemberDiscountPrice;
    }

    public void setEnjoyMemberDiscountPrice(Boolean enjoyMemberDiscountPrice) {
        this.enjoyMemberDiscountPrice = enjoyMemberDiscountPrice;
    }

    public Boolean getPeriodicalAccess() {
        return periodicalAccess;
    }

    public void setPeriodicalAccess(Boolean periodicalAccess) {
        this.periodicalAccess = periodicalAccess;
    }

    /**
     * 获取创建时间
     *
     * @return create_time - 创建时间
     */
    public Date getCreateTime() {
        return createTime;
    }

    /**
     * 设置创建时间
     *
     * @param createTime 创建时间
     */
    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    /**
     * 获取更新时间
     *
     * @return update_time - 更新时间
     */
    public Date getUpdateTime() {
        return updateTime;
    }

    /**
     * 设置更新时间
     *
     * @param updateTime 更新时间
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

    public Boolean getEnjoyEmployeeDiscount() {
        return enjoyEmployeeDiscount;
    }

    public void setEnjoyEmployeeDiscount(Boolean enjoyEmployeeDiscount) {
        this.enjoyEmployeeDiscount = enjoyEmployeeDiscount;
    }

    public Boolean getAllowCompanyMemberFeePayment() {
        return allowCompanyMemberFeePayment;
    }

    public void setAllowCompanyMemberFeePayment(Boolean allowCompanyMemberFeePayment) {
        this.allowCompanyMemberFeePayment = allowCompanyMemberFeePayment;
    }

    public BigDecimal getEmployeeDiscount() {
        return employeeDiscount;
    }

    public void setEmployeeDiscount(BigDecimal employeeDiscount) {
        this.employeeDiscount = employeeDiscount;
    }

    @Override
    public String toString() {
        String sb = getClass().getSimpleName() +
                " [" +
                "Hash = " + hashCode() +
                ", id=" + id +
                ", shId=" + shId +
                ", type=" + type +
                ", enjoyMemberPrice=" + enjoyMemberPrice +
                ", specialFileAccess=" + specialFileAccess +
                ", addressBookAccess=" + addressBookAccess +
                ", businessCardAccess=" + businessCardAccess +
                ", supplyAccess=" + supplyAccess +
                ", demandAccess=" + demandAccess +
                ", createTime=" + createTime +
                ", updateTime=" + updateTime +
                ", deleted=" + deleted +
                ", serialVersionUID=" + serialVersionUID +
                "]";
        return sb;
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
        XhyCompanyEmployeePermission other = (XhyCompanyEmployeePermission) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
            && (this.getShId() == null ? other.getShId() == null : this.getShId().equals(other.getShId()))
            && (this.getType() == null ? other.getType() == null : this.getType().equals(other.getType()))
            && (this.getEnjoyMemberPrice() == null ? other.getEnjoyMemberPrice() == null : this.getEnjoyMemberPrice().equals(other.getEnjoyMemberPrice()))
            && (this.getSpecialFileAccess() == null ? other.getSpecialFileAccess() == null : this.getSpecialFileAccess().equals(other.getSpecialFileAccess()))
            && (this.getAddressBookAccess() == null ? other.getAddressBookAccess() == null : this.getAddressBookAccess().equals(other.getAddressBookAccess()))
            && (this.getBusinessCardAccess() == null ? other.getBusinessCardAccess() == null : this.getBusinessCardAccess().equals(other.getBusinessCardAccess()))
            && (this.getSupplyAccess() == null ? other.getSupplyAccess() == null : this.getSupplyAccess().equals(other.getSupplyAccess()))
            && (this.getDemandAccess() == null ? other.getDemandAccess() == null : this.getDemandAccess().equals(other.getDemandAccess()))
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
        result = prime * result + ((getType() == null) ? 0 : getType().hashCode());
        result = prime * result + ((getEnjoyMemberPrice() == null) ? 0 : getEnjoyMemberPrice().hashCode());
        result = prime * result + ((getSpecialFileAccess() == null) ? 0 : getSpecialFileAccess().hashCode());
        result = prime * result + ((getAddressBookAccess() == null) ? 0 : getAddressBookAccess().hashCode());
        result = prime * result + ((getBusinessCardAccess() == null) ? 0 : getBusinessCardAccess().hashCode());
        result = prime * result + ((getSupplyAccess() == null) ? 0 : getSupplyAccess().hashCode());
        result = prime * result + ((getDemandAccess() == null) ? 0 : getDemandAccess().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        result = prime * result + ((getDeleted() == null) ? 0 : getDeleted().hashCode());
        return result;
    }

    public XhyCompanyEmployeePermission() {
    }

    public XhyCompanyEmployeePermission(Integer shId, Integer type, Boolean enjoyMemberPrice,
                                        Boolean specialFileAccess, Boolean addressBookAccess, Boolean businessCardAccess,
                                        Boolean supplyAccess, Boolean demandAccess, Boolean enjoyMemberDiscountPrice, Date createTime,
                                        Date updateTime, Boolean deleted) {
        this.shId = shId;
        this.type = type;
        this.enjoyMemberPrice = enjoyMemberPrice;
        this.specialFileAccess = specialFileAccess;
        this.addressBookAccess = addressBookAccess;
        this.businessCardAccess = businessCardAccess;
        this.supplyAccess = supplyAccess;
        this.demandAccess = demandAccess;
        this.enjoyMemberDiscountPrice = enjoyMemberDiscountPrice;
        this.createTime = createTime;
        this.updateTime = updateTime;
        this.deleted = deleted;
    }
}
