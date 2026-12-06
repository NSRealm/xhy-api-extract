package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Maps;
import com.shy.common.dto.FormFieldAuditDto;
import com.shy.common.dto.SingleFieldAnswer;
import com.shy.common.itfc.SortDragEnable;
import com.shy.common.process.dto.ProcessAuditDto;
import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.common.process.dto.StartProcessRequest;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.JsonUtils;
import com.shy.common.util.SequenceUtils;
import com.shy.db.context.SubjectSearchContext;
import com.shy.common.vo.AbstractSubject;
import com.shy.common.enums.SubjectSearchEnum;
import com.shy.db.dao.XhyFormFieldAuditMapper;
import com.shy.db.entity.XhyFormField;
import com.shy.db.entity.XhyFormFieldAudit;
import com.shy.db.entity.XhyProcess;
import com.shy.db.process.pipeline.ProcessApplicationService;
import com.shy.db.service.*;
import com.shy.db.spi.handler.SubjectSearchHandler;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.ProcessAuditResultVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 表单字段变更审核
 *
 * @author zhaoli
 * @createTime 2025年03月25日 09:42:00
 */
@Service
public class FieldAuditServiceImpl implements FieldAuditService, SortDragEnable {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(FieldAuditServiceImpl.class);
    @Autowired
    private FormService formService;
    @Resource
    private XhyFormFieldAuditMapper formFieldAuditMapper;
    @Resource
    private ProcessApplicationService applicationService;
    @Autowired
    private SubjectSearchContext subjectSearchContext;

    @Override
    public HashMap<String, Object> getFormFieldAuditList(FormFieldAuditDto formFieldAuditDto) {
        List<XhyFormFieldAudit> expertApplies = getFormFieldAudits(formFieldAuditDto);
        applicationService.setProcessUser(formFieldAuditDto.getShId(), expertApplies);
        if (CollUtil.isNotEmpty(expertApplies)) {
            //字段类型
            List<Long> fieldIds = expertApplies.stream().map(XhyFormFieldAudit::getFieldId).collect(Collectors.toList());
            Map<Long, XhyFormField> fieldMap = formService.getFieldByIds(fieldIds);
            expertApplies.forEach(e -> {
                e.setFieldName(fieldMap.getOrDefault(e.getFieldId(), new XhyFormField()).getFieldName());
                e.setParamType(fieldMap.getOrDefault(e.getFieldId(), new XhyFormField()).getParamType());
            });
            //subjectName;
            List<Long> recordIds = expertApplies.stream().filter(e -> e.getProcessType() == ProcessTypeEnum.EXPERT_MODIFY.getType()).map(XhyFormFieldAudit::getRecordId).collect(Collectors.toList());
            if (CollUtil.isNotEmpty(recordIds)) {
                SubjectSearchHandler searchHandler = subjectSearchContext.getSubjectSearchHandler(SubjectSearchEnum.EXPERT);
                Map<Long, AbstractSubject> subjectMap = searchHandler.getSubjectMap(formFieldAuditDto.getShId(), recordIds);
                expertApplies.forEach(e -> e.setSubjectName(subjectMap.getOrDefault(e.getRecordId(), new AbstractSubject()).getSubjectName()));
            }
        }
        HashMap<String, Object> map = Maps.newHashMap();
        map.put("list", expertApplies);
        if (formFieldAuditDto.getNeedPage()) {
            map.put("count", ((int) PageInfo.of(expertApplies).getTotal()));
        }
        return map;
    }

    private List<XhyFormFieldAudit> getFormFieldAudits(FormFieldAuditDto formFieldAuditDto) {
        ZPExample example = new ZPExample(XhyFormFieldAudit.class);
        example.and().andEqualTo("shId", formFieldAuditDto.getShId()).andEqualTo("deleted", false);
        if (formFieldAuditDto.getAuditStatus() != null) {
            example.and().andEqualTo("auditStatus", formFieldAuditDto.getAuditStatus());
        }
        example.setOrderByClause("create_time desc");
        if (formFieldAuditDto.getNeedPage()) {
            PageHelper.startPage(formFieldAuditDto.getPage(), formFieldAuditDto.getLimit());
        }
        return formFieldAuditMapper.selectByExample(example);
    }

    private XhyFormFieldAudit findAuditIngByFieldIdAndRecordId(Integer shId, Long fieldId, Long recordId) {
        ZPExample example = new ZPExample(XhyFormFieldAudit.class);
        example.and().andEqualTo("shId", shId).andEqualTo("fieldId", fieldId).andEqualTo("recordId", recordId).andEqualTo("auditStatus", 0).andEqualTo("deleted", false);
        return formFieldAuditMapper.selectByExampleLimitOne(example);
    }

