package com.shy.db.process.callback;

import cn.hutool.core.util.StrUtil;
import com.shy.common.enums.SystemMessageTypeEnum;
import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.common.process.event.ProcessRejectToApplyNotifyEvent;
import com.shy.db.entity.XhyMemberApply;
import com.shy.db.service.UserApplyService;
import com.shy.db.spi.process.ProcessCallbackSpi;

import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 入会申请流程回调。
 *
 * @author lxl
 * @since 2026-06-15
 */
@Component
public class MemberApplyProcessCallback implements ProcessCallbackSpi {

    @Resource
    private UserApplyService userApplyService;

    @Resource
    private ApplicationContext applicationContext;

    @Override
    public int processType() {
        return ProcessTypeEnum.MEMBER_APPLY.getType();
    }

    @Override
    public void onApproved(Integer shId, Long subjectId, String remark) {
        XhyMemberApply apply = userApplyService.getById(subjectId);
        userApplyService.autoPass(apply);
    }

    @Override
    public void onRejected(Integer shId, Long subjectId, String remark) {
        userApplyService.refuse(shId, remark, subjectId);
    }

    @Override
    public void onRejectToApply(Long subjectId, String remark) {
        XhyMemberApply apply = userApplyService.getById(subjectId);
        if (apply == null) {
            return;
        }
        // 通知改到事务提交后发送：这里只发布事件，由 ProcessNotifyListener 异步推送
        // （原先在事务内直接调用 @Async 的 push，调用即入队 —— 事务回滚通知也会发出）
        applicationContext.publishEvent(new ProcessRejectToApplyNotifyEvent(this,
                apply.getShId(), apply.getOpUser(), apply.getId(),
                SystemMessageTypeEnum.CHAMBER_APPLY_FAIL,
                "您的入会申请未通过，请进入小程序查看详情。",
                StrUtil.blankToDefault(remark, "（审核方未填写原因）")));
    }
}
