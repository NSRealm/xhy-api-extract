package com.shy.common.dto;

import com.shy.common.annotation.Ignore;
import com.shy.common.bo.FormPageBo;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author lxl
 * @Description 表单-专家默认字段映射对象
 * @createTime 2024年06月21日 14:07:00
 */
public class ExpertFormInfo implements TenantShIdBody {
    private Integer shId;
    private Long expertId;
    private Long userId;
    private String expertNo;
    @NotNull
    private List<FormPageBo> formPages;
    /**
     * 专家类型对应的人员类型id（{@code xhy_actor_type.id}）；0 = 默认专家类型。
     * <p>
     * 秘书处手工添加/编辑专家时**必须显式指定**（可为 0，但不能为空）；审核入库时由申请记录带入。
     */
    private Long actorTypeId;
    /**
     * 按专家类型分组的页签，供需要"按类型分 tab"的一端使用（小程序 / 秘书处工作台）。
     * <p>
     * 一个专家属于多个类型时，{@code formPages} 仍然只放第一套（保持老端 —— 会员管理系统等 —— 的渲染结构不变），
     * 完整的分组放这里；只属于一个类型时两者内容相同、前端不显示 tab。
     */
    private List<ExpertTypePages> expertTypePages;


    public static class ExpertTypePages {
        /**
         * 人员类型id（{@code xhy_actor_type.id}）
         */
        private Long actorTypeId;
        /**
         * 展示名：优先用专家类型配置的名称，没配时用人员类型自己的名称
         */
        private String typeName;
        private List<FormPageBo> formPages;

        public ExpertTypePages() {
        }

        public Long getActorTypeId() {
            return this.actorTypeId;
        }

        public String getTypeName() {
            return this.typeName;
        }

        public List<FormPageBo> getFormPages() {
            return this.formPages;
        }

        public void setActorTypeId(final Long actorTypeId) {
            this.actorTypeId = actorTypeId;
        }

        public void setTypeName(final String typeName) {
            this.typeName = typeName;
        }

