package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.db.dao.XhyBizCardExchangeMapper;
import com.shy.db.dao.XhyBizCardHolderMapper;
import com.shy.db.entity.XhyBizCardExchange;
import com.shy.db.entity.XhyBizCardHolder;
import com.shy.db.entity.XhyUser;
import com.shy.common.enums.SystemMessageTypeEnum;
import com.shy.db.notice.NoticeFutureAwaiter;
import com.shy.db.notice.NoticeResult;
import com.shy.db.notice.VarReplaceBo;
import com.shy.db.service.BizCardService;
import com.shy.db.service.SubscribeTemplateService;
import com.shy.db.service.UserService;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.BizCardExchangeInfo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

/**
 * @author lxl
 * @Description 名片
 * @createTime 2023年12月13日 09:42:00
 */
@Service
public class BizCardServiceImpl implements BizCardService {

    @Autowired
    private SubscribeTemplateService subscribeTemplateService;
    @Autowired
    private XhyBizCardHolderMapper bizCardHolderMapper;
    @Autowired
    private XhyBizCardExchangeMapper cardExchangeMapper;
    @Autowired
    private UserService userService;

    @Override
    public void exchangeApply(Long userId, Long targetId, Integer shId) throws ExecutionException, InterruptedException {
        XhyBizCardExchange exchangeExist = getExchangeExist(shId, userId, targetId);
        if (exchangeExist != null) {
            throw new ValidateException("您已提交过申请，请耐心等待！");
        }
        XhyUser user = userService.getById(userId);
        if (user == null) {
            throw new ValidateException("用户不存在！");
        }
        VarReplaceBo varReplaceBo = VarReplaceBo.builder()
                .username(user.getUsername()).build();
        CompletableFuture<NoticeResult> result = subscribeTemplateService.push(shId, targetId, null,
                SystemMessageTypeEnum.BIZ_CARD_EXCHANGE_APPLY, varReplaceBo, null);

        // 有界等待通知结果：超时返回 null（messageId 是消息入口反查本条记录的键，取不到时留空并已打 WARN），
        // 不能让"通知"这个副作用无限占用请求线程
        NoticeResult noticeResult = NoticeFutureAwaiter.await(result,
                "名片交换申请 shId=" + shId + ", userId=" + userId + ", targetId=" + targetId);

        exchangeExist = new XhyBizCardExchange();
        exchangeExist.setShId(shId);
        exchangeExist.setUserId(userId);
        exchangeExist.setTargetId(targetId);
        exchangeExist.setCreateTime(new Date());
        exchangeExist.setUpdateTime(new Date());
        exchangeExist.setMessageId(noticeResult == null ? null : noticeResult.getMessageId());

        cardExchangeMapper.insertSelective(exchangeExist);
    }

    private XhyBizCardExchange getExchangeExist(Integer shId, Long userId, Long targetId) {
        ZPExample example = new ZPExample(XhyBizCardExchange.class);
        example.or().andEqualTo("userId", userId).andEqualTo("shId", shId)
                .andEqualTo("deleted", 0).andEqualTo("targetId", targetId);
        return cardExchangeMapper.selectByExampleLimitOne(example);
    }

    @Override
    public void exchangeAudit(Long userId, Long messageId, Integer auditStatus) throws ExecutionException, InterruptedException {
        XhyBizCardExchange cardExchange = getExchangeByMessageIdAndTargetId(messageId, userId);
        if (cardExchange == null) {
            throw new ValidateException("未找到名片交换记录！");
        }
        cardExchange.setUpdateTime(new Date());
        if (auditStatus != 1) {
            cardExchange.setAuditStatus(-1);
        } else {
            cardExchange.setAuditStatus(1);
            XhyUser user = userService.getById(cardExchange.getTargetId());
            if (user == null) {
                throw new ValidateException("用户不存在！");
            }

            VarReplaceBo varReplaceBo = VarReplaceBo.builder()
                    .username(user.getUsername())
                    .build();
            CompletableFuture<NoticeResult> result = subscribeTemplateService.push(cardExchange.getShId(),
                    cardExchange.getUserId(), null, SystemMessageTypeEnum.BIZ_CARD_EXCHANGE_REPLY, varReplaceBo, null);
            // 同样有界等待：拿到就回写 replyMessageId（消息入口反查用），超时为 null 并已打 WARN
            NoticeResult replyResult = NoticeFutureAwaiter.await(result,
                    "名片交换答复 shId=" + cardExchange.getShId() + ", userId=" + cardExchange.getUserId()
                            + ", targetId=" + cardExchange.getTargetId());
            cardExchange.setReplyMessageId(replyResult == null ? null : replyResult.getMessageId());
            addBizCardHolder(cardExchange);
        }

        cardExchangeMapper.updateByPrimaryKeySelective(cardExchange);
    }

