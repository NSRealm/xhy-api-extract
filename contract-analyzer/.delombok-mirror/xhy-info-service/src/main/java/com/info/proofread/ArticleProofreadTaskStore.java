package com.info.proofread;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.info.entity.dto.ArticleProofreadTaskQuery;
import com.info.entity.po.XhyArticleProofreadTask;
import com.info.entity.vo.ArticleProofreadTaskRow;
import com.info.mapper.XhyArticleProofreadTaskMapper;
import com.shy.common.util.SequenceUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

@Service
public class ArticleProofreadTaskStore {

    private static final int[] POLL_WAIT_MINUTES = {2, 5, 10, 30, 60};

    @Resource
    private XhyArticleProofreadTaskMapper taskMapper;

    public XhyArticleProofreadTask create(Integer shId, Integer articleId, int triggerType, Long operatorId,
                                          String operatorName) {
        XhyArticleProofreadTask task = new XhyArticleProofreadTask();
        task.setId(SequenceUtils.getLongSequence());
        task.setShId(shId);
        task.setArticleId(articleId);
        task.setTriggerType(triggerType);
        task.setVendor(ArticleProofreadTexts.VENDOR);
        task.setStatus(0);
        task.setPollCount(0);
        task.setItemCount(0);
        task.setNextPollTime(DateUtil.offsetMinute(new Date(), 1));
        task.setOperatorId(operatorId);
        task.setOperatorName(operatorName);
        task.setDeleted(false);
        taskMapper.insert(task);
        return task;
    }

    public boolean markProcessing(Long taskId, String jobId) {
        LambdaUpdateWrapper<XhyArticleProofreadTask> wrapper = new LambdaUpdateWrapper<>();
        wrapper.set(XhyArticleProofreadTask::getStatus, 1)
                .set(XhyArticleProofreadTask::getVendorJobId, jobId)
                .set(XhyArticleProofreadTask::getPollCount, 0)
                .set(XhyArticleProofreadTask::getNextPollTime, DateUtil.offsetMinute(new Date(), 1))
                .eq(XhyArticleProofreadTask::getId, taskId)
                .eq(XhyArticleProofreadTask::getStatus, 0);
        return taskMapper.update(null, wrapper) == 1;
    }

    public boolean finish(Long taskId, String jobId, String resultJson, int itemCount, Integer charCount) {
        LambdaUpdateWrapper<XhyArticleProofreadTask> wrapper = new LambdaUpdateWrapper<>();
        wrapper.set(XhyArticleProofreadTask::getStatus, 2)
                .set(XhyArticleProofreadTask::getResultJson, resultJson)
                .set(XhyArticleProofreadTask::getItemCount, itemCount)
                .set(XhyArticleProofreadTask::getCharCount, charCount)
                .set(XhyArticleProofreadTask::getFailMessage, "")
                .eq(XhyArticleProofreadTask::getId, taskId)
                .in(XhyArticleProofreadTask::getStatus, Arrays.asList(0, 1));
        if (StringUtils.isNotBlank(jobId)) {
            wrapper.set(XhyArticleProofreadTask::getVendorJobId, jobId);
        }
        return taskMapper.update(null, wrapper) == 1;
    }

    public boolean fail(Long taskId, String message) {
        LambdaUpdateWrapper<XhyArticleProofreadTask> wrapper = new LambdaUpdateWrapper<>();
        wrapper.set(XhyArticleProofreadTask::getStatus, 3)
                .set(XhyArticleProofreadTask::getFailMessage, clip(message))
                .eq(XhyArticleProofreadTask::getId, taskId)
                .in(XhyArticleProofreadTask::getStatus, Arrays.asList(0, 1));
        return taskMapper.update(null, wrapper) == 1;
    }

    public void advancePoll(XhyArticleProofreadTask task) {
        int current = task.getPollCount() == null ? 0 : task.getPollCount();
        int nextCount = current + 1;
        LambdaUpdateWrapper<XhyArticleProofreadTask> wrapper = new LambdaUpdateWrapper<>();
        wrapper.set(XhyArticleProofreadTask::getPollCount, nextCount)
                .eq(XhyArticleProofreadTask::getId, task.getId())
                .eq(XhyArticleProofreadTask::getPollCount, current)
                .in(XhyArticleProofreadTask::getStatus, Arrays.asList(0, 1));
        if (nextCount >= ArticleProofreadTexts.POLL_MAX) {
            wrapper.set(XhyArticleProofreadTask::getStatus, 3)
                    .set(XhyArticleProofreadTask::getFailMessage, ArticleProofreadTexts.TIMEOUT);
        } else {
            wrapper.set(XhyArticleProofreadTask::getNextPollTime, DateUtil.offsetMinute(new Date(), POLL_WAIT_MINUTES[nextCount - 1]));
        }
        taskMapper.update(null, wrapper);
    }

    public List<XhyArticleProofreadTask> listDue(int limit) {
        LambdaQueryWrapper<XhyArticleProofreadTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(XhyArticleProofreadTask::getId, XhyArticleProofreadTask::getShId,
                        XhyArticleProofreadTask::getVendorJobId, XhyArticleProofreadTask::getPollCount,
                        XhyArticleProofreadTask::getStatus)
                .in(XhyArticleProofreadTask::getStatus, Arrays.asList(0, 1))
                .le(XhyArticleProofreadTask::getNextPollTime, new Date())
                .orderByAsc(XhyArticleProofreadTask::getNextPollTime)
                .last("limit " + limit);
        return taskMapper.selectList(wrapper);
    }

    public List<Integer> listUnfinishedArticleIds(Integer shId, List<Integer> articleIds) {
        if (articleIds == null || articleIds.isEmpty()) {
            return Collections.emptyList();
        }
        LambdaQueryWrapper<XhyArticleProofreadTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(XhyArticleProofreadTask::getArticleId)
                .eq(XhyArticleProofreadTask::getShId, shId)
                .in(XhyArticleProofreadTask::getArticleId, articleIds)
                .in(XhyArticleProofreadTask::getStatus, Arrays.asList(0, 1));
        List<XhyArticleProofreadTask> tasks = taskMapper.selectList(wrapper);
        List<Integer> ids = new java.util.ArrayList<>();
        for (XhyArticleProofreadTask task : tasks) {
            ids.add(task.getArticleId());
        }
        return ids;
    }

    public XhyArticleProofreadTask findById(Long id) {
        return taskMapper.selectById(id);
    }

    public XhyArticleProofreadTask findByJobId(String jobId) {
        if (StringUtils.isBlank(jobId)) {
            return null;
        }
        LambdaQueryWrapper<XhyArticleProofreadTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyArticleProofreadTask::getVendor, ArticleProofreadTexts.VENDOR)
                .eq(XhyArticleProofreadTask::getVendorJobId, jobId.trim())
                .last("limit 1");
        return taskMapper.selectOne(wrapper);
    }

    public Page<ArticleProofreadTaskRow> page(ArticleProofreadTaskQuery query) {
        Page<ArticleProofreadTaskRow> page = new Page<>(query.getPage(), query.getSize());
        return (Page<ArticleProofreadTaskRow>) taskMapper.selectTaskPage(page, query);
    }

    public static String clip(String message) {
        String text = StringUtils.isBlank(message) ? ArticleProofreadTexts.CALL_FAILED : message.trim();
        return text.length() > 500 ? text.substring(0, 500) : text;
    }
}
