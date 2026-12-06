package com.shy.db.bo.listener;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.bizForm.CompanyFormDto;
import com.shy.common.dto.bizForm.PractitionerFormDto;
import com.shy.common.dto.bizForm.PractitionerRegistrationFormDto;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.db.bo.PractitionerImportBo;
import com.shy.db.entity.XhyCompany;
import com.shy.db.entity.XhyFormField;
import com.shy.db.service.CompanyService;
import com.shy.db.service.FormService;
import com.shy.db.util.ExcelImportUtil;
import com.shy.db.vo.ActorTypeVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import java.util.*;
import java.util.stream.Collectors;
import static com.shy.common.enums.StaticFieldPool.COMPANY_ID;
import static com.shy.common.enums.StaticFieldPool.REGISTRATION_TYPE;

public class PracticingInstitutionImportListener extends AnalysisEventListener<Map<Integer, String>> {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(PracticingInstitutionImportListener.class);
    private final List<PractitionerImportBo> readList;
    private final ActorTypeVo typeInfo;
    private final Map<String, XhyFormField> fieldNameMapField;
    private final Map<String, Integer> columnFieldMap;
    private final Map<String, Integer> tagNameIdMap;
    private final CompanyService companyService;
    private final FormService formService;
    private final Long loginCompanyId;

    public PracticingInstitutionImportListener(FormService formService, CompanyService companyService, List<PractitionerImportBo> list, Map<String, XhyFormField> fieldMap, ActorTypeVo typeInfo, Map<String, Integer> tagNameIdMap, Long companyId) {
        this.companyService = companyService;
        this.formService = formService;
        this.readList = list;
        this.typeInfo = typeInfo;
        this.loginCompanyId = companyId;
        this.tagNameIdMap = tagNameIdMap;
        this.columnFieldMap = new HashMap<>();
        this.fieldNameMapField = fieldMap;
    }

    @Override
    public void invokeHeadMap(Map<Integer, String> headMap, AnalysisContext context) {
        ExcelImportUtil.checkHead(headMap, fieldNameMapField, columnFieldMap);
    }

    @Override
    public void invoke(Map<Integer, String> data, AnalysisContext context) {
        Integer rowIndex = context.readRowHolder().getRowIndex() + 1;
        PractitionerImportBo importBo = new PractitionerImportBo();
        importBo.setRowIndex(rowIndex);
        List<FormFieldBo> formFieldBos = new ArrayList<>();
        for (Map.Entry<String, XhyFormField> entry : fieldNameMapField.entrySet()) {
            XhyFormField field = entry.getValue();
            String value = data.get(columnFieldMap.get(entry.getKey()));
            if (value != null) {
                value = value.trim();
            }
            // 必填字段为空 数据不合法跳过该数据
            if (field.getRequired() && StringUtils.isBlank(value)) {
                throw new ValidateException("第{}行必填的字段：{}值不能为空！", rowIndex, field.getFieldName());
            }
            // 跳过空白列
            if (StringUtils.isBlank(value)) {
                continue;
            }
            FormFieldBo formFieldBo = new FormFieldBo();
            BeanUtils.copyProperties(field, formFieldBo);
            formFieldBo.setAnswerItems(formFieldBo.dealAnswer(value, tagNameIdMap, true));
            formFieldBos.add(formFieldBo);
        }
        List<FormFieldBo> subjectAnswer = formFieldBos.stream().filter(e -> e.getRefId() > 0).collect(Collectors.toList());
        List<FormFieldBo> practitionerAnswer = formFieldBos.stream().filter(e -> e.getRefId() == -1).collect(Collectors.toList());
        Map<Long, List<FormFieldBo>> map = practitionerAnswer.stream().collect(Collectors.groupingBy(FormFieldBo::getFormId));
        PractitionerFormDto practitionerFormDto = new PractitionerFormDto();
        practitionerFormDto.setFormAnswers(map.get(typeInfo.getFormId()));
        if (map.containsKey(typeInfo.getRegistrationFormId())) {
            // 设置执业登记拓展字段
            PractitionerRegistrationFormDto practitionerRegistrationFormDto = new PractitionerRegistrationFormDto();
            practitionerRegistrationFormDto.setFormAnswers(map.get(typeInfo.getRegistrationFormId()));
            practitionerFormDto.setRegistration(practitionerRegistrationFormDto);
        }
        importBo.setPractitioner(practitionerFormDto);
        if (typeInfo.getSubjectType() == 1) {
            UserFormDto userFormDto = new UserFormDto();
            userFormDto.setFormAnswers(subjectAnswer);
            userFormDto.fillPropertyValues();
            if (StringUtils.isBlank(userFormDto.getIdCard())) {
                throw new ValidateException("第{}行身份证不能为空！", rowIndex);
            }
            importBo.setUser(userFormDto);
        } else {
            CompanyFormDto companyForm = new CompanyFormDto();
            companyForm.setFormAnswers(subjectAnswer);
            companyForm.fillPropertyValues();
            if (StringUtils.isBlank(companyForm.getCompanyName())) {
                throw new ValidateException("第{}行单位名称不能为空！", rowIndex);
            }
            importBo.setCompany(companyForm);
        }
        this.readList.add(importBo);
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        if (typeInfo.getSubjectType() == 1) {
            Map<String, List<UserFormDto>> map = this.readList.stream().map(PractitionerImportBo::getUser).collect(Collectors.groupingBy(UserFormDto::getIdCard));
            map.entrySet().stream().filter(e -> e.getValue().size() > 1).findAny().ifPresent(e -> {
                throw new ValidateException("excel中存在的重复身份证号：{}", e.getKey());
            });
            Map<String, List<UserFormDto>> mobileMap = this.readList.stream().map(PractitionerImportBo::getUser).filter(e -> StringUtils.isNotBlank(e.getMobile())).collect(Collectors.groupingBy(UserFormDto::getMobile));
            mobileMap.entrySet().stream().filter(e -> e.getValue().size() > 1).findAny().ifPresent(e -> {
                throw new ValidateException("excel中存在的重复手机号：{}", e.getKey());
            });
        } else {
            Map<String, List<CompanyFormDto>> map = this.readList.stream().map(PractitionerImportBo::getCompany).collect(Collectors.groupingBy(CompanyFormDto::getCompanyName));
            map.entrySet().stream().filter(e -> e.getValue().size() > 1).findAny().ifPresent(e -> {
                throw new ValidateException("excel中存在的重复单位名称：{}", e.getKey());
            });
        }
        dealRegistrations();
    }

