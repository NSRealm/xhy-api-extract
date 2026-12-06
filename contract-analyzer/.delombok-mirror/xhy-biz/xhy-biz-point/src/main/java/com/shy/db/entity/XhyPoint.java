package com.shy.db.entity;

import com.shy.common.dto.TenantShIdBody;
import com.shy.db.bo.ScoreRuleBo;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`xhy_point`")
public class XhyPoint implements Serializable, TenantShIdBody {
    /**
     * 主键
     */
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    /**
     * 商会id
     */
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`member_id`")
    private Long memberId;
    @Column(name = "`user_id`")
    private Long userId;
    /**
     * 积分值
     */
    @Column(name = "`point`")
    @NotNull(message = "point can\'t be null!")
    private Float point;
    /**
     * 积分类型 1用户积分 2会员积分 3 专家积分
     */
    @Column(name = "`point_type`")
    @NotNull(message = "pointType can\'t be null!")
    private Integer pointType;
    /**
     * 加分的类型,1-登入小程序,2-阅读文章,3-活动评论,4-会员名片留言
     */
    @Column(name = "`auto_type`")
    private Integer autoType;
    /**
     * 积分规则id
     */
    @Column(name = "`rule_id`")
    private Integer ruleId;
    /**
     * 事件发生的时间
     */
    @Column(name = "`event_time`")
    @NotNull(message = "eventTime can\'t be null!")
    private Date eventTime;
    /**
     * 积分有效期至，空表示永久有效
     */
    @Column(name = "`expire_time`")
    private Date expireTime;
    /**
     * 唯一标识，防止当天重复添加，对应产生积分的id，比如活动等
     */
    @Column(name = "`unique_key`")
    private Long uniqueKey;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    /**
     * 1-删除，0-不删除
     */
    @Column(name = "`deleted`")
    private Boolean deleted;
    /**
     * 积分的事项说明
     */
    @Column(name = "`content`")
    private String content;
    @Transient
    private String ruleTitle;
    @Transient
    private ScoreRuleBo scoreRuleBo;
    private static final long serialVersionUID = 1L;

    public XhyPoint() {
    }

    /**
     * 主键
     */
    public Long getId() {
        return this.id;
    }

