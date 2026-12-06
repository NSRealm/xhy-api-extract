package com.shy.db.process.callback;

import cn.hutool.core.util.StrUtil;
import com.shy.common.enums.SystemMessageTypeEnum;
import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.common.process.event.ProcessRejectToApplyNotifyEvent;
import com.shy.db.entity.XhyMemberDepartApply;
import com.shy.db.service.MemberDepartApplyService;
import com.shy.db.spi.process.ProcessCallbackSpi;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 退会申请流程回调。
 */
@Component
public class MemberDepartApplyProcessCallback implements ProcessCallbackSpi {

    @Resource
    private MemberDepartApplyService memberDepartApplyService;

    @Resource
    private ApplicationContext applicationContext;

    @Override
    public int processType() {
        return ProcessTypeEnum.MEMBER_DEPART_APPLY.getType();
    }

    @Override
    public void onApproved(Integer shId, Long subjectId, String remark) {
        memberDepartApplyService.audit(null, subjectId.intValue(), 1, remark);
    }

    @Override
    public void onRejected(Integer shId, Long subjectId, String remark) {
        memberDepartApplyService.audit(null, subjectId.intValue(), -1, remark);
    }

    @Override
    public void onRejectToApply(Long subjectId, String remark) {
        memberDepartApplyService.audit(null, subjectId.intValue(), -1, remark);
        XhyMemberDepartApply apply = memberDepartApplyService.getById(subjectId.intValue());
        if (apply == null) {
            return;
        }
        // 通知改到事务提交后发送：这里只发布事件，由 ProcessNotifyListener 异步推送
        applicationContext.publishEvent(new ProcessRejectToApplyNotifyEvent(this,
                apply.getShId(), apply.getApplyUserId(), subjectId,
                SystemMessageTypeEnum.MEMBER_DEPART_APPLY_FAIL,
                "您的退会申请未通过，请进入小程序查看详情。",
                StrUtil.blankToDefault(remark, "（审核方未填写原因）")));
    }

    @Override
    public void onCancelled(Long subjectId) {
        memberDepartApplyService.audit(null, subjectId.intValue(), -2, "流程已取消");
    }
}
