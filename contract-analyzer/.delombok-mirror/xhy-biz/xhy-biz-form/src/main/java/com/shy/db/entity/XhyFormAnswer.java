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
@Table(name = "`xhy_form_answer`")
@Schema(description = "动态表单答案表实体类")
public class XhyFormAnswer implements Serializable, BizFormDtoToFieldAnswer {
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
    /**
     * 用于接收前端传值
     */
    @Transient
    @Schema(description = "表单内容 用于接收前端传参", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<FormFieldBo> answers;
    /**
     * 本次打开填写用时（秒），仅改值接口请求体携带，不入库；由问卷域回写提交记录
     */
    @Transient
    @Schema(description = "问卷本次填写用时（秒），非表单字段")
    private Integer timeUsed;
    private static final long serialVersionUID = 1L;

    public PageFieldBo toPageFieldAnswerBo() {
        PageFieldBo pageFieldBo = new PageFieldBo();
        BeanUtils.copyProperties(this, pageFieldBo);
        if (answers != null) {
            answers.forEach(e -> e.setAnswerId(id));
        }
        pageFieldBo.setFields(answers);
        return pageFieldBo;
    }

    public Integer safeIdx() {
        return idx == null ? 1 : idx;
    }

    public Long safePageId() {
        return pageId == null ? 0L : pageId;
    }

    /**
     * 填充表单字段答案
     *
     * @param allFields 所有表单字段
     */
    public void trans2Answers(List<XhyFormField> allFields) {
        //过滤出当页字段
        List<XhyFormField> pageFields = allFields.stream().filter(e -> this.getPageId() == null || e.getPageId().equals(this.getPageId())).collect(Collectors.toList());
        //过滤被删除的字段，制作映射
        Map<String, List<Long>> deletedUniqMap = pageFields.stream().filter(XhyFormField::getDeleted).collect(Collectors.groupingBy(XhyFormField::uniqueKey, Collectors.mapping(XhyFormField::getId, Collectors.toList())));
        answers = 
        //取出数据库存储的答案，优先级id>默认字段id，会员默认字段答案用StaticFieldPool的id做key存储
        //如果没找到答案，则对应的字段应该确实没值或者是数据库答案存储的是被删除了的字段的id
        //尝试去被删除的字段里根据property或者name找一下有没有对应的映射关系
        pageFields.stream().filter(e -> !e.getDeleted()).map(e -> {
            FormFieldBo answerField = e.trans2Bo();
            answerField.setIdx(this.getIdx());
            List<FormAnswerItem> answerItems = answerField.getAnswerItemsByPriority(answer);
            if (answerItems == null && deletedUniqMap.containsKey(e.uniqueKey())) {
                List<Long> deletedIds = deletedUniqMap.get(e.uniqueKey());
                for (Long deletedId : deletedIds) {
                    answerItems = answer.get(deletedId.toString());
                    if (answerItems != null) {
                        break;
                    }
                }
            }
            answerField.setAnswerItems(answerItems);
            answerField.setRecordId(recordId);
            return answerField;
        }).sorted(Comparator.comparingInt(FormFieldBo::getSortOrder)).collect(Collectors.toList());
    }

    /**
     * 前端显示用
     */
    public Map<String, String> getAnswerShow() {
        if (CollUtil.isNotEmpty(answer)) {
            Map<String, String> map = new HashMap<>();
            for (String key : answer.keySet()) {
                map.put(key, answer.get(key).stream().map(FormAnswerItem::getAnswer).collect(Collectors.joining(",")));
            }
            return map;
        }
        return null;
    }

    /**
     * 获取真实的id->answer 映射
     * 数据库存储的是key是answer_map_key
     * @see com.shy.common.bo.FormFieldBo#getAnswerMapKey()
     */
    public Map<Long, String> realAnswerMap() {
        if (this.answers == null) {
            return Collections.emptyMap();
        }
        return this.answers.stream().collect(Collectors.toMap(FormFieldBo::getId, FormFieldBo::getAnswer));
    }

    public Map<Long, List<FormAnswerItem>> realAnswerItemMap() {
        if (this.answers == null) {
            return new HashMap<>();
        }
        return this.answers.stream().filter(e -> e.getId() != null && e.getAnswerItems() != null).collect(Collectors.toMap(FormFieldBo::getId, FormFieldBo::getAnswerItems, (a, b) -> a));
    }

    public Map<String, List<FormAnswerItem>> answerKeyItemMap() {
        if (this.answers == null) {
            return Collections.emptyMap();
        }
        return this.answers.stream().collect(Collectors.toMap(FormFieldBo::getAnswerMapKey, FormFieldBo::getAnswerItems, (a, b) -> a));
    }

    public Map<String, FormFieldBo> answerKeyFieldMap() {
        if (this.answers == null) {
            return Collections.emptyMap();
        }
        return this.answers.stream().collect(Collectors.toMap(FormFieldBo::getAnswerMapKey, Function.identity(), (a, b) -> a));
    }

    public Map<String, List<FormAnswerItem>> answerKeyMap() {
        if (this.answers == null) {
            return Collections.emptyMap();
        }
        return this.answers.stream().collect(Collectors.toMap(FormFieldBo::getAnswerMapKey, FormFieldBo::getAnswerItems, (a, b) -> a));
    }

    @JsonIgnore
    @Override
    public List<FormFieldBo> getFormAnswers() {
        return answers;
    }

    public XhyFormAnswer() {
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

    /**
     * 用于接收前端传值
     */
    public List<FormFieldBo> getAnswers() {
        return this.answers;
    }

    /**
     * 本次打开填写用时（秒），仅改值接口请求体携带，不入库；由问卷域回写提交记录
     */
    public Integer getTimeUsed() {
        return this.timeUsed;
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

    /**
     * 用于接收前端传值
     */
    public void setAnswers(final List<FormFieldBo> answers) {
        this.answers = answers;
    }

    /**
     * 本次打开填写用时（秒），仅改值接口请求体携带，不入库；由问卷域回写提交记录
     */
    public void setTimeUsed(final Integer timeUsed) {
        this.timeUsed = timeUsed;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyFormAnswer)) return false;
        final XhyFormAnswer other = (XhyFormAnswer) o;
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
        final Object this$timeUsed = this.getTimeUsed();
        final Object other$timeUsed = other.getTimeUsed();
        if (this$timeUsed == null ? other$timeUsed != null : !this$timeUsed.equals(other$timeUsed)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$answer = this.getAnswer();
        final Object other$answer = other.getAnswer();
        if (this$answer == null ? other$answer != null : !this$answer.equals(other$answer)) return false;
        final Object this$answers = this.getAnswers();
        final Object other$answers = other.getAnswers();
        if (this$answers == null ? other$answers != null : !this$answers.equals(other$answers)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyFormAnswer;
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
        final Object $timeUsed = this.getTimeUsed();
        result = result * PRIME + ($timeUsed == null ? 43 : $timeUsed.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $answer = this.getAnswer();
        result = result * PRIME + ($answer == null ? 43 : $answer.hashCode());
        final Object $answers = this.getAnswers();
        result = result * PRIME + ($answers == null ? 43 : $answers.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyFormAnswer(id=" + this.getId() + ", shId=" + this.getShId() + ", formId=" + this.getFormId() + ", pageId=" + this.getPageId() + ", idx=" + this.getIdx() + ", userId=" + this.getUserId() + ", recordId=" + this.getRecordId() + ", score=" + this.getScore() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", answer=" + this.getAnswer() + ", answers=" + this.getAnswers() + ", timeUsed=" + this.getTimeUsed() + ")";
    }
}
