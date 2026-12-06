package com.shy.db.vo;

import com.shy.common.enums.SubjectEnum;
import java.io.Serializable;
import java.util.Date;

/**
 * 组装后的类型（基础类型 + 从业配置）。
 * <p>
 * 服务层内部模型，字段是 {@code xhy_actor_type} 与 {@code xhy_practitioner_type_config} 两表拼出来的：
 * 「无配置行」的类型，配置相关字段（证书、管理机构、各表单 id、评价开关）全部为 null。
 * <p>
 * <b>这里故意不放 {@code registrationEnable}</b>：「要不要登记」拆表后由「有无未软删配置行」表达，
 * 那 13 处原来读该字段的后端逻辑必须逐个改判，而不是继续拿一个不代表真实状态的兼容字段凑合。
 * 保留这个"缺失字段"是有意的 —— 漏改的地方会**编译报错**，而不是静默走错分支。
 * 接口返回体需要的兼容字段在子类 {@link ActorTypeResp} 上。
 */
public class ActorTypeVo implements Serializable {
    /**
     * 基础类型 id（沿用原 xhy_practitioner_type.id）
     */
    private Long id;
    private Integer shId;
    /**
     * 类型名称
     */
    private String typeName;
    /**
     * 主体类型：1 人员 2 单位
     */
    private Integer subjectType;
    /**
     * 该类型自身的属人 / 属单位表单 id
     */
    private Long formId;
    /**
     * 登记 / 年审表单 id（无配置行时为 null）
     */
    private Long registrationFormId;
    /**
     * 评价表单 id（无配置行时为 null）
     */
    private Long evaluationFormId;
    /**
     * 评价基础分（无配置行时为 null）
     */
    private Integer basePoint;
    /**
     * 发证模板 id（无配置行时为 null）
     */
    private Integer certId;
    /**
     * 发证模板名称：组装时 left join zp_cert 取得（无配置行时为 null）
     */
    private String certName;
    /**
     * 管理机构 branchId：空 = 总会直管
     */
    private Integer manageBranchId;
    /**
     * 是否启用评价（无配置行时为 null，调用方应按"未启用"处理）
     */
    private Boolean evaluationEnable;
    /**
     * **当前是否要登记** —— 旧 {@code registration_enable} 的替代判据。
     * <p>
     * 取值 = 「配置行存在**且未软删**」。注意与 {@link #registrationFormId} 的区别：关掉登记的类型
     * 仍然有配置行、仍然带着 {@code registrationFormId}（软删行的列值都留着，用于展示与恢复），
     * 所以判断"要不要登记"**只能看这个字段**，不能看表单 id 是否存在。
     * <p>
     * 只读字段：由组装查询算出来，写路径不设置它（写入时用的是 {@code ActorTypeDto.registrationEnable}）。
     */
    private Boolean registrationActive;
    /**
     * 类型自身的创建时间（改从业配置不会动它）
     */
    private Date createTime;
    /**
     * 类型自身的更新时间
     */
    private Date updateTime;
    /**
     * 软删标记
     */
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    /**
     * 该类型自身表单对应的主体枚举：1 人员 → 从业人员表单（38）；2 单位 → 执业机构表单（39）。
     * <p>
     * 与 {@code XhyActorType.formSubject()} 同一口径，保留在这里是因为拆表后有调用方
     * 仍按旧实体的用法读它（{@code PractitionerDirectoryServiceImpl} 的字段搜索要用到 38/39 这个 code）。
     * 注意它**不等于** {@link #subjectType}：subjectType 是 1/2，这里返回的是表单主体枚举。
     */
    public SubjectEnum formSubject() {
        Integer subjectType = getSubjectType();
        return subjectType != null && subjectType == 1 ? SubjectEnum.PRACTITIONER_USER : SubjectEnum.PRACTITIONER_COMPANY;
    }

    public ActorTypeVo() {
    }

    /**
     * 基础类型 id（沿用原 xhy_practitioner_type.id）
     */
    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 类型名称
     */
    public String getTypeName() {
        return this.typeName;
    }

    /**
     * 主体类型：1 人员 2 单位
     */
    public Integer getSubjectType() {
        return this.subjectType;
    }

    /**
     * 该类型自身的属人 / 属单位表单 id
     */
    public Long getFormId() {
        return this.formId;
    }

