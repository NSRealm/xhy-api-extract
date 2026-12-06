package com.shy.admin.task;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import com.github.pagehelper.PageHelper;
import com.shy.common.enums.Constants;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.DateUtils;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.XhyDeletedFormAnswerMapper;
import com.shy.db.dao.XhyFormAnswerMapper;
import com.shy.db.dao.ZpStatisticsReportTemporaryMapper;
import com.shy.db.entity.*;
import com.shy.db.service.ChamberService;
import com.shy.db.service.StatMemberFeeService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
public class FormAnswerDeletedCleanTask {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(FormAnswerDeletedCleanTask.class);
    @Autowired
    private XhyFormAnswerMapper formAnswerMapper;
    @Autowired
    private XhyDeletedFormAnswerMapper deletedFormAnswerMapper;
    @Autowired
    private RedisUtil redisUtil;
    private final String LAST_ID = "FORM_ANSWER_DELETED";

    // 22:00 ~ 23:59，每10s一次
    @Scheduled(cron = "0/10 * 22-23 * * ?", zone = "Asia/Shanghai")
    public void runWindow1() {
        executeTask();
    }

    // 00:00 ~ 05:59，每10s一次
//    @Scheduled(fixedDelay = 1000)
    @Scheduled(cron = "0/10 * 0-5 * * ?", zone = "Asia/Shanghai")
    public void runWindow2() {
        executeTask();
    }

    // 实际业务逻辑
    private void executeTask() {
        if (!CommonUtil.isAppOne()) {
            return;
        }
        log.info("======开始执行删除form_answer软删除数据=====");
        Object cache = redisUtil.get(LAST_ID);
        long lastId = 1L;
        if (cache != null) {
            lastId = Long.parseLong(cache.toString());
        }
        log.info("======删除form_answer,lastId:{}=====", lastId);
        ZPExample example = new ZPExample(XhyFormAnswer.class);
        example.and().andGreaterThan("id", lastId).andEqualTo("deleted", 1);
        example.setOrderByClause("id limit 1000");
        List<XhyFormAnswer> formAnswers = formAnswerMapper.selectByExample(example);
        if (formAnswers.isEmpty()) {
            return;
        }
        lastId = formAnswers.get(formAnswers.size() - 1).getId();
        List<XhyDeletedFormAnswer> answerList = formAnswers.stream().map(e -> {
            XhyDeletedFormAnswer deletedFormAnswer = new XhyDeletedFormAnswer();
            BeanUtil.copyProperties(e, deletedFormAnswer);
            return deletedFormAnswer;
        }).collect(Collectors.toList());
        deletedFormAnswerMapper.batchInsertSelectiveWithoutGeneratedKeys(answerList);
        example = new ZPExample(XhyFormAnswer.class);
        List<Long> ids = formAnswers.stream().map(XhyFormAnswer::getId).collect(Collectors.toList());
        example.and().andIn("id", ids);
        formAnswerMapper.deleteByExample(example);
        redisUtil.set(LAST_ID, lastId);
    }
}
