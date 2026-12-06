package com.shy.db.dto;

import com.shy.common.dto.TenantShIdBody;
import com.shy.common.util.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 「类型自身」的请求体（新建 / 改名）—— 主体域 {@code xhy-biz-actor}。
 * <p>
 * 与 {@code PractitionerTypeConfigDto}（从业配置：开关登记 / 证书 / 管理机构 / 评价）分开，
 * 因为它们是两个域：类型只落在 {@code xhy_actor_type}，从业配置只落在
 * {@code xhy_practitioner_type_config}。
 * <p>
 * 为什么叫 Basic 而不是 ActorTypeDto：从业侧那份 DTO 的历史类名就是
 * {@code com.shy.db.dto.ActorTypeDto}，两个模块的类同包同名会在 classpath 上撞车（谁先被加载用谁），
 * 所以本类用 {@code ActorTypeBasicDto}。
 */
public class ActorTypeBasicDto implements Serializable, TenantShIdBody {
    /**
     * 类型 id：改名时必传；新建时留空（服务端用 SequenceUtils.getLongSequence() 生成）
     */
    @NotNull(groups = Valid.Update.class, message = "id can\'t be null!")
    private Long id;
    private Integer shId;
    /**
     * 类型名称（同协会 + 同主体类型内不允许重名）
     */
    @NotBlank(groups = Valid.Create.class, message = "typeName can\'t be null!")
    private String typeName;
    /**
     * 主体类型：1 人员 2 单位。**创建后不可改**（改它等于换一种主体，配套表单与已有归属都会错位）
     */
    @NotNull(message = "subjectType can\'t be null!")
    private Integer subjectType;
    private static final long serialVersionUID = 1L;

    public ActorTypeBasicDto() {
    }

    /**
     * 类型 id：改名时必传；新建时留空（服务端用 SequenceUtils.getLongSequence() 生成）
     */
    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 类型名称（同协会 + 同主体类型内不允许重名）
     */
    public String getTypeName() {
        return this.typeName;
    }

    /**
     * 主体类型：1 人员 2 单位。**创建后不可改**（改它等于换一种主体，配套表单与已有归属都会错位）
     */
    public Integer getSubjectType() {
        return this.subjectType;
    }

    /**
     * 类型 id：改名时必传；新建时留空（服务端用 SequenceUtils.getLongSequence() 生成）
     */
    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 类型名称（同协会 + 同主体类型内不允许重名）
     */
    public void setTypeName(final String typeName) {
        this.typeName = typeName;
    }

    /**
     * 主体类型：1 人员 2 单位。**创建后不可改**（改它等于换一种主体，配套表单与已有归属都会错位）
     */
    public void setSubjectType(final Integer subjectType) {
        this.subjectType = subjectType;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActorTypeBasicDto)) return false;
        final ActorTypeBasicDto other = (ActorTypeBasicDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$subjectType = this.getSubjectType();
        final Object other$subjectType = other.getSubjectType();
        if (this$subjectType == null ? other$subjectType != null : !this$subjectType.equals(other$subjectType)) return false;
        final Object this$typeName = this.getTypeName();
        final Object other$typeName = other.getTypeName();
        if (this$typeName == null ? other$typeName != null : !this$typeName.equals(other$typeName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActorTypeBasicDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $subjectType = this.getSubjectType();
        result = result * PRIME + ($subjectType == null ? 43 : $subjectType.hashCode());
        final Object $typeName = this.getTypeName();
        result = result * PRIME + ($typeName == null ? 43 : $typeName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActorTypeBasicDto(id=" + this.getId() + ", shId=" + this.getShId() + ", typeName=" + this.getTypeName() + ", subjectType=" + this.getSubjectType() + ")";
    }
}
