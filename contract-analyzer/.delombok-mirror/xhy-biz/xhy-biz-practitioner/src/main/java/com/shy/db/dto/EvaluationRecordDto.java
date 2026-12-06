package com.shy.db.dto;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.itfc.BizFormDtoToFieldAnswer;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

public class EvaluationRecordDto implements BizFormDtoToFieldAnswer {
    /**
     * 商会id
     */
    @NotNull(message = "商会id不能为空！")
    private Integer shId;
    /**
     * 从业人员id
     */
    @NotNull(message = "从业人员id不能为空！")
    private Long practitionerId;
    /**
     * 综合得分
     */
    private Integer point;
    /**
     * 单位id
     */
    private Long companyId;
    /**
     * 评价说明
     */
    private String evaluationDescription;
    @NotEmpty(message = "提交表单不能为空")
    private List<FormFieldBo> formAnswers;

    /**
     * 商会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 从业人员id
     */
    public void setPractitionerId(final Long practitionerId) {
        this.practitionerId = practitionerId;
    }

    /**
     * 综合得分
     */
    public void setPoint(final Integer point) {
        this.point = point;
    }

    /**
     * 单位id
     */
    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    /**
     * 评价说明
     */
    public void setEvaluationDescription(final String evaluationDescription) {
        this.evaluationDescription = evaluationDescription;
    }

    public void setFormAnswers(final List<FormFieldBo> formAnswers) {
        this.formAnswers = formAnswers;
    }

    /**
     * 商会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 从业人员id
     */
    public Long getPractitionerId() {
        return this.practitionerId;
    }

    /**
     * 综合得分
     */
    public Integer getPoint() {
        return this.point;
    }

    /**
     * 单位id
     */
    public Long getCompanyId() {
        return this.companyId;
    }

    /**
     * 评价说明
     */
    public String getEvaluationDescription() {
        return this.evaluationDescription;
    }

    public List<FormFieldBo> getFormAnswers() {
        return this.formAnswers;
    }
}
