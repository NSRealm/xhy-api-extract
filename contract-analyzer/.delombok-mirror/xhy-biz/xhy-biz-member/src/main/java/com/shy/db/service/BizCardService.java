package com.shy.db.service;

import com.shy.db.entity.XhyBizCardHolder;
import com.shy.db.vo.BizCardExchangeInfo;

import java.util.concurrent.ExecutionException;

/**
 * @author lxl
 * @Description 名片
 * @createTime 2023年12月13日 09:37:00
 */
public interface BizCardService {

    void exchangeApply(Long userId, Long targetId, Integer shId) throws ExecutionException, InterruptedException;

    void exchangeAudit(Long userId, Long messageId, Integer auditStatus) throws ExecutionException, InterruptedException;

    BizCardExchangeInfo applyExchangeInfo(Long userId, Long messageId, Integer messageType);

    XhyBizCardHolder getCardHolderByUserIdAndTargetId(Long userId, Long targetId);
}
