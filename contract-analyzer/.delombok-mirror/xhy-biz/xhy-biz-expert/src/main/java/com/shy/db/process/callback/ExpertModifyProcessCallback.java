package com.shy.db.process.callback;

import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.db.service.ExpertService;
import com.shy.db.spi.process.ProcessCallbackSpi;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 专家信息修改流程回调。
 *
 * @author lxl
 * @since 2026-06-15
 */
@Component
public class ExpertModifyProcessCallback implements ProcessCallbackSpi {

    @Resource
    private ExpertService expertService;

    @Override
    public int processType() {
        return ProcessTypeEnum.EXPERT_MODIFY.getType();
    }

    @Override
    public void onApproved(Integer shId, Long subjectId, String remark) {
        expertService.auditField(subjectId, 1, remark);
    }

    @Override
    public void onRejected(Integer shId, Long subjectId, String remark) {
        expertService.auditField(subjectId, -1, remark);
    }

}
