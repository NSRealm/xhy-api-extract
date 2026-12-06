package com.shy.admin.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import java.io.Serializable;

/**
 * 定时任务配置类
 * @author ：ZhaoYuhao
 * @date   ：2025/12/30 16:20
 */
@Configuration
@RefreshScope
public class TaskConfig implements Serializable {
    @Autowired
    private Environment environment;
    /**
     * cron表达式 全量数据备份任务执行周期
     */
    @Value("${shy.task.allDataBackup.taskTime}")
    private String allDataBackupTaskTime;
    /**
     * 全量数据备份任务 每个服务每次批量处理多少个任务
     */
    @Value("${shy.task.allDataBackup.batchNum}")
    private Integer allDataBackupBatchNum;
    /**
     * cron表达式 会员证字段同步并重生图片任务执行周期
     */
    @Value("${shy.task.updateMemberCert.taskTime}")
    private String updateMemberCertTaskTime;
    /**
     * cron表达式 会员信息表批量导出任务执行周期（默认凌晨 2:30；Nacos 覆盖时不重启生效）
     */
    @Value("${shy.task.memberProfileBatchExport.taskTime:0 30 2 * * ?}")
    private String memberProfileBatchExportTaskTime;
    /**
     * cron表达式 导出任务卡死回收（默认每小时一次；兜发布/重启、COS 打包回调丢失）
     */
    @Value("${shy.task.memberProfileBatchExport.recoverTime:0 5 * * * ?}")
    private String memberProfileBatchExportRecoverTime;
    /**
     * 会员信息表批量导出任务 每个服务每次批量领取多少个任务
     */
    @Value("${shy.task.memberProfileBatchExport.batchNum:5}")
    private Integer memberProfileBatchExportBatchNum;

    public Environment getEnvironment() {
        return this.environment;
    }

    /**
     * cron表达式 全量数据备份任务执行周期
     */
    public String getAllDataBackupTaskTime() {
        return this.allDataBackupTaskTime;
    }

    /**
     * 全量数据备份任务 每个服务每次批量处理多少个任务
     */
    public Integer getAllDataBackupBatchNum() {
        return this.allDataBackupBatchNum;
    }

    /**
     * cron表达式 会员证字段同步并重生图片任务执行周期
     */
    public String getUpdateMemberCertTaskTime() {
        return this.updateMemberCertTaskTime;
    }

    /**
     * cron表达式 会员信息表批量导出任务执行周期（默认凌晨 2:30；Nacos 覆盖时不重启生效）
     */
    public String getMemberProfileBatchExportTaskTime() {
        return this.memberProfileBatchExportTaskTime;
    }

    /**
     * cron表达式 导出任务卡死回收（默认每小时一次；兜发布/重启、COS 打包回调丢失）
     */
    public String getMemberProfileBatchExportRecoverTime() {
        return this.memberProfileBatchExportRecoverTime;
    }

    /**
     * 会员信息表批量导出任务 每个服务每次批量领取多少个任务
     */
    public Integer getMemberProfileBatchExportBatchNum() {
        return this.memberProfileBatchExportBatchNum;
    }
}
