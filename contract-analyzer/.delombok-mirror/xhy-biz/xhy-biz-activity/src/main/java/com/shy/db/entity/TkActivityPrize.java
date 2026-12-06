package com.shy.db.entity;

import com.shy.common.dto.TenantShIdBody;
import com.shy.common.itfc.HasSort;
import com.shy.common.util.Valid;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Table(name = "`zp_activity_prize`")
public class TkActivityPrize implements Serializable, HasSort<Integer>, TenantShIdBody {
    /**
     * 主键id，确定某一活动
     */
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @NotNull(groups = Valid.Update.class, message = "id can\'t be null!")
    private Integer id;
    /**
     * 商会id
     */
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 活动id
     */
    @Column(name = "`activity_id`")
    @NotNull(groups = Valid.Create.class, message = "activityId can\'t be null!")
    private Integer activityId;
    /**
     * 一等奖二等奖
     */
    @Column(name = "`prize_level`")
    @NotBlank(groups = Valid.Create.class, message = "prizeLevel can\'t be null!")
    private String prizeLevel;
    /**
     * 奖品个数
     */
    @Column(name = "`prize_count`")
    @NotNull(groups = Valid.Create.class, message = "prizeCount can\'t be null!")
    private Integer prizeCount;
    /**
     * 奖品图片
     */
    @Column(name = "`prize_image`")
    private String prizeImage;
    /**
     * 奖品名字
     */
    @Column(name = "`prize_name`")
    @NotBlank(groups = Valid.Create.class, message = "prizeName can\'t be null!")
    private String prizeName;
    @Column
    private String sponsor;
    @Column
    private BigDecimal worth;
    /**
     * 是否软删除1表示删除
     */
    @Column(name = "`deleted`")
    private Integer deleted;
    /**
     * 排序号
     */
    @Column(name = "`sort_order`")
    @NotNull(groups = Valid.Create.class, message = "sortOrder can\'t be null!")
    private Integer sortOrder;
    /**
     * 预留字符串
     */
    @Column(name = "`reserve_str`")
    private String reserveStr;
    /**
     * 预留为抽奖范围0表示所有人
     */
    @Column(name = "`reserve_num`")
    @NotNull(groups = Valid.Create.class, message = "reserveNum can\'t be null!")
    private Integer reserveNum;
    /**
     * 可参与抽奖的议程，多个用','分隔，为空则默认参加任意议程均可参加抽奖
     */
    @Column(name = "agenda_num")
    private String agendaNum;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`create_user`")
    private String createUser;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`update_user`")
    private String updateUser;
    @Column(name = "`batch_lottery`")
    @NotNull(groups = Valid.Create.class, message = "batchLottery can\'t be null!")
    private Integer batchLottery;
    @Transient
    private Date receiveTime;
    @Transient
    private Integer prizeUserId;
    private static final long serialVersionUID = 1L;

    public TkActivityPrize() {
    }

    /**
     * 主键id，确定某一活动
     */
    public Integer getId() {
        return this.id;
    }

    /**
     * 商会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 活动id
     */
    public Integer getActivityId() {
        return this.activityId;
    }

    /**
     * 一等奖二等奖
     */
    public String getPrizeLevel() {
        return this.prizeLevel;
    }

    /**
     * 奖品个数
     */
    public Integer getPrizeCount() {
        return this.prizeCount;
    }

    /**
     * 奖品图片
     */
    public String getPrizeImage() {
        return this.prizeImage;
    }

    /**
     * 奖品名字
     */
    public String getPrizeName() {
        return this.prizeName;
    }

    public String getSponsor() {
        return this.sponsor;
    }

    public BigDecimal getWorth() {
        return this.worth;
    }

    /**
     * 是否软删除1表示删除
     */
    public Integer getDeleted() {
        return this.deleted;
    }

    /**
     * 排序号
     */
    public Integer getSortOrder() {
        return this.sortOrder;
    }

    /**
     * 预留字符串
     */
    public String getReserveStr() {
        return this.reserveStr;
    }

    /**
     * 预留为抽奖范围0表示所有人
     */
    public Integer getReserveNum() {
        return this.reserveNum;
    }

