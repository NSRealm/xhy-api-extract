package com.declare.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.declare.entity.po.XhyProjectExpertCategoryScoreRecord;
import com.declare.entity.bo.XhyProjectExpertCategoryScoreRecordBo;
import com.declare.mapper.XhyProjectExpertCategoryScoreRecordMapper;
import com.declare.dao.XhyProjectExpertCategoryScoreRecordDao;
import org.springframework.stereotype.Service;
import com.declare.entity.common.XhyBaseDaoImpl;

import java.util.Collections;
import java.util.List;


/**
 * @author 
 * @since 2026-06-08
 */
@Service
public class XhyProjectExpertCategoryScoreRecordDaoImpl extends XhyBaseDaoImpl<XhyProjectExpertCategoryScoreRecordMapper, XhyProjectExpertCategoryScoreRecord, XhyProjectExpertCategoryScoreRecordBo> implements XhyProjectExpertCategoryScoreRecordDao {

    @Override
    public List<XhyProjectExpertCategoryScoreRecordBo> getByRecordIdAndLogId(Integer shId, Long recordId, Long logId) {
        LambdaQueryWrapper<XhyProjectExpertCategoryScoreRecord> lambdaQueryWrapper = getLambdaQueryWrapper();
        lambdaQueryWrapper.eq(XhyProjectExpertCategoryScoreRecord::getShId, shId)
                .eq(XhyProjectExpertCategoryScoreRecord::getRecordId, recordId)
                .eq(XhyProjectExpertCategoryScoreRecord::getLogId, logId);
        return selectList(lambdaQueryWrapper);
    }

    @Override
    public List<XhyProjectExpertCategoryScoreRecordBo> getCategoryScoreRecordByRecordIds(Integer shId, List<Long> recordIds) {
        LambdaQueryWrapper<XhyProjectExpertCategoryScoreRecord> lambdaQueryWrapper = getLambdaQueryWrapper();
        lambdaQueryWrapper.eq(XhyProjectExpertCategoryScoreRecord::getShId, shId)
                .in(XhyProjectExpertCategoryScoreRecord::getRecordId, recordIds);
        return selectList(lambdaQueryWrapper);
    }
}
