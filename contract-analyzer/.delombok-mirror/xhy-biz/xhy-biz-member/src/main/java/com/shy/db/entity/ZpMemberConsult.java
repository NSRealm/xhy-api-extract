package com.shy.db.entity;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.QuestionAndAnswerBo;
import com.shy.common.mybatis.annotation.JavaType;
import com.shy.common.mybatis.typeHandler.ListTypeHandler;
import com.shy.common.util.Valid;
import com.shy.common.itfc.DisposeJobName;
import tk.mybatis.mapper.annotation.ColumnType;
import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Table(name = "`zp_member_consult`")
public class ZpMemberConsult implements Serializable, DisposeJobName {
    @Id
    @Column(name = "`id`")
    @NotNull(groups = Valid.Update.class, message = "id can\'t be null!")
    private Long id;
    @Column(name = "`sh_id`")
    @NotNull(message = "shId can\'t be null!")
    private Integer shId;
    /**
     * 服务id
     */
    @Column(name = "`service_id`")
    @NotNull(message = "serviceId can\'t be null!")
    private Integer serviceId;
    /**
     * 咨询人id
     */
    @Column(name = "`user_id`")
    private Long userId;
    /**
     * 咨询接收人userId，即回复者，有可能不是秘书处管理人员
     */
    @Column(name = "`receiver_id`")
    private Long receiverId;
    /**
     * 咨询人id
     */
    @Column(name = "`open_id`")
    @JsonIgnore
    private String openId;
    /**
     * 咨询人姓名
     */
    @Column(name = "`username`")
    private String username;
    /**
     * 商会职务
     */
    @Column(name = "`job_name`")
    private String jobName;
    /**
     * 手机号
     */
    @Column(name = "`mobile`")
    private String mobile;
    /**
     * 咨询问题
     */
    @Column(name = "`question`")
    private String question;
    /**
     * 接待人回复
     */
    @Column(name = "`answer`")
    private String answer;
    /**
     * 问答信息集合
     * 4.8版本后变化 为支持多条连续提问/回复 回复和问题分开 各作一条QuestionAndAnswer记录
     */
    @Column(name = "`question_and_answer_list`")
    @ColumnType(typeHandler = ListTypeHandler.class)
    @JavaType(QuestionAndAnswerBo.class)
    private List<QuestionAndAnswerBo> questionAndAnswerList;
    /**
     * 接待人处理状态 0-待处理 1-已处理 2-待接收
     */
    @Column(name = "`status`")
    private Integer status;
    /**
     * 咨询人是否已查看回复
     */
    @Column(name = "`viewed`")
    private Boolean viewed;
    /**
     * 会员评价服务得分
     */
    @Column(name = "`score`")
    private Byte score;
    /**
     * 来源的主体id
     */
    @Column(name = "`subject_id`")
    private Long subjectId;
    /**
     * 0 正常的服务窗口提交 1 产品展示的咨询提交 2 供求的咨询提交
     */
    @Column(name = "`subject_type`")
    private Integer subjectType;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`reply_time`")
    private Date replyTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    /**
     * 是否为精选问答
     */
    @Column(name = "`is_quality`")
    private Boolean isQuality;
    @Transient
    private String serviceName;
    @Transient
    private String serviceTitle;
    @Transient
    private String serviceLogo;
    @Transient
    private String receptionist;
    @Transient
    private String receptionistMobile;
    @Transient
    private Integer receptionistType;
    @Transient
    private Long companyId;
    @Transient
    private String companyName;
    @Transient
    private Long receptionUserId;
    @Transient
    private String receptionUserName;
    @Transient
    private Boolean hasForm;
    @Transient
    private Long questionnaireId;
    @Transient
    private Long formId;
    @Transient
    private List<FormFieldBo> answers;
    @Transient
    private String origin;
    /**
     * 咨询人姓名
     */
    @Transient
    private String ownAvatar;
    @Transient
    private String memberName;
    @Transient
    private List<String> pics;
    /**
     * 是否允许多次提问
     */
    @Transient
    private Boolean allowMultiple;
    @Transient
    private Boolean submitAllowed;
    @Transient
    private String submitTimeText;
    @Transient
    private String submitUnavailableReason;
    private static final long serialVersionUID = 1L;

