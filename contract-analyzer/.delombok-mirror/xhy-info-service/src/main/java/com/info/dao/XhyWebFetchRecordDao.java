package com.info.dao;

import com.info.entity.bo.XhyWebFetchRecordBo;
import com.info.entity.common.XhyBaseDao;
import com.info.entity.common.XhyPage;
import com.info.entity.po.XhyWebFetchRecord;
import com.info.entity.vo.XhyWebFetchRecordVo;

import java.util.List;

/**
 * @author 
 * @since 2025-05-07
 */
public interface XhyWebFetchRecordDao extends XhyBaseDao<XhyWebFetchRecord, XhyWebFetchRecordBo> {

    List<XhyWebFetchRecordBo> getCurNum(List<Integer> ids);

    XhyPage<XhyWebFetchRecordVo> getByShId(Integer shId, Integer page, Integer size);
}
