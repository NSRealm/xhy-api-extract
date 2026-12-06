package com.shy.db.service;

import com.shy.db.bo.SignUpOrderExportInfoBo;
import com.shy.db.bo.SignUpRequestInfoBo;
import com.shy.db.dto.MultiFeeDto;
import com.shy.db.entity.*;
import com.shy.db.vo.SignUpRequestOrderVo;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @Description 报名请求api
 * @createTime 2023年02月09日 09:37:00
 */
public interface SignUpRequestService {

    /**
     * 创建报名申请单。
     *
     * @param isLive 是否扫现场签到码提交（1-现场，0/null-其它）。落库到 is_live：
     *               财务确认对公到账时，只有现场扫码单才自动签到
     */
    XhySignUpRequest signUp(int signUpNum, Long userId, Long memberId, XhySignUpInfo signUpInfo,
                            Boolean needAudit, Long shareUser, Boolean buyCode, Long codeId, Boolean isLive);

    XhySignUpCode getCodeById(long codeId);

    /**
     * 核销企业码名额（原子条件更新：available_num - 1 where available_num &gt; 0），返回该码对应的报名请求。
     * <p>
     * 注意：它会对 xhy_sign_up_code 行加写锁并持有到事务提交，报名流程应把它放在事务末尾调用（见 doRegisterWithCode）。
     */
    XhySignUpRequest useCode(long codeId);

    /**
     * 按企业码 id 查询报名请求（无锁读）。用于报名流程先构造数据、末尾再核销名额，避免长时间持有企业码行锁。
     */
    XhySignUpRequest getRequestByCodeId(long codeId);

    XhySignUpRequest getRequestByPyId(Integer pyId);

    void updateCode(XhySignUpCode signUpCode);

    List<XhySignUpRequest> getRequestByUserIdAndSuId(Long userId, Long suId);

    XhySignUpRequest getRequestWithCode(Long requestId);

    XhySignUpRequest findById(Long requestId);

    void updateRequest(XhySignUpRequest request);

    List<XhySignUpCode> getCodeByIds(List<Long> codeIds);

    List<Long> givenCode(Integer shId, Long suId, List<MultiFeeDto> fees, Integer codeNum, Map<Long, Long> umMap, String remark);

    int getSignUpRegisterCount(Long userId, Long suId);

    int getRequestAuditCountByShId(Integer shId);

    void batchUpdateRequest(List<XhySignUpRequest> requestList);

    Map<String, Object> requestList(Long suId, String keyword, Integer shId, Integer page, Integer size, Integer auditStatus, Integer type, Integer keyType, Long feeId);

    String exportActivityFeeAuditing(Long suId, String keyword, Integer shId, Integer auditStatus, Integer type, Integer keyType, Long feeId);

    List<XhySignUpRequest> getRequestByCodeIds(Integer shId, List<Long> disCodeIds);

    boolean checkIsCompanyCode(Long codeId);

    Map<Long, String> getFeeNamesByRequestIds(List<Long> requestIds);

    SignUpRequestInfoBo getRequestInfo(Integer shId, Long requestId);

    void cancelRefuse(Long requestId, String note);

    void cancelRefuse(Long requestId, String note, Integer shId);

    XhySignUpRequest getByIdAndShId(Long requestId, Integer shId);

    Map<Long, XhySignUpRequest> getRequestMapByIds(List<Long> requestIds);

    List<XhySignUpRequest> getRequestByIds(List<Long> requestIds);

    void batchInsert(List<XhySignUpRequest> addRequest);

    SignUpRequestOrderVo getRequestOrderInfo(Integer shId, Long requestId);

    boolean isGroupDiscountOrder(Long requestId);

    Map<Long, Boolean> getGroupDiscountOrderMap(List<Long> requestIds);

    XhySignUpRequest getRequestById(Long requestId);

    void updateNote(Long requestId, String note);

    void updateNote(Long requestId, String note, Integer shId);

    void updateShareUser(Long requestId, Long shareUser);

    void updateShareUser(Long requestId, Long shareUser, Integer shId);

    void setChannelSource(Integer shId, List<XhySignUpUser> list);

    void generateDisCode(Integer shId, Long suId, String disCompanyName);

    void deleteCode(Integer shId, Long codeId);

    boolean addRequestFee(XhySignUpRequest request, List<MultiFeeDto> map);

    List<XhySignRequestFee> getRequestFeeByRequestId(Long requestId);

    void batchInsertRequestFee(List<XhySignRequestFee> requestFees);

    List<MultiFeeDto> getFeeListByRequestId(Long requestId);

    void deleteRequestFeeByRequestIds(List<Long> requestIds);

    boolean saveRequestFee(XhySignUpRequest request, List<XhySignUpUser> signUpUsers);

    void payByAdmin(Long requestId, String payTicket, Long userId, boolean needCheck);

    void payByAdmin(Long requestId, String payTicket, Long userId, boolean needCheck, Integer shId);

    void modifyTotalFee(Long requestId, BigDecimal totalFee, Long userId);

    void modifyTotalFee(Long requestId, BigDecimal totalFee, Long userId, Integer shId);

    /**
     * 按报名请求 id 查支付单（原 PayNotifyService#getByRequestId 上提至 signup 域，
     * signup 域持请求数据，查支付单走 order 的 PayNotifyService，方向业务→支付）。
     */
    TkPayNotify getPayNotifyByRequestId(Long requestId);

    /**
     * 按报名 requestId 批量获取订单/支付/开票导出展示信息（原 PayNotifyService#getOrderExportInfoByRequestIds 上提）。
     */
    Map<Long, SignUpOrderExportInfoBo> getOrderExportInfoByRequestIds(Integer shId, List<Long> requestIds);
}
