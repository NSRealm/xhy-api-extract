package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.dto.FieldStatDto;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.common.enums.StaticFieldPool;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.vo.FieldStatVo;
import com.shy.common.vo.SearchFieldVo;
import com.shy.db.dao.ZpExpertInfoMapper;
import com.shy.db.entity.XhyFormField;
import com.shy.db.entity.XhyFormPage;
import com.shy.db.entity.XhyGlobalFormConfig;
import com.shy.db.entity.ZpExpertInfo;
import com.shy.db.service.ExpertStatService;
import com.shy.db.service.FormService;
import com.shy.db.service.UserService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ExpertStatServiceImpl implements ExpertStatService {

    @Autowired
    private FormService formService;
    @Autowired
    private ZpExpertInfoMapper expertInfoMapper;
    @Autowired
    private UserService userService;

    @Override
    public List<XhyFormField> getStatFields(Integer shId) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        List<XhyFormField> fields = formService.getFields(shId, formConfig.getExpertForm(), true);
        XhyFormField age = new XhyFormField();
        age.setId(-1L);
        age.setFieldName("年龄");
        age.setParamType(FormFieldTypeEnum.SELECT.getCode());
        fields.add(age);
        return fields.stream()
                .filter(e -> FormFieldTypeEnum.hasOption(e.getParamType()))
                .filter(e -> !StaticFieldPool.statDisableField().contains(e.getFieldProperty()))
                .collect(Collectors.toList());
    }

    @Override
    public List<FieldStatVo> fieldStat(Integer shId, Long fieldId) {
        if (fieldId == -1) {
            return ageStat(shId);
        }
        XhyFormField formField = formService.getRootField(fieldId);
        AssertUtils.error(formField == null, "未找到该字段信息！");

        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        SubjectEnum subjectType = formConfig.poolType(formField.getFormId(), false);

        // 先按 subjectType 只收目标专家/专家的用户主键，避免直接驱动 xhy_form_answer 大表(旧 JOIN 未收窄)
        List<Long> recordIds = expertInfoMapper.collectExpertStatRecordIds(shId, subjectType.getSubjectType());
        if (CollUtil.isEmpty(recordIds)) {
            return Collections.emptyList();
        }
        // 交给 form 域通用 fieldStat 统一计数：record_id IN + form_id + page_id 收窄，answerMapKey 权威解析并倒序
        FieldStatDto statDto = new FieldStatDto();
        statDto.setShId(shId);
        statDto.setFieldId(formField.getId());
        statDto.setFormId(formField.getFormId());
        statDto.setRecordIds(recordIds);
        return formService.fieldStat(statDto);
    }

    @Override
    public List<SearchFieldVo> getSearchField(Integer shId) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        List<XhyFormField> fields = formService.getFields(shId, formConfig.getExpertForm(), false);
        List<XhyFormPage> pageList = formService.getPageList(shId, formConfig.getExpertForm());
        List<Long> multiPageIds = pageList.stream().filter(XhyFormPage::getMultiAble).map(XhyFormPage::getId).collect(Collectors.toList());

        return fields.stream().filter(e -> FormFieldTypeEnum.canSearch(e.getParamType()))
                .filter(e -> !multiPageIds.contains(e.getPageId()))
                .map(e -> {
                    SearchFieldVo fieldVo = new SearchFieldVo();
                    fieldVo.fromField(e.trans2Bo());
                    return fieldVo;
                }).collect(Collectors.toList());
    }

    private List<FieldStatVo> ageStat(Integer shId) {
        ZPExample example = new ZPExample(ZpExpertInfo.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        List<ZpExpertInfo> expertInfos = expertInfoMapper.selectByExample(example);
        AssertUtils.error(expertInfos.isEmpty(), "暂无数据");

        List<Long> userIds = expertInfos.stream().map(ZpExpertInfo::getUserId).distinct().collect(Collectors.toList());
        return userService.ageStat(shId, userIds);
    }
}
