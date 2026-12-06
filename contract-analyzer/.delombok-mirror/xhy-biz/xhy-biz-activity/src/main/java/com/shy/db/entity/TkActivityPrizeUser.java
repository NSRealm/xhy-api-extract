package com.shy.db.entity;

import com.shy.common.dto.TenantShIdBody;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_activity_prize_user`")
public class TkActivityPrizeUser implements Serializable, TenantShIdBody {
    /**
     * 主键id，确定某一活动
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
     * 本次活动id
     */
    @Column(name = "`activity_id`")
    @NotNull(message = "activityId can\'t be null!")
    private Integer activityId;
    @Column(name = "`act_user_id`")
    private Long actUserId;
    /**
     * 奖品id
     */
    @Column(name = "`prize_id`")
    @NotNull(message = "prizeId can\'t be null!")
    private Integer prizeId;
    /**
     * 中奖人id
     */
    @Column(name = "`user_id`")
    private Long userId;
    /**
     * 中奖人名字
     */
    @Column(name = "`username`")
    private String username;
    /**
     * 中奖人图片
     */
    @Column(name = "`user_image`")
    private String userImage;
    /**
     * 领奖时间
     */
    @Column(name = "`receive_time`")
    private Date receiveTime;
    /**
     * 注解
     */
    @Column(name = "`note`")
    private String note;
    /**
     * 是否取消领奖，1表示取消领奖
     */
    @Column(name = "`cancel`")
    private Integer cancel;
    /**
     * 是否软删除1表示删除
     */
    @Column(name = "`deleted`")
    private Integer deleted;
    /**
     * 预留整型字段
     */
    @Column(name = "`reserve_num`")
    private Integer reserveNum;
    /**
     * 预留字符串
     */
    @Column(name = "`reserve_str`")
    private String reserveStr;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`create_user`")
    private String createUser;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`update_user`")
    private String updateUser;
    @Transient
    private String mobile;
    /**
     * 表示一等奖，表示二等奖
     */
    @Transient
    private String prizeLevel;
    @Transient
    private String prizeName;
    @Transient
    private String prizeImage;
    private static final long serialVersionUID = 1L;

    public TkActivityPrizeUser() {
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
     * 本次活动id
     */
    public Integer getActivityId() {
        return this.activityId;
    }

    public Long getActUserId() {
        return this.actUserId;
    }

    /**
     * 奖品id
     */
    public Integer getPrizeId() {
        return this.prizeId;
    }

    /**
     * 中奖人id
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 中奖人名字
     */
    public String getUsername() {
        return this.username;
    }

    /**
     * 中奖人图片
     */
    public String getUserImage() {
        return this.userImage;
    }

    /**
     * 领奖时间
     */
    public Date getReceiveTime() {
        return this.receiveTime;
    }

    /**
     * 注解
     */
    public String getNote() {
        return this.note;
    }

    /**
     * 是否取消领奖，1表示取消领奖
     */
    public Integer getCancel() {
        return this.cancel;
    }

    /**
     * 是否软删除1表示删除
     */
    public Integer getDeleted() {
        return this.deleted;
    }

    /**
     * 预留整型字段
     */
    public Integer getReserveNum() {
        return this.reserveNum;
    }

    /**
     * 预留字符串
     */
    public String getReserveStr() {
        return this.reserveStr;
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

    public String getMobile() {
        return this.mobile;
    }

    /**
     * 表示一等奖，表示二等奖
     */
    public String getPrizeLevel() {
        return this.prizeLevel;
    }

    public String getPrizeName() {
        return this.prizeName;
    }

    public String getPrizeImage() {
        return this.prizeImage;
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
     * 本次活动id
     */
    public void setActivityId(final Integer activityId) {
        this.activityId = activityId;
    }

    public void setActUserId(final Long actUserId) {
        this.actUserId = actUserId;
    }

    /**
     * 奖品id
     */
    public void setPrizeId(final Integer prizeId) {
        this.prizeId = prizeId;
    }

    /**
     * 中奖人id
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 中奖人名字
     */
    public void setUsername(final String username) {
        this.username = username;
    }

    /**
     * 中奖人图片
     */
    public void setUserImage(final String userImage) {
        this.userImage = userImage;
    }

    /**
     * 领奖时间
     */
    public void setReceiveTime(final Date receiveTime) {
        this.receiveTime = receiveTime;
    }

    /**
     * 注解
     */
    public void setNote(final String note) {
        this.note = note;
    }

    /**
     * 是否取消领奖，1表示取消领奖
     */
    public void setCancel(final Integer cancel) {
        this.cancel = cancel;
    }

    /**
     * 是否软删除1表示删除
     */
    public void setDeleted(final Integer deleted) {
        this.deleted = deleted;
    }

    /**
     * 预留整型字段
     */
    public void setReserveNum(final Integer reserveNum) {
        this.reserveNum = reserveNum;
    }

    /**
     * 预留字符串
     */
    public void setReserveStr(final String reserveStr) {
        this.reserveStr = reserveStr;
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

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    /**
     * 表示一等奖，表示二等奖
     */
    public void setPrizeLevel(final String prizeLevel) {
        this.prizeLevel = prizeLevel;
    }

    public void setPrizeName(final String prizeName) {
        this.prizeName = prizeName;
    }

    public void setPrizeImage(final String prizeImage) {
        this.prizeImage = prizeImage;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof TkActivityPrizeUser)) return false;
        final TkActivityPrizeUser other = (TkActivityPrizeUser) o;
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
        final Object this$actUserId = this.getActUserId();
        final Object other$actUserId = other.getActUserId();
        if (this$actUserId == null ? other$actUserId != null : !this$actUserId.equals(other$actUserId)) return false;
        final Object this$prizeId = this.getPrizeId();
        final Object other$prizeId = other.getPrizeId();
        if (this$prizeId == null ? other$prizeId != null : !this$prizeId.equals(other$prizeId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$cancel = this.getCancel();
        final Object other$cancel = other.getCancel();
        if (this$cancel == null ? other$cancel != null : !this$cancel.equals(other$cancel)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$reserveNum = this.getReserveNum();
        final Object other$reserveNum = other.getReserveNum();
        if (this$reserveNum == null ? other$reserveNum != null : !this$reserveNum.equals(other$reserveNum)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$userImage = this.getUserImage();
        final Object other$userImage = other.getUserImage();
        if (this$userImage == null ? other$userImage != null : !this$userImage.equals(other$userImage)) return false;
        final Object this$receiveTime = this.getReceiveTime();
        final Object other$receiveTime = other.getReceiveTime();
        if (this$receiveTime == null ? other$receiveTime != null : !this$receiveTime.equals(other$receiveTime)) return false;
        final Object this$note = this.getNote();
        final Object other$note = other.getNote();
        if (this$note == null ? other$note != null : !this$note.equals(other$note)) return false;
        final Object this$reserveStr = this.getReserveStr();
        final Object other$reserveStr = other.getReserveStr();
        if (this$reserveStr == null ? other$reserveStr != null : !this$reserveStr.equals(other$reserveStr)) return false;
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
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$prizeLevel = this.getPrizeLevel();
        final Object other$prizeLevel = other.getPrizeLevel();
        if (this$prizeLevel == null ? other$prizeLevel != null : !this$prizeLevel.equals(other$prizeLevel)) return false;
        final Object this$prizeName = this.getPrizeName();
        final Object other$prizeName = other.getPrizeName();
        if (this$prizeName == null ? other$prizeName != null : !this$prizeName.equals(other$prizeName)) return false;
        final Object this$prizeImage = this.getPrizeImage();
        final Object other$prizeImage = other.getPrizeImage();
        if (this$prizeImage == null ? other$prizeImage != null : !this$prizeImage.equals(other$prizeImage)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof TkActivityPrizeUser;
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
        final Object $actUserId = this.getActUserId();
        result = result * PRIME + ($actUserId == null ? 43 : $actUserId.hashCode());
        final Object $prizeId = this.getPrizeId();
        result = result * PRIME + ($prizeId == null ? 43 : $prizeId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $cancel = this.getCancel();
        result = result * PRIME + ($cancel == null ? 43 : $cancel.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $reserveNum = this.getReserveNum();
        result = result * PRIME + ($reserveNum == null ? 43 : $reserveNum.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $userImage = this.getUserImage();
        result = result * PRIME + ($userImage == null ? 43 : $userImage.hashCode());
        final Object $receiveTime = this.getReceiveTime();
        result = result * PRIME + ($receiveTime == null ? 43 : $receiveTime.hashCode());
        final Object $note = this.getNote();
        result = result * PRIME + ($note == null ? 43 : $note.hashCode());
        final Object $reserveStr = this.getReserveStr();
        result = result * PRIME + ($reserveStr == null ? 43 : $reserveStr.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $createUser = this.getCreateUser();
        result = result * PRIME + ($createUser == null ? 43 : $createUser.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $updateUser = this.getUpdateUser();
        result = result * PRIME + ($updateUser == null ? 43 : $updateUser.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $prizeLevel = this.getPrizeLevel();
        result = result * PRIME + ($prizeLevel == null ? 43 : $prizeLevel.hashCode());
        final Object $prizeName = this.getPrizeName();
        result = result * PRIME + ($prizeName == null ? 43 : $prizeName.hashCode());
        final Object $prizeImage = this.getPrizeImage();
        result = result * PRIME + ($prizeImage == null ? 43 : $prizeImage.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "TkActivityPrizeUser(id=" + this.getId() + ", shId=" + this.getShId() + ", activityId=" + this.getActivityId() + ", actUserId=" + this.getActUserId() + ", prizeId=" + this.getPrizeId() + ", userId=" + this.getUserId() + ", username=" + this.getUsername() + ", userImage=" + this.getUserImage() + ", receiveTime=" + this.getReceiveTime() + ", note=" + this.getNote() + ", cancel=" + this.getCancel() + ", deleted=" + this.getDeleted() + ", reserveNum=" + this.getReserveNum() + ", reserveStr=" + this.getReserveStr() + ", createTime=" + this.getCreateTime() + ", createUser=" + this.getCreateUser() + ", updateTime=" + this.getUpdateTime() + ", updateUser=" + this.getUpdateUser() + ", mobile=" + this.getMobile() + ", prizeLevel=" + this.getPrizeLevel() + ", prizeName=" + this.getPrizeName() + ", prizeImage=" + this.getPrizeImage() + ")";
    }
}
