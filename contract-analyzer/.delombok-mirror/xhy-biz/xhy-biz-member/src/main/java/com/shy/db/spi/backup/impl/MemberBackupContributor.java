package com.shy.db.spi.backup.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.dto.export.CompanyExportDto;
import com.shy.common.dto.export.DataBackUpDto;
import com.shy.common.vo.DataBackUpNumRespVo;
import com.shy.db.bo.UserSearchBo;
import com.shy.db.service.MemberService;
import com.shy.db.service.MemberUserService;
import com.shy.db.service.MembershipPaymentService;
import com.shy.db.service.UserApplyService;
import com.shy.db.service.UserApplyExportService;
import com.shy.db.spi.backup.DataBackupContributorSpi;
import com.shy.db.support.BackupCosSupport;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;

/**
 * 会员域全量备份贡献：会员列表/入会申请/用户列表/单位列表/会费缴纳 + 会员数据量统计。
 * 全量备份 SPI-ize 后由会员域提供本域导出，kernel 编排器统一分发与打包。
 */
@Component
public class MemberBackupContributor implements DataBackupContributorSpi {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MemberBackupContributor.class);
    @Resource
    private MemberService memberService;
    @Resource
    private UserApplyService userApplyService;
    // 导出直调导出服务（不再经 UserApplyService 的转发门面，#4049 环6）
    @Resource
    private UserApplyExportService userApplyExportService;
    @Resource
    private MemberUserService memberUserService;
    @Resource
    private MembershipPaymentService membershipPaymentService;
    @Resource
    private BackupCosSupport backupCosSupport;

    @Override
    public void export(DataBackUpDto backUpDto, Long taskId, String tempKey, Long adminId) {
        //会员列表
        if (Boolean.TRUE.equals(backUpDto.getIsExportMember())) {
            log.info("【全量数据备份】开始导出会员列表, taskId:{}", taskId);
            memberService.exportAllMemberInfo(backUpDto.getShId(), backUpDto.getStartTime(), backUpDto.getEndTime(), taskId, tempKey + "会员列表/", adminId);
            log.info("【全量数据备份】导出会员列表结束, taskId:{}", taskId);
        }
        //入会申请
        if (Boolean.TRUE.equals(backUpDto.getIsExportApplyUser())) {
            log.info("【全量数据备份】开始导出入会申请, taskId:{}", taskId);
            userApplyExportService.export(backUpDto.getShId(), tempKey + "入会申请/");
            log.info("【全量数据备份】导出入会申请结束, taskId:{}", taskId);
        }
        //用户列表
        if (Boolean.TRUE.equals(backUpDto.getIsExportUser())) {
            log.info("【全量数据备份】开始导出用户列表, taskId:{}", taskId);
            exportUser(backUpDto, taskId, tempKey);
            log.info("【全量数据备份】导出用户列表结束, taskId:{}", taskId);
        }
        //单位列表
        if (Boolean.TRUE.equals(backUpDto.getIsExportCompany())) {
            log.info("【全量数据备份】开始导出单位列表, taskId:{}", taskId);
            exportCompany(backUpDto, tempKey);
            log.info("【全量数据备份】导出单位列表结束, taskId:{}", taskId);
        }
        //会费缴纳
        if (Boolean.TRUE.equals(backUpDto.getIsExportMemberShip())) {
            log.info("【全量数据备份】开始导出会费缴纳, taskId:{}", taskId);
            exportMemberShip(backUpDto, adminId, tempKey);
            log.info("【全量数据备份】导出会费缴纳结束, taskId:{}", taskId);
        }
    }

    @Override
    public void count(DataBackUpDto reqVo, DataBackUpNumRespVo sink) {
        //会员列表
        sink.setExportMemberNum(memberService.countMembersByCondition(reqVo.getShId(), reqVo.getStartTime(), reqVo.getEndTime()));
    }

    /**
     * 导出用户列表
     */
    private void exportUser(DataBackUpDto backUpDto, Long taskId, String tempKey) {
        try {
            UserSearchBo userSearchBo = new UserSearchBo();
            userSearchBo.setShId(backUpDto.getShId());
            userSearchBo.setNeedPage(false);
            userSearchBo.setNeedAttachments(false);
            backupCosSupport.copyExportUrlToTemp(memberUserService.exportPersonList(userSearchBo, taskId), tempKey + "用户列表/人员信息.xlsx", "用户列表");
        } catch (ValidateException e) {
            log.info("【全量数据备份】用户列表无数据，跳过: {}", e.getMessage());
        }
    }

    /**
     * 导出单位列表
     */
    private void exportCompany(DataBackUpDto backUpDto, String tempKey) {
        try {
            CompanyExportDto companyExportDto = new CompanyExportDto();
            companyExportDto.setShId(backUpDto.getShId());
            companyExportDto.setNeedPage(false);
            backupCosSupport.copyExportUrlToTemp(memberUserService.exportCompanyList(companyExportDto), tempKey + "单位列表/单位列表.xlsx", "单位列表");
        } catch (ValidateException e) {
            log.info("【全量数据备份】单位列表无数据，跳过: {}", e.getMessage());
        }
    }

    /**
     * 导出会费缴纳
     */
    private void exportMemberShip(DataBackUpDto backUpDto, Long adminId, String tempKey) {
        try {
            // dateType=1：按缴费日期；sort=timeDesc：按缴费时间倒序
            backupCosSupport.copyExportUrlToTemp(membershipPaymentService.exportRecordList(backUpDto.getShId(), null, null, null, backUpDto.getStartTime(), backUpDto.getEndTime(), "timeDesc", 1, null, null, adminId, null), tempKey + "会费缴纳/会员缴费信息.xlsx", "会费缴纳");
        } catch (ValidateException e) {
            log.info("【全量数据备份】会费缴纳无数据，跳过: {}", e.getMessage());
        }
    }
}
