package com.shy.db.process.metadata;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.bo.FormPageBo;
import com.shy.common.dto.ProcessApplyDigest;
import com.shy.common.dto.ProcessDetail;
import com.shy.common.dto.SimpleFormAnswer;
import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.db.entity.XhyProcess;
import com.shy.db.process.pipeline.meta.ProcessMetadataProvider;
import com.shy.db.service.ExpertApplyService;

import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 专家申请元数据。
 *
 * @author lxl
 * @since 2026-06-17
 */
@Component
public class ExpertApplyMetadataProvider implements ProcessMetadataProvider {

    @Resource
    private ExpertApplyService expertApplyService;

    @Override
    public int processType() {
        return ProcessTypeEnum.EXPERT_APPLY.getType();
    }

    @Override
    public Map<Long, String> getApplySubject(Integer shId, List<Long> subjectIds) {
        return expertApplyService.getApplySubject(shId, subjectIds);
    }

    @Override
    public void fillApplyDigest(XhyProcess process, ProcessDetail detail) {
        Map<String, Object> d = expertApplyService.getApplyAnswerDetail(
                process.getShId(), process.getSubjectId());
        Object form = d.get("form");
        if (form instanceof List) {
            @SuppressWarnings("unchecked")
            List<FormPageBo> pages = (List<FormPageBo>) form;
            if (CollUtil.isNotEmpty(pages)) {
                detail.getApplyDigest().setFormAnswer(
                        SimpleFormAnswer.fromFormPageBos(pages));
            }
        }
    }

    @Override
    public List<Long> searchApplySubject(Integer shId, String applySubject) {
        return expertApplyService.searchApplySubject(shId, applySubject);
    }

    @Override
    public String getMsgTitle(int auditStatus) {
        return auditStatus == 1
                ? "您的专家申请已经通过，请进入小程序查看详情。"
                : "您的专家申请未通过，请进入小程序查看详情。";
    }
}
