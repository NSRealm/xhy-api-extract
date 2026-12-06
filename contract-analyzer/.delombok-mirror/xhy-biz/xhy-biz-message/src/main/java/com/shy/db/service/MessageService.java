package com.shy.db.service;

import com.shy.db.dto.ReceiptUserDto;
import com.shy.db.entity.XhyUserMessage;
import com.shy.db.entity.ZpMessageConfig;
import com.shy.db.entity.ZpReceiptMessage;
import com.shy.db.vo.AdminMessageSummaryVo;

import javax.annotation.Nullable;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/11
 */
public interface MessageService {

    String RECEIPT_MEMBER_ID_PARAM = "receiptMemberId";

    XhyUserMessage readById(Long id, Integer readStatus);

    /** Console 收件列表；返回的分页上下文供调用方取得真实总数。 */
    List<XhyUserMessage> getAdminMessages(Integer shId, Long userId, boolean unread, int page, int limit);

    /** 只读取当前协会、收件人且在 Console 首版范围内的有效消息。 */
    XhyUserMessage getAdminMessage(Integer shId, Long userId, Long id);

    /** Console 阅读仅允许 0→1，不改变已处理状态。 */
    Integer readAdminMessage(Integer shId, Long userId, Long id);

    /** 累计收件数包含逻辑删除记录，不能随已读、处理状态变化。 */
    AdminMessageSummaryVo getAdminSummary(Integer shId, Long userId);

    /** 在持锁写事务中查重，已读或逻辑删除不使同周期提醒重新生成。 */
    boolean hasAdminReminder(Integer shId, Long userId, Integer type, Long cycle);

    Map<Long, List<XhyUserMessage>> getByReceiptIdsAndType(List<Long> messageIds, Integer type);

    /**
     * 事务外：Excel 模板消息的每人内容先上传 COS，返回 userId → content_url 映射；入参为空返回 null。
     *
     * <p>必须由调用方在**开启事务之前**调用：COS 上传是外部调用，放进事务里会让事务跟着网络一起挂住
     * （2026-09-18 线上「事务未提交」现场即由此产生，见 docs/design/2026-09-28-回执消息发送事务边界治理.md）。</p>
     */
    Map<Long, String> uploadExcelContents(Integer shId, Map<Long, String> userIdMapContent);

    /** 事务内：只落收件人消息行，不投递通知；返回落库行供提交后推送复用。 */
    List<XhyUserMessage> saveReceiptMessages(ZpReceiptMessage message, List<Long> userIds, Map<Long, String> contentUrlMap);

    /** 事务内：同一会籍内按用户去重，不同会籍分别生成消息行；不投递通知。 */
    List<XhyUserMessage> saveReceiptMessagesToMembers(ZpReceiptMessage message, List<ReceiptUserDto> receiptUsers,
                                                      Map<Long, String> contentUrlMap);

    /**
     * 事务**提交之后**：投递通知（内部仍是 @Async 推送）。
     *
     * <p>投递失败只记日志、不抛出——此时数据已提交，通知失败不应让用户看到"发送失败"，
     * 运营可用后台既有的「重新发送通知」补投。</p>
     */
    void pushReceiptMessages(ZpReceiptMessage message, Integer sendType, List<XhyUserMessage> messages);

    void dealReceipt(Long userId, Long messageId, String replay);

    int getUnReadMessageCount(Integer shId, Long userId);

    /** 小程序未读数：与 {@link #getMessageByUserIdForWx(Long)} 排除规则一致 */
    int getUnReadMessageCountForWx(Integer shId, Long userId);

    XhyUserMessage getByMessageAndUserId(Long receiptId, Long userId);

    void updateById(XhyUserMessage message);

    List<XhyUserMessage> getUnDealUser(Integer shId, Long receiptId);

    List<ZpMessageConfig> getList(Integer shId);

    void update(ZpMessageConfig config);

    List<XhyUserMessage> getMessageByUserId(Long userId);

    /**
     * 小程序消息列表用：排除项目申报「终评」关联议事表决（仅 MMS 我的任务展示，不在小程序消息中心展示）
     */
    List<XhyUserMessage> getMessageByUserIdForWx(Long userId);

    ZpMessageConfig findByType(Integer shId, int msgType);

    List<ZpMessageConfig> getSendByMsgType(List<Integer> msgTypes);

    void updateRuleDays(ZpMessageConfig config);

    void batchInsert(List<XhyUserMessage> messageList);

    void dealReceiptByUserIdAndReceiptId(Long receiptId, Long userId);

    XhyUserMessage getById(Long messageId);

    List<XhyUserMessage> getByLinkId(Integer shId, Long linkId, @Nullable Integer type, @Nullable Integer userId);

    /**
     * 批量取每个任务执行人（linkId=executorId）最近一次通知时间，用于投票人管理展示“最近提醒”。
     */
    Map<Long, Date> getLatestNoticeTimeByLinkIds(Integer shId, List<Long> linkIds, @Nullable Integer type);

}