    @Override
    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    @Override
    public String getCompanyName() {
        return companyName;
    }

    /**
     * 获取最后一条回复的数据
     */
    public QuestionAndAnswerBo getLastReply() {
        if (CollUtil.isEmpty(questionAndAnswerList)) {
            return null;
        }
        //找最后一条回复不为空的数据
        return CollUtil.reverseNew(questionAndAnswerList).stream().filter(e -> StrUtil.isNotBlank(e.getAnswer())).findFirst().orElse(null);
    }

    public ZpMemberConsult() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 服务id
     */
    public Integer getServiceId() {
        return this.serviceId;
    }

    /**
     * 咨询人id
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 咨询接收人userId，即回复者，有可能不是秘书处管理人员
     */
    public Long getReceiverId() {
        return this.receiverId;
    }

    /**
     * 咨询人id
     */
    public String getOpenId() {
        return this.openId;
    }

    /**
     * 咨询人姓名
     */
    public String getUsername() {
        return this.username;
    }

    /**
     * 商会职务
     */
    public String getJobName() {
        return this.jobName;
    }

    /**
     * 手机号
     */
    public String getMobile() {
        return this.mobile;
    }

    /**
     * 咨询问题
     */
    public String getQuestion() {
        return this.question;
    }

    /**
     * 接待人回复
     */
    public String getAnswer() {
        return this.answer;
    }

    /**
     * 问答信息集合
     * 4.8版本后变化 为支持多条连续提问/回复 回复和问题分开 各作一条QuestionAndAnswer记录
     */
    public List<QuestionAndAnswerBo> getQuestionAndAnswerList() {
        return this.questionAndAnswerList;
    }

    /**
     * 接待人处理状态 0-待处理 1-已处理 2-待接收
     */
    public Integer getStatus() {
        return this.status;
    }

    /**
     * 咨询人是否已查看回复
     */
    public Boolean getViewed() {
        return this.viewed;
    }

    /**
     * 会员评价服务得分
     */
    public Byte getScore() {
        return this.score;
    }

    /**
     * 来源的主体id
     */
    public Long getSubjectId() {
        return this.subjectId;
    }

