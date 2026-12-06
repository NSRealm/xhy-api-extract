package com.shy.db.service;

import com.shy.common.dto.bizForm.CompanyFormDto;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.db.entity.XhyUser;

import java.util.Date;
import java.util.List;

/**
 * 会籍写操作依赖 member 域内用户、单位、登录、标签、联系人等能力，由 member 模块实现。
 */
public interface MemberWriteOrchestrationHandler {

    void upsertCompanyInfo(CompanyFormDto company, String opCode);

    void updatePersonInfo(UserFormDto user, String opName, boolean syncForm, boolean fromAdmin);

    void checkMobileWithId(Integer shId, String mobile, Long userId);

    XhyUser getUserById(Long userId);

    void bindingMemberByUserId(Long userId, Long memberId);

    void updateOrInsertMemberCommittees(Integer shId, Long memberId, List<Integer> committees);

    /**
     * 同上；异步线程（会员创建后的富数据补齐）必须传入请求线程取好的操作人。
     */
    void updateOrInsertMemberCommittees(Integer shId, Long memberId, List<Integer> committees, String opUser);

    /**
     * 会员资料编辑专用（bug 8295）：与 {@link #updateOrInsertMemberCommittees} 同语义，
     * 但按会员等级的可关注专委会数上限校验「新增」；0 表示不允许关注。
     * 入会创建与富数据补齐仍走不带校验的重载，不卡入会与审核。
     */
    void updateOrInsertMemberCommitteesWithLimit(Integer shId, Long memberId, List<Integer> committees);

    void processMemberTags(Integer shId, Long memberId, List<Integer> tagIds);

    void addContactUsers(Integer shId, Long memberId, List<UserFormDto> contactUsers, CompanyFormDto company);

    void publishMemberAddOrUpdate(Long memberId, Long userId, Integer shId, boolean isNew,
                                  String oldJobName, Date joinTime);

    void clearMemberCountCache(Integer shId);

    void cleanMemberIdByUserId(Long userId, Long memberId);

    void cleanMemberId(Long userId);

    void publishMemberDelete(Long memberId, Long primaryUserId, Integer shId);

    void publishMemberModify(Long memberId);

    void logicDeleteUser(Long userId);

    XhyUser getUserByMobile(Integer shId, String mobile);

    XhyUser createUserByAuthMobile(Integer shId, String mobile);

    void updateCompanyAdminId(Long companyId, Long adminUserId);

    /**
     * 联络人表单补全单位名称字段（依赖 form 域）。
     */
    void ensureContactCompanyNameFormField(UserFormDto contact);
}
