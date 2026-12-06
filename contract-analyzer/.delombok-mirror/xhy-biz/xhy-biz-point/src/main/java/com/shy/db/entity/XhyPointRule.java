package com.shy.db.entity;

import com.alibaba.fastjson.JSONArray;
import com.shy.common.dto.TenantShIdBody;
import com.shy.common.mybatis.typeHandler.JsonArrayTypeHandler;
import com.shy.common.mybatis.typeHandler.StringMapTypeHandler;
import tk.mybatis.mapper.annotation.ColumnType;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.Map;

/**
 * @author lxl
 */
@Table(name = "`xhy_point_rule_new`")
public class XhyPointRule implements Serializable, TenantShIdBody {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 规则描述
     */
    @Column(name = "`title`")
    @NotBlank(message = "title can\'t be null!")
    private String title;
    /**
     * 分值
     */
    @Column(name = "`score`")
    private Float score;
    /**
     * 最大分值
     */
    @Column(name = "`max_score`")
    private Float maxScore;
    /**
     * 最小分值
     */
    @Column(name = "`min_score`")
    private Float minScore;
    /**
     * 加分上限
     */
    @Column(name = "`score_limit`")
    private Float scoreLimit;
    /**
     * 上限类型 1每次 2每年
     */
    @Column(name = "`limit_type`")
    private Integer limitType;
    /**
     * 积分类型 1 用户积分 2 会员积分 3 专家积分
     */
    @Column(name = "`point_type`")
    @NotNull(message = "pointType can\'t be null!")
    private Integer pointType;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Column(name = "`score_rule_type`")
    private Integer scoreRuleType;
    //key 为 职务ID 和 "employee" ， value为分数
    @Column(name = "score_rule_config")
    @ColumnType(typeHandler = StringMapTypeHandler.class)
    private Map<String, String> ScoreRuleConfig;
    @Column(name = "special_rule")
    @ColumnType(typeHandler = JsonArrayTypeHandler.class)
    private JSONArray specialRule;
    private static final long serialVersionUID = 1L;

    public XhyPointRule() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 规则描述
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * 分值
     */
    public Float getScore() {
        return this.score;
    }

    /**
     * 最大分值
     */
    public Float getMaxScore() {
        return this.maxScore;
    }

    /**
     * 最小分值
     */
    public Float getMinScore() {
        return this.minScore;
    }

    /**
     * 加分上限
     */
    public Float getScoreLimit() {
        return this.scoreLimit;
    }

    /**
     * 上限类型 1每次 2每年
     */
    public Integer getLimitType() {
        return this.limitType;
    }

