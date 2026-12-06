package com.shy.db.handler.strategy;

import com.shy.common.bo.ExportTaskBo;
import com.shy.common.exception.BizException;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.export.strategy.ExportTaskStrategy;
import com.shy.db.service.MemberProfileExportService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;

/**
 * 会员信息表「单份」导出任务策略（会员视图点一次即出）。
 *
 * <p>只注册单份类型 {@code MEMBER_PROFILE_EXPORT}。批量走的 {@code MEMBER_PROFILE_BATCH_EXPORT} 是
 * 定时调度类任务，由 {@code MemberProfileBatchExportTask} 夜间直接调 Service——
 * 故意不注册策略，否则会被即时处理器按「待处理」领走，等于又回到白天抢线程。</p>
 */
@Component
public class MemberProfileExportStrategy implements ExportTaskStrategy {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MemberProfileExportStrategy.class);
    @Resource
    private MemberProfileExportService memberProfileExportService;

    @Override
    public String execute(ExportTaskBo task) {
        try {
            // 入参解析、出件形态（PDF / zip）都在服务里处理；needAttachments 恒为 false，不依赖 COS 打包回调
            return memberProfileExportService.export(task);
        } catch (Exception e) {
            // 框架只会把 e.getMessage() 写进任务 error_msg；NPE 这类没有 message 的异常会让用户只看到"处理失败"，
            // 这里统一包一层带异常类型的文案，导出任务列表能直接看出原因
            log.error("会员信息表导出任务执行失败 taskId={}", task == null ? null : task.getId(), e);
            throw new BizException("会员信息表导出失败：" + describe(e));
        }
    }

    /**
     * 异常描述：优先用 message，没有 message 时退回异常类型（NPE 常见）
     */
    private String describe(Exception e) {
        String message = e == null ? null : StringUtils.trimToNull(e.getMessage());
        return message == null ? (e == null ? "未知错误" : e.getClass().getSimpleName()) : message;
    }

    @Override
    public String getTaskType() {
        return TaskTypeEnum.MEMBER_PROFILE_EXPORT.getType();
    }
}
