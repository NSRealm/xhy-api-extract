package com.shy.db.service;

import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.dto.ApplyUserDto;
import com.shy.common.dto.SingleFieldAnswer;
import com.shy.db.dto.MemberApplyAuditDto;
import com.shy.db.dto.MemberApplyDto;
import com.shy.db.entity.TKJob;
import com.shy.db.entity.XhyMemberApply;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/6
 */
public interface UserApplyService {

    Integer getNotAuditCount(Integer shId, Integer applyType, Integer branchId);

    Map<String, Object> getList(ApplyUserDto applyUserDto, Long userId);

    List<XhyMemberApply> getListByShId(Integer shId);

    void refuse(Integer shId, String reason, Long applyId);

    void ignore(Long applyId);

    /**
     * 管理端忽略申请：按 applyId + shId 校验归属后更新。
     */
    void ignore(Long applyId, Integer shId);

    Map<String, Object> insertChamberApplyProcess(MemberApplyDto dto, XhyPrincipal principal) throws IllegalAccessException;

    void checkApplyExist(XhyMemberApply memberApply, Integer branchId);

    void update(XhyMemberApply updateItem);

    List<XhyMemberApply> findByPayId(Integer payId);

    List<XhyMemberApply> findPassedByMemberId(Integer shId, Long memberId);

    void autoAudit(Integer shId, Integer payId);

    void autoPass(XhyMemberApply e);

    void closeApply(Long id, Integer shId);

    Map<String, Object> getAnswerListByApplyId(Long applyId, boolean showAll);

    /**
     * 管理端获取申请答卷：按 applyId + shId 校验归属。
     */
    Map<String, Object> getAnswerListByApplyId(Long applyId, Integer shId, boolean showAll);

    XhyMemberApply getById(Long applyId);

    /**
     * 按 applyId + shId 查询申请（含主体/表单富化），供管理端使用。
     */
    XhyMemberApply getByIdAndShId(Long applyId, Integer shId);

    XhyMemberApply getByIdWithProcess(Long applyId);

    XhyMemberApply getUnfinishedRecord(Integer shId, Long userId, Integer applyType);

    List<XhyMemberApply> getByPayId(Integer shId, Integer payId);

    List<XhyMemberApply> getByIds(List<Long> applyIds);

    void batchUpdate(List<XhyMemberApply> applies);

    BigDecimal getApplyInfoByIds(Integer shId, List<Long> applyIds);

    /**
     * 批量再次发送入会缴费通知
     */
    void batchResendPayNotice(Integer shId, List<Long> applyIds, Long userId);

    void audit(MemberApplyAuditDto applyDto, Long userId, Integer shId);

    List<XhyMemberApply> getOrderDetail(Integer shId, Integer payId);

    Map<Long, String> getApplySubject(Integer shId, List<Long> applyIds);

    List<Long> searchApplySubject(Integer shId, String applySubject, boolean offerApply);

    Map<String, Object> uploadApplyScanResource(Long memberApplyId, String applyScanResource, Long userId);

    Map<String, Object> getApplyRecordsByUserId(Integer shId, Long userId);

    TKJob getApplyJobInfo(Integer shId, Long applyId);

    Map<String, Object> getApplyList(Integer shId, Long myUserId, Integer page, Integer limit, Integer applyType);

    void updateShareUser(Long memberApplyId, Long shareUserId);

    /**
     * 管理端修改渠道来源：按 applyId + shId 校验归属后更新。
     */
    void updateShareUser(Long memberApplyId, Long shareUserId, Integer shId);

    void updateMemberApplyFieldAnswer(SingleFieldAnswer fieldAnswer);

    /**
     * 管理端修改申请字段答案：字段与申请均按当前租户校验。
     */
    void updateMemberApplyFieldAnswer(SingleFieldAnswer fieldAnswer, Integer shId);

    /**
     * 按条件查询申请列表（含关联信息填充），供导出等服务使用
     */
    List<XhyMemberApply> getMemberApplies(ApplyUserDto applyUserDto);

    String getApplyDocByApplyId(Integer shId, Long applyId);

    /**
     * 撤回申请 终止流程
     * @param applyId 申请id
     * @param userId 操作用户id
     */
    void revokeApply(Long applyId, Long userId);

}