        public void setFormPages(final List<FormPageBo> formPages) {
            this.formPages = formPages;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof ExpertFormInfo.ExpertTypePages)) return false;
            final ExpertFormInfo.ExpertTypePages other = (ExpertFormInfo.ExpertTypePages) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$actorTypeId = this.getActorTypeId();
            final Object other$actorTypeId = other.getActorTypeId();
            if (this$actorTypeId == null ? other$actorTypeId != null : !this$actorTypeId.equals(other$actorTypeId)) return false;
            final Object this$typeName = this.getTypeName();
            final Object other$typeName = other.getTypeName();
            if (this$typeName == null ? other$typeName != null : !this$typeName.equals(other$typeName)) return false;
            final Object this$formPages = this.getFormPages();
            final Object other$formPages = other.getFormPages();
            if (this$formPages == null ? other$formPages != null : !this$formPages.equals(other$formPages)) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof ExpertFormInfo.ExpertTypePages;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $actorTypeId = this.getActorTypeId();
            result = result * PRIME + ($actorTypeId == null ? 43 : $actorTypeId.hashCode());
            final Object $typeName = this.getTypeName();
            result = result * PRIME + ($typeName == null ? 43 : $typeName.hashCode());
            final Object $formPages = this.getFormPages();
            result = result * PRIME + ($formPages == null ? 43 : $formPages.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "ExpertFormInfo.ExpertTypePages(actorTypeId=" + this.getActorTypeId() + ", typeName=" + this.getTypeName() + ", formPages=" + this.getFormPages() + ")";
        }
    }

    public ExpertFormInfo() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getExpertId() {
        return this.expertId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public String getExpertNo() {
        return this.expertNo;
    }

    public List<FormPageBo> getFormPages() {
        return this.formPages;
    }

    /**
     * 专家类型对应的人员类型id（{@code xhy_actor_type.id}）；0 = 默认专家类型。
     * <p>
     * 秘书处手工添加/编辑专家时**必须显式指定**（可为 0，但不能为空）；审核入库时由申请记录带入。
     */
    public Long getActorTypeId() {
        return this.actorTypeId;
    }

    /**
     * 按专家类型分组的页签，供需要"按类型分 tab"的一端使用（小程序 / 秘书处工作台）。
     * <p>
     * 一个专家属于多个类型时，{@code formPages} 仍然只放第一套（保持老端 —— 会员管理系统等 —— 的渲染结构不变），
     * 完整的分组放这里；只属于一个类型时两者内容相同、前端不显示 tab。
     */
    public List<ExpertTypePages> getExpertTypePages() {
        return this.expertTypePages;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setExpertId(final Long expertId) {
        this.expertId = expertId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setExpertNo(final String expertNo) {
        this.expertNo = expertNo;
    }

    public void setFormPages(final List<FormPageBo> formPages) {
        this.formPages = formPages;
    }

    /**
     * 专家类型对应的人员类型id（{@code xhy_actor_type.id}）；0 = 默认专家类型。
     * <p>
     * 秘书处手工添加/编辑专家时**必须显式指定**（可为 0，但不能为空）；审核入库时由申请记录带入。
     */
    public void setActorTypeId(final Long actorTypeId) {
        this.actorTypeId = actorTypeId;
    }

    /**
     * 按专家类型分组的页签，供需要"按类型分 tab"的一端使用（小程序 / 秘书处工作台）。
     * <p>
     * 一个专家属于多个类型时，{@code formPages} 仍然只放第一套（保持老端 —— 会员管理系统等 —— 的渲染结构不变），
     * 完整的分组放这里；只属于一个类型时两者内容相同、前端不显示 tab。
     */
    public void setExpertTypePages(final List<ExpertTypePages> expertTypePages) {
        this.expertTypePages = expertTypePages;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ExpertFormInfo)) return false;
        final ExpertFormInfo other = (ExpertFormInfo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$expertId = this.getExpertId();
        final Object other$expertId = other.getExpertId();
        if (this$expertId == null ? other$expertId != null : !this$expertId.equals(other$expertId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$actorTypeId = this.getActorTypeId();
        final Object other$actorTypeId = other.getActorTypeId();
        if (this$actorTypeId == null ? other$actorTypeId != null : !this$actorTypeId.equals(other$actorTypeId)) return false;
        final Object this$expertNo = this.getExpertNo();
        final Object other$expertNo = other.getExpertNo();
        if (this$expertNo == null ? other$expertNo != null : !this$expertNo.equals(other$expertNo)) return false;
        final Object this$formPages = this.getFormPages();
        final Object other$formPages = other.getFormPages();
        if (this$formPages == null ? other$formPages != null : !this$formPages.equals(other$formPages)) return false;
        final Object this$expertTypePages = this.getExpertTypePages();
        final Object other$expertTypePages = other.getExpertTypePages();
        if (this$expertTypePages == null ? other$expertTypePages != null : !this$expertTypePages.equals(other$expertTypePages)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ExpertFormInfo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $expertId = this.getExpertId();
        result = result * PRIME + ($expertId == null ? 43 : $expertId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $actorTypeId = this.getActorTypeId();
        result = result * PRIME + ($actorTypeId == null ? 43 : $actorTypeId.hashCode());
        final Object $expertNo = this.getExpertNo();
        result = result * PRIME + ($expertNo == null ? 43 : $expertNo.hashCode());
        final Object $formPages = this.getFormPages();
        result = result * PRIME + ($formPages == null ? 43 : $formPages.hashCode());
        final Object $expertTypePages = this.getExpertTypePages();
        result = result * PRIME + ($expertTypePages == null ? 43 : $expertTypePages.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ExpertFormInfo(shId=" + this.getShId() + ", expertId=" + this.getExpertId() + ", userId=" + this.getUserId() + ", expertNo=" + this.getExpertNo() + ", formPages=" + this.getFormPages() + ", actorTypeId=" + this.getActorTypeId() + ", expertTypePages=" + this.getExpertTypePages() + ")";
    }
}