    @Override
    public XhyFormFieldAudit audit(Long id, Integer auditStatus, String auditRemark) {
        XhyFormFieldAudit formFieldAudit = getById(id);
        formFieldAudit.setAuditStatus(auditStatus);
        formFieldAudit.setAuditRemark(auditRemark);
        formFieldAuditMapper.updateByPrimaryKeySelective(formFieldAudit);
        return formFieldAudit;
    }

    public List<XhyFormFieldAudit> getByIds(Integer shId, List<Long> ids) {
        ZPExample example = new ZPExample(XhyFormFieldAudit.class);
        example.and().andEqualTo("shId", shId).andIn("id", ids).andEqualTo("deleted", false);
        return formFieldAuditMapper.selectByExample(example);
    }

    @Override
    public Map<Long, String> getApplySubject(Integer shId, List<Long> subjectIds) {
        if (CollUtil.isEmpty(subjectIds)) {
            return Collections.emptyMap();
        }
        List<XhyFormFieldAudit> formFieldAudits = getByIds(shId, subjectIds);
        List<Long> fieldIds = formFieldAudits.stream().map(XhyFormFieldAudit::getFieldId).collect(Collectors.toList());
        List<XhyFormField> fields = formService.getFieldListByIds(fieldIds);
        Map<Long, String> fieldMap = fields.stream().collect(Collectors.toMap(XhyFormField::getId, XhyFormField::getFieldName));
        return formFieldAudits.stream().collect(Collectors.toMap(XhyFormFieldAudit::getId, e -> fieldMap.getOrDefault(e.getFieldId(), "")));
    }

    @Override
    public List<Long> searchApplySubject(Integer shId, String applySubject) {
        if (shId == null || CommonUtil.isBlank(applySubject)) {
            return Collections.emptyList();
        }
        return formFieldAuditMapper.searchProcessIdsByApplySubject(shId, ProcessTypeEnum.EXPERT_MODIFY.getType(), applySubject);
    }

    @Override
    public XhyFormFieldAudit getById(Long id) {
        return formFieldAuditMapper.selectByPrimaryKey(id);
    }

    @Override
    public void addFieldAuditRecord(Integer shId, Long formId, SingleFieldAnswer fieldAnswer, Integer processTemplateId, Long userId) {
        XhyFormFieldAudit formFieldAudit = findAuditIngByFieldIdAndRecordId(shId, fieldAnswer.getFieldId(), fieldAnswer.getRecordId());
        if (formFieldAudit != null) {
            applicationService.audit(ProcessAuditDto.builder().auditStatus(1).processId(formFieldAudit.getProcessId()).userId(userId).build());
            formFieldAudit.setNewAnswer(JsonUtils.objectToJson(fieldAnswer.getAnswers()));
            formFieldAuditMapper.updateByPrimaryKeySelective(formFieldAudit);
            return;
        }
        Map<String, String> fieldMap = formService.getFieldIdAnswerMap(shId, formId, fieldAnswer.getRecordId());
        Long auditId = SequenceUtils.getLongSequence();
        //启动流程
        ProcessTypeEnum processTypeEnum = ProcessTypeEnum.getByType(fieldAnswer.getProcessType());
        XhyProcess process = applicationService.start(StartProcessRequest.builder().shId(shId).subjectId(auditId).processType(processTypeEnum.getType()).processTemplateId(processTemplateId).applyUserId(userId).build());
        Long processId = process.getId();
        formFieldAudit = new XhyFormFieldAudit();
        formFieldAudit.setId(auditId);
        formFieldAudit.setShId(shId);
        formFieldAudit.setFieldId(fieldAnswer.getFieldId());
        formFieldAudit.setRecordId(fieldAnswer.getRecordId());
        formFieldAudit.setSourceAnswer(fieldMap.getOrDefault(fieldAnswer.getFieldId().toString(), ""));
        formFieldAudit.setNewAnswer(JsonUtils.objectToJson(fieldAnswer.getAnswers()));
        formFieldAudit.setProcessType(ProcessTypeEnum.EXPERT_MODIFY.getType());
        formFieldAudit.setAuditStatus(0);
        formFieldAudit.setProcessId(processId);
        formFieldAuditMapper.insertSelective(formFieldAudit);
    }
}
