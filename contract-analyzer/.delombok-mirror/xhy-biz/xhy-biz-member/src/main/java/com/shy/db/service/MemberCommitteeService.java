package com.shy.db.service;

import com.shy.db.entity.ZpMemberCommittee;
import com.shy.db.vo.CommitteeFollowStatusVo;
import com.shy.db.vo.MyCommitteeFollowVo;

import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @date 2022/8/12
 * @desc
 */
public interface MemberCommitteeService {

    List<Integer> getCommitteesByMemberId(Long memberId);

    /**
     * 差量同步会员关注的专委会（bug 8166）：只插入新增、只删除移除，未变的关注行不动（保留首次关注时间），
     * 并对每条真实变化写一条关注/取关记录。
     *
     * <p>关注关系的所有编辑入口都必须走这里（会员资料编辑、行内单字段、入会创建）；
     * 原先的全删全插 {@code deleteCommittees} + {@code addMemberCommittees} 已删除——它们不写日志、
     * 且会把未变的关注时间一起重置。</p>
     *
     * @param shId       协会 id
     * @param memberId   会员 id
     * @param committees 提交的专委会 id 全量集合；空集 = 全部取关
     */
    void updateMemberCommittees(Integer shId, Long memberId, List<Integer> committees);

    /**
     * 同上，显式指定操作人展示名。
     *
     * <p>会员创建后的富数据补齐在 {@code @Async + AFTER_COMMIT} 线程执行，拿不到请求上下文，
     * 必须由发布事件的请求线程先取好操作人并通过事件传进来；为空时才回退当前登录身份。</p>
     */
    void updateMemberCommittees(Integer shId, Long memberId, List<Integer> committees, String opUser);

    /**
     * 会员资料保存（会员单字段 / 编辑弹窗）专用，bug 8295：与 {@link #updateMemberCommittees} 同语义，
     * 但按会员等级的可关注专委会数上限校验「新增」。
     *
     * <p>只拦新增：存量已超限（上限被调低）时，只减少或不变的保存照常放行，避免老会员连资料都改不了。
     * 上限为 0 表示不允许关注任何专委会，任何新增都拦；只减少或不变仍放行。
     * 入会创建与富数据补齐不走这里，仍调 {@link #updateMemberCommittees}，不卡入会与审核。</p>
     */
    void updateMemberCommitteesWithLimit(Integer shId, Long memberId, List<Integer> committees);

    /**
     * 详情页新关注。先拼出该会员当前全部有效专委会再差量同步，并回写 committees 表单答案。
     * 已在名单里则直接成功，不重复写关注日志。
     */
    void updateFollowCommittee(Integer shId, Long memberId, Integer branchId);

    /**
     * 详情页取关。从完整名单去掉这一个再差量同步，并回写表单答案。
     * 没有有效行则直接成功。过期、机构停用或已删除仍可取关。
     */
    void updateUnfollowCommittee(Integer shId, Long memberId, Integer branchId);

    /**
     * 关注状态。userId 为空表示未登录。memberId 为空表示已登录但没有会籍。
     * 走写库，避免刚关注完立刻查状态落到只读副本。
     */
    CommitteeFollowStatusVo getCommitteeFollowStatus(Integer shId, Long userId, Long memberId, Integer branchId);

    /**
     * 当前会员已关注的专委会 id，按关注时间倒序去重。走写库。
     */
    List<Integer> getFollowedCommitteeIds(Integer shId, Long memberId);

    /**
     * 我关注的专委会。包含已停用、已删除的机构。不分页。走写库。
     */
    List<MyCommitteeFollowVo> getMyCommitteeFollowList(Integer shId, Long memberId);

    // 关注会员列表查询已迁到 MemberCommitteeQueryService（需要补会员表单答案，注在本实现里会成装配环）

    List<Long> getCommitteeMemberIds(Integer shId, List<Integer> branchIds);

    Map<Long, String> getCommitteesNamesByMemberIds(List<Long> memberIds);

    Map<Long, Map<Integer,Long>> getCommitteesByMemberIds(List<Long> memberIds);

    void batchInsert(List<ZpMemberCommittee> addList);

    void deleteByIds(List<Long> deleteIds);
}
