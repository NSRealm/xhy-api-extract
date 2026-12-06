package com.shy.db.process.metadata;

import com.shy.common.dto.ProcessApplyDigest;
import com.shy.common.dto.ProcessDetail;
import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.db.entity.XhyChangeApply;
import com.shy.db.entity.XhyProcess;
import com.shy.db.process.pipeline.meta.ProcessMetadataProvider;
import com.shy.db.service.ChangeApplyService;

import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 会员变更申请元数据。
 *
 * @author lxl
 * @since 2026-06-17
 */
@Component
public class MemberChangeMetadataProvider implements ProcessMetadataProvider {

    @Resource
    private ChangeApplyService changeApplyService;

    @Override
    public int processType() {
        return ProcessTypeEnum.MEMBER_CHANGE_APPLY.getType();
    }

    @Override
    public Map<Long, String> getApplySubject(Integer shId, List<Long> subjectIds) {
        return changeApplyService.getApplySubject(shId, subjectIds);
    }

    @Override
    public void fillApplyDigest(XhyProcess process, ProcessDetail detail) {
        XhyChangeApply apply = changeApplyService.getById(process.getSubjectId().intValue());
        if (apply == null) {
            return;
        }
        ProcessApplyDigest d = detail.getApplyDigest();
        if (apply.getChangeType() != null) {
            if (apply.getChangeType() == 1) {
                d.putExtra("变更类型", "变更负责人");
            } else if (apply.getChangeType() == 2) {
                d.putExtra("变更类型", "变更分支机构");
            }
        }
        apply.getBeforeInfoMap().forEach((k, v) -> d.putExtra("变更前-" + k, v));
        apply.getAfterInfoMap().forEach((k, v) -> d.putExtra("变更后-" + k, v));
        d.putExtra("附件", apply.getAttachUrl());
    }

    @Override
    public List<Long> searchApplySubject(Integer shId, String applySubject) {
        return changeApplyService.searchApplySubject(shId, applySubject);
    }

    @Override
    public String getMsgTitle(int auditStatus) {
        return auditStatus == 1
                ? "您的会员信息变更申请已经通过，请进入小程序查看详情。"
                : "您的会员信息变更申请未通过，请进入小程序查看详情。";
    }
}
