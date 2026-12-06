package com.shy.db.abstracts.notice.handler;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.db.abstracts.notice.annotation.NoticeHandler;
import com.shy.db.abstracts.notice.enums.NoticeEnum;
import com.shy.db.entity.TkChamber;
import com.shy.db.enums.ReceiptMessageParamEnum;
import com.shy.db.service.ChamberService;
import com.shy.db.service.MeetingSeatService;
import com.shy.db.service.ReceiptMessageService;
import com.shy.db.vo.ReceiptSendUserVO;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

@Component
@NoticeHandler(type = NoticeEnum.MEETING_SEAT)
public class MeetingSeatNoticeHandler extends AbstractNoticeHandler {

    @Resource
    private MeetingSeatService meetingSeatService;
    @Resource
    private ChamberService chamberService;
    @Resource
    private ReceiptMessageService receiptMessageService;

    /**
     * @param subjectId 为activityId
     */
    @Override
    public List<ReceiptSendUserVO> getUsersToNotice(Integer shId, Long subjectId) {
        return meetingSeatService.getUsersToNotice(subjectId.intValue(), shId);
    }

    @Override
    public void sendUsersNotice(Integer shId, Long subjectId, Long messageId, Integer sendType) {
        List<Long> userIds = meetingSeatService.getUserIdsToNotice(subjectId.intValue(), shId);
        if (userIds.isEmpty()) {
            throw new ValidateException("未找到可通知的对象！");
        }
        TkChamber chamber = chamberService.findById(shId);
        if (sendType != 3 && userIds.size() > chamber.getSmsNumber()) {
            throw new ValidateException("短信余额不足，无法发送！请先前往充值！");
        }
        receiptMessageService.send(messageId, userIds, sendType, subjectId, ReceiptMessageParamEnum.MEETING_SEAT, shId);
    }
}