    /**
     * 登记 / 年审表单 id（无配置行时为 null）
     */
    public Long getRegistrationFormId() {
        return this.registrationFormId;
    }

    /**
     * 评价表单 id（无配置行时为 null）
     */
    public Long getEvaluationFormId() {
        return this.evaluationFormId;
    }

    /**
     * 评价基础分（无配置行时为 null）
     */
    public Integer getBasePoint() {
        return this.basePoint;
    }

    /**
     * 发证模板 id（无配置行时为 null）
     */
    public Integer getCertId() {
        return this.certId;
    }

    /**
     * 发证模板名称：组装时 left join zp_cert 取得（无配置行时为 null）
     */
    public String getCertName() {
        return this.certName;
    }

    /**
     * 管理机构 branchId：空 = 总会直管
     */
    public Integer getManageBranchId() {
        return this.manageBranchId;
    }

    /**
     * 是否启用评价（无配置行时为 null，调用方应按"未启用"处理）
     */
    public Boolean getEvaluationEnable() {
        return this.evaluationEnable;
    }

    /**
     * **当前是否要登记** —— 旧 {@code registration_enable} 的替代判据。
     * <p>
     * 取值 = 「配置行存在**且未软删**」。注意与 {@link #registrationFormId} 的区别：关掉登记的类型
     * 仍然有配置行、仍然带着 {@code registrationFormId}（软删行的列值都留着，用于展示与恢复），
     * 所以判断"要不要登记"**只能看这个字段**，不能看表单 id 是否存在。
     * <p>
     * 只读字段：由组装查询算出来，写路径不设置它（写入时用的是 {@code ActorTypeDto.registrationEnable}）。
     */
    public Boolean getRegistrationActive() {
        return this.registrationActive;
    }

    /**
     * 类型自身的创建时间（改从业配置不会动它）
     */
    public Date getCreateTime() {
        return this.createTime;
    }

    /**
     * 类型自身的更新时间
     */
    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 软删标记
     */
    public Boolean getDeleted() {
        return this.deleted;
    }

    /**
     * 基础类型 id（沿用原 xhy_practitioner_type.id）
     */
    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 类型名称
     */
    public void setTypeName(final String typeName) {
        this.typeName = typeName;
    }

    /**
     * 主体类型：1 人员 2 单位
     */
    public void setSubjectType(final Integer subjectType) {
        this.subjectType = subjectType;
    }

    /**
     * 该类型自身的属人 / 属单位表单 id
     */
    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    /**
     * 登记 / 年审表单 id（无配置行时为 null）
     */
    public void setRegistrationFormId(final Long registrationFormId) {
        this.registrationFormId = registrationFormId;
    }

    /**
     * 评价表单 id（无配置行时为 null）
     */
    public void setEvaluationFormId(final Long evaluationFormId) {
        this.evaluationFormId = evaluationFormId;
    }

    /**
     * 评价基础分（无配置行时为 null）
     */
    public void setBasePoint(final Integer basePoint) {
        this.basePoint = basePoint;
    }

    /**
     * 发证模板 id（无配置行时为 null）
     */
    public void setCertId(final Integer certId) {
        this.certId = certId;
    }

    /**
     * 发证模板名称：组装时 left join zp_cert 取得（无配置行时为 null）
     */
    public void setCertName(final String certName) {
        this.certName = certName;
    }

    /**
     * 管理机构 branchId：空 = 总会直管
     */
    public void setManageBranchId(final Integer manageBranchId) {
        this.manageBranchId = manageBranchId;
    }

    /**
     * 是否启用评价（无配置行时为 null，调用方应按"未启用"处理）
     */
    public void setEvaluationEnable(final Boolean evaluationEnable) {
        this.evaluationEnable = evaluationEnable;
    }

    /**
     * **当前是否要登记** —— 旧 {@code registration_enable} 的替代判据。
     * <p>
     * 取值 = 「配置行存在**且未软删**」。注意与 {@link #registrationFormId} 的区别：关掉登记的类型
     * 仍然有配置行、仍然带着 {@code registrationFormId}（软删行的列值都留着，用于展示与恢复），
     * 所以判断"要不要登记"**只能看这个字段**，不能看表单 id 是否存在。
     * <p>
     * 只读字段：由组装查询算出来，写路径不设置它（写入时用的是 {@code ActorTypeDto.registrationEnable}）。
     */
    public void setRegistrationActive(final Boolean registrationActive) {
        this.registrationActive = registrationActive;
    }