    /**
     * 0 正常的服务窗口提交 1 产品展示的咨询提交 2 供求的咨询提交
     */
    public Integer getSubjectType() {
        return this.subjectType;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getReplyTime() {
        return this.replyTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    /**
     * 是否为精选问答
     */
    public Boolean getIsQuality() {
        return this.isQuality;
    }

    public String getServiceName() {
        return this.serviceName;
    }

    public String getServiceTitle() {
        return this.serviceTitle;
    }

    public String getServiceLogo() {
        return this.serviceLogo;
    }

    public String getReceptionist() {
        return this.receptionist;
    }

    public String getReceptionistMobile() {
        return this.receptionistMobile;
    }

    public Integer getReceptionistType() {
        return this.receptionistType;
    }

    public Long getCompanyId() {
        return this.companyId;
    }

    public Long getReceptionUserId() {
        return this.receptionUserId;
    }

    public String getReceptionUserName() {
        return this.receptionUserName;
    }

    public Boolean getHasForm() {
        return this.hasForm;
    }

    public Long getQuestionnaireId() {
        return this.questionnaireId;
    }

    public Long getFormId() {
        return this.formId;
    }

    public List<FormFieldBo> getAnswers() {
        return this.answers;
    }

    public String getOrigin() {
        return this.origin;
    }

    /**
     * 咨询人姓名
     */
    public String getOwnAvatar() {
        return this.ownAvatar;
    }

    public String getMemberName() {
        return this.memberName;
    }

    public List<String> getPics() {
        return this.pics;
    }

    /**
     * 是否允许多次提问
     */
    public Boolean getAllowMultiple() {
        return this.allowMultiple;
    }

    public Boolean getSubmitAllowed() {
        return this.submitAllowed;
    }

    public String getSubmitTimeText() {
        return this.submitTimeText;
    }

    public String getSubmitUnavailableReason() {
        return this.submitUnavailableReason;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 服务id
     */
    public void setServiceId(final Integer serviceId) {
        this.serviceId = serviceId;
    }

    /**
     * 咨询人id
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 咨询接收人userId，即回复者，有可能不是秘书处管理人员
     */
    public void setReceiverId(final Long receiverId) {
        this.receiverId = receiverId;
    }

    /**
     * 咨询人id
     */
    @JsonIgnore
    public void setOpenId(final String openId) {
        this.openId = openId;
    }

    /**
     * 咨询人姓名
     */
    public void setUsername(final String username) {
        this.username = username;
    }

    /**
     * 商会职务
     */
    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    /**
     * 手机号
     */
    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    /**
     * 咨询问题
     */
    public void setQuestion(final String question) {
        this.question = question;
    }

    /**
     * 接待人回复
     */
    public void setAnswer(final String answer) {
        this.answer = answer;
    }

    /**
     * 问答信息集合
     * 4.8版本后变化 为支持多条连续提问/回复 回复和问题分开 各作一条QuestionAndAnswer记录
     */
    public void setQuestionAndAnswerList(final List<QuestionAndAnswerBo> questionAndAnswerList) {
        this.questionAndAnswerList = questionAndAnswerList;
    }

    /**
     * 接待人处理状态 0-待处理 1-已处理 2-待接收
     */
    public void setStatus(final Integer status) {
        this.status = status;
    }

    /**
     * 咨询人是否已查看回复
     */
    public void setViewed(final Boolean viewed) {
        this.viewed = viewed;
    }

    /**
     * 会员评价服务得分
     */
    public void setScore(final Byte score) {
        this.score = score;
    }

    /**
     * 来源的主体id
     */
    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    /**
     * 0 正常的服务窗口提交 1 产品展示的咨询提交 2 供求的咨询提交
     */
    public void setSubjectType(final Integer subjectType) {
        this.subjectType = subjectType;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setReplyTime(final Date replyTime) {
        this.replyTime = replyTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    /**
     * 是否为精选问答
     */
    public void setIsQuality(final Boolean isQuality) {
        this.isQuality = isQuality;
    }

    public void setServiceName(final String serviceName) {
        this.serviceName = serviceName;
    }

    public void setServiceTitle(final String serviceTitle) {
        this.serviceTitle = serviceTitle;
    }

    public void setServiceLogo(final String serviceLogo) {
        this.serviceLogo = serviceLogo;
    }

    public void setReceptionist(final String receptionist) {
        this.receptionist = receptionist;
    }

    public void setReceptionistMobile(final String receptionistMobile) {
        this.receptionistMobile = receptionistMobile;
    }

    public void setReceptionistType(final Integer receptionistType) {
        this.receptionistType = receptionistType;
    }

    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    public void setReceptionUserId(final Long receptionUserId) {
        this.receptionUserId = receptionUserId;
    }

    public void setReceptionUserName(final String receptionUserName) {
        this.receptionUserName = receptionUserName;
    }

    public void setHasForm(final Boolean hasForm) {
        this.hasForm = hasForm;
    }

    public void setQuestionnaireId(final Long questionnaireId) {
        this.questionnaireId = questionnaireId;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    public void setAnswers(final List<FormFieldBo> answers) {
        this.answers = answers;
    }

    public void setOrigin(final String origin) {
        this.origin = origin;
    }

    /**
     * 咨询人姓名
     */
    public void setOwnAvatar(final String ownAvatar) {
        this.ownAvatar = ownAvatar;
    }

    public void setMemberName(final String memberName) {
        this.memberName = memberName;
    }

    public void setPics(final List<String> pics) {
        this.pics = pics;
    }

    /**
     * 是否允许多次提问
     */
    public void setAllowMultiple(final Boolean allowMultiple) {
        this.allowMultiple = allowMultiple;
    }

    public void setSubmitAllowed(final Boolean submitAllowed) {
        this.submitAllowed = submitAllowed;
    }

    public void setSubmitTimeText(final String submitTimeText) {
        this.submitTimeText = submitTimeText;
    }

    public void setSubmitUnavailableReason(final String submitUnavailableReason) {
        this.submitUnavailableReason = submitUnavailableReason;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpMemberConsult)) return false;
        final ZpMemberConsult other = (ZpMemberConsult) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$serviceId = this.getServiceId();
        final Object other$serviceId = other.getServiceId();
        if (this$serviceId == null ? other$serviceId != null : !this$serviceId.equals(other$serviceId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$receiverId = this.getReceiverId();
        final Object other$receiverId = other.getReceiverId();
        if (this$receiverId == null ? other$receiverId != null : !this$receiverId.equals(other$receiverId)) return false;
        final Object this$status = this.getStatus();
        final Object other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
        final Object this$viewed = this.getViewed();
        final Object other$viewed = other.getViewed();
        if (this$viewed == null ? other$viewed != null : !this$viewed.equals(other$viewed)) return false;
        final Object this$score = this.getScore();
        final Object other$score = other.getScore();
        if (this$score == null ? other$score != null : !this$score.equals(other$score)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$subjectType = this.getSubjectType();
        final Object other$subjectType = other.getSubjectType();
        if (this$subjectType == null ? other$subjectType != null : !this$subjectType.equals(other$subjectType)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$isQuality = this.getIsQuality();
        final Object other$isQuality = other.getIsQuality();
        if (this$isQuality == null ? other$isQuality != null : !this$isQuality.equals(other$isQuality)) return false;
        final Object this$receptionistType = this.getReceptionistType();
        final Object other$receptionistType = other.getReceptionistType();
        if (this$receptionistType == null ? other$receptionistType != null : !this$receptionistType.equals(other$receptionistType)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$receptionUserId = this.getReceptionUserId();
        final Object other$receptionUserId = other.getReceptionUserId();
        if (this$receptionUserId == null ? other$receptionUserId != null : !this$receptionUserId.equals(other$receptionUserId)) return false;
        final Object this$hasForm = this.getHasForm();
        final Object other$hasForm = other.getHasForm();
        if (this$hasForm == null ? other$hasForm != null : !this$hasForm.equals(other$hasForm)) return false;
        final Object this$questionnaireId = this.getQuestionnaireId();
        final Object other$questionnaireId = other.getQuestionnaireId();
        if (this$questionnaireId == null ? other$questionnaireId != null : !this$questionnaireId.equals(other$questionnaireId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$allowMultiple = this.getAllowMultiple();
        final Object other$allowMultiple = other.getAllowMultiple();
        if (this$allowMultiple == null ? other$allowMultiple != null : !this$allowMultiple.equals(other$allowMultiple)) return false;
        final Object this$submitAllowed = this.getSubmitAllowed();
        final Object other$submitAllowed = other.getSubmitAllowed();
        if (this$submitAllowed == null ? other$submitAllowed != null : !this$submitAllowed.equals(other$submitAllowed)) return false;
        final Object this$openId = this.getOpenId();
        final Object other$openId = other.getOpenId();
        if (this$openId == null ? other$openId != null : !this$openId.equals(other$openId)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$question = this.getQuestion();
        final Object other$question = other.getQuestion();
        if (this$question == null ? other$question != null : !this$question.equals(other$question)) return false;
        final Object this$answer = this.getAnswer();
        final Object other$answer = other.getAnswer();
        if (this$answer == null ? other$answer != null : !this$answer.equals(other$answer)) return false;
        final Object this$questionAndAnswerList = this.getQuestionAndAnswerList();
        final Object other$questionAndAnswerList = other.getQuestionAndAnswerList();
        if (this$questionAndAnswerList == null ? other$questionAndAnswerList != null : !this$questionAndAnswerList.equals(other$questionAndAnswerList)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$replyTime = this.getReplyTime();
        final Object other$replyTime = other.getReplyTime();
        if (this$replyTime == null ? other$replyTime != null : !this$replyTime.equals(other$replyTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$serviceName = this.getServiceName();
        final Object other$serviceName = other.getServiceName();
        if (this$serviceName == null ? other$serviceName != null : !this$serviceName.equals(other$serviceName)) return false;
        final Object this$serviceTitle = this.getServiceTitle();
        final Object other$serviceTitle = other.getServiceTitle();
        if (this$serviceTitle == null ? other$serviceTitle != null : !this$serviceTitle.equals(other$serviceTitle)) return false;
        final Object this$serviceLogo = this.getServiceLogo();
        final Object other$serviceLogo = other.getServiceLogo();
        if (this$serviceLogo == null ? other$serviceLogo != null : !this$serviceLogo.equals(other$serviceLogo)) return false;
        final Object this$receptionist = this.getReceptionist();
        final Object other$receptionist = other.getReceptionist();
        if (this$receptionist == null ? other$receptionist != null : !this$receptionist.equals(other$receptionist)) return false;
        final Object this$receptionistMobile = this.getReceptionistMobile();
        final Object other$receptionistMobile = other.getReceptionistMobile();
        if (this$receptionistMobile == null ? other$receptionistMobile != null : !this$receptionistMobile.equals(other$receptionistMobile)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$receptionUserName = this.getReceptionUserName();
        final Object other$receptionUserName = other.getReceptionUserName();
        if (this$receptionUserName == null ? other$receptionUserName != null : !this$receptionUserName.equals(other$receptionUserName)) return false;
        final Object this$answers = this.getAnswers();
        final Object other$answers = other.getAnswers();
        if (this$answers == null ? other$answers != null : !this$answers.equals(other$answers)) return false;
        final Object this$origin = this.getOrigin();
        final Object other$origin = other.getOrigin();
        if (this$origin == null ? other$origin != null : !this$origin.equals(other$origin)) return false;
        final Object this$ownAvatar = this.getOwnAvatar();
        final Object other$ownAvatar = other.getOwnAvatar();
        if (this$ownAvatar == null ? other$ownAvatar != null : !this$ownAvatar.equals(other$ownAvatar)) return false;
        final Object this$memberName = this.getMemberName();
        final Object other$memberName = other.getMemberName();
        if (this$memberName == null ? other$memberName != null : !this$memberName.equals(other$memberName)) return false;
        final Object this$pics = this.getPics();
        final Object other$pics = other.getPics();
        if (this$pics == null ? other$pics != null : !this$pics.equals(other$pics)) return false;
        final Object this$submitTimeText = this.getSubmitTimeText();
        final Object other$submitTimeText = other.getSubmitTimeText();
        if (this$submitTimeText == null ? other$submitTimeText != null : !this$submitTimeText.equals(other$submitTimeText)) return false;
        final Object this$submitUnavailableReason = this.getSubmitUnavailableReason();
        final Object other$submitUnavailableReason = other.getSubmitUnavailableReason();
        if (this$submitUnavailableReason == null ? other$submitUnavailableReason != null : !this$submitUnavailableReason.equals(other$submitUnavailableReason)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpMemberConsult;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $serviceId = this.getServiceId();
        result = result * PRIME + ($serviceId == null ? 43 : $serviceId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $receiverId = this.getReceiverId();
        result = result * PRIME + ($receiverId == null ? 43 : $receiverId.hashCode());
        final Object $status = this.getStatus();
        result = result * PRIME + ($status == null ? 43 : $status.hashCode());
        final Object $viewed = this.getViewed();
        result = result * PRIME + ($viewed == null ? 43 : $viewed.hashCode());
        final Object $score = this.getScore();
        result = result * PRIME + ($score == null ? 43 : $score.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $subjectType = this.getSubjectType();
        result = result * PRIME + ($subjectType == null ? 43 : $subjectType.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $isQuality = this.getIsQuality();
        result = result * PRIME + ($isQuality == null ? 43 : $isQuality.hashCode());
        final Object $receptionistType = this.getReceptionistType();
        result = result * PRIME + ($receptionistType == null ? 43 : $receptionistType.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $receptionUserId = this.getReceptionUserId();
        result = result * PRIME + ($receptionUserId == null ? 43 : $receptionUserId.hashCode());
        final Object $hasForm = this.getHasForm();
        result = result * PRIME + ($hasForm == null ? 43 : $hasForm.hashCode());
        final Object $questionnaireId = this.getQuestionnaireId();
        result = result * PRIME + ($questionnaireId == null ? 43 : $questionnaireId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $allowMultiple = this.getAllowMultiple();
        result = result * PRIME + ($allowMultiple == null ? 43 : $allowMultiple.hashCode());
        final Object $submitAllowed = this.getSubmitAllowed();
        result = result * PRIME + ($submitAllowed == null ? 43 : $submitAllowed.hashCode());
        final Object $openId = this.getOpenId();
        result = result * PRIME + ($openId == null ? 43 : $openId.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $question = this.getQuestion();
        result = result * PRIME + ($question == null ? 43 : $question.hashCode());
        final Object $answer = this.getAnswer();
        result = result * PRIME + ($answer == null ? 43 : $answer.hashCode());
        final Object $questionAndAnswerList = this.getQuestionAndAnswerList();
        result = result * PRIME + ($questionAndAnswerList == null ? 43 : $questionAndAnswerList.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $replyTime = this.getReplyTime();
        result = result * PRIME + ($replyTime == null ? 43 : $replyTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $serviceName = this.getServiceName();
        result = result * PRIME + ($serviceName == null ? 43 : $serviceName.hashCode());
        final Object $serviceTitle = this.getServiceTitle();
        result = result * PRIME + ($serviceTitle == null ? 43 : $serviceTitle.hashCode());
        final Object $serviceLogo = this.getServiceLogo();
        result = result * PRIME + ($serviceLogo == null ? 43 : $serviceLogo.hashCode());
        final Object $receptionist = this.getReceptionist();
        result = result * PRIME + ($receptionist == null ? 43 : $receptionist.hashCode());
        final Object $receptionistMobile = this.getReceptionistMobile();
        result = result * PRIME + ($receptionistMobile == null ? 43 : $receptionistMobile.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $receptionUserName = this.getReceptionUserName();
        result = result * PRIME + ($receptionUserName == null ? 43 : $receptionUserName.hashCode());
        final Object $answers = this.getAnswers();
        result = result * PRIME + ($answers == null ? 43 : $answers.hashCode());
        final Object $origin = this.getOrigin();
        result = result * PRIME + ($origin == null ? 43 : $origin.hashCode());
        final Object $ownAvatar = this.getOwnAvatar();
        result = result * PRIME + ($ownAvatar == null ? 43 : $ownAvatar.hashCode());
        final Object $memberName = this.getMemberName();
        result = result * PRIME + ($memberName == null ? 43 : $memberName.hashCode());
        final Object $pics = this.getPics();
        result = result * PRIME + ($pics == null ? 43 : $pics.hashCode());
        final Object $submitTimeText = this.getSubmitTimeText();
        result = result * PRIME + ($submitTimeText == null ? 43 : $submitTimeText.hashCode());
        final Object $submitUnavailableReason = this.getSubmitUnavailableReason();
        result = result * PRIME + ($submitUnavailableReason == null ? 43 : $submitUnavailableReason.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpMemberConsult(id=" + this.getId() + ", shId=" + this.getShId() + ", serviceId=" + this.getServiceId() + ", userId=" + this.getUserId() + ", receiverId=" + this.getReceiverId() + ", openId=" + this.getOpenId() + ", username=" + this.getUsername() + ", jobName=" + this.getJobName() + ", mobile=" + this.getMobile() + ", question=" + this.getQuestion() + ", answer=" + this.getAnswer() + ", questionAndAnswerList=" + this.getQuestionAndAnswerList() + ", status=" + this.getStatus() + ", viewed=" + this.getViewed() + ", score=" + this.getScore() + ", subjectId=" + this.getSubjectId() + ", subjectType=" + this.getSubjectType() + ", createTime=" + this.getCreateTime() + ", replyTime=" + this.getReplyTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", isQuality=" + this.getIsQuality() + ", serviceName=" + this.getServiceName() + ", serviceTitle=" + this.getServiceTitle() + ", serviceLogo=" + this.getServiceLogo() + ", receptionist=" + this.getReceptionist() + ", receptionistMobile=" + this.getReceptionistMobile() + ", receptionistType=" + this.getReceptionistType() + ", companyId=" + this.getCompanyId() + ", companyName=" + this.getCompanyName() + ", receptionUserId=" + this.getReceptionUserId() + ", receptionUserName=" + this.getReceptionUserName() + ", hasForm=" + this.getHasForm() + ", questionnaireId=" + this.getQuestionnaireId() + ", formId=" + this.getFormId() + ", answers=" + this.getAnswers() + ", origin=" + this.getOrigin() + ", ownAvatar=" + this.getOwnAvatar() + ", memberName=" + this.getMemberName() + ", pics=" + this.getPics() + ", allowMultiple=" + this.getAllowMultiple() + ", submitAllowed=" + this.getSubmitAllowed() + ", submitTimeText=" + this.getSubmitTimeText() + ", submitUnavailableReason=" + this.getSubmitUnavailableReason() + ")";
    }
}
