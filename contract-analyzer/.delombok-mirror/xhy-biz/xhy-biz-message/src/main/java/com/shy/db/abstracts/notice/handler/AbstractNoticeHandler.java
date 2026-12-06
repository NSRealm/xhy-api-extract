package com.shy.db.abstracts.notice.handler;

import com.shy.db.vo.ReceiptSendUserVO;

import java.util.List;

public abstract class AbstractNoticeHandler {

    public abstract List<ReceiptSendUserVO> getUsersToNotice(Integer shId, Long subjectId);

    public abstract void sendUsersNotice(Integer shId, Long subjectId, Long messageId, Integer sendType);

}
