package com.info.service;

import com.info.entity.bo.XhyArticlePublishRecordBo;
import com.info.entity.common.XhyPage;

import java.util.Date;

public interface ArticlePublishRecordService {

    void addOrUpdatePublishRecord(XhyArticlePublishRecordBo record);

    XhyPage<XhyArticlePublishRecordBo> getList(Integer shId, Integer page, Integer size, Integer year, Integer month, String title, Date startTime, Date endTime);

    String export(Integer shId, Integer page, Integer size, Integer year, Integer month, String title, Date startTime, Date endTime);
}
