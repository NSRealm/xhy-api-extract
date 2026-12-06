package com.shy.db.service;

import com.shy.db.entity.XhyMemberApply;

import java.util.List;

/**
 * 入会申请只读查询（member 域内，供配置/表单等使用，避免依赖 {@link UserApplyService}）。
 */
public interface UserApplyQueryService {

    XhyMemberApply getById(Long applyId);

    /**
     * 按 applyId + shId 查询入会申请，供管理端导出等场景校验租户归属。
     */
    XhyMemberApply getByIdAndShId(Long applyId, Integer shId);

    /**
     * 校验同一主体是否已有进行中的申请（仅新建申请即 id 为空时校验），有则抛业务异常
     */
    void checkApplyExist(XhyMemberApply memberApply, Integer branchId);

    XhyMemberApply getLastRecord(Integer shId, Long opUser);

    XhyMemberApply getByPractitionerType(Integer shId, Long practitionerType);

    List<XhyMemberApply> getByIds(List<Long> applyIds);

    List<XhyMemberApply> getByPayId(Integer shId, Integer payId);

    List<XhyMemberApply> findByPayId(Integer payId);

    /**
     * 按 payId 批量查询入会申请（未删除）
     */
    List<XhyMemberApply> findByPayIds(List<Integer> payIds);

    /**
     * 查询会员最早一条已通过的入会申请
     */
    XhyMemberApply getPassedJoinApplyByMemberId(Integer shId, Long memberId);

    List<XhyMemberApply> findPassedByMemberId(Integer shId, Long memberId);
}
