package com.shy.admin.service;

import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageInfo;
import com.shy.admin.vo.AdminUserMessageVo;
import com.shy.common.auth.entity.PrincipalType;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.bo.PageFieldBo;
import com.shy.common.enums.AdminTypeEnum;
import com.shy.common.enums.SystemMessageTypeEnum;
import com.shy.common.exception.NoAuthorityException;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.process.vo.ProcessToDoVo;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.db.entity.TkChamber;
import com.shy.db.entity.XhyAdmin;
import com.shy.db.entity.XhyUserMessage;
import com.shy.db.entity.xhyOaApply;
import com.shy.db.service.ChamberService;
import com.shy.db.service.AdminService;
import com.shy.db.service.FormService;
import com.shy.db.service.MessageService;
import com.shy.db.service.OaApplyService;
import com.shy.db.service.ProcessService;
import com.shy.db.vo.AdminMessageSummaryVo;
import com.shy.db.vo.XhyOaApplyVo;
import org.redisson.api.RLock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/** Console 收件编排，身份、提醒生成及待办授权只在管理端入口组合。 */
@Service
@DataSource(DataSourceType.WRITE)
public class AdminUserMessageService {
    private static final ZoneId BUSINESS_ZONE = ZoneId.of("Asia/Shanghai");
    private static final int SMS_LOW_THRESHOLD = 100;

    @Resource private MessageService messageService;
    @Resource private ChamberService chamberService;
    @Resource private AdminService adminService;
    @Resource private ProcessService processService;
    @Resource private OaApplyService oaApplyService;
    @Resource private FormService formService;
    @Resource private RedisUtil redisUtil;
    @Resource private TransactionTemplate transactionTemplate;

