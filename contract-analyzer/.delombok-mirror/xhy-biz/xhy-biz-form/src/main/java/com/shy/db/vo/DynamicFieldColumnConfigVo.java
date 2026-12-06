package com.shy.db.vo;

import com.shy.common.dto.TenantShIdBody;
import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 名录已选字段列宽批量更新入参
 */
public class DynamicFieldColumnConfigVo implements TenantShIdBody {
    /**
     * 登录租户，由 TenantBodyShIdAdvice 在参数校验前覆盖，前端无需传。
     */
    private Integer shId;
    @Valid
    @NotEmpty(message = "字段配置不能为空")
    private List<DynamicFieldColumnItem> list;

    /**
     * 登录租户，由 TenantBodyShIdAdvice 在参数校验前覆盖，前端无需传。
     */
    public Integer getShId() {
        return this.shId;
    }

    public List<DynamicFieldColumnItem> getList() {
        return this.list;
    }

    /**
     * 登录租户，由 TenantBodyShIdAdvice 在参数校验前覆盖，前端无需传。
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setList(final List<DynamicFieldColumnItem> list) {
        this.list = list;
    }
}
