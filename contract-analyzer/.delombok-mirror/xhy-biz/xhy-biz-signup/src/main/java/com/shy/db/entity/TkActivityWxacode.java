package com.shy.db.entity;

import com.shy.common.enums.WxCodeTypeEnum;
import org.apache.commons.lang3.StringUtils;
import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_activity_wxacode`")
public class TkActivityWxacode implements Serializable {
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
     * 活动id
     */
    @Deprecated
    @Column(name = "`activity_id`")
    private Integer activityId;
    /**
     * 签到二维码图片
     */
    @Column(name = "`activity_wxacode`")
    private String activityWxacode;
    /**
     * 签退二维码图片
     */
    @Column(name = "`check_out_code`")
    private String checkOutCode;
    /**
     * 打卡二维码图片（活动开启「签到打卡」时才有值）
     */
    @Column(name = "`check_in_code`")
    private String checkInCode;
    /**
     * 报名码
     */
    @Column(name = "`register_code`")
    private String registerCode;
    /**
     * 现场收款码图片地址（不受限小程序码，scene = 活动 id）
     * <p>与上面四张码不同：按需生成、可空；不参与 needGenCode 判定，避免存量活动被判缺码。</p>
     */
    @Column(name = "`collect_code`")
    private String collectCode;
    /**
     * 1表示删除
     */
    @Column(name = "`deleted`")
    private Integer deleted;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`create_user`")
    private String createUser;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`update_user`")
    private String updateUser;
    /**
     * 二维码业务类型 0:活动 1:课程 2:考试 3:知识竞赛 4:每日答题
     */
    @Column(name = "`type`")
    private Integer type;
    /**
     * 业务id
     */
    @Column(name = "`subject_id`")
    private Long subjectId;
    private static final long serialVersionUID = 1L;

    /**
     * 是否缺少需要生成的二维码。
     *
     * @param checkInRequired 活动是否开启「签到打卡」：只有开启了才要求打卡码非空，
     *                        否则存量活动（没配过打卡）会被误判为缺码而反复出码
     */
    public boolean needGenCode(boolean checkInRequired) {
        if (WxCodeTypeEnum.WX_CODE_ACTIVITY.getKey() == type) {
            return StringUtils.isBlank(getActivityWxacode()) || StringUtils.isBlank(getCheckOutCode()) || StringUtils.isBlank(getRegisterCode()) || (checkInRequired && StringUtils.isBlank(getCheckInCode()));
        } else {
            return StringUtils.isBlank(getRegisterCode());
        }
    }

    public TkActivityWxacode() {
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
    @Deprecated
    public Integer getActivityId() {
        return this.activityId;
    }

    /**
     * 签到二维码图片
     */
    public String getActivityWxacode() {
        return this.activityWxacode;
    }

    /**
     * 签退二维码图片
     */
    public String getCheckOutCode() {
        return this.checkOutCode;
    }

    /**
     * 打卡二维码图片（活动开启「签到打卡」时才有值）
     */
    public String getCheckInCode() {
        return this.checkInCode;
    }

    /**
     * 报名码
     */
    public String getRegisterCode() {
        return this.registerCode;
    }

    /**
     * 现场收款码图片地址（不受限小程序码，scene = 活动 id）
     * <p>与上面四张码不同：按需生成、可空；不参与 needGenCode 判定，避免存量活动被判缺码。</p>
     */
    public String getCollectCode() {
        return this.collectCode;
    }

    /**
     * 1表示删除
     */
    public Integer getDeleted() {
        return this.deleted;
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

    /**
     * 二维码业务类型 0:活动 1:课程 2:考试 3:知识竞赛 4:每日答题
     */
    public Integer getType() {
        return this.type;
    }

    /**
     * 业务id
     */
    public Long getSubjectId() {
        return this.subjectId;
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
    @Deprecated
    public void setActivityId(final Integer activityId) {
        this.activityId = activityId;
    }

    /**
     * 签到二维码图片
     */
    public void setActivityWxacode(final String activityWxacode) {
        this.activityWxacode = activityWxacode;
    }

    /**
     * 签退二维码图片
     */
    public void setCheckOutCode(final String checkOutCode) {
        this.checkOutCode = checkOutCode;
    }

    /**
     * 打卡二维码图片（活动开启「签到打卡」时才有值）
     */
    public void setCheckInCode(final String checkInCode) {
        this.checkInCode = checkInCode;
    }

    /**
     * 报名码
     */
    public void setRegisterCode(final String registerCode) {
        this.registerCode = registerCode;
    }

    /**
     * 现场收款码图片地址（不受限小程序码，scene = 活动 id）
     * <p>与上面四张码不同：按需生成、可空；不参与 needGenCode 判定，避免存量活动被判缺码。</p>
     */
    public void setCollectCode(final String collectCode) {
        this.collectCode = collectCode;
    }

    /**
     * 1表示删除
     */
    public void setDeleted(final Integer deleted) {
        this.deleted = deleted;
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

    /**
     * 二维码业务类型 0:活动 1:课程 2:考试 3:知识竞赛 4:每日答题
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    /**
     * 业务id
     */
    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof TkActivityWxacode)) return false;
        final TkActivityWxacode other = (TkActivityWxacode) o;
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
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$activityWxacode = this.getActivityWxacode();
        final Object other$activityWxacode = other.getActivityWxacode();
        if (this$activityWxacode == null ? other$activityWxacode != null : !this$activityWxacode.equals(other$activityWxacode)) return false;
        final Object this$checkOutCode = this.getCheckOutCode();
        final Object other$checkOutCode = other.getCheckOutCode();
        if (this$checkOutCode == null ? other$checkOutCode != null : !this$checkOutCode.equals(other$checkOutCode)) return false;
        final Object this$checkInCode = this.getCheckInCode();
        final Object other$checkInCode = other.getCheckInCode();
        if (this$checkInCode == null ? other$checkInCode != null : !this$checkInCode.equals(other$checkInCode)) return false;
        final Object this$registerCode = this.getRegisterCode();
        final Object other$registerCode = other.getRegisterCode();
        if (this$registerCode == null ? other$registerCode != null : !this$registerCode.equals(other$registerCode)) return false;
        final Object this$collectCode = this.getCollectCode();
        final Object other$collectCode = other.getCollectCode();
        if (this$collectCode == null ? other$collectCode != null : !this$collectCode.equals(other$collectCode)) return false;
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
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof TkActivityWxacode;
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
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $activityWxacode = this.getActivityWxacode();
        result = result * PRIME + ($activityWxacode == null ? 43 : $activityWxacode.hashCode());
        final Object $checkOutCode = this.getCheckOutCode();
        result = result * PRIME + ($checkOutCode == null ? 43 : $checkOutCode.hashCode());
        final Object $checkInCode = this.getCheckInCode();
        result = result * PRIME + ($checkInCode == null ? 43 : $checkInCode.hashCode());
        final Object $registerCode = this.getRegisterCode();
        result = result * PRIME + ($registerCode == null ? 43 : $registerCode.hashCode());
        final Object $collectCode = this.getCollectCode();
        result = result * PRIME + ($collectCode == null ? 43 : $collectCode.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $createUser = this.getCreateUser();
        result = result * PRIME + ($createUser == null ? 43 : $createUser.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $updateUser = this.getUpdateUser();
        result = result * PRIME + ($updateUser == null ? 43 : $updateUser.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "TkActivityWxacode(id=" + this.getId() + ", shId=" + this.getShId() + ", activityId=" + this.getActivityId() + ", activityWxacode=" + this.getActivityWxacode() + ", checkOutCode=" + this.getCheckOutCode() + ", checkInCode=" + this.getCheckInCode() + ", registerCode=" + this.getRegisterCode() + ", collectCode=" + this.getCollectCode() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", createUser=" + this.getCreateUser() + ", updateTime=" + this.getUpdateTime() + ", updateUser=" + this.getUpdateUser() + ", type=" + this.getType() + ", subjectId=" + this.getSubjectId() + ")";
    }
}
