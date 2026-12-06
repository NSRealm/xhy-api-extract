package com.shy.db.entity;

import com.shy.common.bo.FormAnswerItem;
import com.shy.common.dto.TenantShIdBody;
import com.shy.common.dto.UserIdentityDto;
import com.shy.common.itfc.ListColumnItem;
import com.shy.common.util.Valid;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 会员/单位跟进记录表
 */
@Table(name = "`zp_member_follow_up`")
public class ZpMemberFollowUp implements Serializable, ListColumnItem, TenantShIdBody {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @NotNull(groups = Valid.Update.class, message = "id can\'t be null!")
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 业务id字段，记录类型为用户时存放用户id，类型为单位时存放单位id
     */
    @Column(name = "`subject_id`")
    private Long subjectId;
    /**
     * 管理员userId
     */
    @Column(name = "`admin_id`")
    private Long adminId;
    /**
     * 跟进内容
     */
    @Column(name = "`note`")
    private String note;
    /**
     * 跟进记录类型(MemberFollowTypeEnum)  0:个人 1:单位
     */
    @Column(name = "`type`")
    @NotNull(groups = Valid.Create.class, message = "type can\'t be null!")
    private Integer type;
    /**
     * 跟进记录表单类型id
     */
    @Column(name = "`type_id`")
    @NotNull(groups = Valid.Create.class, message = "typeId can\'t be null!")
    private Long typeId;
    @Column(name = "`publish_time`")
    @NotNull(groups = Valid.Create.class, message = "publishTime can\'t be null!")
    private Date publishTime;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Transient
    private String adminName;
    @Transient
    private String companyName;
    @Transient
    private String userName;
    @Transient
    private List<Long> subjectIds;
    @Transient
    private XhyFormAnswer answers;
    @Transient
    private String typeName;
    @Transient
    private Long formId;
    /**
     * 会员id
     */
    @Transient
    private Long memberId;
    /**
     * 会员身份
     */
    @Transient
    private List<UserIdentityDto> identityDtoList;
    @Transient
    private Map<Long, List<FormAnswerItem>> fieldAnswers;
    private static final long serialVersionUID = 1L;

    public ZpMemberFollowUp() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 业务id字段，记录类型为用户时存放用户id，类型为单位时存放单位id
     */
    public Long getSubjectId() {
        return this.subjectId;
    }

    /**
     * 管理员userId
     */
    public Long getAdminId() {
        return this.adminId;
    }

    /**
     * 跟进内容
     */
    public String getNote() {
        return this.note;
    }

    /**
     * 跟进记录类型(MemberFollowTypeEnum)  0:个人 1:单位
     */
    public Integer getType() {
        return this.type;
    }

    /**
     * 跟进记录表单类型id
     */
    public Long getTypeId() {
        return this.typeId;
    }

