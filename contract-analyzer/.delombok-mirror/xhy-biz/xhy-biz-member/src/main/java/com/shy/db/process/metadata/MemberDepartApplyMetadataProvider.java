package com.shy.db.process.metadata;

import com.shy.common.dto.ProcessApplyDigest;
import com.shy.common.dto.ProcessDetail;
import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.db.entity.XhyMemberDepartApply;
import com.shy.db.entity.XhyProcess;
import com.shy.db.process.pipeline.meta.ProcessMetadataProvider;
import com.shy.db.service.MemberDepartApplyService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 退会申请流程元数据。
 */
@Component
public class MemberDepartApplyMetadataProvider implements ProcessMetadataProvider {

    @Resource
    private MemberDepartApplyService memberDepartApplyService;

    @Override
    public int processType() {
        return ProcessTypeEnum.MEMBER_DEPART_APPLY.getType();
    }

    @Override
    public Map<Long, String> getApplySubject(Integer shId, List<Long> subjectIds) {
        return memberDepartApplyService.getApplySubject(shId, subjectIds);
    }

    @Override
    public void fillApplyDigest(XhyProcess process, ProcessDetail detail) {
        XhyMemberDepartApply apply = memberDepartApplyService.getById(process.getSubjectId().intValue());
        if (apply == null) {
            return;
        }
        ProcessApplyDigest digest = detail.getApplyDigest();
        digest.putExtra("申请类型", "退会申请");
        digest.putExtra("退会原因", apply.getNote());
        digest.putExtra("附件", apply.getAttachments());
    }

    @Override
    public List<Long> searchApplySubject(Integer shId, String applySubject) {
        return memberDepartApplyService.searchApplySubject(shId, applySubject);
    }

    @Override
    public String getMsgTitle(int auditStatus) {
        return auditStatus == 1
                ? "您的退会申请已经通过，请进入小程序查看详情。"
                : "您的退会申请未通过，请进入小程序查看详情。";
    }
}
