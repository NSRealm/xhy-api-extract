package com.shy.db.entity;

import com.shy.common.enums.SubjectEnum;
import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

/**
 * 从业类型配置（留在从业域 {@code xhy-biz-practitioner}）。
 * <p>
 * 定位：<b>「这个类型要用从业能力」才有行</b>。不开启从业的类型根本不进这张表，它就是个普通的基础类型。
 * <p>
 * <b>「要不要登记」没有开关列</b>：唯一口径是**本表有未软删行**。
 * 原来 {@code xhy_practitioner_type} 上的 {@code registration_enable} **不再迁入本表、也不再出现在任何业务逻辑里**；
 * 但小程序 / MMS / console 前端拿它做过过滤，所以接口返回体里保留了 {@code registrationEnable} 字段
 * （见 {@code ActorTypeResp}，取"有无未软删行"的真实值），那纯粹是兼容字段，库里并没有这一列。
 * <p>
 * {@code evaluation_enable} 则**保留真实列**：后端零读，但前端 console / mina 在读（决定「评价」入口是否显示）。
 * <p>
 * 共享主键：{@code id} 就是基础类型 id（1:1），不放 {@code type_id}、不用自增。
 */
@Table(name = "`xhy_practitioner_type_config`")
public class XhyPractitionerTypeConfig implements Serializable {
    /**
     * 主键，与基础类型同一个 id（1:1）。
     * 与 {@code xhy_actor_type.id} 同源，因此「有没有配置行」= 主键存在性判断。
     */
    @Id
    @Column(name = "`id`")
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 登记 / 年审表单 id（开启登记时创建）
     */
    @Column(name = "`registration_form_id`")
    private Long registrationFormId;
    /**
     * 评价表单 id（未启用评价时为空）
     */
    @Column(name = "`evaluation_form_id`")
    private Long evaluationFormId;
    /**
     * 评价基础分（只服务于评价：新评价记录的分 = basePoint + 答卷得分）
     */
    @Column(name = "`base_point`")
    private Integer basePoint;
    /**
     * 发证模板 id（{@code zp_cert.id}）。从业专有属性，不随类型走。
     */
    @Column(name = "`cert_id`")
    private Integer certId;
    /**
     * 管理机构 branchId：空 / 0 = 总会直管。
     * <p>
     * 因为本列在从业配置表里，"没有配置行（不用从业）"的类型天然读不到它 → 视为总会直管，
     * 分支管理员既看不到也维护不了这类类型。
     */
    @Column(name = "`manage_branch_id`")
    private Integer manageBranchId;
    /**
     * 是否启用评价（后端零读；前端 console 类型弹窗与 mina 从业页在读，决定「评价」入口是否显示）
     */
    @Column(name = "`evaluation_enable`")
    private Boolean evaluationEnable;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    /**
     * 软删标记：1 = 当前不登记 / 不评价（行与列值都保留，再开启时置回 0 复用同一行）。
     * <p>
     * 注意：关闭时必须软删而不是物删 —— {@code registration_form_id} / {@code cert_id} /
     * {@code manage_branch_id} / {@code base_point} 都挂在这一行上，物删会真丢配置。
     */
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    /**
     * 登记 / 年审表单对应的主体枚举：1 人员 → 执业登记；2 单位 → 机构年审。
     * <p>
     * 写成**静态纯函数**而不是实例方法：{@code subject_type} 在基础类型表 {@code xhy_actor_type} 上，
     * 配置表不自带，所以由调用方把主体类型传进来 —— 避免本实体为了拿这个字段去反向依赖基础类型表。
     */
    public static SubjectEnum registrationSubject(Integer subjectType) {
        return subjectType != null && subjectType == 1 ? SubjectEnum.PRACTITIONER_REGISTRATION : SubjectEnum.PRACTITIONER_AUDIT;
    }

    public XhyPractitionerTypeConfig() {
    }

    /**
     * 主键，与基础类型同一个 id（1:1）。
     * 与 {@code xhy_actor_type.id} 同源，因此「有没有配置行」= 主键存在性判断。
     */
    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 登记 / 年审表单 id（开启登记时创建）
     */
    public Long getRegistrationFormId() {
        return this.registrationFormId;
    }

