package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.bo.ActivityResourceMsgBo;
import com.shy.common.bo.CompanyBo;
import com.shy.common.bo.MemberBo;
import com.shy.common.bo.TaskExecutorLinkBo;
import com.shy.common.bo.UserBo;
import com.shy.common.enums.Constants;
import com.shy.common.enums.SmsSendSourceEnum;
import com.shy.common.enums.SystemMessageTypeEnum;
import com.shy.common.exception.BizException;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.DateUtils;
import com.shy.common.util.JsoupUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.db.bo.MessageImportExcelTemplate;
import com.shy.db.bo.ReceiptSendDto;
import com.shy.db.dao.ZpReceiptMessageMapper;
import com.shy.db.dto.ReceiptUserDto;
import com.shy.db.entity.TkChamber;
import com.shy.db.entity.XhyCompany;
import com.shy.db.entity.XhyUser;
import com.shy.db.entity.XhyUserMessage;
import com.shy.db.entity.ZpReceiptMessage;
import com.shy.db.enums.ReceiptMessageParamEnum;
import com.shy.db.enums.ReceiptSendTypeEnum;
import com.shy.db.service.*;
import com.shy.db.service.support.ImportBatchRowSupport;
import com.shy.db.service.support.SmsImportBatchStore;
import com.shy.db.spi.company.CompanyReadSpi;
import com.shy.db.spi.member.MemberFeeReadSpi;
import com.shy.db.spi.member.MemberReadSpi;
import com.shy.db.spi.member.MemberUserSpi;
import com.shy.db.spi.task.TaskExecutorReadSpi;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.MessageExcelTemplateVo;
import com.shy.db.vo.ReceiptSendUserVO;
import com.shy.db.vo.ReceiptVO;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.TextNode;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.Resource;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/7/29
 */
@Service
public class ReceiptMessageServiceImpl implements ReceiptMessageService {

    @Autowired
    private ZpReceiptMessageMapper receiptMessageMapper;
    @Autowired
    private MessageService messageService;
    /**
     * 编程式事务：发消息链路上"上传 COS / 投递通知"都是外部调用，必须在事务之外，
     * 事务只装本地写（标记已发送 + 落收件人行）。见 docs/design/2026-09-28-回执消息发送事务边界治理.md
     */
    @Autowired
    private TransactionTemplate transactionTemplate;
    @Autowired
    private ObjectProvider<TaskExecutorReadSpi> taskExecutorReadSpiObjectProvider;
    @Autowired
    private UserService userService;
    @Autowired
    private MemberUserSpi memberUserSpi;
    @Autowired
    private MemberReadSpi memberReadSpi;
    @Autowired
    private MemberFeeReadSpi memberFeeReadSpi;
    @Autowired
    private SubscribeTemplateService subscribeTemplateService;
    @Autowired
    private CompanyService companyService;
    // 资源变量解析经 SPI 注册分发（List 遍历，缺失实现安全降级），不再单例强依赖活动域
    @Autowired
    private ReceiptResourceVarResolver receiptResourceVarResolver;
    /** 导入名单暂存（解析结果落 Redis，发送时只传 batchId，避免大 body 被截断导致验签失败） */
    @Autowired
    private SmsImportBatchStore smsImportBatchStore;
    /** 发送前的短信余额校验（纯短信/密信方式才校验） */
    @Autowired
    private ChamberService chamberService;

    @Value("${openHost}")
    private String openHost;

