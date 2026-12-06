package com.shy.db.service;

import com.shy.db.bo.ReceiptSendDto;
import com.shy.db.dto.ReceiptUserDto;
import com.shy.db.entity.XhyUserMessage;
import com.shy.db.entity.ZpReceiptMessage;
import com.shy.db.enums.ReceiptMessageParamEnum;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/7/29
 */
public interface ReceiptMessageService {

    /**
     * 消息列表。
     *
     * @param branchId    发送机构筛选：null=全部，0=本会，>0=指定机构（分支机构管理员会被 adminBranch 覆盖）
     * @param adminBranch 当前登录管理员所属机构，0=总会；>0 时强制只看本机构
     */
    Map<String, Object> getList(Integer shId, Integer branchId, Integer adminBranch, Boolean sendStatus,
                                Integer type, String title, Integer page, Integer size);

    void insert(ZpReceiptMessage message);

    /**
     * 保存消息并按登录身份写入发送机构（0=本会）。
     *
     * @param adminBranch 当前登录管理员所属机构，0=总会
     */
    void insert(ZpReceiptMessage message, Integer adminBranch);

    void update(ZpReceiptMessage message);

    /**
     * 编辑消息：只补空的发送机构，不覆盖已有归属（避免总会编辑机构消息时把归属改成总会）。
     *
     * @param adminBranch 当前登录管理员所属机构，0=总会
     */
    void update(ZpReceiptMessage message, Integer adminBranch);

    /**
     * 管理端编辑：先按登录租户校验消息归属，再复用发送机构补全逻辑。
     */
    void update(ZpReceiptMessage message, Integer adminBranch, Integer shId);

    ZpReceiptMessage getDetail(Long id, boolean needUserList);

    /**
     * 管理端详情：按登录租户校验消息归属。
     */
    ZpReceiptMessage getDetail(Long id, boolean needUserList, Integer shId);

    /**
     * 发送回执消息（后台「发送消息」入口）。同一会籍内按用户去重，不同会籍分别通知。
     * <p>
     * 收件人去重计数、短信余额校验、Excel 模板消息的每人正文渲染全部收在服务层，Controller 只做转发与响应包装。
     *
     * @param dto 发送入参；带 {@code batchId} 时按导入名单渲染每人正文
     */
    void sendToMembers(ReceiptSendDto dto);

    /**
     * 按登录租户发送已存在的回执消息；shId 必传，防止仅凭 messageId 操作他租户消息。
     */
    void send(Long rmId, List<Long> userIds, Integer sendType, Long paramId,
              ReceiptMessageParamEnum receiptMessageParamEnum, Integer shId);

    void send(ZpReceiptMessage message, List<Long> userIds, Integer sendType);

    Map<String, Object> getReceiptList(Long id, Integer readStatus, String keyword, Integer page, Integer size);

    Map<String, Object> getReceiptList(Long id, Integer readStatus, String keyword, Integer page, Integer size, Integer shId);

    void delete(Long id);

    void delete(Long id, Integer shId);

    ZpReceiptMessage getDetailWithUser(Long receiptId, Long userId, Long messageId);

    void notifyAgain(Integer shId, Long receiptId);

    void updateReceiptAttachment(Long receiptId, String attachment);

    List<ZpReceiptMessage> findByContentId(Integer shId, Long voteId);

    List<ZpReceiptMessage> findByContentIds(Integer shId, List<Long> voteIds);

    ZpReceiptMessage findByLinkId(Integer shId, Long voteId, Integer type);

    Map<String, Object> uploadMessageTemplate(MultipartFile file, Integer shId, Boolean isMsgNotify);

    List<XhyUserMessage> getMessages(Long userId, Integer page, Integer size);

    void dealReceipt(Integer shId, Long userId, Long linkId);
}
