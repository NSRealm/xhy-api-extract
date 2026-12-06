package com.info.task;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import com.info.entity.bo.XhyWxMpNewsSyncBo;
import com.info.service.WxMaterialService;
import com.info.service.WxMpNewsService;
import com.shy.common.enums.Constants;
import com.shy.common.util.CommonUtil;
import io.netty.util.HashedWheelTimer;
import io.netty.util.Timeout;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class SendMessageTask {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SendMessageTask.class);
    @Resource
    private WxMpNewsService wxMpNewsService;
    @Resource
    private WxMaterialService wxMaterialService;

    /**
     * 定时发送公众号新闻，隔5分钟执行一次
     */
    @Scheduled(fixedDelay = 60000 * 5)
    public void sendMpMessage() {
        log.info("===================进入定时发送公众号新闻=================");
        //保证一台运行
        if (!CommonUtil.isAppOne()) {
            return;
        }
        try {
            log.info("===================开启定时发送公众号新闻=================");
            Date now = DateUtil.beginOfMinute(new Date());
            DateTime endTime = DateUtil.offsetSecond(now, 4 * 60 + 59);
            log.info("==============定时发送查询时区间：{}-{}", DateUtil.format(now, Constants.STANDARD_DATE_FORMAT), endTime);
            //获取定时任务配置信息
            List<XhyWxMpNewsSyncBo> syncList = wxMpNewsService.getFixedMpNewsSyncRecords(now, endTime);
            if (syncList.isEmpty()) {
                return;
            }
            HashedWheelTimer timer = new HashedWheelTimer(500, TimeUnit.MILLISECONDS);
            CountDownLatch countDownLatch = new CountDownLatch(syncList.size());
            // 记录本轮最大延时时长：下面的有界等待按它封顶（本方法选出的推送都落在 ~5 分钟窗口内）
            AtomicLong maxDelaySeconds = new AtomicLong();
            syncList.forEach(e -> {
                long delay = DateUtil.between(new Date(), DateUtil.beginOfMinute(e.getSendTime()), DateUnit.SECOND);
                maxDelaySeconds.accumulateAndGet(delay, Math::max);
                log.info("==============定时发送公众号新闻syncId：{},提醒延时时长：{}s", e.getId(), delay);
                timer.newTimeout((timeout -> {
                    XhyWxMpNewsSyncBo cur = wxMpNewsService.getSyncRecordById(e.getId());
                    if (cur.getResult() == -2) {
                        log.info("==============执行公众号新闻推送延时任务，syncId：{}", e.getId());
                        wxMaterialService.sendWxMpNews(e.getShId(), e.getAppId(), e.getArticleInfoList(), e.getOpenId(), e.getArticleType(), e.getSyncType(), e.getSaveMt(), e.getThumbImg(), e.getId(), e.getPicCrop11(), e.getPicCrop73());
                    }
                    countDownLatch.countDown();
                }), delay, TimeUnit.SECONDS);
            });
            // 等待延时任务执行完毕（有界等待：按本轮最大延时 + 60 秒封顶，避免某个推送卡死把定时任务线程占死）
            long waitSeconds = maxDelaySeconds.get() + 60;
            if (!countDownLatch.await(waitSeconds, TimeUnit.SECONDS)) {
                log.warn("=============定时发送公众号新闻等待超时（{}s），未完成任务将由 timer.stop() 取消", waitSeconds);
            }
            //停止时间片，释放资源
            Set<Timeout> timeoutSet = timer.stop();
            log.info("=============定时发送公众号新闻，未执行任务数量：{}", timeoutSet.size());
        } catch (Exception e) {
            log.error("定时发送公众号新闻:{}", CommonUtil.getStackTraceString(e));
        }
    }
}
