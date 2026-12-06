package com.shy.common.export.template;

import com.shy.common.bo.ExportTaskBo;
import com.shy.common.dto.export.ExportDto;
import com.shy.common.enums.ExportTaskStatusEnum;
import com.shy.common.export.factory.ExportTaskStrategyFactory;
import com.shy.common.export.strategy.ExportTaskStrategy;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.JsonUtils;
import com.shy.common.util.RedisUtil;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;
import java.util.List;

/**
 * 导出任务处理模板
 */
@Component
public abstract class AbstractExportTaskTemplate {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AbstractExportTaskTemplate.class);
    @Resource
    private ExportTaskStrategyFactory strategyFactory;
    @Resource
    private RedisUtil redisUtil;
    @Resource
    private COSClientUtils cosClientUtils;

    /**
     * 开始处理任务
     */
    @Async("heavyTaskExecutor")
    public void beginDealTask() {
        if (redisUtil.tryLock(getRedisLockKey(), 600 * 1000)) {
            try {
                dealTasks();
            } finally {
                redisUtil.del(getRedisLockKey());
            }
        }
    }

    /**
     * 处理所有待处理任务
     */
    public void dealTasks() {
        List<ExportTaskBo> taskList = findToDo();
        if (CommonUtil.collectionIsNotNull(taskList)) {
            log.info("开始处理导出任务，数量：{}", taskList.size());
            for (ExportTaskBo task : taskList) {
                try {
                    processTask(task);
                } catch (Exception e) {
                    log.error("任务处理异常，任务ID：{}，错误信息：{}", task.getId(), e.getMessage(), e);
                    // 更新任务状态为失败
                    updateTaskStatus(task.getId(), ExportTaskStatusEnum.FAIL.getStatus());
                }
            }
            // 处理完后继续查询数据库是否存在待处理的任务
            dealTasks();
        } else {
            log.info("没有待处理的导出任务");
        }
    }

    /**
     * 处理单个任务
     * 
     * @param task 任务对象
     */
    public void processTask(ExportTaskBo task) {
        // 1. 参数校验
        validateTask(task);
        // 2. 更新任务状态为处理中
        updateTaskStatus(task.getId(), ExportTaskStatusEnum.DEALING.getStatus());
        String exportUrl = "";
        String errorMsg = "";
        boolean isException = false;
        try {
            // 3. 执行导出任务
            exportUrl = executeExport(task);
            // 4. 后置处理
            postProcess(task, exportUrl);
        } catch (Exception e) {
            isException = true;
            errorMsg = e.getMessage();
            log.error("导出任务执行异常，任务ID：{}，错误信息：{}", task.getId(), errorMsg, e);
        } finally {
            // 5. 更新任务结果
            updateTaskResult(task, exportUrl, errorMsg, isException);
        }
    }

    /**
     * 校验任务参数
     */
    protected void validateTask(ExportTaskBo task) {
        AssertUtils.error(task == null, "任务对象不能为空");
        AssertUtils.error(CommonUtil.isBlank(task.getType()), "任务类型不能为空");
        AssertUtils.error(!strategyFactory.supports(task.getType()), "不支持的任务类型：" + task.getType());
    }

    /**
     * 执行导出任务
     */
    protected String executeExport(ExportTaskBo task) throws Exception {
        ExportTaskStrategy strategy = strategyFactory.getStrategy(task.getType());
        AssertUtils.error(strategy == null, "未找到对应的处理策略");
        return strategy.execute(task);
    }

    /**
     * 后置处理（子类可重写）
     */
    protected void postProcess(ExportTaskBo task, String exportUrl) {
        // 默认空实现，子类可重写
    }

    /**
     * 获取待处理的任务
     */
    protected abstract List<ExportTaskBo> findToDo();

    /**
     * 更新任务状态
     */
    protected abstract void updateTaskStatus(Long taskId, Integer status);

    protected abstract String getProjectName();

    protected abstract String getRedisLockKey();

    /**
     * 更新任务结果
     */
    protected void updateTaskResult(ExportTaskBo task, String exportUrl, String errorMsg, boolean isException) {
        task.setId(task.getId());
        task.setResult(exportUrl);
        task.setErrorMsg(errorMsg);
        ExportDto exportDto = JsonUtils.jsonToPojo(task.getReqParams(), ExportDto.class);
        // 判断最终状态
        if (isException || CommonUtil.isBlank(exportUrl)) {
            // 有异常或没有URL则置为失败
            task.setTaskStatus(ExportTaskStatusEnum.FAIL.getStatus());
        } else {
            // 判断导出是否需要附件，如果要附件，状态设置为打包中，不需要直接成功
            boolean needAttachments = exportDto != null && Boolean.TRUE.equals(exportDto.getNeedAttachments());
            if (needAttachments) {
                task.setTaskStatus(ExportTaskStatusEnum.DEALING.getStatus());
            } else {
                task.setTaskStatus(ExportTaskStatusEnum.SUCCESS.getStatus());
                // 直传 COS 立即成功的任务没有走压缩回调，需在此补附件大小（与 callback 中逻辑一致）
                fillAttachmentSizeFromCos(task, exportUrl);
            }
        }
        updateTaskResult(task);
    }

    private void fillAttachmentSizeFromCos(ExportTaskBo task, String exportUrl) {
        if (CommonUtil.isBlank(exportUrl)) {
            return;
        }
        try {
            long len = cosClientUtils.getCosObjectContentLength(exportUrl);
            if (len > 0) {
                task.setAttachmentSize(len);
            }
        } catch (Exception e) {
            log.warn("导出任务获取 COS 附件大小失败, taskId={}, url={}", task.getId(), exportUrl, e);
        }
    }

    protected abstract void updateTaskResult(ExportTaskBo task);
}
