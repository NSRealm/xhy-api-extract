package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.ExportTaskBo;
import com.shy.common.bo.UserBo;
import com.shy.common.enums.ExportTaskStatusEnum;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.common.util.TokenUtils;
import com.shy.db.dao.XhyExportTaskMapper;
import com.shy.db.entity.XhyExportTask;
import com.shy.db.handler.ExportTaskHandler;
import com.shy.db.service.ExportTaskService;
import com.shy.db.spi.export.ExportTaskLimitSpi;
import com.shy.db.spi.member.MemberUserSpi;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.ExportTaskVo;
import org.redisson.api.RLock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ExportTaskServiceImp implements ExportTaskService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ExportTaskServiceImp.class);
    // 操作人姓名回填经 MemberUserSpi（kernel 不反向依赖 member 域）
    @Autowired
    private MemberUserSpi memberUserSpi;
    @Resource
    private XhyExportTaskMapper taskMapper;
    @Resource
    private TokenUtils tokenUtils;
    @Resource
    private ExportTaskHandler taskHandler;
    @Resource
    private RedisUtil redisUtil;
    // 管理员导出任务数上限经 SPI 读取（kernel 不反向依赖 admin 域）
    @Resource
    private ExportTaskLimitSpi exportTaskLimitSpi;
    // 回收卡死任务时要 HEAD 一下结果对象是否已产出
    @Resource
    private COSClientUtils cosClientUtils;

    @Override
    public Map<String, Object> exportTaskList(Integer shId, Integer page, Integer size, Long userId) {
        PageHelper.startPage(page, size);
        List<XhyExportTask> list = findByShId(shId, userId);
        List<ExportTaskVo> voList = new ArrayList<>();
        if (CommonUtil.collectionIsNotNull(list)) {
            List<Long> userIds = list.stream().map(XhyExportTask::getUserId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
            if (CommonUtil.collectionIsNotNull(userIds)) {
                Map<Long, UserBo> userMap = memberUserSpi.getByIds(userIds);
                for (XhyExportTask task : list) {
                    ExportTaskVo taskVo = new ExportTaskVo();
                    BeanUtils.copyProperties(task, taskVo);
                    TaskTypeEnum typeEnum = TaskTypeEnum.getByType(task.getType());
                    if (typeEnum != null) {
                        taskVo.setType(typeEnum.getTypeName());
                    }
                    if (task.getUserId() != null) {
                        taskVo.setOperator(userMap.getOrDefault(task.getUserId(), new UserBo()).getUsername());
                    }
                    voList.add(taskVo);
                }
            }
        }
        Map<String, Object> map = new HashMap<>();
        map.put("count", ((int) PageInfo.of(list).getTotal()));
        map.put("list", voList);
        return map;
    }

    private List<XhyExportTask> findByShId(Integer shId, Long userId) {
        ZPExample example = new ZPExample(XhyExportTask.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", false);
        if (userId != null) {
            example.and().andEqualTo("userId", userId);
        }
        example.setOrderByClause(" create_time desc ");
        return taskMapper.selectByExample(example);
    }

    @Override
    public void addTask(Integer shId, String reqParams, String exportTitle, TaskTypeEnum taskTypeEnum, HttpServletRequest request) {
        XhyPrincipal principal = tokenUtils.getPrincipal(request);
        addTask(shId, reqParams, exportTitle, taskTypeEnum.getType(), principal.getUserId());
    }

    @Override
    public void addTask(Integer shId, String reqParams, String exportTitle, String taskType, Long userId) {
        if (TaskTypeEnum.ALL_DATA_BACKUP.getType().equals(taskType)) {
            AssertUtils.notNull(userId, "全量导出操作人");
            // 全量导出按账号共用一个名额，不随协会或筛选条件变化。
            RLock lock = redisUtil.getLock("ALL_DATA_BACKUP_SUBMIT:" + userId);
            AssertUtils.error(!lock.tryLock(), "全量导出任务正在提交，请稍后再试");
            try {
                ZPExample example = new ZPExample(XhyExportTask.class);
                example.and().andEqualTo("userId", userId).andEqualTo("type", taskType).andEqualTo("deleted", false).andIn("taskStatus", Arrays.asList(ExportTaskStatusEnum.WAIT_DEAL.getStatus(), ExportTaskStatusEnum.SCHEDULE_DEALING.getStatus(), ExportTaskStatusEnum.DEALING.getStatus()));
                AssertUtils.error(taskMapper.selectCountByExample(example) > 0, "您已有一条未完成的全量导出任务，请等待任务结束后再试");
                insertTask(shId, reqParams, exportTitle, taskType, userId);
            } finally {
                lock.unlock();
            }
            // 全量导出由定时任务领取，入库即完成提交。
            return;
        }
        // 会员信息表批量导出：定时调度类任务不占白天的账号名额（见 countUnfinished），
        // 但必须自己限一条未完成——夜间任务一次只跑一条，排十条要跑好几天，用户会以为丢了。
        // 「统计 + 插入」要串行：否则连点并发会各自通过校验，夜里跑两遍同样的 2000 人任务。
        if (TaskTypeEnum.MEMBER_PROFILE_BATCH_EXPORT.getType().equals(taskType)) {
            AssertUtils.notNull(userId, "导出操作人");
            String lockKey = "MEMBER_PROFILE_BATCH_SUBMIT:" + userId;
            AssertUtils.error(!redisUtil.tryLock(lockKey, 5000), "会员信息表导出正在提交，请稍后再试");
            try {
                ZPExample example = new ZPExample(XhyExportTask.class);
                example.and().andEqualTo("userId", userId).andEqualTo("type", taskType).andEqualTo("deleted", false).andIn("taskStatus", Arrays.asList(ExportTaskStatusEnum.WAIT_DEAL.getStatus(), ExportTaskStatusEnum.SCHEDULE_DEALING.getStatus(), ExportTaskStatusEnum.DEALING.getStatus()));
                AssertUtils.error(taskMapper.selectCountByExample(example) > 0, "您已有一条会员信息表批量导出任务未完成，请等待处理结束后再提交");
                insertTask(shId, reqParams, exportTitle, taskType, userId);
            } finally {
                redisUtil.del(lockKey);
            }
            // 定时任务领取，入库即完成提交
            return;
        }
        Integer limit = userId == null ? null : exportTaskLimitSpi.getLimitByUserId(userId);
        if (limit == null) {
            insertTask(shId, reqParams, exportTitle, taskType, userId);
        } else {
            // 加锁让「统计未完成数 + 插入」串行，避免连点并发时都通过校验
            String lockKey = "EXPORT_TASK_SUBMIT:" + userId;
            AssertUtils.error(!redisUtil.tryLock(lockKey, 5000), "您有导出任务正在处理中，请耐心等待");
            try {
                // 相同业务、类型和筛选参数的附件只保留一条未完成任务；不同参数仍按个人总上限处理
                AssertUtils.error(hasSameUnfinishedTask(userId, shId, taskType, reqParams), "相同导出任务正在处理中，请耐心等待");
                AssertUtils.error(countUnfinished(userId) >= limit, "您有导出任务正在处理中，请耐心等待");
                insertTask(shId, reqParams, exportTitle, taskType, userId);
            } finally {
                redisUtil.del(lockKey);
            }
        }
        // 定时调度类任务（全量备份、会员信息表批量导出）入库即结束，等夜间定时任务来领取；
        // 只有即时类任务才触发处理器，否则白天会和大批量任务抢只有 2 个核的导出线程
        TaskTypeEnum scheduledType = TaskTypeEnum.getByType(taskType);
        if (scheduledType == null || !TaskTypeEnum.isScheduled(scheduledType)) {
            taskHandler.beginDealTask();
        }
    }

    private int countUnfinished(Long userId) {
        ZPExample example = new ZPExample(XhyExportTask.class);
        Example.Criteria criteria = example.and().andEqualTo("userId", userId).andEqualTo("deleted", false).andIn("taskStatus", Arrays.asList(ExportTaskStatusEnum.WAIT_DEAL.getStatus(), ExportTaskStatusEnum.DEALING.getStatus()));
        // 排队等夜间定时任务跑的导出（全量备份、会员信息表批量）不占白天的账号名额：
        // 否则用户白天提交一次批量，整段时间里所有即时导出都会被「您有导出任务正在处理中」拦掉
        for (TaskTypeEnum type : TaskTypeEnum.values()) {
            if (TaskTypeEnum.isScheduled(type)) {
                criteria.andNotEqualTo("type", type.getType());
            }
        }
        return taskMapper.selectCountByExample(example);
    }

    private boolean hasSameUnfinishedTask(Long userId, Integer shId, String taskType, String reqParams) {
        ZPExample example = new ZPExample(XhyExportTask.class);
        
        // 定时任务领取后是 SCHEDULE_DEALING，漏了它会让同参任务被重复提交、夜里再跑一遍
        example.and().andEqualTo("userId", userId).andEqualTo("shId", shId).andEqualTo("type", taskType).andEqualTo("reqParams", reqParams).andEqualTo("deleted", false).andIn("taskStatus", Arrays.asList(ExportTaskStatusEnum.WAIT_DEAL.getStatus(), ExportTaskStatusEnum.SCHEDULE_DEALING.getStatus(), ExportTaskStatusEnum.DEALING.getStatus()));
        // 已知局限：req_params 是 json 列，MySQL 里 JSON 与字符串比较不按内容相等，
        // 这条精确去重对 json 列实际不生效（历史存量问题）。真正的护栏是个人未完成上限，
        // 以及 addTask 里给定时调度类任务单独加的「同类只许一条未完成」。
        return taskMapper.selectCountByExample(example) > 0;
    }

    private void insertTask(Integer shId, String reqParams, String exportTitle, String taskType, Long userId) {
        XhyExportTask task = new XhyExportTask();
        task.setId(SequenceUtils.getLongSequence());
        task.setReqParams(reqParams);
        task.setType(taskType);
        task.setExportTitle(exportTitle);
        task.setShId(shId);
        task.setTaskStatus(ExportTaskStatusEnum.WAIT_DEAL.getStatus());
        task.setUserId(userId);
        taskMapper.insertSelective(task);
    }

    @Override
    public void updateTask(ExportTaskBo taskBo) {
        XhyExportTask task = new XhyExportTask();
        BeanUtils.copyProperties(taskBo, task);
        if (CommonUtil.isNotBlank(task.getErrorMsg())) {
            task.setTaskStatus(ExportTaskStatusEnum.FAIL.getStatus());
        }
        taskMapper.updateByPrimaryKeySelective(task);
    }

    @Override
    public void updateTask(XhyExportTask exportTask) {
        taskMapper.updateByPrimaryKeySelective(exportTask);
    }

    @Override
    public void failBackupTask(Long taskId, String errorMsg) {
        XhyExportTask update = new XhyExportTask();
        update.setTaskStatus(ExportTaskStatusEnum.FAIL.getStatus());
        update.setErrorMsg(errorMsg);
        ZPExample example = new ZPExample(XhyExportTask.class);
        example.and().andEqualTo("id", taskId).andEqualTo("type", TaskTypeEnum.ALL_DATA_BACKUP.getType()).andEqualTo("deleted", false).andIn("taskStatus", Arrays.asList(ExportTaskStatusEnum.SCHEDULE_DEALING.getStatus(), ExportTaskStatusEnum.DEALING.getStatus()));
        taskMapper.updateByExampleSelective(update, example);
    }

    @Override
    public int recoverStaleExportTasks(List<String> types, int staleHours) {
        if (CollUtil.isEmpty(types)) {
            return 0;
        }
        long staleMillis = Math.max(1, staleHours) * 3600000L;
        ZPExample example = new ZPExample(XhyExportTask.class);
        example.and().andIn("type", types).andIn("taskStatus", Arrays.asList(ExportTaskStatusEnum.DEALING.getStatus(), ExportTaskStatusEnum.SCHEDULE_DEALING.getStatus())).andEqualTo("deleted", false).andLessThan("updateTime", new Date(System.currentTimeMillis() - staleMillis));
        List<XhyExportTask> staleTasks = taskMapper.selectByExample(example);
        if (CollUtil.isEmpty(staleTasks)) {
            return 0;
        }
        int handled = 0;
        for (XhyExportTask staleTask : staleTasks) {
            XhyExportTask update = new XhyExportTask();
            update.setUpdateTime(new Date());
            // 结果地址对应的对象还在，说明文件其实已经产出（只是回调没来），直接算成功，别让用户白等
            boolean resultReady = CommonUtil.isNotBlank(staleTask.getResult()) && cosClientUtils.getCosObjectContentLength(staleTask.getResult()) > 0;
            if (resultReady) {
                update.setTaskStatus(ExportTaskStatusEnum.SUCCESS.getStatus());
            } else {
                update.setTaskStatus(ExportTaskStatusEnum.FAIL.getStatus());
                update.setErrorMsg("执行中断（发布/重启或打包回调丢失），请重新提交导出");
            }
            // 条件更新：带「仍在处理中」谓词再改，避免 select 与 update 之间任务已完成、成功状态被盲写成失败
            ZPExample condition = new ZPExample(XhyExportTask.class);
            condition.and().andEqualTo("id", staleTask.getId()).andIn("taskStatus", Arrays.asList(ExportTaskStatusEnum.DEALING.getStatus(), ExportTaskStatusEnum.SCHEDULE_DEALING.getStatus()));
            handled += taskMapper.updateByExampleSelective(update, condition);
        }
        return handled;
    }

    @Override
    public void fillAttachmentSize(Long taskId, String fileUrl) {
        if (taskId == null || CommonUtil.isBlank(fileUrl)) {
            return;
        }
        try {
            // 用 HEAD 拿对象大小：非本桶资源或查询失败返回 -1，此时不写，避免把 -1 当大小显示
            long length = cosClientUtils.getCosObjectContentLength(fileUrl);
            if (length > 0) {
                XhyExportTask update = new XhyExportTask();
                update.setId(taskId);
                update.setAttachmentSize(length);
                taskMapper.updateByPrimaryKeySelective(update);
            }
        } catch (Exception e) {
            // 大小只是列表展示用，失败不影响出件结果
            log.warn("回填附件大小失败 taskId={} url={}", taskId, fileUrl, e);
        }
    }

    @Override
    public void updateUploadSize(Long taskId, Long fileSize) {
        taskMapper.updateUploadSize(taskId, fileSize);
    }

    @Override
    public List<ExportTaskBo> findToDo(List<String> types) {
        ZPExample example = new ZPExample(XhyExportTask.class);
        Example.Criteria criteria = example.and().andEqualTo("taskStatus", ExportTaskStatusEnum.WAIT_DEAL.getStatus()).andEqualTo("deleted", 0);
        if (CollUtil.isNotEmpty(types)) {
            criteria.andIn("type", types);
        }
        List<XhyExportTask> tasks = taskMapper.selectByExample(example);
        return tasks.stream().map(XhyExportTask::trans2Bo).collect(Collectors.toList());
    }

    // 方法名是 find 前缀（切面默认判读库），但这里要 select ... for update 再改状态，必须显式钉到写库：
    // 不要把「走写库」这件事交给 @Transactional 与切面的生效顺序去赌
    @Override
    @Transactional(rollbackFor = Exception.class)
    @DataSource(DataSourceType.WRITE)
    public List<XhyExportTask> findToDoForUpdate(List<String> types, Integer limit) {
        //查询待办任务
        List<XhyExportTask> taskList = taskMapper.findToDoForUpdate(types, limit);
        //更新任务状态为处理中
        if (CollUtil.isNotEmpty(taskList)) {
            List<XhyExportTask> updateTasks = taskList.stream().map(e -> {
                XhyExportTask task = new XhyExportTask();
                task.setId(e.getId());
                task.setTaskStatus(ExportTaskStatusEnum.SCHEDULE_DEALING.getStatus());
                return task;
            }).collect(Collectors.toList());
            taskMapper.batchUpdateSelective(updateTasks);
        }
        return taskList;
    }

    // COS 回调须读到压缩任务提交前刚保存的结果地址。
    @Override
    @DataSource(DataSourceType.WRITE)
    public XhyExportTask getById(long taskId) {
        return taskMapper.selectByPrimaryKey(taskId);
    }
}
