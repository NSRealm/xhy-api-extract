package com.shy.db.process.callback;

import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.db.service.ChangeApplyService;
import com.shy.db.spi.process.ProcessCallbackSpi;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 会员变更申请流程回调。
 *
 * @author lxl
 * @since 2026-06-15
 */
@Component
public class MemberChangeApplyProcessCallback implements ProcessCallbackSpi {

    @Resource
    private ChangeApplyService changeApplyService;

    @Override
    public int processType() {
        return ProcessTypeEnum.MEMBER_CHANGE_APPLY.getType();
    }

    @Override
    public void onApproved(Integer shId, Long subjectId, String remark) {
        changeApplyService.audit(null, subjectId.intValue(), 1, remark);
    }

    @Override
    public void onRejected(Integer shId, Long subjectId, String remark) {
        changeApplyService.audit(null, subjectId.intValue(), -1, remark);
    }
}
