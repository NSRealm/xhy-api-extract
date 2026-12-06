package com.shy.db.entity;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.shy.common.mybatis.annotation.JavaType;
import com.shy.common.mybatis.typeHandler.JsonArrayTypeHandler;
import com.shy.common.mybatis.typeHandler.ListTypeHandler;
import com.shy.common.util.JsonUtils;
import com.shy.db.bo.AnswerItemBo;
import tk.mybatis.mapper.annotation.ColumnType;
import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Table(name = "`xhy_questionnaire_answer`")
public class XhyQuestionnaireAnswer implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`record_id`")
    private Long recordId;
    @Column(name = "`record_type`")
    private Integer recordType;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`answer`")
    @ColumnType(typeHandler = ListTypeHandler.class)
    @JavaType(AnswerItemBo.class)
    private List<AnswerItemBo> answer;
    @Transient
    private Double totalScore = 0.0;
    private static final long serialVersionUID = 1L;

    //计算总分
    public Double getTotalScore() {
        List<AnswerItemBo> list = getAnswer();
        //注意多选题会重复，所以需要过滤掉多余的
        if (list != null && !list.isEmpty()) {
            //利用map进行去重
            Map<Integer, AnswerItemBo> questionMap = list.stream().collect(Collectors.toMap(AnswerItemBo::getQuestionId, e -> e, (existingValue, newValue) -> existingValue));
            totalScore = questionMap.values().stream().map(AnswerItemBo::getScore).filter(Objects::nonNull).reduce(Double::sum).orElse(0.0);
        }
        return totalScore;
    }

    public XhyQuestionnaireAnswer() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getRecordId() {
        return this.recordId;
    }

    public Integer getRecordType() {
        return this.recordType;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public List<AnswerItemBo> getAnswer() {
        return this.answer;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setRecordId(final Long recordId) {
        this.recordId = recordId;
    }

    public void setRecordType(final Integer recordType) {
        this.recordType = recordType;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setAnswer(final List<AnswerItemBo> answer) {
        this.answer = answer;
    }

    public void setTotalScore(final Double totalScore) {
        this.totalScore = totalScore;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyQuestionnaireAnswer)) return false;
        final XhyQuestionnaireAnswer other = (XhyQuestionnaireAnswer) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$recordId = this.getRecordId();
        final Object other$recordId = other.getRecordId();
        if (this$recordId == null ? other$recordId != null : !this$recordId.equals(other$recordId)) return false;
        final Object this$recordType = this.getRecordType();
        final Object other$recordType = other.getRecordType();
        if (this$recordType == null ? other$recordType != null : !this$recordType.equals(other$recordType)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$totalScore = this.getTotalScore();
        final Object other$totalScore = other.getTotalScore();
        if (this$totalScore == null ? other$totalScore != null : !this$totalScore.equals(other$totalScore)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$answer = this.getAnswer();
        final Object other$answer = other.getAnswer();
        if (this$answer == null ? other$answer != null : !this$answer.equals(other$answer)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyQuestionnaireAnswer;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $recordId = this.getRecordId();
        result = result * PRIME + ($recordId == null ? 43 : $recordId.hashCode());
        final Object $recordType = this.getRecordType();
        result = result * PRIME + ($recordType == null ? 43 : $recordType.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $totalScore = this.getTotalScore();
        result = result * PRIME + ($totalScore == null ? 43 : $totalScore.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $answer = this.getAnswer();
        result = result * PRIME + ($answer == null ? 43 : $answer.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyQuestionnaireAnswer(id=" + this.getId() + ", shId=" + this.getShId() + ", recordId=" + this.getRecordId() + ", recordType=" + this.getRecordType() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", answer=" + this.getAnswer() + ", totalScore=" + this.getTotalScore() + ")";
    }
}
