package com.shy.db.abstracts.notice.handler;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.db.abstracts.notice.annotation.NoticeHandler;
import com.shy.db.abstracts.notice.enums.NoticeEnum;
import com.shy.db.entity.TkChamber;
import com.shy.db.entity.ZpActivityResource;
import com.shy.db.enums.ReceiptMessageParamEnum;
import com.shy.db.service.ActivityResourceService;
import com.shy.db.service.ChamberService;
import com.shy.db.service.ReceiptMessageService;
import com.shy.db.service.SignUpUserService;
import com.shy.db.vo.ReceiptSendUserVO;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

@Component
@NoticeHandler(type = NoticeEnum.ACTIVITY_RESOURCE)
public class ActivityResourceNoticeHandler extends AbstractNoticeHandler {

    @Resource
    private SignUpUserService signUpUserService;
    @Resource
    private ActivityResourceService activityResourceService;
    @Resource
    private ChamberService chamberService;
    @Resource
    private ReceiptMessageService receiptMessageService;

    /**
     * @param subjectId 为resourceId
     */
    @Override
    public List<ReceiptSendUserVO> getUsersToNotice(Integer shId, Long subjectId) {
        ZpActivityResource resource = activityResourceService.getResourceById(subjectId.intValue());
        return signUpUserService.getResourceUsersToNotice(shId, subjectId.intValue(), resource.getActivityId());
    }

    @Override
    public void sendUsersNotice(Integer shId, Long subjectId, Long messageId, Integer sendType) {
        ZpActivityResource resource = activityResourceService.getResourceById(subjectId.intValue());
        List<Long> userIds = signUpUserService.getUserIdsByResourceId(shId, resource.getActivityId(), resource.getId());
        if (userIds.isEmpty()) {
            throw new ValidateException("未找到可通知的对象！");
        }
        TkChamber chamber = chamberService.findById(shId);
        if (sendType != 3 && userIds.size() > chamber.getSmsNumber()) {
            throw new ValidateException("短信余额不足，无法发送！请先前往充值！");
        }
        receiptMessageService.send(messageId, userIds, sendType, subjectId, ReceiptMessageParamEnum.ACTIVITY_RESOURCE, shId);
    }

}
