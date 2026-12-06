package com.shy.db.entity;

import cn.hutool.core.collection.CollUtil;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.PageFieldBo;
import com.shy.common.itfc.BizFormDtoToFieldAnswer;
import com.shy.common.mybatis.typeHandler.FormAnswerMapTypeHandler;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.beans.BeanUtils;
import tk.mybatis.mapper.annotation.ColumnType;
import javax.persistence.*;
import java.io.Serializable;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author lxl
 */
@Table(name = "`xhy_deleted_form_answer`")
@Schema(description = "动态表单答案表实体类")
public class XhyDeletedFormAnswer implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "动态表单答案记录id")
    private Long id;
    @Column(name = "`sh_id`")
    @Schema(description = "协会id", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer shId;
    @Column(name = "`form_id`")
    @Schema(description = "动态表单id", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long formId;
    @Column(name = "`page_id`")
    @Schema(description = "动态表单pageId")
    private Long pageId;
    /**
     * 当页允许多次提交时，页内多个答案数组下标，从1开始
     */
    @Column(name = "`idx`")
    private Integer idx;
    @Column(name = "`user_id`")
    private Long userId;
    @Column(name = "`record_id`")
    @Schema(description = "动态表单关联业务记录Id", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long recordId;
    @Column(name = "`score`")
    private Double score;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Column(name = "`answer`")
    @ColumnType(typeHandler = FormAnswerMapTypeHandler.class)
    private Map<String, List<FormAnswerItem>> answer;

    public XhyDeletedFormAnswer() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getFormId() {
        return this.formId;
    }

    public Long getPageId() {
        return this.pageId;
    }

    /**
     * 当页允许多次提交时，页内多个答案数组下标，从1开始
     */
    public Integer getIdx() {
        return this.idx;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Long getRecordId() {
        return this.recordId;
    }

    public Double getScore() {
        return this.score;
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

    public Map<String, List<FormAnswerItem>> getAnswer() {
        return this.answer;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    public void setPageId(final Long pageId) {
        this.pageId = pageId;
    }

    /**
     * 当页允许多次提交时，页内多个答案数组下标，从1开始
     */
    public void setIdx(final Integer idx) {
        this.idx = idx;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setRecordId(final Long recordId) {
        this.recordId = recordId;
    }

    public void setScore(final Double score) {
        this.score = score;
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

    public void setAnswer(final Map<String, List<FormAnswerItem>> answer) {
        this.answer = answer;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyDeletedFormAnswer)) return false;
        final XhyDeletedFormAnswer other = (XhyDeletedFormAnswer) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$pageId = this.getPageId();
        final Object other$pageId = other.getPageId();
        if (this$pageId == null ? other$pageId != null : !this$pageId.equals(other$pageId)) return false;
        final Object this$idx = this.getIdx();
        final Object other$idx = other.getIdx();
        if (this$idx == null ? other$idx != null : !this$idx.equals(other$idx)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$recordId = this.getRecordId();
        final Object other$recordId = other.getRecordId();
        if (this$recordId == null ? other$recordId != null : !this$recordId.equals(other$recordId)) return false;
        final Object this$score = this.getScore();
        final Object other$score = other.getScore();
        if (this$score == null ? other$score != null : !this$score.equals(other$score)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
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
        return other instanceof XhyDeletedFormAnswer;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $pageId = this.getPageId();
        result = result * PRIME + ($pageId == null ? 43 : $pageId.hashCode());
        final Object $idx = this.getIdx();
        result = result * PRIME + ($idx == null ? 43 : $idx.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $recordId = this.getRecordId();
        result = result * PRIME + ($recordId == null ? 43 : $recordId.hashCode());
        final Object $score = this.getScore();
        result = result * PRIME + ($score == null ? 43 : $score.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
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
        return "XhyDeletedFormAnswer(id=" + this.getId() + ", shId=" + this.getShId() + ", formId=" + this.getFormId() + ", pageId=" + this.getPageId() + ", idx=" + this.getIdx() + ", userId=" + this.getUserId() + ", recordId=" + this.getRecordId() + ", score=" + this.getScore() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", answer=" + this.getAnswer() + ")";
    }
}