    /**
     * 商会id
     */
    public Integer getShId() {
        return this.shId;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Long getUserId() {
        return this.userId;
    }

    /**
     * 积分值
     */
    public Float getPoint() {
        return this.point;
    }

    /**
     * 积分类型 1用户积分 2会员积分 3 专家积分
     */
    public Integer getPointType() {
        return this.pointType;
    }

    /**
     * 加分的类型,1-登入小程序,2-阅读文章,3-活动评论,4-会员名片留言
     */
    public Integer getAutoType() {
        return this.autoType;
    }

    /**
     * 积分规则id
     */
    public Integer getRuleId() {
        return this.ruleId;
    }

    /**
     * 事件发生的时间
     */
    public Date getEventTime() {
        return this.eventTime;
    }

    /**
     * 积分有效期至，空表示永久有效
     */
    public Date getExpireTime() {
        return this.expireTime;
    }

    /**
     * 唯一标识，防止当天重复添加，对应产生积分的id，比如活动等
     */
    public Long getUniqueKey() {
        return this.uniqueKey;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 1-删除，0-不删除
     */
    public Boolean getDeleted() {
        return this.deleted;
    }

    /**
     * 积分的事项说明
     */
    public String getContent() {
        return this.content;
    }

    public String getRuleTitle() {
        return this.ruleTitle;
    }

    public ScoreRuleBo getScoreRuleBo() {
        return this.scoreRuleBo;
    }

    /**
     * 主键
     */
    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 商会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 积分值
     */
    public void setPoint(final Float point) {
        this.point = point;
    }

    /**
     * 积分类型 1用户积分 2会员积分 3 专家积分
     */
    public void setPointType(final Integer pointType) {
        this.pointType = pointType;
    }

    /**
     * 加分的类型,1-登入小程序,2-阅读文章,3-活动评论,4-会员名片留言
     */
    public void setAutoType(final Integer autoType) {
        this.autoType = autoType;
    }

    /**
     * 积分规则id
     */
    public void setRuleId(final Integer ruleId) {
        this.ruleId = ruleId;
    }

    /**
     * 事件发生的时间
     */
    public void setEventTime(final Date eventTime) {
        this.eventTime = eventTime;
    }

    /**
     * 积分有效期至，空表示永久有效
     */
    public void setExpireTime(final Date expireTime) {
        this.expireTime = expireTime;
    }

    /**
     * 唯一标识，防止当天重复添加，对应产生积分的id，比如活动等
     */
    public void setUniqueKey(final Long uniqueKey) {
        this.uniqueKey = uniqueKey;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 1-删除，0-不删除
     */
    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    /**
     * 积分的事项说明
     */
    public void setContent(final String content) {
        this.content = content;
    }

    public void setRuleTitle(final String ruleTitle) {
        this.ruleTitle = ruleTitle;
    }

    public void setScoreRuleBo(final ScoreRuleBo scoreRuleBo) {
        this.scoreRuleBo = scoreRuleBo;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyPoint)) return false;
        final XhyPoint other = (XhyPoint) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$point = this.getPoint();
        final Object other$point = other.getPoint();
        if (this$point == null ? other$point != null : !this$point.equals(other$point)) return false;
        final Object this$pointType = this.getPointType();
        final Object other$pointType = other.getPointType();
        if (this$pointType == null ? other$pointType != null : !this$pointType.equals(other$pointType)) return false;
        final Object this$autoType = this.getAutoType();
        final Object other$autoType = other.getAutoType();
        if (this$autoType == null ? other$autoType != null : !this$autoType.equals(other$autoType)) return false;
        final Object this$ruleId = this.getRuleId();
        final Object other$ruleId = other.getRuleId();
        if (this$ruleId == null ? other$ruleId != null : !this$ruleId.equals(other$ruleId)) return false;
        final Object this$uniqueKey = this.getUniqueKey();
        final Object other$uniqueKey = other.getUniqueKey();
        if (this$uniqueKey == null ? other$uniqueKey != null : !this$uniqueKey.equals(other$uniqueKey)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$eventTime = this.getEventTime();
        final Object other$eventTime = other.getEventTime();
        if (this$eventTime == null ? other$eventTime != null : !this$eventTime.equals(other$eventTime)) return false;
        final Object this$expireTime = this.getExpireTime();
        final Object other$expireTime = other.getExpireTime();
        if (this$expireTime == null ? other$expireTime != null : !this$expireTime.equals(other$expireTime)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$content = this.getContent();
        final Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        final Object this$ruleTitle = this.getRuleTitle();
        final Object other$ruleTitle = other.getRuleTitle();
        if (this$ruleTitle == null ? other$ruleTitle != null : !this$ruleTitle.equals(other$ruleTitle)) return false;
        final Object this$scoreRuleBo = this.getScoreRuleBo();
        final Object other$scoreRuleBo = other.getScoreRuleBo();
        if (this$scoreRuleBo == null ? other$scoreRuleBo != null : !this$scoreRuleBo.equals(other$scoreRuleBo)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyPoint;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $point = this.getPoint();
        result = result * PRIME + ($point == null ? 43 : $point.hashCode());
        final Object $pointType = this.getPointType();
        result = result * PRIME + ($pointType == null ? 43 : $pointType.hashCode());
        final Object $autoType = this.getAutoType();
        result = result * PRIME + ($autoType == null ? 43 : $autoType.hashCode());
        final Object $ruleId = this.getRuleId();
        result = result * PRIME + ($ruleId == null ? 43 : $ruleId.hashCode());
        final Object $uniqueKey = this.getUniqueKey();
        result = result * PRIME + ($uniqueKey == null ? 43 : $uniqueKey.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $eventTime = this.getEventTime();
        result = result * PRIME + ($eventTime == null ? 43 : $eventTime.hashCode());
        final Object $expireTime = this.getExpireTime();
        result = result * PRIME + ($expireTime == null ? 43 : $expireTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        final Object $ruleTitle = this.getRuleTitle();
        result = result * PRIME + ($ruleTitle == null ? 43 : $ruleTitle.hashCode());
        final Object $scoreRuleBo = this.getScoreRuleBo();
        result = result * PRIME + ($scoreRuleBo == null ? 43 : $scoreRuleBo.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyPoint(id=" + this.getId() + ", shId=" + this.getShId() + ", memberId=" + this.getMemberId() + ", userId=" + this.getUserId() + ", point=" + this.getPoint() + ", pointType=" + this.getPointType() + ", autoType=" + this.getAutoType() + ", ruleId=" + this.getRuleId() + ", eventTime=" + this.getEventTime() + ", expireTime=" + this.getExpireTime() + ", uniqueKey=" + this.getUniqueKey() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", content=" + this.getContent() + ", ruleTitle=" + this.getRuleTitle() + ", scoreRuleBo=" + this.getScoreRuleBo() + ")";
    }
}
