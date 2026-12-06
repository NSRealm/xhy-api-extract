package com.shy.db.entity;

import com.shy.common.dto.TenantShIdBody;
import io.swagger.v3.oas.annotations.media.Schema;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_questionnaire`")
@Schema(description = "问卷实体，addQuestionnaire 时 id 不需传")
public class TkQuestionnaire implements Serializable, TenantShIdBody {
    /**
     * 主键
     */
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "主键，新增时不传")
    private Integer id;
    /**
     * 商会id
     */
    @Column(name = "`sh_id`")
    @NotNull(message = "shId can\'t be null!")
    @Schema(description = "商会ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer shId;
    @Column(name = "`form_id`")
    @Schema(description = "关联表单ID")
    private Long formId;
    /**
     * 问卷调查主题
     */
    @Column(name = "`title`")
    @NotBlank(message = "title can\'t be null!")
    @Schema(description = "问卷标题", requiredMode = Schema.RequiredMode.REQUIRED, example = "满意度调查")
    private String title;
    @Column(name = "`thumb_img`")
    @Schema(description = "封面图")
    private String thumbImg;
    /**
     * 此次调查的备注
     */
    @Column(name = "`note`")
    @Schema(description = "调查备注")
    private String note;
    /**
     * 发布时间，或上线时间
     */
    @Column(name = "`publish_time`")
    @Schema(description = "发布时间/上线时间")
    private Date publishTime;
    @Column(name = "`start_time`")
    @Schema(description = "开始时间")
    private Date startTime;
    @Column(name = "`end_time`")
    @Schema(description = "结束时间")
    private Date endTime;
    @Column(name = "partake_num")
    @Schema(description = "参与人数")
    private Integer partakeNum;
    @Column(name = "partake_type")
    @Schema(description = "参与类型")
    private Integer partakeType;
    /**
     * 参与人员 0授权 所有人 1 仅限会员  3 用户完善信
     */
    @Column(name = "partake_role")
    @Schema(description = "参与人员：0所有人 1仅限会员   3用户完善信息")
    private Integer partakeRole;
    /**
     * 投票次数
     */
    @Column(name = "`vote_count`")
    @Schema(description = "投票次数")
    private Integer voteCount;
    /**
     * 提交次数限制 -1不限制
     */
    @Column(name = "`commit_limit`")
    @Schema(description = "提交次数限制，-1不限制")
    private Integer commitLimit;
    /**
     * 发布的状态 0 下线 1上线 2 私密
     */
    @Column(name = "`publish_status`")
    @Schema(description = "发布状态：0下线 1上线 2私密")
    private Integer publishStatus;
    /**
     * 1-每题单独展示，2-一页展示所有题目
     */
    @Column(name = "`show_type`")
    @Schema(description = "展示方式：1每题单独展示 2一页展示所有题目")
    private Byte showType;
    /**
     * @see com.shy.db.enums.QuestionnaireTypeEnum
     */
    @Column(name = "`type`")
    @Schema(description = "问卷类型：0普通问卷 1考试题库 2投票 4信息收集 6作品投稿 7数据上报", example = "0")
    private Integer type;
    /**
     * 问卷投票获取活跃度积分
     */
    @Column(name = "`point_questionnaire`")
    @Schema(description = "问卷投票获取活跃度积分")
    private Float pointQuestionnaire;
    /**
     * 是否覆盖之前的提交记录
     */
    @Column(name = "`cover`")
    @Schema(description = "是否覆盖之前的提交记录")
    private Boolean cover;
    /**
     * 是否允许修改/删除已提交记录，默认允许
     */
    @Column(name = "`allow_modify`")
    @Schema(description = "是否允许修改/删除已提交记录：true允许 false不允许")
    private Boolean allowModify;
    /**
     * 多个投票次数时限制投票选项 1: 不能投给同一个选项 0: 不限制
     */
    @Column(name = "`allow_vote_one`")
    @Schema(description = "多票时是否限制不能投同一选项：1是 0否")
    private Boolean allowVoteOne;
    /**
     * 投票是否显示得票数 1：显示， 2： 隐藏
     */
    @Column(name = "`show_vote_num`")
    @Schema(description = "投票是否显示得票数：1显示 2隐藏")
    private Boolean showVoteNum;
    /**
     * 多页显示样式
     * 1 分页显示
     * 2 分栏目显示
     */
    @Column(name = "`page_show_style`")
    @Schema(description = "多页显示样式：1分页显示 2分栏目显示")
    private Integer pageShowStyle;
    /**
     * 背景图片
     */
    @Column(name = "`background_img`")
    @Schema(description = "背景图片URL")
    private String backgroundImg;
    @Column(name = "`create_time`")
    @Schema(hidden = true)
    private Date createTime;
    @Column(name = "`update_time`")
    @Schema(hidden = true)
    private Date updateTime;
    /**
     * 是否软删除1表示删除
     */
    @Column(name = "`deleted`")
    @Schema(hidden = true)
    private Boolean deleted;
    /**
     * 序言,用于小程序端显示
     */
    @Column(name = "`introduction`")
    @Schema(description = "序言，小程序端显示")
    private String introduction;
    /**
     * 结语
     */
    @Column(name = "`conclusion`")
    @Schema(description = "结语")
    private String conclusion;
    /**
     * 提交后通告，富文本内容，提交后弹窗展示
     */
    @Column(name = "`announcement`")
    @Schema(description = "提交后通告，富文本，提交后弹窗展示")
    private String announcement;
    /**
     * 是否匿名
     */
    @Column(name = "`hide_user_info`")
    @Schema(description = "是否匿名")
    private Boolean hideUserInfo;
    /**
     * 是否仅限会员参加 1:是 0:不限制
     */
    @Transient
    @Schema(description = "是否仅限会员参加：1是 0不限制")
    private Boolean membersOnly;
    @Transient
    @Schema(description = "积分规则ID")
    private Integer pointRuleId;
    @Transient
    @Schema(hidden = true)
    private Integer commitCount;
    private static final long serialVersionUID = 1L;

    public TkQuestionnaire() {
    }

    /**
     * 主键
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

    public Long getFormId() {
        return this.formId;
    }

    /**
     * 问卷调查主题
     */
    public String getTitle() {
        return this.title;
    }

    public String getThumbImg() {
        return this.thumbImg;
    }

    /**
     * 此次调查的备注
     */
    public String getNote() {
        return this.note;
    }

    /**
     * 发布时间，或上线时间
     */
    public Date getPublishTime() {
        return this.publishTime;
    }

    public Date getStartTime() {
        return this.startTime;
    }

    public Date getEndTime() {
        return this.endTime;
    }

    public Integer getPartakeNum() {
        return this.partakeNum;
    }

    public Integer getPartakeType() {
        return this.partakeType;
    }

    /**
     * 参与人员 0授权 所有人 1 仅限会员  3 用户完善信
     */
    public Integer getPartakeRole() {
        return this.partakeRole;
    }

    /**
     * 投票次数
     */
    public Integer getVoteCount() {
        return this.voteCount;
    }

    /**
     * 提交次数限制 -1不限制
     */
    public Integer getCommitLimit() {
        return this.commitLimit;
    }

    /**
     * 发布的状态 0 下线 1上线 2 私密
     */
    public Integer getPublishStatus() {
        return this.publishStatus;
    }

    /**
     * 1-每题单独展示，2-一页展示所有题目
     */
    public Byte getShowType() {
        return this.showType;
    }

    /**
     * @see com.shy.db.enums.QuestionnaireTypeEnum
     */
    public Integer getType() {
        return this.type;
    }

    /**
     * 问卷投票获取活跃度积分
     */
    public Float getPointQuestionnaire() {
        return this.pointQuestionnaire;
    }

    /**
     * 是否覆盖之前的提交记录
     */
    public Boolean getCover() {
        return this.cover;
    }

    /**
     * 是否允许修改/删除已提交记录，默认允许
     */
    public Boolean getAllowModify() {
        return this.allowModify;
    }

    /**
     * 多个投票次数时限制投票选项 1: 不能投给同一个选项 0: 不限制
     */
    public Boolean getAllowVoteOne() {
        return this.allowVoteOne;
    }

    /**
     * 投票是否显示得票数 1：显示， 2： 隐藏
     */
    public Boolean getShowVoteNum() {
        return this.showVoteNum;
    }

    /**
     * 多页显示样式
     * 1 分页显示
     * 2 分栏目显示
     */
    public Integer getPageShowStyle() {
        return this.pageShowStyle;
    }

    /**
     * 背景图片
     */
    public String getBackgroundImg() {
        return this.backgroundImg;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 是否软删除1表示删除
     */
    public Boolean getDeleted() {
        return this.deleted;
    }

    /**
     * 序言,用于小程序端显示
     */
    public String getIntroduction() {
        return this.introduction;
    }

    /**
     * 结语
     */
    public String getConclusion() {
        return this.conclusion;
    }

    /**
     * 提交后通告，富文本内容，提交后弹窗展示
     */
    public String getAnnouncement() {
        return this.announcement;
    }

    /**
     * 是否匿名
     */
    public Boolean getHideUserInfo() {
        return this.hideUserInfo;
    }

    /**
     * 是否仅限会员参加 1:是 0:不限制
     */
    public Boolean getMembersOnly() {
        return this.membersOnly;
    }

    public Integer getPointRuleId() {
        return this.pointRuleId;
    }

    public Integer getCommitCount() {
        return this.commitCount;
    }

    /**
     * 主键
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

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    /**
     * 问卷调查主题
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    public void setThumbImg(final String thumbImg) {
        this.thumbImg = thumbImg;
    }

    /**
     * 此次调查的备注
     */
    public void setNote(final String note) {
        this.note = note;
    }

    /**
     * 发布时间，或上线时间
     */
    public void setPublishTime(final Date publishTime) {
        this.publishTime = publishTime;
    }

    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    public void setPartakeNum(final Integer partakeNum) {
        this.partakeNum = partakeNum;
    }

    public void setPartakeType(final Integer partakeType) {
        this.partakeType = partakeType;
    }

    /**
     * 参与人员 0授权 所有人 1 仅限会员  3 用户完善信
     */
    public void setPartakeRole(final Integer partakeRole) {
        this.partakeRole = partakeRole;
    }

    /**
     * 投票次数
     */
    public void setVoteCount(final Integer voteCount) {
        this.voteCount = voteCount;
    }

    /**
     * 提交次数限制 -1不限制
     */
    public void setCommitLimit(final Integer commitLimit) {
        this.commitLimit = commitLimit;
    }

    /**
     * 发布的状态 0 下线 1上线 2 私密
     */
    public void setPublishStatus(final Integer publishStatus) {
        this.publishStatus = publishStatus;
    }

    /**
     * 1-每题单独展示，2-一页展示所有题目
     */
    public void setShowType(final Byte showType) {
        this.showType = showType;
    }

    /**
     * @see com.shy.db.enums.QuestionnaireTypeEnum
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    /**
     * 问卷投票获取活跃度积分
     */
    public void setPointQuestionnaire(final Float pointQuestionnaire) {
        this.pointQuestionnaire = pointQuestionnaire;
    }

    /**
     * 是否覆盖之前的提交记录
     */
    public void setCover(final Boolean cover) {
        this.cover = cover;
    }

    /**
     * 是否允许修改/删除已提交记录，默认允许
     */
    public void setAllowModify(final Boolean allowModify) {
        this.allowModify = allowModify;
    }

    /**
     * 多个投票次数时限制投票选项 1: 不能投给同一个选项 0: 不限制
     */
    public void setAllowVoteOne(final Boolean allowVoteOne) {
        this.allowVoteOne = allowVoteOne;
    }

    /**
     * 投票是否显示得票数 1：显示， 2： 隐藏
     */
    public void setShowVoteNum(final Boolean showVoteNum) {
        this.showVoteNum = showVoteNum;
    }

    /**
     * 多页显示样式
     * 1 分页显示
     * 2 分栏目显示
     */
    public void setPageShowStyle(final Integer pageShowStyle) {
        this.pageShowStyle = pageShowStyle;
    }

    /**
     * 背景图片
     */
    public void setBackgroundImg(final String backgroundImg) {
        this.backgroundImg = backgroundImg;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 是否软删除1表示删除
     */
    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    /**
     * 序言,用于小程序端显示
     */
    public void setIntroduction(final String introduction) {
        this.introduction = introduction;
    }

    /**
     * 结语
     */
    public void setConclusion(final String conclusion) {
        this.conclusion = conclusion;
    }

    /**
     * 提交后通告，富文本内容，提交后弹窗展示
     */
    public void setAnnouncement(final String announcement) {
        this.announcement = announcement;
    }

    /**
     * 是否匿名
     */
    public void setHideUserInfo(final Boolean hideUserInfo) {
        this.hideUserInfo = hideUserInfo;
    }

    /**
     * 是否仅限会员参加 1:是 0:不限制
     */
    public void setMembersOnly(final Boolean membersOnly) {
        this.membersOnly = membersOnly;
    }

    public void setPointRuleId(final Integer pointRuleId) {
        this.pointRuleId = pointRuleId;
    }

    public void setCommitCount(final Integer commitCount) {
        this.commitCount = commitCount;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof TkQuestionnaire)) return false;
        final TkQuestionnaire other = (TkQuestionnaire) o;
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
        final Object this$partakeNum = this.getPartakeNum();
        final Object other$partakeNum = other.getPartakeNum();
        if (this$partakeNum == null ? other$partakeNum != null : !this$partakeNum.equals(other$partakeNum)) return false;
        final Object this$partakeType = this.getPartakeType();
        final Object other$partakeType = other.getPartakeType();
        if (this$partakeType == null ? other$partakeType != null : !this$partakeType.equals(other$partakeType)) return false;
        final Object this$partakeRole = this.getPartakeRole();
        final Object other$partakeRole = other.getPartakeRole();
        if (this$partakeRole == null ? other$partakeRole != null : !this$partakeRole.equals(other$partakeRole)) return false;
        final Object this$voteCount = this.getVoteCount();
        final Object other$voteCount = other.getVoteCount();
        if (this$voteCount == null ? other$voteCount != null : !this$voteCount.equals(other$voteCount)) return false;
        final Object this$commitLimit = this.getCommitLimit();
        final Object other$commitLimit = other.getCommitLimit();
        if (this$commitLimit == null ? other$commitLimit != null : !this$commitLimit.equals(other$commitLimit)) return false;
        final Object this$publishStatus = this.getPublishStatus();
        final Object other$publishStatus = other.getPublishStatus();
        if (this$publishStatus == null ? other$publishStatus != null : !this$publishStatus.equals(other$publishStatus)) return false;
        final Object this$showType = this.getShowType();
        final Object other$showType = other.getShowType();
        if (this$showType == null ? other$showType != null : !this$showType.equals(other$showType)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$pointQuestionnaire = this.getPointQuestionnaire();
        final Object other$pointQuestionnaire = other.getPointQuestionnaire();
        if (this$pointQuestionnaire == null ? other$pointQuestionnaire != null : !this$pointQuestionnaire.equals(other$pointQuestionnaire)) return false;
        final Object this$cover = this.getCover();
        final Object other$cover = other.getCover();
        if (this$cover == null ? other$cover != null : !this$cover.equals(other$cover)) return false;
        final Object this$allowModify = this.getAllowModify();
        final Object other$allowModify = other.getAllowModify();
        if (this$allowModify == null ? other$allowModify != null : !this$allowModify.equals(other$allowModify)) return false;
        final Object this$allowVoteOne = this.getAllowVoteOne();
        final Object other$allowVoteOne = other.getAllowVoteOne();
        if (this$allowVoteOne == null ? other$allowVoteOne != null : !this$allowVoteOne.equals(other$allowVoteOne)) return false;
        final Object this$showVoteNum = this.getShowVoteNum();
        final Object other$showVoteNum = other.getShowVoteNum();
        if (this$showVoteNum == null ? other$showVoteNum != null : !this$showVoteNum.equals(other$showVoteNum)) return false;
        final Object this$pageShowStyle = this.getPageShowStyle();
        final Object other$pageShowStyle = other.getPageShowStyle();
        if (this$pageShowStyle == null ? other$pageShowStyle != null : !this$pageShowStyle.equals(other$pageShowStyle)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$hideUserInfo = this.getHideUserInfo();
        final Object other$hideUserInfo = other.getHideUserInfo();
        if (this$hideUserInfo == null ? other$hideUserInfo != null : !this$hideUserInfo.equals(other$hideUserInfo)) return false;
        final Object this$membersOnly = this.getMembersOnly();
        final Object other$membersOnly = other.getMembersOnly();
        if (this$membersOnly == null ? other$membersOnly != null : !this$membersOnly.equals(other$membersOnly)) return false;
        final Object this$pointRuleId = this.getPointRuleId();
        final Object other$pointRuleId = other.getPointRuleId();
        if (this$pointRuleId == null ? other$pointRuleId != null : !this$pointRuleId.equals(other$pointRuleId)) return false;
        final Object this$commitCount = this.getCommitCount();
        final Object other$commitCount = other.getCommitCount();
        if (this$commitCount == null ? other$commitCount != null : !this$commitCount.equals(other$commitCount)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$thumbImg = this.getThumbImg();
        final Object other$thumbImg = other.getThumbImg();
        if (this$thumbImg == null ? other$thumbImg != null : !this$thumbImg.equals(other$thumbImg)) return false;
        final Object this$note = this.getNote();
        final Object other$note = other.getNote();
        if (this$note == null ? other$note != null : !this$note.equals(other$note)) return false;
        final Object this$publishTime = this.getPublishTime();
        final Object other$publishTime = other.getPublishTime();
        if (this$publishTime == null ? other$publishTime != null : !this$publishTime.equals(other$publishTime)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        final Object this$backgroundImg = this.getBackgroundImg();
        final Object other$backgroundImg = other.getBackgroundImg();
        if (this$backgroundImg == null ? other$backgroundImg != null : !this$backgroundImg.equals(other$backgroundImg)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$introduction = this.getIntroduction();
        final Object other$introduction = other.getIntroduction();
        if (this$introduction == null ? other$introduction != null : !this$introduction.equals(other$introduction)) return false;
        final Object this$conclusion = this.getConclusion();
        final Object other$conclusion = other.getConclusion();
        if (this$conclusion == null ? other$conclusion != null : !this$conclusion.equals(other$conclusion)) return false;
        final Object this$announcement = this.getAnnouncement();
        final Object other$announcement = other.getAnnouncement();
        if (this$announcement == null ? other$announcement != null : !this$announcement.equals(other$announcement)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof TkQuestionnaire;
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
        final Object $partakeNum = this.getPartakeNum();
        result = result * PRIME + ($partakeNum == null ? 43 : $partakeNum.hashCode());
        final Object $partakeType = this.getPartakeType();
        result = result * PRIME + ($partakeType == null ? 43 : $partakeType.hashCode());
        final Object $partakeRole = this.getPartakeRole();
        result = result * PRIME + ($partakeRole == null ? 43 : $partakeRole.hashCode());
        final Object $voteCount = this.getVoteCount();
        result = result * PRIME + ($voteCount == null ? 43 : $voteCount.hashCode());
        final Object $commitLimit = this.getCommitLimit();
        result = result * PRIME + ($commitLimit == null ? 43 : $commitLimit.hashCode());
        final Object $publishStatus = this.getPublishStatus();
        result = result * PRIME + ($publishStatus == null ? 43 : $publishStatus.hashCode());
        final Object $showType = this.getShowType();
        result = result * PRIME + ($showType == null ? 43 : $showType.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $pointQuestionnaire = this.getPointQuestionnaire();
        result = result * PRIME + ($pointQuestionnaire == null ? 43 : $pointQuestionnaire.hashCode());
        final Object $cover = this.getCover();
        result = result * PRIME + ($cover == null ? 43 : $cover.hashCode());
        final Object $allowModify = this.getAllowModify();
        result = result * PRIME + ($allowModify == null ? 43 : $allowModify.hashCode());
        final Object $allowVoteOne = this.getAllowVoteOne();
        result = result * PRIME + ($allowVoteOne == null ? 43 : $allowVoteOne.hashCode());
        final Object $showVoteNum = this.getShowVoteNum();
        result = result * PRIME + ($showVoteNum == null ? 43 : $showVoteNum.hashCode());
        final Object $pageShowStyle = this.getPageShowStyle();
        result = result * PRIME + ($pageShowStyle == null ? 43 : $pageShowStyle.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $hideUserInfo = this.getHideUserInfo();
        result = result * PRIME + ($hideUserInfo == null ? 43 : $hideUserInfo.hashCode());
        final Object $membersOnly = this.getMembersOnly();
        result = result * PRIME + ($membersOnly == null ? 43 : $membersOnly.hashCode());
        final Object $pointRuleId = this.getPointRuleId();
        result = result * PRIME + ($pointRuleId == null ? 43 : $pointRuleId.hashCode());
        final Object $commitCount = this.getCommitCount();
        result = result * PRIME + ($commitCount == null ? 43 : $commitCount.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $thumbImg = this.getThumbImg();
        result = result * PRIME + ($thumbImg == null ? 43 : $thumbImg.hashCode());
        final Object $note = this.getNote();
        result = result * PRIME + ($note == null ? 43 : $note.hashCode());
        final Object $publishTime = this.getPublishTime();
        result = result * PRIME + ($publishTime == null ? 43 : $publishTime.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        final Object $backgroundImg = this.getBackgroundImg();
        result = result * PRIME + ($backgroundImg == null ? 43 : $backgroundImg.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $introduction = this.getIntroduction();
        result = result * PRIME + ($introduction == null ? 43 : $introduction.hashCode());
        final Object $conclusion = this.getConclusion();
        result = result * PRIME + ($conclusion == null ? 43 : $conclusion.hashCode());
        final Object $announcement = this.getAnnouncement();
        result = result * PRIME + ($announcement == null ? 43 : $announcement.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "TkQuestionnaire(id=" + this.getId() + ", shId=" + this.getShId() + ", formId=" + this.getFormId() + ", title=" + this.getTitle() + ", thumbImg=" + this.getThumbImg() + ", note=" + this.getNote() + ", publishTime=" + this.getPublishTime() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", partakeNum=" + this.getPartakeNum() + ", partakeType=" + this.getPartakeType() + ", partakeRole=" + this.getPartakeRole() + ", voteCount=" + this.getVoteCount() + ", commitLimit=" + this.getCommitLimit() + ", publishStatus=" + this.getPublishStatus() + ", showType=" + this.getShowType() + ", type=" + this.getType() + ", pointQuestionnaire=" + this.getPointQuestionnaire() + ", cover=" + this.getCover() + ", allowModify=" + this.getAllowModify() + ", allowVoteOne=" + this.getAllowVoteOne() + ", showVoteNum=" + this.getShowVoteNum() + ", pageShowStyle=" + this.getPageShowStyle() + ", backgroundImg=" + this.getBackgroundImg() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", introduction=" + this.getIntroduction() + ", conclusion=" + this.getConclusion() + ", announcement=" + this.getAnnouncement() + ", hideUserInfo=" + this.getHideUserInfo() + ", membersOnly=" + this.getMembersOnly() + ", pointRuleId=" + this.getPointRuleId() + ", commitCount=" + this.getCommitCount() + ")";
    }
}
