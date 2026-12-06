package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.util.BatchExecutor;
import com.shy.db.dao.ZpExaminationResultMapper;
import com.shy.db.entity.ZpExaminationResult;
import com.shy.db.spi.training.ExamPassResultBo;
import com.shy.db.spi.training.ExamPassResultReadSpi;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 发证回填读的是刚交卷的成绩，走写库，避免从库延迟把通过成绩读空。
 */
@Component
public class ExamPassResultReadSpiImpl implements ExamPassResultReadSpi {

    @Resource
    private ZpExaminationResultMapper examinationResultMapper;

    @Override
    @DataSource(DataSourceType.WRITE)
    public Map<Long, ExamPassResultBo> getLatestPassedFormalResult(Integer shId, List<Long> signUserIds) {
        Map<Long, ExamPassResultBo> result = new HashMap<>();
        if (shId == null || CollUtil.isEmpty(signUserIds)) {
            return result;
        }
        List<ZpExaminationResult> rows = BatchExecutor.batch(signUserIds,
                batch -> examinationResultMapper.getPassedFormalBySignUserIds(shId, batch));
        Map<Long, ZpExaminationResult> latest = new HashMap<>();
        for (ZpExaminationResult row : rows) {
            if (row.getSignUserId() == null || row.getId() == null) {
                continue;
            }
            ZpExaminationResult exist = latest.get(row.getSignUserId());
            if (exist == null || row.getId() > exist.getId()) {
                latest.put(row.getSignUserId(), row);
            }
        }
        latest.forEach((signUserId, row) -> result.put(signUserId, toBo(row)));
        return result;
    }

    private ExamPassResultBo toBo(ZpExaminationResult row) {
        ExamPassResultBo bo = new ExamPassResultBo();
        bo.setSignUserId(row.getSignUserId());
        bo.setScore(row.getScore());
        bo.setFinishTime(resolveFinishTime(row));
        return bo;
    }

    /** 交卷时刻 = 开考时间 + 答题秒数。没有用时时留空，不用开考时间冒充。 */
    private Date resolveFinishTime(ZpExaminationResult row) {
        if (row.getCreateTime() == null || row.getTimeUsed() == null) {
            return null;
        }
        return DateUtil.offsetSecond(row.getCreateTime(), row.getTimeUsed());
    }
}
