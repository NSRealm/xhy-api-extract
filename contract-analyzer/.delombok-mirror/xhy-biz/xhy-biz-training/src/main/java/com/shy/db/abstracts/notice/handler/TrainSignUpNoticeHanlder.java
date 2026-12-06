package com.shy.db.abstracts.notice.handler;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.db.abstracts.notice.annotation.NoticeHandler;
import com.shy.db.abstracts.notice.enums.NoticeEnum;
import com.shy.db.entity.TkChamber;
import com.shy.db.entity.XhySignUpInfo;
import com.shy.db.enums.ReceiptMessageParamEnum;
import com.shy.db.service.ChamberService;
import com.shy.db.service.ReceiptMessageService;
import com.shy.db.service.SignUpInfoService;
import com.shy.db.service.SignUpUserService;
import com.shy.db.service.TrainingSignUserService;
import com.shy.db.vo.ReceiptSendUserVO;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Component
@NoticeHandler(type = NoticeEnum.TRAIN_USER)
public class TrainSignUpNoticeHanlder extends AbstractNoticeHandler {

    @Resource
    private SignUpInfoService signUpInfoService;
    @Resource
    private SignUpUserService signUpUserService;
    @Resource
    private TrainingSignUserService trainingSignUserService;
    @Resource
    private ChamberService chamberService;
    @Resource
    private ReceiptMessageService receiptMessageService;

    /**
     * @param subjectId
     */
    @Override
    public List<ReceiptSendUserVO> getUsersToNotice(Integer shId, Long subjectId) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, subjectId);
        return trainingSignUserService.getTrainingUsersToNotice(shId, signUpInfo.getId());
    }

    @Override
    public void sendUsersNotice(Integer shId, Long subjectId, Long messageId, Integer sendType) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, subjectId);
        List<Long> userIds = new ArrayList<>(signUpUserService.getRegisteredUserIds(shId, signUpInfo.getId()).keySet());
        if (userIds.isEmpty()) {
            throw new ValidateException("未找到可通知的对象！");
        }
        TkChamber chamber = chamberService.findById(shId);
        if (sendType != 3 && userIds.size() > chamber.getSmsNumber()) {
            throw new ValidateException("短信余额不足，无法发送！请先前往充值！");
        }
        receiptMessageService.send(messageId, userIds, sendType,
                subjectId, ReceiptMessageParamEnum.ACTIVITY_RESOURCE, shId);
    }

}