    /**
     * 可参与抽奖的议程，多个用','分隔，为空则默认参加任意议程均可参加抽奖
     */
    public String getAgendaNum() {
        return this.agendaNum;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public String getCreateUser() {
        return this.createUser;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public String getUpdateUser() {
        return this.updateUser;
    }

    public Integer getBatchLottery() {
        return this.batchLottery;
    }

    public Date getReceiveTime() {
        return this.receiveTime;
    }

    public Integer getPrizeUserId() {
        return this.prizeUserId;
    }

    /**
     * 主键id，确定某一活动
     */
    public void setId(final Integer id) {
        this.id = id;
    }

    /**
     * 商会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 活动id
     */
    public void setActivityId(final Integer activityId) {
        this.activityId = activityId;
    }

    /**
     * 一等奖二等奖
     */
    public void setPrizeLevel(final String prizeLevel) {
        this.prizeLevel = prizeLevel;
    }

    /**
     * 奖品个数
     */
    public void setPrizeCount(final Integer prizeCount) {
        this.prizeCount = prizeCount;
    }

    /**
     * 奖品图片
     */
    public void setPrizeImage(final String prizeImage) {
        this.prizeImage = prizeImage;
    }

    /**
     * 奖品名字
     */
    public void setPrizeName(final String prizeName) {
        this.prizeName = prizeName;
    }

    public void setSponsor(final String sponsor) {
        this.sponsor = sponsor;
    }

    public void setWorth(final BigDecimal worth) {
        this.worth = worth;
    }

    /**
     * 是否软删除1表示删除
     */
    public void setDeleted(final Integer deleted) {
        this.deleted = deleted;
    }

    /**
     * 排序号
     */
    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * 预留字符串
     */
    public void setReserveStr(final String reserveStr) {
        this.reserveStr = reserveStr;
    }

    /**
     * 预留为抽奖范围0表示所有人
     */
    public void setReserveNum(final Integer reserveNum) {
        this.reserveNum = reserveNum;
    }

    /**
     * 可参与抽奖的议程，多个用','分隔，为空则默认参加任意议程均可参加抽奖
     */
    public void setAgendaNum(final String agendaNum) {
        this.agendaNum = agendaNum;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setCreateUser(final String createUser) {
        this.createUser = createUser;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setUpdateUser(final String updateUser) {
        this.updateUser = updateUser;
    }

    public void setBatchLottery(final Integer batchLottery) {
        this.batchLottery = batchLottery;
    }

    public void setReceiveTime(final Date receiveTime) {
        this.receiveTime = receiveTime;
    }

    public void setPrizeUserId(final Integer prizeUserId) {
        this.prizeUserId = prizeUserId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof TkActivityPrize)) return false;
        final TkActivityPrize other = (TkActivityPrize) o;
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
        final Object this$prizeCount = this.getPrizeCount();
        final Object other$prizeCount = other.getPrizeCount();
        if (this$prizeCount == null ? other$prizeCount != null : !this$prizeCount.equals(other$prizeCount)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$reserveNum = this.getReserveNum();
        final Object other$reserveNum = other.getReserveNum();
        if (this$reserveNum == null ? other$reserveNum != null : !this$reserveNum.equals(other$reserveNum)) return false;
        final Object this$batchLottery = this.getBatchLottery();
        final Object other$batchLottery = other.getBatchLottery();
        if (this$batchLottery == null ? other$batchLottery != null : !this$batchLottery.equals(other$batchLottery)) return false;
        final Object this$prizeUserId = this.getPrizeUserId();
        final Object other$prizeUserId = other.getPrizeUserId();
        if (this$prizeUserId == null ? other$prizeUserId != null : !this$prizeUserId.equals(other$prizeUserId)) return false;
        final Object this$prizeLevel = this.getPrizeLevel();
        final Object other$prizeLevel = other.getPrizeLevel();
        if (this$prizeLevel == null ? other$prizeLevel != null : !this$prizeLevel.equals(other$prizeLevel)) return false;
        final Object this$prizeImage = this.getPrizeImage();
        final Object other$prizeImage = other.getPrizeImage();
        if (this$prizeImage == null ? other$prizeImage != null : !this$prizeImage.equals(other$prizeImage)) return false;
        final Object this$prizeName = this.getPrizeName();
        final Object other$prizeName = other.getPrizeName();
        if (this$prizeName == null ? other$prizeName != null : !this$prizeName.equals(other$prizeName)) return false;
        final Object this$sponsor = this.getSponsor();
        final Object other$sponsor = other.getSponsor();
        if (this$sponsor == null ? other$sponsor != null : !this$sponsor.equals(other$sponsor)) return false;
        final Object this$worth = this.getWorth();
        final Object other$worth = other.getWorth();
        if (this$worth == null ? other$worth != null : !this$worth.equals(other$worth)) return false;
        final Object this$reserveStr = this.getReserveStr();
        final Object other$reserveStr = other.getReserveStr();
        if (this$reserveStr == null ? other$reserveStr != null : !this$reserveStr.equals(other$reserveStr)) return false;
        final Object this$agendaNum = this.getAgendaNum();
        final Object other$agendaNum = other.getAgendaNum();
        if (this$agendaNum == null ? other$agendaNum != null : !this$agendaNum.equals(other$agendaNum)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$createUser = this.getCreateUser();
        final Object other$createUser = other.getCreateUser();
        if (this$createUser == null ? other$createUser != null : !this$createUser.equals(other$createUser)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$updateUser = this.getUpdateUser();
        final Object other$updateUser = other.getUpdateUser();
        if (this$updateUser == null ? other$updateUser != null : !this$updateUser.equals(other$updateUser)) return false;
        final Object this$receiveTime = this.getReceiveTime();
        final Object other$receiveTime = other.getReceiveTime();
        if (this$receiveTime == null ? other$receiveTime != null : !this$receiveTime.equals(other$receiveTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof TkActivityPrize;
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
        final Object $prizeCount = this.getPrizeCount();
        result = result * PRIME + ($prizeCount == null ? 43 : $prizeCount.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $reserveNum = this.getReserveNum();
        result = result * PRIME + ($reserveNum == null ? 43 : $reserveNum.hashCode());
        final Object $batchLottery = this.getBatchLottery();
        result = result * PRIME + ($batchLottery == null ? 43 : $batchLottery.hashCode());
        final Object $prizeUserId = this.getPrizeUserId();
        result = result * PRIME + ($prizeUserId == null ? 43 : $prizeUserId.hashCode());
        final Object $prizeLevel = this.getPrizeLevel();
        result = result * PRIME + ($prizeLevel == null ? 43 : $prizeLevel.hashCode());
        final Object $prizeImage = this.getPrizeImage();
        result = result * PRIME + ($prizeImage == null ? 43 : $prizeImage.hashCode());
        final Object $prizeName = this.getPrizeName();
        result = result * PRIME + ($prizeName == null ? 43 : $prizeName.hashCode());
        final Object $sponsor = this.getSponsor();
        result = result * PRIME + ($sponsor == null ? 43 : $sponsor.hashCode());
        final Object $worth = this.getWorth();
        result = result * PRIME + ($worth == null ? 43 : $worth.hashCode());
        final Object $reserveStr = this.getReserveStr();
        result = result * PRIME + ($reserveStr == null ? 43 : $reserveStr.hashCode());
        final Object $agendaNum = this.getAgendaNum();
        result = result * PRIME + ($agendaNum == null ? 43 : $agendaNum.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $createUser = this.getCreateUser();
        result = result * PRIME + ($createUser == null ? 43 : $createUser.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $updateUser = this.getUpdateUser();
        result = result * PRIME + ($updateUser == null ? 43 : $updateUser.hashCode());
        final Object $receiveTime = this.getReceiveTime();
        result = result * PRIME + ($receiveTime == null ? 43 : $receiveTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "TkActivityPrize(id=" + this.getId() + ", shId=" + this.getShId() + ", activityId=" + this.getActivityId() + ", prizeLevel=" + this.getPrizeLevel() + ", prizeCount=" + this.getPrizeCount() + ", prizeImage=" + this.getPrizeImage() + ", prizeName=" + this.getPrizeName() + ", sponsor=" + this.getSponsor() + ", worth=" + this.getWorth() + ", deleted=" + this.getDeleted() + ", sortOrder=" + this.getSortOrder() + ", reserveStr=" + this.getReserveStr() + ", reserveNum=" + this.getReserveNum() + ", agendaNum=" + this.getAgendaNum() + ", createTime=" + this.getCreateTime() + ", createUser=" + this.getCreateUser() + ", updateTime=" + this.getUpdateTime() + ", updateUser=" + this.getUpdateUser() + ", batchLottery=" + this.getBatchLottery() + ", receiveTime=" + this.getReceiveTime() + ", prizeUserId=" + this.getPrizeUserId() + ")";
    }
}
