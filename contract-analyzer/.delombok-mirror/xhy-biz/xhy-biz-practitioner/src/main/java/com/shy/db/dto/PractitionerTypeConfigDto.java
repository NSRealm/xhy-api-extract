package com.shy.db.dto;

import com.shy.common.dto.TenantShIdBody;
import com.shy.common.util.Valid;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 「从业配置」的请求体 —— 从业域 {@code xhy-biz-practitioner}。
 * <p>
 * 与 {@code ActorTypeBasicDto}（类型自身的名称/主体）分开，因为它们是两个域：
 * 类型落在 {@code xhy_actor_type}，本 DTO 只描述落在 {@code xhy_practitioner_type_config}
 * 上的东西 —— 开关登记/年审、证书、管理机构、启用评价、评价基础分。
 * <p>
 * <b>空值语义（重要）</b>：**null = 这次不动这一列**。所以「上一级」（个人/单位字段）的弹窗
 * 只提交 {@code registrationEnable}，不会把证书 / 管理机构 / 评价顺手清空；从业侧的弹窗提交
 * 它负责的那几列。{@code false} 与 {@code 0} 都是有效值，会被正常写入
 * （tk-MyBatis 的 selective 只跳过 null）。
 * <p>
 * 为什么叫 Config：{@code registrationEnable} 不是配置行上的独立列，它的落库形式是
 * **配置行存在且未软删**（关掉登记 = 软删行、列值全留，再开启恢复同一行）。
 */
public class PractitionerTypeConfigDto implements Serializable, TenantShIdBody {
    /**
     * 类型 id（= 配置行 id，两张表共享主键）。必传。
     */
    @NotNull(groups = Valid.Update.class, message = "id can\'t be null!")
    private Long id;
    @NotNull(message = "shId can\'t be null!")
    private Integer shId;
    /**
     * 是否开启登记（**从业这块的用词：人员叫登记、机构叫年审**）。
     * <p>
     * 它是**从业配置的前提**：开启才会建/保留配置行；关掉 = 软删配置行，
     * 证书 / 管理机构 / 评价 / 表单 id 全部留着，再开启时恢复同一行。
     * null = 这次不改开关。
     */
    private Boolean registrationEnable;
    /**
     * 发证模板 id（{@code zp_cert.id}）。null = 不动
     */
    private Integer certId;
    /**
     * 管理机构 branchId：空 / 0 = 总会直管。null = 不动
     */
    private Integer manageBranchId;
    /**
     * 是否启用评价 —— 配置行上的真实列（前端 console / mina 在读，决定"评价"入口是否显示）。null = 不动
     */
    private Boolean evaluationEnable;
    /**
     * 评价基础分（评价链路用：新评价记录得分 = basePoint + 答卷得分）。null = 不动
     */
    private Integer basePoint;
    private static final long serialVersionUID = 1L;

    public PractitionerTypeConfigDto() {
    }

    /**
     * 类型 id（= 配置行 id，两张表共享主键）。必传。
     */
    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 是否开启登记（**从业这块的用词：人员叫登记、机构叫年审**）。
     * <p>
     * 它是**从业配置的前提**：开启才会建/保留配置行；关掉 = 软删配置行，
     * 证书 / 管理机构 / 评价 / 表单 id 全部留着，再开启时恢复同一行。
     * null = 这次不改开关。
     */
    public Boolean getRegistrationEnable() {
        return this.registrationEnable;
    }

    /**
     * 发证模板 id（{@code zp_cert.id}）。null = 不动
     */
    public Integer getCertId() {
        return this.certId;
    }

    /**
     * 管理机构 branchId：空 / 0 = 总会直管。null = 不动
     */
    public Integer getManageBranchId() {
        return this.manageBranchId;
    }

    /**
     * 是否启用评价 —— 配置行上的真实列（前端 console / mina 在读，决定"评价"入口是否显示）。null = 不动
     */
    public Boolean getEvaluationEnable() {
        return this.evaluationEnable;
    }

