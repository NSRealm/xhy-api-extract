package com.shy.db.process.pipeline.meta;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.dto.ProcessApplyDigest;
import com.shy.common.dto.ProcessDetail;
import com.shy.common.dto.SimpleFormAnswer;
import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.db.entity.XhyFormAnswer;
import com.shy.db.entity.XhyProcess;
import com.shy.db.process.pipeline.meta.ProcessMetadataProvider;
import com.shy.db.service.OaApplyService;
import com.shy.db.vo.XhyOaApplyVo;

import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * OA 申请元数据。
 *
 * @author lxl
 * @since 2026-06-17
 */
@Component
public class OaApplyMetadataProvider implements ProcessMetadataProvider {

    @Resource
    private OaApplyService oaApplyService;

    @Override
    public int processType() {
        return ProcessTypeEnum.OA_APPLY.getType();
    }

    @Override
    public Map<Long, String> getApplySubject(Integer shId, List<Long> subjectIds) {
        return oaApplyService.getApplySubject(shId, subjectIds);
    }

    @Override
    public void fillApplyDigest(XhyProcess process, ProcessDetail detail) {
        ProcessApplyDigest d = detail.getApplyDigest();
        XhyOaApplyVo vo = oaApplyService.applyDetail(process.getShId(), process.getSubjectId());
        if (vo == null) {
            return;
        }
        d.putExtra("表单标题", vo.getFormTitle());
        XhyFormAnswer formAnswers = vo.getFormAnswers();
        if (formAnswers != null && CollUtil.isNotEmpty(formAnswers.getAnswer())) {
            String pageName = vo.getFormTitle() != null ? vo.getFormTitle() : "OA表单";
            d.setFormAnswer(SimpleFormAnswer.fromAnswerMapOnly(pageName, formAnswers.getAnswer()));
        }
    }

    @Override
    public List<Long> searchApplySubject(Integer shId, String applySubject) {
        return oaApplyService.searchApplySubject(shId, applySubject);
    }

    @Override
    public String getMsgTitle(int auditStatus) {
        return auditStatus == 1
                ? "您的OA申请已经通过，请进入小程序查看详情。"
                : "您的OA申请未通过，请进入小程序查看详情。";
    }
}
