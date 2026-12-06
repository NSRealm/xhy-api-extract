package com.shy.common.vo;

import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormAnswerItemWithRecordId;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.itfc.ListColumnItem;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @date 2022/1/25
 * @desc
 */
public class ExpertSimpleInfo implements ListColumnItem {
    private Long userId;
    private Long id;
    private String username;
    private String mobile;
    private String education;
    private LocalDate birthday;
    private String companyName;
    private String companyJob;
    private String specialStudy;
    private String specialWork;
    private String positionalTitles;
    private String qualification;
    private String idPhoto;
    private String ownAvatar;
    private Date declareTime;
    private Integer sortOrder;
    private Integer level;
    private Integer age;
    private String tagNames;
    private Map<Long, List<FormAnswerItem>> fieldAnswers;
    /**
     * 该专家所属的专家类型（按"主体↔类型"归属得出，可能多个）。
     * 专家库按类型分 tab 时列表要能看出"这个人是什么类型"，tab 本身由类型配置给出。
     */
    private List<ExpertTypeItem> expertTypes;


    public static class ExpertTypeItem {
        /**
         * 专家类型对应的人员类型id（{@code xhy_actor_type.id}）
         */
        private Long actorTypeId;
        /**
         * 展示名：优先专家类型配置的名称，没配时是人员类型自己的名称
         */
        private String typeName;

        public ExpertTypeItem() {
        }

        /**
         * 专家类型对应的人员类型id（{@code xhy_actor_type.id}）
         */
        public Long getActorTypeId() {
            return this.actorTypeId;
        }

        /**
         * 展示名：优先专家类型配置的名称，没配时是人员类型自己的名称
         */
        public String getTypeName() {
            return this.typeName;
        }

        /**
         * 专家类型对应的人员类型id（{@code xhy_actor_type.id}）
         */
        public void setActorTypeId(final Long actorTypeId) {
            this.actorTypeId = actorTypeId;
        }

