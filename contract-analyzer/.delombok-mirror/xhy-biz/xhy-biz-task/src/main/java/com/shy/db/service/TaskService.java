package com.shy.db.service;

import com.shy.common.vo.TaskExecutorVo;
import com.shy.db.dto.TaskStatDto;
import com.shy.db.entity.XhyTask;
import com.shy.db.entity.XhyTaskExecutor;
import com.shy.db.vo.NoticeBatchResultVo;
import com.shy.db.vo.ReceiptVO;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @Description 会员任务服务类
 * @createTime 2025年01月07日 10:21:00
 */
public interface TaskService {

    /**
     * 表决任务业务类型：finalCommentVote 终评议事表决（项目申报）/ normalVote 普通议事表决。
     * 由表决侧创建任务时写入 xhy_task.source_biz_type，task 域不再反查表决域
     */
    String SOURCE_BIZ_FINAL_COMMENT_VOTE = "finalCommentVote";
    String SOURCE_BIZ_NORMAL_VOTE = "normalVote";
    String SOURCE_BIZ_ACTIVITY_VOTE = "activityVote";
    String SOURCE_BIZ_PROJECT_DIFFERENCE_ELECTION = "projectDifferenceElection";

    Map<String, Object> taskList(Integer shId, String title, Integer page, Integer size);

    void createTask(XhyTask task);

    void createUserTask(XhyTask task, List<Long> userIds);

    /**
     * 查询任务有效执行人（0-未完成 / 1-已完成），已失效（-1）不返回。
     */
    List<TaskExecutorVo> getTaskExecutorList(Integer shId, Long taskId);

    /**
     * 给已有用户任务追加单个执行人（不新建任务）。
     */
    void addUserTaskExecutor(Long taskId, Long userId);

    /**
     * 更新单个用户任务执行人的状态：0-未完成 1-已完成 -1-已失效。
     */
    void updateUserTaskExecutorStatus(Long taskId, Long userId, Integer executeStatus);

    Map<String, Object> myTaskList(Integer shId, Long userId, Integer executeStatus, String taskType,
                                   Boolean supportProjectDifferenceElection, Integer page, Integer size);

    int countMyTask(Integer shId, Long userId, Boolean supportProjectDifferenceElection);

    void updateTakTitle(Long id, String title);

    void updateTakTitle(Long id, String title, Integer shId);

    void updateStartTime(Long id, Date startTime);

    void updateStartTime(Long id, Date startTime, Integer shId);

    void updateEndTime(Long id, Date endTime);

    void updateEndTime(Long id, Date endTime, Integer shId);

    Map<String,Object> executorList(Integer shId, Long taskId, String memberName, Boolean executeStatus, Integer page, Integer size);

    TaskExecutorVo executorDetail(Long executorId);

    TaskExecutorVo executorDetail(Long executorId, Integer shId);

    void noticeAll(Integer shId, Long taskId, Integer userTypes);

    void noticeSingle(Integer shId, Long executorId, Integer userType);

    /**
     * 勾选执行人批量通知：会员只发代表人，任职/用户发本人；无接收人或已完成的跳过。
     *
     * @param shId        机构
     * @param taskId      任务
     * @param executorIds 勾选的执行人记录 id
     * @return 成功/跳过条数
     */
    NoticeBatchResultVo noticeBatch(Integer shId, Long taskId, List<Long> executorIds);

    /**
     * 批量通知并指定通道：sendType 1=站内+微信+短信兜底，3=站内+微信（不发短信）。
     * 表决发起/补充投票人自动通知时传 3，避免无信息量的兜底短信。
     */
    NoticeBatchResultVo noticeBatch(Integer shId, Long taskId, List<Long> executorIds, Integer sendType);

    Map<Long, XhyTask> getTaskMapByExecutorIds(List<Long> taskExecutorIds);

    List<ReceiptVO> messageRecord(Integer shId, Long executorId);

    /**
     * 活动表决：按参会代表 userId 通知其在本次任务下的执行人记录。
     * <p>走任务通知口径（`type=TASK`、`link_id=executorId`），与任务详情「消息通知」一致，
     * 通知记录因此能在任务维度查到；已完成的人由批量通知跳过。</p>
     *
     * @param shId    协会 id
     * @param taskId  表决任务 id
     * @param userIds 参会代表 userId（执行人 subject_id）
     * @return 实际生成通知的执行人数
     */
    int noticeVoteAttendees(Integer shId, Long taskId, List<Long> userIds);

    XhyTask taskDetail(Long id);

    XhyTask taskDetail(Long id, Integer shId);

    /**
     * 根据任务执行人id获取处理人记录
     */
    XhyTaskExecutor getExecutorById(Long executorId);

    /**
     * 表决任务业务类型：finalCommentVote（终评议事表决）/ normalVote（普通议事表决）
     */
    String getSourceBizType(Long taskId);

    void updateExecutorStatus(Long executorId, Long userId);

    void deleteTask(List<Long> id);

    void deleteTask(List<Long> id, Integer shId);

    void batchUpdateExecutorStatus(Integer shId, Long memberId, Integer taskType, Long executeUser);

    /**
     * 根据任务id和主体id获取处理人
     * @return
     */
    XhyTaskExecutor getExecutorBySubjectId(Long taskId, Long subjectId);

    /**
     * 根据任务id和主体id更新处理人状态为完成
     * @param taskId 任务id
     * @param subjectId 主体id
     * @param executeUser 完成人userId
     */
    void updateExecutorStatus(Long taskId, Long subjectId, Long executeUser);

    /**
     * 根据主键更新任务信息
     * @param task
     * @return
     */
    int updateTaskWithNull(XhyTask task);

    /**
     * 统计任务完成情况
     * @return
     */
    List<TaskStatDto> statTask(List<Long> taskIds);

    XhyTaskExecutor getExecutorBySubjectIds(Long taskId, List<Long> subjectIds);

    XhyTask findTaskByLink(Integer shId, Integer linkType, Long linkId, String sourceBizType);

    void completeUserExecutor(Integer shId, Long taskId, Long executorId, Long userId);

    void invalidateProjectTask(Integer shId, Long taskId);

    void invalidateFinalCommentTask(Integer shId, Long taskId);

    /**
     * 批量按主键查任务（带租户与未删过滤），供活动域按关联关系回填任务信息。
     *
     * @param shId    协会 ID
     * @param taskIds 任务 ID 集合（null 元素会被忽略）
     * @return taskId → 任务；查不到的 ID 不在 Map 中
     */
    Map<Long, XhyTask> getTaskMapByIds(Integer shId, List<Long> taskIds);

    /**
     * 按业务关联（link_type + link_id）查任务列表（未删），用于判断"该业务是否已有进行中的任务"。
     */
    List<XhyTask> findTasksByLink(Integer shId, Integer linkType, Long linkId);

    /**
     * 批量按业务关联查任务（未删）：供列表场景一次判断"哪些业务已经发起过任务"，避免循环查库。
     */
    List<XhyTask> findTasksByLinkIds(Integer shId, Integer linkType, List<Long> linkIds);

    /**
     * 给已有用户任务批量追加执行人（跳过已在名单中的人），返回新增人数。
     * <p>与单人版 {@link #addUserTaskExecutor(Long, Long)} 同一套校验，批量插入避免循环调 Mapper。</p>
     */
    int batchAddUserTaskExecutors(Integer shId, Long taskId, List<Long> userIds);
}
