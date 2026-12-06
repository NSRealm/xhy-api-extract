package com.shy.db.service;

import com.shy.db.entity.TKJob;
import com.shy.db.entity.TkUserDepart;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyMemberOffer;
import com.shy.db.entity.XhyUser;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 退会/恢复会籍依赖 member 域内历届会员、退会表、档案、证照等能力。
 */
public interface MemberDepartOrchestrationHandler {

    TKJob findJobById(Integer jobId);

    Map<Integer, TKJob> findJobsByIds(List<Integer> jobIds);

    void addSessionMemberOnDepart(XhyUser primary, XhyMember member, TKJob job, String note);

    void insertDepartRecord(TkUserDepart departUser);

    void addArchivesOnDepart(Integer shId, Long memberId);

    void invalidateMemberCert(Integer shId, Long mcId);

    /**
     * 收集退会前的候选 mcId：会员证、在任任职证（offerStatus=1）。
     * <p>调用时机必须在 offer 离任前/会员逻辑删除前，避免按状态过滤丢失数据。
     */
    List<Long> collectMcIdsForDepart(Integer shId, List<Long> memberIds);

    /**
     * 批量按 memberId 正式离任：写 departReason/departAttachment/expireTime=departTime。
     * 返回受影响的有效任职记录，便于上层收集任职 mcId。
     */
    List<XhyMemberOffer> formalDepartByMemberIds(Integer shId, List<Long> memberIds,
                                                  Date departTime, String note, String attachment);

    /**
     * 按 mcId 仅删除"证书设置 -> 四类默认证"匹配的实例（其它自定义模板证书保留）。
     */
    void deleteDefaultBoundCerts(Integer shId, List<Long> boundMcIds);

    void batchAddSessionOnDepart(List<TkUserDepart> departUserList, Map<Long, XhyMember> memberMap,
                                 Map<Long, XhyUser> userMap, Map<Integer, TKJob> jobMap, Map<Long, String> noteMap);

    void batchInsertDepartRecords(List<TkUserDepart> departUserList);

    void batchAddArchivesOnDepart(List<TkUserDepart> departUserList);

    void cleanLoginForUsers(List<Long> userIds, Long memberId);

    void publishMemberModifyBatch(List<Long> memberIds);

    TkUserDepart getDepartDetail(Integer shId, Integer departId);

    void ensureMemberFormOnRecover(Integer shId, XhyMember member);

    void removeSessionMemberOnRecover(Integer shId, Long memberId);

    void markDepartRecordDeleted(TkUserDepart depart);

    void recoverMemberGuide(Integer shId, Long memberId);

    void recoverUserIndustry(Integer shId, Long companyId);
}