    /**
     * 评价表单 id（未启用评价时为空）
     */
    public Long getEvaluationFormId() {
        return this.evaluationFormId;
    }

    /**
     * 评价基础分（只服务于评价：新评价记录的分 = basePoint + 答卷得分）
     */
    public Integer getBasePoint() {
        return this.basePoint;
    }

    /**
     * 发证模板 id（{@code zp_cert.id}）。从业专有属性，不随类型走。
     */
    public Integer getCertId() {
        return this.certId;
    }

    /**
     * 管理机构 branchId：空 / 0 = 总会直管。
     * <p>
     * 因为本列在从业配置表里，"没有配置行（不用从业）"的类型天然读不到它 → 视为总会直管，
     * 分支管理员既看不到也维护不了这类类型。
     */
    public Integer getManageBranchId() {
        return this.manageBranchId;
    }

    /**
     * 是否启用评价（后端零读；前端 console 类型弹窗与 mina 从业页在读，决定「评价」入口是否显示）
     */
    public Boolean getEvaluationEnable() {
        return this.evaluationEnable;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 软删标记：1 = 当前不登记 / 不评价（行与列值都保留，再开启时置回 0 复用同一行）。
     * <p>
     * 注意：关闭时必须软删而不是物删 —— {@code registration_form_id} / {@code cert_id} /
     * {@code manage_branch_id} / {@code base_point} 都挂在这一行上，物删会真丢配置。
     */
    public Boolean getDeleted() {
        return this.deleted;
    }

    /**
     * 主键，与基础类型同一个 id（1:1）。
     * 与 {@code xhy_actor_type.id} 同源，因此「有没有配置行」= 主键存在性判断。
     */
    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 登记 / 年审表单 id（开启登记时创建）
     */
    public void setRegistrationFormId(final Long registrationFormId) {
        this.registrationFormId = registrationFormId;
    }

    /**
     * 评价表单 id（未启用评价时为空）
     */
    public void setEvaluationFormId(final Long evaluationFormId) {
        this.evaluationFormId = evaluationFormId;
    }

    /**
     * 评价基础分（只服务于评价：新评价记录的分 = basePoint + 答卷得分）
     */
    public void setBasePoint(final Integer basePoint) {
        this.basePoint = basePoint;
    }

    /**
     * 发证模板 id（{@code zp_cert.id}）。从业专有属性，不随类型走。
     */
    public void setCertId(final Integer certId) {
        this.certId = certId;
    }

    /**
     * 管理机构 branchId：空 / 0 = 总会直管。
     * <p>
     * 因为本列在从业配置表里，"没有配置行（不用从业）"的类型天然读不到它 → 视为总会直管，
     * 分支管理员既看不到也维护不了这类类型。
     */
    public void setManageBranchId(final Integer manageBranchId) {
        this.manageBranchId = manageBranchId;
    }

    /**
     * 是否启用评价（后端零读；前端 console 类型弹窗与 mina 从业页在读，决定「评价」入口是否显示）
     */
    public void setEvaluationEnable(final Boolean evaluationEnable) {
        this.evaluationEnable = evaluationEnable;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 软删标记：1 = 当前不登记 / 不评价（行与列值都保留，再开启时置回 0 复用同一行）。
     * <p>
     * 注意：关闭时必须软删而不是物删 —— {@code registration_form_id} / {@code cert_id} /
     * {@code manage_branch_id} / {@code base_point} 都挂在这一行上，物删会真丢配置。
     */
    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyPractitionerTypeConfig)) return false;
        final XhyPractitionerTypeConfig other = (XhyPractitionerTypeConfig) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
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
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyPractitionerTypeConfig;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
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
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyPractitionerTypeConfig(id=" + this.getId() + ", shId=" + this.getShId() + ", registrationFormId=" + this.getRegistrationFormId() + ", evaluationFormId=" + this.getEvaluationFormId() + ", basePoint=" + this.getBasePoint() + ", certId=" + this.getCertId() + ", manageBranchId=" + this.getManageBranchId() + ", evaluationEnable=" + this.getEvaluationEnable() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
