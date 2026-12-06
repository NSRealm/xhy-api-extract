package com.shy.db.process.metadata;

import com.shy.common.bo.FormAnswerItem;
import com.shy.common.dto.ProcessApplyDigest;
import com.shy.common.dto.ProcessDetail;
import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.JsonUtils;
import com.shy.db.entity.XhyFormFieldAudit;
import com.shy.db.entity.XhyProcess;
import com.shy.db.process.pipeline.meta.ProcessMetadataProvider;
import com.shy.db.service.FieldAuditService;

import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 专家信息修改元数据。
 *
 * @author lxl
 * @since 2026-06-17
 */
@Component
public class ExpertModifyMetadataProvider implements ProcessMetadataProvider {

    @Resource
    private FieldAuditService fieldAuditService;

    @Override
    public int processType() {
        return ProcessTypeEnum.EXPERT_MODIFY.getType();
    }

    @Override
    public Map<Long, String> getApplySubject(Integer shId, List<Long> subjectIds) {
        return fieldAuditService.getApplySubject(shId, subjectIds);
    }

    @Override
    public void fillApplyDigest(XhyProcess process, ProcessDetail detail) {
        XhyFormFieldAudit fieldAudit = fieldAuditService.getById(process.getSubjectId());
        if (fieldAudit == null) {
            return;
        }
        ProcessApplyDigest d = detail.getApplyDigest();
        d.putExtra("修改字段", fieldAudit.getFieldName());
        String oldShow = "";
        if (CommonUtil.isNotBlank(fieldAudit.getSourceAnswer())) {
            List<FormAnswerItem> items = JsonUtils.jsonToList(
                    fieldAudit.getSourceAnswer(), FormAnswerItem.class);
            if (items != null) {
                oldShow = items.stream()
                        .map(FormAnswerItem::getAnswer)
                        .filter(Objects::nonNull)
                        .collect(Collectors.joining(","));
            }
        }
        d.putExtra("原答案", oldShow);
        d.putExtra("新答案", fieldAudit.getNewAnswerShow());
    }

    @Override
    public List<Long> searchApplySubject(Integer shId, String applySubject) {
        return fieldAuditService.searchApplySubject(shId, applySubject);
    }

    @Override
    public String getMsgTitle(int auditStatus) {
        return auditStatus == 1
                ? "您的专家信息修改已经通过，请进入小程序查看详情。"
                : "您的专家信息修改未通过，请进入小程序查看详情。";
    }
}
