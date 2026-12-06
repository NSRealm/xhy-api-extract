package com.shy.db.process.metadata;

import cn.hutool.core.date.DateUtil;
import com.shy.common.dto.ProcessApplyDigest;
import com.shy.common.dto.ProcessDetail;
import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.db.entity.XhyPractitionerApply;
import com.shy.db.entity.XhyProcess;
import com.shy.db.process.pipeline.meta.ProcessMetadataProvider;
import com.shy.db.service.PractitionerApplyService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@Component
public class PractitionerRegisterMetadataProvider implements ProcessMetadataProvider {

    @Resource
    private PractitionerApplyService practitionerApplyService;

    @Override
    public int processType() {
        return ProcessTypeEnum.PRACTITIONER_REGISTER_APPLY.getType();
    }

    @Override
    public Map<Long, String> getApplySubject(Integer shId, List<Long> subjectIds) {
        return practitionerApplyService.getApplySubject(shId, subjectIds);
    }

    @Override
    public void fillApplyDigest(XhyProcess process, ProcessDetail detail) {
        fillDigest(detail, practitionerApplyService.getPractitionerApplyDetail(process.getSubjectId(), null), "注册登记");
    }

    @Override
    public List<Long> searchApplySubject(Integer shId, String applySubject) {
        return practitionerApplyService.searchApplySubject(shId, applySubject);
    }

    @Override
    public String getMsgTitle(int auditStatus) {
        return auditStatus == 1 ? "您的从业人员注册登记申请已通过，请进入小程序查看详情。"
                : "您的从业人员注册登记申请未通过，请进入小程序查看详情。";
    }

    static void fillDigest(ProcessDetail detail, XhyPractitionerApply apply, String actionLabel) {
        if (apply == null) {
            return;
        }
        ProcessApplyDigest digest = detail.getApplyDigest();
        digest.putExtra("申请动作", actionLabel);
        digest.putExtra("从业类型", apply.getPractitionerTypeName());
        digest.putExtra("目标机构", apply.getTargetCompanyName());
        if (apply.getDepartTime() != null) {
            digest.putExtra("离职时间", DateUtil.formatDateTime(apply.getDepartTime()));
        }
    }
}
