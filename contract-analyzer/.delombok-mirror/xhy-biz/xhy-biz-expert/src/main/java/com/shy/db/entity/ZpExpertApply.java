package com.shy.db.entity;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.bo.ProcessUserInfoBo;
import com.shy.common.util.FormAnswerUtils;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.*;

@Table(name = "`zp_expert_apply`")
public class ZpExpertApply extends ProcessUserInfoBo implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "`sh_id`")
    @NotNull(message = "shId can\'t be null!")
    private Integer shId;
    @Column(name = "`expert_id`")
    private Long expertId;
    /**
     * 提交申请时选择的专家类型对应的人员类型id（xhy_actor_type.id）；0/空=默认专家类型
     */
    @Column(name = "`actor_type_id`")
    private Long actorTypeId;
    /**
     * 专家类型名称：列表/详情展示用，不落库
     */
    @Transient
    private String actorTypeName;
    @Column(name = "`process_id`")
    private Long processId;
    /**
     * 答案在mongodb对应的ID
     */
    @Column(name = "`answer_id`")
    private Long answerId;
    @Column(name = "`username`")
    private String username;
    @Column(name = "`mobile`")
    @NotBlank(message = "请填写手机号码!")
    private String mobile;
    /**
     * 学历
     */
    @Column(name = "`education`")
    private String education;
    /**
     * 籍贯行政编码
     */
    @Column(name = "`native_code`")
    private String nativeCode;
    /**
     * 从事专业
     */
    @Column(name = "`special_work`")
    private String specialWork;
    /**
     * 工作单位
     */
    @Column(name = "`company_name`")
    private String companyName;
    @Column(name = "`apply_user`")
    private Long applyUser;
    /**
     * 申请状态：-1 草稿 0 待审核  1 审核通过 2 不通过 3 已忽略
     */
    @Column(name = "`apply_status`")
    private Integer applyStatus;
    /**
     * 驳回原因
     */
    @Column(name = "`reject_remark`")
    private String rejectRemark;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Transient
    private Long mcId;
    @Transient
    private String tagName;
    /**
     */
    @Transient
    private List<FormPageBo> formPages;
    private static final long serialVersionUID = 1L;

    public ZpExpertApply() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getExpertId() {
        return this.expertId;
    }

    /**
     * 提交申请时选择的专家类型对应的人员类型id（xhy_actor_type.id）；0/空=默认专家类型
     */
    public Long getActorTypeId() {
        return this.actorTypeId;
    }

    /**
     * 专家类型名称：列表/详情展示用，不落库
     */
    public String getActorTypeName() {
        return this.actorTypeName;
    }

    public Long getProcessId() {
        return this.processId;
    }

    /**
     * 答案在mongodb对应的ID
     */
    public Long getAnswerId() {
        return this.answerId;
    }

    public String getUsername() {
        return this.username;
    }

    public String getMobile() {
        return this.mobile;
    }

    /**
     * 学历
     */
    public String getEducation() {
        return this.education;
    }

    /**
     * 籍贯行政编码
     */
    public String getNativeCode() {
        return this.nativeCode;
    }

    /**
     * 从事专业
     */
    public String getSpecialWork() {
        return this.specialWork;
    }

    /**
     * 工作单位
     */
    public String getCompanyName() {
        return this.companyName;
    }

    public Long getApplyUser() {
        return this.applyUser;
    }

    /**
     * 申请状态：-1 草稿 0 待审核  1 审核通过 2 不通过 3 已忽略
     */
    public Integer getApplyStatus() {
        return this.applyStatus;
    }

    /**
     * 驳回原因
     */
    public String getRejectRemark() {
        return this.rejectRemark;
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

    public Long getMcId() {
        return this.mcId;
    }

    public String getTagName() {
        return this.tagName;
    }

    /**
     */
    public List<FormPageBo> getFormPages() {
        return this.formPages;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setExpertId(final Long expertId) {
        this.expertId = expertId;
    }

    /**
     * 提交申请时选择的专家类型对应的人员类型id（xhy_actor_type.id）；0/空=默认专家类型
     */
    public void setActorTypeId(final Long actorTypeId) {
        this.actorTypeId = actorTypeId;
    }

    /**
     * 专家类型名称：列表/详情展示用，不落库
     */
    public void setActorTypeName(final String actorTypeName) {
        this.actorTypeName = actorTypeName;
    }

    public void setProcessId(final Long processId) {
        this.processId = processId;
    }

    /**
     * 答案在mongodb对应的ID
     */
    public void setAnswerId(final Long answerId) {
        this.answerId = answerId;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    /**
     * 学历
     */
    public void setEducation(final String education) {
        this.education = education;
    }

    /**
     * 籍贯行政编码
     */
    public void setNativeCode(final String nativeCode) {
        this.nativeCode = nativeCode;
    }

    /**
     * 从事专业
     */
    public void setSpecialWork(final String specialWork) {
        this.specialWork = specialWork;
    }

    /**
     * 工作单位
     */
    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setApplyUser(final Long applyUser) {
        this.applyUser = applyUser;
    }

    /**
     * 申请状态：-1 草稿 0 待审核  1 审核通过 2 不通过 3 已忽略
     */
    public void setApplyStatus(final Integer applyStatus) {
        this.applyStatus = applyStatus;
    }

    /**
     * 驳回原因
     */
    public void setRejectRemark(final String rejectRemark) {
        this.rejectRemark = rejectRemark;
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

    public void setMcId(final Long mcId) {
        this.mcId = mcId;
    }

    public void setTagName(final String tagName) {
        this.tagName = tagName;
    }

    /**
     */
    public void setFormPages(final List<FormPageBo> formPages) {
        this.formPages = formPages;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpExpertApply)) return false;
        final ZpExpertApply other = (ZpExpertApply) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$expertId = this.getExpertId();
        final Object other$expertId = other.getExpertId();
        if (this$expertId == null ? other$expertId != null : !this$expertId.equals(other$expertId)) return false;
        final Object this$actorTypeId = this.getActorTypeId();
        final Object other$actorTypeId = other.getActorTypeId();
        if (this$actorTypeId == null ? other$actorTypeId != null : !this$actorTypeId.equals(other$actorTypeId)) return false;
        final Object this$processId = this.getProcessId();
        final Object other$processId = other.getProcessId();
        if (this$processId == null ? other$processId != null : !this$processId.equals(other$processId)) return false;
        final Object this$answerId = this.getAnswerId();
        final Object other$answerId = other.getAnswerId();
        if (this$answerId == null ? other$answerId != null : !this$answerId.equals(other$answerId)) return false;
        final Object this$applyUser = this.getApplyUser();
        final Object other$applyUser = other.getApplyUser();
        if (this$applyUser == null ? other$applyUser != null : !this$applyUser.equals(other$applyUser)) return false;
        final Object this$applyStatus = this.getApplyStatus();
        final Object other$applyStatus = other.getApplyStatus();
        if (this$applyStatus == null ? other$applyStatus != null : !this$applyStatus.equals(other$applyStatus)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$mcId = this.getMcId();
        final Object other$mcId = other.getMcId();
        if (this$mcId == null ? other$mcId != null : !this$mcId.equals(other$mcId)) return false;
        final Object this$actorTypeName = this.getActorTypeName();
        final Object other$actorTypeName = other.getActorTypeName();
        if (this$actorTypeName == null ? other$actorTypeName != null : !this$actorTypeName.equals(other$actorTypeName)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$education = this.getEducation();
        final Object other$education = other.getEducation();
        if (this$education == null ? other$education != null : !this$education.equals(other$education)) return false;
        final Object this$nativeCode = this.getNativeCode();
        final Object other$nativeCode = other.getNativeCode();
        if (this$nativeCode == null ? other$nativeCode != null : !this$nativeCode.equals(other$nativeCode)) return false;
        final Object this$specialWork = this.getSpecialWork();
        final Object other$specialWork = other.getSpecialWork();
        if (this$specialWork == null ? other$specialWork != null : !this$specialWork.equals(other$specialWork)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$rejectRemark = this.getRejectRemark();
        final Object other$rejectRemark = other.getRejectRemark();
        if (this$rejectRemark == null ? other$rejectRemark != null : !this$rejectRemark.equals(other$rejectRemark)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$tagName = this.getTagName();
        final Object other$tagName = other.getTagName();
        if (this$tagName == null ? other$tagName != null : !this$tagName.equals(other$tagName)) return false;
        final Object this$formPages = this.getFormPages();
        final Object other$formPages = other.getFormPages();
        if (this$formPages == null ? other$formPages != null : !this$formPages.equals(other$formPages)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpExpertApply;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $expertId = this.getExpertId();
        result = result * PRIME + ($expertId == null ? 43 : $expertId.hashCode());
        final Object $actorTypeId = this.getActorTypeId();
        result = result * PRIME + ($actorTypeId == null ? 43 : $actorTypeId.hashCode());
        final Object $processId = this.getProcessId();
        result = result * PRIME + ($processId == null ? 43 : $processId.hashCode());
        final Object $answerId = this.getAnswerId();
        result = result * PRIME + ($answerId == null ? 43 : $answerId.hashCode());
        final Object $applyUser = this.getApplyUser();
        result = result * PRIME + ($applyUser == null ? 43 : $applyUser.hashCode());
        final Object $applyStatus = this.getApplyStatus();
        result = result * PRIME + ($applyStatus == null ? 43 : $applyStatus.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $mcId = this.getMcId();
        result = result * PRIME + ($mcId == null ? 43 : $mcId.hashCode());
        final Object $actorTypeName = this.getActorTypeName();
        result = result * PRIME + ($actorTypeName == null ? 43 : $actorTypeName.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $education = this.getEducation();
        result = result * PRIME + ($education == null ? 43 : $education.hashCode());
        final Object $nativeCode = this.getNativeCode();
        result = result * PRIME + ($nativeCode == null ? 43 : $nativeCode.hashCode());
        final Object $specialWork = this.getSpecialWork();
        result = result * PRIME + ($specialWork == null ? 43 : $specialWork.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $rejectRemark = this.getRejectRemark();
        result = result * PRIME + ($rejectRemark == null ? 43 : $rejectRemark.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $tagName = this.getTagName();
        result = result * PRIME + ($tagName == null ? 43 : $tagName.hashCode());
        final Object $formPages = this.getFormPages();
        result = result * PRIME + ($formPages == null ? 43 : $formPages.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpExpertApply(id=" + this.getId() + ", shId=" + this.getShId() + ", expertId=" + this.getExpertId() + ", actorTypeId=" + this.getActorTypeId() + ", actorTypeName=" + this.getActorTypeName() + ", processId=" + this.getProcessId() + ", answerId=" + this.getAnswerId() + ", username=" + this.getUsername() + ", mobile=" + this.getMobile() + ", education=" + this.getEducation() + ", nativeCode=" + this.getNativeCode() + ", specialWork=" + this.getSpecialWork() + ", companyName=" + this.getCompanyName() + ", applyUser=" + this.getApplyUser() + ", applyStatus=" + this.getApplyStatus() + ", rejectRemark=" + this.getRejectRemark() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", mcId=" + this.getMcId() + ", tagName=" + this.getTagName() + ", formPages=" + this.getFormPages() + ")";
    }
}
