package com.shy.db.process.metadata;

import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.db.entity.XhyProcess;
import com.shy.db.process.pipeline.meta.ProcessMetadataProvider;
import com.shy.db.service.UserApplyService;

import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 任职申请元数据（搜索时走 isOffer=true）。
 *
 * @author lxl
 * @since 2026-06-17
 */
@Component
public class OfferApplyMetadataProvider implements ProcessMetadataProvider {

    @Resource
    private UserApplyService userApplyService;

    @Override
    public int processType() {
        return ProcessTypeEnum.OFFER_APPLY.getType();
    }

    @Override
    public Map<Long, String> getApplySubject(Integer shId, List<Long> subjectIds) {
        return userApplyService.getApplySubject(shId, subjectIds);
    }

    @Override
    public List<Long> searchApplySubject(Integer shId, String applySubject) {
        return userApplyService.searchApplySubject(shId, applySubject, true);
    }

    @Override
    public String getMsgTitle(int auditStatus) {
        return auditStatus == 1
                ? "您的任职申请已经通过，请进入小程序查看详情。"
                : "您的任职申请未通过，请进入小程序查看详情。";
    }
}
