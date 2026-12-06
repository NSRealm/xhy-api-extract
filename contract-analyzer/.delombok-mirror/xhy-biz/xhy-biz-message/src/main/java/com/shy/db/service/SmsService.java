package com.shy.db.service;

import com.shy.common.dto.SmsRecordForSendDto;
import com.shy.common.entity.ZpSmsRecordForSend;
import com.shy.common.enums.SmsSendSourceEnum;
import com.shy.db.entity.*;
import com.shy.db.vo.SmsBatchVo;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/21
 */
public interface SmsService {

    /**
     * 短信发送记录列表
     *
     * @param batchId 批次id（选填）：非空时只查该批次的记录（批次详情弹窗用）；为空行为同改造前
     */
    Map<String, Object> getSmSRecordList(int shId, int page, int rows, Integer type, String mobile,
                                         Integer result, Date startTime, Date endTime, Long batchId);

    /**
     * 导出短信发送记录
     */
    String exportRecords(int shId, Integer type, String mobile,
                         Integer result, Date startTime, Date endTime);

    Integer sendMessageSingle(ZpSmsRecordForSend record, TkChamber chamber);

    Integer sendMessageSingle(ZpSmsRecordForSend record, TkChamber chamber, SmsSendSourceEnum source);

    Map<String, Object> getSmsRecordCountByType(Integer shId);

    void sendMessageForeach(List<ZpSmsRecordForSend> recordList);

    void sendMessageForeach(List<ZpSmsRecordForSend> recordList, SmsSendSourceEnum source);

    /**
     * 批量发送短信（可带批次）
     *
     * @param recordList 待发送记录
     * @param source     发送来源
     * @param batch      手动群发批次（非空时与短信记录在同一短事务落库）；自动下发/秘信/单人发送传 null
     */
    void sendMessageForeach(List<ZpSmsRecordForSend> recordList, SmsSendSourceEnum source, TkSmsBatch batch);

    /**
     * 填充短信发送记录的必要信息并发送
     *
     * @param recordList   待发送的短信记录列表
     * @param needPassword 是否需要填充密码（用于短信发送密码场景）
     * @param batch        手动群发批次（非空时落批次台账），其他场景传 null
     */
    void prepareAndSendSms(List<ZpSmsRecordForSend> recordList, boolean needPassword, TkSmsBatch batch);

    /**
     * 批量发送短信（`/foreach_notice`）：入参校验、明细还原、发送全部收在服务层，Controller 只做转发与响应包装。
     * <p>
     * 两种收件人来源：`recipients` 只带 userId/mobile/memberId/offerId，服务端回查姓名职务公司；
     * 带 `batchId` 时（Excel 导入）再从暂存名单里按手机号取回表格列，用于替换 `#{列名}` 占位符。
     *
     * @param dto        发送入参（`groupSend=true` 时才落短信批次）
     * @param operatorId 操作人用户id（登录态），落批次的操作人快照
     */
    void sendMessageByParam(SmsRecordForSendDto dto, Long operatorId);

    /**
     * 短信发送密码（`/sendPassword`）：与批量发送同一条链路，额外按内容里是否带 `#{password}` 占位符决定要不要查公司密码。
     * <p>密码短信不落批次（需求：仅手动群发短信按批次管理）。</p>
     *
     * @param dto 发送入参
     */
    void sendPasswordByParam(SmsRecordForSendDto dto);

    /**
     * 短信批次列表（手动群发记录），成功/失败/状态不明按记录表实时聚合
     *
     * @param startTime 群发时间起（选填）
     * @param endTime   群发时间止（选填）
     */
    Map<String, Object> getSmsBatchList(Integer shId, Integer page, Integer limit, Date startTime, Date endTime);

    /**
     * 单个短信批次详情（含实时计数）；批次不存在或不属于本协会时抛业务异常
     */
    SmsBatchVo getSmsBatchDetail(Integer shId, Long batchId);

    /**
     * 失败重发：把该批次 `result=0`（明确失败）的记录作为一个新批次再发一次。
     * <p>不含 `-1`（推送中，回执未到，重发会重复发送/重复扣费）；同一批次只允许重发一次。</p>
     *
     * @return 重发产生的新批次id
     */
    Long resendFailedBatch(Integer shId, Long batchId, Long operatorId);

    String sendVerifyCode(String mobile, Integer shId, Long userId);

    /**
     * 校验短信数量
     *
     * @param shId    shId
     * @param smsType 短信类型
     * @param smsNum
     * @return 是否可以发送短信
     */
    Boolean verifySmsNum(Integer shId, Integer smsType, Integer smsNum);

    void updateSendStatus(String report);
}
