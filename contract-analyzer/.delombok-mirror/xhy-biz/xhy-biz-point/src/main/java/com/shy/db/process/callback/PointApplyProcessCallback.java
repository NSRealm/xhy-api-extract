package com.shy.db.process.callback;

import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.db.service.UserPointService;
import com.shy.db.spi.process.ProcessCallbackSpi;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 积分申请流程回调。
 *
 * @author lxl
 * @since 2026-06-15
 */
@Component
public class PointApplyProcessCallback implements ProcessCallbackSpi {

    @Resource
    private UserPointService userPointService;

    @Override
    public int processType() {
        return ProcessTypeEnum.POINT_APPLY.getType();
    }

    @Override
    public void onApproved(Integer shId, Long subjectId, String remark) {
        userPointService.audit(subjectId, 1, remark);
    }

    @Override
    public void onRejected(Integer shId, Long subjectId, String remark) {
        userPointService.audit(subjectId, -1, remark);
    }
}
