package com.shy.db.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;

@Table(name = "`xhy_phone_list_config`")
public class XhyPhoneListConfig implements Serializable {
    /**
     * shId
     */
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    /**
     * 名片类型 1旧版 2新版
     */
    @Column(name = "`card_type`")
    private Byte cardType;
    /**
     * 会员名片顶部logo
     */
    @Column(name = "`card_logo`")
    private String cardLogo;
    /**
     * 通讯录籍贯展示级别  1地级市 2县级市
     */
    @Column(name = "`native_level`")
    private Byte nativeLevel;
    /**
     * 通讯录展示籍贯的父级行政编码
     */
    @Column(name = "`native_code`")
    private String nativeCode;
    /**
     * 通讯录展示区域的父级行政编码
     */
    @Column(name = "`region_code`")
    private String regionCode;
    /**
     * 通讯录区域展示级别  1地级市 2县级市
     */
    @Column(name = "`region_level`")
    private Byte regionLevel;
    /**
     * 通讯录默认显示筛选类型  1职务 2组织架构  3行业 4籍贯 5区域
     */
    @Column(name = "`phone_list_type`")
    private Byte phoneListType;
    /**
     * 通讯录总会名称
     */
    @Column(name = "`mall_list_primary_name`")
    private String mallListPrimaryName;
    /**
     * 通讯录分会展示形式 1横向 2纵向
     */
    @Column(name = "`mall_list_branch`")
    private Byte mallListBranch;
    /**
     * 通讯录是否展示分支机构
     */
    @Column(name = "`mall_list_branch_show`")
    private Integer mallListBranchShow;
    /**
     * 通讯录是否隔离展示
     */
    @Column(name = "`mall_list_branch_divide`")
    private Integer mallListBranchDivide;
    /**
     * 通讯录分类显示 1职务  2组织架构 3行业 4籍贯 5区域
     */
    @Column(name = "`mall_list_category`")
    private String mallListCategory;
    /**
     * 通讯录标签 1行业 2会龄 3社会职务 4籍贯 5区域
     */
    @Column(name = "`mall_list_tag`")
    private String mallListTag;
    /**
     * 通讯录自定义会员标签
     */
    @Column(name = "`mall_list_custom_member_tag`")
    private String mallListCustomMemberTag;
    /**
     * 联系显示 1负责人 2联系人
     */
    @Column(name = "`mall_list_contact`")
    private String mallListContact;
    /**
     * 是否允许交换名片
     */
    @Column(name = "`exchange_card_enable`")
    private Boolean exchangeCardEnable;
    /**
     * 通讯录展示会员数
     */
    @Column(name = "`show_member_count`")
    private Boolean showMemberCount;
    /**
     * 会员名录不显示欠费会员（仅对单位会员、个人会员有效）
     */
    @Column(name = "`hide_owe_fee`")
    private Boolean hideOweFee;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Transient
    private Integer shId;
    private static final long serialVersionUID = 1L;

    public Integer getId() {
        return id == null ? shId : id;
    }

    public XhyPhoneListConfig() {
    }

    /**
     * 名片类型 1旧版 2新版
     */
    public Byte getCardType() {
        return this.cardType;
    }

    /**
     * 会员名片顶部logo
     */
    public String getCardLogo() {
        return this.cardLogo;
    }

    /**
     * 通讯录籍贯展示级别  1地级市 2县级市
     */
    public Byte getNativeLevel() {
        return this.nativeLevel;
    }

    /**
     * 通讯录展示籍贯的父级行政编码
     */
    public String getNativeCode() {
        return this.nativeCode;
    }

    /**
     * 通讯录展示区域的父级行政编码
     */
    public String getRegionCode() {
        return this.regionCode;
    }

    /**
     * 通讯录区域展示级别  1地级市 2县级市
     */
    public Byte getRegionLevel() {
        return this.regionLevel;
    }

    /**
     * 通讯录默认显示筛选类型  1职务 2组织架构  3行业 4籍贯 5区域
     */
    public Byte getPhoneListType() {
        return this.phoneListType;
    }

    /**
     * 通讯录总会名称
     */
    public String getMallListPrimaryName() {
        return this.mallListPrimaryName;
    }

    /**
     * 通讯录分会展示形式 1横向 2纵向
     */
    public Byte getMallListBranch() {
        return this.mallListBranch;
    }

    /**
     * 通讯录是否展示分支机构
     */
    public Integer getMallListBranchShow() {
        return this.mallListBranchShow;
    }

