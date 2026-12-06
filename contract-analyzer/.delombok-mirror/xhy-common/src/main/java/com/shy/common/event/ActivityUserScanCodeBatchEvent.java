package com.shy.common.event;

import org.springframework.context.ApplicationEvent;
import java.util.List;

/**
 * 活动签到码批量生成事件。
 * <p>
 * 批量审核/批量代报名/批量导入时，按人逐个投递 {@link ActivityUserScanCodeEvent} 会在瞬间往异步池灌入与人数同量级的任务
 * （一次 3000 人的批量审核就是 3000 个任务，而默认异步池队列只有 500），结果是尾部任务排队上百秒、超出队列容量的任务被拒绝，
 * 拒绝异常还会从事务提交回调抛回业务接口。故批量入口改为按批投递本事件：一个任务处理一批报名用户，
 * 任务数降为「人数 / 批大小」，批大小的口径见发布方。
 */
public class ActivityUserScanCodeBatchEvent extends ApplicationEvent {
    /**
     * 本批报名用户 ID（发布方已按批大小切分，监听方直接按整批处理，不再二次切分）
     */
    private final List<Long> signUpUserIds;

    public ActivityUserScanCodeBatchEvent(List<Long> signUpUserIds) {
        super(signUpUserIds);
        this.signUpUserIds = signUpUserIds;
    }

    /**
     * 本批报名用户 ID（发布方已按批大小切分，监听方直接按整批处理，不再二次切分）
     */
    public List<Long> getSignUpUserIds() {
        return this.signUpUserIds;
    }
}
