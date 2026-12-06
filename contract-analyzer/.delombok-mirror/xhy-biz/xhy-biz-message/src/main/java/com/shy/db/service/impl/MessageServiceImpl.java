package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.event.ChamberInitEvent;
import com.shy.common.exception.BizException;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.HtmlUtils;
import com.shy.common.util.SequenceUtils;
import com.shy.common.enums.SmsSendSourceEnum;
import com.shy.common.enums.SystemMessageTypeEnum;
import com.shy.db.dao.XhyUserMessageMapper;
import com.shy.db.dao.ZpMessageConfigMapper;
import com.shy.db.dto.ReceiptUserDto;
import com.shy.db.entity.XhyUserMessage;
import com.shy.db.entity.ZpMessageConfig;
import com.shy.db.entity.ZpReceiptMessage;
import com.shy.db.vo.AdminMessageSummaryVo;
import com.github.pagehelper.PageHelper;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.db.service.MessageService;
import com.shy.db.service.SubscribeTemplateService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;
import org.apache.commons.lang3.StringUtils;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/11
 */
@Service
public class MessageServiceImpl implements MessageService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MessageServiceImpl.class);
    /**
     * 项目申报终评关联议事表决：仅 MMS「我的任务」展示，小程序列表与未读统计均排除
     */
    private static final String WX_EXCLUDE_FINAL_COMMENT_VOTE_MSG = " not (type = 51 and title like \'%终评议事表决%\') ";
    private static final List<Integer> CONSOLE_ONLY_TYPES = Arrays.asList(SystemMessageTypeEnum.ADMIN_PRODUCT_EXPIRE.getType(), SystemMessageTypeEnum.ADMIN_SMS_LOW.getType());
    @Autowired
    private XhyUserMessageMapper userMessageMapper;
    @Autowired
    private SubscribeTemplateService subscribeTemplateService;
    @Resource
    private ZpMessageConfigMapper messageConfigMapper;
    @Autowired
    private COSClientUtils cosClientUtils;
    /**
     * 每人一篇正文的并发上传池（见 MessageContentUploadConfig：串行会把请求拖到分钟级，前端 60 秒就断开连接）
     */
    @Resource(name = "messageContentUploadExecutor")
    private ThreadPoolTaskExecutor contentUploadExecutor;

    @Override
    @DataSource(DataSourceType.WRITE)
    public List<XhyUserMessage> getAdminMessages(Integer shId, Long userId, boolean unread, int page, int limit) {
        PageHelper.startPage(page, limit);
        return userMessageMapper.listAdminMessages(shId, userId, unread);
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public XhyUserMessage getAdminMessage(Integer shId, Long userId, Long id) {
        XhyUserMessage message = userMessageMapper.getAdminMessage(shId, userId, id);
        if (message == null) {
            throw new ValidateException("消息不存在或无权访问！");
        }
        return message;
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public Integer readAdminMessage(Integer shId, Long userId, Long id) {
        userMessageMapper.readAdminMessage(shId, userId, id);
        return getAdminMessage(shId, userId, id).getReadStatus();
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public AdminMessageSummaryVo getAdminSummary(Integer shId, Long userId) {
        return userMessageMapper.getAdminSummary(shId, userId);
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public boolean hasAdminReminder(Integer shId, Long userId, Integer type, Long cycle) {
        ZPExample example = new ZPExample(XhyUserMessage.class);
        example.or().andEqualTo("shId", shId).andEqualTo("userId", userId).andEqualTo("type", type).andEqualTo("linkId", cycle);
        return userMessageMapper.selectCountByExample(example) > 0;
    }

    @Override
    public XhyUserMessage readById(Long id, Integer readStatus) {
        //更新消息状态
        XhyUserMessage message = getById(id);
        message.setReadStatus(readStatus);
        message.setUpdateTime(new Date());
        userMessageMapper.updateByPrimaryKeySelective(message);
        return message;
    }

    @Override
    public Map<Long, List<XhyUserMessage>> getByReceiptIdsAndType(List<Long> receiptIds, Integer type) {
        ZPExample example = new ZPExample(XhyUserMessage.class);
        Example.Criteria criteria = example.or().andEqualTo("deleted", 0).andIn("receiptId", receiptIds);
        if (type != null) {
            criteria.andEqualTo("type", type);
        }
        List<XhyUserMessage> messages = userMessageMapper.selectByExample(example);
        return messages.stream().collect(Collectors.groupingBy(XhyUserMessage::getReceiptId));
    }

    /**
     * 事务外：Excel 模板消息的每人内容上传 COS，返回 userId → content_url。
     *
     * <p>刻意留在事务外：COS 是外部依赖，上传慢/超时都不该占着数据库事务（2026-09-18 线上
     * 「事务未提交」告警就是这一步在事务里静默了 38 秒以上）。</p>
     *
     * <p>每人一篇正文 = 每人一次 PUT，所以这里**并发**上传（2026-10-09）：串行时 1000 人的名单要 1 分钟以上，
     * 前端 axios 默认 60 秒就断开连接，用户看到「失败」而服务端还在跑。并发数见
     * {@link com.shy.db.config.MessageContentUploadConfig}。</p>
     *
     * @param userIdMapContent userId → 内容（Excel 模板里每人不同的正文，如优惠码）；为空表示非 Excel 模板消息
     */
    @Override
    public Map<Long, String> uploadExcelContents(Integer shId, Map<Long, String> userIdMapContent) {
        if (CollUtil.isEmpty(userIdMapContent)) {
            return null;
        }
        // 结果用并发容器：上传在各自线程里写，主线程只负责等与汇总
        Map<Long, String> contentUrlMap = new ConcurrentHashMap<>(userIdMapContent.size());
        List<Future<?>> uploadTasks = new ArrayList<>(userIdMapContent.size());
        for (Map.Entry<Long, String> entry : userIdMapContent.entrySet()) {
            uploadTasks.add(contentUploadExecutor.submit(() -> uploadOneContent(shId, entry, contentUrlMap)));
        }
        // 逐个等结果：任一失败就整体抛出（不做部分成功，避免一部分人收到没有正文的消息）。
        // 此时尚未进事务、未落任何库，用户重试即可。
        try {
            for (Future<?> uploadTask : uploadTasks) {
                awaitUpload(uploadTask);
            }
        } catch (RuntimeException e) {
            // 已经失败了就别再往下传：COS 一旦出问题（限流/网络），继续把上千个上传打过去只会更糟。
            // cancel(false) 只拦还没开跑的任务，在途的上传照常跑完（不中断，避免留下半截请求）
            uploadTasks.forEach(uploadTask -> uploadTask.cancel(false));
            throw e;
        }
        return contentUrlMap;
    }

    /**
     * 上传一篇正文并写入结果映射（结果映射是并发容器，多个上传线程同时写）
     */
    private void uploadOneContent(Integer shId, Map.Entry<Long, String> entry, Map<Long, String> contentUrlMap) {
        String contentUrl = cosClientUtils.uploadContent(entry.getValue(), shId);
        if (StringUtils.isBlank(contentUrl)) {
            // uploadContent 内部吞掉 CosClientException 后返回空串：这里显式失败，避免"上传失败但消息照样发出去、
            // 收件人看到空正文"（并发上传后这种静默失败更难发现）
            throw new BizException("消息正文上传失败，请稍后重试！");
        }
        contentUrlMap.put(entry.getKey(), contentUrl);
    }

    /**
     * 等一个上传任务结束：失败按原始异常抛出（保住外层按异常类型分流的处理），中断恢复标记后再报错
     */
    private void awaitUpload(Future<?> uploadTask) {
        try {
            uploadTask.get();
        } catch (ExecutionException e) {
            Throwable cause = e.getCause();
            throw cause instanceof RuntimeException ? (RuntimeException) cause : new BizException("消息正文上传失败，请稍后重试！", cause);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BizException("消息正文上传被中断，请稍后重试！");
        }
    }

    /**
     * 事务内：只落收件人消息行，不投递通知；返回落库行供提交后推送复用。
     *
     * <p>{@code @Transactional} 是兜底：正常路径由调用方的 {@code TransactionTemplate} 开启事务，本注解按 REQUIRED
     * **加入**（不新建连接、不新建事务），事务边界仍在调用方；只有被事务外调用时它才会自己开一个短事务，
     * 避免批量插入逐条自动提交、失败留下半截收件人行。加入外层时这里声明的 {@code rollbackFor} 不生效（回滚由外层决定）。</p>
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<XhyUserMessage> saveReceiptMessages(ZpReceiptMessage message, List<Long> userIds, Map<Long, String> contentUrlMap) {
        List<XhyUserMessage> messageList = userIds.stream().distinct().map(userId -> {
            XhyUserMessage userMessage = new XhyUserMessage();
            userMessage.setUserId(userId);
            return userMessage;
        }).collect(Collectors.toList());
        return buildAndSaveReceiptMessages(message, messageList, contentUrlMap);
    }

    /**
     * 事务内：同一会籍内按用户去重，不同会籍分别生成消息行；不投递通知。
     *
     * <p>与 {@link #saveReceiptMessages} 同理：{@code @Transactional} 只作兜底，正常由调用方的
     * {@code TransactionTemplate} 决定事务边界。</p>
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<XhyUserMessage> saveReceiptMessagesToMembers(ZpReceiptMessage message, List<ReceiptUserDto> receiptUsers, Map<Long, String> contentUrlMap) {
        Map<List<Long>, XhyUserMessage> recipients = new LinkedHashMap<>();
        for (ReceiptUserDto receiptUser : receiptUsers) {
            Long memberId = receiptUser.getMemberId() == null ? 0L : receiptUser.getMemberId();
            for (Long userId : receiptUser.getUserIds()) {
                List<Long> key = Arrays.asList(memberId, userId);
                if (recipients.containsKey(key)) {
                    continue;
                }
                XhyUserMessage userMessage = new XhyUserMessage();
                userMessage.setUserId(userId);
                // 持久化会籍标识，重发时才能区分不同会籍和未带标识的历史消息。
                userMessage.setParams(Collections.singletonMap(RECEIPT_MEMBER_ID_PARAM, memberId.toString()));
                recipients.put(key, userMessage);
            }
        }
        return buildAndSaveReceiptMessages(message, new ArrayList<>(recipients.values()), contentUrlMap);
    }

    @Override
    public void pushReceiptMessages(ZpReceiptMessage message, Integer sendType, List<XhyUserMessage> messages) {
        if (CollUtil.isEmpty(messages)) {
            return;
        }
        try {
            // 调用时事务已提交：@Async 只换执行线程，消息中心的数据此时已可见
            subscribeTemplateService.batchPush(message.getShId(), message.getType(), messages, sendType, null, message, SmsSendSourceEnum.MANUAL);
        } catch (Exception e) {
            // 数据已落库，投递失败不能反过来让业务报失败（否则用户重试会造成重复发送）；
            // 只记日志，运营用后台「重新发送通知」补投。
            log.error("回执消息通知投递失败：receiptId={}，shId={}，收件人 {} 人", message.getId(), message.getShId(), messages.size(), e);
        }
    }

    /**
     * 事务内：组装收件人消息行并批量落库。
     *
     * <p>不投递通知——通知由 {@link #pushReceiptMessages} 在事务提交后负责。</p>
     */
    private List<XhyUserMessage> buildAndSaveReceiptMessages(ZpReceiptMessage message, List<XhyUserMessage> messageList, Map<Long, String> contentUrlMap) {
        if (messageList.isEmpty()) {
            return messageList;
        }
        String smsContent = message.getSmsContent();
        if (StringUtils.isBlank(smsContent) && Objects.equals(message.getType(), SystemMessageTypeEnum.ACTIVITY_RESOURCE_ALLOCATE.getType()) && message.hasContent()) {
            smsContent = HtmlUtils.html2Text(message.articleContent());
        }
        final String finalSmsContent = smsContent;
        messageList.forEach(userMessage -> {
            userMessage.setReceiptId(message.getId());
            userMessage.setType(message.getType());
            userMessage.setShId(message.getShId());
            userMessage.setSmsContent(finalSmsContent);
            userMessage.setLinkId(message.getLinkId());
            userMessage.setId(SequenceUtils.getLongSequence());
            // 设置 映射 article_content 的 id：只有 Excel 模板消息才有每人不同的内容 URL
            userMessage.setContentUrl(contentUrlMap != null && contentUrlMap.containsKey(userMessage.getUserId()) ? contentUrlMap.get(userMessage.getUserId()) : null);
            userMessage.setTitle(message.getTitle());
        });
        userMessageMapper.batchInsertSelectiveWithoutGeneratedKeys(messageList);
        return messageList;
    }

    @Override
    public void dealReceipt(Long userId, Long messageId, String reply) {
        XhyUserMessage message = new XhyUserMessage();
        message.setId(messageId);
        message.setReadStatus(2);
        message.setReply(reply);
        ZPExample example = new ZPExample(XhyUserMessage.class);
        example.or().andEqualTo("id", messageId).andNotIn("type", CONSOLE_ONLY_TYPES);
        userMessageMapper.updateByExampleSelective(message, example);
    }

    @Override
    public int getUnReadMessageCount(Integer shId, Long userId) {
        if (userId == null || userId == 0) {
            return 0;
        }
        ZPExample example = new ZPExample(XhyUserMessage.class);
        example.or().andEqualTo("shId", shId).andEqualTo("userId", userId).andEqualTo("deleted", 0).andEqualTo("readStatus", 0);
        return userMessageMapper.selectCountByExample(example);
    }

    @Override
    public int getUnReadMessageCountForWx(Integer shId, Long userId) {
        if (userId == null || userId == 0) {
            return 0;
        }
        ZPExample example = new ZPExample(XhyUserMessage.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("userId", userId).andEqualTo("deleted", 0).andEqualTo("readStatus", 0);
        criteria.andCondition(WX_EXCLUDE_FINAL_COMMENT_VOTE_MSG);
        criteria.andNotIn("type", CONSOLE_ONLY_TYPES);
        return userMessageMapper.selectCountByExample(example);
    }

    @Override
    public XhyUserMessage getByMessageAndUserId(Long receiptId, Long userId) {
        ZPExample example = new ZPExample(XhyUserMessage.class);
        example.or().andEqualTo("userId", userId).andEqualTo("receiptId", receiptId).andEqualTo("deleted", 0).andNotIn("type", CONSOLE_ONLY_TYPES);
        return userMessageMapper.selectByExampleLimitOne(example);
    }

    @Override
    public void updateById(XhyUserMessage message) {
        message.setUpdateTime(new Date());
        userMessageMapper.updateByPrimaryKeySelective(message);
    }

    @Override
    public List<XhyUserMessage> getUnDealUser(Integer shId, Long receiptId) {
        ZPExample example = new ZPExample(XhyUserMessage.class);
        example.or().andEqualTo("shId", shId).andEqualTo("receiptId", receiptId).andEqualTo("deleted", 0).andLessThan("readStatus", 2);
        return userMessageMapper.selectByExample(example);
    }

    @Override
    public List<ZpMessageConfig> getList(Integer shId) {
        ZPExample example = new ZPExample(ZpMessageConfig.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        return messageConfigMapper.selectByExample(example);
    }

    @EventListener(ChamberInitEvent.class)
    public void syncTemplate(ChamberInitEvent event) {
        Integer shId = event.getChamberBo().getId();
        List<ZpMessageConfig> tempList = getList(0);
        for (ZpMessageConfig item : tempList) {
            item.setId(SequenceUtils.getLongSequence());
            item.setCreateTime(new Date());
            item.setShId(shId);
            item.setUpdateTime(new Date());
        }
        messageConfigMapper.batchInsertSelectiveWithoutGeneratedKeys(tempList);
    }

    @Override
    public void update(ZpMessageConfig config) {
        if (config == null || config.getId() == null) {
            throw new ValidateException("参数错误");
        }
        // 管理端先按 id + 登录租户确认配置归属，避免只凭 body.id 改其他协会的自动通知配置
        requireConfig(config.getId(), config.getShId());
        config.setUpdateTime(new Date());
        messageConfigMapper.updateByPrimaryKeySelective(config);
    }

    @Override
    public List<ZpMessageConfig> getSendByMsgType(List<Integer> msgTypes) {
        ZPExample example = new ZPExample(ZpMessageConfig.class);
        example.and().andEqualTo("autoSend", true).andIn("msgType", msgTypes).andEqualTo("deleted", false);
        return messageConfigMapper.selectByExample(example);
    }

    @Override
    public void updateRuleDays(ZpMessageConfig config) {
        if (config == null || config.getId() == null || config.getMsgRuleDays() == null) {
            throw new ValidateException("参数错误");
        }
        // 先按 id + 登录租户查配置，避免用其他协会的配置 id 改规则天数
        ZpMessageConfig dbConfig = requireConfig(config.getId(), config.getShId());
        if (dbConfig.getMsgType() == 1) {
            if (dbConfig.getMsgTemplate().contains(dbConfig.getMsgRuleDays() + "天后将到期，请您及时续费")) {
                String newMsgTemplate = dbConfig.getMsgTemplate().replace(dbConfig.getMsgRuleDays() + "天后将到期，请您及时续费", config.getMsgRuleDays() + "天后将到期，请您及时续费");
                dbConfig.setMsgTemplate(newMsgTemplate);
            }
        }
        if (dbConfig.getMsgType() == 5) {
            if (dbConfig.getMsgTemplate().contains(dbConfig.getMsgRuleDays() + "小时")) {
                String newMsgTemplate = dbConfig.getMsgTemplate().replace(dbConfig.getMsgRuleDays() + "小时", config.getMsgRuleDays() + "小时");
                dbConfig.setMsgTemplate(newMsgTemplate);
            }
        }
        dbConfig.setMsgRule(dbConfig.getMsgRule().replace(dbConfig.getMsgRuleDays().toString(), config.getMsgRuleDays().toString()));
        dbConfig.setMsgRuleDays(config.getMsgRuleDays());
        dbConfig.setUpdateTime(new Date());
        messageConfigMapper.updateByPrimaryKeySelective(dbConfig);
    }

    /**
     * 按主键/租户查自动通知配置；管理端必须带登录租户。
     */
    private ZpMessageConfig requireConfig(Long id, Integer shId) {
        ZpMessageConfig config = shId == null ? messageConfigMapper.selectByPrimaryKey(id) : messageConfigMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (config == null || Boolean.TRUE.equals(config.getDeleted())) {
            throw new ValidateException("未找到自动通知配置！");
        }
        return config;
    }

    @Override
    public void batchInsert(List<XhyUserMessage> messageList) {
        if (!messageList.isEmpty()) {
            userMessageMapper.batchInsertSelectiveWithoutGeneratedKeys(messageList);
        }
    }

    @Override
    public void dealReceiptByUserIdAndReceiptId(Long receiptId, Long userId) {
        ZPExample example = new ZPExample(XhyUserMessage.class);
        example.or().andEqualTo("receiptId", receiptId).andEqualTo("userId", userId).andEqualTo("deleted", 0);
        XhyUserMessage record = new XhyUserMessage();
        record.setReadStatus(2);
        record.setUpdateTime(new Date());
        userMessageMapper.updateByExampleSelective(record, example);
    }

    @Override
    public XhyUserMessage getById(Long messageId) {
        XhyUserMessage message = userMessageMapper.selectByPrimaryKey(messageId);
        // 此查询供小程序按 ID 阅读/回执详情使用，Console 专用提醒不走旧入口。
        if (message != null && CONSOLE_ONLY_TYPES.contains(message.getType())) {
            throw new ValidateException("请在管理后台查看此提醒！");
        }
        return message;
    }

    @Override
    public List<XhyUserMessage> getByLinkId(Integer shId, Long linkId, Integer type, Integer userId) {
        ZPExample example = new ZPExample(XhyUserMessage.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("linkId", linkId).andEqualTo("deleted", 0);
        if (type != null) {
            criteria.andEqualTo("type", type);
        }
        if (userId != null) {
            criteria.andEqualTo("userId", userId);
        }
        example.orderBy("createTime").desc();
        return userMessageMapper.selectByExample(example);
    }

    @Override
    public Map<Long, Date> getLatestNoticeTimeByLinkIds(Integer shId, List<Long> linkIds, Integer type) {
        if (shId == null || CollUtil.isEmpty(linkIds)) {
            return new LinkedHashMap<>();
        }
        ZPExample example = new ZPExample(XhyUserMessage.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andIn("linkId", linkIds);
        if (type != null) {
            criteria.andEqualTo("type", type);
        }
        List<XhyUserMessage> messages = userMessageMapper.selectByExample(example);
        Map<Long, Date> result = new LinkedHashMap<>();
        for (XhyUserMessage message : messages) {
            if (message.getLinkId() == null || message.getCreateTime() == null) {
                continue;
            }
            Date exist = result.get(message.getLinkId());
            if (exist == null || message.getCreateTime().after(exist)) {
                result.put(message.getLinkId(), message.getCreateTime());
            }
        }
        return result;
    }

    @Override
    public List<XhyUserMessage> getMessageByUserId(Long userId) {
        ZPExample example = new ZPExample(XhyUserMessage.class);
        Example.Criteria criteria = example.or().andEqualTo("deleted", 0);
        criteria.andEqualTo("userId", userId);
        example.setOrderByClause("create_time desc");
        return userMessageMapper.selectByExample(example);
    }

    @Override
    public List<XhyUserMessage> getMessageByUserIdForWx(Long userId) {
        ZPExample example = new ZPExample(XhyUserMessage.class);
        Example.Criteria criteria = example.or().andEqualTo("deleted", 0);
        criteria.andEqualTo("userId", userId);
        criteria.andCondition(WX_EXCLUDE_FINAL_COMMENT_VOTE_MSG);
        criteria.andNotIn("type", CONSOLE_ONLY_TYPES);
        example.setOrderByClause("create_time desc");
        return userMessageMapper.selectByExample(example);
    }

    @Override
    public ZpMessageConfig findByType(Integer shId, int msgType) {
        ZPExample example = new ZPExample(ZpMessageConfig.class);
        example.and().andEqualTo("shId", shId).andEqualTo("msgType", msgType).andEqualTo("deleted", false);
        return messageConfigMapper.selectByExampleLimitOne(example);
    }
}