    /**
     * 类型自身的创建时间（改从业配置不会动它）
     */
    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    /**
     * 类型自身的更新时间
     */
    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 软删标记
     */
    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActorTypeVo)) return false;
        final ActorTypeVo other = (ActorTypeVo) o;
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
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$registrationFormId = this.getRegistrationFormId();
        final Object other$registrationFormId = other.getRegistrationFormId();
        if (this$registrationFormId == null ? other$registrationFormId != null : !this$registrationFormId.equals(other$registrationFormId)) return false;
        final Object this$evaluationFormId = this.getEvaluationFormId();
        final Object other$evaluationFormId = other.getEvaluationFormId();
        if (this$evaluationFormId == null ? other$evaluationFormId != null : !this$evaluationFormId.equals(other$evaluationFormId)) return false;
        final Object this$basePoint = this.getBasePoint();
        final Object other$basePoint = other.getBasePoint();
        if (this$basePoint == null ? other$basePoint != null : !this$basePoint.equals(other$basePoint)) return false;
        final Object this$certId = this.getCertId();
        final Object other$certId = other.getCertId();
        if (this$certId == null ? other$certId != null : !this$certId.equals(other$certId)) return false;
        final Object this$manageBranchId = this.getManageBranchId();
        final Object other$manageBranchId = other.getManageBranchId();
        if (this$manageBranchId == null ? other$manageBranchId != null : !this$manageBranchId.equals(other$manageBranchId)) return false;
        final Object this$evaluationEnable = this.getEvaluationEnable();
        final Object other$evaluationEnable = other.getEvaluationEnable();
        if (this$evaluationEnable == null ? other$evaluationEnable != null : !this$evaluationEnable.equals(other$evaluationEnable)) return false;
        final Object this$registrationActive = this.getRegistrationActive();
        final Object other$registrationActive = other.getRegistrationActive();
        if (this$registrationActive == null ? other$registrationActive != null : !this$registrationActive.equals(other$registrationActive)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$typeName = this.getTypeName();
        final Object other$typeName = other.getTypeName();
        if (this$typeName == null ? other$typeName != null : !this$typeName.equals(other$typeName)) return false;
        final Object this$certName = this.getCertName();
        final Object other$certName = other.getCertName();
        if (this$certName == null ? other$certName != null : !this$certName.equals(other$certName)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActorTypeVo;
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
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $registrationFormId = this.getRegistrationFormId();
        result = result * PRIME + ($registrationFormId == null ? 43 : $registrationFormId.hashCode());
        final Object $evaluationFormId = this.getEvaluationFormId();
        result = result * PRIME + ($evaluationFormId == null ? 43 : $evaluationFormId.hashCode());
        final Object $basePoint = this.getBasePoint();
        result = result * PRIME + ($basePoint == null ? 43 : $basePoint.hashCode());
        final Object $certId = this.getCertId();
        result = result * PRIME + ($certId == null ? 43 : $certId.hashCode());
        final Object $manageBranchId = this.getManageBranchId();
        result = result * PRIME + ($manageBranchId == null ? 43 : $manageBranchId.hashCode());
        final Object $evaluationEnable = this.getEvaluationEnable();
        result = result * PRIME + ($evaluationEnable == null ? 43 : $evaluationEnable.hashCode());
        final Object $registrationActive = this.getRegistrationActive();
        result = result * PRIME + ($registrationActive == null ? 43 : $registrationActive.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $typeName = this.getTypeName();
        result = result * PRIME + ($typeName == null ? 43 : $typeName.hashCode());
        final Object $certName = this.getCertName();
        result = result * PRIME + ($certName == null ? 43 : $certName.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActorTypeVo(id=" + this.getId() + ", shId=" + this.getShId() + ", typeName=" + this.getTypeName() + ", subjectType=" + this.getSubjectType() + ", formId=" + this.getFormId() + ", registrationFormId=" + this.getRegistrationFormId() + ", evaluationFormId=" + this.getEvaluationFormId() + ", basePoint=" + this.getBasePoint() + ", certId=" + this.getCertId() + ", certName=" + this.getCertName() + ", manageBranchId=" + this.getManageBranchId() + ", evaluationEnable=" + this.getEvaluationEnable() + ", registrationActive=" + this.getRegistrationActive() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
