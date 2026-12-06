package com.shy.common.dto;

import com.shy.common.dto.bizForm.ExpertFormDto;
import com.shy.common.dto.bizForm.UserFormDto;
import javax.validation.constraints.NotNull;

/**
 * @author lxl
 * @Description 专家详情
 * @createTime 2024年06月21日 14:42:00
 */
public class UserExpertDto {
    @NotNull(message = "shId不能为空")
    private Integer shId;
    @NotNull(message = "user不能为空")
    private UserFormDto user;
    @NotNull(message = "expert不能为空")
    private ExpertFormDto expert;
    /**
     * 专家的类型：导入表里填的专家类型所关联的人员类型 id（xhy_actor_type.id）；
     * 0 = 默认专家类型，不建主体↔类型归属
     */
    private Long actorTypeId;

    public UserExpertDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public UserFormDto getUser() {
        return this.user;
    }

    public ExpertFormDto getExpert() {
        return this.expert;
    }

    /**
     * 专家的类型：导入表里填的专家类型所关联的人员类型 id（xhy_actor_type.id）；
     * 0 = 默认专家类型，不建主体↔类型归属
     */
    public Long getActorTypeId() {
        return this.actorTypeId;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setUser(final UserFormDto user) {
        this.user = user;
    }

    public void setExpert(final ExpertFormDto expert) {
        this.expert = expert;
    }

    /**
     * 专家的类型：导入表里填的专家类型所关联的人员类型 id（xhy_actor_type.id）；
     * 0 = 默认专家类型，不建主体↔类型归属
     */
    public void setActorTypeId(final Long actorTypeId) {
        this.actorTypeId = actorTypeId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof UserExpertDto)) return false;
        final UserExpertDto other = (UserExpertDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$actorTypeId = this.getActorTypeId();
        final Object other$actorTypeId = other.getActorTypeId();
        if (this$actorTypeId == null ? other$actorTypeId != null : !this$actorTypeId.equals(other$actorTypeId)) return false;
        final Object this$user = this.getUser();
        final Object other$user = other.getUser();
        if (this$user == null ? other$user != null : !this$user.equals(other$user)) return false;
        final Object this$expert = this.getExpert();
        final Object other$expert = other.getExpert();
        if (this$expert == null ? other$expert != null : !this$expert.equals(other$expert)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof UserExpertDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $actorTypeId = this.getActorTypeId();
        result = result * PRIME + ($actorTypeId == null ? 43 : $actorTypeId.hashCode());
        final Object $user = this.getUser();
        result = result * PRIME + ($user == null ? 43 : $user.hashCode());
        final Object $expert = this.getExpert();
        result = result * PRIME + ($expert == null ? 43 : $expert.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "UserExpertDto(shId=" + this.getShId() + ", user=" + this.getUser() + ", expert=" + this.getExpert() + ", actorTypeId=" + this.getActorTypeId() + ")";
    }
}
