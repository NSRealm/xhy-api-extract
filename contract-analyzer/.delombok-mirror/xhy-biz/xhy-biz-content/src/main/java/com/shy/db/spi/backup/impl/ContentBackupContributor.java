package com.shy.db.spi.backup.impl;

import cn.hutool.core.date.DateUtil;
import com.shy.common.client.InfoClient;
import com.shy.common.client.InfoExportClient;
import com.shy.common.dto.export.ArticleExportDto;
import com.shy.common.dto.export.DataBackUpDto;
import com.shy.common.vo.DataBackUpNumRespVo;
import com.shy.db.spi.backup.DataBackupContributorSpi;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;
import java.util.Date;

/**
 * 内容域全量备份贡献：新闻动态（经 info-service Feign）+ 文章数据量统计。
 * 全量备份 SPI-ize 后由内容域提供本域导出，kernel 编排器统一分发与打包。
 */
@Component
public class ContentBackupContributor implements DataBackupContributorSpi {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ContentBackupContributor.class);
    /**
     * 单批篇数。每批一次 Feign，按每篇一两百毫秒估算，500 篇大约 1 分钟，留在 120 秒读超时内
     */
    private static final int ARTICLE_EXPORT_BATCH_SIZE = 500;
    @Resource
    private InfoExportClient infoExportClient;
    @Resource
    private InfoClient infoClient;

    @Override
    public void export(DataBackUpDto backUpDto, Long taskId, String tempKey, Long adminId) {
        if (!Boolean.TRUE.equals(backUpDto.getIsExportArticle())) {
            return;
        }
        log.info("【全量数据备份】开始导出新闻动态, taskId:{}", taskId);
        ArticleExportDto exportDto = new ArticleExportDto();
        exportDto.setShId(backUpDto.getShId());
        exportDto.setStartTime(backUpDto.getStartTime());
        exportDto.setEndTime(backUpDto.getEndTime());
        String saveKey = tempKey + "新闻动态/";
        Integer total = infoClient.countByPublishTime(backUpDto.getShId(), formatTime(backUpDto.getStartTime()), formatTime(backUpDto.getEndTime()));
        if (total == null || total <= 0) {
            log.info("【全量数据备份】新闻动态无数据, taskId:{}", taskId);
            return;
        }
        infoExportClient.exportArticleList(exportDto, saveKey);
        for (int offset = 0; offset < total; offset += ARTICLE_EXPORT_BATCH_SIZE) {
            exportDto.setOffset(offset);
            exportDto.setLimit(ARTICLE_EXPORT_BATCH_SIZE);
            log.info("【全量数据备份】导出新闻动态正文, taskId:{}, offset:{}, total:{}", taskId, offset, total);
            infoExportClient.exportArticlesWithNoZip(exportDto, saveKey);
        }
        log.info("【全量数据备份】导出新闻动态结束, taskId:{}, total:{}", taskId, total);
    }

    @Override
    public void count(DataBackUpDto reqVo, DataBackUpNumRespVo sink) {
        //新闻动态
        sink.setExportArticleNum(infoClient.countByPublishTime(reqVo.getShId(), formatTime(reqVo.getStartTime()), formatTime(reqVo.getEndTime())));
    }

    private String formatTime(Date time) {
        return time == null ? null : DateUtil.formatDateTime(time);
    }
}