    @Override
    public Map<String, Object> getList(Integer shId, Integer branchId, Integer adminBranch, Boolean sendStatus,
                                       Integer type, String title, Integer page, Integer size) {
        ZPExample example = new ZPExample(ZpReceiptMessage.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        // 分支机构管理员只看本机构发出的消息：以登录身份为准，忽略前端传的机构
        if (adminBranch != null && adminBranch > 0) {
            criteria.andEqualTo("branchId", adminBranch);
        } else if (branchId != null) {
            // 总会：null=全部，0=本会，>0=指定机构
            criteria.andEqualTo("branchId", branchId);
        }
        if (StringUtils.isNotBlank(title)) {
            criteria.andLike("title", "%" + title + "%");
        }
        if (sendStatus != null) {
            if (sendStatus) {
                criteria.andIsNotNull("sendTime");
            } else {
                criteria.andIsNull("sendTime");
            }
        }
        if (type != null) {
            criteria.andEqualTo("type", type);
        }
        example.setOrderByClause("send_time desc");
        PageHelper.startPage(page, size);
        List<ZpReceiptMessage> messages = receiptMessageMapper.selectByExample(example);
        if (messages.isEmpty()) {
            return null;
        }
        List<Long> receiptIds = messages.stream().map(ZpReceiptMessage::getId).collect(Collectors.toList());
        Map<Long, List<XhyUserMessage>> messageMap = messageService.getByReceiptIdsAndType(receiptIds, type);
        for (ZpReceiptMessage message : messages) {
            List<XhyUserMessage> messageList = messageMap.getOrDefault(message.getId(), new ArrayList<>());
            message.setSendCount(messageList.size());
            message.setReadCount(((int) messageList.stream().filter(e -> e.getReadStatus() != 0).count()));
        }
        Map<String, Object> map = new HashMap<>();
        map.put("total", ((int) PageInfo.of(messages).getTotal()));
        map.put("list", messages);

        return map;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insert(ZpReceiptMessage message) {
        // 兼容无登录上下文的调用方（如证书通知侧效应）：按本会写入发送机构
        insert(message, 0);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insert(ZpReceiptMessage message, Integer adminBranch) {
        message.setCreateTime(new Date());
        message.setUpdateTime(new Date());
        message.setId(SequenceUtils.getLongSequence());
        // 发送机构只认登录身份：总会(0)记本会、分支机构管理员记本机构，不接收前端传值
        message.setBranchId(adminBranch != null && adminBranch > 0 ? adminBranch : 0);
        List<ReceiptUserDto> receiptUserList = message.getReceiptUserList();
        if (receiptUserList != null && !receiptUserList.isEmpty()) {
            String receiptUsers = JSON.toJSONString(receiptUserList);
            message.setReceiptUsers(receiptUsers);
        }
        receiptMessageMapper.insertSelective(message);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(ZpReceiptMessage message) {
        // 兼容无登录上下文的调用方：不改变既有发送机构
        update(message, 0);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(ZpReceiptMessage message, Integer adminBranch) {
        message.setUpdateTime(new Date());
        if (adminBranch != null && adminBranch > 0) {
            // 只补空的归属：已有非 0 发送机构的消息（如机构发出的）不被改成总会 / 其他机构
            ZpReceiptMessage exist = receiptMessageMapper.selectByPrimaryKey(message.getId());
            Integer existBranchId = exist == null || exist.getBranchId() == null ? 0 : exist.getBranchId();
            message.setBranchId(existBranchId > 0 ? existBranchId : adminBranch);
        } else {
            // 总会编辑：置空让 updateByPrimaryKeySelective 跳过该列，保留原归属
            message.setBranchId(null);
        }
        receiptMessageMapper.updateByPrimaryKeySelective(message);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(ZpReceiptMessage message, Integer adminBranch, Integer shId) {
        // 先按登录租户锁定消息，避免通过 id 编辑别家消息。
        ZpReceiptMessage exist = receiptMessageMapper.selectByPrimaryKeyWithTenant(message.getId(), shId);
        if (exist == null || Boolean.TRUE.equals(exist.getDeleted())) {
            throw new ValidateException("未找到消息信息！");
        }
        update(message, adminBranch);
    }

    @Override
    public ZpReceiptMessage getDetail(Long id, boolean needUserList) {
        return getDetail(id, needUserList, null);
    }

    @Override
    public ZpReceiptMessage getDetail(Long id, boolean needUserList, Integer shId) {
        ZpReceiptMessage message = shId == null
                ? receiptMessageMapper.selectByPrimaryKey(id)
                : receiptMessageMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (shId != null && (message == null || Boolean.TRUE.equals(message.getDeleted()))) {
            throw new ValidateException("未找到消息信息！");
        }
        if (needUserList && message != null) {
            setReceiptUsers(message);
        }
        return message;
    }

    private void setReceiptUsers(ZpReceiptMessage message) {
        String receiptUsers = message.getReceiptUsers();
        List<ReceiptUserDto> receiptUserList = JSON.parseArray(receiptUsers, ReceiptUserDto.class);
        if (receiptUserList != null && !receiptUserList.isEmpty()) {
            // 只展示消息所属租户的会员/单位/用户，避免 receipt_users 中被塞入他租户 id 后反查出敏感资料
            Integer shId = message.getShId();
            List<Long> memberIdList = receiptUserList.stream().map(ReceiptUserDto::getMemberId).filter(Objects::nonNull).collect(Collectors.toList());
            Map<Long, MemberBo> memberMap = memberReadSpi.getByIds(memberIdList).stream()
                    .filter(e -> Objects.equals(e.getShId(), shId))
                    .collect(Collectors.toMap(MemberBo::getId, e -> e, (a, b) -> a));
            List<Long> companyIds = memberMap.values().stream()
                    .map(MemberBo::getCompanyId)
                    .filter(Objects::nonNull)
                    .filter(e -> e > 0)
                    .collect(Collectors.toList());
            Map<Long, XhyCompany> companyMap = companyService.getByIds(companyIds).entrySet().stream()
                    .filter(e -> Objects.equals(e.getValue().getShId(), shId))
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
            List<Long> userIdList = receiptUserList.stream().flatMap(e -> e.getUserIds().stream()).filter(Objects::nonNull).collect(Collectors.toList());
            Map<Long, UserBo> userMap = memberUserSpi.getByIds(userIdList).entrySet().stream()
                    .filter(e -> Objects.equals(e.getValue().getShId(), shId))
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

            List<ReceiptSendUserVO> receiptSendUserVOList = new ArrayList<>();
            for (ReceiptUserDto receiptUserDto : receiptUserList) {
                ReceiptSendUserVO receiptSendUserVO = new ReceiptSendUserVO();

                Long memberId = receiptUserDto.getMemberId();
                List<Long> userIds = receiptUserDto.getUserIds();

                if (userIds == null || userIds.isEmpty()) {
                    continue;
                }
                Long delegateUserId = null;
                if (memberId != null && memberId != 0) {
                    MemberBo member = memberMap.get(memberId);
                    if (member != null) {
                        receiptSendUserVO.setMemberId(member.getId());
                        receiptSendUserVO.setUserId(member.getUserId());
                        receiptSendUserVO.setJobName(member.getJobName());
                        receiptSendUserVO.setMemberType(member.getMemberType());
                        delegateUserId = member.getUserId();
                        if (member.getMemberType() != null && member.getMemberType() == 2) {
                            Long companyId = member.getCompanyId();
                            XhyCompany company = companyMap.get(companyId);
                            if (company != null) {
                                receiptSendUserVO.setCompanyName(company.getCompanyName());
                            }
                        }
                    }
                }
                receiptSendUserVO.setMemberId(memberId);

                List<UserBo> userList = new ArrayList<>();
                for (Long uid : userIds) {
                    UserBo src = userMap.get(uid);
                    if (src == null) {
                        continue;
                    }
                    UserBo user = new UserBo();
                    BeanUtils.copyProperties(src, user);
                    // 通知详情只暴露展示字段，密码/证件号不得随 UserBo 一起返回前端
                    user.setPassword(null);
                    user.setIdCard(null);
                    if (delegateUserId == null || Objects.equals(user.getId(), delegateUserId)) {
                        user.setUserType(1);
                    } else {
                        user.setUserType(3);
                    }
                    userList.add(user);
                }
                receiptSendUserVO.setMemberUsers(userList.stream().sorted(Comparator.comparing(UserBo::getUserType)).collect(Collectors.toList()));
                receiptSendUserVOList.add(receiptSendUserVO);
            }
            message.setReceiptSendUserVOList(receiptSendUserVOList);
        }
    }

    @Override
    public void sendToMembers(ReceiptSendDto dto) {
        // dto.shId 已由 TenantBodyShIdAdvice 从登录令牌覆盖；按 id + sh_id 取消息，堵住跨租户发送
        ZpReceiptMessage message = receiptMessageMapper.selectByPrimaryKeyWithTenant(dto.getId(), dto.getShId());
        if (message == null || Boolean.TRUE.equals(message.getDeleted())) {
            throw new ValidateException("消息不存在！");
        }
        // 同一会籍兼任多个角色只发一次，不合并不同会籍的通知
        long recipientCount = countDistinctRecipients(dto.getReceiptUsers());
        if (recipientCount == 0) {
            // 没有收件人：保持原语义——直接返回，不报错、不落任何行
            return;
        }
        assertSmsNumberEnough(message.getShId(), dto.getSendType(), recipientCount);

        // 事务外：Excel 模板消息的每人正文先渲染再上传 COS——外部调用绝不进事务，否则 COS 一慢事务就跟着挂住
        Map<Long, String> contentUrlMap = messageService.uploadExcelContents(message.getShId(),
                buildExcelContents(message, dto));

        // 短事务：只做本地写（标记已发送 + 落收件人行，两件事必须同一事务）；返回落库行供提交后推送复用
        List<XhyUserMessage> savedMessages = transactionTemplate.execute(status -> {
            message.setSendTime(new Date());
            receiptMessageMapper.updateByPrimaryKeySelective(message);
            return messageService.saveReceiptMessagesToMembers(message, dto.getReceiptUsers(), contentUrlMap);
        });

        // 提交之后再投递通知（事务回滚则不发，避免"通知已发、数据回滚"的幽灵通知）
        messageService.pushReceiptMessages(message, dto.getSendType(), savedMessages);
    }

    /** 收件人去重计数：同一会籍（memberId）下同一用户只算一人，不同会籍分别计 */
    private long countDistinctRecipients(List<ReceiptUserDto> receiptUsers) {
        return receiptUsers.stream()
                .flatMap(e -> e.getUserIds().stream().map(userId -> Arrays.asList(
                        e.getMemberId() == null ? 0L : e.getMemberId(), userId)))
                .distinct()
                .count();
    }

    /**
     * 短信余额校验（纯微信发送不校验）。
     * <p>租户取自消息里持久化的 shId，不用请求传入的 shId（多租户红线：不信任客户端）。
     */
    private void assertSmsNumberEnough(Integer shId, Integer sendType, long recipientCount) {
        if (Objects.equals(sendType, ReceiptSendTypeEnum.WX.getId())) {
            return;
        }
        TkChamber chamber = chamberService.findById(shId);
        if (chamber != null && recipientCount > chamber.getSmsNumber()) {
            throw new BizException(456, "短信余额不足，无法发送！请先前往充值或使用纯微信方式发送");
        }
    }

    /**
     * Excel 模板消息：按导入批次号还原每个收件人的正文（userId → 渲染后的正文）。
     * <p>
     * 改动前这份 map 由前端整份塞进请求体（每人一篇完整正文，5000 行即 MB 级、超限被截断会报验签失败）；
     * 现在前端只回传批次号：模板取消息已持久化的正文（含 `#{列名}` 占位符），按名单行逐人替换。
     * <p>
     * <b>必须在事务外调用</b>：读正文要访问 COS（HTTP），渲染后的正文还要逐个上传 COS。
     *
     * @return userId → 该用户的正文；非导入路径（无批次号）返回 null，表示没有每人不同的正文
     */
    private Map<Long, String> buildExcelContents(ZpReceiptMessage message, ReceiptSendDto dto) {
        if (StrUtil.isBlank(dto.getBatchId())) {
            return null;
        }
        List<Map<String, Object>> rows = smsImportBatchStore.getUserList(message.getShId(), dto.getBatchId());
        if (CollUtil.isEmpty(rows)) {
            throw new ValidateException(SmsImportBatchStore.MISSING_HINT);
        }
        String template = message.articleContent();
        if (StrUtil.isBlank(template)) {
            return null;
        }
        // 只给"本次确实要发"的人渲染：收件人已由前端按同一口径筛过（表格里没匹配到用户的、访客都不在其中）
        Set<Long> recipientIds = dto.getReceiptUsers().stream()
                .flatMap(e -> e.getUserIds().stream())
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, String> contents = new HashMap<>();
        for (Map<String, Object> row : rows) {
            Long userId = ImportBatchRowSupport.userId(row);
            if (userId == null || !recipientIds.contains(userId)) {
                continue;
            }
            // 同一 userId 命中多行时后写覆盖（与改动前前端 result[userId] = … 的语义一致）
            contents.put(userId, ImportBatchRowSupport.renderPlaceholders(template, ImportBatchRowSupport.excelRow(row)));
        }
        return contents;
    }

    @Override
    public void send(Long rmId, List<Long> userIds, Integer sendType,
                     Long paramId, ReceiptMessageParamEnum receiptMessageParamEnum, Integer shId) {
        // 该入口的 messageId 来自客户端/业务参数，必须带登录租户取消息，避免跨租户标记已发送
        ZpReceiptMessage message = receiptMessageMapper.selectByPrimaryKeyWithTenant(rmId, shId);
        if (message == null || Boolean.TRUE.equals(message.getDeleted())) {
            throw new ValidateException("消息不存在！");
        }
        message.setSendTime(new Date());
        message.setParamId(paramId);
        message.setParamCode(receiptMessageParamEnum.getCode());

        // 短事务：只做本地写（该入口不带 Excel 内容，事务外无需上传）；返回落库行供提交后推送复用
        List<XhyUserMessage> savedMessages = transactionTemplate.execute(status -> {
            receiptMessageMapper.updateByPrimaryKeySelective(message);
            return messageService.saveReceiptMessages(message, userIds, null);
        });

        // 提交之后再投递通知（事务回滚则不发）
        messageService.pushReceiptMessages(message, sendType, savedMessages);
    }

    @Override
    public Map<String, Object> uploadMessageTemplate(MultipartFile file, Integer shId, Boolean isMsgNotify) {
        List<List<String>> readData = new ArrayList<>();
        try (InputStream inputStream = file.getInputStream()) {
            EasyExcel.read(inputStream, new MessageImportExcelTemplate(readData)).headRowNumber(1).doReadAll();
        } catch (IOException e) {
            throw new ValidateException("解析出错了!");
        }

        if (readData.isEmpty()) {
            throw new ValidateException("未解析到数据!");
        }

        Map<String, Object> result = new HashMap<>();

        result.put("headList", readData.get(0));
        result.put("userList", isMsgNotify ? getUserInfoFromExcel(shId, readData) : getExcelInfo(readData));
        // 解析结果**暂存服务端**并把批次号回给前端：发送时只传 {公共字段, recipients, batchId}，body 保持 KB 级 ——
        // 原实现解析完只回传前端，导致发送时要把整份名单（含每行的 excelFieldMap）再塞进 JSON body（1000 行 MB 级），
        // 超限被截断后服务端算出的 sign 与前端不一致，报「验签失败」。
        result.put("batchId", smsImportBatchStore.save(shId, result));

        return result;
    }

    @Override
    public List<XhyUserMessage> getMessages(Long userId, Integer page, Integer size) {
        PageHelper.startPage(page, size);

        List<XhyUserMessage> messages = messageService.getMessageByUserIdForWx(userId);
        List<Long> receiptIds = messages.stream().filter(e -> e.getReceiptId() != null && e.getReceiptId() > 0)
                .map(XhyUserMessage::getReceiptId)
                .distinct().collect(Collectors.toList());
        Map<Long, ZpReceiptMessage> receiptMessageMap = getByIds(receiptIds);
        List<Long> taskExecutorIds = messages.stream().filter(e -> e.getType().equals(SystemMessageTypeEnum.TASK.getType()))
                .map(XhyUserMessage::getLinkId)
                .distinct().collect(Collectors.toList());

        TaskExecutorReadSpi executorReadSpi = taskExecutorReadSpiObjectProvider.getIfAvailable();
        Map<Long, TaskExecutorLinkBo> taskLinkMap;
        if (executorReadSpi != null) {
            taskLinkMap = executorReadSpi.getTaskLinkByExecutorIds(taskExecutorIds);
        } else {
            taskLinkMap = new HashMap<>();
        }

        messages.forEach(e -> {
            String pagePath = SystemMessageTypeEnum.getPagePathByType(e.getType());
            if (e.getParams() != null) {
                pagePath = StrUtil.format(pagePath, e.getParams());
            }
            e.setPagePath(pagePath);
            ZpReceiptMessage receiptMessage = receiptMessageMap.get(e.getReceiptId());

            if (receiptMessage != null && receiptMessage.hasContent()) {
                e.setPagePath(SystemMessageTypeEnum.RECEIPT_MESSAGE.getPagePath() + e.getReceiptId() + "&messageId=" + e.getId());
            } else if (e.getLinkId() > 0 && StrUtil.isNotBlank(pagePath)) {
                e.setPagePath(pagePath + e.getLinkId());
            }

            if (e.getType().equals(SystemMessageTypeEnum.TASK.getType())) {
                TaskExecutorLinkBo task = taskLinkMap.getOrDefault(e.getLinkId(), new TaskExecutorLinkBo());
                pagePath = SystemMessageTypeEnum.getPagePathByType(task.getLinkType());
                e.setPagePath(pagePath + (task.getLinkId() == null || task.getLinkId() == 0 ? "" : task.getLinkId())
                        + (pagePath.contains("?") ? "&" : "?") + "executorId=" + e.getLinkId());
            }

            if (e.getType().equals(SystemMessageTypeEnum.BIZ_CARD_EXCHANGE_REPLY.getType())
                    || e.getType().equals(SystemMessageTypeEnum.BIZ_CARD_EXCHANGE_APPLY.getType())) {
                e.setPagePath(SystemMessageTypeEnum.getPagePathByType(e.getType()) + e.getId());
            }

            if (e.getType().equals(SystemMessageTypeEnum.FORUM_REPLY_NOTICE.getType())) {
                e.setPagePath(SystemMessageTypeEnum.FORUM_REPLY_NOTICE.getPagePath()
                        + openHost + "/article_v3/#/forum/detail/" + e.getLinkId());
            }

            if (e.getType() != null) {
                e.setTag(SystemMessageTypeEnum.getTagByType(e.getType()));
            }
        });
        return messages;
    }

    @Override
    public void dealReceipt(Integer shId, Long userId, Long linkId) {
        ZpReceiptMessage receiptMessage = findByLinkId(shId, linkId, SystemMessageTypeEnum.MESSAGE_VOTE.getType());
        if (receiptMessage != null) {
            messageService.dealReceiptByUserIdAndReceiptId(receiptMessage.getId(), userId);
        }
    }

    @Override
    public void send(ZpReceiptMessage message, List<Long> userIds, Integer sendType) {
        message.setSendTime(new Date());

        // 短事务：只做本地写。insert/update 是同来自调用，这里用 TransactionTemplate 显式开事务，
        // 不依赖它们自身的 @Transactional 注解；返回落库行供提交后推送复用
        List<XhyUserMessage> savedMessages = transactionTemplate.execute(status -> {
            if (message.getId() == null) {
                insert(message);
            } else {
                update(message);
            }
            return messageService.saveReceiptMessages(message, userIds, null);
        });

        // 提交之后再投递通知（事务回滚则不发）
        messageService.pushReceiptMessages(message, sendType, savedMessages);
    }

    private Map<Long, ZpReceiptMessage> getByIds(List<Long> receiptIds) {
        if (receiptIds.isEmpty()) {
            return new HashMap<>(0);
        }
        ZPExample example = new ZPExample(ZpReceiptMessage.class);
        example.or().andIn("id", receiptIds);
        return receiptMessageMapper.selectByExample(example).stream().collect(Collectors.toMap(ZpReceiptMessage::getId, e -> e));
    }

    private List<HashMap<String, String>> getExcelInfo(List<List<String>> readData) {
        List<HashMap<String, String>> excelUserInfos = new ArrayList<>();
        if (readData == null || readData.isEmpty()) {
            return excelUserInfos;
        }

        List<String> headRows = readData.get(0);
        int mobileIndex = headRows.indexOf("手机号码");
        if (mobileIndex == -1) {
            throw new ValidateException("表头中没有手机号码");
        }

        for (int i = 1; i < readData.size(); i++) {
            List<String> row = readData.get(i);
            String rowMobile = row.get(mobileIndex);
            if (CommonUtil.isBlank(rowMobile)) {
                continue;
            }

            HashMap<String, String> excelUserInfo = new HashMap<>();
            // 空单元格是 null：这里统一落成空串 —— 发送时要按这些列替换 #{列名} 占位符，
            // 保留 null 会在名单暂存（JSON 序列化默认丢 null 键）后彻底丢掉该列，导致占位符替换不掉、原样发给客户
            IntStream.range(0, Math.min(row.size(), headRows.size())).forEach(index -> {
                String cell = row.get(index);
                excelUserInfo.put(headRows.get(index), cell == null ? "" : cell);
            });

            excelUserInfos.add(excelUserInfo);
        }

        return excelUserInfos;
    }

    private ArrayList<MessageExcelTemplateVo> getUserInfoFromExcel(Integer shId, List<List<String>> readData) {
        ArrayList<MessageExcelTemplateVo> userList = new ArrayList<>();
        if (readData == null || readData.isEmpty()) {
            return userList;
        }

        List<String> headRows = readData.get(0);
        int mobileIndex = headRows.indexOf("手机号码");
        if (mobileIndex == -1) {
            throw new ValidateException("表头中没有手机号码");
        }
        int nameIndex = headRows.indexOf("姓名");

        List<String> mobiles = readData.subList(1, readData.size()).stream()
                .map(e -> e.get(mobileIndex)).filter(CommonUtil::isNotBlank).distinct().collect(Collectors.toList());
        if (mobiles.isEmpty()) {
            return userList;
        }

        Map<String, UserBo> mobileMap = userService.getOrCreateByMobiles(shId, mobiles);
        // getOrCreate 只写手机号；表格有「姓名」时写入/回填用户表 username
        fillUsernameFromExcel(mobileMap, readData, mobileIndex, nameIndex);

        for (int i = 1; i < readData.size(); i++) {
            List<String> row = readData.get(i);
            String rowMobile = row.get(mobileIndex);
            if (CommonUtil.isBlank(rowMobile)) {
                continue;
            }

            MessageExcelTemplateVo userInfoWithExcel = new MessageExcelTemplateVo();
            userInfoWithExcel.setUserInfo(mobileMap.get(rowMobile));

            HashMap<String, String> excelUserInfo = new HashMap<>();
            // 空单元格是 null：统一落成空串 —— 短信侧要按这些列替换 #{列名} 占位符，
            // 保留 null 会在名单暂存（JSON 序列化默认丢 null 键）后彻底丢掉该列，导致占位符替换不掉、原样发给客户
            IntStream.range(0, Math.min(row.size(), headRows.size())).forEach(index -> {
                String cell = row.get(index);
                excelUserInfo.put(headRows.get(index), cell == null ? "" : cell);
            });
            userInfoWithExcel.setExcelUserInfo(excelUserInfo);

            userList.add(userInfoWithExcel);
        }

        return userList;
    }

    /**
     * 导入时把 Excel「姓名」写入 xhy_user.username（仅原姓名为空时回填，不覆盖已有姓名）
     */
    private void fillUsernameFromExcel(Map<String, UserBo> mobileMap, List<List<String>> readData,
                                       int mobileIndex, int nameIndex) {
        if (nameIndex < 0 || mobileMap == null || mobileMap.isEmpty()) {
            return;
        }
        List<XhyUser> toUpdate = new ArrayList<>();
        Set<Long> updatedIds = new HashSet<>();
        for (int i = 1; i < readData.size(); i++) {
            List<String> row = readData.get(i);
            if (row == null || mobileIndex >= row.size()) {
                continue;
            }
            String rowMobile = row.get(mobileIndex);
            if (CommonUtil.isBlank(rowMobile)) {
                continue;
            }
            String rowName = nameIndex < row.size() ? row.get(nameIndex) : null;
            if (CommonUtil.isBlank(rowName)) {
                continue;
            }
            UserBo user = mobileMap.get(rowMobile);
            if (user == null || user.getId() == null || StringUtils.isNotBlank(user.getUsername())) {
                continue;
            }
            if (!updatedIds.add(user.getId())) {
                continue;
            }
            String username = rowName.trim();
            user.setUsername(username);
            XhyUser update = new XhyUser();
            update.setId(user.getId());
            update.setUsername(username);
            toUpdate.add(update);
        }
        if (!toUpdate.isEmpty()) {
            userService.batchUpdate(toUpdate);
        }
    }

    @Override
    public Map<String, Object> getReceiptList(Long id, Integer readStatus, String keyword, Integer page, Integer size) {
        return getReceiptList(id, readStatus, keyword, page, size, null);
    }

    @Override
    public Map<String, Object> getReceiptList(Long id, Integer readStatus, String keyword, Integer page, Integer size, Integer shId) {
        ZpReceiptMessage receiptMessage = shId == null
                ? receiptMessageMapper.selectByPrimaryKey(id)
                : receiptMessageMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (receiptMessage == null || Boolean.TRUE.equals(receiptMessage.getDeleted())) {
            throw new ValidateException("未找到消息信息！");
        }
        PageHelper.startPage(page, size);
        List<ReceiptVO> list = receiptMessageMapper.getUserByMessageAndType(receiptMessage.getShId(), id, readStatus, keyword);

        memberUserSpi.disposeJobName(receiptMessage.getShId(), list);

        Map<String, Object> result = new HashMap<>();
        result.put("total", ((int) PageInfo.of(list).getTotal()));
        result.put("list", list);
        return result;
    }

    @Override
    public void delete(Long id) {
        delete(id, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id, Integer shId) {
        ZpReceiptMessage message = shId == null
                ? receiptMessageMapper.selectByPrimaryKey(id)
                : receiptMessageMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (message == null || Boolean.TRUE.equals(message.getDeleted())) {
            throw new ValidateException("未找到消息信息！");
        }
        if (message.getSendTime() != null) {
            throw new ValidateException("消息已发送，无法删除！");
        }
        receiptMessageMapper.logicDeleteById(id);
    }

    @Override
    public ZpReceiptMessage getDetailWithUser(Long receiptId, Long userId, Long messageId) {
        ZpReceiptMessage message = receiptMessageMapper.selectByPrimaryKey(receiptId);
        if (message == null) {
            throw new ValidateException("未找到消息详情！");
        }
        UserBo user = memberUserSpi.getByIdWithMemberInfo(userId);
        replaceVarIfNecessary(message, user);

        XhyUserMessage userMessage;
        if (messageId != null) {
            userMessage = messageService.getById(messageId);
        } else {
            userMessage = messageService.getByMessageAndUserId(receiptId, userId);
        }
        if (userMessage == null) {
            throw new ValidateException("未找到对应消息！");
        }
        if (userMessage.getContentId() > 0 || StringUtils.isNotBlank(userMessage.getContentUrl())) {
            message.setContent(userMessage.articleContent());
        }

        message.setReadStatus(userMessage.getReadStatus());
        message.setReply(userMessage.getReply());
        message.setCanDeal(1);
        message.setMsgId(userMessage.getId());
        message.setPagePath(SystemMessageTypeEnum.getPagePathByType(message.getType()) + (userMessage.getLinkId() > 0 ? userMessage.getLinkId() : ""));

        return message;
    }

    @Override
    public void notifyAgain(Integer shId, Long receiptId) {
        ZpReceiptMessage receiptMessage = receiptMessageMapper.selectByPrimaryKeyWithTenant(receiptId, shId);
        if (receiptMessage == null || Boolean.TRUE.equals(receiptMessage.getDeleted())) {
            throw new ValidateException("未找到消息信息！");
        }
        // 新消息按会籍区分；历史消息缺少会籍标识，沿用原有的用户和内容去重规则。
        List<XhyUserMessage> messageList = messageService.getUnDealUser(shId, receiptId).stream()
                .collect(Collectors.toMap(msg -> Arrays.asList(msg.getUserId(), msg.getSmsContent(),
                                msg.getParams() == null ? null : msg.getParams().get(MessageService.RECEIPT_MEMBER_ID_PARAM)),
                        msg -> msg, (a, b) -> a, LinkedHashMap::new))
                .values().stream().collect(Collectors.toList());
        if (messageList.isEmpty()) {
            throw new ValidateException("无人员可通知！");
        }

        subscribeTemplateService.batchPush(receiptMessage.getShId(), receiptMessage.getType(), messageList,
                ReceiptSendTypeEnum.SMS.getId(), null, receiptMessage, SmsSendSourceEnum.MANUAL);
    }

    @Override
    public void updateReceiptAttachment(Long receiptId, String attachment) {
        ZpReceiptMessage message = new ZpReceiptMessage();
        message.setId(receiptId);
        message.setUpdateTime(new Date());
        message.setAttachment(attachment);
        receiptMessageMapper.updateByPrimaryKeySelective(message);
    }

    @Override
    public List<ZpReceiptMessage> findByContentId(Integer shId, Long voteId) {
        ZPExample example = new ZPExample(ZpReceiptMessage.class);
        example.and().andEqualTo("shId", shId).andEqualTo("contentId", voteId).andEqualTo("deleted", false);
        return receiptMessageMapper.selectByExample(example);
    }

    @Override
    public List<ZpReceiptMessage> findByContentIds(Integer shId, List<Long> voteIds) {
        ZPExample example = new ZPExample(ZpReceiptMessage.class);
        example.and().andEqualTo("shId", shId).andIn("contentId", voteIds).andEqualTo("deleted", false);
        return receiptMessageMapper.selectByExample(example);
    }

    @Override
    public ZpReceiptMessage findByLinkId(Integer shId, Long voteId, Integer type) {
        ZPExample example = new ZPExample(ZpReceiptMessage.class);
        example.and().andEqualTo("shId", shId).andEqualTo("linkId", voteId)
                .andEqualTo("type", type).andEqualTo("deleted", false);
        return receiptMessageMapper.selectByExampleLimitOne(example);
    }

    private void replaceVarIfNecessary(ZpReceiptMessage message, UserBo user) {
        if (user == null) {
            return;
        }
        String content = message.articleContent();
        if (StringUtils.isNotBlank(content)) {
            Document document = Jsoup.parse(content);
            List<TextNode> textNode = JsoupUtil.getTextNode(document);
            Map<Long, ActivityResourceMsgBo> activityResourceMsgBoMap = new HashMap<>();
            if (CommonUtil.isNotBlank(message.getParamCode()) && message.getParamId() != null) {
                // 按 paramCode 经注册分发解析变量列表（贡献者为空时返回空集合）
                List<ActivityResourceMsgBo> bos = receiptResourceVarResolver.resolveVarList(
                        message.getShId(), message.getParamCode(), message.getParamId().intValue());
                activityResourceMsgBoMap = bos.stream().collect(Collectors.toMap(ActivityResourceMsgBo::getUserId, e -> e, (a, b) -> a));
            }
            for (TextNode node : textNode) {
                if (node.text().contains(Constants.MSG_VAR_COMPANY)) {
                    node.text(node.text().replace(Constants.MSG_VAR_COMPANY, ifNull(user.getCompanyName())));
                }
                if (node.text().contains(Constants.MSG_VAR_MEMBER_FEE)) {
                    BigDecimal fees;
                    List<MemberBo> memberInfos = user.getMemberInfos();
                    if (memberInfos == null || memberInfos.isEmpty()) {
                        fees = null;
                    } else {
                        fees = memberFeeReadSpi.getMembershipFeeByMemberId(memberInfos.get(0).getId());
                    }
                    node.text(node.text().replace(Constants.MSG_VAR_MEMBER_FEE, fees == null ? "暂无" : fees.toString()));
                }
                if (node.text().contains(Constants.MSG_VAR_JOB_NAME)) {
                    node.text(node.text().replace(Constants.MSG_VAR_JOB_NAME, ifNull(user.getJobName())));
                }
                if (node.text().contains(Constants.MSG_VAR_USERNAME)) {
                    node.text(node.text().replace(Constants.MSG_VAR_USERNAME, ifNull(user.getUsername())));
                }
                if (node.text().contains(Constants.MSG_VAR_RESOURCE_TABLE_NAME)) {
                    node.text(node.text().replace(Constants.MSG_VAR_RESOURCE_TABLE_NAME,
                            ifNull(activityResourceMsgBoMap.getOrDefault(user.getId(), new ActivityResourceMsgBo()).getTableName())));
                }
                if (node.text().contains(Constants.MSG_VAR_RESOURCE_GROUP_NO)) {
                    node.text(node.text().replace(Constants.MSG_VAR_RESOURCE_GROUP_NO,
                            ifNull(activityResourceMsgBoMap.getOrDefault(user.getId(), new ActivityResourceMsgBo()).getGroupNo())));
                }
                if (node.text().contains(Constants.MSG_VAR_EXPIRE_DATE)) {
                    List<MemberBo> memberInfos = user.getMemberInfos();
                    if (memberInfos != null && !memberInfos.isEmpty()) {
                        MemberBo member = memberInfos.get(0);
                        if (member.getPayedTo() != null) {
                            node.text(node.text().replace(Constants.MSG_VAR_EXPIRE_DATE, DateUtils.formatDate(member.getPayedTo(), "yyyy-MM-dd")));
                        }
                    }
                }
            }
            message.setContent(document.toString());
        }
    }

    private String ifNull(String str) {
        return str == null ? "" : str;
    }
}
