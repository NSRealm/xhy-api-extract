package com.shy.db.process.callback;

import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.db.entity.XhyChangeApply;
import com.shy.db.entity.XhyProcess;
import com.shy.db.enums.ChangeApplyTypeEnum;
import com.shy.db.process.pipeline.spi.FeeCheckSpi;
import com.shy.db.service.ChangeApplyService;

import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * 会员变更缴费判断：仅 JOB 类型的补差价 > 0 才需缴费。
 *
 * @author lxl
 * @since 2026-06-16
 */
@Component
public class MemberChangeFeeCheckSpi implements FeeCheckSpi {

    @Resource
    private ChangeApplyService changeApplyService;

    @Override
    public int processType() {
        return ProcessTypeEnum.MEMBER_CHANGE_APPLY.getType();
    }

    @Override
    public boolean isPayNeeded(XhyProcess process) {
        if (process.getSubjectId() == null) {
            return false;
        }
        XhyChangeApply apply = changeApplyService.getById(process.getSubjectId().intValue());
        if (apply == null) {
            return false;
        }
        if (!Objects.equals(apply.getChangeType(), ChangeApplyTypeEnum.JOB.getType())) {
            return false;
        }
        BigDecimal fee = changeApplyService.calcJobChangePayFee(
                process.getShId(), apply.getId());
        return fee != null && fee.compareTo(BigDecimal.ZERO) > 0;
    }
}