    public Date getPublishTime() {
        return this.publishTime;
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

    public String getAdminName() {
        return this.adminName;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getUserName() {
        return this.userName;
    }

    public List<Long> getSubjectIds() {
        return this.subjectIds;
    }

    public XhyFormAnswer getAnswers() {
        return this.answers;
    }

    public String getTypeName() {
        return this.typeName;
    }

    public Long getFormId() {
        return this.formId;
    }

    /**
     * 会员id
     */
    public Long getMemberId() {
        return this.memberId;
    }

    /**
     * 会员身份
     */
    public List<UserIdentityDto> getIdentityDtoList() {
        return this.identityDtoList;
    }

    public Map<Long, List<FormAnswerItem>> getFieldAnswers() {
        return this.fieldAnswers;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 业务id字段，记录类型为用户时存放用户id，类型为单位时存放单位id
     */
    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    /**
     * 管理员userId
     */
    public void setAdminId(final Long adminId) {
        this.adminId = adminId;
    }

    /**
     * 跟进内容
     */
    public void setNote(final String note) {
        this.note = note;
    }

    /**
     * 跟进记录类型(MemberFollowTypeEnum)  0:个人 1:单位
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    /**
     * 跟进记录表单类型id
     */
    public void setTypeId(final Long typeId) {
        this.typeId = typeId;
    }

    public void setPublishTime(final Date publishTime) {
        this.publishTime = publishTime;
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

    public void setAdminName(final String adminName) {
        this.adminName = adminName;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setUserName(final String userName) {
        this.userName = userName;
    }

    public void setSubjectIds(final List<Long> subjectIds) {
        this.subjectIds = subjectIds;
    }

    public void setAnswers(final XhyFormAnswer answers) {
        this.answers = answers;
    }

    public void setTypeName(final String typeName) {
        this.typeName = typeName;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    /**
     * 会员id
     */
    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    /**
     * 会员身份
     */
    public void setIdentityDtoList(final List<UserIdentityDto> identityDtoList) {
        this.identityDtoList = identityDtoList;
    }

    public void setFieldAnswers(final Map<Long, List<FormAnswerItem>> fieldAnswers) {
        this.fieldAnswers = fieldAnswers;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpMemberFollowUp)) return false;
        final ZpMemberFollowUp other = (ZpMemberFollowUp) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$adminId = this.getAdminId();
        final Object other$adminId = other.getAdminId();
        if (this$adminId == null ? other$adminId != null : !this$adminId.equals(other$adminId)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$typeId = this.getTypeId();
        final Object other$typeId = other.getTypeId();
        if (this$typeId == null ? other$typeId != null : !this$typeId.equals(other$typeId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$note = this.getNote();
        final Object other$note = other.getNote();
        if (this$note == null ? other$note != null : !this$note.equals(other$note)) return false;
        final Object this$publishTime = this.getPublishTime();
        final Object other$publishTime = other.getPublishTime();
        if (this$publishTime == null ? other$publishTime != null : !this$publishTime.equals(other$publishTime)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$adminName = this.getAdminName();
        final Object other$adminName = other.getAdminName();
        if (this$adminName == null ? other$adminName != null : !this$adminName.equals(other$adminName)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$userName = this.getUserName();
        final Object other$userName = other.getUserName();
        if (this$userName == null ? other$userName != null : !this$userName.equals(other$userName)) return false;
        final Object this$subjectIds = this.getSubjectIds();
        final Object other$subjectIds = other.getSubjectIds();
        if (this$subjectIds == null ? other$subjectIds != null : !this$subjectIds.equals(other$subjectIds)) return false;
        final Object this$answers = this.getAnswers();
        final Object other$answers = other.getAnswers();
        if (this$answers == null ? other$answers != null : !this$answers.equals(other$answers)) return false;
        final Object this$typeName = this.getTypeName();
        final Object other$typeName = other.getTypeName();
        if (this$typeName == null ? other$typeName != null : !this$typeName.equals(other$typeName)) return false;
        final Object this$identityDtoList = this.getIdentityDtoList();
        final Object other$identityDtoList = other.getIdentityDtoList();
        if (this$identityDtoList == null ? other$identityDtoList != null : !this$identityDtoList.equals(other$identityDtoList)) return false;
        final Object this$fieldAnswers = this.getFieldAnswers();
        final Object other$fieldAnswers = other.getFieldAnswers();
        if (this$fieldAnswers == null ? other$fieldAnswers != null : !this$fieldAnswers.equals(other$fieldAnswers)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpMemberFollowUp;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $adminId = this.getAdminId();
        result = result * PRIME + ($adminId == null ? 43 : $adminId.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $typeId = this.getTypeId();
        result = result * PRIME + ($typeId == null ? 43 : $typeId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $note = this.getNote();
        result = result * PRIME + ($note == null ? 43 : $note.hashCode());
        final Object $publishTime = this.getPublishTime();
        result = result * PRIME + ($publishTime == null ? 43 : $publishTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $adminName = this.getAdminName();
        result = result * PRIME + ($adminName == null ? 43 : $adminName.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $userName = this.getUserName();
        result = result * PRIME + ($userName == null ? 43 : $userName.hashCode());
        final Object $subjectIds = this.getSubjectIds();
        result = result * PRIME + ($subjectIds == null ? 43 : $subjectIds.hashCode());
        final Object $answers = this.getAnswers();
        result = result * PRIME + ($answers == null ? 43 : $answers.hashCode());
        final Object $typeName = this.getTypeName();
        result = result * PRIME + ($typeName == null ? 43 : $typeName.hashCode());
        final Object $identityDtoList = this.getIdentityDtoList();
        result = result * PRIME + ($identityDtoList == null ? 43 : $identityDtoList.hashCode());
        final Object $fieldAnswers = this.getFieldAnswers();
        result = result * PRIME + ($fieldAnswers == null ? 43 : $fieldAnswers.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpMemberFollowUp(id=" + this.getId() + ", shId=" + this.getShId() + ", subjectId=" + this.getSubjectId() + ", adminId=" + this.getAdminId() + ", note=" + this.getNote() + ", type=" + this.getType() + ", typeId=" + this.getTypeId() + ", publishTime=" + this.getPublishTime() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", adminName=" + this.getAdminName() + ", companyName=" + this.getCompanyName() + ", userName=" + this.getUserName() + ", subjectIds=" + this.getSubjectIds() + ", answers=" + this.getAnswers() + ", typeName=" + this.getTypeName() + ", formId=" + this.getFormId() + ", memberId=" + this.getMemberId() + ", identityDtoList=" + this.getIdentityDtoList() + ", fieldAnswers=" + this.getFieldAnswers() + ")";
    }
}
