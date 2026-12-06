package com.shy.db.service;

import com.shy.common.bo.FormPageBo;
import com.shy.db.bo.CommitteeActivityCreateBo;
import com.shy.db.vo.CommitteeActivityAddVo;
import com.shy.db.vo.CommitteeActivityDetailVo;
import com.shy.db.vo.CommitteeActivityDraftVo;
import com.shy.db.vo.CommitteeActivityPageVo;
import com.shy.db.vo.CommitteeApplyFormVo;

import java.util.Date;
import java.util.List;

/**
 * 专委会活动（活动台账）业务层：台账列表/详情、申请表单获取、发起活动编排、删除、「我的申请」、
 * AI 活动草稿与创建活动关联。
 * <p>
 * 与通用阶段任务引擎的分工：本层只处理"业务字段 + 业务数据范围"，阶段推进/任务提交/确认/退回一律走
 * {@link StageInstanceService}；业务表通过 stage_instance_id 单向引用通用实例，通过 topic_id 引用申报主题
 * （主题 id 同时作为阶段配置的「配置归属」），通用侧不感知任何业务列。
 * <p>
 * 数据范围（不信任前端传参）：总会身份（adminBranch=0）可看/操作全部专委会；分支机构身份强制按
 * 自身身份的 adminBranch 过滤（台账 branch_id、发起活动的 owner_branch_id 均取自登录上下文）。
 * <p>
 * 主题上下线口径：**只有「发起」校验主题状态**；台账详情、阶段填报、申请记录查询不校验，
 * 否则主题一下线，分支机构连在途申请都打不开（在途入口是「我的申请」）。
 */
public interface CommitteeActivityService {

    /**
     * 主题内申请记录分页列表：业务字段 + 当前阶段/实例状态，并附该主题的阶段数量（节点条口径）。
     *
     * @param shId           协会id（须与登录上下文一致）
     * @param topicId        所属主题id（必填：列表只在该主题内统计）
     * @param branchId       专委会筛选（仅总会身份可用；分支机构身份忽略该入参、强制取自身）
     * @param stageId        当前阶段筛选（按配置阶段 id 匹配快照 ref_stage_id）
     * @param keyword        关键字（活动名称/提交人，左模糊）
     * @param startTimeBegin 活动开始时间起（含）
     * @param startTimeEnd   活动开始时间止（含）
     * @param page           页码，从 1 开始
     * @param size           每页条数
     */
    CommitteeActivityPageVo getActivityPage(Integer shId, Long topicId, Integer branchId, Long stageId, String keyword,
                                            Date startTimeBegin, Date startTimeEnd, int page, int size);

    /**
     * 「我的申请」分页列表（分支机构专用）：本会**跨主题**的全部台账记录（含已下线主题），
     * 保证主题下线后分支仍能继续处理在途申请。不返回阶段节点条（跨主题阶段不同，混算无意义）。
     */
    CommitteeActivityPageVo getMyActivityPage(Integer shId, String keyword, Long stageId, Date startTimeBegin,
                                             Date startTimeEnd, int page, int size);

    /**
     * 取某主题的申请表单（发起活动页渲染用）：申请表单 = 该主题阶段配置里「第一个阶段的第一张任务」
     * （服务端判定，前端不传 taskId）。未初始化/主题不可发起时抛业务异常。
     */
    CommitteeApplyFormVo getApplyForm(Integer shId, Long topicId);

    /**
     * 保存活动申请草稿（**全部同一事务**）：身份只认登录专委会。
     * 本专委会在该主题下没有「第一张任务尚未正式提交」的台账时，建阶段实例和台账但不提交；
     * 已有则覆盖草稿并按当前答案更新能解析的业务列。名称没填记「未命名活动」，不校验必填和时间先后。
     *
     * @return 台账 id
     */
    Long saveApplyDraft(Integer shId, Long topicId, String remark, List<FormPageBo> pages, Integer applyBranchId,
                        Long applyUserId, String applyUserName);

    /**
     * 发起活动编排（**全部同一事务**）：
     * 校验发起人是分支机构身份 + 主题已上线未截止 → 按附录 B 从申请表单答案回填业务列（缺必填列直接拒绝）
     * → 校验开始时间 ≤ 结束时间。本专委会在该主题下已有未提交申请时，更新这条台账并把草稿提升为正式提交，
     * 不新建第二条；否则建阶段流实例并落第一条提交记录（seq=1）。
     *
     * @param shId          协会id（须与登录上下文一致）
     * @param topicId       所属申报主题id
     * @param remark        申请说明（为空时使用默认说明，提交记录必填）
     * @param pages         申请表单各页答案
     * @param applyBranchId 发起人所属专委会（取自登录身份 adminBranch，非总会且与登录身份一致才放行）
     * @param applyUserId   发起人用户id
     * @param applyUserName 发起人姓名快照（提交人列取该值）
     */
    CommitteeActivityAddVo add(Integer shId, Long topicId, String remark, List<FormPageBo> pages, Integer applyBranchId,
                               Long applyUserId, String applyUserName);

    /**
     * 活动详情：业务字段（含所属主题、已关联活动）+ 通用阶段流实例详情（实例 + 阶段条），
     * 并做数据范围校验（分支机构只能看本会活动；不看主题上下线）。
     */
    CommitteeActivityDetailVo getActivityDetail(Integer shId, Long activityId);

    /**
     * 删除活动（软删）：同事务软删活动主体与其阶段流实例。
     * 权限：总会身份可删任意；分支机构身份只能删 branch_id = 自身身份的专委会活动。
     */
    void delete(Integer shId, Long activityId);

    /**
     * AI 生成活动草稿（**不落库、无事务**）：读取该台账记录所属实例的全部已提交表单答案（只取文本类），
     * 调 xhy-ai-agent 结构化生成活动主体字段，返回给前端弹窗确认/修改。
     * <p>
     * 失败处理：agent 不可达/超时/输出不合法 → 抛「智能生成失败，可手动创建活动或稍后重试」；
     * 推进阶段已经提交，不会因此回滚。
     *
     * @param authorization 当前管理员请求的 Authorization 头（透传给 agent 回源鉴权）
     */
    CommitteeActivityDraftVo buildActivityDraft(Integer shId, Long activityId, String authorization);

    /**
     * 按管理员确认后的字段创建活动并回写关联（**同一事务**）：
     * 插入 xhy_activity（所属专委会 = 台账 branch_id，默认未发布）→ 条件回写
     * {@code xhy_committee_activity.activity_id}（WHERE activity_id IS NULL），0 行即"已创建过"。
     * <p>
     * 注意：事务内不调用 AI/HTTP（草稿在本方法之前由前端触发生成），避免长事务等外部系统。
     *
     * @return 新建活动 id（xhy_activity.id）
     */
    Long createActivity(Integer shId, CommitteeActivityCreateBo bo, Long userId, String userName);
}