    /**
     * 积分类型 1 用户积分 2 会员积分 3 专家积分
     */
    public Integer getPointType() {
        return this.pointType;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public Integer getScoreRuleType() {
        return this.scoreRuleType;
    }

    public Map<String, String> getScoreRuleConfig() {
        return this.ScoreRuleConfig;
    }

    public JSONArray getSpecialRule() {
        return this.specialRule;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 规则描述
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 分值
     */
    public void setScore(final Float score) {
        this.score = score;
    }

    /**
     * 最大分值
     */
    public void setMaxScore(final Float maxScore) {
        this.maxScore = maxScore;
    }

    /**
     * 最小分值
     */
    public void setMinScore(final Float minScore) {
        this.minScore = minScore;
    }

    /**
     * 加分上限
     */
    public void setScoreLimit(final Float scoreLimit) {
        this.scoreLimit = scoreLimit;
    }

    /**
     * 上限类型 1每次 2每年
     */
    public void setLimitType(final Integer limitType) {
        this.limitType = limitType;
    }

    /**
     * 积分类型 1 用户积分 2 会员积分 3 专家积分
     */
    public void setPointType(final Integer pointType) {
        this.pointType = pointType;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setScoreRuleType(final Integer scoreRuleType) {
        this.scoreRuleType = scoreRuleType;
    }

    public void setScoreRuleConfig(final Map<String, String> ScoreRuleConfig) {
        this.ScoreRuleConfig = ScoreRuleConfig;
    }

    public void setSpecialRule(final JSONArray specialRule) {
        this.specialRule = specialRule;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyPointRule)) return false;
        final XhyPointRule other = (XhyPointRule) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$score = this.getScore();
        final Object other$score = other.getScore();
        if (this$score == null ? other$score != null : !this$score.equals(other$score)) return false;
        final Object this$maxScore = this.getMaxScore();
        final Object other$maxScore = other.getMaxScore();
        if (this$maxScore == null ? other$maxScore != null : !this$maxScore.equals(other$maxScore)) return false;
        final Object this$minScore = this.getMinScore();
        final Object other$minScore = other.getMinScore();
        if (this$minScore == null ? other$minScore != null : !this$minScore.equals(other$minScore)) return false;
        final Object this$scoreLimit = this.getScoreLimit();
        final Object other$scoreLimit = other.getScoreLimit();
        if (this$scoreLimit == null ? other$scoreLimit != null : !this$scoreLimit.equals(other$scoreLimit)) return false;
        final Object this$limitType = this.getLimitType();
        final Object other$limitType = other.getLimitType();
        if (this$limitType == null ? other$limitType != null : !this$limitType.equals(other$limitType)) return false;
        final Object this$pointType = this.getPointType();
        final Object other$pointType = other.getPointType();
        if (this$pointType == null ? other$pointType != null : !this$pointType.equals(other$pointType)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$scoreRuleType = this.getScoreRuleType();
        final Object other$scoreRuleType = other.getScoreRuleType();
        if (this$scoreRuleType == null ? other$scoreRuleType != null : !this$scoreRuleType.equals(other$scoreRuleType)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$ScoreRuleConfig = this.getScoreRuleConfig();
        final Object other$ScoreRuleConfig = other.getScoreRuleConfig();
        if (this$ScoreRuleConfig == null ? other$ScoreRuleConfig != null : !this$ScoreRuleConfig.equals(other$ScoreRuleConfig)) return false;
        final Object this$specialRule = this.getSpecialRule();
        final Object other$specialRule = other.getSpecialRule();
        if (this$specialRule == null ? other$specialRule != null : !this$specialRule.equals(other$specialRule)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyPointRule;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $score = this.getScore();
        result = result * PRIME + ($score == null ? 43 : $score.hashCode());
        final Object $maxScore = this.getMaxScore();
        result = result * PRIME + ($maxScore == null ? 43 : $maxScore.hashCode());
        final Object $minScore = this.getMinScore();
        result = result * PRIME + ($minScore == null ? 43 : $minScore.hashCode());
        final Object $scoreLimit = this.getScoreLimit();
        result = result * PRIME + ($scoreLimit == null ? 43 : $scoreLimit.hashCode());
        final Object $limitType = this.getLimitType();
        result = result * PRIME + ($limitType == null ? 43 : $limitType.hashCode());
        final Object $pointType = this.getPointType();
        result = result * PRIME + ($pointType == null ? 43 : $pointType.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $scoreRuleType = this.getScoreRuleType();
        result = result * PRIME + ($scoreRuleType == null ? 43 : $scoreRuleType.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $ScoreRuleConfig = this.getScoreRuleConfig();
        result = result * PRIME + ($ScoreRuleConfig == null ? 43 : $ScoreRuleConfig.hashCode());
        final Object $specialRule = this.getSpecialRule();
        result = result * PRIME + ($specialRule == null ? 43 : $specialRule.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyPointRule(id=" + this.getId() + ", shId=" + this.getShId() + ", title=" + this.getTitle() + ", score=" + this.getScore() + ", maxScore=" + this.getMaxScore() + ", minScore=" + this.getMinScore() + ", scoreLimit=" + this.getScoreLimit() + ", limitType=" + this.getLimitType() + ", pointType=" + this.getPointType() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", scoreRuleType=" + this.getScoreRuleType() + ", ScoreRuleConfig=" + this.getScoreRuleConfig() + ", specialRule=" + this.getSpecialRule() + ")";
    }
}
