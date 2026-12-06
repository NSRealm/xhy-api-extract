package com.shy.db.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;

@Table(name = "`xhy_activity_printer_setting`")
public class XhyActivityPrinterSetting implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`activity_id`")
    private Integer activityId;
    /**
     * 显示手机号
     */
    @Column(name = "`show_mobile`")
    private Boolean showMobile;
    /**
     * 是否能编辑打印信息
     */
    @Column(name = "`can_edit_print_info`")
    private Boolean canEditPrintInfo;
    /**
     * 打印背景图
     */
    @Column(name = "`background_image`")
    private String backgroundImage;
    /**
     * 打印单价
     */
    @Column(name = "`print_unit_price`")
    private String printUnitPrice;
    /**
     * 费用名称
     */
    @Column(name = "`fee_name`")
    private String feeName;
    /**
     * 显示房间
     */
    @Column(name = "`show_room`")
    private Boolean showRoom;
    @Column(name = "`name_card_config`")
    private String nameCardConfig;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    private static final long serialVersionUID = 1L;

    public XhyActivityPrinterSetting() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getActivityId() {
        return this.activityId;
    }

    /**
     * 显示手机号
     */
    public Boolean getShowMobile() {
        return this.showMobile;
    }

    /**
     * 是否能编辑打印信息
     */
    public Boolean getCanEditPrintInfo() {
        return this.canEditPrintInfo;
    }

    /**
     * 打印背景图
     */
    public String getBackgroundImage() {
        return this.backgroundImage;
    }

    /**
     * 打印单价
     */
    public String getPrintUnitPrice() {
        return this.printUnitPrice;
    }

    /**
     * 费用名称
     */
    public String getFeeName() {
        return this.feeName;
    }

    /**
     * 显示房间
     */
    public Boolean getShowRoom() {
        return this.showRoom;
    }

    public String getNameCardConfig() {
        return this.nameCardConfig;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setActivityId(final Integer activityId) {
        this.activityId = activityId;
    }

    /**
     * 显示手机号
     */
    public void setShowMobile(final Boolean showMobile) {
        this.showMobile = showMobile;
    }

    /**
     * 是否能编辑打印信息
     */
    public void setCanEditPrintInfo(final Boolean canEditPrintInfo) {
        this.canEditPrintInfo = canEditPrintInfo;
    }

    /**
     * 打印背景图
     */
    public void setBackgroundImage(final String backgroundImage) {
        this.backgroundImage = backgroundImage;
    }

    /**
     * 打印单价
     */
    public void setPrintUnitPrice(final String printUnitPrice) {
        this.printUnitPrice = printUnitPrice;
    }

    /**
     * 费用名称
     */
    public void setFeeName(final String feeName) {
        this.feeName = feeName;
    }

    /**
     * 显示房间
     */
    public void setShowRoom(final Boolean showRoom) {
        this.showRoom = showRoom;
    }

    public void setNameCardConfig(final String nameCardConfig) {
        this.nameCardConfig = nameCardConfig;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyActivityPrinterSetting)) return false;
        final XhyActivityPrinterSetting other = (XhyActivityPrinterSetting) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$activityId = this.getActivityId();
        final Object other$activityId = other.getActivityId();
        if (this$activityId == null ? other$activityId != null : !this$activityId.equals(other$activityId)) return false;
        final Object this$showMobile = this.getShowMobile();
        final Object other$showMobile = other.getShowMobile();
        if (this$showMobile == null ? other$showMobile != null : !this$showMobile.equals(other$showMobile)) return false;
        final Object this$canEditPrintInfo = this.getCanEditPrintInfo();
        final Object other$canEditPrintInfo = other.getCanEditPrintInfo();
        if (this$canEditPrintInfo == null ? other$canEditPrintInfo != null : !this$canEditPrintInfo.equals(other$canEditPrintInfo)) return false;
        final Object this$showRoom = this.getShowRoom();
        final Object other$showRoom = other.getShowRoom();
        if (this$showRoom == null ? other$showRoom != null : !this$showRoom.equals(other$showRoom)) return false;
        final Object this$backgroundImage = this.getBackgroundImage();
        final Object other$backgroundImage = other.getBackgroundImage();
        if (this$backgroundImage == null ? other$backgroundImage != null : !this$backgroundImage.equals(other$backgroundImage)) return false;
        final Object this$printUnitPrice = this.getPrintUnitPrice();
        final Object other$printUnitPrice = other.getPrintUnitPrice();
        if (this$printUnitPrice == null ? other$printUnitPrice != null : !this$printUnitPrice.equals(other$printUnitPrice)) return false;
        final Object this$feeName = this.getFeeName();
        final Object other$feeName = other.getFeeName();
        if (this$feeName == null ? other$feeName != null : !this$feeName.equals(other$feeName)) return false;
        final Object this$nameCardConfig = this.getNameCardConfig();
        final Object other$nameCardConfig = other.getNameCardConfig();
        if (this$nameCardConfig == null ? other$nameCardConfig != null : !this$nameCardConfig.equals(other$nameCardConfig)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyActivityPrinterSetting;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $activityId = this.getActivityId();
        result = result * PRIME + ($activityId == null ? 43 : $activityId.hashCode());
        final Object $showMobile = this.getShowMobile();
        result = result * PRIME + ($showMobile == null ? 43 : $showMobile.hashCode());
        final Object $canEditPrintInfo = this.getCanEditPrintInfo();
        result = result * PRIME + ($canEditPrintInfo == null ? 43 : $canEditPrintInfo.hashCode());
        final Object $showRoom = this.getShowRoom();
        result = result * PRIME + ($showRoom == null ? 43 : $showRoom.hashCode());
        final Object $backgroundImage = this.getBackgroundImage();
        result = result * PRIME + ($backgroundImage == null ? 43 : $backgroundImage.hashCode());
        final Object $printUnitPrice = this.getPrintUnitPrice();
        result = result * PRIME + ($printUnitPrice == null ? 43 : $printUnitPrice.hashCode());
        final Object $feeName = this.getFeeName();
        result = result * PRIME + ($feeName == null ? 43 : $feeName.hashCode());
        final Object $nameCardConfig = this.getNameCardConfig();
        result = result * PRIME + ($nameCardConfig == null ? 43 : $nameCardConfig.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyActivityPrinterSetting(id=" + this.getId() + ", shId=" + this.getShId() + ", activityId=" + this.getActivityId() + ", showMobile=" + this.getShowMobile() + ", canEditPrintInfo=" + this.getCanEditPrintInfo() + ", backgroundImage=" + this.getBackgroundImage() + ", printUnitPrice=" + this.getPrintUnitPrice() + ", feeName=" + this.getFeeName() + ", showRoom=" + this.getShowRoom() + ", nameCardConfig=" + this.getNameCardConfig() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
