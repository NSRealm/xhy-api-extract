package com.shy.admin.task;

import com.shy.db.service.ChamberService;
import com.shy.db.service.QyWxBotMessageService;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;

@Component
public class QyWxMessageTask {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(QyWxMessageTask.class);
    @Resource
    private QyWxBotMessageService qyWxBotMessageService;
    @Resource
    private ChamberService chamberService;
//    @Scheduled(cron = "${shy.qyWxBotMessage.taskTime:0 0 9 * * ?}")
//    public void sendPreWarn() {
//        log.info("===================进入产品预警检测任务=================");
//        // 并发处理
//        if (!CommonUtil.isAppOne()) {
//            return;
//        }
//        try {
//            log.info("产品预警检测任务开启...");
//            // 获取 产品到期预警 || 网站ssl证书预警 || 短信余额不足 的目标协会预警信息
//            List<String> messages = chamberService.getWarnMessages();
//            // 发送 目标协会的预警信息
//            for (String eachMessage : messages) {
//                log.debug("发送消息: {}", eachMessage);
//                // 企业微信机器人webhook 一分钟只能发送20条消息 消息过多需要将合并参数 mergeCount 调大
//                qyWxBotMessageService.sendMarkdown(eachMessage);
//            }
//            log.info("产品预警检测任务完成!");
//        } catch (Exception e) {
//            log.error("产品预警检测任务异常，{}", CommonUtil.getStackTraceString(e));
//        }
//    }
}
