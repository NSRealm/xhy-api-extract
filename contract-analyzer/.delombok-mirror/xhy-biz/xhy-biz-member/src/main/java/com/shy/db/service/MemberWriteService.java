package com.shy.db.service;

import com.shy.common.dto.MemberFullInfoDto;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.db.entity.TkUserDepart;
import com.shy.db.entity.XhyMember;

import java.util.List;

/**
 * 会籍写操作（新增/更新/删除会员主数据），编排层依赖通过 {@link MemberWriteOrchestrationHandler} 注入。
 */
public interface MemberWriteService {

    Long createMember(MemberFullInfoDto memberFullInfoDto);

    void updateMemberInfo(MemberFullInfoDto memberFullInfoDto, String opName);

    void judgeMemberNoWithMemberId(Integer shId, String memberNo, Long memberId, Integer branchId);

    /**
     * 判断会员编号是否已被占用（未退会 isSettle=0）
     *
     * @param branchId 非空时按分支过滤；为空则商会维度查重
     * @param memberId 非空时排除该会员自身
     */
    boolean existsMemberNo(Integer shId, Integer branchId, String memberNo, Long memberId);

    void deleteMember(Integer shId, Long memberId);

    void changeDelegate(Integer shId, Long memberId, String mobile);

    void deleteContact(Integer shId, Long memberId, Long userId, boolean needCheck);

    void updateShowType(Integer shId, Long memberId, Integer showType);

    void updateNote(Integer shId, Long memberId, String note);

    void deleteByIds(List<Long> deleteMemberIds);

    Long addContact(UserFormDto contact, boolean needCheck);

    void clearMemberCountCache(Integer shId);

    void batchInsert(Integer shId, List<XhyMember> addMembers);

    void userDepartAndBranch(TkUserDepart departUser);

    void batchDepart(List<TkUserDepart> departUserList);

    void recoverMember(Integer departId, Integer shId);

    void batchUpdateSelective(List<XhyMember> list);

    void updateById(XhyMember member);

    void allocateAdmin(Integer shId, List<Long> memberIds, Long adminId);

    void markEsSynced(Integer shId, List<Long> memberIds);

    void updatePrincipal(Integer shId, Long userId, Long memberId);
}
