package com.shy.db.process.metadata;

import com.shy.common.dto.ProcessApplyDigest;
import com.shy.common.dto.ProcessDetail;
import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.db.entity.XhyPointApply;
import com.shy.db.entity.XhyProcess;
import com.shy.db.process.pipeline.meta.ProcessMetadataProvider;
import com.shy.db.service.UserPointService;

import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 积分申请元数据。
 *
 * @author lxl
 * @since 2026-06-17
 */
@Component
public class PointApplyMetadataProvider implements ProcessMetadataProvider {

    @Resource
    private UserPointService userPointService;

    @Override
    public int processType() {
        return ProcessTypeEnum.POINT_APPLY.getType();
    }

    @Override
    public Map<Long, String> getApplySubject(Integer shId, List<Long> subjectIds) {
        return userPointService.getApplySubject(shId, subjectIds);
    }

    @Override
    public void fillApplyDigest(XhyProcess process, ProcessDetail detail) {
        XhyPointApply apply = userPointService.getApplyInfo(process.getSubjectId());
        if (apply == null) {
            return;
        }
        ProcessApplyDigest d = detail.getApplyDigest();
        if (apply.getPoint() != null) {
            d.putExtra("申请积分", String.valueOf(apply.getPoint()));
        }
        d.putExtra("事项说明", apply.getContent());
        if (apply.getEventTime() != null) {
            d.putExtra("事件发生时间", apply.getEventTime().toString());
        }
        d.putExtra("证明材料", apply.getEvidence());
    }

    @Override
    public List<Long> searchApplySubject(Integer shId, String applySubject) {
        return userPointService.searchApplySubject(shId, applySubject);
    }

    @Override
    public String getMsgTitle(int auditStatus) {
        return auditStatus == 1
                ? "您的积分申请已经通过审核，请进入小程序查看详情。"
                : "您的积分申请未通过审核，请进入小程序查看详情。";
    }
}
