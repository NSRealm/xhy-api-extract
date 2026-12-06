package com.shy.db.process.callback;

import cn.hutool.core.util.StrUtil;
import com.shy.common.enums.SystemMessageTypeEnum;
import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.common.process.event.ProcessRejectToApplyNotifyEvent;
import com.shy.db.entity.ZpExpertApply;
import com.shy.db.service.ExpertApplyService;
import com.shy.db.spi.process.ProcessCallbackSpi;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;

/**
 * 专家申请流程回调。
 *
 * @author lxl
 * @since 2026-06-15
 */
@Component
public class ExpertApplyProcessCallback implements ProcessCallbackSpi {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ExpertApplyProcessCallback.class);
    @Resource
    private ExpertApplyService expertApplyService;
    @Resource
    private ApplicationContext applicationContext;

    @Override
    public int processType() {
        return ProcessTypeEnum.EXPERT_APPLY.getType();
    }

    @Override
    public void onApproved(Integer shId, Long subjectId, String remark) {
        expertApplyService.audit(subjectId.intValue(), shId, 1, remark);
    }

    @Override
    public void onRejected(Integer shId, Long subjectId, String remark) {
        expertApplyService.audit(subjectId.intValue(), shId, 2, remark);
    }

    @Override
    public void onRejectToApply(Long subjectId, String remark) {
        if (subjectId == null) {
            log.warn("专家申请驳回重填通知跳过: subjectId为空");
            return;
        }
        ZpExpertApply apply = expertApplyService.getById(subjectId.intValue());
        if (apply == null) {
            log.warn("专家申请驳回重填通知跳过: 申请不存在或已删除, subjectId={}", subjectId);
            return;
        }
        if (apply.getApplyUser() == null) {
            log.warn("专家申请驳回重填通知跳过: 申请人为空, subjectId={}, applyId={}", subjectId, apply.getId());
            return;
        }
        // 通知改到事务提交后发送：这里只发布事件，由 ProcessNotifyListener 异步推送
        //（原实现只填 reason、content 走模板默认文案，此处保持：content 传 null）
        applicationContext.publishEvent(new ProcessRejectToApplyNotifyEvent(this, apply.getShId(), apply.getApplyUser(), apply.getId().longValue(), SystemMessageTypeEnum.EXPERT_APPLY_FAIL, null, StrUtil.blankToDefault(remark, "（审核方未填写原因）")));
    }
}