    /**
     * 评价基础分（评价链路用：新评价记录得分 = basePoint + 答卷得分）。null = 不动
     */
    public Integer getBasePoint() {
        return this.basePoint;
    }

    /**
     * 类型 id（= 配置行 id，两张表共享主键）。必传。
     */
    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 是否开启登记（**从业这块的用词：人员叫登记、机构叫年审**）。
     * <p>
     * 它是**从业配置的前提**：开启才会建/保留配置行；关掉 = 软删配置行，
     * 证书 / 管理机构 / 评价 / 表单 id 全部留着，再开启时恢复同一行。
     * null = 这次不改开关。
     */
    public void setRegistrationEnable(final Boolean registrationEnable) {
        this.registrationEnable = registrationEnable;
    }

    /**
     * 发证模板 id（{@code zp_cert.id}）。null = 不动
     */
    public void setCertId(final Integer certId) {
        this.certId = certId;
    }

    /**
     * 管理机构 branchId：空 / 0 = 总会直管。null = 不动
     */
    public void setManageBranchId(final Integer manageBranchId) {
        this.manageBranchId = manageBranchId;
    }

    /**
     * 是否启用评价 —— 配置行上的真实列（前端 console / mina 在读，决定"评价"入口是否显示）。null = 不动
     */
    public void setEvaluationEnable(final Boolean evaluationEnable) {
        this.evaluationEnable = evaluationEnable;
    }

    /**
     * 评价基础分（评价链路用：新评价记录得分 = basePoint + 答卷得分）。null = 不动
     */
    public void setBasePoint(final Integer basePoint) {
        this.basePoint = basePoint;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof PractitionerTypeConfigDto)) return false;
        final PractitionerTypeConfigDto other = (PractitionerTypeConfigDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$registrationEnable = this.getRegistrationEnable();
        final Object other$registrationEnable = other.getRegistrationEnable();
        if (this$registrationEnable == null ? other$registrationEnable != null : !this$registrationEnable.equals(other$registrationEnable)) return false;
        final Object this$certId = this.getCertId();
        final Object other$certId = other.getCertId();
        if (this$certId == null ? other$certId != null : !this$certId.equals(other$certId)) return false;
        final Object this$manageBranchId = this.getManageBranchId();
        final Object other$manageBranchId = other.getManageBranchId();
        if (this$manageBranchId == null ? other$manageBranchId != null : !this$manageBranchId.equals(other$manageBranchId)) return false;
        final Object this$evaluationEnable = this.getEvaluationEnable();
        final Object other$evaluationEnable = other.getEvaluationEnable();
        if (this$evaluationEnable == null ? other$evaluationEnable != null : !this$evaluationEnable.equals(other$evaluationEnable)) return false;
        final Object this$basePoint = this.getBasePoint();
        final Object other$basePoint = other.getBasePoint();
        if (this$basePoint == null ? other$basePoint != null : !this$basePoint.equals(other$basePoint)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof PractitionerTypeConfigDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $registrationEnable = this.getRegistrationEnable();
        result = result * PRIME + ($registrationEnable == null ? 43 : $registrationEnable.hashCode());
        final Object $certId = this.getCertId();
        result = result * PRIME + ($certId == null ? 43 : $certId.hashCode());
        final Object $manageBranchId = this.getManageBranchId();
        result = result * PRIME + ($manageBranchId == null ? 43 : $manageBranchId.hashCode());
        final Object $evaluationEnable = this.getEvaluationEnable();
        result = result * PRIME + ($evaluationEnable == null ? 43 : $evaluationEnable.hashCode());
        final Object $basePoint = this.getBasePoint();
        result = result * PRIME + ($basePoint == null ? 43 : $basePoint.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "PractitionerTypeConfigDto(id=" + this.getId() + ", shId=" + this.getShId() + ", registrationEnable=" + this.getRegistrationEnable() + ", certId=" + this.getCertId() + ", manageBranchId=" + this.getManageBranchId() + ", evaluationEnable=" + this.getEvaluationEnable() + ", basePoint=" + this.getBasePoint() + ")";
    }
}