    /** 锁必须覆盖真正提交；外层挂起事务，内部模板开启独立的短写事务。 */
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public AdminMessageSummaryVo poll(XhyPrincipal principal) {
        XhyAdmin admin = checkPrincipal(principal);
        Integer shId = principal.getShId();
        Long userId = principal.getUserId();
        RLock lock = redisUtil.getLock("admin_message:" + shId + ":" + userId);
        boolean locked = false;
        try {
            locked = lock.tryLock(3, TimeUnit.SECONDS);
            if (!locked) {
                throw new ValidateException("消息正在刷新，请稍后重试！");
            }
            return transactionTemplate.execute(status -> {
                TkChamber chamber = chamberService.findById(shId);
                if (chamber == null || !Objects.equals(chamber.getDeleted(), 0)) {
                    throw new NoAuthorityException();
                }
                // 经营提醒只发给本协会的高级管理员，使用当前账号记录而非可能尚未刷新的令牌等级。
                if (!Objects.equals(admin.getShId(), shId)
                        || !Objects.equals(admin.getIsAdmin(), AdminTypeEnum.SENIOR_ADMIN.getKey())) {
                    return messageService.getAdminSummary(shId, userId);
                }
                Date now = new Date();
                LocalDate today = now.toInstant().atZone(BUSINESS_ZONE).toLocalDate();
                List<XhyUserMessage> reminders = new ArrayList<>(2);
                if (chamber.getExpireTime() != null) {
                    LocalDate expireDate = chamber.getExpireTime().toInstant().atZone(BUSINESS_ZONE).toLocalDate();
                    long remainingDays = ChronoUnit.DAYS.between(today, expireDate);
                    if (remainingDays >= 0 && remainingDays <= 30) {
                        addReminder(reminders, shId, userId, SystemMessageTypeEnum.ADMIN_PRODUCT_EXPIRE,
                                expireDate, "产品将于 " + expireDate + " 到期，请及时续费。",
                                Collections.singletonMap("expireDate", expireDate.toString()), now);
                    }
                }
                if (chamber.getSmsNumber() != null && chamber.getSmsNumber() <= SMS_LOW_THRESHOLD) {
                    Map<String, String> snapshot = new HashMap<>();
                    snapshot.put("smsNumber", chamber.getSmsNumber().toString());
                    snapshot.put("threshold", Integer.toString(SMS_LOW_THRESHOLD));
                    addReminder(reminders, shId, userId, SystemMessageTypeEnum.ADMIN_SMS_LOW, today,
                            "短信剩余 " + chamber.getSmsNumber() + " 条，请及时充值。", snapshot, now);
                }
                messageService.batchInsert(reminders);
                return messageService.getAdminSummary(shId, userId);
            });
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new ValidateException("消息刷新已中断，请重试！");
        } finally {
            if (locked && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    private void addReminder(List<XhyUserMessage> reminders, Integer shId, Long userId,
                             SystemMessageTypeEnum type, LocalDate cycleDate, String title,
                             Map<String, String> snapshot, Date now) {
        Long cycle = Long.valueOf(cycleDate.format(DateTimeFormatter.BASIC_ISO_DATE));
        if (messageService.hasAdminReminder(shId, userId, type.getType(), cycle)) {
            return;
        }
        XhyUserMessage message = new XhyUserMessage();
        message.setId(SequenceUtils.getLongSequence());
        message.setShId(shId);
        message.setUserId(userId);
        message.setType(type.getType());
        message.setTitle(title);
        message.setLinkId(cycle);
        message.setParams(snapshot);
        message.setReadStatus(0);
        message.setDeleted(false);
        message.setCreateTime(now);
        message.setUpdateTime(now);
        reminders.add(message);
    }

    public Map<String, Object> list(XhyPrincipal principal, String tab, int page, int limit) {
        checkPrincipal(principal);
        if (!"unread".equals(tab) && !"all".equals(tab)) {
            throw new ValidateException("无效的消息分类！");
        }
        List<XhyUserMessage> messages = messageService.getAdminMessages(principal.getShId(), principal.getUserId(),
                "unread".equals(tab), page, limit);
        Map<String, Object> result = new HashMap<>();
        result.put("count", PageInfo.of(messages).getTotal());
        result.put("list", messages.stream().map(this::toVo).collect(Collectors.toList()));
        return result;
    }

    public Integer read(XhyPrincipal principal, Long id) {
        checkPrincipal(principal);
        return messageService.readAdminMessage(principal.getShId(), principal.getUserId(), id);
    }

    /** 仅本人收到的 OA 消息可定位当前有权处理的流程，并读取申请详情。 */
    public Map<String, Object> detail(XhyPrincipal principal, Long id) {
        checkPrincipal(principal);
        Integer shId = principal.getShId();
        XhyUserMessage message = messageService.getAdminMessage(shId, principal.getUserId(), id);
        Map<String, Object> result = new HashMap<>();
        result.put("message", toVo(message));
        if (!Objects.equals(message.getType(), SystemMessageTypeEnum.PROCESS_AUDIT.getType())) {
            return result;
        }

        List<xhyOaApply> applies = oaApplyService.getByIds(shId, Collections.singletonList(message.getLinkId()));
        if (applies.isEmpty()) {
            return result;
        }
        Long processId = applies.get(0).getProcessId();
        ProcessToDoVo todo = processService.getMessageOaTodo(shId, principal.getUserId(), principal.getAdminBranch(), processId);
        if (todo == null || !Objects.equals(todo.getSubjectId(), message.getLinkId())) {
            return result;
        }
        XhyOaApplyVo oa = oaApplyService.applyDetail(shId, todo.getSubjectId());
        if (oa == null || !Objects.equals(oa.getProcessId(), processId)) {
            throw new ValidateException("申请已发生变化，请刷新待办！");
        }
        result.put("todo", todo);
        result.put("oaDetail", oa);
        result.put("formPages", loadOaForms(shId, oa.getFormId(), todo.getSubjectId()));
        return result;
    }

    /** 子表单只沿已授权主表单的配置读取，不允许客户端任意指定表单和答案主体。 */
    private Map<String, List<FormPageBo>> loadOaForms(Integer shId, Long formId, Long recordId) {
        Map<String, List<FormPageBo>> result = new LinkedHashMap<>();
        Deque<Long> pending = new ArrayDeque<>();
        if (formId != null && formId > 0) {
            pending.add(formId);
        }
        while (!pending.isEmpty()) {
            Long current = pending.removeFirst();
            if (result.containsKey(current.toString())) {
                continue;
            }
            List<FormPageBo> pages = formService.getPagesWithAnswer(shId, current, recordId, false);
            result.put(current.toString(), pages);
            for (FormPageBo formPage : pages) {
                for (PageFieldBo portion : formPage.getPageFieldAnswers()) {
                    for (FormFieldBo field : portion.getFields()) {
                        if ("subForm".equals(field.getParamType()) && field.getRefForm() != null && field.getRefForm() > 0
                                && !result.containsKey(field.getRefForm().toString())) {
                            pending.add(field.getRefForm());
                        }
                    }
                }
            }
        }
        return result;
    }

    private AdminUserMessageVo toVo(XhyUserMessage message) {
        AdminUserMessageVo view = new AdminUserMessageVo();
        view.setId(message.getId());
        view.setType(message.getType());
        view.setTitle(message.getTitle());
        switch (message.getType()) {
            case 78:
                view.setTag("OA 待我审批");
                break;
            case 65:
                view.setTag("对公转账待复核");
                break;
            default:
                view.setTag(SystemMessageTypeEnum.getTagByType(message.getType()));
        }
        view.setCreateTime(message.getCreateTime());
        view.setReadStatus(message.getReadStatus());
        return view;
    }

    private XhyAdmin checkPrincipal(XhyPrincipal principal) {
        if (principal == null || principal.getPrincipalType() != PrincipalType.ADMIN.getType()
                || principal.getShId() == null || principal.getShId() <= 0 || principal.getUserId() <= 0) {
            throw new NoAuthorityException();
        }
        XhyAdmin admin = adminService.getByUserId(principal.getUserId());
        if (admin == null || admin.getIsAdmin() == null || admin.getIsAdmin() < 1) {
            throw new NoAuthorityException();
        }
        if (Objects.equals(admin.getShId(), principal.getShId())) {
            return admin;
        }
        if (!Objects.equals(admin.getShId(), 0)) {
            throw new NoAuthorityException();
        }
        // 平台账号可跨协会，沿用登录时的协会资格判断。
        TkChamber chamber = chamberService.findById(principal.getShId());
        if (chamber == null || !Boolean.TRUE.equals(adminService.checkAdmin(admin, chamber))) {
            throw new NoAuthorityException();
        }
        return admin;
    }
}