    @Override
    public BizCardExchangeInfo applyExchangeInfo(Long userId, Long messageId, Integer messageType) {
        XhyBizCardExchange cardExchange;
        if (messageType.equals(SystemMessageTypeEnum.BIZ_CARD_EXCHANGE_APPLY.getType())) {
            cardExchange = getExchangeByMessageIdAndTargetId(messageId, userId);
            if (cardExchange == null) {
                throw new ValidateException("未找到名片交换记录！");
            }
        } else if (messageType.equals(SystemMessageTypeEnum.BIZ_CARD_EXCHANGE_REPLY.getType())) {
            cardExchange = getExchangeByReplyMessageIdAndUserId(messageId, userId);
            if (cardExchange == null) {
                throw new ValidateException("未找到名片交换记录！");
            }
        } else {
            throw new ValidateException("参数错误！");
        }

        BizCardExchangeInfo exchangeInfo = new BizCardExchangeInfo();
        exchangeInfo.setApplyUserId(cardExchange.getUserId());
        exchangeInfo.setTargetUserId(cardExchange.getTargetId());
        XhyUser applyUser = userService.getById(cardExchange.getUserId());
        XhyUser targetUser = userService.getById(cardExchange.getTargetId());
        exchangeInfo.setApplyUsername(applyUser.getUsername());
        exchangeInfo.setApplyTime(cardExchange.getCreateTime());
        exchangeInfo.setAuditStatus(cardExchange.getAuditStatus());
        exchangeInfo.setTargetUsername(targetUser.getUsername());

        return exchangeInfo;
    }

    @Override
    public XhyBizCardHolder getCardHolderByUserIdAndTargetId(Long userId, Long targetId) {
        ZPExample example = new ZPExample(XhyBizCardHolder.class);
        example.or().andEqualTo("userId", userId).andEqualTo("targetId", targetId)
                .andEqualTo("deleted", 0);
        return bizCardHolderMapper.selectByExampleLimitOne(example);
    }

    private XhyBizCardExchange getExchangeByReplyMessageIdAndUserId(Long messageId, Long userId) {
        ZPExample example = new ZPExample(XhyBizCardExchange.class);
        example.or().andEqualTo("replyMessageId", messageId).andEqualTo("userId", userId)
                .andEqualTo("deleted", 0);
        return cardExchangeMapper.selectByExampleLimitOne(example);
    }

    private void addBizCardHolder(XhyBizCardExchange cardExchange) {
        //双方都能查看对方的名片，此处需要记录两条
        XhyBizCardHolder cardHolder = new XhyBizCardHolder();
        BeanUtils.copyProperties(cardExchange, cardHolder);
        cardHolder.setId(null);
        bizCardHolderMapper.insertSelective(cardHolder);

        cardHolder = new XhyBizCardHolder();
        BeanUtils.copyProperties(cardExchange, cardHolder);
        cardHolder.setId(null);
        cardHolder.setUserId(cardExchange.getTargetId());
        cardHolder.setTargetId(cardExchange.getUserId());
        bizCardHolderMapper.insertSelective(cardHolder);
    }

    private XhyBizCardExchange getExchangeByMessageIdAndTargetId(Long messageId, Long userId) {
        ZPExample example = new ZPExample(XhyBizCardExchange.class);
        example.or().andEqualTo("messageId", messageId).andEqualTo("targetId", userId)
                .andEqualTo("deleted", 0);
        return cardExchangeMapper.selectByExampleLimitOne(example);
    }

}
