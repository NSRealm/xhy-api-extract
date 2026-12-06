package com.declare.dao;

import com.declare.entity.po.XhyProjectExpertCategoryScoreRecord;
import com.declare.entity.bo.XhyProjectExpertCategoryScoreRecordBo;
import com.declare.entity.common.XhyBaseDao;

import java.util.List;

/**
 * @author 
 * @since 2026-06-08
 */
public interface XhyProjectExpertCategoryScoreRecordDao extends XhyBaseDao<XhyProjectExpertCategoryScoreRecord, XhyProjectExpertCategoryScoreRecordBo> {

    List<XhyProjectExpertCategoryScoreRecordBo> getByRecordIdAndLogId(Integer shId, Long recordId, Long logId);

    List<XhyProjectExpertCategoryScoreRecordBo> getCategoryScoreRecordByRecordIds(Integer shId, List<Long> recordIds);
}
