package com.shy.db.service.support;

import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.db.bo.CertPermitBo;
import com.shy.db.dto.MemberCertDto;
import com.shy.db.entity.XhyFormField;
import com.shy.db.service.FormService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 会员证书表单字段只读支撑：把证书提交/审核入参解析成表单字段（字段名、答案项）。
 *
 * <p>方法体整段搬自 {@code MemberCertLifecycleSupport#resolveFormFields} 与其私有
 * {@code transCertField2FormField}（原处改为转发），只依赖 FormService（form 模块，不反向依赖 cert 域）。
 * 单独成类的原因：证书变更记录写支撑与会员证书生命周期支撑都需要这段解析，
 * 若留在后者里会形成 写支撑 ↔ 生命周期支撑 的 Bean 环
 * （xhy Bean 循环依赖治理 #4049 环1，环：MemberCertChangeServiceImpl → MemberCertService →
 * MemberCertLifecycleSupport → MemberCertChangeService）。</p>
 */
@Component
public class MemberCertFormFieldSupport {

    @Resource
    private FormService formService;

    /**
     * 证书字段解析：有 answers 直接返回，否则按 permitId 组装（原 Support#resolveFormFields 原样搬入）
     */
    public List<FormFieldBo> resolveFormFields(MemberCertDto certDto) {
        return certDto.getAnswers() == null ? transCertField2FormField(certDto.getResults()) : certDto.getAnswers();
    }

    private List<FormFieldBo> transCertField2FormField(List<CertPermitBo> results) {
        List<Long> fieldIds = results.stream().map(CertPermitBo::getPermitId).collect(Collectors.toList());
        Map<Long, XhyFormField> fieldMap = formService.getFieldByIds(fieldIds);

        return results.stream().map(e -> {
            FormFieldBo fieldBo = new FormFieldBo();
            XhyFormField formField = fieldMap.get(e.getPermitId());
            BeanUtils.copyProperties(formField, fieldBo);
            fieldBo.setAnswerItems(Collections.singletonList(new FormAnswerItem(e.getAnswer())));
            return fieldBo;
        }).collect(Collectors.toList());
    }
}
