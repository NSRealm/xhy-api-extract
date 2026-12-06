package com.shy.db.service.impl;

import com.shy.common.enums.SystemMessageTypeEnum;
import com.shy.db.entity.XhyAdmin;
import com.shy.db.entity.ZpChamberAudit;
import com.shy.db.notice.VarReplaceBo;
import com.shy.db.service.AdminService;
import com.shy.db.service.SettleNotificationService;
import com.shy.db.service.SubscribeTemplateService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 入驻审核通知服务实现
 */
@Service
public class SettleNotificationServiceImpl implements SettleNotificationService {

    @Autowired
    private AdminService adminService;
    @Autowired
    private SubscribeTemplateService subscribeTemplateService;

    @Async
    @Override
    public void sendSettleToAdmin(ZpChamberAudit audit) {
        List<XhyAdmin> adminList = adminService.getAdminList(audit.getShId(), 1);
        List<XhyAdmin> admins = adminList.stream().filter(e -> e.getReceiveSms() == 1 || e.getReceiveSms() == 3)
                .filter(e -> StringUtils.isNotBlank(e.getMobile())).collect(Collectors.toList());
        VarReplaceBo replaceBo = VarReplaceBo.builder()
                .username(audit.getChamberName())
                .build();
        for (XhyAdmin admin : admins) {
            subscribeTemplateService.push(audit.getShId(), admin.getUserId(), audit.getId(), SystemMessageTypeEnum.SETTLE_AUDIT, replaceBo, null);
        }
    }

    @Async
    @Override
    public void sendSettleResultToUser(Long userId, ZpChamberAudit audit) {
        subscribeTemplateService.push(audit.getShId(), userId, null,
                audit.getAudit() == 1 ? SystemMessageTypeEnum.SETTLE_SUCCESS : SystemMessageTypeEnum.SETTLE_FAIL, null, null);
    }
}