        /**
         * 展示名：优先专家类型配置的名称，没配时是人员类型自己的名称
         */
        public void setTypeName(final String typeName) {
            this.typeName = typeName;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof ExpertSimpleInfo.ExpertTypeItem)) return false;
            final ExpertSimpleInfo.ExpertTypeItem other = (ExpertSimpleInfo.ExpertTypeItem) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$actorTypeId = this.getActorTypeId();
            final Object other$actorTypeId = other.getActorTypeId();
            if (this$actorTypeId == null ? other$actorTypeId != null : !this$actorTypeId.equals(other$actorTypeId)) return false;
            final Object this$typeName = this.getTypeName();
            final Object other$typeName = other.getTypeName();
            if (this$typeName == null ? other$typeName != null : !this$typeName.equals(other$typeName)) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof ExpertSimpleInfo.ExpertTypeItem;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $actorTypeId = this.getActorTypeId();
            result = result * PRIME + ($actorTypeId == null ? 43 : $actorTypeId.hashCode());
            final Object $typeName = this.getTypeName();
            result = result * PRIME + ($typeName == null ? 43 : $typeName.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "ExpertSimpleInfo.ExpertTypeItem(actorTypeId=" + this.getActorTypeId() + ", typeName=" + this.getTypeName() + ")";
        }
    }

    @Override
    public Boolean hasRefSubjectFields() {
        return true;
    }

    @Override
    public SubjectEnum formSubject() {
        return SubjectEnum.PERSON_FIELD_FORM;
    }

    @Override
    public Long getSubjectId() {
        return userId;
    }

    public ExpertSimpleInfo() {
    }

    public Long getUserId() {
        return this.userId;
    }

    public Long getId() {
        return this.id;
    }

    public String getUsername() {
        return this.username;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getEducation() {
        return this.education;
    }

    public LocalDate getBirthday() {
        return this.birthday;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getCompanyJob() {
        return this.companyJob;
    }

    public String getSpecialStudy() {
        return this.specialStudy;
    }

    public String getSpecialWork() {
        return this.specialWork;
    }

    public String getPositionalTitles() {
        return this.positionalTitles;
    }

    public String getQualification() {
        return this.qualification;
    }

    public String getIdPhoto() {
        return this.idPhoto;
    }

    public String getOwnAvatar() {
        return this.ownAvatar;
    }

    public Date getDeclareTime() {
        return this.declareTime;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public Integer getLevel() {
        return this.level;
    }

    public Integer getAge() {
        return this.age;
    }

    public String getTagNames() {
        return this.tagNames;
    }

    public Map<Long, List<FormAnswerItem>> getFieldAnswers() {
        return this.fieldAnswers;
    }

    /**
     * 该专家所属的专家类型（按"主体↔类型"归属得出，可能多个）。
     * 专家库按类型分 tab 时列表要能看出"这个人是什么类型"，tab 本身由类型配置给出。
     */
    public List<ExpertTypeItem> getExpertTypes() {
        return this.expertTypes;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setEducation(final String education) {
        this.education = education;
    }

    public void setBirthday(final LocalDate birthday) {
        this.birthday = birthday;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setSpecialStudy(final String specialStudy) {
        this.specialStudy = specialStudy;
    }

    public void setSpecialWork(final String specialWork) {
        this.specialWork = specialWork;
    }

    public void setPositionalTitles(final String positionalTitles) {
        this.positionalTitles = positionalTitles;
    }

    public void setQualification(final String qualification) {
        this.qualification = qualification;
    }

    public void setIdPhoto(final String idPhoto) {
        this.idPhoto = idPhoto;
    }

    public void setOwnAvatar(final String ownAvatar) {
        this.ownAvatar = ownAvatar;
    }

    public void setDeclareTime(final Date declareTime) {
        this.declareTime = declareTime;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setLevel(final Integer level) {
        this.level = level;
    }

    public void setAge(final Integer age) {
        this.age = age;
    }

    public void setTagNames(final String tagNames) {
        this.tagNames = tagNames;
    }

    public void setFieldAnswers(final Map<Long, List<FormAnswerItem>> fieldAnswers) {
        this.fieldAnswers = fieldAnswers;
    }

    /**
     * 该专家所属的专家类型（按"主体↔类型"归属得出，可能多个）。
     * 专家库按类型分 tab 时列表要能看出"这个人是什么类型"，tab 本身由类型配置给出。
     */
    public void setExpertTypes(final List<ExpertTypeItem> expertTypes) {
        this.expertTypes = expertTypes;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ExpertSimpleInfo)) return false;
        final ExpertSimpleInfo other = (ExpertSimpleInfo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$level = this.getLevel();
        final Object other$level = other.getLevel();
        if (this$level == null ? other$level != null : !this$level.equals(other$level)) return false;
        final Object this$age = this.getAge();
        final Object other$age = other.getAge();
        if (this$age == null ? other$age != null : !this$age.equals(other$age)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$education = this.getEducation();
        final Object other$education = other.getEducation();
        if (this$education == null ? other$education != null : !this$education.equals(other$education)) return false;
        final Object this$birthday = this.getBirthday();
        final Object other$birthday = other.getBirthday();
        if (this$birthday == null ? other$birthday != null : !this$birthday.equals(other$birthday)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$specialStudy = this.getSpecialStudy();
        final Object other$specialStudy = other.getSpecialStudy();
        if (this$specialStudy == null ? other$specialStudy != null : !this$specialStudy.equals(other$specialStudy)) return false;
        final Object this$specialWork = this.getSpecialWork();
        final Object other$specialWork = other.getSpecialWork();
        if (this$specialWork == null ? other$specialWork != null : !this$specialWork.equals(other$specialWork)) return false;
        final Object this$positionalTitles = this.getPositionalTitles();
        final Object other$positionalTitles = other.getPositionalTitles();
        if (this$positionalTitles == null ? other$positionalTitles != null : !this$positionalTitles.equals(other$positionalTitles)) return false;
        final Object this$qualification = this.getQualification();
        final Object other$qualification = other.getQualification();
        if (this$qualification == null ? other$qualification != null : !this$qualification.equals(other$qualification)) return false;
        final Object this$idPhoto = this.getIdPhoto();
        final Object other$idPhoto = other.getIdPhoto();
        if (this$idPhoto == null ? other$idPhoto != null : !this$idPhoto.equals(other$idPhoto)) return false;
        final Object this$ownAvatar = this.getOwnAvatar();
        final Object other$ownAvatar = other.getOwnAvatar();
        if (this$ownAvatar == null ? other$ownAvatar != null : !this$ownAvatar.equals(other$ownAvatar)) return false;
        final Object this$declareTime = this.getDeclareTime();
        final Object other$declareTime = other.getDeclareTime();
        if (this$declareTime == null ? other$declareTime != null : !this$declareTime.equals(other$declareTime)) return false;
        final Object this$tagNames = this.getTagNames();
        final Object other$tagNames = other.getTagNames();
        if (this$tagNames == null ? other$tagNames != null : !this$tagNames.equals(other$tagNames)) return false;
        final Object this$fieldAnswers = this.getFieldAnswers();
        final Object other$fieldAnswers = other.getFieldAnswers();
        if (this$fieldAnswers == null ? other$fieldAnswers != null : !this$fieldAnswers.equals(other$fieldAnswers)) return false;
        final Object this$expertTypes = this.getExpertTypes();
        final Object other$expertTypes = other.getExpertTypes();
        if (this$expertTypes == null ? other$expertTypes != null : !this$expertTypes.equals(other$expertTypes)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ExpertSimpleInfo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $level = this.getLevel();
        result = result * PRIME + ($level == null ? 43 : $level.hashCode());
        final Object $age = this.getAge();
        result = result * PRIME + ($age == null ? 43 : $age.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $education = this.getEducation();
        result = result * PRIME + ($education == null ? 43 : $education.hashCode());
        final Object $birthday = this.getBirthday();
        result = result * PRIME + ($birthday == null ? 43 : $birthday.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $specialStudy = this.getSpecialStudy();
        result = result * PRIME + ($specialStudy == null ? 43 : $specialStudy.hashCode());
        final Object $specialWork = this.getSpecialWork();
        result = result * PRIME + ($specialWork == null ? 43 : $specialWork.hashCode());
        final Object $positionalTitles = this.getPositionalTitles();
        result = result * PRIME + ($positionalTitles == null ? 43 : $positionalTitles.hashCode());
        final Object $qualification = this.getQualification();
        result = result * PRIME + ($qualification == null ? 43 : $qualification.hashCode());
        final Object $idPhoto = this.getIdPhoto();
        result = result * PRIME + ($idPhoto == null ? 43 : $idPhoto.hashCode());
        final Object $ownAvatar = this.getOwnAvatar();
        result = result * PRIME + ($ownAvatar == null ? 43 : $ownAvatar.hashCode());
        final Object $declareTime = this.getDeclareTime();
        result = result * PRIME + ($declareTime == null ? 43 : $declareTime.hashCode());
        final Object $tagNames = this.getTagNames();
        result = result * PRIME + ($tagNames == null ? 43 : $tagNames.hashCode());
        final Object $fieldAnswers = this.getFieldAnswers();
        result = result * PRIME + ($fieldAnswers == null ? 43 : $fieldAnswers.hashCode());
        final Object $expertTypes = this.getExpertTypes();
        result = result * PRIME + ($expertTypes == null ? 43 : $expertTypes.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ExpertSimpleInfo(userId=" + this.getUserId() + ", id=" + this.getId() + ", username=" + this.getUsername() + ", mobile=" + this.getMobile() + ", education=" + this.getEducation() + ", birthday=" + this.getBirthday() + ", companyName=" + this.getCompanyName() + ", companyJob=" + this.getCompanyJob() + ", specialStudy=" + this.getSpecialStudy() + ", specialWork=" + this.getSpecialWork() + ", positionalTitles=" + this.getPositionalTitles() + ", qualification=" + this.getQualification() + ", idPhoto=" + this.getIdPhoto() + ", ownAvatar=" + this.getOwnAvatar() + ", declareTime=" + this.getDeclareTime() + ", sortOrder=" + this.getSortOrder() + ", level=" + this.getLevel() + ", age=" + this.getAge() + ", tagNames=" + this.getTagNames() + ", fieldAnswers=" + this.getFieldAnswers() + ", expertTypes=" + this.getExpertTypes() + ")";
    }
}