    private void dealRegistrations() {
        // 收集登记的单位名称
        List<String> registrationNameList = readList.stream().map(PractitionerImportBo::getPractitioner).map(PractitionerFormDto::getRegistration).filter(Objects::nonNull).flatMap(e -> e.getFormAnswers().stream()).filter(f -> COMPANY_ID.getFieldProperty().equals(f.getFieldProperty())).map(FormFieldBo::getAnswer).collect(Collectors.toList());
        //如果没有登记信息，并且不是通过mms导入，则直接返回
        //mms导入执业登记会传入登录账号的companyId
        if (CollUtil.isEmpty(registrationNameList) && loginCompanyId == null) {
            return;
        }
        // 查询这些单位
        Map<String, Long> companyNameIdMap = null;
        XhyCompany company = null;
        if (loginCompanyId == null) {
            companyNameIdMap = companyService.getIdMapByCompanyNames(typeInfo.getShId(), registrationNameList);
        } else {
            company = companyService.findById(loginCompanyId, false);
        }
        XhyFormField companyIdField = formService.getFieldByProperty(typeInfo.getShId(), typeInfo.getRegistrationFormId(), COMPANY_ID.getFieldProperty());
        if (companyIdField == null) {
            throw new ValidateException("执业机构字段缺失！");
        }
        // 根据执业登记信息去变更用户关联的单位
        for (PractitionerImportBo item : readList) {
            Integer rowIndex = item.getRowIndex();
            PractitionerRegistrationFormDto registration = item.getPractitioner().getRegistration();
            // 如果没有携带从业机构的单位id 就根据他的单位名称去取
            if (loginCompanyId == null) {
                FormFieldBo companyIdFieldBo = registration.getFormAnswers().stream().filter(f -> COMPANY_ID.getFieldProperty().equals(f.getFieldProperty())).findAny().orElse(null);
                if (companyIdFieldBo == null || CollUtil.isEmpty(companyIdFieldBo.getAnswerItems())) {
                    throw new ValidateException("第{}行数据未找到执业机构信息！", rowIndex);
                }
                Long companyId = companyNameIdMap.get(companyIdFieldBo.getAnswer());
                if (companyId == null) {
                    throw new ValidateException("第{}行数据执业机构不存在！", rowIndex);
                }
                companyIdFieldBo.getAnswerItems().get(0).setBizValue(companyId.toString());
            } else {
                FormFieldBo companyIdFieldBo = new FormFieldBo();
                BeanUtils.copyProperties(companyIdField, companyIdFieldBo);
                companyIdFieldBo.setAnswerItems(Collections.singletonList(new FormAnswerItem(company.getCompanyName(), loginCompanyId.toString())));
                registration.getFormAnswers().add(companyIdFieldBo);
            }
            // 设置执业岗位
            FormFieldBo registrationTypeField = registration.getFormAnswers().stream().filter(f -> REGISTRATION_TYPE.getFieldProperty().equals(f.getFieldProperty())).findAny().orElse(null);
            if (registrationTypeField == null || CollUtil.isEmpty(registrationTypeField.getAnswerItems())) {
                throw new ValidateException("第{}行数据未找到执业岗位信息！", rowIndex);
            }
            registration.fillPropertyValues();
            item.getUser().setCompanyId(registration.getCompanyId());
        }
    }
}
