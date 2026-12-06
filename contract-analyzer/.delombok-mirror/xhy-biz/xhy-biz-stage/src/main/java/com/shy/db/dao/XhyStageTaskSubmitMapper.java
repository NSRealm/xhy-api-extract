package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyStageTaskSubmit;
import com.shy.db.vo.StageRecordVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 任务提交记录（xhy_stage_task_submit）。
 */
@Mapper
public interface XhyStageTaskSubmitMapper extends CustomerMapper<XhyStageTaskSubmit> {

    /**
     * 按实例批量统计各任务下指定提交状态的记录数（返回 taskId → 数量）。
     * 用途：任务状态派生（是否存在待确认/已退回/已确认）时一次取回，避免在循环里逐任务查库。
     * taskRecordStatus 传状态枚举值（1待确认 / 2已确认 / 3已退回）。
     */
    List<Map<String, Object>> countByInstanceAndStatus(@Param("shId") Integer shId, @Param("instanceId") Long instanceId,
                                                       @Param("taskRecordStatus") Integer taskRecordStatus);

    /**
     * 批量取这些实例下"已有提交记录（任一状态、未删除）"的实例任务（返回 instance_id / instance_task_id 两列）。
     * <p>
     * 用途：「同步未走到阶段」的"干净阶段"判定 —— 只有"该阶段下全部任务均无提交记录"的未来阶段才参与同步；
     * 因为**回退阶段**后上一阶段的快照会重新进入"未来阶段"视野，而它的任务可能已有已确认提交，
     * 这类阶段必须整段跳过（不改名/不排序/不删除，其任务也不新增/更新/删除）。
     * <p>
     * 走 idx_sh_instance_status(sh_id, instance_id, status, deleted) 的 sh_id + instance_id 等值前缀（不按状态过滤）；
     * 调用方（在途统计）用 BatchExecutor 分批传 instanceIds 并在内存按 instance_id 分组，避免逐实例查库。
     */
    List<Map<String, Object>> selectSubmittedTaskIdsByInstanceIds(@Param("shId") Integer shId,
                                                                 @Param("instanceIds") List<Long> instanceIds);

    /**
     * 批量统计各实例下指定状态的提交记录数（返回 instance_id / pending_count 两列）。
     * <p>
     * 用途：业务台账列表的「待处理」角标 —— 一次查回本页全部实例的条数，避免逐行查库。
     * 口径由调用方按身份传入 status：1 = 待确认（总会视角，等总会处理）；3 = 已退回（分支机构视角，待重提）。
     * <p>
     * 走 idx_sh_instance_status(sh_id, instance_id, status, deleted) 的 sh_id + instance_id + status 前缀。
     * instanceIds 为空时不发起查询（由调用方保证）。
     */
    List<Map<String, Object>> countPendingByInstanceIds(@Param("shId") Integer shId,
                                                        @Param("instanceIds") List<Long> instanceIds,
                                                        @Param("status") Integer status);

    /**
     * 查某实例下**全部提交记录**（含阶段/任务快照名、提交说明与确认信息），
     * 按 阶段顺序 → 任务顺序 → 份号 升序。
     * 用途：活动总览的「表单记录 / 申请汇总」一次取回，前端不再按阶段逐次调用。
     */
    List<StageRecordVo> selectInstanceRecords(@Param("shId") Integer shId, @Param("instanceId") Long instanceId);

    /**
     * 重提被退回的那一份：把 status 3（已退回）条件更新为 1（待确认），写入新的提交说明/提交时间/提交人，
     * 并**显式清空**上一轮的确认人 / 确认时间 / 确认意见（confirm_user_id / confirm_user_name /
     * confirm_time / confirm_remark 置 NULL）。
     * <p>
     * 条件：sh_id + id + status=3 + deleted=0 —— 并发或重复点击时影响 0 行，由调用方提示"状态已变更"。
     * 为什么不用 tk-mybatis 的 selective 更新：selective 会跳过 null 列，而上面四个确认字段**必须被清成 null**，
     * 否则新提交上还挂着上一次的退回原因（客户会看糊涂），故这里写显式 UPDATE。
     *
     * @param shId           协会id
     * @param id             提交记录id（xhy_stage_task_submit.id）
     * @param remark         新的提交说明
     * @param submitUserId   本次重提的操作人用户id（提交人应显示实际操作人，流水另留痕）
     * @param submitUserName 本次重提的操作人姓名
     * @param submitTime     新的提交时间（即重提时间）
     * @param updateTime     更新时间
     * @return 影响行数（0 = 该份已不是"已退回"状态）
     */
    int updateRejectedToPending(@Param("shId") Integer shId, @Param("id") Long id, @Param("remark") String remark,
                                @Param("submitUserId") Long submitUserId,
                                @Param("submitUserName") String submitUserName,
                                @Param("submitTime") Date submitTime, @Param("updateTime") Date updateTime);

    /**
     * 草稿提升为正式提交：status -1（草稿）→ 1（待确认），同时落份号、提交说明、提交人与提交时间。
     * <p>
     * 份号由调用方在**实例任务行锁内**算好（submit_count + 1）传入，保证并发下不重号。
     * 条件：sh_id + id + status=-1 + deleted=0 —— 并发或重复点击时影响 0 行，由调用方提示"状态已变更"。
     * 为什么不用 selective 更新：提升要写 null 语义的确认信息（清空上一轮），selective 会跳过 null 列。
     *
     * @param shId           协会id
     * @param id             草稿记录id（xhy_stage_task_submit.id）
     * @param seq            本次落成的份号（第几份）
     * @param remark         提交说明（选填，可为空）
     * @param submitUserId   提交人用户id
     * @param submitUserName 提交人姓名
     * @param submitTime     提交时间
     * @param updateTime     更新时间
     * @return 影响行数（0 = 该草稿已不是草稿状态）
     */
    int updateDraftToSubmitted(@Param("shId") Integer shId, @Param("id") Long id, @Param("seq") Integer seq,
                               @Param("remark") String remark, @Param("submitUserId") Long submitUserId,
                               @Param("submitUserName") String submitUserName, @Param("submitTime") Date submitTime,
                               @Param("updateTime") Date updateTime);
}