    /**
     * 通讯录是否隔离展示
     */
    public Integer getMallListBranchDivide() {
        return this.mallListBranchDivide;
    }

    /**
     * 通讯录分类显示 1职务  2组织架构 3行业 4籍贯 5区域
     */
    public String getMallListCategory() {
        return this.mallListCategory;
    }

    /**
     * 通讯录标签 1行业 2会龄 3社会职务 4籍贯 5区域
     */
    public String getMallListTag() {
        return this.mallListTag;
    }

    /**
     * 通讯录自定义会员标签
     */
    public String getMallListCustomMemberTag() {
        return this.mallListCustomMemberTag;
    }

    /**
     * 联系显示 1负责人 2联系人
     */
    public String getMallListContact() {
        return this.mallListContact;
    }

    /**
     * 是否允许交换名片
     */
    public Boolean getExchangeCardEnable() {
        return this.exchangeCardEnable;
    }

    /**
     * 通讯录展示会员数
     */
    public Boolean getShowMemberCount() {
        return this.showMemberCount;
    }

    /**
     * 会员名录不显示欠费会员（仅对单位会员、个人会员有效）
     */
    public Boolean getHideOweFee() {
        return this.hideOweFee;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * shId
     */
    public void setId(final Integer id) {
        this.id = id;
    }

    /**
     * 名片类型 1旧版 2新版
     */
    public void setCardType(final Byte cardType) {
        this.cardType = cardType;
    }

    /**
     * 会员名片顶部logo
     */
    public void setCardLogo(final String cardLogo) {
        this.cardLogo = cardLogo;
    }

    /**
     * 通讯录籍贯展示级别  1地级市 2县级市
     */
    public void setNativeLevel(final Byte nativeLevel) {
        this.nativeLevel = nativeLevel;
    }

    /**
     * 通讯录展示籍贯的父级行政编码
     */
    public void setNativeCode(final String nativeCode) {
        this.nativeCode = nativeCode;
    }

    /**
     * 通讯录展示区域的父级行政编码
     */
    public void setRegionCode(final String regionCode) {
        this.regionCode = regionCode;
    }

    /**
     * 通讯录区域展示级别  1地级市 2县级市
     */
    public void setRegionLevel(final Byte regionLevel) {
        this.regionLevel = regionLevel;
    }

    /**
     * 通讯录默认显示筛选类型  1职务 2组织架构  3行业 4籍贯 5区域
     */
    public void setPhoneListType(final Byte phoneListType) {
        this.phoneListType = phoneListType;
    }

    /**
     * 通讯录总会名称
     */
    public void setMallListPrimaryName(final String mallListPrimaryName) {
        this.mallListPrimaryName = mallListPrimaryName;
    }

    /**
     * 通讯录分会展示形式 1横向 2纵向
     */
    public void setMallListBranch(final Byte mallListBranch) {
        this.mallListBranch = mallListBranch;
    }

    /**
     * 通讯录是否展示分支机构
     */
    public void setMallListBranchShow(final Integer mallListBranchShow) {
        this.mallListBranchShow = mallListBranchShow;
    }

    /**
     * 通讯录是否隔离展示
     */
    public void setMallListBranchDivide(final Integer mallListBranchDivide) {
        this.mallListBranchDivide = mallListBranchDivide;
    }

    /**
     * 通讯录分类显示 1职务  2组织架构 3行业 4籍贯 5区域
     */
    public void setMallListCategory(final String mallListCategory) {
        this.mallListCategory = mallListCategory;
    }

    /**
     * 通讯录标签 1行业 2会龄 3社会职务 4籍贯 5区域
     */
    public void setMallListTag(final String mallListTag) {
        this.mallListTag = mallListTag;
    }

    /**
     * 通讯录自定义会员标签
     */
    public void setMallListCustomMemberTag(final String mallListCustomMemberTag) {
        this.mallListCustomMemberTag = mallListCustomMemberTag;
    }

    /**
     * 联系显示 1负责人 2联系人
     */
    public void setMallListContact(final String mallListContact) {
        this.mallListContact = mallListContact;
    }

    /**
     * 是否允许交换名片
     */
    public void setExchangeCardEnable(final Boolean exchangeCardEnable) {
        this.exchangeCardEnable = exchangeCardEnable;
    }

    /**
     * 通讯录展示会员数
     */
    public void setShowMemberCount(final Boolean showMemberCount) {
        this.showMemberCount = showMemberCount;
    }

    /**
     * 会员名录不显示欠费会员（仅对单位会员、个人会员有效）
     */
    public void setHideOweFee(final Boolean hideOweFee) {
        this.hideOweFee = hideOweFee;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyPhoneListConfig)) return false;
        final XhyPhoneListConfig other = (XhyPhoneListConfig) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$cardType = this.getCardType();
        final Object other$cardType = other.getCardType();
        if (this$cardType == null ? other$cardType != null : !this$cardType.equals(other$cardType)) return false;
        final Object this$nativeLevel = this.getNativeLevel();
        final Object other$nativeLevel = other.getNativeLevel();
        if (this$nativeLevel == null ? other$nativeLevel != null : !this$nativeLevel.equals(other$nativeLevel)) return false;
        final Object this$regionLevel = this.getRegionLevel();
        final Object other$regionLevel = other.getRegionLevel();
        if (this$regionLevel == null ? other$regionLevel != null : !this$regionLevel.equals(other$regionLevel)) return false;
        final Object this$phoneListType = this.getPhoneListType();
        final Object other$phoneListType = other.getPhoneListType();
        if (this$phoneListType == null ? other$phoneListType != null : !this$phoneListType.equals(other$phoneListType)) return false;
        final Object this$mallListBranch = this.getMallListBranch();
        final Object other$mallListBranch = other.getMallListBranch();
        if (this$mallListBranch == null ? other$mallListBranch != null : !this$mallListBranch.equals(other$mallListBranch)) return false;
        final Object this$mallListBranchShow = this.getMallListBranchShow();
        final Object other$mallListBranchShow = other.getMallListBranchShow();
        if (this$mallListBranchShow == null ? other$mallListBranchShow != null : !this$mallListBranchShow.equals(other$mallListBranchShow)) return false;
        final Object this$mallListBranchDivide = this.getMallListBranchDivide();
        final Object other$mallListBranchDivide = other.getMallListBranchDivide();
        if (this$mallListBranchDivide == null ? other$mallListBranchDivide != null : !this$mallListBranchDivide.equals(other$mallListBranchDivide)) return false;
        final Object this$exchangeCardEnable = this.getExchangeCardEnable();
        final Object other$exchangeCardEnable = other.getExchangeCardEnable();
        if (this$exchangeCardEnable == null ? other$exchangeCardEnable != null : !this$exchangeCardEnable.equals(other$exchangeCardEnable)) return false;
        final Object this$showMemberCount = this.getShowMemberCount();
        final Object other$showMemberCount = other.getShowMemberCount();
        if (this$showMemberCount == null ? other$showMemberCount != null : !this$showMemberCount.equals(other$showMemberCount)) return false;
        final Object this$hideOweFee = this.getHideOweFee();
        final Object other$hideOweFee = other.getHideOweFee();
        if (this$hideOweFee == null ? other$hideOweFee != null : !this$hideOweFee.equals(other$hideOweFee)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$cardLogo = this.getCardLogo();
        final Object other$cardLogo = other.getCardLogo();
        if (this$cardLogo == null ? other$cardLogo != null : !this$cardLogo.equals(other$cardLogo)) return false;
        final Object this$nativeCode = this.getNativeCode();
        final Object other$nativeCode = other.getNativeCode();
        if (this$nativeCode == null ? other$nativeCode != null : !this$nativeCode.equals(other$nativeCode)) return false;
        final Object this$regionCode = this.getRegionCode();
        final Object other$regionCode = other.getRegionCode();
        if (this$regionCode == null ? other$regionCode != null : !this$regionCode.equals(other$regionCode)) return false;
        final Object this$mallListPrimaryName = this.getMallListPrimaryName();
        final Object other$mallListPrimaryName = other.getMallListPrimaryName();
        if (this$mallListPrimaryName == null ? other$mallListPrimaryName != null : !this$mallListPrimaryName.equals(other$mallListPrimaryName)) return false;
        final Object this$mallListCategory = this.getMallListCategory();
        final Object other$mallListCategory = other.getMallListCategory();
        if (this$mallListCategory == null ? other$mallListCategory != null : !this$mallListCategory.equals(other$mallListCategory)) return false;
        final Object this$mallListTag = this.getMallListTag();
        final Object other$mallListTag = other.getMallListTag();
        if (this$mallListTag == null ? other$mallListTag != null : !this$mallListTag.equals(other$mallListTag)) return false;
        final Object this$mallListCustomMemberTag = this.getMallListCustomMemberTag();
        final Object other$mallListCustomMemberTag = other.getMallListCustomMemberTag();
        if (this$mallListCustomMemberTag == null ? other$mallListCustomMemberTag != null : !this$mallListCustomMemberTag.equals(other$mallListCustomMemberTag)) return false;
        final Object this$mallListContact = this.getMallListContact();
        final Object other$mallListContact = other.getMallListContact();
        if (this$mallListContact == null ? other$mallListContact != null : !this$mallListContact.equals(other$mallListContact)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyPhoneListConfig;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $cardType = this.getCardType();
        result = result * PRIME + ($cardType == null ? 43 : $cardType.hashCode());
        final Object $nativeLevel = this.getNativeLevel();
        result = result * PRIME + ($nativeLevel == null ? 43 : $nativeLevel.hashCode());
        final Object $regionLevel = this.getRegionLevel();
        result = result * PRIME + ($regionLevel == null ? 43 : $regionLevel.hashCode());
        final Object $phoneListType = this.getPhoneListType();
        result = result * PRIME + ($phoneListType == null ? 43 : $phoneListType.hashCode());
        final Object $mallListBranch = this.getMallListBranch();
        result = result * PRIME + ($mallListBranch == null ? 43 : $mallListBranch.hashCode());
        final Object $mallListBranchShow = this.getMallListBranchShow();
        result = result * PRIME + ($mallListBranchShow == null ? 43 : $mallListBranchShow.hashCode());
        final Object $mallListBranchDivide = this.getMallListBranchDivide();
        result = result * PRIME + ($mallListBranchDivide == null ? 43 : $mallListBranchDivide.hashCode());
        final Object $exchangeCardEnable = this.getExchangeCardEnable();
        result = result * PRIME + ($exchangeCardEnable == null ? 43 : $exchangeCardEnable.hashCode());
        final Object $showMemberCount = this.getShowMemberCount();
        result = result * PRIME + ($showMemberCount == null ? 43 : $showMemberCount.hashCode());
        final Object $hideOweFee = this.getHideOweFee();
        result = result * PRIME + ($hideOweFee == null ? 43 : $hideOweFee.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $cardLogo = this.getCardLogo();
        result = result * PRIME + ($cardLogo == null ? 43 : $cardLogo.hashCode());
        final Object $nativeCode = this.getNativeCode();
        result = result * PRIME + ($nativeCode == null ? 43 : $nativeCode.hashCode());
        final Object $regionCode = this.getRegionCode();
        result = result * PRIME + ($regionCode == null ? 43 : $regionCode.hashCode());
        final Object $mallListPrimaryName = this.getMallListPrimaryName();
        result = result * PRIME + ($mallListPrimaryName == null ? 43 : $mallListPrimaryName.hashCode());
        final Object $mallListCategory = this.getMallListCategory();
        result = result * PRIME + ($mallListCategory == null ? 43 : $mallListCategory.hashCode());
        final Object $mallListTag = this.getMallListTag();
        result = result * PRIME + ($mallListTag == null ? 43 : $mallListTag.hashCode());
        final Object $mallListCustomMemberTag = this.getMallListCustomMemberTag();
        result = result * PRIME + ($mallListCustomMemberTag == null ? 43 : $mallListCustomMemberTag.hashCode());
        final Object $mallListContact = this.getMallListContact();
        result = result * PRIME + ($mallListContact == null ? 43 : $mallListContact.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyPhoneListConfig(id=" + this.getId() + ", cardType=" + this.getCardType() + ", cardLogo=" + this.getCardLogo() + ", nativeLevel=" + this.getNativeLevel() + ", nativeCode=" + this.getNativeCode() + ", regionCode=" + this.getRegionCode() + ", regionLevel=" + this.getRegionLevel() + ", phoneListType=" + this.getPhoneListType() + ", mallListPrimaryName=" + this.getMallListPrimaryName() + ", mallListBranch=" + this.getMallListBranch() + ", mallListBranchShow=" + this.getMallListBranchShow() + ", mallListBranchDivide=" + this.getMallListBranchDivide() + ", mallListCategory=" + this.getMallListCategory() + ", mallListTag=" + this.getMallListTag() + ", mallListCustomMemberTag=" + this.getMallListCustomMemberTag() + ", mallListContact=" + this.getMallListContact() + ", exchangeCardEnable=" + this.getExchangeCardEnable() + ", showMemberCount=" + this.getShowMemberCount() + ", hideOweFee=" + this.getHideOweFee() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", shId=" + this.getShId() + ")";
    }
}
