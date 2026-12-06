package com.shy.admin.task;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.shy.common.enums.Constants;
import com.shy.common.util.CommonUtil;
import com.shy.db.dao.ZpCdnDomainMapper;
import com.shy.db.entity.ZpCdnDomain;
import com.shy.db.service.CdnFlowStatService;
import com.tencentcloudapi.cdn.v20180606.models.ListTopDataResponse;
import com.tencentcloudapi.common.exception.TencentCloudSDKException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;
import java.util.List;

@Component
public class FlowStatisTask {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(FlowStatisTask.class);
    @Autowired
    private CdnFlowStatService cdnFlowStatService;

    /**
     * 保存商会使用的流量信息
     */
    @Scheduled(cron = "${shy.usedFlow.taskTime}")
    public void shUsedFlowInfoTask() throws TencentCloudSDKException {
        log.info("===================进入保存流量定时任务=================");
        if (!CommonUtil.isAppOne() || !Constants.isProd()) {
            return;
        }
        log.info("===================开始保存流量定时任务=================");
        //统计时间
        DateTime statTime = DateUtil.offsetDay(new Date(), -1);
        cdnFlowStatService.saveCdnFlowInfo(statTime);
        log.info("cdn流量使用情况同步结束");
    }
}
