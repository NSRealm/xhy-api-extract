package com.shy.db.service.impl;

import com.shy.common.enums.SmsTemplateEnum;
import com.shy.common.enums.SystemMessageTypeEnum;
import com.shy.db.dao.TkChamberBranchMapper;
import com.shy.db.dao.TkChamberMapper;
import com.shy.db.entity.*;
import com.shy.db.notice.VarReplaceBo;
import com.shy.db.service.*;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MemberApplyNotifyServiceImpl implements MemberApplyNotifyService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private CompanyService companyService;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private SubscribeTemplateService subscribeTemplateService;
    @Autowired
    private JobService jobService;
    @Autowired
    private TkChamberMapper chamberMapper;
    @Autowired
    private TkChamberBranchMapper branchMapper;
    @Autowired
    private AdminService adminService;

    @Override
    public void sendApplyAuditToUser(XhyMemberApply apply, Integer type, String reason) {
        boolean pass = !type.equals(SmsTemplateEnum.JOIN_REFUSE.getType());

        if (!pass) {
            Long userId = apply.getOpUser();
            if (userId == null && apply.getSubjectId() != null) {
                userId = apply.getSubjectId();
                if (apply.getMemberType() == 2) {
                    XhyCompany company = companyService.findById(apply.getSubjectId(), false);
                    userId = company.getAdminId();
                }
            }
            if (userId == null) {
                logger.error("===========发送入会审核拒绝短信失败，applyId：{}", apply.getId());
                return;
            }
            notice(apply.getShId(), SystemMessageTypeEnum.CHAMBER_APPLY_FAIL, reason, userId, null);
            return;
        }
        if (type.equals(SmsTemplateEnum.MEMBER_APPLY_PAY.getType()) && apply.getOpUser() > 0) {
            notice(apply.getShId(), SystemMessageTypeEnum.CHAMBER_APPLY_SUCCESS_PAY,
                    reason, apply.getOpUser(), apply.getId());
            return;
        }
        List<XhyUser> userList = memberUserService.getByMemberIdAndUserType(apply.getMemberId(), null);
        for (XhyUser user : userList) {
            notice(apply.getShId(), SystemMessageTypeEnum.CHAMBER_APPLY_SUCCESS_NOTICE_PAY,
                    reason, user.getId(), null);
        }
    }

    @Override
    @Async
    public void sendApplySmsToAdmin(Integer shId, String applySubject, Integer applyJob, Integer branchId) {
        TkChamber chamber = chamberMapper.selectByPrimaryKey(shId);
        TKJob job = jobService.findById(applyJob);
        String branchName = "";
        if (branchId != 0) {
            TkChamberBranch branch = branchMapper.selectByPrimaryKey(branchId);
            if (branch != null) {
                branchName = chamber.getName() + "-" + branch.getBranchName();
            }
        }
        List<Long> adminUserIds = adminService.getAdminMobile(shId, 1, branchId).stream()
                .map(XhyAdmin::getUserId)
                .collect(Collectors.toList());
        if (adminUserIds.isEmpty()) {
            return;
        }
        VarReplaceBo varReplaceBo = VarReplaceBo.builder().username(applySubject)
                .jobName(job == null ? "会员" : branchName + job.getJobName())
                .build();
        for (Long userId : adminUserIds) {
            subscribeTemplateService.push(shId, userId, null, SystemMessageTypeEnum.JOIN_NOTIFY, varReplaceBo, null);
        }
    }

    private void notice(Integer shId, SystemMessageTypeEnum systemMessageTypeEnum, String reason,
                        Long userId, Long linkId) {
        String resolvedReason = reason;
        if (systemMessageTypeEnum == SystemMessageTypeEnum.CHAMBER_APPLY_FAIL) {
            resolvedReason = StringUtils.defaultIfBlank(reason, "（审核方未填写原因）");
        }
        VarReplaceBo varReplaceBo = VarReplaceBo.builder()
                .reason(resolvedReason).build();
        subscribeTemplateService.push(shId, userId, linkId, systemMessageTypeEnum, varReplaceBo, null);
    }
}
