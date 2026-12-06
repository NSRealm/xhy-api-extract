package com.shy.db.service;

import com.shy.common.bo.ExportTaskBo;
import com.shy.common.export.TaskTypeEnum;
import com.shy.db.entity.XhyExportTask;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

public interface ExportTaskService {

    Map<String, Object> exportTaskList(Integer shId, Integer page, Integer size, Long userId);

    void addTask(Integer shId, String reqParams, String exportTitle, TaskTypeEnum taskTypeEnum, HttpServletRequest request);

    void addTask(Integer shId, String reqParams, String exportTitle, String taskType, Long userId);

    void updateTask(ExportTaskBo exportTaskDto);

    void updateTask(XhyExportTask exportTask);

    /** 全量备份调度失败时，只更新仍在处理中的任务，保留压缩回调已经写入的终态。 */
    void failBackupTask(Long taskId, String errorMsg);

    /**
     * 回收卡在「打包中 / 定时任务处理中」的任务：进程重启/发布、打包回调丢失后任务不会再有任何进展，
     * 而领取与配额都只认「待处理」，不回收就是永久卡住（用户拿不到文件，还占着账号名额）。
     *
     * <p>判定：结果地址对应的 COS 对象还在 → 说明文件其实已经产出，直接置成功；否则置失败并写原因。</p>
     *
     * @param types      任务类型（只回收这些类型）
     * @param staleHours 超过多少小时没有更新视为卡死
     * @return 处理条数
     */
    int recoverStaleExportTasks(List<String> types, int staleHours);

    /**
     * 出件后按结果地址回填附件大小（HEAD 结果对象）。
     * <p>即时任务走 {@code AbstractExportTaskTemplate} 会自己回填；定时任务链路（会员信息表批量导出）
     * 不经过模板，且改成后端自拼 zip 后也没有打包回调，不补这一步列表里的「附件大小」永远是 0。</p>
     *
     * @param taskId  任务 id
     * @param fileUrl 结果地址（zip 或 pdf）
     */
    void fillAttachmentSize(Long taskId, String fileUrl);

    void updateUploadSize(Long taskId, Long fileSize);

    List<ExportTaskBo> findToDo(List<String> types);

    /**
     * 查询待处理定时任务
     * @param types 任务类型
     * @param limit 查询的数量限制（每次处理几个）
     */
    List<XhyExportTask> findToDoForUpdate(List<String> types, Integer limit);

    XhyExportTask getById(long taskId);
}
